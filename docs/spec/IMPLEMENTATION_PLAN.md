# Ascendant of the Raven (AOTR v3.1) Implementation Plan

**Status:** Stage 1 backend foundation complete (BE-001 through BE-005); Stage 2 database engineering is in progress with DB-001 strategy approved and its live migration check pending.  
**Materials:** `references/Career Quest Game Design and Prompt Library.docx` (Draft v3, 9 November 2026) and `../../references` (`root@UPNL:~#` reference).

## A. Project understanding and objectives

AOTR is a self-study platform for building production engineering capability across four fixed Paths: AI, Cyber Security, Networking, and Software Engineering. A learner starts at Level 1 with zero verified skills. Existing knowledge is retained as `UNVERIFIED BASELINE (Level 1 — Locked)` and cannot establish job readiness or update the live portfolio until the platform loop is passed.

The learning loop is:

`Source Pack -> Boss Fight -> Quiz -> Audio Verification -> Check Proof -> Reflection -> Career Sheet -> Portfolio synchronization`

Subjects contain a dynamic number of Sections; there is no fixed Section-count limit. A Section represents one resume-ready skill. A Subject ends with a six-phase, 3–6 week **Semi-Final Boss**. The platform ends with the separate **Raven Core Operation**, a 6–10 week capstone integrating all four Paths. These project levels must not be merged.

Confirmed objectives:

- Make checked Source Packs the authority for generated content.
- Preserve auditable proof and deterministic state transitions.
- Azure is the only IMPLEMENTED AI provider. All AI access goes through a provider-neutral interface called `AiClient` (backend only), so the provider can be changed later by adding an adapter and changing configuration, without touching services, parsers, or the frontend. Local models, Qwen, LM Studio, and local/cloud routing are not implemented or planned now.
- Produce GitHub evidence, verified skills, certificates, and portfolio events.
- Store scalable content in MySQL rather than hard-coding subjects or section counts.
- Present the experience as a restrained Linux-style terminal dashboard.

## B. Requirements analysis

### Confirmed functional requirements

- Four permanent core Paths: AI, Cyber Security, Networking, Software Engineering.
- Dynamic Subjects and Sections; no six-to-ten cap.
- Source Packs with outcomes, numbered sources, key facts, resources, lore, and audio rubric.
- On-demand Quiz and Boss Fight generation from the current Source Pack.
- Audio Verification with three Access Token attempts, FLAWLESS/STANDARD tiers, Penalty Lab, and Hardening Module reward.
- Proof verification using Quiz, Boss, Audio, and repository evidence.
- Reflection producing two verified CV bullets.
- Career Sheet separation between verified skills and locked baseline skills.
- Subject-level six-phase Semi-Final Boss with a 70/100 pass threshold.
- Platform-level Raven Core Operation requiring a Semi-Final clearance in every Path.
- Seven-day Job Check/Safety Floor cooldown and 14-day verified-skill Random Encounter cadence.
- BLOCK/SNOOZE encounter controls, free-certificate verification, and JSON/Markdown exports.
- Integrated YouTube player for verified Section Pack resources.
- Authenticated Portfolio webhook synchronization for verified clearances and certificates.

### Confirmed non-functional and security requirements

- Backend: Java 21, Spring Boot 3.x, Spring Security 6, Spring Data JPA, MySQL, REST, JWT.
- Frontend: Angular, TypeScript, HTML, CSS.
- **CONFIRMED REQUIREMENT:** Azure is the only IMPLEMENTED AI provider. All AI access goes through a provider-neutral interface called `AiClient` (backend only), so the provider can be changed later by adding an adapter and changing configuration, without touching services, parsers, or the frontend. Local models, Qwen, LM Studio, and local/cloud routing are not implemented or planned now.
- No Azure API key or provider secret may reach Angular.
- Use adaptive password hashing, short-lived JWT access tokens, refresh/revocation controls, ownership authorization, strict CORS, validation, safe rendering, SSRF protection, webhook authentication, replay protection, idempotency, rate limits, timeouts, redacted structured logs, and explicit errors.

### Six critical patches

