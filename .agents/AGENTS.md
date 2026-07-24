# AGENTS.md — AI Session Entry Point
# Skin Disease AI Project
# AUTO-LOADED EVERY SESSION. DO NOT MODIFY WITHOUT ARCHITECT APPROVAL.

---

## Purpose of This File

This file is the **entry point only**. It does not contain architecture.
It tells Antigravity (and any other AI assistant) what to load, in what order,
and what rules to follow before generating a single line of code.

---

## Project Identity

**Title:** INTELLIGENT SKIN DISEASE IDENTIFICATION AND SEVERITY ANALYSIS USING
CONVOLUTIONAL NEURAL NETWORKS WITH GENERATIVE AI RECOMMENDATIONS

**Type:** Final Year IEEE Project
**Architecture Version:** 1.0.0
**Contract Status:** FROZEN — Approved 2026-07-24

---

## Mandatory Document Loading Order

Before generating ANY code, the AI MUST read the following documents
in this exact order:

```
1.  AGENTS.md               ← You are here (entry point)
2.  PROJECT_SPEC.md         ← What we are building and why
3.  ARCHITECTURE.md         ← How every layer connects
4.  DATABASE_SCHEMA.md      ← Every table, column, constraint
5.  VARIABLE_DICTIONARY.md  ← THE LAW — every variable name, every layer
6.  API_CONTRACT.md         ← Every endpoint, request, response
7.  CODING_STANDARD.md      ← Every naming and coding rule
8.  PROJECT_RULES.md        ← The project constitution — supreme governance
9.  MODULE_ROADMAP.md       ← What is done, what is next
10. DECISIONS.md            ← Why decisions were made
11. PROMPT_RULES.md         ← How the AI must behave
```

All files are located in: `.agents/`

---

## Non-Negotiable Rules

1. **No code before reading.** Do not generate any class, method, schema,
   or SQL until all 10 documents have been reviewed.

2. **Documents are the single source of truth.** If generated code conflicts
   with any document, the document wins — always.

3. **Variable names are frozen.** See `VARIABLE_DICTIONARY.md`. No synonyms.
   No aliases. No creative renaming.

4. **API contracts are frozen.** See `API_CONTRACT.md`. Endpoints, request
   fields, and response fields cannot be changed without updating the document
   and obtaining architect approval.

5. **Architecture is frozen.** See `ARCHITECTURE.md`. No new layers,
   no new frameworks, no new patterns without a DECISIONS.md entry.

6. **Progress tracking.** Before generating a class, check `MODULE_ROADMAP.md`
   to confirm it has not already been generated.

7. **Conflict reporting.** If this document contradicts another document in
   the `.agents/` folder, STOP and report the conflict. Do not guess.

---

## Quick Reference — What Exists

| Layer | Status | Reference |
|---|---|---|
| Database Schema | ✅ Frozen | DATABASE_SCHEMA.md |
| Variable Dictionary | ✅ Frozen | VARIABLE_DICTIONARY.md |
| API Contract | ✅ Frozen | API_CONTRACT.md |
| Java Entities | ✅ Generated | MODULE_ROADMAP.md |
| Enums | ✅ Generated | MODULE_ROADMAP.md |
| DTOs | ⬜ Pending | MODULE_ROADMAP.md |
| Repositories | ⬜ Pending | MODULE_ROADMAP.md |
| Services | ⬜ Pending | MODULE_ROADMAP.md |
| Controllers | ⬜ Pending | MODULE_ROADMAP.md |
| Security / JWT | ⬜ Pending | MODULE_ROADMAP.md |
| FastAPI Schemas | ⬜ Pending | MODULE_ROADMAP.md |
| React Interfaces | ⬜ Pending | MODULE_ROADMAP.md |
| SQL Migrations | ⬜ Pending | MODULE_ROADMAP.md |
