# Architecture and threat model

This document sets out the architecture choices that protect the confidentiality of health data, and describes whom and what these choices protect against. It is the reference for development, for the external security audit and for any public statement about our guarantees.

**Scope of version 1:** the Android app (all brands, with or without Google services), the encrypted local database, end-to-end encrypted backup and restore on a new device. Multi-device sync, sharing with a professional and the iOS app are anticipated by the architecture but not detailed here.

## Security principles

1. **Zero knowledge.** Our servers only hold encrypted data and never have the keys to read it. A guarantee that depends on our good will is not a guarantee.
2. **Local first.** The app works fully without an account or a network connection. Backup is optional.
3. **Minimisation.** We collect only what the service strictly needs, metadata included.
4. **No home-made cryptography.** Only proven, publicly analysed libraries and protocols.
5. **The server is untrusted.** The architecture must remain secure even if our server is compromised.
6. **Verifiability.** Every guarantee we state must be verifiable by a third party: open source code, reproducible builds, published audit.

## Assets

Health data is the main asset, but keys and metadata deserve the same care: an exposed key is as bad as exposed data, and metadata alone can reveal a lot.

| Asset | Where it lives | Sensitivity | What it reveals if it leaks |
| --- | --- | --- | --- |
| Health data (activity, sleep, heart, weight, manual entries) | Device; server in encrypted form only | Critical | Health status and daily habits |
| Master key | Device only, never in plaintext outside the device | Critical | Access to all backed-up data |
| User password | The user's memory; never stored or transmitted | Critical | Decrypts the master key |
| Recovery key | Kept by the user (paper, password manager) | Critical | Decrypts the master key |
| Account identifier and subscription status | Server | Medium | That an account exists with us |
| Backup metadata (size, frequency, times, IP address) | Server, logs | Medium | Indirect hints about usage, possibly about life events |

## Threat model

Our central guarantee: even if our servers are fully compromised, our data is requisitioned by an authority, or the company is acquired, nobody but the user can read their health data. The limits of this guarantee are stated explicitly, without minimising them.

| Adversary | Assumed capability | What we guarantee | What we do not guarantee |
| --- | --- | --- | --- |
| Thief or finder of the locked phone | Physical access to the device | Data unreadable: encrypted database, key protected by the device's hardware | Nothing if the phone is unlocked and the app open, unless the optional app lock is enabled |
| Another app on the phone | Standard Android APIs | No access to our database, isolated by the system | Data the user has authorised that other app to read in Health Connect |
| Network attacker | Interception or modification of traffic | End-to-end encrypted content, on top of transport encryption | The fact that a backup happens and its approximate size |
| Attacker who compromised our server | Full access to server data and code | Data unreadable; any modification or substitution is detected by the app | Deletion of backups (loss of availability); access to metadata |
| Malicious host or employee | Administrative access to the infrastructure | Same as above: we cannot read the data | Metadata stored on the server |
| Legal or administrative requisition | Legal obligation to hand over what we hold | We can only hand over encrypted data and minimal metadata | Handing over that metadata if the law requires it |
| Ourselves, an acquirer or a future team | Control over app updates | Open source code and reproducible builds: any malicious change in an update becomes visible | Automatic protection if nobody checks updates; hence the importance of F-Droid and reproducible builds |
| Software supply chain | Compromise of a dependency or of the build tooling | Minimal, pinned dependencies, reviewed updates, reproducible builds | Absolute protection against an undetected compromised dependency |
| The user themselves | Loses the password and the recovery key | Several recovery means: the phone, the recovery key, a passkey, later trusted contacts | Recovery if the phone, the password and every recovery means are all lost: the direct consequence of zero knowledge |

## Architecture overview

```
User's phone
  Watches and bands (via Gadgetbridge) ┐
  Other health apps (if authorised)    ┴─> Health Connect (system exchange point, on device)
                                                 │ import of authorised data
                                                 v
  Merel app
    Native UI (Jetpack Compose; SwiftUI on iOS later)
    Shared Kotlin Multiplatform core: import, data model, encryption (libsodium), backup and restore
      ├─> Encrypted local database (SQLCipher)
      └─> Android Keystore (hardware-backed key)
                 │ encrypted blocks only
                 v
Backup server (EU, HDS-certified host): sees only encrypted blocks

The user holds the password and the 24-word recovery key, which unlock the master key.
```

Data is imported from Health Connect, stored in an encrypted local database, and only leaves the device as encrypted blocks the server cannot read. Only the user holds what is needed to unlock the master key.

## Local storage

The app keeps its own encrypted copy of the data in addition to Health Connect. This enables long history, backup and restore, which reading Health Connect alone does not.

**Why our own database rather than Health Connect alone:**

