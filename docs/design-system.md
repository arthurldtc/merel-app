# Merel Design System

Version 1, 2 November 2026. Source of truth for values: `design/tokens.json`. This document sets out how to use them; if the two ever differ, `tokens.json` wins.

Merel is a European, open source health and wellbeing tracking app whose data stays encrypted on the phone. The visual identity is called **Foyer** (French for "home"): health kept at home, like polished pebbles. It must feel native on each system (Android first, iOS later) while staying recognisable through its colors and shapes. This system is the reference for the Android app (Jetpack Compose), the iOS app (SwiftUI, later) and the website.

Interface copy exists in French and English; examples are given in both.

## Principles

- **Reassure without alarming.** The register is that of a good family doctor: calm, warm, precise. Never that of an antivirus.
- **Privacy is visible.** Every screen showing data carries the "Stored on your phone" indicator (PrivacyIndicator component). No padlock, shield or key.
- **Native first.** Interface text uses the system font; the identity comes from the colors, the pebbles and the figures in Atkinson Hyperlegible Next.
- **Wellbeing, not diagnosis.** No wording or visual suggests a medical diagnosis.

## Content and tone

- **French uses the formal "vous" everywhere**, in the app and on the web: « Vos données restent sur votre téléphone. » English uses a plain, direct "you": "Your data stays on your phone."
- First-person action buttons are allowed when users act for themselves: « Créer ma clé de récupération » / "Create my recovery key", « Me prévenir du lancement » / "Notify me at launch".
- Short sentences, simple words, active voice. One welcome sentence, not a paragraph.
- Sentence case for all interface text, in both languages.
- **Compare users to themselves, never to a medical norm**: « Dans votre plage habituelle » / "Within your usual range", « Comme les jours précédents » / "Same as previous days". Forbidden: "normal", "abnormal", "risk", "alert", "to watch", and any clinical vocabulary.
- For any health question, refer to a professional: « Pour toute question sur votre santé, parlez-en à un professionnel. » / "For any question about your health, talk to a professional."
- No injunctions and no guilt about weight, food or activity. No "Well done!" on weight loss.
- The privacy promise is always worded the same way: « Personne d'autre que vous ne peut les lire, pas même nous. » / "Nobody but you can read them, not even us."
- Numbers follow the user's locale. French: thin space before thousands (`7 842`), decimal comma (`72,4 kg`), times as « 7 h 45 » in text and `23:20` in charts. English: comma before thousands (`7,842`), decimal point (`72.4 kg`), times following the system's 12 or 24 hour setting.
- No emoji in the interface.

## Color

Two families that never mix: **the brand** (pine green) and **the groups** (five earth and garden colors).

- Screen background `bg`, cards and fields `surface`, secondary containers `surface-2`, navigation bar `surface-nav`.
- Primary text `ink`, secondary text `ink-muted`. Both are readable on `bg`, `surface`, `surface-2`, `primary-tint` and every `*-tint`.
- `primary` is only for the brand and for interaction: primary button, active navigation item, links, `focus-ring`. Text on `primary` uses `on-primary`, never a literal white (the dark theme lightens `primary`).
- `primary-tint` carries trust: background of the privacy indicator, of the active navigation item and of "Calculated on your phone" callouts.
- `line` is decorative (dividers). A field or control border uses `outline`.

### The five groups

Every topic belongs to a group and takes its color. Five groups at most: a new topic joins an existing group.

| Group (EN / FR) | Topics | Marker | Background | Text |
|---|---|---|---|---|
| Movement / Mouvement | steps, activities, workouts, distance | `movement` | `movement-tint` | `movement-text` |
| Heart / Cœur | resting heart rate, variability, breathing | `heart` | `heart-tint` | `heart-text` |
| Rest / Repos | sleep, naps, mood, mindfulness | `rest` | `rest-tint` | `rest-text` |
| Nutrition / Alimentation | meals, hydration, caffeine | `nutrition` | `nutrition-tint` | `nutrition-text` |
| Body / Corps | weight, measurements, temperature, cycle | `body` | `body-tint` | `body-text` |

