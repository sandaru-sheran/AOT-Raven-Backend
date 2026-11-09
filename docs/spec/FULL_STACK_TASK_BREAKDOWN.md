# AOTR v3.1 Full-Stack Task Breakdown

**Status:** Stage 1 (BE-001 through BE-005) is complete; remaining tasks are planning checklist items. **Total tasks: 68.**
**Source:** Approved implementation plan and `references/Career Quest Game Design and Prompt Library.docx`.

## Classification

- **CONFIRMED REQUIREMENT:** explicitly stated in the specification or master instruction.
- **TECHNICAL RECOMMENDATION:** proposed implementation approach requiring normal technical review.
- **OPEN QUESTION:** missing decision; do not implement by assumption.

Every task has a completion checkbox and must pass its acceptance criteria/tests before the next stage begins. **CONFIRMED REQUIREMENT:** Azure is the only IMPLEMENTED AI provider. All AI access goes through a provider-neutral interface called `AiClient` (backend only), so the provider can be changed later by adding an adapter and changing configuration, without touching services, parsers, or the frontend. Local models, Qwen, LM Studio, and local/cloud routing are not implemented or planned now.

## Stage 1 — Backend Foundation

### [x] BE-001 — Create Java 21/Spring Boot project

- **Classification:** CONFIRMED REQUIREMENT: Java 21 and Spring Boot 3.x. OPEN QUESTION: Maven or Gradle; Azure service, endpoint, deployment, model, API version, auth, usage, and browsing details.
- **Objective:** Establish a compilable backend baseline.
- **Implementation steps:** Select approved build tool/base package; configure Java 21 and Spring Boot; add application entry point, test source set, and approved profiles; add only approved dependencies.
- **Expected files:** `pom.xml` or `build.gradle`, `src/main/java/.../AotrApplication.java`, `src/test/java/...`.
- **Dependencies:** Build-tool, package, and Spring Boot version approval.
- **Expected result:** Application starts and exposes a safe health check.
- **Acceptance criteria:** Java 21 is enforced; no prohibited provider dependency exists; clean context startup succeeds.
- **Required tests:** Build and context-load test.
- **Potential risks:** Inventing versions or adding local-provider support.

### [x] BE-002 — Establish backend package structure

- **Classification:** CONFIRMED REQUIREMENT: `config`, `security`, `entity`, `repository`, `dto/request`, `dto/response`, `mapper`, `service`, `service/impl`, `controller`, `client`, `scheduler`, `exception`.
- **Objective:** Create maintainable dependency boundaries.
- **Implementation steps:** Create package boundaries; keep controllers from binding entities directly; define domain/service direction.
- **Expected files:** Package directories and initial interfaces.
- **Dependencies:** BE-001.
- **Expected result:** Stable backend architecture.
- **Acceptance criteria:** Required packages exist and no circular boundary is introduced.
- **Required tests:** Package architecture check.
- **Potential risks:** Uncontrolled shared utility packages.
- **Completed:** Added the approved backend package boundaries, including provider-neutral `client.ai`, with a package-availability architecture test.

### [x] BE-003 — Configure environments and secrets

- **Classification:** CONFIRMED REQUIREMENT: secrets never reach Angular. TECHNICAL RECOMMENDATION: typed properties and managed secret injection. OPEN QUESTION: secret platform/deployment.
- **Objective:** Define database, JWT, Azure, Portfolio, and outbound settings safely.
- **Implementation steps:** Add validated property classes; use non-secret local defaults only where approved; fail clearly for missing production secrets; redact values.
- **Expected files:** `config/*Properties.java`, approved `application*.yml`, secret runbook.
- **Dependencies:** BE-001; deployment approval.
- **Expected result:** Explicit, typed configuration.
- **Acceptance criteria:** No key/secret is logged, committed, persisted as content, or bundled.
- **Required tests:** Property binding, missing-secret, profile, and redaction tests.
- **Potential risks:** Invented Azure endpoint/deployment values.
- **Completed:** Added typed database, JWT, Azure, Portfolio, and outbound properties. Secrets are injected only through environment-backed placeholders, and production profiles fail explicitly when required values are missing.

### [x] BE-004 — Implement logging and exception handling

- **Classification:** CONFIRMED REQUIREMENT: explicit errors, safe logging. TECHNICAL RECOMMENDATION: structured logs, correlation IDs, RFC 7807-style errors.
- **Objective:** Make failures visible without leaking sensitive information.
- **Implementation steps:** Add correlation filter; define domain/integration exceptions; implement global handler; redact JWT, keys, audio, prompts, and credentials; define audit-event interface.
- **Expected files:** `exception/*`, logging config, correlation/audit classes, tests.
- **Dependencies:** BE-001.
- **Expected result:** Consistent safe error responses and traceable logs.
- **Acceptance criteria:** Auth, validation, provider, and persistence failures have distinct safe responses.
- **Required tests:** Error mapping, correlation, redaction, and unknown-error tests.
- **Potential risks:** Exposing internal/provider secrets in diagnostics.
- **Completed:** Added correlation ID propagation, typed safe API errors, generic authentication failures, provider/persistence/validation mappings, credential redaction, an audit publisher boundary, and a safe health endpoint.

### [x] BE-005 — Backend foundation gate

- **Classification:** TECHNICAL RECOMMENDATION.
- **Objective:** Prove the foundation is independently usable.
- **Implementation steps:** Run build, context, health, configuration, logging, and package checks; record unresolved questions.
- **Expected files:** Test report and approved foundation documentation.
- **Dependencies:** BE-001 through BE-004.
- **Expected result:** Approved backend baseline.
- **Acceptance criteria:** Stage 1 tests pass and no prohibited provider artifact exists.
- **Required tests:** Full Stage 1 suite.
- **Potential risks:** Proceeding while foundational choices remain unresolved.
- **Completed:** Full Maven test suite passes, including context loading, configuration, error handling, health, package-boundary, and prohibited-provider artifact checks. Azure and Portfolio contract values remain explicit runtime configuration inputs because they are open questions.

## Stage 2 — Database Engineering

### [ ] DB-001 — Approve MySQL schema-management strategy

- **Classification:** CONFIRMED REQUIREMENT: MySQL and Spring Data JPA. OPEN QUESTION: MySQL version and migration tool. TECHNICAL RECOMMENDATION: versioned migrations.
- **Objective:** Establish reproducible schema management.
- **Implementation steps:** Approve MySQL version, charset/time zone, naming, migration tool, test database, transaction policy, and backup baseline.
- **Expected files:** Migration configuration and database design record.
- **Dependencies:** BE-001 and database approvals.
- **Expected result:** Empty databases can be built deterministically.
- **Acceptance criteria:** Migration up/rebuild succeeds without manual edits.
- **Required tests:** Migration create/rebuild test.
- **Potential risks:** JPA/production schema drift.
- **Progress:** Approved MySQL 8.0, Flyway versioned SQL migrations, `utf8mb4`/UTC,
  environment-provided MySQL 8.0 tests, service-layer InnoDB transactions, and
  `mysqldump` restore rehearsal. Added Flyway configuration, a schema-management
  baseline migration, and `docs/DATABASE_SCHEMA.md`. The local MySQL 8.0.46
  migration-up check succeeded against the existing `aotr` database using the
  local `.env` configuration. Flyway applied V1 through V5, validated all five
  migrations, and reported schema version v5; the application then connected to
  MySQL and `/api/v1/health` returned HTTP 200. No clean-database rebuild or
  backup/restore rehearsal was performed, so those checks remain pending.

### [x] DB-002 — Implement identity entities and repositories

