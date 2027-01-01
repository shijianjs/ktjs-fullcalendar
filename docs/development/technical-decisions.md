# Technical decisions

Decisions taken while wrapping `fullcalendar` 7.2.0. Each one is either forced by the upstream
declarations or by a Kotlin/JS limitation; none of them is incidental.

## 1. Every entry point is bound through an external object

`fullcalendar` exports `Calendar` as a named binding and the *same* constructor as its default
export; each sub-path (`fullcalendar/daygrid`, …) has **only** a default export. Kotlin/JS compiles
an `@JsModule` + `@JsName` *declaration* into a **default** import, so binding `dayGrid`'s plugin
declaration that way produces `import plugin from 'fullcalendar/daygrid'` and webpack rejects the
import for a module that has named exports (`export 'default' … was not found`).

An `@JsModule` external *object* becomes `import * as daygrid from 'fullcalendar/daygrid'`, which
works for both shapes. The wrapper therefore declares `FullCalendarModule`, `DayGridModule`,
`TimeGridModule`, `MultiMonthModule`, `ListModule`, `InteractionModule` and `AllModule`, each with a
`@JsName("default")` member where upstream has one, and exposes the plugins as Kotlin properties.

## 2. `Calendar` is created through a `new` shim

The class is a value inside the namespace (`FullCalendarModule.calendarConstructor`), not something
Kotlin can declare as an `external` constructor on a class that also has to live in a specific
module object. `createCalendar` therefore applies a one-line
`js("(constructor, element, options) => new constructor(element, options)")` to the constructor
value. Kotlin type-safety still holds: the shim's signature is `(JsAny, HTMLElement, CalendarOptions)
-> Calendar`.

## 3. Optional arguments keep their upstream nullability instead of `null` defaults

`Calendar.select(spanOrStart, end)`, `addEvent(event, source)`, `formatIso(date, omitTime)` and
`changeView(viewType, dateOrRange)` all take `JsAny?` / `Boolean?` at the position upstream marks
optional, and the Kotlin caller passes the value it means. No overload set is invented, because
upstream reads `undefined` in ways an explicit `null` would not reproduce (`addEvent` treats a
missing source differently from a `null` one).

## 4. Union inputs are opaque interfaces with same-name factories

`DateInput` (`Date | string | number | …`), `DurationInput` and `FormatterInput` are interfaces
with one factory per branch: `DateInput("2026-11-16")`, `DateInput(date)`,
`DateInput(1_760_000_000_000.0)`, `DurationInput("2 days")`, `DurationInput(millis)`. Returning a
value from the library and passing one in use the same type, so a returned date can be fed back.

## 5. Options and events are `unsafeJso` builders

`calendarOptions { … }`, `toolbar { … }` and `eventInput { … }` are `unsafeJso` blocks over the
corresponding external interface. Leaving a property unset keeps it absent from the object, which is
what upstream distinguishes from an explicit `null` (for example `headerToolbar = null` removes the
toolbar, while not setting it keeps the default).

## 6. `formatIso` keeps the timezone offset

Upstream 7 returns a zoned ISO string: with `omitTime = true` the test still observed
`2026-11-16T17:00:00+08:00`. The wrapper does not normalise that, and the test asserts only the date
prefix; treating the value as a bare `"YYYY-MM-DD"` would be wrong.

## 7. Deliberately loose types

The event, source, view and selection info objects are now modelled one by one (`EventChangeInfo`,
`DatesSetInfo`, `EventDropInfo`, …). What stays loose is only where upstream itself is a union or an
open record:

| Member | Kotlin type | Reason |
| --- | --- | --- |
| `CalendarOptions.height`, `contentHeight`, `dayMaxEvents`, `dayMaxEventRows` | `JsAny` | upstream is `number \| "auto" \| "100%"` / `boolean \| number \| "auto"` |
| `CalendarOptions.now`, `nowIndicator`, `nowIndicatorSnap`, `navLinkDayClick`, `navLinkWeekClick` | `JsAny` | upstream accepts a date/value *or* a callback, or a view name *or* a click handler |
| `CalendarOptions.buttonText`, `buttons`, `views`, `buttonDisplay` | `JsAny` | per-key records (`buttonsMap` / `buttonInput` build the custom-button record) |
| `CalendarOptions.eventOverlap`, `selectOverlap` | `JsAny` | upstream is `boolean \| "background"`/allow predicate; kept as the raw union |
| `CalendarOptions.eventDidMount`, `eventWillUnmount`, `eventContent` | `(JsAny) -> Unit` | the mount info / content generator payload is a structural Preact render type |
| `ToolbarInput.start` / `center` / `end` / `left` / `right` | `String?` | upstream is a comma-separated command string, not an enum |
| `Calendar.select`, `changeView` range argument | `DateSpanInput` / `DateRangeInput` / `JsAny?` | `select` has typed overloads; `changeView` accepts a range object *or* a date |

Every row is a boundary of the upstream `any`/union, not a shortcut. `@fullcalendar/web-component`'s
`options` property takes the same `CalendarOptions` record.

## 8. The first paint is asynchronous, so tests assert synchronously

`Calendar` renders through a `DelayedRunner`, so its DOM tree appears after the constructor returns.
The jsTest suite therefore asserts on the API (`view.type`, `view.title`, `getEvents()`,
`formatIso`) instead of on DOM children, and the DOM assertions live in the Playwright suite
(`:demo:e2eTest`), which waits for the rendered tree.

## 9. FullCalendar 7 hashes its CSS class names

`fullcalendar/skeleton.css` ships CSS-module class names (`.fc-5r`, `.fc-h9`, …), so the historic
`.fc` / `.fc-daygrid` selectors do not exist any more. The demo marks its calendar host with
`data-calendar`, and the e2e suite waits for and reads that host instead of guessing at
generated class names.

## 10. Styles come from the npm package, not from a CDN

The demo's `calendarStyles` Gradle task copies `skeleton.css`, every `themes/*/theme.css` and every
palette sheet out of the npm workspace (`build/js/node_modules/fullcalendar`) into the demo
resources, rewriting palette `:root` selectors to `.fc-palette-*` classes (see §14), so the page
renders in the Playwright suite with no network dependency. It is ordered after `kotlinNpmInstall`,
because the npm workspace is what provides those files.

## 11. The lock file is regenerated against the official registry

`kotlin-js-store/package-lock.json` is committed, so CI (which has no mirror) resolves exactly what a
local build resolves. Adding `fullcalendar` therefore required `gradlew --stop` followed by
`kotlinUpgradePackageLock` with `npm_config_registry=https://registry.npmjs.org`; the Aliyun mirror in
`~/.gradle/init.d` only affects Maven artifacts.

## 12. Localised documentation lives directly under `current/`

Docusaurus resolves a translated doc by its **doc id**, so
`i18n/zh-Hans/docusaurus-plugin-content-docs/current/user-guide/api-overview.md` is the only correct
location for `user-guide/api-overview`. An extra `docs/` segment silently falls back to the English page.


## 13. `@fullcalendar/web-component` carries its own copy of the core

`@fullcalendar/web-component` bundles a *second* FullCalendar core and plugin set inside its own
`chunks/`. A `FullCalendarElement` rejects plugin values imported from `fullcalendar/daygrid` with
"plugin must be from the same instance of FullCalendar". The web-component wrapper therefore pairs
the element with the plugin values exported by `@fullcalendar/web-component/<view>` and
`@fullcalendar/web-component/themes/<name>` (declared in `WebComponentPlugins.kt`), not with the
vanilla plugin accessors. `WebComponent.kt` also exposes `createWebComponentAllElement()` from
`@fullcalendar/web-component/all`, which forces the view plugins on.

The element must be connected to the DOM before `options` is assigned: upstream's
`connectedCallback` resets options that were set while detached, so `createFullCalendarElement()`
returns a detached element and the caller appends it first. `registerFullCalendarElement()` uses a
dynamic `import('@fullcalendar/web-component/global')` because that module is side-effect-only;
there is no named export to bind in a static `@JsModule`.

## 14. All themes and palettes are copied; palettes are scoped to a class

The demo recreates the official theme/colour picker. `calendarStyles` copies `skeleton.css`, all
five `themes/*/theme.css` and every palette sheet into the demo resources. Palette files declare
their custom properties on `:root`, which does not match inside the page's shadow tree and would
make two palettes loaded together collide on the document root. The copy task therefore rewrites
`:root` in each palette to `.fc-palette-<theme>-<palette>` (classic uses `.fc-palette-classic`).
The calendar host carries that class in its `class` option, so one palette wins per calendar
instance and every palette sheet can be re-hosted side by side.

All theme plugins are exposed from the wrapper (`formaThemePlugin`, `monarchThemePlugin`,
`breezyThemePlugin`, `pulseThemePlugin`, `classicThemePlugin`). Switching theme or palette destroys
and recreates the calendar with the same view type and current date, because a theme plugin cannot
be swapped by `setOption`; the event model (`demoEvents`) is the source of truth and is re-supplied
through the `events` option. `eventChange` copies dragged/resized dates back into that model.

## 15. The demo uses the official homepage/demos data

`OfficialDemoData.kt` is a direct port of the generator the fullcalendar.io site ships: one filled
current week (`BASE_WEEK` plus the clash pair for the Thursday overlap) and three rolling week
templates (`WEEK_PATTERNS`) with the quiet-mode weekday filter (`QUIET_SKIP_WEEKDAYS`). Week offsets
run from -6 to +10 around today; weekdays start on Sunday. Timed events use `YYYY-MM-DDTHH:mm:ss`
strings and the calendar runs in `timeZone = "UTC"` like the official demo, so the grid looks the
same in every local time zone. The month demo options follow the official month config: `dayGridMonth`
/ `dayGridWeek` / `listWeek`, `weekNumbers`, `navLinks`, `eventMaxStack = 2`, `dayMaxEvents`, and the
`Add Event` button goes through `buttonsMap("addEvent" to buttonInput { … })`.