- The **marker** colors pebbles, bars and lines. The **background** colors the card or the topic header, with text in `ink`. The **text** color is used for the group name.
- A group color is **never alone**: it always comes with the group or topic name (for color-blind users).
- A group color **never** colors navigation, a button or a system message.
- The hero card (the most important figure of the day, one per screen) uses its group's `*-text` as background, with text in `on-group`. This pair exceeds 6.5:1 for all five groups in both themes. See MetricCard.

### Technical statuses

`error`, `warning` and their `*-tint` signal a problem with **the app** (invalid input, overdue backup), never a health value. Always paired with text and an icon. There is no "success" color: success is expressed in `primary`.

## Typography

- **Interface: the system font.** Roboto on Android, SF Pro on iOS, `system-ui` on the web (`ui` family). It follows the system text size and bold text accessibility settings.
- **Figures and titles: Atkinson Hyperlegible Next** (`display` family), designed for readers with low vision, SIL Open Font License. Bundled in the app (weights 400 and 700, from Google Fonts, with the licence file next to the fonts); never loaded online.
- Keep `display` for the `metric-xl`, `metric-lg`, `metric-md`, `title-screen`, `headline` and `title` styles. Everything else (lists, buttons, settings, paragraphs) uses `ui`.
- A value and its unit: the value in a `metric-*` style, the unit in `body` next to it (`61` then `bpm`).
- Uppercase overlines use `overline`; never uppercase a sentence.
- Respect the user's chosen text size: in Compose, type sizes in `sp`, never `dp`.

| Style | Size / line height | Weight | Use |
|---|---|---|---|
| `metric-xl` | 56 / 60 | 700 | hero card figure |
| `metric-lg` | 48 / 52 | 700 | topic average |
| `metric-md` | 30 / 36 | 700 | card value |
| `title-screen` | 32 / 40 | 700 | "Today" |
| `headline` | 28 / 34 | 700 | flow title |
| `title` | 22 / 28 | 700 | topic title |
| `body-lg` | 18 / 26 | 400 | welcome sentences |
| `body` | 16 / 24 | 400 | running text |
| `body-sm` | 14 / 20 | 400 | descriptions |
| `button` | 16 / 24 | 600 | buttons |
| `label` | 14 / 20 | 600 | topic name |
| `label-sm` | 12 / 16 | 600 | navigation |
| `caption` | 13 / 18 | 400 | dates, axes |
| `overline` | 12 / 16 | 700, +0.06 em | overlines |

## Spacing and layout

- 4-point grid: `space-1` (4) to `space-12` (48). Do not invent in-between values.
- Screen side margin: `space-5` (20). Card padding: `space-5`; compact cards: `space-4`.
- Gap between cards: `space-3` (12). Between sections: `space-6` (24).
- Every interactive element offers a touch target of at least `size-touch` (48).
- Android screen structure: top bar (`size-topbar`), scrolling content, navigation bar (`size-navbar`) with three destinations: Today, Topics, Settings.

## Shapes and radii

- **The pebble is the signature.** A small pebble (`size-pebble`, shape `pebble-a`) precedes every topic name, in the group color.
- Cards have generous corners: `radius-xl` (28); hero card and charts `radius-2xl` (32).
- **The hero card has one cut corner**: three corners in `radius-2xl`, the bottom-start corner in `radius-sm` (bottom left in left-to-right languages, mirrored in right-to-left ones). It is the only card that has it, one per screen.
- Pill buttons (`radius-full`). Chips and navigation indicator in `radius-md`.
- The `pebble-a`, `pebble-b` and `pebble-c` shapes are CSS `border-radius` values. In Compose, `MerelShapes.Pebble` is a `GenericShape` built from the percentages of these tokens.

## Elevation

Layers are told apart by color (`bg` → `surface` → `surface-2`), not by shadow. `shadow-sheet` is reserved for bottom sheets and dialogs on the web, over a `scrim`; in Compose, Material 3 sheets and dialogs provide their own elevation.

## Motion

- State change: `duration-short` with `easing-standard`. Appearance: `duration-medium` with `easing-enter`. Screen transitions: `duration-long`.
- No looping animation, no number that "counts up" to its value. Respect the system's reduced motion setting.

## Iconography

- Rounded outline icons: **Material Symbols Rounded** (Apache 2.0 licence), weight 400, unfilled except for the active navigation item. Size `size-icon`, color of the neighbouring text.
- The mockups use hand-drawn pictograms in the same spirit; they are replaced by Material Symbols Rounded during development.
- Forbidden: padlock, shield, key, green cross, caduceus, electrocardiogram trace.
- Topics have no icon of their own: their marker is the colored pebble.