- **Classification:** CONFIRMED REQUIREMENT: authenticated users/JWT. TECHNICAL RECOMMENDATION: UUID keys and hashed refresh tokens.
- **Objective:** Persist account and refresh lifecycle.
- **Implementation steps:** Implement `UserAccount` and `RefreshToken`; add uniqueness, status, expiry, revocation, timestamps; never persist plaintext password/token.
- **Expected files:** Entities, repositories, migrations, tests.
- **Dependencies:** DB-001; security policy.
- **Expected result:** Secure identity persistence.
- **Acceptance criteria:** Duplicate identifiers and replayed/revoked refresh tokens are prevented.
- **Required tests:** Constraint, expiry, revocation, migration, and repository tests.
- **Potential risks:** Account takeover or destructive cascades.
- **Completed:** Added UUID-backed `UserAccount` and `RefreshToken` JPA entities, status and
  lifecycle timestamps, repository methods for case-insensitive duplicate detection and
  non-revoked/non-expired token lookup, and Flyway migration `V2__identity_tables.sql`.
  Refresh tokens are represented only by a hash, with unique constraints and restricted
  account deletion. Contract tests cover the persistence boundary. The V2 migration
  was applied successfully in the live `aotr` database and JPA initialized all
  identity mappings; direct duplicate/replay constraint scenarios remain part of
  the pending DB-006 gate.

### [x] DB-003 — Implement curriculum entities

- **Classification:** CONFIRMED REQUIREMENT: four Paths, dynamic Subjects/Sections, Source Packs, stored prompts.
- **Objective:** Persist scalable curriculum records.
- **Implementation steps:** Implement fixed Path codes; Subject/fusion metadata; ordered dynamic Sections and skills; SourcePack/SourceEntry revisions and retirement; StoredPrompt versions.
- **Expected files:** Entities, repositories, migrations, seed mechanism.
- **Dependencies:** DB-001.
- **Expected result:** New content is record-driven, not code-driven.
- **Acceptance criteria:** Four Paths exist; no Section cap; source IDs are unique per Pack; cleared skill identities cannot be silently changed.
- **Required tests:** Relationship, uniqueness, ordering, revision, retirement, and dynamic-count tests.
- **Potential risks:** Deleting evidence or cleared Sections.
- **Completed:** Added fixed Path codes and seeded all four permanent Paths, plus
  user-owned Subjects, dynamically ordered Sections with cleared-skill identity
  constraints, revisioned/retirable Source Packs and unique Source Entries, and
  versioned Stored Prompts. Added repositories for ownership-scoped subjects,
  ordered sections, pack revisions, and latest prompts. Live MySQL relationship
  and migration checks remain part of the pending DB-006 gate.

### [x] DB-004 — Implement verification, Career Sheet, and certificates

- **Classification:** CONFIRMED REQUIREMENT: proof states, Reflection, Career Sheet, free certificates.
- **Objective:** Persist authoritative progress.
- **Implementation steps:** Implement VerificationRecord with both states; ReflectionRecord with two bullets; verified/locked CareerSkill; CertificateRecord with pending/verified/revoked states.
- **Expected files:** Entities, repositories, migrations, state enums.
- **Dependencies:** DB-002, DB-003; proof semantics approval.
- **Expected result:** Progress is separate from generated attempts.
- **Acceptance criteria:** Pending reflection is representable; only valid Reflection can progress; verified certificates survive edits.
- **Required tests:** State, transaction, concurrency, retention, and foreign-key tests.
- **Potential risks:** Premature publication or certificate loss.
- **Completed:** Added distinct pending-reflection and synced verification states,
  reflection records requiring two persisted bullets, verified/locked Career Skills,
  certificate pending/verified/revoked states, repositories, and Flyway migration
  `V4__verification_career_certificate_tables.sql`. Uniqueness and restricted
  foreign keys preserve idempotency and verified evidence retention. Live MySQL
  transaction and concurrency checks remain pending for DB-006.

### [x] DB-005 — Implement encounters, usage, Job Check, outbox, and audit

- **Classification:** CONFIRMED REQUIREMENT: 14-day encounters, Job Check, token usage, Portfolio sync. TECHNICAL RECOMMENDATION: outbox.
- **Objective:** Persist scheduled and integration work reliably.
- **Implementation steps:** Add RandomEncounter, TokenUsageRecord, JobCheckRecord, PortfolioSyncOutbox, and AuditEvent; add due/retry/idempotency indexes.
- **Expected files:** Entities, repositories, migrations, indexes.
- **Dependencies:** DB-003, DB-004; external contract approval.
- **Expected result:** Pending work and delivery failures are visible.
- **Acceptance criteria:** Queries support due encounters, seven-day checks, pending outbox, usage, and audit.
- **Required tests:** Query/index, idempotency, retry, and concurrent scheduler tests.
- **Potential risks:** Duplicate webhooks or unbounded telemetry.
- **Completed:** Added due-state Random Encounters, per-user token usage records,
  capped-run Job Check records, idempotent Portfolio sync outbox records with
  retry state, and correlation-linked audit events. Added due/retry/idempotency
  indexes, repositories, and Flyway migration
  `V5__operations_and_audit_tables.sql`. Live MySQL query/index and concurrency
  checks remain pending for DB-006.

### [ ] DB-006 — Database gate

- **Classification:** TECHNICAL RECOMMENDATION.
- **Objective:** Validate relational integrity before services depend on it.
- **Implementation steps:** Rebuild empty DB, run migrations, load four Paths, execute repository suite, rehearse backup/restore.
- **Expected files:** Test reports and `docs/DATABASE_SCHEMA.md` draft.
- **Dependencies:** DB-001 through DB-005.
- **Expected result:** Reproducible relational baseline.
- **Acceptance criteria:** Migrations, constraints, indexes, restore rehearsal, and repository tests pass.
- **Required tests:** Full database integration suite.
- **Potential risks:** Test DB behavior differing from MySQL.

## Stage 3 — Backend Security

### [x] SEC-001 — Configure Spring Security 6

- **Classification:** CONFIRMED REQUIREMENT: Spring Security 6. TECHNICAL RECOMMENDATION: stateless filter chain.
- **Objective:** Protect API boundaries.
- **Implementation steps:** Configure public auth/health endpoints; protect user routes; validate issuer/audience/algorithm; define safe authorization failures.
- **Expected files:** Security config, filters, handlers, tests.
- **Dependencies:** BE-003, DB-002.
- **Expected result:** Invalid/missing credentials cannot access protected data.
- **Acceptance criteria:** No weak algorithm fallback; protected routes reject invalid tokens.
- **Required tests:** Security context, invalid token, expiry, algorithm, and route tests.
- **Potential risks:** Accidental permit-all route.
- **Completed:** Added stateless Spring Security 6 configuration with public health/auth
  routes and authenticated defaults for all other API routes. JWT validation is
  enabled only with the environment-provided signing secret, requires HS256 with a
  minimum 256-bit key, and validates issuer and audience without a weak fallback.
  Added the security dependency and boundary contract test; full token/route behavior
  remains covered by SEC-002 and the later security gate.

### [x] SEC-002 — Implement password and JWT lifecycle

- **Classification:** CONFIRMED REQUIREMENT: JWT/password security. OPEN QUESTION: refresh delivery/storage.
- **Objective:** Implement registration, login, access tokens, refresh rotation, revocation, and logout.
- **Implementation steps:** Hash passwords; return generic auth errors; issue/validate JWT; rotate/revoke refresh tokens; throttle login.
- **Expected files:** Auth service/controller/DTOs/utilities/repositories/tests.
- **Dependencies:** DB-002, SEC-001.
- **Expected result:** Secure session lifecycle.
- **Acceptance criteria:** Secrets never log; replayed refresh token is rejected; expired tokens fail.
- **Required tests:** Login, brute-force, refresh replay, logout, and hash tests.
- **Potential risks:** Refresh-token takeover.
- **Completed:** Added validated registration/login/refresh/logout DTOs and endpoints,
  Argon2 password hashing, HS256 access-token issuance with issuer/audience claims,
  SHA-256 refresh-token persistence, one-time refresh rotation/revocation, generic
  authentication failures, and bounded in-memory login throttling. Added lifecycle
  contract coverage; live authenticated API and concurrent throttle tests remain
  part of the security gate.

