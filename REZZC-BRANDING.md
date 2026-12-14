# RezZ (personal fork)

This repository is a fork of [OpenCode Mobile](https://github.com/Eslamasabry/opencode-mobile-next),
rebranded as **RezZ** for personal use.

- Upstream code and artwork: MIT license — see `LICENSE`, `NOTICE` and `THIRD_PARTY_NOTICES.md`.
- This fork is **not** affiliated with, endorsed by, or maintained by the OpenCode Mobile
  maintainers or the official OpenCode team.
- The bundled coding agents (OpenCode, Claude Code, Codex, Gemini and others) keep their own
  names, licenses and terms. Rebranding this app does not relicense them.

## What the fork changes

- **Name:** `RezZ` (launcher, title, English copy and every locale app title).
- **Package:** `com.rezz.agent`; the preview flavour becomes `com.rezz.agent.native`, so it
  installs next to the official app and keeps its own data.
- **Icon and splash:** an aurora "R" mark on deep polar `#07131A`, adaptive + monochrome.
- **Default theme (Aurora glassmorphism):** the default pack (stored as `opencode`, shown as
  **RezZ Aurora**) is re-toned to a deep polar ground with translucent frosted surfaces, a mint
  aurora accent (`#5EEAD4`) and a cyan partner (`#67E8F9`). Other theme packs and the editorial
  primitives are untouched.
- **Signing:** `native/ci/rezzc-preview.jks` is a public debug key used by every preview build,
  so CI APKs update in place. It is not a release or store key — see `native/ci/README.md`.
