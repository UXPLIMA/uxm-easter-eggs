<p align="center">
  <img src="docs/images/banner.jpg" alt="uxmEasterEggs: an egg hunt across your map" width="100%">
</p>

<p align="center">
  <a href="https://github.com/UXPLIMA/uxm-easter-eggs/releases/latest"><img alt="Release" src="https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fraw.githubusercontent.com%2FUXPLIMA%2Fuxm-easter-eggs%2Fmain%2F.release-please-manifest.json&query=%24%5B%27.%27%5D&label=release&prefix=v&color=4c9a2a"></a>
  <a href="https://github.com/UXPLIMA/uxm-easter-eggs/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/UXPLIMA/uxm-easter-eggs/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Paper | Folia 26.2+" src="https://img.shields.io/badge/Paper%20%7C%20Folia-26.2%2B-62b47a">
  <img alt="GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue">
</p>

**uxmEasterEggs** turns blocks around your map into eggs players hunt for. Each egg pays its type's reward when a
player finds it, milestones pay at set counts, finding every egg pays a completion prize, and leaderboards rank
finders all time, by month, by week and by day. A radar points players at the eggs they have not found.

One jar, nothing else required. The shipped rewards pay experience; Vault, PlayerPoints, EcoBits and Treasury are
used when you name them. Every type, window and line a player reads is a plain file, in seven languages.

**[Download](https://github.com/UXPLIMA/uxm-easter-eggs/releases/latest)** ·
**[Manual](https://docs.uxplima.com/minecraft/plugins/uxmeastereggs)** ·
**[Report a bug](https://github.com/UXPLIMA/uxm-easter-eggs/issues)**

## What it does

### Hide them

Look at a block and run `/uxmeastereggs create [type]`; the block becomes an egg of that type. The editor window
lists every egg: a click teleports to it, a shift click removes it.

### Find them

<img src="docs/images/collection.jpg" alt="The egg collection with the golden egg hovered, found one of one and complete" width="100%">

A player finds an egg by clicking it. The first find pays the type's reward and counts toward the player's total.
A type with a cooldown can be found again and pays again, but a repeat never counts twice. `/eggs` shows how many
of each type a player has found.

### Race for them

Milestones pay once when a player's count reaches them, and the last egg on the map pays the completion prize.
`/eggs top` opens boards for all time, this month, this week and today. `/eggs radar` hints at the nearest egg not
yet found, on the action bar.

## Install

Download `uxmEasterEggs-<version>.jar` from the [latest release](https://github.com/UXPLIMA/uxm-easter-eggs/releases/latest),
check it against `SHA256SUMS`, put it in `plugins/` and start the server. Paper or Folia 26.2 or later, Java 25.
More in [the manual](https://docs.uxplima.com/minecraft/plugins/uxmeastereggs).

## Build

```sh
./gradlew build       # format check, static analysis, the shaded jar and its check
./gradlew runServer   # a local Paper server with the plugin
```

More in [docs/README.md](docs/README.md). Every picture on this page was taken in game on a test server.

By [UXPLIMA](https://github.com/UXPLIMA) · GPL-3.0