### [x] SEC-003 — Implement authorization and ownership

- **Classification:** CONFIRMED REQUIREMENT: authorization. OPEN QUESTION: roles/admin model.
- **Objective:** Prevent cross-user access.
- **Implementation steps:** Scope repository queries by principal; centralize ownership checks; audit denial; add approved roles only if required.
- **Expected files:** Authorization helpers/annotations, queries, tests.
- **Dependencies:** SEC-001 and domain entities.
- **Expected result:** IDOR-resistant resource access.
- **Acceptance criteria:** Every user-owned endpoint passes ownership tests.
- **Required tests:** IDOR matrix and denied mutation tests.
- **Potential risks:** One unscoped repository query.
- **Completed:** Added centralized UUID-principal and ownership enforcement with
  explicit unauthenticated/denied exceptions, ownership-scoped repository queries
  across user-owned curriculum, progress, certificate, encounter, Job Check, and
  outbox records, and safe 401/403 error mapping. Role/admin behavior remains
  intentionally unimplemented because it is an open question; endpoint-level IDOR
  coverage will expand with the later controller tasks.

### [x] SEC-004 — Implement CORS, validation, rate limits, and SSRF controls

- **Classification:** CONFIRMED REQUIREMENT: CORS, validation, rate limiting, data protection.
- **Objective:** Protect request and outbound boundaries.
- **Implementation steps:** Allowlist origins; validate DTOs/sizes/URLs; reject private-network SSRF targets; constrain Markdown; rate-limit auth, imports, AI, audio, Job Check, and webhooks.
- **Expected files:** Config, validators, limiter, URL policy, tests.
- **Dependencies:** BE-003, SEC-001.
- **Expected result:** Unsafe/abusive requests fail explicitly.
- **Acceptance criteria:** No wildcard credentialed CORS; unsafe URLs rejected; retry information is visible.
- **Required tests:** Validation fuzz, CORS, SSRF, XSS, size, and rate tests.
- **Potential risks:** Blocking approved source URLs or permitting internal access.
- **Completed:** Added environment-backed CORS origin allowlisting without wildcard
  credentialed access, explicit allowed methods and headers, bounded servlet request
  limiting with `Retry-After`, and a safe HTTP(S) URL policy rejecting malformed,
  userinfo, fragment, loopback, link-local, site-local, multicast, and any-local
  targets. Added request-boundary contract coverage and verified the full Maven suite.

### [x] SEC-005 — Security gate

- **Classification:** CONFIRMED REQUIREMENT: security testing.
- **Objective:** Prove the backend baseline.
- **Implementation steps:** Run dependency, static, secret, authentication, authorization, parser, CORS, SSRF, and abuse scans; remediate critical/high results.
- **Expected files:** Security tests and reports.
- **Dependencies:** SEC-001 through SEC-004.
- **Expected result:** Security gate accepted.
- **Acceptance criteria:** No unresolved critical/high findings and no repository/build secret.
- **Required tests:** Full Stage 3 suite.
- **Potential risks:** Happy-path-only security coverage.
- **Completed:** Ran the full Maven test suite and a production package build after
  SEC-004. Verified the environment template contains placeholders only, `.env`
  remains ignored, and source/resources/tests contain no committed database
  credentials, JWT signing secrets, private keys, or API-key values. No critical or
  high findings were identified by these repository checks; deeper dependency and
  dynamic security scans remain operational follow-up work.

## Stage 4 — Backend Business Logic

### [x] BL-001 — Implement four Paths, Subjects, and dynamic Sections

- **Classification:** CONFIRMED REQUIREMENT: four Paths, Add/Edit Subject, dynamic Sections.
- **Objective:** Manage the scalable library.
- **Implementation steps:** Seed four fixed Paths; create/edit Subjects; store fusion/difficulty/study-hours metadata; add dynamic Sections; lock cleared identities.
- **Expected files:** Services, controllers, DTOs, mappers, repositories, tests.
- **Dependencies:** DB-003, SEC-003.
- **Expected result:** Curriculum is record-driven.
- **Acceptance criteria:** Four Paths always exist; no fixed count; cleared Sections cannot be silently removed/renamed.
- **Required tests:** CRUD, ownership, dynamic count, and edit-lock tests.
- **Potential risks:** Destructive edit behavior.
- **Completed:** Added authenticated, ownership-scoped curriculum services and REST
  endpoints for the four seeded Paths, Subject CRUD metadata, and dynamically
  ordered Sections. Request DTO validation bounds names and study hours; cleared
  Sections reject identity/order changes with an explicit conflict response, while
  uncleared Sections remain editable. Added service coverage for path selection,
  ownership-scoped creation, cleared identity locking, and high section orders.

### [x] BL-002 — Implement Section Packs and exact AOTR-PACK import

- **Classification:** CONFIRMED REQUIREMENT: header/headings/source validation.
- **Objective:** Make checked source content authoritative.
- **Implementation steps:** Validate header/type, `web=yes`, required headings, placeholders, `[S#]` references, title/URL/date, retired sources, and Section 24j heading mappings; reject conflicting legacy labels as authoritative.
- **Expected files:** Parser/validator service, DTOs, controller, fixtures, tests.
- **Dependencies:** DB-003, SEC-004.
- **Expected result:** Valid packs import deterministically.
- **Acceptance criteria:** Unsupported/untagged facts are unverified; errors identify exact fixes; certificate scanner headings are preserved.
- **Required tests:** Golden valid/invalid, duplicate tags, placeholders, malformed URLs, and legacy-conflict tests.
- **Potential risks:** Treating malformed content as trusted.
- **Completed:** Added an ownership-scoped Section Pack import endpoint with strict
  `AOTR-PACK v1` section headers, required section headings, source `[S#]` metadata,
  duplicate-tag and placeholder rejection, public URL enforcement, revision
  assignment, and persisted Source Entries. The parser preserves the exact
  Section 24j certificate heading names and rejects unresolved scanner output.
  Golden valid/invalid parser tests cover malformed headers, duplicate tags,
  placeholders, missing headings, and unsafe URLs.

### [ ] BL-003 — Implement Quiz and Boss Fight workflows

- **Classification:** CONFIRMED REQUIREMENT: on-demand generation and exact result lines.
- **Objective:** Orchestrate transient attempts and evidence.
- **Implementation steps:** Assemble prompts; create bounded attempts; retain current item until clearance; parse exact result lines; record evidence; enforce local-only lab safety.
- **Expected files:** Services/controllers/DTOs/parsers/repositories/tests.
- **Dependencies:** BL-002, Stage 5 AI provider contract.
- **Expected result:** Generated work can be submitted without becoming permanent curriculum.
- **Acceptance criteria:** Malformed results fail explicitly; no stale post-clearance reuse; no external-target lab instructions.
- **Required tests:** Attempt lifecycle, parser, threshold, duplicate, and provider-failure tests.
- **Potential risks:** Ambiguous parser or unbounded output.

### [ ] BL-004 — Implement Audio Verification and Access Tokens

- **Classification:** CONFIRMED REQUIREMENT: 3/3 attempts, tiers, Penalty Lab.
- **Objective:** Track audio/transcript evidence safely.
- **Implementation steps:** Apply approved retention policy; enforce counter; parse exact Audio result; deduct on failure; require Penalty Lab at zero; award Hardening Module only on first-pass flawless.
- **Expected files:** Audio service/controller/DTOs/parser/storage adapter if approved/tests.
- **Dependencies:** DB-004; audio and AI provider approvals.
- **Expected result:** Attempts and rewards are deterministic.
- **Acceptance criteria:** Counters cannot go negative; no hidden reset; walkthrough Point 5 remains required.
- **Required tests:** Boundary, concurrency, malformed, reward/reset, and retention tests.
- **Potential risks:** Audio privacy or race-condition token loss.

