---
sidebar_position: 3
title: API 概览
---

# API 概览

## 包结构

| 包 | 内容 |
| --- | --- |
| `io.github.shijianjs.ktjs.fullcalendar` | 模块对象、视图插件（`dayGridPlugin`、`timeGridPlugin`、`multiMonthPlugin`、`listPlugin`、`interactionPlugin`、`allPlugins`）、主题插件（`classicThemePlugin`、`monarchThemePlugin`、`breezyThemePlugin`、`formaThemePlugin`、`pulseThemePlugin`）、`allLocales`、`rrulePlugin` 与 `createCalendar` |
| `…fullcalendar.core` | `Calendar`、`CalendarOptions`、`ToolbarInput` / `ButtonInput`、`calendarOptions` / `toolbar` / `buttonInput` / `buttonsMap` 构造器、事件与事件源句柄、带类型的回调信息对象、`Formatting` 类型与 `LocaleInput` |
| `…fullcalendar.core` | `EventInput`、`EventApi`、`EventSourceApi`、`ViewApi`，以及 `DateInput` / `DurationInput` / `FormatterInput` 联合类型 |
| `…fullcalendar.webcomponent` | `FullCalendarElement`、`createFullCalendarElement`、`registerFullCalendarElement`、主题样式加载器，以及 `@fullcalendar/web-component` 自带构建的插件值 |

```mermaid
flowchart LR
    MOD["视图 + 主题插件"] --> PLUG["plugins = arrayOf(dayGridPlugin, monarchThemePlugin)"]
    OPT["calendarOptions / toolbar / eventInput 构建器"] --> CAL
    PLUG --> CAL["createCalendar(host, options)"]
    CAL --> API["addEvent / getEvents / changeView / EventApi / ViewApi"]
    WC["@fullcalendar/web-component<br/>createFullCalendarElement"] --> CAL2["FullCalendarElement.getApi()"]
    CAL2 --> API
```

## 本 wrapper 的约定

- 包没有以 ES 具名绑定形式暴露的导出，都通过 external object 取：Kotlin 会把
  `@JsModule("pkg") external object X { @JsName("default") val y }` 编译成 `import * as X from 'pkg'`。
  直接写 `@JsModule` + `@JsName` 声明会编译成默认导入，对 `fullcalendar/*` 在打包阶段就失败。
- `Calendar` 是命名空间里的构造器值，不是 `external` 类声明目标，所以 `createCalendar()` 用一行
  `new` shim 创建实例。
- 联合类型的入参（`DateInput`、`DurationInput`、`FormatterInput`）是不透明接口 + 每个分支一个同名工厂：
  `DateInput("2026-11-16")`、`DateInput(date)`、`DateInput(1_760_000_000_000.0)`、`FormatterInput("HH:mm")`。
- 选项与事件都用 `unsafeJso` 构造器：`calendarOptions { … }`、`eventInput { … }`、`toolbar { … }`、
  `buttonInput { … }`。自定义工具栏按钮用 `buttonsMap("addEvent" to buttonInput { … })` 组装。
- 事件支持循环：`EventInput` 同时带简单字段（`daysOfWeek`、`startTime`、`endTime`、`startRecur`、
  `endRecur`、`duration`）和给 `rrulePlugin` 用的 `rrule` / `exrule` / `exdate`。具名时区用 `timeZone`、
  `locales = allLocales` 与 `LocaleInput`。
- `formatIso(date, true)` 与上游一致，保留时区偏移 —— 它是 ISO **时刻**而不是纯日历日，
  应按时区时间戳处理，不要当作 `"2026-11-16"`。
- 主题也是值：把对应的 `*ThemePlugin` 放进 `plugins`，并加载 `skeleton.css` + `themes/<name>/theme.css` +
  调色板样式表；没有主题插件时 JS 发出的类名匹配不到任何规则，且不报错。

## Web Component

`@fullcalendar/web-component` 封装在 `…fullcalendar.webcomponent`。它自带一份 FullCalendar 内核副本，
所以 `FullCalendarElement` 只接受该包导出的 `webComponent*Plugin`，不能混用 vanilla 插件值：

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
            element.getApi() // vanilla Calendar API
        }
    }
}
```

元素必须先连到 DOM 再赋值 `options`（上游的 `connectedCallback` 会重置提前设置的选项）。
`createWebComponentAllElement()` 走 `all` 入口，强制启用视图插件。

## 有意放宽的类型

| 成员 | Kotlin 类型 | 原因 |
| --- | --- | --- |
| `CalendarOptions.height` / `contentHeight` / `dayMaxEvents` / `dayMaxEventRows` | `JsAny` | 上游混用数字、CSS 长度字符串与 `"auto"` |
| `CalendarOptions.now` / `nowIndicator` / `nowIndicatorSnap` / `navLinkDayClick` / `navLinkWeekClick` | `JsAny` | 上游接受值或回调、视图名或处理器 |
| `CalendarOptions.buttonText` / `buttons` / `views` / `buttonDisplay` | `JsAny` | 按名称索引的记录；自定义按钮用 `buttonsMap` / `buttonInput` 构造 |
| `CalendarOptions.eventOverlap` / `selectOverlap` | `JsAny` | 上游联合类型包含 allow 断言函数 |
| `CalendarOptions.eventDidMount` / `eventWillUnmount` / `eventContent` | `(JsAny) -> Unit` | 载荷是结构化的 Preact/渲染类型 |
| `ToolbarInput.start` / `center` / `end` / `left` / `right` | `String?` | 上游是逗号分隔的命令字符串，不是类型化枚举 |
| `CalendarOptions.events` | `EventSourceInput` | 已类型化的联合，提供数组 / URL / 函数 / 事件源对象的 `EventSourceInput(...)` 工厂 |

每一条都记在 `docs/development/technical-decisions.md`。
