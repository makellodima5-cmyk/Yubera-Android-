# Android push notifications

YUBERA uses Firebase Cloud Messaging (FCM) as the transport. Cloudflare remains the sender and delivery queue; the admin notification form and its current in-app/Telegram behavior are unchanged.

## Firebase Android app configuration

Create or select a Firebase project and register an Android app with package name `com.yubera.app`. From the generated `google-services.json`, copy these values into local Gradle properties:

| Gradle property | `google-services.json` value |
|---|---|
| `YUBERA_FIREBASE_APP_ID` | `client[0].client_info.mobilesdk_app_id` |
| `YUBERA_FIREBASE_API_KEY` | `api_key[0].current_key` |
| `YUBERA_FIREBASE_PROJECT_ID` | `project_info.project_id` |
| `YUBERA_FIREBASE_SENDER_ID` | `project_info.project_number` |

Add them to `~/.gradle/gradle.properties` (do not commit the values):

```properties
YUBERA_FIREBASE_APP_ID=1:...
YUBERA_FIREBASE_API_KEY=...
YUBERA_FIREBASE_PROJECT_ID=...
YUBERA_FIREBASE_SENDER_ID=...
```

For GitHub Actions builds, add repository Actions secrets with the same four names. The CI and release workflows pass them to Gradle automatically. The Firebase API key and app ID are client configuration values, not server credentials.

## Cloudflare secrets

Enable the Firebase Cloud Messaging API in the Google Cloud project. Create a service-account JSON key with permission to send FCM messages. Do not commit the JSON key or paste it into source control.

Generate one random encryption secret of at least 32 characters, for example with `openssl rand -base64 48`. Set the exact same value on both Cloudflare Workers:

- `yume-website` using `wrangler.jsonc`
- `yume-web-queue-consumer` using `wrangler.queue.jsonc`

Set the secrets:

```sh
wrangler secret put YUME_PUSH_TOKEN_ENCRYPTION_KEY --config wrangler.jsonc
wrangler secret put YUME_PUSH_TOKEN_ENCRYPTION_KEY --config wrangler.queue.jsonc
wrangler secret put FCM_SERVICE_ACCOUNT_JSON --config wrangler.queue.jsonc
```

Paste the same generated encryption secret into the first two prompts, and the service-account JSON into the third. The FCM service account secret belongs only on the Queue Worker.

## Database migration and rollout

Apply `migrations-clean/0016_yubera_android_push_notifications.sql` to the production `yumedb` D1 database before expecting Android devices to register. The admin notification endpoint intentionally treats this migration as optional: until it is applied, the existing in-app and Telegram channels continue working.

Once the migration and Cloudflare secrets are present, an authenticated Android app registers its FCM token. Admin notifications are then fanned out through the existing Queue Worker. Invalid/expired tokens are deactivated automatically. Logging out removes the current device registration.

Android 13 and later require the user to grant notification permission. If the Firebase values are absent, the app still builds and all existing features continue working, but FCM is not initialized.