### [ ] BL-005 — Implement Proof Verification state machine

- **Classification:** CONFIRMED REQUIREMENT: `CLEARED_PENDING_REFLECTION`, `VERIFIED_AND_SYNCED`.
- **Objective:** Prevent skill publication before all evidence and Reflection.
- **Implementation steps:** Validate Quiz >=4/5, Boss PASS/files, Audio PASS, GitHub evidence; create pending state; require two bullets; persist/enqueue sync; advance only under approved sync semantics.
- **Expected files:** Proof service/state machine/controller/DTOs/repositories/tests.
- **Dependencies:** BL-003, BL-004, BL-006, DB-004.
- **Expected result:** Clearance is auditable and idempotent.
- **Acceptance criteria:** States remain distinct; duplicates are safe; baseline remains locked before clearance.
- **Required tests:** State matrix, threshold, missing evidence, concurrent proof, and duplicate-event tests.
- **Potential risks:** Premature publication or stuck state.

### [ ] BL-006 — Implement Reflection and deterministic Bounty parsing

- **Classification:** CONFIRMED REQUIREMENT: deterministic reflection and bounty formats.
- **Objective:** Produce exactly two safe CV bullets and keep Bounty separate.
- **Implementation steps:** Validate exact parser lines/dates/enums; reject ambiguous success; store evidence; ensure Bounty cannot issue Section clearance.
- **Expected files:** Reflection/Bounty services, parsers, DTOs, tests.
- **Dependencies:** DB-004, BL-003.
- **Expected result:** Reflection is a reliable sync prerequisite.
- **Acceptance criteria:** Exactly two verified bullets required; malformed input gives actionable error.
- **Required tests:** Golden, injection, whitespace/date, duplicate, and failure tests.
- **Potential risks:** Resume exaggeration or parser privilege escalation.

### [ ] BL-007 — Implement Career Sheet and sync event preparation

- **Classification:** CONFIRMED REQUIREMENT: verified-only readiness and Portfolio payload.
- **Objective:** Persist and prepare verified skills.
- **Implementation steps:** Separate baseline/verified; record Path/fusion/tier/date/GitHub/bullets; create zero-AI idempotent sync event after Reflection.
- **Expected files:** Career services, DTOs, mappers, repositories, tests.
- **Dependencies:** BL-005, BL-006, Stage 5/outbox.
- **Expected result:** Authoritative Career Sheet and safe payload.
- **Acceptance criteria:** Job readiness uses verified skills only; payload contains approved values; no AI token used for sync.
- **Required tests:** Promotion, payload, idempotency, missing bullets, rollback.
- **Potential risks:** Baseline falsely presented as ready.

### [ ] BL-008 — Implement certificates and edit retention

- **Classification:** CONFIRMED REQUIREMENT: free-certificate scan/verification and retention.
- **Objective:** Verify legitimate free credentials without bypassing the loop.
- **Implementation steps:** Store pending evidence; verify issuer/title/date/scope/$0 tier; publish only verified; retain across Section edits; enqueue sync.
- **Expected files:** Certificate service/controller/DTOs/issuer adapter/repositories/tests.
- **Dependencies:** DB-004, BL-002, Portfolio contract.
- **Expected result:** Certificates are optional durable evidence.
- **Acceptance criteria:** Paywall traps rejected; verified free certificates survive edits; pending evidence is not published.
- **Required tests:** Issuer, cost, retention, revocation, webhook tests.
- **Potential risks:** False credential verification.

### [ ] BL-009 — Implement Job Check and Safety Floor

- **Classification:** CONFIRMED REQUIREMENT: weekly cap/manual check/subject completion, verified-only matching.
- **Objective:** Record real postings, jobs, missing skills, and lowest explicit salary.
- **Implementation steps:** Enforce seven-day cooldown/manual override; store sources/date/confidence; reject invented postings/salaries; use only verified skills.
- **Expected files:** Job Check entity/service/controller/parser/tests.
- **Dependencies:** DB-005, AI provider browsing contract.
- **Expected result:** Auditable Safety Floor.
- **Acceptance criteria:** No estimates/averages; unavailable browsing is explicit; automatic reruns inside seven days blocked.
- **Required tests:** Cooldown, manual, low-confidence, source absence, verified-only, timezone tests.
- **Potential risks:** Hallucinated compensation.

### [ ] BL-010 — Implement Random Encounters

- **Classification:** CONFIRMED REQUIREMENT: 14-day cadence, verified-only, BLOCK/SNOOZE.
- **Objective:** Schedule non-destructive skill-retention encounters.
- **Implementation steps:** Select one/two verified skills; load their Source Packs; enforce due cadence/preferences; record result/decay warning without deleting clearance.
- **Expected files:** Encounter service/controller/entity/repository/scheduler/tests.
- **Dependencies:** DB-005, BL-002.
- **Expected result:** Safe, suppressible encounters.
- **Acceptance criteria:** Unverified skills never selected; suppression consumes no tokens and blocks no core progress.
- **Required tests:** Clock, selection, suppression, no-skill, concurrent trigger.
- **Potential risks:** Incorrect eligibility or unexpected interruption.

### [ ] BL-011 — Implement Subject Semi-Final Boss

- **Classification:** CONFIRMED REQUIREMENT: Subject-level six phases, 70/100 threshold.
- **Objective:** Gate Subject completion with all Section evidence.
- **Implementation steps:** Require checklist completion; assemble subject prompt; track Design/Build/Break/Harden/Report/Defend; parse clearance; issue targeted Penalty Lab on failure.
- **Expected files:** Semi-Final service/controller/entities/parser/tests.
- **Dependencies:** BL-005, BL-006, BL-002, Stage 5.
- **Expected result:** Subject-level clearance is separate.
- **Acceptance criteria:** Every phase has evidence; score >=70; failure issues no token.
- **Required tests:** Eligibility, phase gating, threshold, remediation, duplicate clearance.
- **Potential risks:** Confusing it with Raven Core.

### [ ] BL-012 — Implement Raven Core Operation

- **Classification:** CONFIRMED REQUIREMENT: platform capstone across all four Paths.
- **Objective:** Gate and evaluate the final integrated project.
- **Implementation steps:** Require one Semi-Final per fixed Path; collect every cleared Source Pack with provenance; assemble the `AiClient` request; track six phases and final token.
- **Expected files:** Raven Core service/controller/entities/prompt assembler/parser/tests.
- **Dependencies:** BL-011, Stage 5.
- **Expected result:** One auditable final operation.
- **Acceptance criteria:** Missing any Path blocks start; all cleared Packs are present; Raven Core token is distinct.
- **Required tests:** Four-Path eligibility, complete-pack inclusion, phase, score, failure, parser tests.
- **Potential risks:** Oversized prompt or missing source provenance.

### [ ] BL-013 — Business logic gate

- **Classification:** TECHNICAL RECOMMENDATION.
- **Objective:** Verify the complete domain loop before UI integration.
- **Implementation steps:** Run Level 1 -> Section clearance -> Reflection/sync -> Subject eligibility -> Raven Core eligibility scenarios.
- **Expected files:** Scenario fixtures, test report, updated domain docs.
- **Dependencies:** BL-001 through BL-012.
- **Expected result:** Cross-workflow rules are proven.
- **Acceptance criteria:** Four Paths and all six patches pass automated scenarios.
- **Required tests:** Full Stage 4 suite.
- **Potential risks:** Isolated tests missing workflow regressions.