## Logo

- The **notched pebble**: an asymmetric heart with pebble curves, in a soft gradient from `logo-start` to `logo-end` (diagonal, top left to bottom right). Files in `design/assets/logo/`.
- Clear space: a quarter of the pebble's width all around. Below 24 px, use the flat version (`primary`).
- App icon: pine green tile, light pebble. Label under the icon: « Santé » (French) or "Health" (English).
- Do not stretch, rotate, recolor, crop or add any element.

## Accessibility

- Text contrast: at least 4.5:1 (WCAG AA) in both themes; every pair in this system meets it, most exceed 5:1.
- Controls, borders, chart markers: at least 3:1.
- Visible keyboard focus: 2 px `focus-ring`.
- Charts have a text description (average, minimum, maximum) available to screen readers.
- Both themes follow the system setting; no forced theme.

## Platforms

**Android (Jetpack Compose, Material 3).** Groups and Merel-specific tokens are exposed through `MerelTheme.colors` and `MerelTheme.typography`. No dynamic colors (Material You): the Merel identity takes precedence. Material 3 roles not listed below keep their Material defaults; a component that needs one maps it explicitly.

| Material 3 `ColorScheme` role | Merel token |
|---|---|
| `primary` / `onPrimary` | `primary` / `on-primary` |
| `primaryContainer` / `onPrimaryContainer` | `primary-tint` / `ink` |
| `secondaryContainer` / `onSecondaryContainer` | `primary-tint` / `ink` (tonal button) |
| `background` / `onBackground` | `bg` / `ink` |
| `surface` / `onSurface` | `bg` / `ink` |
| `surfaceVariant` / `onSurfaceVariant` | `surface-2` / `ink-muted` |
| `surfaceContainerLow` | `surface` |
| `surfaceContainer` | `surface-nav` |
| `surfaceContainerHigh`, `surfaceContainerHighest` | `surface-2` (`surfaceContainerHighest` is the switch track) |
| `outline` / `outlineVariant` | `outline` / `line` |
| `error` / `onError` | `error` / `on-error` |
| `errorContainer` / `onErrorContainer` | `error-tint` / `ink` |
| `scrim` | `scrim` |

| Material 3 `Typography` role | Merel style | Used by |
|---|---|---|
| `bodyLarge` | `body` | text field input, list item headline |
| `bodyMedium` | `body-sm` | list item supporting text |
| `bodySmall` | `caption` | text field help and error |
| `labelLarge` | `button` | buttons |
| `labelMedium` | `label-sm` | navigation bar labels |

Material 3 `Shapes`: `extraSmall` to `extraLarge` use `radius-xs`, `radius-sm`, `radius-md`, `radius-lg` and `radius-xl`.

Before Compose draws its first frame, the window theme shows `bg` (generated as an Android color resource), on the Android 12+ launch screen as well.

**iOS (SwiftUI), later.** Same tokens, exported as a color catalog with light and dark variants; SF Pro system font for `ui`.

**Web, when `web/` exists.** CSS variables for this system (`--primary`, `--space-5`…) and style classes (`.metric-xl`, `.body`…).

## Components

### Button

Pill-shaped action button, in three variants: primary, tonal and text.

**When to use.** Primary (`primary`, height `size-button`) for the single action that moves the screen forward: "Get started", "Create my recovery key". Tonal (`primary-tint`, text `ink`) for an alternative of the same level: "Later". Text (`primary`) for a secondary action: "How does it work?".

**What you provide.** The label (a verb, two to four words), the variant, the action, an optional disabled state.

**Rules.**
- A single primary button per screen, at the bottom of the screen in flows.
- Shape `radius-full`, label in the `button` style, touch target of at least `size-touch`.
- Disabled: content at `opacity-disabled`, never a different color.
- Never a group color on a button.

**Compose.** Material 3 `Button` (primary), `FilledTonalButton` (tonal) and `TextButton`, under `MerelTheme`; height `MerelDimens.sizeButton`.

### PrivacyIndicator

Discreet chip reminding users where their data lives: "Stored on your phone".

