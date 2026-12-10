# RezZ-C (personal fork)

This repository is a fork of [OpenCode Mobile](https://github.com/Eslamasabry/opencode-mobile-next),
rebranded as **RezZ-C** for personal use.

- Upstream code and artwork: MIT license — see `LICENSE`, `NOTICE` and `THIRD_PARTY_NOTICES.md`.
- This fork is **not** affiliated with, endorsed by, or maintained by the OpenCode Mobile
  maintainers or the official OpenCode team.
- The bundled coding agents (OpenCode, Claude Code, Codex, Gemini and others) keep their own
  names, licenses and terms. Rebranding this app does not relicense them.

## What the fork changes

- **Launcher and app name:** `RezZ-C` (main, switch, English copy and every locale's app title).
- **Package:** `com.rezzc.agent`; the preview flavour stays `com.rezzc.agent.native`, so it
  installs next to the official app and keeps its own data.
- **Icon and splash:** a violet "Z" mark on `#0B0B12`, adaptive and monochrome.
- **Default palette:** the default pack (stored as `opencode`, shown as **RezZ-C**) is re-toned to
  cool near-black surfaces with the violet accent and a sky partner. Other theme packs and the
  editorial primitives are untouched.
- **Signing:** `native/ci/rezzc-preview.jks` is a public debug key used by every preview build,
  so CI APKs update in place. It is not a release or store key — see `native/ci/README.md`.

English in-app copy is rebranded; other locales only carry the new app title so far, and their
body copy still names the upstream app where it did.
