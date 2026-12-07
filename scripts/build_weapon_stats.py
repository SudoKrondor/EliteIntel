#!/usr/bin/env python3
"""Builds app/src/main/resources/ship-data/weapon-stats.json from a coriolis-data checkout.

The stock weapon figures VEGA's ship DPS is computed from (docs/SHIP_DPS.md). Run by hand when the table needs
refreshing - a new weapon in a game update - never at build time:

    git clone https://github.com/EDCD/coriolis-data.git /some/where/coriolis-data
    git -C /some/where/coriolis-data checkout <commit>
    python3 scripts/build_weapon_stats.py /some/where/coriolis-data

It refuses any commit but PINNED_COMMIT, so the figures stay the ones FrameShift Command computes from and both apps
give a build the same DPS. Moving to a newer commit means changing PINNED_COMMIT here, and in FrameShift.

Kept: the stock rows of every hardpoint that does damage. Dropped: rows without a journal symbol, the
missing-hardpoint placeholder, and the pre-engineered variants, which share the stock weapon's symbol, so a journal
code always names the stock one (FrameShift's catalogue does the same).

Also kept: the experimental effects that change a weapon's damage or rate of fire (modifierActions.json). The
journal lists an engineered weapon's new values only for what its blueprint changes, so such an effect on a blueprint
that leaves damage alone (Inertial Impact on Long Range) changes the weapon's DPS without the journal saying so.
"""

import json
import pathlib
import subprocess
import sys

PINNED_COMMIT = '0db9234b5b9ce8c939ea84133d7ce336eea88e27'
RETRIEVED = '2026-10-11'
SOURCE = 'https://github.com/EDCD/coriolis-data'

OUTPUT = pathlib.Path(__file__).resolve().parent.parent / 'app/src/main/resources/ship-data/weapon-stats.json'

# Figures the DPS formula reads; any other field coriolis-data carries is left out.
NUMBERS = ('damage', 'fireint', 'burst', 'burstrof', 'roundspershot', 'charge')
# An experimental effect acting on any of these changes the weapon's DPS.
DPS_FIGURES = NUMBERS + ('rof',)


def main(argv):
    if len(argv) != 2:
        sys.exit('usage: build_weapon_stats.py <coriolis-data checkout>')
    root = pathlib.Path(argv[1])
    commit = subprocess.run(['git', '-C', str(root), 'rev-parse', 'HEAD'],
                            capture_output=True, text=True, check=True).stdout.strip()
    if commit != PINNED_COMMIT:
        sys.exit(f'{root} is at {commit}, not the pinned {PINNED_COMMIT}')

    weapons = {}
    for path in sorted((root / 'modules' / 'hardpoints').glob('*.json')):
        if path.name == 'missing_hardpoint.json':
            continue
        for group, rows in json.loads(path.read_text(encoding='utf-8')).items():
            for row in rows:
                symbol = row.get('symbol')
                if not symbol or row.get('preEngineered') or 'damage' not in row:
                    continue
                key = symbol.lower()
                if key in weapons:
                    sys.exit(f'{symbol} has two stock rows; the table cannot tell which one a journal code means')
                weapon = {'symbol': key}
                weapon.update({name: row[name] for name in NUMBERS if name in row})
                # A beam (beam and mining lasers) deals its damage figure every second and has no fire interval.
                if 'fireint' not in row:
                    weapon['continuous'] = True
                weapons[key] = weapon

    actions = json.loads((root / 'modifications' / 'modifierActions.json').read_text(encoding='utf-8'))
    damage_effects = sorted(name for name, action in actions.items()
                            if name.startswith('special_') and any(f in action for f in DPS_FIGURES))

    table = {
        'source': SOURCE,
        'commit': PINNED_COMMIT,
        'retrieved': RETRIEVED,
        'notice': 'Game data, property of Frontier Developments plc - see META-INF/licenses/coriolis-data.txt',
        'damageEffects': damage_effects,
        'weapons': [weapons[key] for key in sorted(weapons)],
    }
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text(json.dumps(table, indent=1) + '\n', encoding='utf-8')
    print(f'{len(weapons)} weapons, {len(damage_effects)} damage-changing experimental effects -> {OUTPUT}')


if __name__ == '__main__':
    main(sys.argv)
