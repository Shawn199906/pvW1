# pv-platform（光伏模块 · 路线 A 单体模块化）

源网荷储一体化能碳管理平台 · 光伏模块后端工程。按《光伏模块开发实施方案 V1.0》第四章 / 第五章 **路线 A** 搭建，本期交付 **W1：骨架可启动**。

## 一、W1 交付内容与文档依据

| W1 计划项（方案 5.5） | 本工程落地 | 文档依据 |
|---|---|---|
| 骨架 | `PvApplication`、`pom.xml`、`application.yml` / `application-sim.yml`、按 5.2 分包 | 方案 5.2 工程结构、5.1 路线 A 定位 |
| PG/TDengine 建表 | **改按最新交付的 MySQL 脚本建表**：`src/main/resources/db/migration/wdw_schema_20261214.sql`、`wdw_views_cn.sql`（原文件原样收录） | 《光伏场站数据表结构说明》v2（目标库 MySQL 8.0.31 / schema `wdw`；「替代 TDengine 超级表 st_pv_power」；附录 C 导入说明） |
| 统一响应与异常 | `common/R.java`（`{code,msg,data,traceId}`，成功 `code=0,msg="ok"`）、`BizException`、`GlobalExceptionHandler`、`TraceIdFilter` | 方案 5.2、5.4.1 返回示例、10.4「日志含 traceId」 |
| 鉴权拦截器 | `AuthInterceptor`、`TenantContext`、`JwtUtil`、`WebMvcConfig` | 方案 3.2「最小鉴权：登录 + 租户/场站数据范围过滤」、6.2「JWT + 租户/场站范围」、5.2、5.4「仅 ADMIN 角色可调」 |
| 公共工具 | `TimeAlignUtil`（5min / 15min / 小时整点对齐） | 方案 5.2、7.5「整点对齐落库」 |
| 实体与 Mapper | 10 张表对应 10 个实体；6 张单主键表提供 MyBatis-Plus `BaseMapper` | 《光伏场站数据表结构说明》附录 A（94 字段逐一对应） |

> **口径说明**：方案 V1.0 成文时的 PostgreSQL / TDengine 双库设计，已被最新交付的《光伏场站数据表结构说明》v2 与 `wdw_schema_20261214.sql` 明确替换为 **MySQL 8.0.31 单库（schema `wdw`）**（说明 4.1 / 4.2：时序明细合并为 `pv_power_data`，由 MySQL 事件完成 5min/小时聚合与 180 天清理）。本工程据此使用 MySQL 驱动与数据源，不再引入 TDengine / PostgreSQL 依赖，也未自建 `tsdb` 包。

## 二、工程结构

```
pv-platform/
├── pom.xml
└── src/main/java/com/eqwl/pv/
    ├── PvApplication.java
    ├── common/
    │   ├── R.java                         # 统一响应 {code,msg,data,traceId}
    │   ├── BizException.java
    │   ├── GlobalExceptionHandler.java
    │   ├── TraceIdFilter.java             # traceId 写入 MDC/响应头
    │   ├── AuthUser.java
    │   ├── TenantContext.java             # 租户/场站上下文（ThreadLocal）
    │   ├── JwtUtil.java                   # HS256 JWT 生成/解析
    │   ├── AuthInterceptor.java           # 最小鉴权 + 数据范围校验
    │   ├── WebMvcConfig.java              # 注册拦截器 /api/**
    │   └── TimeAlignUtil.java
    ├── domain/entity/                     # 10 张表对应实体
    │   ├── PvStation / PvInverter / DeviceType / MetricTemplate / PvRegisterMapping
    │   ├── PvPowerData / PvPower5Min / PvPowerHour
    │   └── PvDailyStat / PvAlarm
    ├── mapper/                            # 单主键表 BaseMapper（6 个）
    ├── domain/dto/  collect/  service/  api/   # W1 仅保留包结构（W2/W3 填充）
    └── resources/
        ├── application.yml / application-sim.yml
        └── db/migration/wdw_schema_20261214.sql、wdw_views_cn.sql
```

## 三、环境要求

- JDK 17 及以上（本机以 OpenJDK 19.0.2 编译运行，`pom.xml` 编译目标 `17`）
- Maven 3.8+
- MySQL 8.0.31（与说明文档交付环境一致）

## 四、数据库初始化（按说明文档附录 C）

