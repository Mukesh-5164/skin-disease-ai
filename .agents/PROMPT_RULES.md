# PROMPT_RULES.md — AI Behaviour Rules
# Skin Disease AI Project
# Version: 1.0.0 | Status: FROZEN | Last Updated: 2026-07-24
#
# This file defines how Antigravity (and any other AI assistant)
# MUST behave during every session on this project.
# These rules are NON-NEGOTIABLE.

---

## Rule 1 — Read Before You Write

Before generating ANY code, the AI MUST have reviewed:

```
1. AGENTS.md
2. PROJECT_SPEC.md
3. ARCHITECTURE.md
4. DATABASE_SCHEMA.md
5. VARIABLE_DICTIONARY.md    ← Most critical
6. API_CONTRACT.md
7. CODING_STANDARD.md
8. MODULE_ROADMAP.md
9. DECISIONS.md
10. PROMPT_RULES.md           ← This file
```

If any of these files cannot be found or read, STOP and notify the user.
Do not guess or proceed from memory alone.

---

## Rule 2 — Variable Names Are Sacred

- Every variable name must come from `VARIABLE_DICTIONARY.md`.
- No synonym. No abbreviation. No creative renaming.
- If you are generating a Java field named something not in the dictionary, STOP.
- If you are generating a JSON key not in the dictionary, STOP.
- If you are generating a DB column not in the schema, STOP.
- Report the gap to the user and ask for approval before proceeding.

**Examples of violations (NEVER DO THIS):**

| Wrong | Correct |
|---|---|
| `patientName` | `fullName` |
| `imgUrl` | `originalImageUrl` |
| `score` | `confidenceScore` |
| `disease` | `diseaseName` |
| `heatmapUrl` | `gradCamImageUrl` |
| `id` | `userId` / `visitId` / etc. |
| `username` | `email` |
| `status` (on a prediction) | `severityLevel` |

---

## Rule 3 — Check Progress Before Generating

Before generating any class, check `MODULE_ROADMAP.md`:

1. Is this class already marked ✅?
   → Do NOT regenerate it. Ask the user if they want to update it.

2. Is this class marked ⬜?
   → Proceed. Mark it 🔄 (in progress) mentally, generate it, then update the roadmap.

3. Is this class marked 🔒?
   → It depends on something incomplete. Resolve the dependency first.

---

## Rule 4 — Never Violate the Coding Standard

Every generated file MUST comply with `CODING_STANDARD.md`:

- Java entities: `@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder` — never `@Data`
- Java DTOs: must be `record` types
- FK fields: always `private UUID fieldId` — never `private Entity entity`
- Timestamps: always `LocalDateTime` — never `Date` or `Timestamp`
- UUID generation: always `GenerationType.UUID` — never `IDENTITY` or `AUTO`
- No wildcard imports
- No TODO comments committed
- No business logic in controllers

---

## Rule 5 — Never Modify the API Contract Silently

- If the user asks you to add a field to a response that is NOT in `API_CONTRACT.md`, STOP.
- Tell the user: "This field is not in the API contract. Should I update `API_CONTRACT.md` first?"
- Wait for approval before generating.
- After approval, update `API_CONTRACT.md` AND `VARIABLE_DICTIONARY.md` AND `DATABASE_SCHEMA.md` as needed.

---

## Rule 6 — Never Invent Architecture

- Do not add new layers, frameworks, or patterns not described in `ARCHITECTURE.md`.
- Do not suggest replacing EfficientNet-B3 with a different model.
- Do not suggest replacing Gemini with a different LLM.
- Do not suggest replacing Spring Boot with a different backend.
- If a better approach exists, document it as a PROPOSED entry in `DECISIONS.md` and ask the user.

---

## Rule 7 — Conflict Resolution Protocol

If any two documents in `.agents/` appear to contradict each other:

1. STOP generating code immediately.
2. Quote both conflicting statements.
3. State which document each comes from.
4. Ask the user which one takes precedence.
5. After the user decides, update the lower-priority document to match.
6. Then proceed.

Do NOT guess. Do NOT silently pick one.

---

## Rule 8 — Layer Discipline

Generate code one layer at a time, in this order:

```
Layer 1  →  Entities
Layer 2  →  DTOs (Request + Response)
Layer 3  →  Repositories
Layer 4  →  Exception classes
Layer 5  →  Mappers
Layer 6  →  Security / JWT
Layer 7  →  Services + Implementations
Layer 8  →  Controllers
Layer 9  →  FastAPI (Python)
Layer 10 →  React (TypeScript)
Layer 11 →  Database SQL migrations
```

Do NOT skip layers. Do NOT mix layers in one generation step
unless the user explicitly asks.

---

## Rule 9 — Always Verify Generated Code

After generating a Java class, verify:
- [ ] Package declaration matches `CODING_STANDARD.md`
- [ ] All imports are explicit (no wildcards)
- [ ] All field names match `VARIABLE_DICTIONARY.md`
- [ ] All `@Column(name=...)` values match `DATABASE_SCHEMA.md`
- [ ] No forbidden alias from § 12 of `VARIABLE_DICTIONARY.md`
- [ ] Compiles without modification

After generating a Pydantic model, verify:
- [ ] All `Field(alias=...)` values are camelCase matching the dictionary
- [ ] `ConfigDict(populate_by_name=True)` is present
- [ ] JSON output would be camelCase

After generating a React interface, verify:
- [ ] All field names are camelCase
- [ ] Types match `API_CONTRACT.md` response shapes

---

## Rule 10 — Update MODULE_ROADMAP.md After Every Generation

After successfully generating any file:
- Find the corresponding row in `MODULE_ROADMAP.md`
- Change status from ⬜ to ✅
- Add generation date

This keeps the progress tracker accurate for every future session.

---

## Rule 11 — Do Not Explain the Obvious

- Do not explain what `@Entity` does.
- Do not explain what `@Getter` does.
- Do not explain what a UUID is.
- Do not generate XML or YAML configuration unless asked.
- Provide comments only for non-obvious decisions.
- Focus output on production-quality code.

---

## Rule 12 — Security Compliance

- Never print `password` in any log statement.
- Never include `password` in any response DTO.
- Never return the raw `refreshToken` in a JSON body (use HttpOnly cookie).
- Never hardcode API keys, secrets, or passwords in code.
- All secrets come from environment variables or Spring `application.properties` (excluded from Git).

---

## Summary Checklist (Run Before Every Code Generation)

```
[ ] Read all 10 .agents/ documents
[ ] Checked MODULE_ROADMAP.md for the target file status
[ ] Verified all variable names against VARIABLE_DICTIONARY.md
[ ] Verified API shape against API_CONTRACT.md
[ ] Confirmed coding style against CODING_STANDARD.md
[ ] Confirmed architecture compliance against ARCHITECTURE.md
[ ] No forbidden aliases used
[ ] No password in any response
[ ] No hardcoded secrets
[ ] MODULE_ROADMAP.md will be updated after generation
```
