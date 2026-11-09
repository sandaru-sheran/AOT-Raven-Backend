# AOTR (Ascendant of the Raven) v3.1: Copilot instructions

## Source of truth
Before any task, read docs/spec/IMPLEMENTATION_PLAN.md and docs/spec/FULL_STACK_TASK_BREAKDOWN.md.
If they conflict with other notes, these two files win.
Work on ONE task ID at a time. Never start the next task on your own.

## Stack
Backend: Java 21, Spring Boot 3.x, Spring Security 6, Spring Data JPA, MySQL, REST, JWT.
Frontend: Angular, TypeScript, HTML, CSS.

## Hard rules
- AI access: Azure is the only IMPLEMENTED provider for now. All AI calls go through the provider-neutral
  interface AiClient (package com.aotr.client.ai), called only from Spring Boot services. Services, prompt
  assembly, parsers and entities must never import Azure or any provider SDK or type. Provider code lives only
  in its own adapter class. Do NOT add local-model or other adapters until I approve them.
- No API keys or secrets in Angular, source code, logs, database content or tests.
- Never invent Azure endpoints, models, API versions, or Portfolio/GitHub contracts. If a value is an
  OPEN QUESTION in the plan, use a clearly named placeholder property and tell me.
- Do not add dependencies, versions or tools that were not approved. Ask first.
- Keep backend packages: config, security, entity, repository, dto/request, dto/response, mapper, service,
  service/impl, controller, client, scheduler, exception.
- Controllers use DTOs, never entities. Validate all input. Scope every query by the logged-in user.
- Keep proof states separate: CLEARED_PENDING_REFLECTION and VERIFIED_AND_SYNCED.
- Parsers are strict and anchored. Malformed input returns an explicit error, never success.
- Parsers and validators are provider-independent, so a weaker model can never pass malformed output.
- Errors are explicit and safe. Login errors are generic ("Login incorrect").
- UI: terminal style, prompt root@RAVEN-OS:~#, background #050807, grid #0d2618, border #143824,
  active #00ff66, cyan #00e5ff (metadata and [S#] tags only), amber #ffb300, crimson #ff3333,
  monospace font, 0-2px corners, no rounded cards, no rainbow colors, never use color alone for status.

## Autonomous development workflow
Copilot is responsible for implementing AOTR according to `docs/spec/IMPLEMENTATION_PLAN.md`,
`docs/spec/FULL_STACK_TASK_BREAKDOWN.md`, and the existing project architecture and design
requirements.

### 1. Task-by-task implementation
- Work on one task at a time.
- Identify the next incomplete task whose dependencies are satisfied.
- Read and understand its requirements before implementation.
- Complete the current task before starting another.
- Never implement the entire task breakdown in one operation.
- Never skip tasks or ignore dependencies.

### 2. Implementation decisions
- Make reasonable technical and coding decisions independently within the approved architecture.
- Do not ask for approval for ordinary implementation details.
- Follow the established stack: Java 21, Spring Boot, Angular, and MySQL.
- Reuse existing code and dependencies where appropriate.
- Avoid unnecessary dependencies, abstractions, placeholder implementations, and overengineering.
- Do not silently change the core architecture, technologies, or project design identity.

### 3. Testing and validation
- Test each task before considering it complete.
- Fix implementation-related test failures before continuing.
- Check that existing functionality has not been broken.
- Never claim a task is complete unless its acceptance criteria are satisfied.
- Never disable or weaken tests to obtain a passing build.

#### Stage-Level Testing Policy
- Do not run the full Maven test suite after every individual task.
- Complete eligible tasks sequentially within the current stage.
- After each task, perform only lightweight checks needed to confirm the implementation is structurally sound.
- Run targeted tests during a stage only when necessary to diagnose or resolve an issue.
- Do not knowingly continue building on compilation errors or broken functionality.
- After completing an entire stage, run the full relevant test suite and integration checks.
- Fix failures before marking the stage complete.
- Update task statuses accurately. Individual tasks may be marked implemented, but the stage must not be marked complete until its stage-level validation passes.
- Never skip the final stage validation.

### 4. Documentation
- Update `FULL_STACK_TASK_BREAKDOWN.md` after completing a task.
- Record important technical decisions and implementation details where appropriate.
- Keep the implementation plan consistent with actual project progress.
- Do not mark unfinished work as completed.

### 5. Scope and safety limitations
- Do not work on multiple tasks simultaneously.
- Do not jump ahead to future tasks.
- Do not invent requirements or pretend that unimplemented functionality exists.
- Do not use fake data as a substitute for required real functionality.
- Never expose secrets, credentials, or sensitive configuration.
- Stop and request the user's decision only for:
  - a major architectural conflict or required architectural change;
  - missing or contradictory essential requirements;
  - a destructive operation that could damage existing work;
  - an external service, credential, or permission requiring user involvement; or
  - a persistent issue that cannot be resolved without changing approved requirements.

### 6. Milestone reporting
After completing each task, provide a concise report containing:
- Task ID and name.
- What was implemented.
- Files created or modified.
- Tests performed and results.
- Any remaining issues.

Continue to the next eligible task without waiting for approval unless a stopping condition above
applies. At major milestones, stop and provide a progress summary for review.

## Working style
For every task, list the files you will create, implement the task, write the required tests, and run
them. Then summarize what passed, what failed, and every assumption made. Never claim something works
unless it was run and verified.
