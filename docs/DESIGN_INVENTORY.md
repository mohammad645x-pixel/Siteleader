# Design Inventory

Source: `stitch_ (1)(1).zip` supplied on 2026-12-10. The archive contains nine HTML screen references, one design-system document and one app-icon image.

## Screen catalogue

| ID | Reference screen | Primary responsibilities | Key interactions |
|---|---|---|---|
| D01 | Daily Dashboard | Today's site snapshot, active towers, project summary, apartment workflow, material shortage | Site switcher, language switch, quick actions, status filters, open apartment, include item in daily report |
| D02 | Worker Attendance & Work Log | Worker roster, attendance, assignments, worker history | Mark all present, present/absent, add worker, assign apartment/service zone, view work log |
| D03 | Daily Progress Report | Daily output, worker output, included apartments, quick notes, photos/voice and WhatsApp summary | Site/tower filters, include/exclude entries, quick-note chips, attach media, Excel export, share/copy summary |
| D04 | Excel Project Import | Parse workbook, preview extracted labels and scope, update existing/new project | Select workbook, map/confirm scope, choose HVAC system and work types, create/update project |
| D05 | Site Selection | Select active project/site and supervisor display name | Select site, import Excel, language toggle, edit supervisor name |
| D06 | Tower & Service Areas | Navigate towers and shared service areas | Open tower, open chiller/pump/tunnel area, view tower summary |
| D07 | Floor Selection | Browse floors including roof/basements, filter by status | Select floor, filter All/Active/Ready/Hold/Not Ready, floor-range navigation |
| D08 | Apartment Selection | Browse apartments on selected floor and their progress | Select apartment, filter by status |
| D09 | Apartment HVAC Works | Track HVAC work packages and sub-units/rooms, assign work, capture evidence | Set Ready/Hold/Not Ready and work progress, supply/return/fresh/exhaust/smoke/make-up/gas selections, room/unit tracking, worker assignment, voice note, apartment photo |

## Cross-screen workflow
1. Import or create a project.
2. Select the active site and supervisor.
3. Select a tower or shared service area.
4. For a tower, select floor, then apartment.
5. Track each configured HVAC work package and its sub-items.
6. Record attendance and assign present workers to apartments or service areas.
7. Reflect saved progress in the dashboard, worker logs and daily report.
8. Generate tower/project workbooks and daily progress reports from persisted records.

## Design-system constraints
- Primary reference viewport: 390dp mobile width.
- Minimum touch target: 48dp.
- Light theme is primary; dark theme tokens are supplied.
- Palette: cobalt primary, cool neutral surfaces, semantic green/amber/sky/red statuses.
- Rounded cards (16dp), compact controls (12dp), pill status chips.
- Arabic and English are required. The supplied design-system prose requests Arabic-first typography, while individual HTML pages are LTR English-oriented. Resolve directionality per selected language at app level; do not hardcode LTR across Arabic screens.
- Favor low-typing, one-tap field workflows. Keep keyboard entry for setup, corrections and exceptional notes only.

## Design-source limitations to resolve during implementation
- HTML files link to conceptual page paths that do not exist in the archive; navigation must be implemented natively.
- Several sample counts, site names, tower labels and work values are illustrative content. They must not become hardcoded production records.
- Confirm the supported Excel workbook schema and handling of malformed/duplicate rows before enabling import.
- Define exact work-status transition rules and whether completion requires confirmation/evidence.
- Define whether voice notes/photos are stored locally only and how long they are retained.
