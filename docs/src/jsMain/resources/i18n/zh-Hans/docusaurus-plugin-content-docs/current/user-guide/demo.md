---
sidebar_position: 4
title: 演示页
---

# 演示页

演示页：[https://shijianjs.github.io/ktjs-fullcalendar/demo/](https://shijianjs.github.io/ktjs-fullcalendar/demo/)

日历页用 wrapper 复刻了 FullCalendar 官网首页的月视图 demo。事件数据直接移植官网页面的生成器：
填满的当前周（周四带上 clash 事件）、前三后十周的三个滚动周模板、quiet 过滤以及三种事件 tone；
选项对应官方月视图 demo —— `dayGridMonth` / `dayGridWeek` / `listWeek`、`weekNumbers`、`navLinks`、
`eventMaxStack`、`dayMaxEvents`，以及通过 `buttonsMap` 接入的 `Add Event` 按钮 —— 时区固定 `UTC`。

```mermaid
flowchart LR
  DATA["OfficialDemoData<br/>当前周 + 滚动周模板"] -->|"events"| CAL["Calendar 实例"]
  THEME["5 个主题插件<br/>+ 调色板样式表"] -->|"plugins + class"| CAL
  TOOLBAR["headerToolbar<br/>today / prev,next / Add Event / views"] -->|"API 调用 / buttonsMap"| CAL
  CHANGE["eventChange"] -->|"拖拽缩放回写模型"| DATA
  LANG["语言开关<br/>allLocales + 重建"] --> CAL
```

主题行在 Forma、Monarch、Breezy、Pulse、Classic 之间切换；配色行切换该主题的调色板样式表
（demo 构建把每份调色板改写成 `.fc-palette-*` 类，这样所有样式表都能在页面 shadow 树里共存）。
主题、配色或语言切换都会用同一份事件模型、在当前视图与日期上重建日历。

页面右上角的语言按钮在英文与简体中文之间切换：所有可见文案都会更新，日历也会用
`locales = allLocales` 与对应的 `zh-cn` locale 重建。

API 文档在 [https://shijianjs.github.io/ktjs-fullcalendar/api/](https://shijianjs.github.io/ktjs-fullcalendar/api/)，由 Dokka 从已发布模块生成。
