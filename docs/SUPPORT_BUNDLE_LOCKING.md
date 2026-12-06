# Locked Support Bundles

**Status:** V1.2. Written and **built 2026-12-05** on `V1.2-locked-support-bundles`. The team key `2026-12` exists
(in `SudoKrondor/elite-crypt`). The round trip with a real bundle and the real key is **still owed** (see "Before
the first release that ships the key").

Every Support Bundle that leaves the commander's machine leaves **locked**, so that only the Elite Intel team can
open it. **Send Report** locks the bundle before it uploads it to the team's Matrix room. A bundle saved to a file
gets a second, locked copy, for a commander who wants to attach it to a public GitHub issue. **Send Report** stays
the one way the app reports a bug: straight to the team's Matrix room, which Krondor watches with notifications on.
GitHub issues reach him late.

---

## Why

A Support Bundle holds the app's logs, the newest journal, the game-state files, the `.binds` and the setup
reports (see `SupportBundle`). It goes two places:

- **Send Report** posts it through the relay to a private Matrix room that only Krondor and Alan can open, and an
  AI agent reads it there. Nobody else sees it. But anyone who reads the code sees a bundle sent somewhere
  unencrypted, and cannot know who can open that room. So it is locked as well: a locked bundle asks the reader to
  trust nothing but the team key.
- **Save to File Instead** writes it to the commander's own drive. Reading their own data is their right.

The other gap is what a commander does next with a saved file. Some open a GitHub issue and attach the zip, and a GitHub
issue is public. The journal then hands anyone the commander's name and FID, other players' direct, wing and
squadron chat (`ReceiveText`), friends and crew names, ship names, carrier callsign and a timestamped location
history. The app log adds the Windows user folder, which is often the person's real name.

## What this protects, and what it does not

| Case | Protected? |
|---|---|
| A bundle attached to a public GitHub issue | **Yes**: the locked copy is unreadable without the team key |
| The commander's own saved copy | No, by design: it is their data |
| A commander who attaches the readable zip anyway | No. The file names and the README steer them, nothing more |
| A bundle sent with **Send Report**: at the relay, at rest on matrix.org (the room is not end-to-end encrypted) | **Yes**: only the locked copy is sent |
| Transit to the relay | TLS, and the bundle inside is locked |

If the team key ever leaked, locked bundles would become as readable as plain zips, which is where every bundle
stood before this. The worst case is the old status quo.

---

## What the commander sees

### The report dialog (`BugReportDialog`)

The same three buttons. **Send Report** sends the locked copy (see below), with nothing new for the commander to
do. **Save to File Instead** now writes two files.
The explanation text gains one sentence: a saved bundle comes as a readable copy and a locked copy, and only the
locked one belongs on GitHub.

### Save to File: two files

The file chooser picks the readable zip as today. The locked copy is written beside it:

```
elite_intel_support_<ts>.zip          readable - the commander's own copy
elite_intel_support_<ts>_LOCKED.zip   locked   - attach this one to a GitHub issue
```

The SYSTEM LOG line names both files and says which one to attach. If writing the locked copy fails, the readable
one stays, and the line says the locked copy could not be made (with the reason). It must never claim a locked copy
that does not exist.

The locked copy must stay a `.zip`: GitHub refuses issue attachments with an unknown extension.

### Send Report: the locked copy is what goes

`AiTabPanel.sendBugReport` writes the readable bundle in the temp folder, writes its `_LOCKED.zip` beside it, and
uploads **only the locked one**. A sent report deletes both.

**Nothing unlocked is ever uploaded.** If locking fails, the report fails with it (`failedKept`, naming the readable
bundle, see below). Sending the readable one instead would bring back exactly what this closes. Locking fails only on
a full disk or a broken build, because the key ships in the jar.

### When the upload fails

A failed or refused upload (`failedKept`, `tooLarge`, `rateLimited`) keeps both files in the temp folder and tells
the commander to post the bundle by hand. The message names the locked one as the file to post.

The message texts did not change: they already name a file, and that file is now the locked one. If locking itself
failed, there is no locked copy, so the message names the readable bundle and the cause goes to the log. The report
has already failed by then, and naming no file at all would leave the commander with nothing to send.


**Known limit:** a bundle over the relay's 25 MB cap cannot be sent, and GitHub's cap for issue attachments is
also 25 MB, so a bundle that large has no route through either. That is rare (the journal is capped at 32 MB, and zipped text
shrinks a lot). The message says so, and the commander can ask on Matrix.

### The issue template (`.github/ISSUE_TEMPLATE/bug_report.md`)

Its "debug-dump" section was stale (it predated the Support Bundle). It now says: **Send Report** in the app is
quickest and needs no issue at all; to report on GitHub instead, attach the `_LOCKED.zip`, **never** the readable
zip.

---

## The locked file

### Outer zip

```
elite_intel_support_<ts>_LOCKED.zip
├── README.txt      plain English: what this is, that only the Elite Intel team can open it,
│                   and that the commander's readable copy sits beside it on their drive
└── bundle.locked   the encrypted readable zip, byte for byte
```

### `bundle.locked` format, version 1

All integers big-endian.

| Field | Size | Value |
|---|---|---|
| magic | 4 | ASCII `EILK` |
| format version | 1 | `1` |
| key ID length | 1 | n |
| key ID | n | UTF-8, e.g. `2026-12` |
| wrapped key length | 2 | m (512 for a 4096-bit key) |
| wrapped key | m | the AES key, wrapped with RSA-OAEP |
| nonce | 12 | random, for AES-GCM |
| ciphertext and tag | rest | AES-256-GCM of the readable zip, 128-bit tag at the end |

- **The AES key** is 32 fresh random bytes (`SecureRandom`) per bundle.
- **RSA-OAEP uses SHA-256 for both the hash and MGF1.** Java trap: `RSA/ECB/OAEPWithSHA-256AndMGF1Padding` alone uses
  **SHA-1** for MGF1. Always pass
  `new OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT)` explicitly,
  or the Python fallback below cannot decrypt it.
- **The header is the GCM associated data**: every byte from magic to nonce. Changing the key ID or swapping the
  wrapped key then fails the tag instead of decrypting garbage.
- **The whole bundle is read into memory.** Bundles are tens of MB at most.

Only JDK classes are needed (`Cipher`, `KeyFactory`, `SecureRandom`). No library is added.

### Code

| Class (in `elite.intel.ui.support`) | Job |
|---|---|
| `SupportBundleLock` | `lock(Path readableZip, Path lockedZip)`. Loads the shipped public key and writes the outer zip. Also holds the format reader, so the tests and the unlock tool share it |
| `SupportBundleUnlock` | `main`: reads `bundle.locked`, picks the private key named by its key ID, writes `<name>_UNLOCKED.zip` beside the locked file |
| `SupportReportUpload` | Uploads the locked copy it is given (the multipart file name is `support-bundle_LOCKED.zip`; the relay ignores it) |

The dialog's explanation (`BugReportDialog`) and the save and send flows (`AiTabPanel`) use these.

**Shipped public key:** `app/src/main/resources/support/support-bundle-key-<keyId>.pem` (SubjectPublicKeyInfo
PEM), with `SupportBundleLock.CURRENT_KEY_ID` naming the one in use. A public key is no secret, so it lives in the
repo. `app/build.gradle` lists resources by pattern, and `support/support-bundle-key-*.pem` is one of them: a
resource that matches no pattern is silently left out of the jar.

**Unlock tool:** a Gradle `JavaExec` task in `app/build.gradle`:

```bash
./gradlew unlockSupportBundle -Pbundle=~/Downloads/elite_intel_support_<ts>_LOCKED.zip
# key folder defaults to ~/.config/elite-intel/, override with -PkeyDir=...
```

It reads `support-key-<keyId>.pem` (the **unlocked** working copy, see below) from the key folder. An unknown key
ID fails with a message that names the ID it looked for. The tool never asks for a passphrase: unlocking the key is
an `openssl` step, done once per machine.

**For the support agent** (the `investigate-support-bundle` skill): a locked bundle is unlocked with the task first,
and the `_UNLOCKED.zip` is read like any other bundle. From Matrix it arrives as `support-bundle-<ID>_LOCKED.zip`;
older app versions still send a plain `support-bundle-<ID>.zip`. Go by the content (`README.txt` and
`bundle.locked`, no `bundle-info.txt`), not the name.

### Fallback: decrypting with no repo and no Java

If the repo or the Gradle task is ever unavailable, this file can still be opened with the format table above and
Python's `cryptography` package (`pip install cryptography`):

```python
import struct, sys, zipfile
from cryptography.hazmat.primitives import hashes, serialization
from cryptography.hazmat.primitives.asymmetric import padding
from cryptography.hazmat.primitives.ciphers.aead import AESGCM

locked_zip, key_pem, out_zip = sys.argv[1:4]
data = zipfile.ZipFile(locked_zip).read("bundle.locked")
assert data[:4] == b"EILK" and data[4] == 1, "not a version-1 locked bundle"
i = 5
n = data[i]; key_id = data[i + 1:i + 1 + n].decode(); i += 1 + n
(m,) = struct.unpack(">H", data[i:i + 2]); i += 2
wrapped = data[i:i + m]; i += m
nonce = data[i:i + 12]; i += 12
key = serialization.load_pem_private_key(open(key_pem, "rb").read(), password=None)
aes = key.decrypt(wrapped, padding.OAEP(mgf=padding.MGF1(hashes.SHA256()),
                                        algorithm=hashes.SHA256(), label=None))
open(out_zip, "wb").write(AESGCM(aes).decrypt(nonce, data[i:], data[:i]))
print("key", key_id, "->", out_zip)
```

Keep a copy of this snippet in the keys repo's README too, so it survives anything that happens to this one.

---

## The key

### One team key pair

| Part | Where |
|---|---|
| Public key | In the jar (`support/support-bundle-key-<keyId>.pem`), and a copy in the keys repo |
| Private key, **passphrase-locked** | The private keys repo |
| Passphrase | Krondor's 1Password, and Alan's copy on paper |
| Private key, **unlocked working copy** | `~/.config/elite-intel/support-key-<keyId>.pem` on each machine that reads bundles, mode 600, **never** in any repo |

Losing a machine loses nothing: the locked key is in the repo and the passphrase is elsewhere. Neither one alone
exposes anything.

### The keys repo

**`SudoKrondor/elite-crypt`**, a **separate** private repo, **not** `elite-intel-nightly`: the nightly repo runs
GitHub Actions with the Firebase credentials, and any workflow there can read every file in it. The keys repo has:

- **no workflows and no Actions**
- Krondor and Alan only, both with 2FA
- per key: `support-key-<keyId>.locked.pem`, `support-bundle-key-<keyId>.pem` and its fingerprint
- a README with the commands below and the Python fallback
- a `.gitignore` that ignores every `*.pem` except those two kinds, and `hooks/pre-commit`, which refuses any staged
  file holding an unlocked private key, whatever its name. Each clone turns it on once with
  `git config core.hooksPath hooks`

**Never commit an unlocked private key there, not even for a minute.** Deleting it later leaves it in git history.

### Making a key (Krondor, once)

OpenSSL 3. On Windows, Git Bash ships one.

```bash
KEY_ID=2026-12

# 1. The private key, locked with a passphrase (asked for twice). Goes in the keys repo.
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:4096 -aes-256-cbc \
        -out support-key-$KEY_ID.locked.pem

# 2. The public key. Goes in the keys repo AND in app/src/main/resources/support/.
openssl pkey -in support-key-$KEY_ID.locked.pem -pubout -out support-bundle-key-$KEY_ID.pem

# 3. Its fingerprint, recorded in the keys repo README.
openssl pkey -pubin -in support-bundle-key-$KEY_ID.pem -outform DER | sha256sum

# 4. Prove the passphrase opens it before trusting it.
openssl pkey -in support-key-$KEY_ID.locked.pem -noout && echo "passphrase OK"
```

### Setting up a machine that reads bundles (each of you, once per machine)

```bash
KEY_ID=2026-12
mkdir -p ~/.config/elite-intel && chmod 700 ~/.config/elite-intel
openssl pkey -in support-key-$KEY_ID.locked.pem -out ~/.config/elite-intel/support-key-$KEY_ID.pem
chmod 600 ~/.config/elite-intel/support-key-$KEY_ID.pem
```

### Before the first release that ships the key

Round-trip a **real** locked bundle: save one from a built jar, then unlock it with the working copy **and** with the
Python fallback. The unit tests use a test key pair, so they cannot prove that the shipped public key matches the
private key in the repo. Only this step does.

### Rotation

A new key gets a new ID and a new resource, and `CURRENT_KEY_ID` moves to it. **Old private keys are kept forever**
in the keys repo: GitHub issues from older app versions stay locked to them. Rotate when the key may have leaked or
when someone leaves the team, not on a schedule.

---

## Tests

All with a key pair generated in the test, never the real one:

- lock, then read back with the format reader: the bytes are identical
- one flipped bit in the ciphertext, the header, the nonce or the key ID: fails, never returns data
- the wrong private key: fails, with a clear error
- an unknown key ID: the unlock error names it
- the outer zip holds exactly `README.txt` and `bundle.locked`
- the OAEP parameters are SHA-256 / MGF1-SHA-256 (decrypt with an explicitly built SHA-256 spec)
- the shipped public key resource for `CURRENT_KEY_ID` exists, parses, and is RSA with at least 4096 bits
- Save to File: both files are written, and a failure to lock keeps the readable one and reports the failure

## Strings

Four new keys in all nine `gui*.properties` locales: `support.report.explanation.saved` (appended to the dialog's
explanation), and
`ai.section.systemMessages.save.successLocked`, `.partialLocked` and `.lockFailed` (the save messages). The
translations say "encrypted" where English says "locked". The upload-failure messages are unchanged (see above).

`README.txt` inside the locked zip is English only: it is read on GitHub, by the team and by other commanders, as
well as by the commander who saved it.

## The relay

The relay (`elite-intel-report-relay`, a Cloudflare Worker kept outside this repo) checks that an upload is a
Support Bundle before posting it. It accepts both kinds, because older app versions keep sending plain bundles:

- **locked**: a zip with `bundle.locked` in its first 4 KB (the local header of the entry after the short
  `README.txt`). Posted as `support-bundle-<ID>_LOCKED.zip`.
- **plain**: a zip holding `bundle-info.txt`. Posted as `support-bundle-<ID>.zip`, as before.

Anything else is refused with `not_a_support_bundle`. The log line names the kind.

**Deploy order:** the relay must be deployed (`npm run deploy` in its folder) **before** any app build that sends
locked bundles reaches a commander. The old relay refuses a locked bundle as `not_a_support_bundle`, so every
report would fail.

---

## Considered and rejected

- **Replacing names with placeholders (CMDR-A, FID-A, `<user>`, ...).** The Matrix path is already private, and an
  AI reads it, so it gains nothing there. On GitHub, the journal remains a fingerprint even without names (carrier
  callsign, ship IDs, credit balance, timestamped route), so it would protect less than it seems. And any bug in
  the replacement could damage the very evidence being investigated.
- **PGP/GPG.** Commanders cannot be expected to have it, or to use it.
- **A separate key each for Krondor and Alan (each bundle locked to both).** It was meant to survive one of you
  losing a key. The keys repo backup covers that more simply.
- **An end-to-end encrypted Matrix room.** The relay is a Cloudflare Worker, and running Matrix's end-to-end
  encryption (Olm/Megolm) inside one is a project of its own.
- **A "Send and Open GitHub Issue" button** (built, then removed the same day). It sent the report and then opened a
  pre-filled GitHub issue naming it. A commander who has never heard of GitHub lands on a sign-in page and cannot
  tell whether the report went, and every report would then need handling in two places, one of them slow.
- **An "include real names" or "do not lock" checkbox.** No expert toggles: the readable copy is always there for
  the commander, and the locked one is always there for GitHub.

## Still owed

- The real round trip (see "Before the first release that ships the key"), once through **Send Report** as well:
  the report lands in the room as `support-bundle-<ID>_LOCKED.zip` and unlocks.
- Deploy the relay change before the release (see "The relay").
- Alan: clone `elite-crypt`, run `git config core.hooksPath hooks`, keep the passphrase on paper, and set up his
  machine's working copy if he reads bundles.
