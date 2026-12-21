# Unified Video Platform — Architecture

This branch starts the transition from the original Firebase-backed YouTube clone into a multi-provider Android video client.

## Product goals

- Keep the application native Android and Java-first.
- Present videos from enabled providers in one home/search/subscriptions experience.
- Make provider integrations modular, independently enabled, and clearly attributed.
- Keep a consistent app shell while respecting each provider's playback and account rules.
- Keep the core usable without signing into a new app account.

## Provider model

The core app owns navigation, library, search aggregation, playback routing, settings, and addon management. A provider adapter supplies only capabilities it can legitimately support:

- search(query, pageToken)
- getHomeFeed(pageToken)
- getVideoDetails(videoId)
- getRelatedVideos(videoId, pageToken)
- getCollections() / getCollectionItems(collectionId, pageToken)
- getPlayback(videoId) only when the provider explicitly permits an authorized playback handoff or stream.

Each capability is optional. The UI must hide unsupported actions rather than pretending every service supports the same features.

## Addon packaging and trust

Initial addon format: a signed, declarative JSON manifest plus a provider adapter distributed as a separately reviewed Android package or shipped in the app. Do not download and execute arbitrary code, scripts, native libraries, or dex files from untrusted addon sources.

Manifest fields:
- id: reverse-DNS identifier
- name, version, description
- minAppVersion
- provider
- capabilities
- homepage, privacyPolicy, license
- signingKeyFingerprint

The app should verify package signatures, show requested capabilities before enabling an addon, allow disabling/removing addons, and isolate provider data by addon ID. Never ask users to paste passwords or session cookies into addons.

## Playback and service compliance

Use official APIs, documented embed/player SDKs, and provider-authorized playback methods. YouTube metadata/search integration should use the YouTube Data API where configured; playback should use YouTube's permitted player/embed flow. Do not extract protected media URLs, bypass ads/paywalls/DRM, or defeat service access controls. Other providers must follow the same rule and may offer only metadata/search or external-app handoff.

## Core data types

- VideoItem: stable provider ID, provider ID, title, creator, thumbnail URL, duration, published timestamp, description.
- ChannelItem: provider ID, channel ID, display name, avatar, URL.
- Page<T>: items plus opaque next-page token.
- ProviderCapabilities: booleans for feed, search, details, collections, history, playback, account.
- PlaybackRequest: provider ID, video ID, playback mode, optional provider-owned launch URI.

All provider IDs must be namespaced (providerId:videoId) to avoid collisions.

## Initial implementation sequence

1. Inspect and stabilize the legacy Android project and remove unused Firebase dependencies only after tracing existing account flows.
2. Introduce provider interfaces and normalized video models.
3. Build the unified home/search UI using mock provider data.
4. Add addon registry, manifest validation, signature checks, and settings UI.
5. Integrate YouTube through supported API/player surfaces.
6. Add additional providers one at a time, based on their official APIs and playback permissions.

## Non-goals

- No account/session-cookie harvesting.
- No arbitrary remote code execution.
- No DRM, paywall, or advertising circumvention.
- No promise of identical playback features across providers.
