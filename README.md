# Merel

Merel is a health and wellbeing app built around one promise: nobody but you can read your health data, not even us.

- Your data stays on your phone, in an encrypted database. The app works fully offline and without an account.
- The optional backup is end-to-end encrypted: our server only stores data it cannot read.
- The code is open source so that anyone can verify this promise.

## Status

Merel is in early development. There is no release yet and nothing to install.

## Documentation

- [Architecture and threat model](docs/architecture-and-threat-model.md): what we protect, against whom, and how.
- [Project architecture](docs/project-architecture.md): modules, dependencies and tooling.
- [Decision register](docs/decision-register.md): every structural technical choice and why it was made.
- [Design system](docs/design-system.md): visual identity, tokens and components.

## How this project is built

Merel is developed by a single maintainer with the help of AI coding assistants. Every architectural, product and security decision is made by the maintainer, and every change is reviewed before it is merged. The instructions given to these assistants are part of the repository (`.claude/CLAUDE.md`, `.github/copilot-instructions.md`).

## Licence

The code is licensed under the [GNU Affero General Public License v3.0 only](LICENSE.md) (`AGPL-3.0-only`).

The Merel name and logo are not covered by this licence: see [TRADEMARKS.md](TRADEMARKS.md).