1. **Legacy diagrams:** outdated labels are non-authoritative when they conflict with the latest approved specification.
2. **AOTR-PACK:** preserve the exact `AOTR-PACK v1` header and exact certificate scanner headings, including the specified Section 24j heading mappings.
3. **Deterministic parsing:** reflection and bounty outputs use anchored formats and explicit parse errors; malformed text never becomes success.
4. **Proof state machine:** preserve `CLEARED_PENDING_REFLECTION` and `VERIFIED_AND_SYNCED` as distinct states.
5. **Free certificates:** Section edits may retire sources or append refresh notes, but verified free certificates remain retained and linked.
6. **Raven Core prompt:** include every cleared Source Pack, with originating source identifiers and provenance.

### Missing, ambiguous, and conflicting requirements

The DOCX contains legacy references to local models, Qwen, local inference, and local/cloud routing. Those conflict with the explicit provider decision and are excluded. The separate Full-Stack Task Breakdown is maintained at `docs/spec/FULL_STACK_TASK_BREAKDOWN.md` and is used as the implementation roadmap.

**TECHNICAL RECOMMENDATION:** Start with our own small AI interface rather than Spring AI or LangChain4j. Any such library requires approval.

**Technical recommendations, not confirmed requirements:** Maven or Gradle, package namespace, migration tool, outbox implementation, distributed scheduler lock, RFC 7807-style responses, asynchronous job resources, and observability stack.

**OPEN QUESTIONS:** Azure service type/endpoint/deployment/model/API version/request contract; Portfolio URL/auth/schema/retry contract; GitHub verification depth; audio storage versus transcript-only retention; tenancy and account recovery; deployment target; MySQL version/migration tool; certificate issuer allowlist; YouTube privacy policy; locale/currency/time zone; retention/backups/restore target; and long-running Azure operation behavior.

## C. Existing codebase audit

```text
AOTR\
├── .idea\
│   ├── AOTR.iml
│   ├── misc.xml
│   ├── modules.xml
│   └── workspace.xml
└── references\
    ├── Career Quest Game Design and Prompt Library.docx
    └── style.jpg
```

`../../.idea/misc.xml` records JDK 21. No Java, Spring Boot, Angular, TypeScript, HTML, CSS, build file, dependency manifest, SQL, migration, test, controller, entity, security configuration, or deployment implementation was found. No application behavior has been executed or tested. Risks include requirements drift, local-provider reintroduction, generated content becoming authoritative, skipped proof states, duplicate webhooks, unsafe imported URLs/Markdown, and premature baseline promotion.

## D. System architecture

Angular is an untrusted client. Spring Boot owns policy, persistence, proof, scheduling, and integrations. MySQL is authoritative. Azure AI is reachable only from Spring Boot. External integrations are isolated behind typed clients.

```mermaid
flowchart LR
  UI[Angular terminal SPA] -->|HTTPS REST + JWT| API[Spring Boot API]
  API --> SEC[Spring Security 6]
  API --> DB[(MySQL)]
  API --> AI[AiClient port]
  AI --> AZ[AzureAiClient adapter]
  API --> P[Portfolio webhook client]
  API --> GH[GitHub evidence verifier]
  UI --> YT[YouTube IFrame API]
  API --> SCH[Schedulers and outbox retry]
```

Angular provides feature views, typed API services, route guards, an auth interceptor, safe rendering, and explicit loading/pending/stale/error states. Spring Boot assembles prompts, calls Azure, validates imports, executes proof transitions, verifies certificates, runs schedulers, accounts for tokens, and delivers Portfolio outbox events. MySQL stores authoritative progress, content metadata, source revisions, proof, reflections, certificates, encounters, Job Checks, usage, audits, and outbox state. Generated quizzes/labs remain transient except for result lines and audit metadata.

## E. Backend architecture

```text
config/            properties, CORS, HTTP clients, scheduling, persistence
security/          JWT, password encoder, filters, principal, authorization
entity/            JPA models and state enums
repository/        Spring Data repositories and locking queries
dto/request/       validated inbound contracts
dto/response/      stable redacted outbound contracts
mapper/            explicit entity/DTO conversions
service/           domain interfaces and transaction boundaries
service/impl/      curriculum, AI, proof, career, certificate implementations
controller/        REST resources
client/            provider-neutral AI port and adapters, Portfolio, GitHub, constrained YouTube adapters
client/ai/         AiClient, AiRequest, AiResponse, AiCapabilities, neutral exceptions, AzureAiClient adapter
scheduler/         Job Check, encounters, freshness, outbox retry
exception/         typed exceptions and global safe error handling
```

