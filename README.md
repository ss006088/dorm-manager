# 宿舍生活小管家 dorm-manager

此项目是面向高校六人间宿舍的内部事务管理：成员与床位、公共物资、AA 记账与结算、值日排班与换班、宿舍报修，公告作为首页信息栏展示。

后端 Spring Boot 2.7.18 + Spring MVC + MyBatis 2.3.0 + MySQL 8.0，前端原生 HTML/CSS/JavaScript（无框架、无 CDN、无构建步骤），全部页面调用真实接口，无本地假数据。

---

## 1 基本信息与开发模式申报

| 项目 | 内容 |
| --- | --- |
| 姓名 / 学号 | 郭萧然 / 241411040011 |
| 作品名称 | 宿舍生活小管家（工程名 dorm-manager） |
| 申报轨道 | 轨道 B（AI 辅助开发） |
| Git 仓库地址 | <https://github.com/ss006088/dorm-manager> |
| 后端技术栈 | Spring Boot 2.7.18、Spring MVC、MyBatis 2.3.0、MySQL 8.0、JDK 17、Maven |
| 前端技术栈 | 原生 HTML5 / CSS3 / JavaScript（ES5 写法），无框架、无 CDN |
| 演示账号 | `stu1` / `123456`（302 宿舍舍长 张三，6 人间，1～6 号床） |

### 1.1 开发方式如实说明

需求拆解、页面结构、业务规则与文案由本人确定，包括：排班的公平性排序、换班后代班与欠班的记录口径、AA 结算的净额算法与转账配对、报修按类型分派与响应时限、一句话记账的取数与清洗规则。AI 在代码书写、缺陷定位与回归验证环节提供辅助，最终代码逐行核对并在浏览器中逐页运行验证后提交。

AI 给出的初版存在明显问题，逐项修正后才达到当前状态：

1. 登录接口只返回账号，首页显示"欢迎回到 undefined" → 改为返回成员姓名、角色、宿舍名与人数上限；
2. 前端早期用 localStorage 存演示数据，七个页面各存一份数组，在成员页新增后回到首页数据就丢 → 改为全部调后端接口，以 MySQL 为唯一数据源；
3. pom.xml 中 Lombok 重复声明且与手写实体冲突 → 整体移除 Lombok，实体 getter/setter 全部手写。

---

## 2 系统概述与创意亮点

### 2.1 系统定位与使用对象

系统只解决一间六人宿舍里反复出现、又一直靠微信群口头协调的事：谁该值日、有人临时有事换班之后怎么补、这月公共开销谁垫了多少该转给谁、东西坏了该报给谁。因此不做大而全的学生管理，也不做通用 OA，所有模块围绕同一个宿舍主体组织，数据以 `dorm_id` 为单位隔离。

使用者分两类：

- **舍长**（stu1 / 张三）：拥有全部权限，可维护成员与床位、生成排班与换班、登记物资与账单、发布公告、受理报修；
- **普通成员**：只能查看各页数据、记一笔账、提交报修、点自己那次值日的"完成"。

角色由登录接口返回的 `role` 字段决定，前端隐藏 `.leader-only` 控件，后端对关键写操作再做校验，不依赖前端隐藏来保证安全。

### 2.2 核心业务流程

登录后进入工作台：四张统计卡（在册成员与剩余床位、公共物资与偏少项、本月开销与笔数、在办报修与超时条数），下方为本月小结、成员、最近账单、今日值日、在办报修与宿舍公告。

- **记账与结算**：录入消费名称、分类、金额、垫付人、分摊人数与日期；也可在一句话记账框写"买抽纸 18 元 李四付"，系统拆出金额与付款人回填表单，确认后保存。结算区按每人净额给出"收谁多少 / 转给谁多少"。
- **值日**：生成一周排班（欠班多、做得少的人优先），当天值日人点"完成"计入统计；临时有事点"换班"，选一位室友代班并填写原因，系统保留原始值日人并记为欠一次班，下次生成排班时优先补回。
- **报修**：提交时选择故障类型，系统按类型写入受理单位与承诺响应时限，页面按剩余时间标注是否超时；完工前必须填写实际处理人。
- **物资与公告**：物资领用一件后数量减 1，低于 2 件时提示补货；公告按发布时间倒序，首页显示最近三条。

### 2.3 主要亮点与智能特性

