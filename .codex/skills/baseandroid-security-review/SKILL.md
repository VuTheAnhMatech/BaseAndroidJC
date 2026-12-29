---
name: baseandroid-security-review
description: Audit BaseAndroid security/privacy boundaries - tokens, Keystore storage, networking, cleartext, auth refresh, logs, backups, intents, WebViews, permissions, config and third-party SDK data. Use for dedicated audits; use compose-review for general quality.
---

# BaseAndroid Security Review

## Inspect

- Tokens: `<app>/core/network/SecureTokenStore.kt` (Android Keystore AES-GCM).
- Auth: `AuthInterceptor.kt`, `AuthRefreshCoordinator.kt`, `@PublicEndpoint`.
- Transport: `res/xml/network_security_config.xml` (dev flavor allows cleartext only in `src/dev`).
- Backup: `res/xml/data_extraction_rules.xml`, `backup_rules.xml`, `allowBackup`.
- Manifest: exported components, permissions, intent filters.
- Config: `app/build.gradle.kts` flavors, `BuildConfig` fields, R8.

## Check

- No secrets in source, `BuildConfig`, resources or logs; Timber only plants a tree in debug.
- Tokens never leave the Keystore-backed store or reach third-party hosts;
  public endpoints carry no Authorization header.
- Staging/prod are HTTPS-only; no trust-all certificates or hostname verifiers.
- Exported components are intentional and validate their input.
- WebViews (if any) disable file access and JavaScript bridges unless required.
- New permissions are justified and requested at the point of use.

Report findings by severity with `file:line`, exploit scenario and fix.
