# 架构文档
## 模块调用Mermaid图
```mermaid
graph LR
User[campus-user-service 8181] --> WorkOrder
WorkOrder[campus-workorder-service 8182] --> AI
AI[campus-ai-service 8183] --> Stat
Stat[campus-stat-service 8184] --> End[前端campus-web]