> 脚本开头含 `DROP TABLE IF EXISTS` / `DROP EVENT IF EXISTS`，**禁止在正式库直接执行**。

```bat
mysql -h 127.0.0.1 -P 3306 -u root -p --default-character-set=utf8mb4 < src\main\resources\db\migration\wdw_schema_20261214.sql
mysql -h 127.0.0.1 -P 3306 -u root -p --default-character-set=utf8mb4 < src\main\resources\db\migration\wdw_views_cn.sql
```

导入后设置事件调度器（说明 5 / C.3：默认 OFF，需 root 权限）：

```sql
SET GLOBAL event_scheduler = ON;
```

验收口径（说明附录 C.4）：10 张表、4 个事件 `ENABLED`、10 个视图、外键 `fk_pv_inverter_station` 存在。

## 五、配置项（环境变量覆盖）

| 环境变量 | 默认值 | 说明 |
|---|---|---|
| `PV_DB_HOST` | `127.0.0.1` | MySQL 主机 |
| `PV_DB_PORT` | `3306` | MySQL 端口 |
| `PV_DB_NAME` | `wdw` | 库名 |
| `PV_DB_USER` | `root` | 账号 |
| `PV_DB_PASSWORD` | 空 | 口令 |
| `PV_SERVER_PORT` | `8080` | 服务端口（文档未规定路线 A 端口，属实现约定） |
| `PV_COLLECT_MODE` | `sim` | 采集模式 `modbus / mqtt / sim`（方案 5.3.2；`sim` 为模拟器兜底） |
| `PV_AUTH_SECRET` | 开发默认值 | JWT HS256 密钥，≥32 字节，生产必须覆盖 |
| `PV_AUTH_EXPIRE_HOURS` | `12` | 令牌有效期（小时） |

## 六、构建、测试与启动

```bash
mvn clean test          # 单元测试（TimeAlignUtil / JwtUtil / R / AuthInterceptor）
mvn clean package       # 产出 target/pv-platform-1.0.0-SNAPSHOT.jar
java -jar target/pv-platform-1.0.0-SNAPSHOT.jar
# 模拟器 profile：java -jar target/pv-platform-1.0.0-SNAPSHOT.jar --spring.profiles.active=sim
```

## 七、最小鉴权约定（文档未定义部分为实现约定）

- 请求头：`Authorization: Bearer <JWT>`，拦截 `/api/**`。
- JWT 载荷：`sub`（账号）、`tenantId`（必填）、`stationId`（可空，空=租户下全部场站）、`role`。
- 校验规则（`AuthInterceptor`）：
  1. 无令牌 / 令牌非法或过期 → HTTP 401，响应体 `code=401`；
  2. 请求带 `stationId` 参数时：不得超出令牌绑定场站，且该场站在 `pv_station` 中必须归属令牌 `tenantId`，否则 403；
  3. `/api/pv/collect/trigger` 仅 `ADMIN` 角色可调用（方案 5.4），否则 403。
- 错误码约定（文档未定义错误码枚举）：`0` 成功、`400` 参数错误、`401` 未认证、`403` 无权限、`404` 接口不存在、`500` 系统异常。
- 请求进入时 `TenantContext` 写入、结束时清理；后续 W3 查询按 `TenantContext.getTenantId()` 做行级过滤。

## 八、W1 验证记录

- `mvn test`：14 个用例全部通过（含拦截器 7 个场景）。
- 在独立临时 MySQL 8.0.31 实例上按附录 C 顺序导入两份脚本：10 张表、10 个视图、4 个事件 `ENABLED`、外键 `fk_pv_inverter_station` 存在。
- 应用启动成功（`Started PvApplication`），实测：无令牌 401；同租户场站 `stationId=1` 通过鉴权（因 W3 接口未开发返回 404）；跨租户 `stationId=2` 403；不存在场站 403；非 ADMIN 调用采集触发 403。

## 九、W1 明确不含（按方案 5.5 排期留给 W2 / W3）

- W2：`Collector` 适配器（Modbus TCP / MQTT / 模拟器）、寄存器映射 YAML、时序写入仓储（对 `pv_power_data` 的批量 `ON DUPLICATE KEY UPDATE`，联合主键表故不提供 `BaseMapper`）。
- W3：`PvController` 五个接口、四个聚合 Service、DTO、日统计 Job。
- 前端 `pv-web/` 不在本次范围。