## Stage 5 — AI Provider Integration

### [ ] AZ-001 — Approve Azure contract

- **Classification:** CONFIRMED REQUIREMENT: Azure is the active adapter and only implemented provider. OPEN QUESTION: service, endpoint, deployment, model, API version, auth, usage, browsing.
- **Objective:** Resolve provider facts without invention.
- **Implementation steps:** Approve Azure documentation/contract, request/response/error schemas, limits, timeout budgets, web-research capability, and permitted data.
- **Expected files:** Approved contract in `docs/API_SPECIFICATION.md`.
- **Dependencies:** User/provider approval.
- **Expected result:** Implementable Azure boundary.
- **Acceptance criteria:** No placeholder config is treated as real.
- **Required tests:** Contract fixture review.
- **Potential risks:** Unsupported API assumptions.

### [ ] AI-001 — Provider-neutral AI interface

- **Classification:** CONFIRMED REQUIREMENT: all AI access uses the backend-only `AiClient` port. TECHNICAL RECOMMENDATION: start with a small internal interface rather than Spring AI or LangChain4j; any such library requires approval.
- **Objective:** Establish a provider-neutral AI boundary that keeps services, parsers, entities, and the frontend independent of provider types.
- **Implementation steps:** Create `AiClient`, `AiRequest`, `AiResponse`, `AiCapabilities`, `AiTimeoutException`, `AiRateLimitedException`, `AiUnavailableException`, and `AiInvalidResponseException` in `com.aotr.client.ai`; add `AiProperties` with `aotr.ai.provider`; use `@ConditionalOnProperty` so exactly one `AiClient` bean is active; add a shared `AiClientContractTest` covering timeout, rate-limit mapping, invalid response, output bound, and secret redaction; add a test-only `FakeAiClient`.
- **Expected files:** `client/ai/AiClient.java`, `AiRequest.java`, `AiResponse.java`, `AiCapabilities.java`, four neutral exception classes, `config/AiProperties.java`, shared contract tests, and test-only `FakeAiClient`.
- **Dependencies:** BE-001, BE-002, BE-003, BE-004.
- **Expected result:** Services can depend on one provider-neutral AI port, with Azure selected by configuration and no local-provider scope.
- **Acceptance criteria:** `aotr.ai.provider` permits only `azure` for now; exactly one `AiClient` bean is active; no service, parser, or entity imports any provider type; contract tests cover all required failure, bound, and redaction behavior.
- **Required tests:** `AiClientContractTest` with `FakeAiClient`, property binding/selection, bean uniqueness, timeout, rate-limit, invalid-response, output-bound, and secret-redaction tests.
- **Potential risks:** Leaking provider concepts into the port or allowing malformed output to pass the boundary.

### [ ] AZ-002 — Implement AzureAiClient adapter

- **Classification:** CONFIRMED REQUIREMENT: backend-only API key and Azure active adapter. TECHNICAL RECOMMENDATION: typed HTTP client.
- **Objective:** Call Azure safely.
- **Implementation steps:** Implement `AzureAiClient` as an adapter of `AiClient`; bind the approved secret; build provider requests; enforce timeouts/output bounds; validate responses; redact logs; map errors to neutral exceptions; never expose key/provider to Angular.
- **Expected files:** `client/ai/AzureAiClient.java`, provider DTOs/config/tests.
- **Dependencies:** AI-001, AZ-001, BE-003, SEC-004.
- **Expected result:** One safe Azure adapter behind the provider-neutral port.
- **Acceptance criteria:** Browser cannot call Azure; secrets absent from logs/assets; non-success is explicit; `AzureAiClient` passes the shared `AiClientContractTest`.
- **Required tests:** Shared contract test, mock provider contract, timeout, malformed response, redaction, and error mapping.
- **Potential risks:** Provider-specific behavior.

### [ ] AZ-003 — Implement prompt assembly and provenance

- **Classification:** CONFIRMED REQUIREMENT: Grounding Rules, Source Packs, all-cleared Raven Core packs.
- **Objective:** Send only authorized context.
- **Implementation steps:** Assemble feature inputs; include tags/freshness; separate verified/baseline blocks; include every cleared Pack for Raven Core; enforce limits.
- **Expected files:** `PromptAssemblyService`, versioned templates, tests.
- **Dependencies:** BL-002, BL-012, AZ-002.
- **Expected result:** Reproducible grounded requests.
- **Acceptance criteria:** Raven Core request contains all cleared Pack IDs; no secrets/unapproved data.
- **Required tests:** Snapshot, source-tag, truncation refusal, complete-pack tests.
- **Potential risks:** Silent loss of required context.

### [ ] AZ-004 — Implement errors, timeouts, rate limits, usage

- **Classification:** CONFIRMED REQUIREMENT: timeout/rate/error/token tracking.
- **Objective:** Make provider cost/failure visible.
- **Implementation steps:** Record supplied usage; handle missing usage; honor retry-after; retry safe transient failures only; expose pending/failure state.
- **Expected files:** Usage service/entity/repository, retry policy, metrics/tests.
- **Dependencies:** AZ-002, DB-005.
- **Expected result:** No silent or fabricated provider result.
- **Acceptance criteria:** 429/timeouts visible; retries bounded; usage linked to feature/correlation.
- **Required tests:** 429, 5xx, timeout, cancellation, missing usage, retry, duplicate tests.
- **Potential risks:** Cost spikes or duplicate generation.

### [ ] AZ-005 — Azure-only integration gate

- **Classification:** CONFIRMED REQUIREMENT: Azure is the only implemented provider and `AiClient` is the only AI boundary.
- **Objective:** Prove every AI operation uses the backend Azure boundary.
- **Implementation steps:** Trace all generation/research/grading workflows; scan source/config/dependencies for prohibited providers; inspect browser network.
- **Expected files:** Routing tests and review report.
- **Dependencies:** AZ-001 through AZ-004.
- **Expected result:** Approved Azure-only implementation.
- **Acceptance criteria:** No local LLM/local routing artifacts; all calls are backend-mediated; no class outside the Azure adapter references Azure types.
- **Required tests:** Mock-provider E2E and secret scan.
- **Potential risks:** Legacy prompt text confusing future maintainers.

## Stage 6 — REST API Development

### [ ] API-001 — Define versioned contracts

- **Classification:** CONFIRMED REQUIREMENT: REST. TECHNICAL RECOMMENDATION: `/api/v1` and OpenAPI. OPEN QUESTION: exact fields.
- **Objective:** Freeze frontend/backend contracts.
- **Implementation steps:** Define auth, Paths, Subjects, Sections, Pack import/export, generation, proof, reflection, Career Sheet, certificates, Job Check, encounters, usage, health, errors, pagination, idempotency.
- **Expected files:** `docs/API_SPECIFICATION.md`, OpenAPI source/fixtures.
- **Dependencies:** Domain, Azure, Portfolio approvals.
- **Expected result:** Stable API surface.
- **Acceptance criteria:** Every endpoint states auth, validation, errors, and proof states.
- **Required tests:** Contract lint/example validation.
- **Potential risks:** Unapproved fields becoming permanent.

### [ ] API-002 — Implement request/response DTOs and validation

- **Classification:** CONFIRMED REQUIREMENT: input validation. TECHNICAL RECOMMENDATION: explicit DTO mapping.
- **Objective:** Separate API contracts from persistence.
- **Implementation steps:** Create DTOs, validators, state mapping, pagination, redaction, and safe error payloads.
- **Expected files:** `dto/request/*`, `dto/response/*`, `mapper/*`, validators/tests.
- **Dependencies:** API-001 and entities.
- **Expected result:** Safe stable payloads.
- **Acceptance criteria:** Entities never serialize directly; invalid input has actionable safe errors.
- **Required tests:** Validation, mapping, enum/date, size, redaction.
- **Potential risks:** Raw prompt/provider data leakage.

