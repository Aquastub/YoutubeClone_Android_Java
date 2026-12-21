# Addon developer guide

## Current contract

The app is Java-first. Provider adapters implement
`devkng.com.blogbite.video.VideoProvider` and declare their supported features
through `ProviderCapabilities`. Video IDs are always scoped to a provider.

The current registry is an in-memory foundation. It does not yet install APKs,
load remote code, persist enabled states, or connect real service APIs. Those
will be added only after package-signature verification and a user-facing
permissions screen exist.

## Manifest example

```json
{
  "id": "org.example.peertube",
  "name": "PeerTube",
  "version": "1.0.0",
  "description": "Search and browse a configured PeerTube instance.",
  "provider": "peertube",
  "capabilities": ["search", "home_feed", "channel_pages", "in_app_playback"],
  "homepage": "https://joinpeertube.org/",
  "privacyPolicy": "https://joinpeertube.org/privacy"
}
```

This JSON is metadata, not executable code. The parser rejects unknown
capabilities and prevents addons from claiming the reserved `youtube` provider
ID. A manifest alone does not grant network access or activate an adapter.

## Capability names

- `home_feed`
- `search`
- `channel_pages`
- `collections`
- `in_app_playback`
- `live_streams`

Only declare capabilities that the adapter really implements. If a service
requires its own app or browser for playback, return its approved watch URL
and leave `in_app_playback` disabled.

## Trust and privacy requirements

- Do not ship arbitrary JavaScript, DEX, native libraries, or scripts for
  runtime execution from an addon repository.
- Any separately distributed adapter package must be signature-verified and
  reviewed before it can be enabled.
- Explain data access and requested capabilities before activation.
- Do not request passwords, authentication cookies, or copied session tokens.
- Use official/documented APIs and provider-approved playback methods.
