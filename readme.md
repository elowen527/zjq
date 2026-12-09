# 数码潮玩盲盒系统（网站）的设计与实现

- **学号**：24002100213
- **姓名**：张钧乔
- **项目类别**：自选

## 项目简介

本项目是一个基于 **Spring Boot 3 + MyBatis-Plus + MySQL + Redis + Vue3/Element Plus** 的数码潮玩盲盒抽盒系统，分为用户端与管理端两个部分。

- **用户端**：用户注册与登录（JWT 鉴权）、首页轮播展示、盲盒列表与详情浏览、在线抽盒、我的抽盒记录、我的订单及发货申请。
- **管理端**：盲盒管理、轮播图管理、用户管理、订单管理、抽盒记录管理、操作日志查询、数据统计概览、图片上传等。
- **技术要点**：JWT 登录校验与 Redis 令牌黑名单、Redis 缓存（盲盒/轮播数据，异常自动降级）、MyBatis-Plus 分页、全局异常处理、AOP 操作日志、Knife4j/OpenAPI 接口文档。

## 运行方式

请先启动 MySQL 与 Redis，并在当前终端设置数据库密码（不要写入代码）：

```powershell
$env:DB_PASSWORD="你的数据库密码"
```

在项目根目录执行：

```bash
mvn clean package -DskipTests
java -jar target\damai0213zjq-0.0.1-SNAPSHOT.jar
```

也可以直接使用 IDE 运行 `Damai0213zjqApplication` 启动类（同样需要配置 `DB_PASSWORD` 环境变量）。

## 访问地址

| 入口 | 地址 |
| --- | --- |
| 用户端 | http://localhost:8080/index.html |
| 管理端 | http://localhost:8080/admin/index.html |
| 接口文档 | http://localhost:8080/doc.html |

## 演示账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | admin | admin123 |
| 普通用户 | user | 123456 |

## 数据库

- 数据库名：`digital_blindbox`
- 初始化脚本：`sql/blindbox_init.sql`

首次运行前请先创建并导入该脚本。数据库密码通过环境变量 `DB_PASSWORD` 提供，连接参数可使用 `DB_URL`、`DB_USERNAME` 覆盖；示例见 `src/main/resources/application-example.properties`。Redis 默认连接 `localhost:6379`。