**（1）值日"换班—代班—还班"闭环。** 同类作品大多停在排班加打卡，换班之后就没有下文。本系统换班时同时写当前值日人与原始值日人，原始值日人记一次欠班；代班人完成时另计代班次数；下次生成排班按"欠班降序、已完成升序"轮转，欠班的人自动排到最前把班补回。统计页与排班页用同一套口径，不会出现统计与实际排班对不上。

**（2）报修按故障类型自动分派受理方与响应时限。** 提交时只选类型，系统写入受理单位与承诺时限，影响生活越直接的时限越短（水电 2 小时、电器 4 小时、网络 12 小时、门窗 24 小时、家具 48 小时），页面按剩余时间判断超时并汇总条数。

**（3）AA 结算给出可执行的最少转账方案。** 按"垫付减应摊"算每人净额，再把欠款方与应收方按金额大小贪心配对，用最少笔数结清；每人一行直接写"收谁多少、转给谁多少"，净额正绿负红。

**（4）一句话记账。** 用正则取金额，用本宿舍成员姓名匹配付款人，剩余文字去掉金额、人名与"买、垫付、一共"等口头词后作为开支名称；识别结果只回填表单，仍可人工修改。

**（5）页面文字小结由真实数据拼出。** 本月小结、值日小结、报修小结不是固定文案，而是用当月合计与笔数、今天谁值日还有几次待完成、在办报修清单与超时条数拼成的一句话，数据变了文案跟着变，也没有调用任何外部大模型接口。

---

## 3 技术架构与目录结构

### 3.1 技术栈与主要依赖

| 层次 | 技术 / 依赖 | 版本 | 用途 |
| --- | --- | --- | --- |
| 运行环境 | JDK | 17 | `maven.compiler.source/target` 均为 17 |
| 构建 | Maven | 3.8+ | 依赖管理与打包 |
| 基础框架 | spring-boot-starter-parent | 2.7.18 | 版本统一、内嵌 Tomcat |
| Web | spring-boot-starter-web | 随 2.7.18 | REST 接口、拦截器、静态资源 |
| 持久层 | mybatis-spring-boot-starter | 2.3.0 | Mapper 扫描、XML 映射、驼峰转换 |
| 驱动 | mysql-connector-j | 随 Boot 管理 | MySQL JDBC 驱动 |
| 数据库 | MySQL | 8.0 | utf8mb4，8 张表 |
| 测试 | junit-jupiter-api / engine | 随 Boot 管理 | 单元测试 |
| 打包 | spring-boot-maven-plugin | 随 Boot 管理 | 可执行 jar |
| 前端 | 原生 HTML/CSS/JS | ES5 | 无框架、无 CDN、无 Node.js |

工程未引入 Lombok（实体访问器手写），也未引入 Spring Security（登录校验用自写拦截器），因此依赖树很干净。

### 3.2 目录结构与职责

```
dorm-manager
├── pom.xml                                  # Boot 2.7.18、MyBatis 2.3.0、MySQL 驱动
├── README.md                                # 本文档
├── sql/
│   └── dorm_init.sql                        # 建库建表、索引、演示数据（8 张表）
├── docs/
│   └── screenshots/                         # 运行截图（README 引用）
└── src/main
    ├── java/com/dorm
    │   ├── DormManagerApplication.java      # 启动类，@MapperScan("com.dorm.mapper")
    │   ├── common/Result.java               # 统一返回体 {code, msg, data}
    │   ├── config/WebConfig.java            # 注册拦截器、根路径重定向登录页、跨域
    │   ├── interceptor/AuthInterceptor.java # 校验 dormId 请求头，缺失返回 403
    │   ├── handler/GlobalExceptionHandler.java  # 业务异常 400、系统异常 500
    │   ├── util/DateTimeUtil.java           # 今天 / 加 N 天 / 加 N 小时 / 当前时间
    │   ├── entity/                          # 8 个实体，手写 getter/setter
    │   ├── mapper/                          # 8 个 Mapper 接口
    │   ├── service/  service/impl/          # 8 个业务接口与实现
    │   └── controller/                      # 8 个控制器，共 29 个接口
    └── resources
        ├── application.yml                  # 端口 8080、数据源、MyBatis 配置
        ├── mybatis/                         # 8 个 Mapper XML
        └── static/                          # 7 个页面 + common.css + common.js
```