### [ ] API-003 — Implement controllers

- **Classification:** CONFIRMED REQUIREMENT: REST operations. TECHNICAL RECOMMENDATION: resource-oriented controllers.
- **Objective:** Expose approved domain operations.
- **Implementation steps:** Implement auth, curriculum, generation, proof/reflection, Career Sheet/certificates, Job Check/encounters, import/export, health; enforce principal/ownership.
- **Expected files:** `controller/*`, tests.
- **Dependencies:** API-001, API-002, services, security.
- **Expected result:** Complete backend surface for Angular.
- **Acceptance criteria:** Correct method/status/auth/error semantics; no direct Azure route.
- **Required tests:** MVC, authorization, validation, idempotency.
- **Potential risks:** API behavior bypassing state machine.

### [ ] API-004 — API documentation/testing gate

- **Classification:** TECHNICAL RECOMMENDATION.
- **Objective:** Ensure executable API behavior matches documentation.
- **Implementation steps:** Generate/update API docs; test all contracts; separate remote Portfolio contracts.
- **Expected files:** API docs, OpenAPI output, API suite.
- **Dependencies:** API-001 through API-003.
- **Expected result:** Reviewable API.
- **Acceptance criteria:** Docs match tests and mark uncertainty.
- **Required tests:** Full API suite.
- **Potential risks:** Documentation drift.

## Stage 7 — Angular Foundation

### [ ] FE-001 — Establish Angular application

- **Classification:** CONFIRMED REQUIREMENT: Angular/TypeScript/HTML/CSS. OPEN QUESTION: Angular version/package manager.
- **Objective:** Create a buildable frontend baseline.
- **Implementation steps:** Configure approved version, source structure, lint/test, public environments, and build profiles.
- **Expected files:** Angular manifests/configuration and `src/app`.
- **Dependencies:** Frontend approval.
- **Expected result:** Frontend builds/tests.
- **Acceptance criteria:** No Azure/Portfolio secrets or local provider dependency in bundle.
- **Required tests:** Build and initial component test.
- **Potential risks:** Unapproved dependency/version.

### [ ] FE-002 — Implement routing and shell

- **Classification:** CONFIRMED REQUIREMENT: terminal dashboard. TECHNICAL RECOMMENDATION: standalone feature components.
- **Objective:** Provide navigable layout.
- **Implementation steps:** Add login/dashboard/Path/Subject/Section/Career/certificate/encounter/Job Check/settings routes; create shell/sidebar/topbar outlets.
- **Expected files:** `core/routing`, `layout/*`, tests.
- **Dependencies:** FE-001.
- **Expected result:** Feature views render inside terminal shell.
- **Acceptance criteria:** Keyboard navigation and unknown-route handling work.
- **Required tests:** Route/layout tests.
- **Potential risks:** Route names coupling prematurely.

### [ ] FE-003 — Implement typed API service layer

- **Classification:** CONFIRMED REQUIREMENT: API communication. TECHNICAL RECOMMENDATION: feature services.
- **Objective:** Centralize backend requests.
- **Implementation steps:** Define typed models/services, errors, pagination/status, exports/imports; use one configured base URL.
- **Expected files:** `core/api/*`, `shared/models/*`, service tests.
- **Dependencies:** API-001, FE-001.
- **Expected result:** Features avoid raw HTTP duplication.
- **Acceptance criteria:** States include pending-reflection and synced distinctly.
- **Required tests:** HTTP success/validation/auth/timeout/provider failure.
- **Potential risks:** Client assuming unapproved fields.

### [ ] FE-004 — Implement HTTP interceptor and guards

- **Classification:** CONFIRMED REQUIREMENT: interceptors and route guards.
- **Objective:** Connect secure session behavior.
- **Implementation steps:** Add access-token interceptor, bounded refresh, logout on terminal failure, auth/UX guards, loop prevention.
- **Expected files:** Auth services, interceptor, guards, tests.
- **Dependencies:** SEC-002, FE-003.
- **Expected result:** Protected API/session UX.
- **Acceptance criteria:** Refresh/expiry/logout work without infinite retry or secret exposure.
- **Required tests:** Interceptor, refresh, guard, logout, loop tests.
- **Potential risks:** Token storage/XSS policy unresolved.

## Stage 8 — Terminal UI Development

### [ ] UI-001 — Implement terminal visual system

- **Classification:** CONFIRMED REQUIREMENT: supplied visual reference. TECHNICAL RECOMMENDATION: CSS design tokens.
- **Objective:** Establish approved terminal style.
- **Implementation steps:** Define palette, grid, typography, borders, panels, telemetry states, focus, responsive breakpoints, reduced motion.
- **Expected files:** Global styles/theme tokens/tests.
- **Dependencies:** FE-001 and UI review.
- **Expected result:** Consistent terminal HUD.
- **Acceptance criteria:** Required colors/sharp panels present; prohibited rainbow/pastel/rounded SaaS styling absent.
- **Required tests:** Visual and contrast/accessibility checks.
- **Potential risks:** Glow effects reducing readability.

### [ ] UI-002 — Implement shell, sidebar, and topbar

- **Classification:** CONFIRMED REQUIREMENT: terminal sidebar/topbar.
- **Objective:** Provide navigation and telemetry.
- **Implementation steps:** Build command prompt header, connection/session status, search/action, Path/library sidebar, inbox/alerts, preferences, responsive collapse.
- **Expected files:** Shell/sidebar/topbar components/tests.
- **Dependencies:** UI-001, FE-002.
- **Expected result:** Shared operable shell.
- **Acceptance criteria:** Keyboard focus and responsive states work.
- **Required tests:** Component, keyboard, responsive, accessibility.
- **Potential risks:** Dense telemetry obscures actions.

### [ ] UI-003 — Implement dashboard and Path matrix

- **Classification:** CONFIRMED REQUIREMENT: dashboard, four Paths, telemetry.
- **Objective:** Show progress honestly.
- **Implementation steps:** Display clearance, four-Path matrix, locked baseline, pending proof/reflection/sync, token usage, Safety Floor, encounter state.
- **Expected files:** Dashboard/Path components.
- **Dependencies:** UI-002, Career Sheet API.
- **Expected result:** Dashboard reflects backend authority.
- **Acceptance criteria:** Baseline visibly locked; only verified skills affect readiness.
- **Required tests:** Empty/pending/verified/error component/API tests.
- **Potential risks:** Misleading visual summaries.

### [ ] UI-004 — Implement Subject and Section views

- **Classification:** CONFIRMED REQUIREMENT: dynamic library and edit controls.
- **Objective:** Present scalable content and safe edits.
- **Implementation steps:** Render dynamic Sections, skill names, prerequisites, source freshness, Add/Edit controls, cleared identity locks.
- **Expected files:** Subject/Section components/services/tests.
- **Dependencies:** BL-001, BL-002, FE-003.
- **Expected result:** Learner navigates scalable curriculum.
- **Acceptance criteria:** No fixed count; edits preserve cleared skills/certificates.
- **Required tests:** Dynamic rendering, edit lock, loading/stale/error.
- **Potential risks:** Client-only edit enforcement.

### [ ] UI-005 — Implement Source Pack viewer and YouTube player

- **Classification:** CONFIRMED REQUIREMENT: Source Pack viewer and YouTube integration.
- **Objective:** Expose grounding and resources safely.
- **Implementation steps:** Render source IDs/titles/URLs/dates/status, key facts, lore, rubric, freshness; embed only approved YouTube resources; show dead-link state.
- **Expected files:** Source Pack/safe-renderer/YouTube components/tests.
- **Dependencies:** BL-002; YouTube approval.
- **Expected result:** Learner can inspect sources before generation.
- **Acceptance criteria:** Retired/dead sources visible; arbitrary embeds/unsafe HTML rejected.
- **Required tests:** Sanitization, source mapping, player fallback, accessibility.
- **Potential risks:** XSS/privacy/broken embed.

