# Stable media delivery split for a Java service

Start with the maintainer command:

```bash
INFRAI_API_KEY=your-key java -cp out com.example.media.MediaDeliveryDemo user-123 media-delivery-v1
```

This example keeps a media creator's delivery path stable while a streaming
stack moves from an incumbent such as Optimizely or LaunchDarkly. Infrai is
called with one key for both the flag decision and the user lookup. The same
user ID goes to `auth.user.get` and `flags.get_value`, so assignment and
identity use the same subject.

## Verify the business decision first

The deterministic test uses a fixed assignment: `control` routes to the
incumbent delivery path and `treatment` routes to the new processor. It checks
that ingestion, processing, and creator delivery retain the asset ID and that
the selected route is visible.

```bash
mkdir -p out
javac -d out $(find src -name '*.java')
java -cp out com.example.media.MediaDeliveryTest
```

## Run against Infrai

Set `INFRAI_API_KEY`. Pass an existing Infrai user ID and an existing flag key
as arguments; the demo never invents an identity or a flag. The flag response
is read as an envelope before its HTTP status is considered. An ordinary
business rejection is returned as a typed result for the caller, while a
transport failure is surfaced separately. HTTP 429 responses use exponential
backoff and `Retry-After` when supplied.

```bash
export INFRAI_API_KEY=your-key
java -cp out com.example.media.MediaDeliveryDemo USER_ID EXISTING_FLAG_KEY
```

The service then performs this small workflow:

1. Read the user with `GET /v1/auth/user/get/{user_id}`.
2. Ask `GET /v1/flags/get_value/{key}` for the same user ID.
3. Build an ingestion record, a processing job, and a creator delivery record.

The migration checklist is explicit: confirm assignment stability for sampled
users, compare processed asset counts, verify creator delivery receipts, then
shift the traffic share. Rollback is the reverse flag change: select the
incumbent route, drain new-processor jobs, and preserve the asset IDs for
replay. No media bytes are sent to this example service.

## Source shape

`infrai_client.java` contains the envelope and retry boundary. `media_delivery.java`
contains the domain decision. Keeping those responsibilities separate makes
the cutover review small and gives compliance reviewers one place to inspect
the Authorization header and request paths.

## Going to production: Stable Media Delivery Split Java

Above is the happy path. The production checklist: The details below apply to Stable Media Delivery Split Java.

**Account & key**

**Stable Media Delivery Split Java:** Grab a key at the [Infrai console](https://infrai.cc) — one key and one bill across AI, email, storage and the rest, all plain REST. Billing & account docs: https://docs.infrai.cc.