| 目录 / 包 | 职责 |
| --- | --- |
| `controller` | 接口层：接收请求、解析参数、组织返回体，不写业务判断 |
| `service` | 业务层接口：定义各模块可用的能力 |
| `service/impl` | 业务层实现：校验、排序、结算、分派等规则，排班在 `DormDutyServiceImpl`，结算与记账解析在 `DormBillServiceImpl` |
| `mapper` + `resources/mybatis` | 数据层：接口与 XML 一一对应，含动态 SQL 与批量插入 |
| `entity` | 实体：与表字段一一对应，手写访问器 |
| `common` / `config` / `interceptor` / `handler` / `util` | 统一返回体、Web 配置、登录态拦截、全局异常、日期工具 |
| `resources/static` | 前端页面与公共资源，由 Boot 直接对外提供 |
| `sql` | 建库建表与演示数据脚本 |

代码规模：46 个 Java 文件、8 个 Mapper XML、9 个前端文件、29 个 HTTP 接口。

### 3.3 前端页面清单

| 页面 | 文件 | 功能 | 主要接口 |
| --- | --- | --- | --- |
| 登录 | `login.html` | 账号密码登录 | `/api/user/login` |
| 首页工作台 | `home.html` | 统计卡、本月小结、五个业务面板 | `/api/info`、`/api/member/list` 等 |
| 宿舍成员 | `member.html` | 成员与床位增删 | `/api/member/*` |
| 公共物资 | `goods.html` | 物资登记、领用、补货提醒 | `/api/goods/*` |
| AA 记账 | `bill.html` | 账单增改删、一句话记账、结算方案 | `/api/bill/*` |
| 值日排班 | `duty.html` | 排班、完成、换班、统计 | `/api/duty/*` |
| 宿舍报修 | `repair.html` | 提交、受理、完工、超时标记 | `/api/repair/*` |

---

## 4 核心代码与设计说明

### 4.1 数据库关键表设计

数据库 `dorm_manager`，字符集 utf8mb4，共 8 张表。除宿舍表与登录表外，六张业务表都带 `dorm_id` 并建有普通索引 `idx_dorm`；金额统一 `DECIMAL(10,2)`；分摊人数与值日日期落在记录本身，成员变动后历史账单仍按当时的规则显示。

| 表名（用途） | 关键字段 |
| --- | --- |
| `dorm_info`（宿舍信息） | `dorm_name`、`max_count`（默认 6） |
| `dorm_member`（成员与床位） | `name`、`account`、`student_no`、`major`、`bed_no`、`gender`、`role`、`email`、`phone` |
| `dorm_goods`（公共物资） | `name`、`num`、`spec`、`location`、`remark`、`create_time` |
| `dorm_bill`（AA 账单） | `name`、`category`、`money`、`payer`、`split_count`、`bill_date` |
| `dorm_duty`（值日排班） | `duty_date`、`user_name`、`origin_user`、`swap_reason`、`tasks`、`status`、`finish_time` |
| `dorm_repair`（报修单） | `title`、`type`、`content`、`submit_user`、`submit_time`、`status`、`handler`、`assignee`、`expect_time` |
| `dorm_notice`（宿舍公告） | `title`、`time` |
| `sys_user`（登录账号） | `username`（唯一）、`password`、`dorm_id` |

设计取舍：

- 金额用 `DECIMAL` 而非 `FLOAT`，避免分摊出现 0.1 类精度误差；结算统一两位小数四舍五入，余额不足一分钱视为结清。
- 换班不单独建流水表，而是把原始值日人与换班原因写在排班记录上：`origin_user` 只在第一次换班时写入，之后再换也不覆盖，还班才有依据，页面因此能直接显示"由 孙七 换给 周八"。
- 报修的 `assignee` 与 `expect_time` 由类型决定，写入单据而非页面临时计算，超时判断才有同一依据。

### 4.2 后端 Controller / Service / Mapper 交互流程

```
浏览器 fetch（带 dormId 请求头）
   → AuthInterceptor 校验 dormId（缺失返回 HTTP 200 + code 403）
   → Controller 解析路径参数 / 请求体 / 查询参数
   → Service 实现业务规则（校验、排序、结算、分派）
   → Mapper 接口 → mybatis/*.xml 执行 SQL
   → 实体映射 → Controller 包装成 Result{code,msg,data}
```