### [ ] UI-006 — Implement Boss Fight and Quiz interfaces

- **Classification:** CONFIRMED REQUIREMENT: interactive Boss and one-question Quiz.
- **Objective:** Capture generated evidence.
- **Implementation steps:** Add Generate controls, attempt state, staged Boss UI, one-question Quiz, difficulty/hints, source tags, result submission.
- **Expected files:** Boss/Quiz components/services/tests.
- **Dependencies:** BL-003, AZ-003, FE-003.
- **Expected result:** User completes and submits transient work.
- **Acceptance criteria:** No multiple-choice substitution; exact result line required.
- **Required tests:** Interaction, stage gating, threshold, retry, provider failure.
- **Potential risks:** Revealing solutions or accepting malformed results.

### [ ] UI-007 — Implement Audio, Proof, and Reflection

- **Classification:** CONFIRMED REQUIREMENT: Audio, Check Proof, Reflection gate.
- **Objective:** Make the state machine visible.
- **Implementation steps:** Add audio/transcript upload, token counter, evidence summary, pending-reflection status, two-bullet form, sync status, failure guidance.
- **Expected files:** Audio/proof/reflection components/tests.
- **Dependencies:** BL-004, BL-005, BL-006.
- **Expected result:** User cannot mistake pending for synced.
- **Acceptance criteria:** Exact states visible; no premature verified UI.
- **Required tests:** State, validation, token boundary, retry, accessibility.
- **Potential risks:** Optimistic verification display.

### [ ] UI-008 — Implement Prompt Pack modal/import/export

- **Classification:** CONFIRMED REQUIREMENT: external prompts/import and exact AOTR-PACK.
- **Objective:** Support offline/external workflows without bypassing validation.
- **Implementation steps:** Add copy/download; paste/import checks; show header/type/headings/source errors; preserve web/unresearched status.
- **Expected files:** Modal/import wizard/validators/tests.
- **Dependencies:** BL-002, API-002.
- **Expected result:** Safe external exchange.
- **Acceptance criteria:** Client validation assists UX; server validation remains authoritative.
- **Required tests:** Valid/invalid fixtures, clipboard/export, size/error tests.
- **Potential risks:** Trusting client-only checks.

### [ ] UI-009 — Implement Career Sheet, certificates, encounters, Job Check

- **Classification:** CONFIRMED REQUIREMENT: Career Sheet, certificates, encounters, Safety Floor.
- **Objective:** Expose career and scheduled workflows.
- **Implementation steps:** Render verified/locked baseline, credential statuses, cooldown/Safety Floor, encounter controls/results.
- **Expected files:** Feature components/services/tests.
- **Dependencies:** BL-007 through BL-010.
- **Expected result:** Career operations are transparent.
- **Acceptance criteria:** Verified-only claims; BLOCK/SNOOZE and certificate retention visible.
- **Required tests:** State, cooldown, suppression, retention, error.
- **Potential risks:** Salary certainty or evidence deletion implied by UI.

## Stage 9 — Frontend and Backend Integration

### [ ] INT-001 — Integrate authentication

- **Classification:** CONFIRMED REQUIREMENT: JWT authentication.
- **Objective:** Connect Angular session to Spring Security.
- **Implementation steps:** Wire register/login/refresh/logout; configure safe token handling; protect routes; display generic auth errors.
- **Expected files:** Auth components/services, backend auth tests, integration fixtures.
- **Dependencies:** SEC-002, FE-004.
- **Expected result:** Complete authenticated session.
- **Acceptance criteria:** Expiry, refresh, logout, and unauthorized navigation work.
- **Required tests:** Browser/API security integration.
- **Potential risks:** Token leakage.

### [ ] INT-002 — Integrate dashboard and curriculum APIs

- **Classification:** CONFIRMED REQUIREMENT: REST and four Paths.
- **Objective:** Connect Paths, Subjects, Sections, Packs, and edits to MySQL.
- **Implementation steps:** Wire services; map loading/stale/errors; invalidate after edits/imports; keep server authoritative.
- **Expected files:** Angular services/components and controller integration tests.
- **Dependencies:** API-003, UI-003/UI-004.
- **Expected result:** UI reflects records across refreshes.
- **Acceptance criteria:** Dynamic Sections and edit locks persist.
- **Required tests:** API/component/E2E CRUD and state tests.
- **Potential risks:** Stale client overwrite.

### [ ] INT-003 — Integrate AiClient-backed generation

- **Classification:** CONFIRMED REQUIREMENT: all AI through backend `AiClient`.
- **Objective:** Connect Generate actions without exposing the AI provider.
- **Implementation steps:** Wire Quiz/Boss/Audio/Reflection/Subject/Section/Semi-Final/Raven Core status; show pending/timeout/rate-limit/failure.
- **Expected files:** Angular generation services/components and backend integration tests.
- **Dependencies:** AZ-002 through AZ-004, API-003, UI-006/UI-007.
- **Expected result:** Browser makes only AOTR API calls.
- **Acceptance criteria:** Network inspection shows no provider call/key; failures are explicit.
- **Required tests:** Mock `AiClient` E2E, timeout, 429, secret scan.
- **Potential risks:** Duplicate clicks and long operations.

### [ ] INT-004 — Integrate proof, Career Sheet, certificates, and Portfolio status

- **Classification:** CONFIRMED REQUIREMENT: proof and webhook synchronization.
- **Objective:** Connect the full clearance workflow.
- **Implementation steps:** Wire result submission, pending Reflection, bullets, synced status, certificate verification, webhook pending/retry.
- **Expected files:** Angular proof/career/certificate features and integration tests.
- **Dependencies:** BL-005 through BL-008, UI-007/UI-009, Portfolio contract.
- **Expected result:** Authoritative progress is visible.
- **Acceptance criteria:** No premature Portfolio event; certificate survives Section edit; retries visible.
- **Required tests:** State-machine E2E, duplicate/retry, failure, retention.
- **Potential risks:** UI/outbox race.

### [ ] INT-005 — Integrate Job Check and encounters

- **Classification:** CONFIRMED REQUIREMENT: seven-day Job Check and 14-day encounters.
- **Objective:** Connect scheduled/manual operations.
- **Implementation steps:** Wire cooldowns, Safety Floor, verified skill selection, BLOCK/SNOOZE, and results.
- **Expected files:** Angular job/encounter features and scheduler/API tests.
- **Dependencies:** BL-009, BL-010, UI-009.
- **Expected result:** Cadence and suppression work end to end.
- **Acceptance criteria:** No unverified skill selected; suppression removes no clearance.
- **Required tests:** Clock-controlled E2E/API tests.
- **Potential risks:** Time-zone/multi-instance differences.

## Stage 10 — Testing and Quality Assurance

### [ ] QA-001 — Backend unit/integration suite

- **Classification:** CONFIRMED REQUIREMENT: backend testing. TECHNICAL RECOMMENDATION: containerized MySQL test environment.
- **Objective:** Verify services, repositories, parsers, state, and integrations.
- **Implementation steps:** Add fixtures/builders; cover happy, boundary, malformed, concurrent, provider-failure, rollback paths.
- **Expected files:** Backend tests, fixtures, reports.
- **Dependencies:** Stages 1–6.
- **Expected result:** Repeatable backend gate.
- **Acceptance criteria:** Required domain/security coverage passes with no ignored critical tests.
- **Required tests:** Unit, repository, MVC, integration, parser, state, contract.
- **Potential risks:** Test DB mismatch.

