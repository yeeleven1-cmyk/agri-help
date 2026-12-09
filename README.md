# 农产品滞销登记与助农对接平台（禾助农）

依据《谭月怡开题报告》实现。用户确认采用 MyBatis XML、保留“禾助农”简称、图片必填、供应时间为起止日期。

## 工程结构

```text
frontend/                        独立 Vue3 + Vite 工程
  src/components/                导航、表单、产品卡片、分页
  src/api.js                     HTTP 请求封装
  public/demo/                   演示插画
  dist/                          前端独立构建产物
backend/                         独立 Spring Boot3 + JDK17 工程
  src/main/java/cn/agri/
    controller/                  REST 接口
    service/                     业务规则、权限、事务、日志
    mapper/                      六个 MyBatis Mapper 接口
    common/                      校验和业务异常
    web/                         会话认证与统一异常处理
  src/main/resources/mapper/     六个 Mapper XML，保存业务 SQL
  src/test/                      真实 MySQL 事务回滚集成测试
sql/                             数据库脚本
config/                          本地连接配置，密码文件被 Git 忽略
docs/                            需求、接口、设计、部署、验收和截图
开发过程.md                       开发步骤、失败原因与修复记录
archive/                         旧原型备份，不参与新版构建
```

前端独立运行在5173端口，后端8080端口只提供 API 和上传资源。后端 JAR 不包含 Vue 页面。正式数据库是用户指定的 `localhost:3306/agri_help`，已在本机 MySQL5.7.44 验证，不使用 H2。

## 运行

前后端启动后，访问 **http://127.0.0.1:5173**。

| 身份 | 用户名 | 演示密码 |
| --- | --- | --- |
| 管理员 | admin | Demo123456 |
| 农户 | farmer | Demo123456 |
| 采购方 / 爱心助农用户 | buyer | Demo123456 |

IDEA 打开项目根目录，设置 JDK17，运行 `backend/src/main/java/cn/agri/Application.java`，运行配置中的工作目录设为项目根目录。

也可在项目根目录的 PowerShell 终端启动后端：

```powershell
$env:JAVA_HOME="$env:USERPROFILE\.jdks\semeru-17.0.9"
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
mvn -s settings.xml -f backend/pom.xml spring-boot:run
```

VS Code 打开项目根目录，在另一个终端启动前端：

```powershell
cd frontend
npm install
npm run dev
```

MySQL 服务需要开启。本地密码保存在 `config/application-local.properties`，不随源码分发；启动脚本已删除。终端启动的服务按 Ctrl+C 停止。

## 数据库脚本

新库依次执行：`sql/00-database.sql`（建库）、`sql/01-schema.sql`（六张表、外键、索引）、`sql/02-seed.sql`（演示账号、分类、产品、审核和公告）。初始化数据仅执行一次。

`sql/03-supply-period.sql` 是给开发早期已建库补充起始日期的历史迁移，本机已执行。新安装使用01脚本后不要再运行03。

本机也可执行 `python scripts/mysql-project.py --initialize`。工具遇到非空库会停止，不清空已有数据，密码经临时文件传递并自动删除。

## 验证与构建

根目录执行 `./验证.ps1`，或在 JDK17 环境分别执行：

```powershell
mvn -s settings.xml -f backend/pom.xml package
cd frontend
npm ci
npm run build
```

后端产物：`backend/target/agri-help-backend-1.0.0.jar`；前端产物：`frontend/dist/`。4项真实 MySQL 集成测试通过，前后端构建和浏览器核心流程验收通过，详见验收记录。

## 功能与文档

实现三角色注册登录、资料维护和用户管理；滞销登记、必填图片、供应起止日期、修改重审和撤回；审核意见与历史；公开条件检索和分页；对接申请、接受拒绝、完成取消；公告草稿与发布及编辑删除；后台统计。

- `开发过程.md`：旧版偏差和新版每一步实施记录。
- `项目文件说明.md`：各目录、源码、配置、数据库脚本及生成文件的用途。
- `docs/开题报告需求对照.md`：需求与验收清单。
- `docs/接口与设计.md`：接口、数据关系与状态规则。
- `docs/部署与用户手册.md`：安装、部署和三角色操作。
- `docs/验收记录.md`、`docs/screenshots/`：测试证据与功能截图。
- `docs/中期汇报演示流程与讲解稿.md`：8–10分钟演示流程、逐步口述稿和常见提问。

业务范围按报告为信息撮合，无支付、物流、资金结算。意向申请不锁定或自动扣减供应量，农户按实际供应维护登记。演示图片是插画，验收记录明确标记为演示。演示账号用于本地验收；实际部署需更换正式凭据及数据库账号。
