# Changelog

## 1.18.0 — 2026-12-22

- `Webhooks.verifySignature` answers `Missing webhook secret` for a missing, empty, blank or `whsec_`-only secret. Earlier versions already refused an empty one, as `Invalid webhook secret`, and threw on null. Check that your secret is set wherever your webhook handler runs.
- `TrackingLinkRequest` gains `withOrderReference`, `withRecipientName` and `withDisplayName`, which personalise the page, and an empty constructor. `TrackingLinkResponse` returns them. The older constructors keep working.

## 1.17.0 — 2026-12-17

- Individual accounts: people who signed up as "Just me" from a first-party app such as SendGo. `relay.account().get()` returns `kind` (`BUSINESS` or `INDIVIDUAL`; missing from older servers, read it as `BUSINESS`), `limits` (an individual's wallet cap, daily spend and daily deliveries, with today's use, in kobo; null for businesses) and `verification.individual` (where their `phone` and `identity` steps stand). New records `Account.Limits`, `Account.LimitsToday` and `Account.IndividualVerification`.
- `account.verification.updated` webhook event: an account's verification changed (`developerId`, `kind`, `liveEnabled`, `verification`).
- New error codes, raised as `ApiError` like the rest: `INDIVIDUAL_ACCOUNT`, `INDIVIDUAL_TASK_TYPE_NOT_ALLOWED`, `INDIVIDUAL_WALLET_ONLY`, `DAILY_LIMIT_REACHED` and `WALLET_LIMIT_REACHED`. Business accounts never get them.

## 1.16.0 — 2026-11-23

- `account().get()`: the key's account: whether live keys work (`liveEnabled`), its `verification` (`status`, the profile fields still `missing`, `verifyUrl`) and its tracking page `branding`. Works for a live key before the business is verified, as do the wallet methods.
- `account().updateBranding(UpdateBrandingRequest)` and `account().createLogoUpload(CreateLogoUploadRequest)`: edit the tracking page's name, logo, colour, contacts and store link, the same settings as the dashboard's **Tracking page**. Passing `null` to a setter empties that field. Needs a key with `branding:write`.
- `wallet().get()`, `wallet().listTransactions(ListParams)` and `wallet().listAllTransactions(ListParams)`: the balance live tasks are paid from, and its history, filterable by `type` and `taskId`.
- `wallet().createTopup(CreateTopupRequest, idempotencyKey)` and `wallet().getTopup(topupId)`: top the wallet up through SendRelay's hosted checkout (card, bank transfer or USSD), for a connected app's key with `wallet:topup`. `getTopup` checks with the payment provider first, so it settles a paid top-up without waiting for the webhook.
- `apiKey().revoke()`: revoke the key making the call, for an app someone disconnects.

## 1.15.0 — 2026-11-16