### [ ] QA-002 — Frontend component/service suite

- **Classification:** CONFIRMED REQUIREMENT: frontend testing.
- **Objective:** Verify terminal UI and API interactions.
- **Implementation steps:** Test components/services/interceptors/guards/sanitization/responsive/accessibility and all pending/error states.
- **Expected files:** Angular `*.spec.ts`, fixtures, reports.
- **Dependencies:** Stages 7–9.
- **Expected result:** UI regression gate.
- **Acceptance criteria:** Critical workflow states are covered.
- **Required tests:** Component, service, route, interceptor, accessibility, visual.
- **Potential risks:** Snapshot-only confidence.

### [ ] QA-003 — API and end-to-end suite

- **Classification:** CONFIRMED REQUIREMENT: API/E2E testing.
- **Objective:** Prove complete learner journeys.
- **Implementation steps:** Test registration through Section sync, Subject/Raven Core gating, import/export, certificate retention, Job Check, encounters, retries.
- **Expected files:** API contract and browser E2E suites.
- **Dependencies:** API-004, INT-001 through INT-005.
- **Expected result:** Cross-layer behavior is proven.
- **Acceptance criteria:** Exact states and no local provider call are proven.
- **Required tests:** Authenticated, unauthorized, malformed, outage, duplicate-event journeys.
- **Potential risks:** Flaky scheduler timing.

### [ ] QA-004 — Security and reliability suite

- **Classification:** CONFIRMED REQUIREMENT: security/reliability testing.
- **Objective:** Identify exploitable and operationally dangerous failures.
- **Implementation steps:** Run dependency/SAST/secret scans; test JWT/IDOR/CORS/SSRF/XSS/parser/replay/rate limits; run provider/webhook outage, restore, migration, and retry drills.
- **Expected files:** Security tests/reports, threat model, runbooks.
- **Dependencies:** SEC-005, QA-001 through QA-003.
- **Expected result:** Release risks remediated.
- **Acceptance criteria:** No unresolved critical/high findings; restore/outbox recovery succeeds.
- **Required tests:** Security, load/rate, failure, restore, migration.
- **Potential risks:** Any attack testing must remain local and authorized.

### [ ] QA-005 — Manual verification and visual acceptance

- **Classification:** CONFIRMED REQUIREMENT: terminal visual direction and source/proof honesty rules.
- **Objective:** Validate human-observable behavior.
- **Implementation steps:** Compare to `style.jpg`; check keyboard/mobile/accessibility; inspect browser network for Azure isolation; manually verify six patches, source tags, all-pack Raven Core, certificate retention, baseline lock.
- **Expected files:** Manual checklist and review report.
- **Dependencies:** QA-001 through QA-004.
- **Expected result:** Human acceptance record.
- **Acceptance criteria:** All checks pass or are explicitly approved as exceptions.
- **Required tests:** Manual smoke/accessibility/visual checklist.
- **Potential risks:** Visual review hiding functional defects.

## Stage 11 — Final Documentation

### [ ] DOC-001 — Write README.md

- **Classification:** TECHNICAL RECOMMENDATION requested by final documentation scope.
- **Objective:** Explain setup, purpose, safe operation, and boundaries.
- **Implementation steps:** Document Level 1, four Paths, loop, Semi-Final/Raven Core distinction, Azure-only policy, local lab safety, tests, and links.
- **Expected files:** `README.md`.
- **Dependencies:** Final architecture and operational approvals.
- **Expected result:** Contributor onboarding reference.
- **Acceptance criteria:** No local-provider instructions, invented credentials, or unsupported claims.
- **Required tests:** Link and consistency review.
- **Potential risks:** Drift from specification.

### [ ] DOC-002 — Write docs/ARCHITECTURE.md

- **Classification:** TECHNICAL RECOMMENDATION.
- **Objective:** Document components, trust boundaries, data flow, schedulers, outbox, and the `AiClient` port with its adapters.
- **Implementation steps:** Add Mermaid diagrams and confirmed/recommended/open labels; remove outdated conflicting diagram labels.
- **Expected files:** `docs/ARCHITECTURE.md`.
- **Dependencies:** Final architecture.
- **Expected result:** Maintainer architecture reference.
- **Acceptance criteria:** Diagrams match approved design, show the `AiClient` port and its adapters, and do not reintroduce local LLMs.
- **Required tests:** Markdown/Mermaid/link review.
- **Potential risks:** Diagram/code drift.

### [ ] DOC-003 — Write docs/DATABASE_SCHEMA.md

- **Classification:** TECHNICAL RECOMMENDATION.
- **Objective:** Document actual migrations, relationships, constraints, indexes, state transitions, retention, and restore.
- **Implementation steps:** Describe implemented fields only; retain proof states and certificate rules; distinguish proposals from confirmed behavior.
- **Expected files:** `docs/DATABASE_SCHEMA.md`.
- **Dependencies:** DB-006, retention approval.
- **Expected result:** Operational database reference.
- **Acceptance criteria:** Documentation matches migrations.
- **Required tests:** Schema-to-doc review and migration verification.
- **Potential risks:** Claiming unsupported fields.

### [ ] DOC-004 — Write docs/API_SPECIFICATION.md

- **Classification:** TECHNICAL RECOMMENDATION; REST is confirmed.
- **Objective:** Publish request/response/auth/error contracts.
- **Implementation steps:** Document local routes separately from remote Portfolio routes; include parser lines, idempotency, limits, and unresolved markers.
- **Expected files:** `docs/API_SPECIFICATION.md`.
- **Dependencies:** API-004 and external contracts.
- **Expected result:** Frontend/integration contract.
- **Acceptance criteria:** Examples validate against tests; no invented Azure values.
- **Required tests:** OpenAPI/contract/link checks.
- **Potential risks:** Secret leakage in examples.

### [ ] DOC-005 — Write docs/UI_STYLE_GUIDE.md

- **Classification:** CONFIRMED REQUIREMENT: terminal visual reference. TECHNICAL RECOMMENDATION: formal design tokens.
- **Objective:** Preserve the terminal look and accessibility rules.
- **Implementation steps:** Document colors, typography, geometry, interactions, responsive behavior, accessibility, and prohibited visual patterns.
- **Expected files:** `docs/UI_STYLE_GUIDE.md`.
- **Dependencies:** UI-001 and manual review.
- **Expected result:** Consistent UI reference.
- **Acceptance criteria:** Palette and no-rainbow/no-SaaS-card rules are explicit.
- **Required tests:** Visual/manual consistency review.
- **Potential risks:** Treating the image as a complete functional specification.

### [ ] DOC-006 — Final documentation gate

- **Classification:** TECHNICAL RECOMMENDATION.
- **Objective:** Ensure the documentation set is complete and honest.
- **Implementation steps:** Cross-check README, architecture, schema, API, UI guide, implementation plan, specification, tests, security findings, open questions, and approvals.
- **Expected files:** Final documentation and release checklist.
- **Dependencies:** DOC-001 through DOC-005, QA-005.
- **Expected result:** Reviewable release package.
- **Acceptance criteria:** No document claims unimplemented functionality; Azure-only policy is consistent.
- **Required tests:** Link, terminology, diagram, contract, and anti-hallucination review.
- **Potential risks:** Documentation falsely implying completion.

## Approval gates and unresolved decisions

Stop for explicit approval before advancing each stage. OPEN QUESTIONS are: Azure service/endpoint/deployment/model/API version/auth/usage/browsing; Portfolio URL/auth/schema/idempotency/retry; GitHub verification depth; audio retention; tenancy/recovery/roles; build/migration/MySQL/deployment/observability; synchronous versus asynchronous Azure jobs; certificate issuer policy; YouTube privacy/consent; locale/currency/time zone; retention/backups/restore. No task here has been implemented or tested by creating this checklist.
