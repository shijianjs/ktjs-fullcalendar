---
slug: /intro
sidebar_position: 1
title: Introduction
---

# Introduction

`ktjs-fullcalendar` is a Kotlin/JS wrapper for [`fullcalendar`](https://github.com/fullcalendar/fullcalendar) from [FullCalendar](https://github.com/fullcalendar/fullcalendar) 7.2.0: every type and member of
the upstream `.d.ts` files becomes an `external` declaration the compiler checks, with no
`dynamic` fallback.

The wrapped surface is the vanilla calendar of the `fullcalendar` 7 package: `createCalendar()` around the `Calendar` class, the typed `CalendarOptions` builder, the `EventInput` / `EventApi` / `EventSourceApi` / `ViewApi` handles, the click and selection info objects, the six view plugins shipped as `fullcalendar/daygrid`, `timegrid`, `multimonth`, `list`, `interaction` and `all`, the five theme plugins (`fullcalendar/themes/*`), `fullcalendar/locales-all`, the companion `@fullcalendar/rrule` and `@fullcalendar/web-component` packages.

## What is wrapped

| Module | Gradle artifact | Upstream |
| --- | --- | --- |
| `ktjs-fullcalendar` | `io.github.shijianjs:ktjs-fullcalendar` | `fullcalendar` 7.2.0 (one npm package with sub-path entries), `@fullcalendar/rrule` 7.2.0, `@fullcalendar/web-component` 7.2.0 |

Upstream is a monorepo of npm packages; only the published `fullcalendar` entry point is wrapped, and every sub-path (`fullcalendar/daygrid`, …) lands in the same Kotlin package as a `JsModule` object.
```mermaid
flowchart TB
  NPM["npm: fullcalendar 7.2.0"] --> CC["createCalendar(el, options)"]
  CC --> CAL["Calendar<br/>next, prev, today, setOption, addEventSource"]
  NPM --> PL["sub-path plugins<br/>daygrid, list, interaction, timegrid, multimonth, adaptive"]
  PL --> MOD["JsModule objects<br/>same Kotlin package"]
  NPM --> API["EventInput / EventApi / EventSourceApi / ViewApi<br/>click &amp; select info"]
  CAL --> K["io.github.shijianjs.ktjs.fullcalendar"]
  MOD --> K
  API --> K
  K --> D["demo: month view + two views"]
```

A calendar is one object with one options record: the wrapper's job is that every option name and every
event field is a typed member rather than a string key.


## License

The wrapper itself is MIT. The upstream `fullcalendar` license differs from it — read the
[license notes](license.md) before shipping it commercially.

## Where to go next

- [Getting started](getting-started.md) — add the dependency, make the first call.
- [API overview](api-overview.md) — package layout, type mapping conventions, common patterns.
- [Demo](demo.md) — see it running in the browser.
