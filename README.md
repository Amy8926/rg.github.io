# 基于微服务与 AI 辅助的校园智能工单运维平台

> 毕业设计 / 课程设计可运行工程。后端 Spring Cloud 微服务 + 前端 Vue3 + Element Plus，**默认使用 H2 内存数据库，克隆下来不用装数据库就能直接跑**。

---

## 一、系统组成

| 微服务 | 端口 | 职责 |
| --- | --- | --- |
| campus-user-service | 8181 | 登录、用户与角色管理、校区楼栋信息、消息通知 |
| campus-workorder-service | 8182 | 工单提交、派单、接单、完工、评价、知识库 |
| campus-ai-service | 8183 | AI 故障分类、紧急等级判定、摘要、相似案例推荐 |
| campus-stat-service | 8184 | 统计看板（总量、完成率、满意度、类型分布、维修时长） |
| campus-web | 5173 | 前端页面（Vue3 + Vue Router + Element Plus） |

服务之间用 **OpenFeign 直连**（不依赖注册中心，省去 Nacos，降低启动门槛）。
AI 服务默认是**规则引擎实现**，离线可跑；如需接入大模型，改 `AiService.analyze()` 即可（文件内已写注释）。

```
campus-workorder-platform
├── pom.xml                       # 父工程（聚合 4 个后端模块）
├── sql/campus_workorder.sql      # MySQL 建表 + 初始数据（切 MySQL 时用）
├── docker-compose.yml            # 可选：一键起 MySQL
├── campus-common                 # 公共模块（统一返回 Result、状态常量）
├── campus-user-service           # 用户服务 8181
├── campus-workorder-service      # 工单服务 8182
├── campus-ai-service             # AI 服务 8183
├── campus-stat-service           # 统计服务 8184
└── campus-web                    # Vue3 前端 5173
```

---

## 二、环境要求

| 软件 | 版本 | 说明 |
| --- | --- | --- |
| JDK | **11**（8 也可，改 pom 的 java.version） | 项目按 JDK 11 编译 |
| IntelliJ IDEA | 2021.3 及以上 | 社区版即可 |
| Maven | 3.6+ | IDEA 自带，也可用本地 Maven |
| Node.js | 16+（推荐 18/20） | 只跑前端需要；不跑前端可跳过 |

---

## 三、方式一：IDEA 直接运行（推荐，零数据库配置）

### 1. 打开项目
- IDEA → `File` → `Open` → 选中 **campus-workorder-platform 文件夹**（不是单个模块）→ 以 Maven 项目打开。
- 右下角提示 Maven 依赖导入时点 `Load`/`Import Changes`，等依赖下载完成（首次约 2~5 分钟）。
- `File` → `Project Structure` → `Project` → SDK 选择 **JDK 11**，Language level 选 11。

### 2. 启动顺序（重要）
依次运行下面 4 个启动类（右键 → Run）：

1. `campus-ai-service` → `com.campus.ai.AiApplication`（8183）
2. `campus-user-service` → `com.campus.user.UserApplication`（8181）
3. `campus-workorder-service` → `com.campus.workorder.WorkOrderApplication`（8182）
4. `campus-stat-service` → `com.campus.stat.StatApplication`（8184）

> AI 服务要先启动，因为工单提交时会调用它；即使没启动也不会报错，工单会走降级逻辑（分类为"其他"），可在工单服务日志看到 `调用 AI 服务失败，使用降级方案`。

启动成功日志：
```
AI 辅助服务启动成功: http://localhost:8183
用户服务启动成功: http://localhost:8181
工单服务启动成功: http://localhost:8182
统计服务启动成功: http://localhost:8184
```

### 3. 验证后端（任选一种）
浏览器直接打开：
- 全部工单：`http://localhost:8182/workorder/all`
- 看板数据：`http://localhost:8184/stat/dashboard`
- AI 分析（用 Postman/接口工具 POST）：`http://localhost:8183/ai/analyze`，body：`{"text":"宿舍空调漏水"}`

### 4. 默认账号（密码都是 `123456`）

| 账号 | 角色 | 用途 |
| --- | --- | --- |
| student | 普通用户（学生） | 提交工单、评价 |
| teacher | 普通用户（教师） | 提交工单、评价 |
| repair01 | 维修人员（水电） | 接单、完工 |
| repair02 | 维修人员（网络） | 接单、完工 |
| admin | 管理员 | 派单、看板、知识库、用户管理 |

> 默认 H2 是**内存库**，每次重启服务都会回到初始化演示数据（4 条工单 + 5 个账号），方便反复演示。

---

## 四、启动前端（Vue3）

```bash
cd campus-web
npm install          # 首次安装，约 1 分钟（可用 --registry=https://registry.npmmirror.com 加速）
npm run dev
```

浏览器访问 `http://localhost:5173`，用上面的账号登录，三种角色看到的菜单不同：

- **普通用户**：发起报修 → 我的工单（详情 / 撤销 / 评价）
- **维修人员**：维修任务（待接单 / 维修中，查看 AI 摘要与相似案例，接单、完工）
- **管理员**：工单调度（筛选、派单 / 转派）、统计看板、知识库、用户管理、消息通知

前端接口地址在 `campus-web/src/api/index.js` 顶部 `BASE` 里集中配置，换端口只改这一处。

### 完整演示流程（答辩建议按这个走）
1. `student` 登录 → 发起报修，填写"宿舍空调漏水，地面全是水" → 提交后页面**立即显示 AI 分类=水电、紧急等级=紧急、摘要、相似案例**
2. `admin` 登录 → 工单调度，找到该工单 → 派单给 `repair01`
3. `repair01` 登录 → 维修任务"待接单" → 接单 → 维修中 → 填维修结果 → 标记完成
4. `student` 登录 → 我的工单"待评价" → 评价 5 星
5. `admin` → 统计看板，总量 / 完成率 / 满意度 / 类型分布实时变化；知识库自动新增一条完工记录；`student`/`repair01` 的消息通知里有推送

