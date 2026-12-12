---
name: "SiteLead — Field HVAC Supervisor"
description: "A crisp, high-visibility, zero-typing Android field operations design system for HVAC contracting supervisors, combining clean card-based progress tracking with one-tap status and voice/photo reporting."
---

## Overview

**SiteLead** is built for HVAC contracting field supervisors working on active construction and installation sites. Inspired by clean modern team dashboards, the interface prioritizes instant visual scannability in bright outdoor or indoor site conditions, using crisp white cards on a cool off-white canvas, clear progress indicators, and color-coded status pills.

Because field supervisors work with gloves, tools, or while walking between floors, **zero-typing interaction** is the primary ergonomic rule: every frequent action—marking attendance, updating chiller or ducting progress, assigning a technician, or logging a site issue—happens through one-tap chips, steppers, timeline bars, and voice/photo triggers rather than text fields.

- **Layout Directionality:** Full left-to-right (`dir="ltr"`, `lang="en"`) across all screens and components.
- **Theme Polarity:** Light mode primary for maximum legibility on-site, with structured dark-mode tokens available for low-light mechanical rooms.
- **Design Style:** Modern Corporate / Utility Minimalism — soft tonal containers, subtle hairline borders, rounded pill badges, and high-contrast numeric metrics.

## Colors

The palette anchors on a confident **Cobalt Blue** (`#004AC6` / `#2563EB`) for primary actions and active navigation, paired with cool slate-tinted neutrals (`#FAF8FF` surface, `#FFFFFF` elevated cards) and clear semantic status colors for site progress, warnings, and delays. Color is always paired with a label or icon so status is unmistakable at a glance.

- **Primary:** High-contrast cobalt blue for primary buttons, active tabs, and key progress bars.
- **Status Colors:** Semantic green (`success`), amber (`warning`), sky (`info`), and red (`error`) reserved strictly for task progress, inspection states, and urgent site alerts.

```yaml
colors:
  success: "#16A34A"
  on-success: "#272727"
  success-container: "#DCFCE7"
  on-success-container: "#166534"
  warning: "#D97706"
  on-warning: "#2A2A2A"
  warning-container: "#FEF3C7"
  on-warning-container: "#92400E"
  info: "#0284C7"
  on-info: "#131313"
  info-container: "#E0F2FE"
  on-info-container: "#075985"
  light:
    primary: "#004AC6"
    on-primary: "#FFFFFF"
    primary-container: "#2563EB"
    on-primary-container: "#EEEFFF"
    secondary: "#495C95"
    on-secondary: "#FFFFFF"
    secondary-container: "#ACBFFF"
    on-secondary-container: "#394C84"
    tertiary: "#943700"
    on-tertiary: "#FFFFFF"
    tertiary-container: "#BC4800"
    on-tertiary-container: "#FFEDE6"
    error: "#BA1A1A"
    on-error: "#FFFFFF"
    error-container: "#FFDAD6"
    on-error-container: "#93000A"
    background: "#F5F7FB"
    on-background: "#191B23"
    surface: "#FAF8FF"
    surface-dim: "#D9D9E5"
    surface-bright: "#FAF8FF"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#F3F3FE"
    surface-container: "#EDEDF9"
    surface-container-high: "#E7E7F3"
    surface-container-highest: "#E1E2ED"
    on-surface: "#191B23"
    surface-variant: "#DFE1F4"
    on-surface-variant: "#434655"
    outline: "#737686"
    outline-variant: "#C3C6D7"
    inverse-surface: "#2E3039"
    inverse-on-surface: "#F0F0FB"
    inverse-primary: "#B4C5FF"
    shadow: "#000000"
    scrim: "#000000"
  dark:
    primary: "#B4C5FF"
    on-primary: "#002A78"
    primary-container: "#2563EB"
    on-primary-container: "#EEEFFF"
    secondary: "#B4C5FF"
    on-secondary: "#182D63"
    secondary-container: "#33467E"
    on-secondary-container: "#A4B6F5"
    tertiary: "#FFB596"
    on-tertiary: "#581E00"
    tertiary-container: "#BC4800"
    on-tertiary-container: "#FFEDE6"
    error: "#FFB4AB"
    on-error: "#690005"
    error-container: "#93000A"
    on-error-container: "#FFDAD6"
    background: "#11131B"
    on-background: "#E1E2ED"
    surface: "#11131B"
    surface-dim: "#11131B"
    surface-bright: "#373942"
    surface-container-lowest: "#0C0E16"
    surface-container-low: "#191B23"
    surface-container: "#1D1F27"
    surface-container-high: "#282A32"
    surface-container-highest: "#32343D"
    on-surface: "#E1E2ED"
    surface-variant: "#434655"
    on-surface-variant: "#C3C6D7"
    outline: "#8D90A0"
    outline-variant: "#434655"
    inverse-surface: "#E1E2ED"
    inverse-on-surface: "#2E3039"
    inverse-primary: "#0053DB"
    shadow: "#000000"
    scrim: "#000000"
```