返回码约定：`200` 成功、`400` 参数或业务校验失败、`401` 账号密码错误、`403` 缺少 dormId、`500` 系统异常。业务异常把原因原样带回页面，系统异常只提示"系统异常，请稍后重试"并在后端记日志，不向前端暴露堆栈。

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    // 业务校验失败：把原因原样带给页面，前端直接 toast
    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Object> handleBiz(IllegalArgumentException e) {
        return Result.fail(400, e.getMessage());
    }
    @ExceptionHandler(Exception.class)
    public Result<Object> handleAllException(Exception e) {
        log.error("接口处理失败", e);
        return Result.fail(500, "系统异常，请稍后重试");
    }
}
```

接口清单（29 个）：

- **登录**：`POST /api/user/login`
- **概览**：`GET /api/info`
- **成员**：`GET /api/member/list`、`POST /api/member/add`、`POST /api/member/update`、`DELETE /api/member/delete/{id}`
- **物资**：`GET /api/goods/list`、`POST /api/goods/add`、`POST /api/goods/update`、`DELETE /api/goods/delete/{id}`
- **账单**：`GET /api/bill/list`、`POST /api/bill/add`、`POST /api/bill/update`、`DELETE /api/bill/delete/{id}`、`GET /api/bill/settlement`、`POST /api/bill/parse`
- **值日**：`GET /api/duty/list`、`GET /api/duty/stats`、`POST /api/duty/plan`、`POST /api/duty/add`、`POST /api/duty/done/{id}`、`POST /api/duty/swap`、`DELETE /api/duty/delete/{id}`
- **报修**：`GET /api/repair/list`、`POST /api/repair/add`、`POST /api/repair/handle`、`DELETE /api/repair/delete/{id}`
- **公告**：`GET /api/notice/list`、`POST /api/notice/add`

### 4.3 值日排班、换班与统计

排班步骤：统计每人欠班与已完成次数 → 按"欠班降序、已完成升序"排序得到轮转队列 → 按天推进，跳过已占用日期、只排今天及以后，并用 `guard` 计数防止日期排满时死循环 → 批量插入后回查一次拿到自增 id。

```java
for (DormDuty d : history) {
    // 排班被换给别人，原始值日人算欠一个班，下次排班优先补上
    if (d.getOriginUser() != null && !d.getOriginUser().equals(d.getUserName())) {
        owed.merge(d.getOriginUser(), 1, Integer::sum);
    }
    if (d.getStatus() != null && d.getStatus() == 1) {
        done.merge(d.getUserName(), 1, Integer::sum);
    }
}
queue.sort((a, b) -> {
    int oa = owed.getOrDefault(a.getName(), 0);
    int ob = owed.getOrDefault(b.getName(), 0);
    if (oa != ob) {
        return ob - oa;   // 欠班多的先排
    }
    return done.getOrDefault(a.getName(), 0) - done.getOrDefault(b.getName(), 0);
});
```

换班四道校验：已完成的班不能换；代班人不能是原值日人本人；代班人必须是本宿舍在册成员；该日期不能已存在另一条排班。校验通过后追加换班流水，原始值日人只在第一次换班时记录。完成操作做了幂等处理，重复点"完成"不报错只是忽略。

### 4.4 AA 结算与一句话记账

结算三遍扫描：累加每人垫付并按 `split_count` 平摊 → 用"垫付减应摊"得净额，正数进应收列表、负数进应付列表 → 两个列表按金额降序贪心配对，任意一方余额不足一分钱即视为结清。

```java
BigDecimal amount = debt.min(credit).setScale(2, RoundingMode.HALF_UP);
if (amount.compareTo(BigDecimal.ZERO) > 0) {
    t.put("from", debtor.get("name"));
    t.put("to", creditor.get("name"));
    t.put("amount", amount);
    transfers.add(t);
}
// 余额小于一分钱就当结清，避免浮点尾巴导致来回转
if (debt.subtract(amount).compareTo(new BigDecimal("0.01")) < 0) { i++; }
if (credit.subtract(amount).compareTo(new BigDecimal("0.01")) < 0) { j++; }
```

一句话记账：正则取第一个金额（整数或两位小数）→ 用本宿舍成员姓名匹配付款人 → 去掉金额、人名与"买、购买、采购、记账、一共、花了、垫付、付"等口头词，去标点后为空则记"公共开销"。

以当前演示数据实算：6 笔账单合计 109.00 元，6 人分摊，每人应摊 18.17 元；算法给出 5 笔转账即可结清（见图 10），若按"每个人对每个人都结一次"需要十几笔。

### 4.5 报修分派与响应时限

| 故障类型 | 典型问题 | 受理单位 | 承诺时限 |
| --- | --- | --- | --- |
| 水电 | 漏水、跳闸、水龙头滴水 | 后勤水电班（宿管登记） | 2 小时 |
| 电器 | 灯管闪烁、插座、空调 | 后勤电工班 | 4 小时 |
| 网络 | 网口、无线信号 | 校园网服务中心 | 12 小时 |
| 门窗 | 门锁松动、玻璃、纱窗 | 后勤维修班（宿管登记） | 24 小时 |
| 家具 | 床板、柜门、桌椅 | 后勤维修班 | 48 小时 |
| 其他 | 未归类的故障 | 宿管值班室 | 24 小时 |

处理环节只接受两种状态：`1` 处理中、`2` 已完工；受理时没填具体师傅先记"后勤值班师傅"，完工前必须填写实际处理人，否则拒绝提交，保证维修记录可追溯。

### 4.6 前端核心页面与状态管理

前端 9 个文件：7 个页面 + `common.css`（浅绿主题：底 `#f5fbf6`、侧栏 `#f0f9f1`、主色 `#4CAF50`）+ `common.js`。登录态存在 **sessionStorage** 的 `dorm_login_v1`，字段为 `id / username / dormId / memberName / role / dormName / maxCount`；每页加载先 `requireLogin()` 校验，再 `renderShell()` 渲染侧栏、写当前登录人、按角色隐藏 `.leader-only` 控件。

