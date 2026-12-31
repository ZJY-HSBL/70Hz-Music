# 七十赫兹的架构与重构记录

[返回项目首页](../README.md)

## 架构升级对照

| 范围 | 升级前 | 当前实现 |
| --- | --- | --- |
| 用户端、管理端 | Vue 2.6、Vue Router 3 | Vue 3.5.48、Vue Router 5.7.7，保留用户端 history 路由与管理端 hash 路由 |
| 构建和开发服务 | Vue CLI 5、手写 Webpack 3 配置 | 两端统一使用 Vite 8.4.6，按页面延迟加载，按需导入组件 |
| 界面、地区选择 | Element UI 2、v-distpicker | Element Plus 2.14.10、图标组件、基于省市区数据的级联选择器 |
| 用户状态 | Vuex 3、持久化插件 | Pinia 4.1.1。只缓存当前曲目和队列，兼容旧标签页的播放缓存 |
| 管理端交互 | Vue 事件总线、v-charts、ECharts 4 | 父子组件传值和事件、vue-echarts 8.4、ECharts 6.1 |
| 接口请求 | 两套 Axios 0.x | Axios 1.23.0，使用 `VITE_API_URL` 指定后端，默认 `http://127.0.0.1:8081` |
| 后端运行时 | Java 17、Spring Boot 2.7.18、javax.servlet | Java 25、Spring Boot 4.2.1、Jakarta Servlet、Jackson 3 |
| 数据访问 | MyBatis-Plus 3.4.2、Connector/J 8.4 | MyBatis-Plus 3.5.19、独立分页解析器、Connector/J 26.10.0 |
| 接口文档 | Springfox 2、Swagger 2 的 `/v2/api-docs` | springdoc 3.3.1、OpenAPI 3.1 的 `/v3/api-docs` 和 [Swagger UI](http://127.0.0.1:8081/swagger-ui.html) |
| 测试 | 单元和浏览器测试 | 增加 Pinia 缓存测试和 H2 内存库写入测试，浏览器拦截意外写请求 |

后端继续以单个应用部署。两个前端各自构建和发布，共用同一个接口服务。MySQL 8.4.13 实例、数据表、曲库目录、已有会话接口和协同过滤策略保持兼容。升级前后的 155 条业务接口路径与请求方法已比对。接口定义的访问地址有变动，使用旧 Swagger 地址的工具需要改为 `/v3/api-docs`。

原有业务页面继续使用 Vue 3 支持的选项式 API，管理端布局和统计图使用 `<script setup>`。用户端生产构建使用 Vite PWA 缓存前端静态资源，播放音频和访问业务数据仍需连接后端。部署用户端时需把 history 路由回退到 `index.html`。

框架参考资料可查阅 [Vue 官方快速上手](https://vuejs.org/guide/quick-start.html)、[Spring Boot 运行环境](https://docs.spring.io/spring-boot/system-requirements.html)和 [MyBatis-Plus 安装说明](https://baomidou.com/en/getting-started/install/)。

## 从哪里改代码

| 需求 | 代码入口 | 职责 |
| --- | --- | --- |
| 修改推荐策略 | [recommendation](../music-server-master/src/main/java/com/example/musicserver/recommendation) | `RecommendationEngine` 计算 Jaccard 相似度并去重，`RecommendationService` 查询候选并在不足时补充，最多返回 10 项。 |
| 修改登录和权限 | [controller](../music-server-master/src/main/java/com/example/musicserver/controller) | `AuthController` 和 `AdminController` 分别管理两种身份，`SessionAccess` 校验登录、管理员和资源归属。 |
| 修改收藏、歌单和评论 | [service](../music-server-master/src/main/java/com/example/musicserver/service) | `ListSongService` 在事务内维护歌曲与歌单、收藏的关系。`CommentsService` 处理评论和点赞。 |
| 修改数据库查询 | [mapper](../music-server-master/src/main/java/com/example/musicserver/mapper) 和 [mybatis](../music-server-master/src/main/resources/mybatis) | 由 Mapper 负责 SQL。管理首页通过 `DashboardMapper` 读取分组计数，`DashboardService` 汇总多标签数据。 |
| 修改媒体存储 | [MediaStorage](../music-server-master/src/main/java/com/example/musicserver/media/MediaStorage.java) 和 [MediaService](../music-server-master/src/main/java/com/example/musicserver/service/MediaService.java) | 统一处理路径、文件校验和写入失败后的清理。上传时不要直接覆盖共用资源。 |
| 修改用户端 | [player](../music-user/src/player)、[components](../music-user/src/components)、[api](../music-user/src/api) | 播放队列和歌词解析可独立测试。评论、收藏按钮和播放器在页面间复用。 |
| 修改管理端 | [pages](../music-manage/src/pages)、[components](../music-manage/src/components)、[api](../music-manage/src/api) | 页面定义业务字段和规则。`PagedTable`、`RecordDialog` 和 `ImageUpload` 复用列表、表单和上传操作。 |

普通歌单最多选三种风格，榜单只能选择一种榜单类型。两者共用 `SongListPage`。类型、风格和情景模式共用 `CatalogPage`，不同接口的字段由 `api/catalog.js` 转换。
