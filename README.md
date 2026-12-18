# ShopVisit

ShopVisit is an offline-first visit log for field agents. Visits are saved to a local Room database immediately, then uploaded through a small in-app fake server when sync can run.

## Run

Open the project in Android Studio and run the `:app` configuration on an Android device or emulator (Android 8.0 / API 26 or newer).

Build the debug APK:

```sh
./gradlew app:assembleDebug
```

Run the local unit tests:

```sh
./gradlew app:testDebugUnitTest
```

## Architecture

The app uses a small three-layer structure:

- `domain` contains the visit model, repository and scheduler interfaces, and use cases. It has no Android or Room dependencies.
- `data` adapts Room rows and SharedPreferences settings to domain interfaces.
- `sync` contains the fake API, sync coordinator, and WorkManager adapter.
- `ui` uses MVI-style immutable screen state, intents, and one-off effects. Composables render state and send intents; ViewModels coordinate use cases.

`AppGraph` is the manual composition root. It creates the Room and WorkManager adapters and passes domain-facing dependencies into the ViewModels and worker. This keeps dependency injection explicit and avoids a framework or extra modules.

## What it does

- Shows visits created on the phone's current local day, newest first, with shop, outcome, optional note, time, and sync status.
- Shows the count of every pending visit, including earlier dates.
- Saves a visit locally before returning to the list. A failed local save leaves the form open with its contents and an error.
- Preserves the form values through rotation.
- Offers manual sync and a persisted “Simulate offline” switch.

## How sync works

Room is the source of truth. Visit IDs are UUIDs generated on the phone. The only stored statuses are `PENDING` and `SYNCED`; a pending row with one or more failures is displayed as “Retrying.” A visit is marked synced only after the API confirms it. Each failure increments that row's attempt count and stores its last error. Other pending rows continue syncing after a failure.

WorkManager runs with a connected-network constraint, exponential backoff, and the unique name `visit-sync`. Save, app start, “Sync now,” and turning simulated offline off all request sync. Normal requests use `APPEND_OR_REPLACE`: a request arriving while a worker is finishing is placed after it and sees any pending visit the finishing worker did not process. “Sync now” and turning simulated offline off cancel and await the existing unique work before adding a fresh request, so they do not inherit an existing backoff delay.

The fake API waits briefly and fails while simulated offline is enabled. It treats the visit UUID as an idempotency key and persists accepted IDs locally so a repeated request (including one after a lost response) does not create a second fake-server record. This is only a local simulation; it does not contact a real backend.

The list query uses the device's local date and timezone. It refreshes when the screen opens and once a minute while the app remains open, and it is refreshed after returning to the app.

## Offline and recovery demo

1. Turn on “Simulate offline.”
2. Log one or more visits. The visit should appear immediately as Pending; unsynced count should increase.
3. Force-stop ShopVisit from Android settings or with `adb shell am force-stop com.rishav.shopvisit`.
4. Reopen the app. The locally saved visit and offline setting should still be present.
5. Turn off “Simulate offline.” A fresh sync is requested.
6. Confirm the visit becomes Synced and the unsynced count decreases.

## Tests

`SyncRunnerTest` covers successful sync, failed attempt recording, later retry success, per-visit failure isolation, and a lost response followed by an idempotent retry. The sync coordinator is a plain class separate from the WorkManager worker so these cases run as local JVM tests.

## Tradeoffs and known limitations

- The fake server and accepted-ID ledger are stored on the same device; they only imitate a server-side idempotency ledger. A real deployment needs a remote API that durably deduplicates requests by UUID.
- The app has one Room schema version and no migrations yet. It does not enable destructive migration; any future schema change must add an explicit migration.
- The UI is intentionally a single list and form with no editing, deletion, filtering, authentication, or real network client.
- The “Simulate offline” setting fails requests in the fake API; WorkManager still observes the device's actual network constraint.

## What I would do next

Replace the fake API with a backend that accepts the UUID as an idempotency key, add migration tests whenever the schema changes, and add an instrumented smoke test for the offline-save/reopen/recovery flow.
