# Logo alpha-channel verification

Binary metadata was inspected directly from the GitHub blobs on the audit branch.

| Asset | Blob SHA | Format/chunk | Dimensions | Alpha-used flag | Size |
|---|---|---|---:|---|---:|
| `app/src/main/res/drawable-nodpi/yubera_logo_transparent.webp` | `d7d7b7dbe77f1cafee70b79389e1000107827f81` | WebP VP8L | 2125 × 701 | **true** | 236,556 bytes |
| `app/src/main/res/drawable-nodpi/yubera_logo_vertical.webp` | `73678d4373bf2c437c11708979bcd0b0ff2037ac` | WebP VP8L | 1271 × 877 | **true** | 205,874 bytes |

The WebP RIFF/VP8L header was parsed. The alpha-used bit (bit 28 in the
packed VP8L header) is set for both assets. This verifies alpha-channel
availability structurally, not the visual correctness of every logo pixel or
its appearance on a physical display.