Proposed services: `AuthService`, `PathService`, `SubjectService`, `SectionService`, `SectionPackService`, `PackImportService`, `PromptAssemblyService`, `QuizService`, `BossFightService`, `AudioVerificationService`, `ProofVerificationService`, `ReflectionService`, `CareerSheetService`, `CertificateService`, `PortfolioSyncService`, `JobCheckService`, `RandomEncounterService`, `TokenUsageService`, `GitHubEvidenceService`, and `AuditService`. Services depend only on `AiClient`; they do not depend on Azure or any provider type.

`client/ai` contains `AiClient`, `AiRequest`, `AiResponse`, `AiCapabilities`, neutral `AiTimeoutException`, `AiRateLimitedException`, `AiUnavailableException`, and `AiInvalidResponseException`, plus the `AzureAiClient` adapter. The Azure adapter must inject the approved secret, assemble only authorized inputs, enforce timeouts/output bounds, validate responses, map rate limits, redact logs, record usage, and never expose provider details or credentials to Angular. Provider specifics are OPEN QUESTIONS.

## F. MySQL database design

The following are proposed entities, not existing fields:

| Entity | Purpose |
|---|---|
| `UserAccount`, `RefreshToken` | Identity and secure session lifecycle. |
| `Path`, `Subject`, `Section` | Four Paths, dynamic curriculum, ordered skills and edit locks. |
| `SourcePack`, `SourceEntry`, `StoredPrompt` | Grounded content, source provenance, and stored generators. |
| `GeneratedAttempt` | Transient Quiz/Boss/Audio metadata. |
| `VerificationRecord`, `ReflectionRecord` | Evidence, both proof states, tiers, and two CV bullets. |
| `CareerSheet`, `CareerSkill` | Verified and locked baseline progress. |
| `CertificateRecord` | Pending/verified/revoked issuer evidence and free-cost tier. |
| `RandomEncounter`, `JobCheckRecord` | Cadence, suppression, postings, Safety Floor, confidence. |
| `TokenUsageRecord` | Feature/provider usage metrics without secrets. |
| `PortfolioSyncOutbox`, `AuditEvent` | Idempotent delivery and security/domain audit. |

```mermaid
erDiagram
  USER_ACCOUNT ||--o{ REFRESH_TOKEN : has
  USER_ACCOUNT ||--o{ CAREER_SHEET : owns
  CAREER_SHEET ||--o{ CAREER_SKILL : tracks
  PATH ||--o{ SUBJECT : contains
  SUBJECT ||--o{ SECTION : contains
  SUBJECT ||--o{ STORED_PROMPT : stores
  SECTION ||--o{ SOURCE_PACK : has
  SOURCE_PACK ||--o{ SOURCE_ENTRY : cites
  SECTION ||--o{ VERIFICATION_RECORD : produces
  VERIFICATION_RECORD ||--o| REFLECTION_RECORD : requires
  USER_ACCOUNT ||--o{ CERTIFICATE_RECORD : submits
  USER_ACCOUNT ||--o{ RANDOM_ENCOUNTER : receives
  USER_ACCOUNT ||--o{ TOKEN_USAGE_RECORD : consumes
  USER_ACCOUNT ||--o{ PORTFOLIO_SYNC_OUTBOX : emits
```

Recommended constraints: unique Path codes; unique Section order within Subject; immutable cleared skill identity; unique source IDs per Pack; nonnegative counters; foreign-key delete restrictions; unique idempotency keys. Recommended indexes cover user/status, Subject/order, source freshness, proof state, outbox retry time, and encounter due time. Exact columns, cascades, retention, and migration tool require approval.

## G. Angular frontend architecture

```text
src/app/
  core/       auth, guards, interceptors, typed API, errors
  layout/     terminal shell, sidebar, topbar
  shared/     source tags, badges, safe renderer, dialogs, tables
  features/   dashboard, paths, subjects, sections, proof,
              career-sheet, certificates, encounters, job-check, imports
```

