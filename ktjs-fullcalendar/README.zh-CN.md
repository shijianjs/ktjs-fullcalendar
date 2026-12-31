# ktjs-fullcalendar (module)

[`fullcalendar`](https://www.npmjs.com/package/fullcalendar) 7.2.0 的 Kotlin/JS wrapper。

一个 npm 包、一个 Gradle 模块、一个 Kotlin 包
（`io.github.shijianjs.ktjs.fullcalendar`），含 `core` 子包。上游的每个子路径
（`fullcalendar/daygrid`、`fullcalendar/timegrid` 等）都落在同一个 Kotlin 包里，各自是一个
`JsModule` 对象。

## 安装

```kotlin
dependencies {
    implementation("io.github.shijianjs:ktjs-fullcalendar:7.2.0-kt.1")
}
```

## 用法

```kotlin
import io.github.shijianjs.ktjs.fullcalendar.createCalendar
import io.github.shijianjs.ktjs.fullcalendar.core.DateInput
import io.github.shijianjs.ktjs.fullcalendar.core.calendarOptions
import io.github.shijianjs.ktjs.fullcalendar.core.eventInput
import io.github.shijianjs.ktjs.fullcalendar.dayGridPlugin

val calendar = createCalendar(
    host,
    calendarOptions {
        plugins = arrayOf(dayGridPlugin)
        initialView = "dayGridMonth"
        initialDate = DateInput("2026-11-16")
    },
)
calendar.addEvent(
    eventInput {
        id = "release"
        title = "Wrapper release"
        start = DateInput("2026-11-16")
    },
    null,
)
```

- `Calendar` 是模块命名空间里的构造值，所以实例用 `createCalendar(host, options)` 创建；
  没有 `Calendar(...)` 构造调用。
- 视图只有在 `plugins` 里带了对应插件时才可用，所以 `initialView` 需要匹配的插件值
  （`dayGridPlugin`、`timeGridPlugin`、`multiMonthPlugin`、`listPlugin` 或 `allPlugins`）。
- 日历样式随 npm 包发布：`skeleton.css` 加 `themes/<theme>/` 下的一套主题。需要自己引入；
  demo 从 `node_modules` 复制出来。

## 构建与测试

```bash
./gradlew :ktjs-fullcalendar:jsBrowserTest
```

新增或升级 npm 依赖后，用官方源刷新共享锁文件（锁文件已入库，CI 没有镜像）：

```bash
./gradlew --stop
$env:npm_config_registry='https://registry.npmjs.org'
./gradlew kotlinUpgradePackageLock
```

## 许可证

MIT。上游 `fullcalendar` 同样是 MIT（Copyright (c) 2026 FullCalendar LLC）；商业插件
（Scheduler、Resource Timeline、Premium editions）不在开源包内，这里也不封装。