**When to use.** Under the title of every screen showing data (today's dashboard, topics), and under a calculation ("Calculated on your phone").

**What you provide.** The text: "Stored on your phone" or "Calculated on your phone" (« Stocké sur votre téléphone », « Calculé sur votre téléphone »). Nothing else.

**Rules.**
- Background `primary-tint`, text `ink`, phone icon at `size-icon-sm`, height `size-chip`, radius `radius-md`.
- Never a padlock, shield or key. Never red or orange: it is reassuring information, not an alert.
- Not interactive by default. If it opens an explanation, it becomes a button with a `size-touch` touch target.

**Compose.** A visually neutral disabled `AssistChip`, or a `Row` with background `MerelTheme.colors.primaryTint` and `MerelShapes.medium`.

### GroupMarker

Small colored pebble followed by the name of a group or topic: Merel's visual signature.

**When to use.** Before every topic name: in a card, a topic header, a chart legend.

**What you provide.** The group (Movement, Heart, Rest, Nutrition, Body) and the label (the group or topic name).

**Rules.**
- Pebble of `size-pebble`, shape `pebble-a`, in the group's marker color (`movement`, `heart`…). Label in the `label` style, in the group's `*-text` color.
- The pebble is never alone: always followed by a label.
- Topics have no icon of their own; the pebble takes its place.

**Compose.** `GroupMarker(group = MerelGroup.Rest, label = stringResource(R.string.topic_sleep))`: a `Box` of `MerelDimens.sizePebble` with `MerelShapes.Pebble`.

### MetricCard

Card showing a topic's value for the day, in two variants: hero and standard.

**When to use.** On today's dashboard: a single hero card (the main figure, often steps), then standard cards in a two-column grid. The whole card is tappable and opens the topic.

**What you provide.** The group, the topic name, the value and its unit, a context line ("11:20 pm to 7:05 am", "Within your usual range"), the destination. For the hero card, an optional progress (value and goal set by the user).

**Rules.**
- Standard: group `*-tint` background, radius `radius-xl`, padding `space-5` (or `space-4` when compact), GroupMarker, value in `metric-md`, unit in `body`, context in `caption` in `ink`.
- Hero: group `*-text` background, text in `on-group`, value in `metric-xl`, radius `radius-2xl` except the bottom-start corner in `radius-sm` (the cut pebble). One per screen.
- The context line compares users to themselves, never to a medical norm.
- No red or green "trend" arrow: a change is described in words.

**Compose.** `MetricCard(group, label, value, unit, context, onClick)` and `HeroMetricCard(...)`; hero shape: `MerelShapes.HeroCard`.

### BarChart

Chart with rounded bars ("pebbles in a column") to follow a value day by day over a period.

**When to use.** On a topic screen, for the week, month or year.

**What you provide.** The dated values, the group (for the color), the axis bounds, the average, and a summary sentence for screen readers (average, minimum, maximum).

**Rules.**
- Solid bars in the group's marker color, rounded ends; today's value in `ink`, so it stands out by lightness, not only by hue.
- Average as a 2 px dotted line in the group's `*-text` color, with a written legend.
- Axis and legends in `caption`, color `ink-muted`. Card `surface`, radius `radius-2xl`.
- No "normal" zone and no medical threshold. A usual range, if shown, is computed from the user's own history and named as such.
- Period change animated with `duration-medium`, unless reduced motion is on.

**Compose.** `BarChart(values, group, average, summary)` drawn on a `Canvas`; `semantics { contentDescription = summary }`.

### SegmentedControl

Period selector with two or three segments: Week, Month, Year.

**When to use.** At the top of a topic screen, to change the chart period.

**What you provide.** The labels (three at most), the active segment, the change action.

**Rules.**
- Track `surface-2`, active segment `surface` with bold text, radius `radius-md` inside a pill-shaped track.
- Short labels in `body-sm`, color `ink`. Effective touch height of `size-touch` (margins included).
- On a colored topic header, the track uses a stronger version of the group's `*-tint`.

**Compose.** Restyled Material 3 `SingleChoiceSegmentedButtonRow`, or a `Row` of selectable `Surface` items with `Role.RadioButton`.

### NavigationBar

Bottom navigation bar with three destinations: Today, Topics, Settings.

**When to use.** On top-level screens. It is hidden in flows (onboarding, backup) and on detail screens.

**What you provide.** The active destination.

**Rules.**
- Background `surface-nav`, height `size-navbar`. Active item: `primary-tint` indicator of 64 × 32, radius `radius-md`, text `ink`; inactive items in `ink-muted`.
- Labels always visible, in `label-sm`. Material Symbols Rounded icons, filled for the active item.
- Never a group color in the bar: navigation belongs to the brand.

**Compose.** Material 3 `NavigationBar` and `NavigationBarItem` with `indicatorColor = MerelTheme.colors.primaryTint`.

### OptionRow

Option card with a title, a description and, if the option is optional, a switch.

**When to use.** To present a choice that needs explaining: backup recovery methods, data sources, privacy settings.

**What you provide.** The title, the description (one sentence), the state (included, on, off), an optional badge ("Always included"), the change action.

**Rules.**
- Card `surface`, radius `radius-xl`, padding `space-5`. Title in `label` at 16, description in `body-sm` in `ink-muted`.
- Included, non-editable option: 2 px `primary` outline and `primary-tint` badge, no switch.
- Switch: `surface-2` track bordered with `outline` when off, `primary` when on, `on-primary` thumb. The whole card is the touch target.
- The description says what the option brings, not how it works technically.

**Compose.** `ListItem` inside a `Card`, with a `Switch` (`MerelTheme` colors) and `Modifier.toggleable` on the whole row.

### TextField

Input field with a visible label, help text and error message.

**When to use.** For any free input: waiting list email address, measurement name, manual entry of a value.

**What you provide.** The label, the input type (matching keyboard), optional help text, the validation rule and its message.

**Rules.**
- Label always visible above the field, in `label`; never only a placeholder inside the field.
- Field `surface`, 1.5 px `outline` border (3:1 on every background), radius `radius-md`, height 56. Focus: `focus-ring`.
- Error: `error` border, message in `caption` in `error` with an icon, saying how to fix it. No apology, no "invalid".
- Validate when the field loses focus, not on every keystroke.

**Compose.** Material 3 `OutlinedTextField`, `supportingText` for help and error, `isError`, `KeyboardOptions(keyboardType = KeyboardType.Email)`.

### RecoveryKey

Numbered grid of the 24 words of the backup recovery key.

**When to use.** In the backup activation flow: first as a preview (empty slots), then to show the words to write down, then to check a few randomly chosen words.

**What you provide.** The 24 words (generated and kept on the device only), and the state: preview, display or verification.

**Rules.**
- Three columns of eight, numbered 1 to 24 in vertical reading order, numbers in `ink-muted`, words in `body` with tabular figures.
- Words are shown only on request, never in a screenshot: in Compose, `FLAG_SECURE` on the display screen.
- No "Copy" button: the key is written down on paper. The copy says so simply.
- Never a drawn padlock or key.

**Compose.** `LazyVerticalGrid` with three columns, or a `Row` of three `Column`s; `Modifier.semantics { contentDescription = "Word 1 of 24: …" }` (from a string resource) in display mode.

## Assets

### Logo

The Merel logo, the notched pebble: an asymmetric heart with pebble curves. Files in `design/assets/logo/`.

- `merel-logo.svg`: main version, gradient from `logo-start` to `logo-end` on a light background.
- `merel-logo-dark-background.svg`: light gradient for dark backgrounds.
- `merel-logo-flat.svg`: single ink in light-theme `primary` (#1F5A47), for sizes below 24 px and one-color printing.
- `merel-logo-white.svg` and `merel-logo-black.svg`: single white or black ink, for photo backgrounds and engraving.

Clear space: a quarter of the pebble's width. Do not stretch, rotate, recolor, crop or add any element. The Merel name and logo are trademarks and are not covered by the code licence.

### Icons

App icons, light pebble on a pine green tile. Files in `design/assets/icons/`.

- `AppIcon-light-1024.svg`, `AppIcon-dark-1024.svg`, `AppIcon-tinted-1024.svg`: 1024 px iOS icon in light, dark and tinted variants, without rounded corners (the system applies the mask).
- `play-store-512.svg`: Google Play listing icon.

The Android adaptive icon (three layers: background, foreground, monochrome) will be produced as XML drawables in `android/` from these SVGs. Label under the icon: « Santé » (French) or "Health" (English).