Environment files may contain only public API configuration and feature flags. Routes are proposed as `/login`, `/dashboard`, `/paths/:pathCode`, `/subjects/:subjectId`, `/sections/:sectionId`, `/career-sheet`, `/certificates`, `/encounters`, `/job-check`, and `/settings`. Exact names are an OPEN QUESTION.

## H. Terminal UI design specification

- Deep obsidian `#050807`; grid `#0d2618`; idle border `#143824`; active border `#00ff66`.
- Cyan `#00e5ff` for telemetry/source tags; amber `#ffb300`; crimson `#ff3333`.
- Monospace type, sharp 0–2px corners, compact spacing, restrained scanline/glow.
- Sidebar for Paths, library, inbox/status, preferences, and encounter controls.
- Topbar with `root@RAVEN-OS:~#`, connection/session status, search/action affordance, token telemetry.
- Dashboard with clearance, four-Path matrix, pending proof/reflection/sync, Safety Floor freshness, encounter status.
- Learning workspace with Source Pack, `[S#]` tags, key facts, YouTube panel, lab checklist, Generate controls, result log, proof/reflection gate.
- Responsive collapse/stacking, scrollable evidence tables, and keyboard-visible focus.

Avoid rainbow gradients, pastel cards, rounded SaaS styling, excessive animation, and color-only status.

## I. AI provider integration

Azure is the active adapter and the only IMPLEMENTED AI provider. Selection is controlled by `aotr.ai.provider`; only `azure` is allowed for now. All AI access goes through the backend-only `AiClient` interface, so changing provider later requires adding an adapter and changing configuration without touching services, parsers, or the frontend. Local models, Qwen, LM Studio, and local/cloud routing are not implemented or planned now. Azure service type, endpoint, deployment, model, API version, auth variant, request contract, and usage fields remain OPEN QUESTIONS and must not be invented. The backend builds requests from Grounding Rules, stored prompts, current Source Packs, approved Career Sheet data, difficulty, and seed. Raven Core receives every cleared Source Pack with origin identifiers.

Apply connect/read timeouts, cancellation, maximum output, schema validation, bounded safe retries, `Retry-After` handling, explicit unavailable-browsing behavior, redacted logging, and token usage persistence. Store the key through a managed secret store/environment injection, rotate it, and never place it in source, database content, logs, exception text, or client bundles.

## J. REST API design

These are proposed local routes; exact fields require approval:

| Method | URL | Purpose |
|---|---|---|
| POST | `/api/v1/auth/register`, `/login`, `/refresh` | Account/session lifecycle. |
| GET | `/api/v1/paths` | Four Paths and progress. |
| GET/POST/PATCH | `/api/v1/subjects` | Owned Subject management. |
| GET/PATCH | `/api/v1/subjects/{id}/sections` | Dynamic Sections and safe edits. |
| POST | `/api/v1/sections/{id}/packs/import` | AOTR-PACK validation/import. |
| POST | `/api/v1/subjects/{id}/prompts/export` | Server-built Prompt Pack export. |
| POST | `/api/v1/sections/{id}/quiz`, `/boss-fight`, `/audio` | Generation/submission. |
| POST | `/api/v1/sections/{id}/proof` | Check Proof. |
| POST | `/api/v1/verifications/{id}/reflection` | Complete Reflection. |
| GET | `/api/v1/career-sheet` | Verified/locked Career Sheet. |
| GET/POST | `/api/v1/certificates` | Credential evidence. |
| POST | `/api/v1/job-check` | Capped/manual Job Check. |
| GET/POST/PATCH | `/api/v1/encounters`, `/api/v1/preferences/encounters` | Encounters and BLOCK/SNOOZE. |
| GET | `/api/v1/token-usage`, `/api/v1/health` | Telemetry and safe health. |

Remote Portfolio routes named by the specification (`POST /api/v1/portfolio/skills/sync` and `/certificates/sync`) are not local AOTR routes. Their base URL, auth, schema, and retry contract are OPEN QUESTIONS.

## K. Authentication and security

Use Spring Security 6 with password hashing, JWT validation, refresh rotation/revocation, issuer/audience/algorithm checks, CORS allowlisting, resource ownership, DTO validation, safe problem responses, rate limits, structured redacted logs, secret injection, SSRF protection, safe Markdown rendering, webhook authentication, replay defense, and idempotent outbox delivery.

