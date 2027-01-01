---
sidebar_position: 3
title: API overview
---

# API overview

## Package layout

| Package | Contents |
| --- | --- |
| `io.github.shijianjs.ktjs.fullcalendar` | module objects, the view plugins (`dayGridPlugin`, `timeGridPlugin`, `multiMonthPlugin`, `listPlugin`, `interactionPlugin`, `allPlugins`), the theme plugins (`classicThemePlugin`, `monarchThemePlugin`, `breezyThemePlugin`, `formaThemePlugin`, `pulseThemePlugin`), `allLocales`, `rrulePlugin`, and `createCalendar` |
| `…fullcalendar.core` | `Calendar`, `CalendarOptions`, `ToolbarInput` / `ButtonInput`, `calendarOptions` / `toolbar` / `buttonInput` / `buttonsMap` builders, event and event-source handles, typed callback info objects, `Formatting` types and `LocaleInput` |
| `…fullcalendar.core` | `EventInput`, `EventApi`, `EventSourceApi`, `ViewApi`, and the `DateInput` / `DurationInput` / `FormatterInput` unions |
| `…fullcalendar.webcomponent` | `FullCalendarElement`, `createFullCalendarElement`, `registerFullCalendarElement`, theme style loaders, and the plugin values of the bundled `@fullcalendar/web-component` build |

```mermaid
flowchart LR
    MOD["view + theme plugins"] --> PLUG["plugins = arrayOf(dayGridPlugin, monarchThemePlugin)"]
    OPT["calendarOptions / toolbar / eventInput builders"] --> CAL
    PLUG --> CAL["createCalendar(host, options)"]
    CAL --> API["addEvent / getEvents / changeView / EventApi / ViewApi"]
    WC["@fullcalendar/web-component<br/>createFullCalendarElement"] --> CAL2["FullCalendarElement.getApi()"]
    CAL2 --> API
```

## Conventions this wrapper follows

- Named or default exports that a package does not expose as ES named bindings are reached through
  an external object: Kotlin compiles `@JsModule("pkg") external object X { @JsName("default") val y }`
  into `import * as X from 'pkg'`. A plain `@JsModule` + `@JsName` declaration would compile into a
  default import and fail at bundle time for `fullcalendar/*`.
- `Calendar` is a constructor value inside the namespace, not an `external` class declaration target,
  so `createCalendar()` uses a one-line `new` shim.
- Union inputs (`DateInput`, `DurationInput`, `FormatterInput`) are opaque interfaces with one
  same-named factory per branch: `DateInput("2026-11-16")`, `DateInput(date)`,
  `DateInput(1_760_000_000_000.0)`, `FormatterInput("HH:mm")`.
- Options and events are `unsafeJso` builders: `calendarOptions { … }`, `eventInput { … }`,
  `toolbar { … }`, `buttonInput { … }`. Custom toolbar buttons are collected with
  `buttonsMap("addEvent" to buttonInput { … })`.
- Events can be recurring: `EventInput` carries both the simple fields (`daysOfWeek`, `startTime`,
  `endTime`, `startRecur`, `endRecur`, `duration`) and the `rrule` / `exrule` / `exdate` fields for
  `rrulePlugin`. Named time zones come with `timeZone`, `locales = allLocales` and `LocaleInput`.
- `formatIso(date, true)` follows upstream and keeps the timezone offset — it is an ISO *instant*,
  not a bare calendar day, so treat it as a timestamp rather than as `"2026-11-16"`.
- Themes are values too: put the matching `*ThemePlugin` in `plugins` and load
  `skeleton.css` + `themes/<name>/theme.css` + a palette sheet. Without the plugin the emitted
  class names match nothing in the theme CSS, silently.

## Web component

`@fullcalendar/web-component` is wrapped in `…fullcalendar.webcomponent`. It bundles its own copy of
the FullCalendar core, so a `FullCalendarElement` only accepts the `webComponent*Plugin` values
exported by that package rather than the vanilla plugin values:

```kotlin
registerFullCalendarElement().then {
    loadSkeletonStyles().then {
        loadClassicThemeStyles().then {
            val element = createFullCalendarElement()
            document.body.appendChild(element)
            element.options = calendarOptions {
                plugins = arrayOf(webComponentDayGridPlugin, webComponentClassicThemePlugin)
                initialView = "dayGridMonth"
            }
            element.getApi() // the vanilla Calendar API
        }
    }
}
```

The element must be appended before `options` is assigned (upstream resets early options in
`connectedCallback`). `createWebComponentAllElement()` uses the `all` entry point, which forces the
view plugins on.

## What is deliberately typed loosely

| Member | Kotlin type | Why |
| --- | --- | --- |
| `CalendarOptions.height` / `contentHeight` / `dayMaxEvents` / `dayMaxEventRows` | `JsAny` | upstream mixes numbers, CSS length strings and `"auto"` |
| `CalendarOptions.now` / `nowIndicator` / `nowIndicatorSnap` / `navLinkDayClick` / `navLinkWeekClick` | `JsAny` | upstream accepts a value or a callback, a view name or a handler |
| `CalendarOptions.buttonText` / `buttons` / `views` / `buttonDisplay` | `JsAny` | per-key records; build the custom-button record with `buttonsMap` / `buttonInput` |
| `CalendarOptions.eventOverlap` / `selectOverlap` | `JsAny` | upstream union includes an allow predicate |
| `CalendarOptions.eventDidMount` / `eventWillUnmount` / `eventContent` | `(JsAny) -> Unit` | the payload is a structural Preact/render type |
| `ToolbarInput.start` / `center` / `end` / `left` / `right` | `String?` | upstream is a comma separated command string, not an enum |
| `CalendarOptions.events` | `EventSourceInput` | typed union with `EventSourceInput(...)` factories for arrays, URLs, functions and source objects |

Each of these is recorded in `docs/development/technical-decisions.md`.
