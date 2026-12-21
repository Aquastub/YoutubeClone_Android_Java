# Addon foundation

The app keeps YouTube as a built-in provider. Other video services are optional providers registered through the app's provider registry.

## Current foundation

- `VideoProvider`: Java adapter contract for search, home feeds, channel pages, collections, and provider-approved watch URLs.
- `VideoItem`: normalized metadata with a provider-qualified identity (`providerId:id`) so IDs from different services cannot collide.
- `ProviderCapabilities`: feature flags used by the UI to avoid showing unsupported actions.
- `AddonManifestParser`: validates metadata-only JSON manifests and rejects unknown capabilities and attempts to replace the built-in YouTube provider.
- `AddonRegistry`: loads bundled manifests from `app/src/main/assets/addons` and stores each addon's enabled state.

## Manifest format

Example: `app/src/main/assets/addons/peertube.json`.

Supported capabilities:

- `search`
- `home_feed`
- `channel_pages`
- `collections`
- `in_app_playback`
- `live_streams`

A manifest is descriptive metadata, not executable code. It cannot download or run JavaScript, DEX, native libraries, or arbitrary scripts. Provider adapters are reviewed implementations shipped with the app. Services that do not permit in-app playback should return a provider-approved web URL and use external handoff.

## Current status

This commit establishes the model, adapter contract, manifest validation, local registry, and parser unit tests. It does not yet add a provider implementation, addon-store UI, remote installation, or actual video playback integration. Those are separate steps and must respect each service's official API and playback rules.