## Typography

Arabic-first typographic hierarchy using **Cairo** for bold, geometric headlines and KPI metrics, **IBM Plex Sans Arabic** for crisp, legible task labels and worker lists, and **Red Hat Mono** for unit codes, timestamps, and percentages (`tabular-nums`).

```yaml
typography:
  display-lg:
    fontFamily: "Cairo"
    fontSize: 36px
    fontWeight: 700
    lineHeight: 44px
    letterSpacing: -0.25px
  display-lg-mobile:
    fontFamily: "Cairo"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 36px
    letterSpacing: 0px
  headline-lg:
    fontFamily: "Cairo"
    fontSize: 24px
    fontWeight: 700
    lineHeight: 32px
    letterSpacing: 0px
  headline-md:
    fontFamily: "Cairo"
    fontSize: 20px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: 0px
  title-md:
    fontFamily: "Cairo"
    fontSize: 16px
    fontWeight: 700
    lineHeight: 24px
    letterSpacing: 0px
  body-lg:
    fontFamily: "IBM Plex Sans Arabic"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0px
  body-md:
    fontFamily: "IBM Plex Sans Arabic"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  label-lg:
    fontFamily: "IBM Plex Sans Arabic"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0px
  label-sm:
    fontFamily: "IBM Plex Sans Arabic"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
    letterSpacing: 0px
  mono-sm:
    fontFamily: "Red Hat Mono"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0px
```

## Layout & Spacing

Mobile-first **Fluid Grid** tailored to `390px` Android viewports with generous `48px` minimum tap targets so field supervisors can operate the app one-handed. Built on a strict `4px` / `8px` spacing scale.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 24px
  section: 32px
  page-margin: 16px
```

## Elevation & Depth

Cards rely on **tonal surface separation** (`surface-container-lowest` `#FFFFFF` over `background` `#F5F7FB`) paired with crisp `1px` `outline-variant` borders and very light ambient shadows (`0 2px 8px rgba(25, 27, 35, 0.04)`). Active or selected cards use a `1.5px` dashed or solid primary border, echoing the clean dashboard card rhythm in the reference. No glassmorphism or heavy drop shadows.

## Shapes

Friendly, tactile **rounded corners** (`16px` for primary cards, `12px` for inner timeline tracks and buttons, `9999px` full-pill for status chips, progress bars, and quick-action toggles).

```yaml
rounded:
  sm: 6px
  DEFAULT: 12px
  md: 12px
  lg: 16px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Snappy, deterministic feedback suited for outdoor field use. Taps and chip toggles respond within `100ms`, while bottom sheets or quick-action drawers enter in `220ms` with smooth deceleration. No decorative loops.

```yaml
motion:
  state-change:
    duration: 100ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone:** Direct, operational, and Arabic-native. Short 1–3 word labels that eliminate reading friction.
- **Zero-Typing Terminology:** Prefer action verbs and clear HVAC domain terms (`تشيلر`, `دكت مركزي`, `سبليت`, `فحص ضغط`, `تسليم يومي`, `تسجيل صوتي`).
- **Numbers & Timestamps:** Use Western Arabic numerals (`0-9`) with `tabular-nums` for instant scannability of percentages (`85%`), worker counts (`14/16`), and times (`09:30 ص`).
- **Empty & Error States:** Always offer a one-tap recovery or quick-add button rather than a text-heavy explanation.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Chip** → `@components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
