---
name: "សួនធម្មជាតិ — Botanical Khmer E-Commerce"
description: "Fresh, organic, minimalist design system for an online Khmer flower and indoor plant shop, anchored by warm off-white surfaces, forest green accents, and soft sage tones."
---

## Overview

សួនធម្មជាតិ (Natural Garden) is a calm, organic, and minimalist e-commerce experience tailored for plant and flower lovers in Cambodia. Designed completely in Khmer, the interface pairs generous warm off-white breathing room with deep forest green and soft sage accents to let vibrant botanical photography take center stage.

The visual language balances editorial warmth with effortless shopping clarity: rounded organic card silhouettes, crisp typographic hierarchy in Khmer script, and subtle tonal layering without heavy drop shadows or visual clutter.

## Colors

The palette evokes a warm boutique plant shop: a soft cream canvas (`#FDF8F3`) paired with deep olive green (`#283618`) for sidebars, headings, and primary actions, and warm terracotta (`#BC6C25`) accents for prices and badges.

- **Deep Olive Green (`#283618`):** Primary brand anchor for sidebars, headings, and key conversion buttons.
- **Warm Terracotta (`#BC6C25`):** Warm artisanal accent for product prices, totals, and status badges.
- **Soft Cream (`#FDF8F3`):** Signature warm background surface paired with soft-shadowed white cards.

```yaml
colors:
  forest-green: "#283618"
  warm-offwhite: "#FDF8F3"
  soft-sage: "#606C38"
  terracotta: "#BC6C25"
  light:
    primary: "#283618"
    on-primary: "#FFFFFF"
    primary-container: "#E4EAD9"
    on-primary-container: "#1B260F"
    secondary: "#606C38"
    on-secondary: "#FFFFFF"
    secondary-container: "#EAEFE2"
    on-secondary-container: "#283618"
    tertiary: "#BC6C25"
    on-tertiary: "#171717"
    tertiary-container: "#F9EBDD"
    on-tertiary-container: "#6C3B0E"
    error: "#BA1A1A"
    on-error: "#FFFFFF"
    error-container: "#FFDAD6"
    on-error-container: "#93000A"
    background: "#FDF8F3"
    on-background: "#1A1C1A"
    surface: "#FDF8F3"
    surface-dim: "#EFE6DB"
    surface-bright: "#FFFFFF"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#F7F1E8"
    surface-container: "#F1E9DD"
    surface-container-high: "#EAE0D2"
    surface-container-highest: "#E2D6C6"
    on-surface: "#1A1C1A"
    surface-variant: "#F1E9DD"
    on-surface-variant: "#4B5548"
    outline: "#8C857B"
    outline-variant: "#E6DDD0"
    inverse-surface: "#283618"
    inverse-on-surface: "#FDF8F3"
    inverse-primary: "#A2D2AC"
    shadow: "#000000"
    scrim: "#000000"
  dark:
    primary: "#A2D2AC"
    on-primary: "#09381D"
    primary-container: "#2E5A3C"
    on-primary-container: "#D8E6DB"
    secondary: "#B1CDB8"
    on-secondary: "#1D3526"
    secondary-container: "#364E3E"
    on-secondary-container: "#CDEAD3"
    tertiary: "#FCB3BE"
    on-tertiary: "#50212B"
    tertiary-container: "#77414B"
    on-tertiary-container: "#FFECEE"
    error: "#FFB4AB"
    on-error: "#690005"
    error-container: "#93000A"
    on-error-container: "#FFDAD6"
    background: "#111411"
    on-background: "#E2E3DE"
    surface: "#111411"
    surface-dim: "#111411"
    surface-bright: "#373A37"
    surface-container-lowest: "#0C0F0C"
    surface-container-low: "#1A1C1A"
    surface-container: "#1E201E"
    surface-container-high: "#282B28"
    surface-container-highest: "#333532"
    on-surface: "#E2E3DE"
    surface-variant: "#414942"
    on-surface-variant: "#C1C9BF"
    outline: "#8B938A"
    outline-variant: "#414942"
    inverse-surface: "#E2E3DE"
    inverse-on-surface: "#2E312E"
    inverse-primary: "#3B6849"
    shadow: "#000000"
    scrim: "#000000"
```