```javascript
var API_BASE = (location.port === '8080') ? '' : 'http://localhost:8080';

function request(method, path, body) {
  var headers = { 'Content-Type': 'application/json' };
  var p = getLogin();
  if (p && p.dormId != null) { headers['dormId'] = String(p.dormId); }
  var options = { method: method, headers: headers };
  if (body !== undefined && body !== null) { options.body = JSON.stringify(body); }
  return fetch(API_BASE + path, options).then(function (res) {
    return res.text().then(function (text) {
      var json = JSON.parse(text);
      if (json.code === 403) {              // 登录失效：清态回登录页
        sessionStorage.removeItem(LOGIN_KEY);
        location.href = 'login.html';
        throw new Error(json.msg || '登录已失效');
      }
      if (json.code !== 200) { throw new Error(json.msg || '操作失败'); }
      return json.data;
    });
  }, function () { throw new Error('网络异常，请确认后端服务已启动'); });
}
```

渲染策略是"数据变了就整体重绘"：先 `showLoading()` 取数、拼表格、`hideLoading()`。由于表格由脚本生成，成员页与物资页在渲染完会再隐藏一次管理按钮，否则动态插入的行会把删除按钮带出来。

公共工具集中在 `common.js`：`val()`、`isMoney()`、`isPositiveInt()`、`isPhone()`、`confirmDel()`、`formatDate()`、`todayStr()`、`isOverdue()`、`failTip()`。页面由 8080 提供时接口走相对路径，用 IDEA 63342 预览时指向 `http://localhost:8080`，后端 `@CrossOrigin` 与拦截器放行 OPTIONS 保证预览也能取数。

---

## 5 环境配置与运行指南

### 5.1 版本要求

| 组件 | 版本要求 | 说明 |
| --- | --- | --- |
| JDK | 17 | pom 中 `source/target` 均为 17 |
| Maven | 3.8 及以上 | 下载依赖、打包 jar |
| MySQL | 8.0 | utf8mb4 |
| Node.js | **不需要** | 前端无构建步骤，不执行任何 npm 命令 |
| 浏览器 | Chrome / Edge 较新版本 | 页面访问与 F12 调试 |

### 5.2 数据库导入

```bash
mysql -u root -p --default-character-set=utf8mb4 < sql/dorm_init.sql
```

脚本首行是 `DROP DATABASE IF EXISTS dorm_manager`，重复执行会得到干净环境；若本机同名库里有要保留的数据，先备份或去掉 `DROP / CREATE DATABASE` 两行，手动选库后再执行建表部分。

执行完可用 `SHOW TABLES` 检查 8 张表是否齐全，`SELECT COUNT(*) FROM dorm_member` 应返回 6。脚本写入：1 间宿舍（302 宿舍，6 人间）、6 名成员、5 种物资、5 笔账单（合计 97.00 元）、7 天值日排班（含 12-25 孙七换给周八的换班记录）、3 条报修、3 条公告。

### 5.3 application.yml 修改项