- Errands with work stages: `taskType` ERRAND takes the stage types PURCHASE, PAYMENT, QUEUE, INSPECTION and CUSTOM beside PICKUP and DROPOFF. A stage's errand fields are `Stage.work()` (`Errand.Work`), written at the stage's top level; `Errand.queue`, `purchase`, `payment`, `inspection`, `custom`, `pickup` and `dropoff` build stages, and `Errand.work().with...()` adds fields. See [errands](https://docs.sendrelay.com.ng/errands).
- `withPriceLimit` and `withApprovals` on `CreateRequest` and `QuoteRequest`. An errand `QuoteResponse` has `pricing`, `schedule`, `warnings` and `stages`; `CreateResponse` gains `errand`, `schedule`, `warnings` and `approvals`; `Task` gains `errand`, `approvals` and `priceLimit`.
- `errands().options()`, `tasks().approvals(taskId)`, `tasks().decideApproval(taskId, approvalId, decision)`, `tasks().skipStage(taskId, stageIndex)` and `tasks().viewFile(taskId, fileUrl)`. `UpdateStage` takes `items` and `questions`; `TrackingLinkRequest` takes `canAnswer`. The older constructors keep working.
- Other task types are unchanged.

## 1.14.0 — 2026-11-15

- `tasks().getByExternalId(externalId)`: the task with the `externalId` you gave it at create, as `get` returns it, or null if none has it (`GET /v1/sdk/tasks/by-external-id/{externalId}`). The reference is percent-encoded, so it can hold a slash.

## 1.13.0 — 2026-11-15

- Pooled delivery: taskType `POOLED_DELIVERY` and `window` (`PooledWindowRequest`, with `withWindow(...)`) on `CreateRequest` and `QuoteRequest`. A quote without a window returns `windows()` (`PooledQuoteWindow`): each upcoming wave with its status, times, price range and `quoteId`. Pooled tasks carry `window()` (`PooledWindow`) and their pricing lines gain `kind`, `maxTotal`, `minTotal`, `finalTotal` and `finalAt`. The older constructors still work. See [pooled delivery](https://docs.sendrelay.com.ng/concepts/pooled-delivery).
- `withSimulationOutcome("POOLING_SOLO")` for test pooled deliveries, and the `task.pooling.grouped` and `task.pooling.solo` webhook events.
- `CreateRequest.withDispatch` and `withInsured` now keep `requirePhoto`.
- `BULK_DELIVERY` is refused by create and quote (`TASK_TYPE_RENAMED`); older tasks keep it.

## 1.12.0 — 2026-11-14

- The API no longer accepts `BIKE` as a vehicle type; send `MOTORCYCLE`. A request with `BIKE` now gets a 400, and the presence map no longer returns a `BIKE` count. No code change in the SDK.

## 1.11.0 — 2026-11-09

- `requirements` on `Tasks.Task`, `Tasks.QuoteResponse` and `Presence.Response` (`Tasks.Requirements`): each vehicle SendRelay looks for and the equipment a rider on it needs, for example a box on a motorcycle for food. See [the box a task needs](https://docs.sendrelay.com.ng/concepts/dispatch#the-box-a-task-needs). The records gain a last component.
- `presence().get(latitude, longitude, resolution, filter)` with a `Presence.Filter` (`Presence.Filter.of("FOOD_DELIVERY")`, or every field: `vehicleType`, `hasBox`, `hasRefrigeration`, `hasAirConditioning`, `estimatedWeight`, `estimatedSize`) counts only riders who could take that job. The three-argument `get` is unchanged.

## 1.10.0 — 2026-11-08

- `relay.events().list()` and `listAll()`: the event log, every event for your account and mode, kept for 30 days. `types` filters by event type.
- `relay.tasks().events(taskId)`: every event about one task, oldest first.
- `relay.claims()`: insurance claims on a task, for insured goods lost, stolen or damaged after collection. `get`, `createUpload` (a URL to PUT one photo or PDF to), `file`, `respond` and `withdraw`. Live keys only.
- `relay.webhooks().redeliver(webhookId, new Webhooks.RedeliverRequest(eventId))`: send a logged event to an endpoint again, with the same id.
- `updatedSince` on `Tasks.ListParams` (a new four-argument constructor; the three-argument one still works): tasks changed since a time, in `updatedAt` order, for reconciliation jobs.
- `revision()` and `currency()` on `Task` and `TaskListItem`. Task events carry `data.revision`: apply an event only if it is higher than the revision you stored.
- `tasks().update(...)` and `tasks().trackingLink(...)`. `Stage` gains `contact`, `deliverItems`, `completionCode`, `completionCodeLength`, `arrivedAt` and `waitSeconds` (`withContact`, `withDeliverItems`, `withCompletionCode`); `DispatchRequest.withReadyAt` and `withOnRiderCancel`; `CreateRequest.withRequirePhoto`. Every earlier constructor still works.

## 1.9.0 — 2026-11-06

- Insurance on tasks: `withInsured(false)` on `CreateRequest` and `QuoteRequest` turns it off for that task. It is on by default.
- `insuranceFee` and `insuredValue` on `Pricing` and `QuoteResponse`. The premium is now its own line: VAT applies to it, and fare premiums and the platform fee no longer do.

## 1.8.0 — 2026-11-03

- Keep looking for a rider and scheduled pickups ([dispatch strategies](https://docs.sendrelay.com.ng/tasks/keep-looking-and-scheduling)).
- `Tasks.DispatchRequest` (`immediate()`, `waitForRider(minutes)`, `scheduled(pickupAt, window)`) via `withDispatch` on `QuoteRequest` and `CreateRequest`; the existing constructors still work. `Task.dispatch()` returns the search window.
- `tasks().simulateAdvance(taskId)` (test keys) starts a booking's search now.
- `Tasks.Item` takes an optional `reference`, and `Tasks.Location` optional `countryCode` (ISO 3166-1 alpha-2) and `postalCode`; the existing constructors still work. They are returned on the task when sent, and not used in pricing yet.
- Statuses and webhook event types this version doesn't list arrive as their raw strings. SendRelay will add task statuses (for example for tasks that keep searching for a rider), so treat a status you don't recognise as still in progress.

## 1.7.0 — 2026-10-29

- First release, versioned with the other SendRelay server SDKs (they move together). Matches the shared SDK conformance suite (packages/sdks/conformance).