---

## 五、方式二：切换为 MySQL（论文若要求 MySQL 就用这个）

1. 建库并导入表：执行 `sql/campus_workorder.sql`（Navicat / DataGrip / 命令行均可），或用 Docker：
   ```bash
   docker compose up -d      # 自动创建 campus_workorder 库并执行 sql 目录脚本，root 密码 123456
   ```
2. 改两个服务的 `application.yml`（`campus-user-service`、`campus-workorder-service`）：
   - 注释掉 H2 的 `datasource` 4 行，放开下面 MySQL 的 4 行（默认 root/123456，按需改）
   - 把 `spring.sql.init.mode: always` 改成 `never`（否则会重复插入演示数据，且 MySQL 不支持 H2 的 `DATEADD`）
3. 重新启动服务即可。

---

## 六、打包与命令行部署

```bash
# 在项目根目录执行
mvn clean package -DskipTests

# 启动（顺序：ai → user → workorder → stat）
java -jar campus-ai-service/target/campus-ai-service-1.0.0.jar
java -jar campus-user-service/target/campus-user-service-1.0.0.jar
java -jar campus-workorder-service/target/campus-workorder-service-1.0.0.jar
java -jar campus-stat-service/target/campus-stat-service-1.0.0.jar
```

Windows 可用 `start-all.bat`，Linux/Mac 可用 `bash start-all.sh`（脚本在项目根目录）。

---

## 七、主要接口清单

### 用户服务 8181
| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | /user/login | 登录 `{username,password}` |
| GET | /user/list | 用户列表 |
| GET | /user/role/{role} | 按角色查询（工单服务调用） |
| POST | /user/save | 新增用户 |
| PUT | /user/update | 修改用户（含启用/禁用） |
| DELETE | /user/delete/{id} | 删除用户 |
| GET | /notice/list?userId= | 我的通知 |
| POST | /notice/send | 发送通知（内部调用） |
| PUT | /notice/readAll?userId= | 全部已读 |

### 工单服务 8182
| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | /workorder/submit | 提交工单（自动调 AI） |
| GET | /workorder/list?userId=&repairUserId=&status= | 工单列表 |
| GET | /workorder/all | 全部工单（管理端 / 统计端） |
| GET | /workorder/{id} | 工单详情 |
| POST | /workorder/dispatch?orderId=&repairUserId=&repairUserName= | 派单 / 转派 |
| POST | /workorder/accept?orderId=&repairUserId= | 接单 |
| POST | /workorder/finish | 完工 `{orderId,repairResult,repairImgUrl}` |
| POST | /workorder/evaluate | 评价 `{orderId,score,commentContent}` |
| POST | /workorder/cancel/{id} | 撤销（仅待派单） |
| GET | /workorder/repairUsers | 维修人员下拉 |
| GET/POST/PUT/DELETE | /knowledge/... | 知识库增删改查 |

### AI 服务 8183
| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | /ai/analyze | `{"text":"..."}` → classify / level / summary / historyCase / suggestTeam |
| GET | /ai/health | 健康检查 |

### 统计服务 8184
| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | /stat/dashboard | 总量、各状态数、完成率、平均满意度、平均时长、类型/等级分布 |

---

## 八、常见问题

1. **端口被占用**：报错 `Port 8181 was already in use`。改对应模块 `application.yml` 的 `server.port`，同时改调用方的 Feign 地址（`campus.ai.url` / `campus.user.url` / `campus.workorder.url`）和前端 `api/index.js` 的 BASE。
2. **Maven 依赖下载慢**：在 `~/.m2/settings.xml` 配置阿里云镜像：
   ```xml
   <mirror>
     <id>aliyun</id>
     <mirrorOf>central</mirrorOf>
     <url>https://maven.aliyun.com/repository/public</url>
   </mirror>
   ```
3. **Lombok 报红 / getter 不存在**：IDEA 装 Lombok 插件，并开启 `Settings → Build → Compiler → Annotation Processors → Enable annotation processing`。
4. **Feign 调不通**（工单分类变成"其他"）：确认 AI 服务（8183）已启动；确认 `campus-workorder-service/application.yml` 里的 `campus.ai.url` 端口正确。
5. **前端 401/CORS**：后端每个服务都已配置 `CorsConfig` 全放开；如果改过端口，记得同步 `api/index.js`。
6. **H2 数据重启就没了**：这是内存库特性，换 MySQL 即可持久化。

---

## 九、可写进论文的设计点

- **微服务拆分**：按业务边界拆成用户、工单、AI、统计四服务，接口通过 Feign 调用，AI 服务故障时工单服务降级不阻塞主流程（可用来说明系统可用性设计）。
- **AI 辅助流程**：工单提交 → 文本送入 AI 服务 → 返回分类/等级/摘要/相似案例 → 写入工单表 → 管理端派单参考；无需独立 AI 页面，结果嵌入工单列表与详情。
- **工单状态机**：`待派单 → 待接单 → 维修中 → 待评价 → 已闭环`，另有 `已撤销` 分支，状态校验集中在 `WorkOrderService`。
- **知识沉淀闭环**：完工自动写知识库，人工可维护，形成"报修—维修—沉淀—复用"闭环。
- **统计看板**：统计服务实时聚合工单数据，计算完成率、满意度、平均维修时长与故障分布，为后勤管理决策提供依据。
