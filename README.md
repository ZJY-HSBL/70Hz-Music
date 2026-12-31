# 七十赫兹 · 70Hz Music

这是我大一时做的一个练手项目。那时候想弄明白一件事，**如果两个人收藏了好几首相同的歌，能不能从对方的歌单里，挑出一首我也可能喜欢的歌？**

于是我做了这个音乐网站，把搜歌、播放、收藏、歌单和推荐串了起来。最近又把它翻出来，用 Vue 3、Vite 和 Spring Boot 4 重构了一遍。

这次重写时，我给自己留了一个小目标。点开「每日推荐」里的第一首歌，我得能用几行数据解释清楚它为什么会出现在这里。

![七十赫兹首页，展示专辑轮播、推荐歌单和底部播放器](docs/home.png)

## 为什么第一首会是《沿岸》？

仓库里放了 6 段合成的器乐短曲和 3 位虚构听众。在刚初始化的演示库里，用小屿的账号登录，可以复现下面这个例子。

| 听众 | 收藏的歌曲 | 与小屿的相似度 |
| --- | --- | --- |
| 小屿 | 清晨站台、第一班车 | 本人 |
| 阿澄 | 清晨站台、第一班车、沿岸 | 2 ÷ 3 ≈ 66.67% |
| 南风 | 第一班车、风的方向、暮色 | 1 ÷ 4 = 25% |

算法用 **Jaccard 相似度**比较收藏集合。小屿和阿澄一共收藏了 3 首不同的歌，其中 2 首相同。阿澄是和小屿最接近的听众，而《沿岸》恰好是阿澄收藏、小屿还没收藏的那一首。

想试试它会不会变？把《沿岸》加入收藏，再刷新「每日推荐」。此时两人的收藏完全相同，相似度升到 100%，但这位邻居已经没有新歌可以推荐了。

这也是单近邻协同过滤的局限。系统会用偏好风格和热门歌曲补足候选，按 ID 去重后最多返回 10 首。补充结果可能包含听众已经收藏的歌。

[相似度计算](music-server-master/src/main/java/com/example/musicserver/recommendation/RecommendationEngine.java) · [候选补充策略](music-server-master/src/main/java/com/example/musicserver/recommendation/RecommendationService.java) · [演示数据](database/demo.sql)

## 这次重构了什么

| 模块 | 重构前 | 这次的选择 |
| --- | --- | --- |
| 用户端和管理端 | Vue 2、Vue CLI / Webpack、Element UI | Vue 3、Vite 8、Element Plus、Vue Router 5 |
| 播放状态 | Vuex 和持久化插件 | Pinia 4，按需保存当前曲目和播放队列 |
| 后端 | Java 17、Spring Boot 2.7 | Java 25、Spring Boot 4.2、Jakarta Servlet |
| 数据访问 | MyBatis-Plus 3.4 | MyBatis-Plus 3.5、MySQL 8.4 |
| 统计与接口文档 | v-charts、Springfox | ECharts 6、springdoc OpenAPI 3.1 |

我把推荐算法从数据库查询里拆了出来，这样只要给几组收藏记录，就可以单独测试相似度。播放器的顺序、随机、循环和歌词定位也能独立测试。

管理端原来为了画几张图，要把用户和曲库明细全拉到浏览器。现在由数据库分组计数，首页只请求一次汇总数据。歌单和排行榜共用编辑页面，仍然分别执行各自的分类规则。

<details>
<summary>查看管理端截图</summary>

![管理端的曲库统计、歌单类型和用户兴趣分布](docs/dashboard.png)

</details>

[完整架构对照与源码导览](docs/architecture.md)

## 在 Windows 上运行

准备 JDK 25、Maven 3.9、Node.js 26、npm 和 MySQL 8.4。确保终端能找到 `java`、`mvn`、`node`、`npm`、`mysqld`、`mysql` 和 `mysqladmin`。首次安装依赖需要联网。

```powershell
git clone https://github.com/ZJY-HSBL/70Hz-Music.git
cd 70Hz-Music
.\start.cmd
```

脚本在 `127.0.0.1:3307` 启动独立的 MySQL 实例，第一次向空库导入演示数据。后续启动复用 `.local` 下的数据库，不需要手动导入 SQL。运行结束后执行 `.\stop.cmd`。

| 入口 | 演示账号 | 演示密码 |
| --- | --- | --- |
| [用户端](http://127.0.0.1:8088/login) | `listener` | `listen-demo` |
| [管理端](http://127.0.0.1:8889/) | `curator` | `studio-demo` |

登录后可以打开[每日推荐](http://127.0.0.1:8088/recommend)，双击歌曲试听。后端提供 [Swagger UI](http://127.0.0.1:8081/swagger-ui.html) 和 [OpenAPI 定义](http://127.0.0.1:8081/v3/api-docs)。

演示账号只适用于这份公开样例。请勿将默认配置直接部署到公网。项目不附带个人数据库、短信密钥或商业曲库。账号密码登录无需短信服务。

## 开发与测试

在项目根目录用 PowerShell 执行。Windows 下清理后端构建目录前，先停掉运行中的 JAR。

```powershell
.\stop.cmd
mvn.cmd -f music-server-master/pom.xml clean verify
npm.cmd --prefix music-user test
npm.cmd --prefix music-user run build
npm.cmd --prefix music-manage run build
```

浏览器回归需要本机 Chrome。测试会打开用户端和管理端，检查播放、登录、推荐、权限和编辑表单。浏览和播放会更新相应计数。

```powershell
.\start.cmd
$env:TEST_USER = 'listener'
$env:TEST_USER_PASSWORD = 'listen-demo'
$env:TEST_ADMIN = 'curator'
$env:TEST_ADMIN_PASSWORD = 'studio-demo'
npm.cmd --prefix music-manage test
```

后端写入测试使用独立的 H2 内存库。浏览器测试会拦截专辑表单的保存请求，核对提交内容。没有设置测试账号时，登录场景会自动跳过。
