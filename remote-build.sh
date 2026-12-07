#!/usr/bin/env bash
# Tags the version in version.txt and pushes the tag. A pushed v* tag starts ci.yml, which builds and publishes
# the release installers, so this asks first.
set -euo pipefail

version="$(cat app/src/main/resources/version.txt)"
branch="$(git rev-parse --abbrev-ref HEAD)"
commit="$(git log -1 --format='%h %s')"

echo "Release tag: $version"
echo "Branch:      $branch"
echo "Commit:      $commit"
echo
echo "Pushing this tag builds and PUBLISHES the release installers."
read -r -p "Type the version to confirm: " answer

if [[ "$answer" != "$version" ]]; then
  echo "Not confirmed. Nothing tagged, nothing pushed."
  exit 1
fi

git tag -a "$version" -m "Release"
git push origin "$version"
