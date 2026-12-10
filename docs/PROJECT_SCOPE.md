# Project Scope

## Product direction
A standalone Android field-operations application for HVAC contracting supervisors. The final product name and branding are intentionally undecided. The repository name and current package identifiers are temporary technical identifiers, not a naming decision.

## Non-negotiable engineering rules
- This is a new, independent project. Do not import, copy, or depend on CHW Tracker code or data.
- Implement real Android screens and real persistence. HTML mockups are design references, not runtime screens.
- No fake buttons, placeholder success messages, demo-only data in production flows, or hidden nonfunctional controls.
- No destructive database migrations. Use explicit, tested Room migrations.
- Keep business rules in domain/data layers, not inside Compose UI.
- Preserve every workflow represented in the supplied design package unless a documented technical issue requires a reviewed alternative.
- Keep the app local-first and usable on site without assuming a network connection. Any future cloud sync must be a separately designed capability.
- Do not finalize product name, logo, or public branding during foundation work.

## Supplied design scope
1. Excel project import and scope configuration.
2. Site selection and supervisor identity.
3. Tower and service-area selection.
4. Floor selection and status filters.
5. Apartment selection and status filters.
6. Apartment HVAC work tracking, room/unit breakdown, worker assignment, voice notes and photos.
7. Tower summary and multi-sheet Excel export.
8. Daily dashboard and quick actions.
9. Worker attendance, assignment and individual work log.
10. Daily progress report, notes, media attachments, Excel export and WhatsApp share/copy flow.

## Delivery approach
Work on feature branches. Keep `main` protected from unreviewed implementation. Each vertical slice must include persistence, validation, UI state handling and automated tests before it is considered complete.