## Typography

Khmer script requires generous line heights (1.45–1.65 for body, 1.25–1.35 for headings) so stacked vowels and subscript consonants never clip. **Kantumruy Pro** anchors display headings, titles, and action labels with clean geometric warmth, while **Noto Sans Khmer** delivers crisp, highly legible body copy and product descriptions.

```yaml
typography:
  display-lg:
    fontFamily: "Kantumruy Pro"
    fontSize: 48px
    fontWeight: 700
    lineHeight: 64px
    letterSpacing: -0.5px
  display-lg-mobile:
    fontFamily: "Kantumruy Pro"
    fontSize: 32px
    fontWeight: 700
    lineHeight: 44px
    letterSpacing: -0.25px
  display-md:
    fontFamily: "Kantumruy Pro"
    fontSize: 36px
    fontWeight: 700
    lineHeight: 48px
    letterSpacing: -0.25px
  display-md-mobile:
    fontFamily: "Kantumruy Pro"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 38px
    letterSpacing: 0px
  headline-lg:
    fontFamily: "Kantumruy Pro"
    fontSize: 28px
    fontWeight: 700
    lineHeight: 40px
    letterSpacing: 0px
  headline-md:
    fontFamily: "Kantumruy Pro"
    fontSize: 22px
    fontWeight: 600
    lineHeight: 32px
    letterSpacing: 0px
  title-lg:
    fontFamily: "Kantumruy Pro"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 28px
    letterSpacing: 0px
  title-md:
    fontFamily: "Kantumruy Pro"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Noto Sans Khmer"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 26px
    letterSpacing: 0px
  body-md:
    fontFamily: "Noto Sans Khmer"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 22px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Kantumruy Pro"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0px
  label-md:
    fontFamily: "Kantumruy Pro"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 18px
    letterSpacing: 0px
  label-sm:
    fontFamily: "Kantumruy Pro"
    fontSize: 11px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0px
```

## Layout & Spacing

Desktop layouts use a centered **Fixed-Max-Width Grid** (`max-w-7xl` / `1280px`) with generous horizontal page margins (`32px` on desktop, `16px` on mobile) and an airy spacing scale. Sections breathe with `64px` vertical separation for an ultra-minimalist gallery feel.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 28px
  gutter-xl: 40px
  section: 64px
  page-margin: 32px
```

## Elevation & Depth

Hierarchy relies on **crisp 1px hairline borders** (`#E5E7EB`) over a pure white (`#FFFFFF`) canvas rather than heavy drop shadows.

## Shapes

Sharper, ultra-minimalist `8px` corners unify cards, containers, inputs, and buttons (`sm: 4px`, `DEFAULT: 6px`, `md/lg/xl: 8px`).

```yaml
rounded:
  sm: 4px
  DEFAULT: 6px
  md: 8px
  lg: 8px
  xl: 8px
  full: 9999px
```

## Motion & Micro-interaction

Interactions feel calm and natural, like leaves settling. Micro-interactions (button hovers, cart badge updates) respond within `150ms`, while card image zooms and hover lifts ease smoothly over `250ms`.

```yaml
motion:
  state-change:
    duration: 150ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 250ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

All interface copy is written in natural, polite, and warm Khmer suitable for Cambodian urban homeowners and plant enthusiasts.

- **Tone:** Welcoming, clear, and nature-focused without overly formal royal or archaic phrasing.
- **Action Labels:** Direct verb phrases in Khmer (e.g., "ទិញឥឡូវនេះ", "ដាក់ក្នុងកន្ត្រក").
- **Pricing & Hours:** Prices use clean USD formatting with `tabular-nums` (`$18.00`), and delivery hours use clear Khmer time indicators (`8:00 ព្រឹក - 6:00 ល្ងាច`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Searchbar** → `@components/searchbar.html` — `searchbar-standard`, `searchbar-with-suggestions`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
