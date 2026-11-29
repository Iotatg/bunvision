# Bunvision design system

Derived from the **"OTT Platform"** shot by Hansraj Gurjar on Dribbble
(`dribbble.com/shots/26837553`). The layout, spacing rhythm and component
vocabulary follow that reference; the code, assets, copy and mark are written
for this project.

---

## 1. Palette

| Token | Value | Use |
|---|---|---|
| `BunBlack` | `#000000` | Ground. True black, not near-black. |
| `BunSurface` | `#0D0D0D` | Sheets and full-bleed panels. |
| `BunCard` | `#141414` | Cards, fields, episode rows. |
| `BunCardHi` | `#1C1C1C` | Raised state, shimmer mid-tone. |
| `BunLine` | `#2A2A2A` | Borders on interactive elements. |
| `BunLineSoft` | `#1E1E1E` | Hairlines between rows. |
| `BunWhite` | `#FFFFFF` | Primary text. |
| `BunGray` | `#9B9B9B` | Body copy. |
| `BunGrayDim` | `#6A6A6A` | Secondary meta. |
| `BunGrayFaint` | `#474747` | Footnotes, placeholders. |
| `BunRed` | `#FF5F4A` | The single accent: CTA, active tab, progress. |
| `BunGold` | `#F5C518` | Score badge and stars only. |

Rules: one red element per region; red never appears as body text; gradients
only as black scrims over artwork, never as decoration.

## 2. Type

Two families, no exceptions.

- **Montserrat** — structure: titles, buttons, chips, labels, tabs.
- **Raleway** — reading: synopsis, descriptions, meta lines.

| Role | Spec |
|---|---|
| `displayLarge` | Montserrat ExtraBold 34 / −0.8 |
| `displayMedium` | Montserrat Bold 27 / −0.5 |
| `headlineLarge` | Montserrat Bold 26 / −0.4 (screen titles) |
| `headlineSmall` | Montserrat Bold 17 (section headers) |
| `titleMedium` | Montserrat SemiBold 14 |
| `titleSmall` | Montserrat SemiBold 12.5 |
| `bodyMedium` | Raleway Regular 13 / 19 |
| `bodySmall` | Raleway Regular 11.5 / 16 |
| `labelLarge` | Montserrat SemiBold 13 (button text) |
| `labelMedium` | Montserrat Medium 11 (chips, tabs) |
| `labelSmall` | Montserrat SemiBold 9 / +0.9 (nav labels, badges, all caps) |

## 3. Geometry

- 4dp grid. Screen gutter **20dp**. Section gap **22dp**. Rail gap **10dp**.
- Poster **2:3**, radius **10dp**. Cards **12dp**. Buttons/fields **8dp**. Pills 50%.
- Bottom bar is **flat** — hairline on top, no floating pill, labels under icons.
- Featured card: portrait, 34dp side inset so neighbours peek, 420dp tall.
- Every touch target ≥ 44dp even when the icon is 17–19dp.

## 4. Motion

| Name | Spec | Use |
|---|---|---|
| `Dough` | spring d 0.70 / s 520 | presses, chips, tab tint |
| `DoughDp` | same, `Dp` | page dots |
| `Settle` | spring d 0.92 / s 240 | route changes |
| `Glide` | cubic-bezier(.22,1,.36,1) | entrances |
| Stagger | 40ms per card, max 7 | rail entrance |

- Press = **0.97** scale, no ripple.
- Route push = fade 300ms + scale 0.96→1. Tab switch = fade + 18dp slide.
- Featured pager: art drifts 16% of width, copy fades to 45% at full swipe,
  auto-advance every 6.5s, paused while dragging.
- Player controls hide after **3.4s**.

## 5. Components

- **PillTabs** — active segment solid white with black text; inactive 8% white.
- **FilterChip** — emoji + label; active is solid red.
- **ScoreBadge** — gold pill, star + one decimal. It is Bunvision's score, not IMDb's.
- **StarsRating** — 5 gold stars, half-star support, value beside.
- **RedButton** — flat `#FF5F4A`, 8dp, Montserrat 13, optional leading icon.
- **OutlineButton** — 30% black fill, 40% white border, used over artwork.
- **PosterCard** — 10dp radius, badge pill bottom-left (`New Episode` red,
  `Series` white), 2dp red progress bar at the base when resumable.
- **EpisodeRow** — number chip, title, runtime, red "Play" affordance.
- **SettingsRow** — 19dp icon, title, 11.5dp subtitle, chevron or toggle.

## 6. Copy voice

Short, specific, no exclamation marks, no marketing verbs.
"Nothing here yet" beats "Oops! Your watchlist is empty 😢".

## 7. What is deliberately different from the reference

- The wordmark is **BUNVISION** with a four-arc play mark, not the reference logo.
- The score badge shows Bunvision's own score instead of an IMDb rating, because
  these titles have no IMDb data in this build.
- Posters are Internet Archive thumbnails, so every card keeps a gradient
  fallback and a scrim — the layout survives a missing image.