- Health Connect is an exchange point shared between apps, not a personal vault: any app the user authorises can read it.
- Access to history older than the authorisation is limited by default. The exact rules per Android version will be verified during the prototype.
- Backup and restore require a source of truth we control.

**Technical choices:**

- **Encrypted database** with SQLCipher (full encryption of the database file, including indexes and journals).
- **Database key** generated randomly on the device, itself encrypted with an Android Keystore key, protected by the device's secure hardware when available (StrongBox chip, otherwise the trusted execution environment).
- **Optional app lock** with fingerprint, face or PIN, for a phone that is lent or left unlocked.
- **Protected screens:** content hidden in the recent apps preview and screenshots blocked on sensitive screens (can be turned off).
- **Excluded from Android system backup:** the database and keys never go to the manufacturer's cloud, nor to another phone through Android's device-to-device transfer; our own encrypted backup replaces it. A build check fails if a variant's manifest re-enables either.

**Flow with Health Connect:** read the data the user authorises, import it into the encrypted database, and write back only entries made in our app. Each data category has a separate permission, revocable at any time in Android settings. If Health Connect is not available on the device, version 1 works in a degraded mode limited to manual entry, and the app explains why to the user.

## Key hierarchy and end-to-end encryption

All backed-up data is encrypted under a single master key, generated on the device, that the server never sees in plaintext. The password and the recovery key do not encrypt the data: they only protect the master key. Changing the password therefore never requires re-encrypting the data.

| Key | Origin | Role | Where it lives |
| --- | --- | --- | --- |
| Master key | 256 random bits generated on the device when backup is enabled | Root of all data keys | Device (protected by the Keystore); on the server only in encrypted form |
| Data keys | Derived from the master key, one per purpose (backup, manifest, future sharing) | Encrypt content | Computed on the fly, never stored |
| Password-derived key | Password run through Argon2id with a random salt | Encrypts a first copy of the master key | Never stored |
| Recovery key | 256 random bits, shown to the user as 24 words | Encrypts a second copy of the master key | With the user only |

**Primitives (to be validated by the audit):**

- Authenticated encryption with XChaCha20-Poly1305: any change to an encrypted block is detected on decryption.
- Password-based key derivation with Argon2id, with parameters tuned to stay acceptable on an entry-level phone while making brute-force attacks costly.
- Data key derivation with a standard key derivation function and a distinct context per purpose.
- Library: libsodium, used from the shared Kotlin Multiplatform core. The exact Kotlin binding will be chosen during the prototype (maturity, maintenance, existing audits).

**Authentication is separate from encryption.** The password never leaves the device. To sign in, the app derives from the password an authentication secret distinct from the encryption key, so the server cannot decrypt anything even when it observes a sign-in. The server stores only a SHA-256 hash of this secret, computed with the JDK and compared in constant time with `MessageDigest.isEqual`: a leaked account database does not let anyone sign in as the user, and the server needs no cryptographic library (decision D12). Version 1 uses this derived secret; an augmented password-authenticated key exchange such as OPAQUE will be reassessed later as a stronger alternative.

## Backup, restore and recovery

Recovery is layered and designed for a general audience, and it never gives the company the ability to read the data. Hard line: the company never holds a copy of the master key.

**Backup:**

1. Data is split into segments (for example one per month and per data type), which allows incremental backups: only changed segments are sent.
2. Each segment is compressed, encrypted, then padded to a standard size so that its size does not reveal its content.
3. An encrypted manifest lists the segments, their hashes and an increasing version number. The app rejects a manifest whose version went backwards or whose hashes do not match.

**Restore on a new device:**

1. Sign in, then download the encrypted copy of the master key.
2. Decrypt that copy on the device with the password (or the recovery key).
3. Download, verify and decrypt the manifest then the segments, and import them into the local database.

**A narrower loss scenario than it seems.** As long as the phone works, the master key is available on it: a forgotten password is reset directly from the app. Permanent loss only happens if the phone is lost or broken, the password forgotten, and every recovery means lost at the same time.

**Recovery mechanisms:**

| Mechanism | Principle | Added risk | Version |
| --- | --- | --- | --- |
| Reset from the device | The phone works: a new password and a new recovery key are generated on the spot | None beyond access to the unlocked phone | v1 |
| Recovery key | 24 words generated when backup is enabled, kept by the user | None | v1, mandatory |
| Passkey | A second way to unlock the master key, stored in the user's password manager (Google, Apple, Bitwarden, Proton Pass) | Relies on the security of the password manager the user chose | v1, optional, subject to feasibility |
| Device-to-device transfer | The old phone hands the master key to the new one through a QR code and a local encrypted channel | None | v1 if feasible, otherwise next version |
| Trusted contacts | The key is split between several contacts; for example two out of three are needed to rebuild it | Colluding contacts could rebuild the key | Next version |
| Copy of the key held by the company | The company can restore everything | The company could read the data | Excluded |