## L. Testing strategy

Unit-test parsers, validators, services, state transitions, mappers, redaction, counters, and cooldowns. Integration-test Spring/MySQL transactions, locks, migrations, authorization, schedulers, and outbox. API-test auth, validation, ownership, idempotency, errors, and limits. Frontend-test components, services, guards, interceptors, sanitization, responsive states, and accessibility. End-to-end test the Section loop, edit/certificate retention, Career Sheet sync, Job Check, encounters, and Raven Core eligibility. Security-test JWT/IDOR/CORS/SSRF/XSS/parser/replay/rate limits and secret scanning. Add a shared `AiClient` contract test suite that every adapter must pass, covering timeout, rate-limit mapping, invalid response, output bound, and secret redaction. Manually compare the terminal UI, verify browser AI-provider isolation, all six patches, and complete Source Pack inclusion.

The Stage 1 Maven test suite and package build have been executed successfully. DB-001 now records the approved MySQL 8.0/Flyway schema-management baseline and includes migration configuration plus a baseline migration. Live migration up/rebuild validation awaits the approved MySQL test instance; domain database behavior remains unimplemented and is covered by DB-002 through DB-006.

Current implementation status: Stage 1 backend foundation is complete. DB-002 through DB-005 now cover identity, fixed Paths, dynamic curriculum, Source
Packs, prompts, proof/reflection states, Career Skills, certificates, encounters,
usage, Job Check, Portfolio outbox, and audit persistence. SEC-001 adds stateless
Spring Security defaults with strict HS256 JWT validation when configured. The local
MySQL 8.0.46 `aotr` database accepted Flyway V1-V5, JPA initialized, and the health
endpoint returned HTTP 200. No clean-database rebuild or backup/restore was tested;
direct constraint/concurrency checks remain pending. SEC-002 now provides the password and
JWT session lifecycle with Argon2 hashing, refresh rotation, revocation, and generic
login failures. SEC-003 now centralizes UUID principal ownership checks, scoped
repository access, and explicit safe 401/403 authorization errors without
inventing roles or admin behavior. Azure and Portfolio contract details remain
open questions and are not invented. SEC-004 now adds allowlisted CORS,
bounded request throttling with retry information, and private-network SSRF
rejection for outbound HTTP(S) targets. The full Maven suite passes after the
CORS wiring fix; SEC-005 remains the security gate for broader scans and
remediation. SEC-005 has now passed the available repository gate: the full
Maven suite and package build succeed, the environment template is placeholder
only, `.env` is ignored, and no committed database credentials, JWT secrets,
private keys, or API-key values were found. External dependency and dynamic
security scanning are not available in this environment and remain follow-up
operational checks.

## M. Implementation roadmap

1. Approve contracts and create backend/frontend foundations.
2. Implement migrations, four Paths, dynamic curriculum, Source Packs, prompts, and exports.
3. Implement identity, JWT, authorization, validation, CORS, rate limits, and audit.
4. Implement Quiz/Boss/Audio, deterministic parsers, proof states, Reflection, Career Sheet, and certificates.
5. Implement the provider-neutral `AiClient`, active Azure adapter, prompt assembly, usage, timeouts, and rate limits.
6. Implement Portfolio outbox, GitHub evidence, YouTube allowlist, Job Check, and encounters.
7. Build Angular shell, terminal UI, dashboard, learning workspace, proof, career, and import/export views.
8. Run unit/integration/API/frontend/E2E/security/manual quality gates.
9. Publish README, architecture, schema, API, UI, operations, backup/restore, and approval records.

Each milestone is independently testable and requires approval before the next begins.

## N. Risks and required approvals

Risks: unspecified Azure capabilities/contracts; unknown Portfolio/GitHub contracts; prompt cost/privacy/provenance; duplicate sync; imported XSS/SSRF; legacy local-provider references; audio privacy; scheduler time zones; retention/restore ambiguity; **Provider lock-in**; and **weaker providers returning malformed output (mitigated by strict provider-independent parsers)**.

Approval is required for Azure details, external contracts, identity/tenancy, audio handling, build/migration/deployment choices, API fields, certificate policy, YouTube policy, locale/time zone, retention/backups, observability, and optional backlog scope.
