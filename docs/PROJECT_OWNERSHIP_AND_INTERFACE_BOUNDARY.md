# Project ownership and interface boundary

**Status:** authoritative repository boundary decision  
**Date:** 2026-12-22

## 1. Project 7 — Global Age Guarantee + Platform Separation

Project 7 is the global initiative for:

- reliable, privacy-preserving age eligibility;
- age-appropriate platform environments and responsibilities;
- interoperability and governance across participating platforms.

Project 7 must not require access to a person's complete identity profile, personal digital twin, health information, or private AI context merely to obtain an age-eligibility result.

## 2. Project Soulprint — Personal Identity Infrastructure

Soulprint owns:

- human and AI principal identity and identity assurance;
- continuity and user-controlled identity context;
- provenance and artifact lineage;
- consent, purpose limitation, rights, and revocation;
- the personal digital twin and authorized personal context;
- Heartcore and Soulstrap identity/lifecycle concepts.

The identity registry, artifact-rights evaluator, artifact-admission gate, observation model, source-state registry, and data-flow ledger in this Android repository are Soulprint foundations.

## 3. Supporting layers

- **HSLL:** authorized coordination, routing, and interoperability.
- **HSE:** protection of authorized exchanges. Existing HSE implementation remains experimental until independently reviewed.
- **Heartcore:** individual authority, consent, and purpose.

## 4. Project 7 ↔ Soulprint interface

Project 7 may request a narrowly scoped age-eligibility proof through a defined, versioned interface.

The interface must:

1. disclose only the minimum result required by the relying platform;
2. avoid exposing the underlying personal identity record or digital twin;
3. bind the proof to its issuer, subject or privacy-preserving subject binding, relying party, purpose, policy/version, and validity interval as appropriate;
4. support expiry, revocation, replay resistance, and verifier-side validation;
5. distinguish verified evidence from user assertions, provider reports, inference, simulation, and unknown state;
6. fail closed when evidence, policy, signature, issuer trust, or revocation state cannot be validated;
7. avoid treating biometric, health, voice, face, or general device data as age evidence unless a separately lawful, explicitly authorized and independently validated method is established.

This document defines the architectural boundary. It does not claim that an age-proof issuer, verifier, credential format, or production age-guarantee service is currently implemented.

## 5. Current implementation status

The Android repository contains Soulprint-oriented domain models and local policy prototypes. The rights evaluator and admission gate are not yet wired into every artifact access path. The observation SQLite store remains development-only and must not persist real personal health data before reviewed encryption-at-rest and key lifecycle work.

The latest Android CI run for commit `a392bcaf0ec808b817466929b04abafa5dffff12` passed. CI success verifies the configured automated build/test workflow only; it does not establish device integration, production security, or live HSLL/HSE operation.

## 6. Repository migration rule

Do not rename packages, move files, or split repositories as part of this boundary decision. First inventory all references and collaborator dependencies, then propose a reversible migration with preserved history and tests. Existing documents that still call this Android work “Project 7” are historical records until individually reconciled; this boundary document and the repository README state the corrected ownership.
