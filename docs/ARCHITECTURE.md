# Android Architecture Baseline
## Platform
- Native Kotlin/Jetpack Compose app; Room is the source of truth for project and field data.
- Repository interfaces expose Flow streams; field actions persist immediately.
## Active field workflow
1. Select or create a site.
2. Select a tower or shared service area.
3. Select or create a floor.
4. Select or create an apartment.
5. Add HVAC tasks using quick presets or free text; advance/reopen status with one tap.
6. Dashboard metrics are aggregate Room queries and update reactively.
The singleton `app_state` row persists active site, parent kind/id, floor and apartment selection across restarts. Business entities retain UUID IDs and scoped human-readable codes.
## Integrity and migrations
- Foreign keys protect every parent-child relationship.
- Floors must reference exactly one tower or service area, enforced in repository and SQLite triggers.
- Duplicate attendance for one worker/date is rejected and mapped without crashing.
- HVAC statuses are PENDING, IN_PROGRESS, ON_HOLD and COMPLETED. Completion stamps completedAt; reopening clears it.
- Explicit migrations: 1 -> 2 installs floor integrity triggers; 2 -> 3 creates app_state without deleting or rewriting existing data.
- No destructive migration fallback.
## Field shortcuts
- Floor presets: GF, P1, F1, F2; custom entry remains available.
- HVAC presets: FCU, Chilled Water Piping, Valve Package, Testing; custom entry remains available.
## Release integrity
- applicationId remains `com.example.sitelead`.
- Release signing uses the permanent configured keystore only; no debug-signing fallback.
- Room schemas are committed under `app/schemas/com.example.sitelead.data.AppDatabase/`.

## Read-only operational summaries
- Tower summary and assigned-worker work-log screens are projections over existing Room tables. Their DAO queries are read-only and do not add or modify entities, columns, migrations, database version, or exported schema.
- Excel workbook import and export remain explicitly unavailable until real parsing/validation or file-generation flows are implemented.