```yaml
server:
  port: 8080
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://127.0.0.1:3306/dorm_manager?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: 你的数据库密码
mybatis:
  mapper-locations: classpath:mybatis/*.xml
  type-aliases-package: com.dorm.entity
  configuration:
    map-underscore-to-camel-case: true
```

要点：

- `serverTimezone` 必须显式指定，否则 MySQL 8 驱动在部分环境下会因时区未识别报错；
- `mapper-locations` 必须是 `classpath:mybatis/*.xml`（与 `resources/mybatis` 一致），写成 `classpath:mapper/*.xml` 会导致 `Invalid bound statement`；
- 端口被占用时改 `server.port`，并同步调整访问地址。

### 5.4 启动命令

```bash
# 方式一：源码启动
mvn spring-boot:run

# 方式二：打包后运行（打包前先停掉占用 8080 的进程）
mvn clean package -DskipTests
java -jar target/Exp241411040011-1.0-SNAPSHOT.jar
```

或在 IDEA 中直接运行启动类 `com.dorm.DormManagerApplication`。

日志出现 `Tomcat started on port(s): 8080` 后打开 <http://localhost:8080>，会被 `WebConfig` 重定向到登录页，用 `stu1 / 123456` 登录即可。启动成功的控制台输出如图 1。

![后端启动日志](docs/screenshots/15-startup.png)

**图 1　后端启动日志。** IDEA 中运行 `com.dorm.DormManagerApplication`，控制台打印 Spring Boot 2.7.18 启动横幅，最后两行 `Tomcat started on port(s): 8080 (http)`、`Started DormManagerApplication in 5.624 seconds`，说明端口 8080 已监听，此时浏览器访问 <http://localhost:8080> 即进入登录页。

**前端无需单独启动**：页面由 Spring Boot 的 `static` 目录直接提供。若只想调界面，可在 IDEA 中右键 `home.html` 用内置服务器（63342）打开，此时 `common.js` 会把接口指向 8080，后端必须同时运行；替换文件后按 `Ctrl+F5` 强制刷新。

### 5.5 常见问题

| 现象 | 原因与处理 |
| --- | --- |
| `Port 8080 was already in use` | 先结束占用 8080 的 java 进程，或改 `server.port` |
| 启动报 `Invalid bound statement` | `mapper-locations` 写错或 XML 与 Mapper 接口不同名 |
| 页面一直显示加载中 | 后端未启动 / 端口不是 8080 / 登录态失效，F12 看 Network 标红请求 |
| 接口返回 403 | 缺少 `dormId` 请求头，退出重新登录即可 |
| 中文乱码 | 库与连接串统一 utf8mb4，导入时加 `--default-character-set=utf8mb4` |

---

## 6 相关功能截图

以下 14 张截图全部取自系统真实运行页面：Chrome 1440 宽窗口，演示账号 `stu1` 登录，数据为 `sql/dorm_init.sql` 导入后又追加了一笔 12 元"湿纸巾"的当前状态，因此账单显示 6 笔、合计 109.00 元。按界面分节排列，每张图下为对应说明。

### 6.1 登录页（login.html）

![登录页](docs/screenshots/01-login.png)

**图 2　登录页。** 账号与密码为必填项，为空时在输入框下方显示提示并阻止提交；账号或密码错误时在表单内提示"账号或密码不正确"，不跳页。校验通过后把身份信息写入 sessionStorage 并跳转工作台。

### 6.2 首页工作台（home.html）

![首页工作台](docs/screenshots/02-home.png)

**图 3　首页工作台。** 左侧为六个模块菜单与当前登录人（张三 · 舍长），右上可退出；主体从上到下是问候语与四条快捷入口、四张统计卡、本月小结、成员 / 最近账单 / 今日值日 / 在办报修 / 公告五个面板，全部数字由接口实时返回。

![首页统计与本月小结](docs/screenshots/03-home-top.png)

**图 4　首页统计与本月小结（局部放大）。** 在册成员 6 人（床位上限 6 人）、公共物资 5 种共 8 件（3 项偏少）、本月开销 ¥109.00（6 笔，人均 ¥18.17）、在办报修 2 条（2 条已超时）。本月小结由两段真实数据拼成；值日提示用浅绿底强调，写清今天谁值日、还有几次待完成。

### 6.3 宿舍成员（member.html）

![宿舍成员](docs/screenshots/04-member.png)