**Backup activation flow:** the user chooses their recovery means from one simple question, "How would you like to recover your backup?". The recovery key is generated then verified (three words picked at random), a printable recovery kit is offered, then adding a passkey is suggested. Regular reminders then invite the user to confirm their password and check that the recovery key is still safe.

**Honest message to the user:** "If you lose your phone, your password and all your recovery means at the same time, nobody can restore your backup, not even us. That is the proof that we cannot read your data." An account can always be reset, but existing backups are then deleted, and the app says so clearly before any action.

## Server, network and metadata

The server is deliberately minimal: it authenticates, stores encrypted blocks and knows the subscription status. The less it does, the less there is to protect, to audit and to hand over under requisition.

**Server components:**

- Authentication and account management API.
- Object storage for encrypted segments and encrypted copies of the master key, with an HDS-certified host located in the European Union.
- Minimal account database: identifier, SHA-256 hash of the derived authentication secret, subscription status, quotas.
- Code published under the AGPL.

**What the server never does:** behavioural analysis, audience measurement, notifications through Google services, logging of request content.

**Network:**

- TLS 1.3 on top of end-to-end encryption.
- Pinning of the server's public keys, with backup keys so that a certificate renewal never locks users out.
- The internet permission is used only by backup; without backup enabled, the app makes no request at all.
- An `offline` build without the internet permission is planned for F-Droid, for users who want a guarantee enforced by the operating system itself. It is a separate app (`eu.merel.health.offline`): moving to or from another variant goes through the app's export then import, never through a direct migration between the apps.

**Metadata minimisation:**

- Normalised segment sizes (see Backup).
- Slightly randomised backup times, so as not to reveal the user's habits.
- IP addresses kept as briefly as possible; the exact retention period will be set after legal review.
- Account identifier: an email address is not required for the service to work; whether it is mandatory or optional is still to be decided.

## Performance

Encryption must never be felt: the app must open and respond as fast as a system app, including on an entry-level phone kept for years.

**Proposed targets, to be validated during the prototype on an entry-level device:**

- Today's dashboard shown in under one second at launch.
- One-year trend shown in under half a second.
- No noticeable battery use in the background.

**Choices that serve these targets:**

- **Precomputed aggregates:** daily, weekly and monthly totals and averages stored in the database, so years of raw measurements are never recomputed for display.
- **Incremental import from Health Connect** using its change tracking: only new data is read.
- **Batched background work** through Android's job scheduler, with a "Wi-Fi and charging only" option for backup.
- **Password cost kept to rare moments:** Argon2id, deliberately slow, only runs at sign-in, restore or password change, never during daily use.
- **Incremental backups:** only changed segments are encrypted and sent.

## Software chain of trust

Encryption only protects if the installed app is really the one whose code is published. The chain from source code to the user's phone must be verifiable end to end.

- **Fully open source code** under AGPL 3.0.
- **Reproducible builds:** anyone can rebuild the published code and get exactly the distributed file.
- **Two distribution channels:** F-Droid, which builds the app itself from source, and the Play Store for the general public.
- **No third-party analytics or tracking library:** no Firebase, no advertising SDK, no external crash reporting. Verifiable on Exodus Privacy.
- **Minimal, pinned dependencies**, every update reviewed, a software bill of materials published with each release.
- **External security audit before version 1**, report published, then an audit for every major change to the cryptography.
- **Public vulnerability disclosure policy**, with a dedicated contact and a stated response time.

## Accepted limits and out of scope

These limits will be stated as they are in our public documentation: being clear about what we do not protect is part of trust.

- **Compromised device:** a phone rooted by a third party or infected by malware with elevated privileges can read the data while it is in use. No app can fully protect against this.
- **Physical coercion:** if someone forces the user to unlock the phone and the app, cryptography cannot prevent it.
- **Health Connect and other apps:** data the user authorises other apps to read in Health Connect is outside our control.
- **Operating system and manufacturer:** we rely on the integrity of Android and of the device's secure hardware.
- **Metadata visible to app stores:** a download or subscription through the Play Store is known to Google, which is not the case with F-Droid.
- **Availability:** an attacker who compromised the server can delete backups, without being able to read them. A local export always remains available to the user.

## Open questions

**Before the prototype:**

- [ ] Feasibility of the passkey as an unlock method, depending on password managers.
- [ ] Choice of the libsodium binding for Kotlin Multiplatform after assessing its maturity.

**During development:**

- [ ] Mandatory or optional email address for the account.
- [ ] Payment method for users without Google services.
- [ ] Retention period for IP addresses, after legal review.
- [ ] Choice of the security audit provider.

**Next steps:**

1. Critical review of this document, ideally by an external security expert.
2. Minimal technical prototype: Health Connect import, encrypted database, one complete backup and restore.
3. Update of this document based on what the prototype reveals.
