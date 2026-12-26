# Never Lose for Android — source and notices

Never Lose is an independently maintained derivative. It is not an official
SagerNet, NekoBox, Matsuri or sing-box release. Upstream names identify source
projects and compatibility interfaces only. No endorsement is implied.

This project is distributed under GNU GPL version 3 or, at your option, any
later version, without warranty. See [LICENSE](LICENSE), the full [GPL](COPYING)
and the [original contributors](AUTHORS). The upstream notices remain in effect.

## Corresponding source

https://github.com/LinXGn/NeverLoseForAndroid

For the exact source of an official APK, select the tag matching its version
(e.g. v2.5.4). The repository includes the Android sources, Go bridge, vendored
core, dependency manifests, build scripts and build instructions in docs/build.md.
The signing key is private and is not needed to build a debug APK.

## Upstream components

- Android client lineage: https://github.com/SagerNet/SagerNet and
  https://github.com/MatsuriDayo/NekoBoxForAndroid. See LICENSE and AUTHORS.
- Go bridge: libcore/LICENSE (GPL-3.0-or-later).
- Network core: https://github.com/SagerNet/sing-box. See sing-box/LICENSE,
  including its naming and affiliation restriction. This derivative uses its
  own application name and identity.
- JA3: sing-box/common/ja3/LICENSE (BSD-3-Clause).
- Other third-party code, assets and dependencies retain their own licenses.

## Changes in this fork

2026-12-25 (v2.5.4): the Android namespace, component names, worker migration,
launcher shortcuts, native linking and packaging, and CI checks were changed.
Earlier changes include the Compose interface, routing and subscription tools,
network diagnostics and GitHub release integration. See Git history for file-level
changes. Original attribution and licensing terms have been retained.

The APK includes this notice, the GPL, authors and upstream notices under
assets/licenses/. External plugins are separately distributed and licensed.

## IP Geolocation by DB-IP

The unmodified DB-IP Country Lite database (December 2026, decompressed MMDB)
is distributed under Creative Commons Attribution 4.0 International.
https://db-ip.com/db/download/ip-to-country-lite
https://creativecommons.org/licenses/by/4.0/
Source: https://download.db-ip.com/free/dbip-country-lite-2026-12.mmdb.gz

## Xray-core

The dual-core development build includes Xray-core v1.260327.0, copyright
XTLS contributors, under Mozilla Public License 2.0. The upstream module is
used unmodified. Source and license are available at
https://github.com/XTLS/Xray-core/tree/v1.260327.0 and in
[the MPL 2.0 text](xray/LICENSE). The native bridge, build script, dependency
versions and checksums are in [xray/](xray/). This is an independent integration.
