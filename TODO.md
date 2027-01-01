# TODO

## ktjs-fullcalendar 上游 API 对齐

把上游 `fullcalendar` 7.2.0-kt.1 的类型声明逐个落成 Kotlin/JS 声明，并让 demo、文档、
测试与之一致。

- 总计：26
- 已完成：22
- 明确不做：4
- 待完成：0

详细清单：[coverage.md](docs/development/coverage.md)
技术决策：[technical-decisions.md](docs/development/technical-decisions.md)

### 当前待办

无。上游 `fullcalendar` 7.2.0 的公开 API 面已全部对齐，另含同仓库/配套入口
`fullcalendar/themes/*`、`fullcalendar/locales-all`、`@fullcalendar/rrule` 与
`@fullcalendar/web-component`。

### 已明确不做

- 商业包（Scheduler / Resource Timeline / Resource views）
- `@full-ui/headless-calendar` 内部内核
- 各框架集成包（`@fullcalendar/preact`、`react`、`vue3`、`angular`）
- `fullcalendar/preact` 子路径的 Preact 组件封装（Kotlin/JS wrapper 面向 vanilla DOM；
  需要 Preact 组件的项目直接使用 `@fullcalendar/preact`）

### 注意事项

- 只封装 MIT 授权的开源 `fullcalendar` 包；Scheduler / Resource Timeline / Premium 商业插件不在范围内。
- 视图插件必须出现在 `plugins` 里，否则 `initialView` 无效 —— 这一点写进了快速开始。
- 主题也是插件：`fullcalendar/themes/<name>` 的插件与 `theme.css` + palette CSS 要配套加载。
- 有意放宽的类型逐条记在 `technical-decisions.md`，不得悄悄退回 `JsAny`。
