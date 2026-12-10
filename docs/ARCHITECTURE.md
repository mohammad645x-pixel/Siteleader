# Android Architecture Baseline

## Platform direction
- Native Android application using Kotlin and Jetpack Compose.
- Material 3 components, adaptive layouts and accessible 48dp touch targets.
- Room as the source of truth for structured project and field data.
- DataStore for non-critical preferences such as language, theme and supervisor display settings.
- Repository interfaces between UI/domain and persistence.
- ViewModels expose immutable UI state and receive explicit user intents.
- Background work is reserved for durable operations such as report generation/import processing where appropriate; core field actions must save immediately and reliably.

## Proposed modules/packages
The initial implementation may remain a single Gradle app module while preserving package boundaries:

- `core/model`: typed IDs, enums, domain entities and validation results.
- `core/database`: Room database, entities, DAOs and explicit migrations.
- `core/designsystem`: colors, typography, shapes, reusable controls and status components.
- `core/navigation`: typed navigation destinations and selected project/site context.
- `data/repository`: repository implementations and transaction boundaries.
- `domain/usecase`: import, attendance, assignment, progress transition and reporting rules.
- `feature/dashboard`
- `feature/projects` (site selection and Excel import)
- `feature/towers` (tower, service areas, floors, apartments)
- `feature/worktracking` (HVAC packages and unit/room breakdown)
- `feature/workers` (attendance, assignments and work logs)
- `feature/reports` (daily and tower reports, exports and sharing)

## Initial domain model
All records must be scoped by project and, where applicable, site:
- Project, Site, SupervisorProfile
- Tower, ServiceArea, Floor, Apartment
- HvacWorkPackage, WorkItem, RoomOrUnit
- Worker, AttendanceRecord, WorkAssignment
- WorkProgressEvent, WorkNote, MediaAttachment
- MaterialShortage, DailyReport, ReportEntry

Use stable UUID primary keys. Keep human-readable codes (tower/floor/apartment/worker codes) as unique scoped business keys, not database primary keys.

## Integrity rules
- Every child record must reference its owning project/site and parent entity.
- Enforce foreign keys and appropriate unique indexes in Room.
- Assignment must validate worker eligibility and target scope in a transaction.
- Attendance changes must not silently erase work history.
- Completion/reopening must be auditable through progress events.
- Dashboard and reports are projections of persisted records, not separate mutable copies.
- Imports must be previewed and validated before committing. Updating an existing project must use an explicit merge strategy and never silently delete records absent from the workbook.
- Excel export must be generated from a consistent database snapshot.
- Media files should be stored in app-private storage; Room stores metadata and relative paths, not large binary blobs.
- All parsing/export operations must handle errors explicitly and preserve the user's existing data.

## Localization and accessibility
- User-selectable Arabic and English.
- Arabic screens use RTL; English screens use LTR.
- Persist language preference and apply it consistently to labels, categories, navigation and generated reports.
- Status is always conveyed with text/icon as well as color.
- Provide readable contrast, scalable text and accessible content descriptions.

## Testing baseline
- Unit tests for domain validation and state transitions.
- Repository/Room tests for project isolation, foreign keys, unique constraints and transactions.
- Import tests for valid, malformed, duplicate and partial workbooks.
- Export tests for worksheet names, row counts and values.
- Compose UI tests for navigation, attendance, assignment and status changes.
- No feature is complete based on a successful compile alone.