**图 5　宿舍成员管理。** 页头统计在册 6 人、舍长 1 人、男生 6 人、专业方向 3 个；表格列出姓名、学号、专业、床位、性别、角色、联系方式、邮箱与入住时间；左上是"上限 6 人，剩余 0 个床位"，满员后不再允许新增。

![添加成员表单](docs/screenshots/05-member-form.png)

**图 6　添加成员表单。** 姓名、学号、专业、床位必填，联系方式要求 11 位手机号、邮箱可空。示例中填了 7 位的 `1380000` 后点保存，字段下方立即出现红字"手机号需为 11 位数字"并拦住提交；服务端对空名称、重复学号、超出床位上限同样返回 400。

### 6.4 公共物资（goods.html）

![公共物资](docs/screenshots/06-goods.png)

**图 7　公共物资管理。** 物资种类 5、库存总量 8 件、需补货 3 项；补货提醒用真实数量拼成"垃圾袋（剩 1 件）、拖把（剩 1 件）、扫把（剩 1 件）"，并建议采购后回 AA 记账记一笔。表格列出名称、数量、规格、存放位置与备注，数量不足 2 件的行标注"偏少"。

### 6.5 AA 记账（bill.html）

![AA 记账](docs/screenshots/07-bill.png)

**图 8　AA 记账。** 本月合计 ¥109.00、6 笔、人均应摊 ¥18.17、最高单笔 ¥30.00；表格按日期倒序列出消费名称、分类、金额、垫付人、分摊人数、人均应付、日期与备注。工具栏左侧是"+ 手动记一笔"，右侧是一句话记账输入框。

![一句话记账表单](docs/screenshots/08-bill-form.png)

**图 9　一句话记账（识别后回填）。** 输入"买抽纸 18 元 李四付"点"识别并填入"：名称自动变成"抽纸"，金额 18，垫付人选中"李四（2号床）"，分类日用品、分摊 6 人、日期为当天，底部提示"已按名字识别到付款人：李四"。识别只回填表单，仍可逐项修改。

![AA 结算方案](docs/screenshots/09-settle.png)

**图 10　AA 结算方案。** 张三垫 36 元、应摊 18.17，净额 +¥17.83 收周八 ¥17.83；李四 +¥11.83 分四笔收（周八 0.34、赵六 8.17、孙七 3.17、王五 0.15）；王五 −0.17、赵六 −8.17、孙七 −3.17、周八 −18.17 分别转出。底部"共 5 笔转账：4 人要付钱，2 人要收钱"由贪心配对算出。

### 6.6 值日排班（duty.html）

![值日排班](docs/screenshots/10-duty.png)

**图 11　值日排班。** 按日期列出值日人、值日事项、状态与完成时间，今天那行左侧有绿色竖条并标注"今天"；12-21 至 12-23 已完成并带完成时间；12-25 显示"周八 代班 / 由 孙七 换给 周八"，说明换班保留了原始值日人。

![换班表单](docs/screenshots/11-swap.png)

**图 12　换班表单。** 顶部先说明影响："2026-12-24 星期四 原本由 赵六 值日。换成别人后，赵六 记一次欠班，下次排班优先补上。"代班人下拉只列本宿舍在册成员，换班原因必填；愿意对调的可先换给 B，再把 B 那天换给 A，原因写"对调"。

![值日统计](docs/screenshots/12-dutystat.png)

**图 13　值日统计。** 张三 2/1、李四 3/1、王五 2/1、赵六 2/0、孙七 4/0 欠 1 次、周八 1/0 代 1 次。孙七的欠班与周八的代班都来自 12-25 那次换班，两列互为对应，与图 11 完全一致。

### 6.7 宿舍报修（repair.html）

![宿舍报修](docs/screenshots/13-repair.png)

**图 14　宿舍报修。** 待处理 1、处理中 1、已完工 1、已超时 2；"报修报给谁"用真实单据列出在办两条及受理方，并提示 2 条已超时；下方列出全部六类问题的分派规则与承诺时限，表格逐条显示受理方、响应时限（超时标红）、提交人与时间、状态、处理人与操作。

![提交报修表单](docs/screenshots/14-repair-form.png)

**图 15　提交报修表单。** 类型选"水电"后，表单下方立即提示"将提交给：后勤水电班（宿管登记），承诺 2 小时内响应"，提交时受理方与 `expect_time` 一并落库；列表里的"受理"由受理方接单，"完工"必须填写实际处理人。
