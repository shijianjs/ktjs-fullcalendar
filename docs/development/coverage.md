# API Coverage

## 来源与范围

- 来源：`fullcalendar` 7.2.0（npm），源码克隆 `S:/workspace/github/fullcalendar/fullcalendar`
- 声明文件：`packages/vanilla/src/{Calendar.tsx,options.ts}`、`packages/preact/src/{api,interactions,calendar-utils}`，
  以及发布包里的 `index.d.ts`、`daygrid.d.ts`、`timegrid.d.ts`、`multimonth.d.ts`、`list.d.ts`、
  `interaction.d.ts`、`all.d.ts`、`preact.d.ts`
- 核对日期：2027-01-01
- 范围：`fullcalendar` 包对 vanilla 用户可见的 API —— `Calendar` 类与其方法、`CalendarOptions`、
  事件与事件源、视图句柄、点击/选择/拖拽回调的入参、六个开源视图插件、五个主题插件、
  `fullcalendar/locales-all`，以及同版本配套的 `@fullcalendar/rrule`、`@fullcalendar/web-component`。
- 不纳入统计：`@full-ui/headless-calendar`、`@fullcalendar/core-types` 的内部类型、`preact`/`react`/
  `vue`/`angular` 集成包（它们是另外的 npm 包，见「明确不做」）。

## 统计

| 状态 | 数量 |
|---|---:|
| 总计 | 26 |
| 已完成 | 22 |
| 明确不做 | 4 |
| 待完成 | 0 |

已完成分组（不逐项列名，实现见源码）：

1. `createCalendar` 与 `Calendar` 的构造（`FullCalendar.kt` 的 `newCalendar` shim）
2. 六个视图插件值、`allPlugins`，以及五个主题插件（`classic` / `monarch` / `breezy` / `forma` /
   `pulse`）与 `fullcalendar/locales-all`（`FullCalendar.kt`）
3. `CalendarOptions` 的全部命名字段（含时间/时区、`viewClass` / `toolbarClass` / `*ClassNames`、
   `businessHours`、`hiddenDays`、`navLinks`、`dayMaxEvents`、`eventMaxStack`、`datesSet`、`loading` 等）
   与 `calendarOptions` 构造器（`core/Options.kt`）
4. `ToolbarInput`、`ButtonInput`、`buttonsMap` 与 `toolbar` / `buttonInput` 构造器（`core/Options.kt`）
5. `EventInput`（含循环事件字段与 rrule 字段）与 `eventInput` 构造器（`core/Events.kt`）
6. `EventApi`（含类型化的 `toPlainObject` / `toJSON` 返回 `EventPlainObject`；v7 已移除 `update`）
7. `EventSourceApi`（v7 已移除 `subscription`，`refetch` / `remove` 完整）
8. `ViewApi`（v7 已移除 `getOptionSources`，日期范围字段与 `getOption` 完整）
9. 回调入参：`EventClickInfo`、`DateClickInfo`、`DateSelectInfo`、`DateUnselectInfo`、`DatesSetInfo`、
   `EventAddInfo`、`EventRemoveInfo`、`EventChangeInfo`、`EventDropInfo`、`EventResizeStartStopData`、
   `EventResizeDoneInfo`、`DropInfo`、`EventReceiveLeaveData`、`EventHoveringInfo`（`core/Events.kt`）
10. `DateInput` / `DurationInput` / `FormatterInput` 联合、`NativeDateFormatterOptions`、
    `FormatRangeOptions` 与 `formatRange` 的类型化参数（`core/Events.kt`、`core/Formatting.kt`）
11. `Calendar` 的导航、视图与格式化方法（`prev`、`next`、`today`、`gotoDate`、`changeView`、`zoomTo`、
    `getDate`、`formatIso`、`formatDate`、`formatRange`）、事件方法和 `trigger`（`core/Calendar.kt`）
12. 事件方法（`addEvent`、`getEventById`、`getEvents`、`removeAllEvents`、事件源相关、`refetchEvents`）
13. 具名时区与语言包：`timeZone`、`locales`、`LocaleInput` / `localeInput`、`allLocales`（`core/Locale.kt`）
14. 循环事件：`daysOfWeek`、`startTime`、`endTime`、`startRecur`、`endRecur`、`duration`、`rrule` /
    `exrule` / `exdate`、`RRuleInput` / `rruleOptions` 与 `rrulePlugin`（`core/Events.kt`）
15. 交互插件的高级回调（`eventDrop`、`eventResize`、`eventReceive`、`drop` 等）与
    `Draggable` / `ThirdPartyDraggable`（`core/Options.kt`、`Interaction.kt`）
16. `@fullcalendar/web-component`：`FullCalendarElement`、`createFullCalendarElement`、
    `registerFullCalendarElement`、主题骨架样式加载器与 web-component 自带的插件值
    （`webcomponent/`）

## 明确不做

| 名称 | 排除理由 |
|---|---|
| Scheduler / Resource Timeline / Resource views | FullCalendar 的商业付费包，不属于开源 `fullcalendar` npm 包；本项目只做开源免费部分 |
| `@full-ui/headless-calendar` | 上游的无 UI 内核，vanilla 用户不会直接使用它；声明在 `packages/headless-calendar`，不属于公开 API 面 |
| `preact` / `react` / `vue` / `angular` 集成包 | 各框架自己的 npm 包，Kotlin/JS 的 target 不是这些框架，封装它们没有使用者 |
| `fullcalendar/preact` 子路径的 Preact 组件封装 | Kotlin/JS wrapper 面向 vanilla DOM；需要 Preact 渲染路径的项目直接用 `@fullcalendar/preact` |

## 验证依据

| 命令 | 结果 |
|---|---|
| `./gradlew :ktjs-fullcalendar:compileKotlinJs` | 通过 |
| `./gradlew :ktjs-fullcalendar:jsBrowserTest` | 11 个用例全部通过（Chromium：`CalendarTest` 4 + `AdvancedWrapperTest` 7） |
| `./gradlew :demo:e2eTest` | 7 个用例全部通过（Playwright：官方数据、视图切换、日期导航、主题/调色板、添加事件、语言切换、无控制台错误） |
| `./gradlew :docs:docusaurusBuild` | en 与 zh-Hans 均成功 |
