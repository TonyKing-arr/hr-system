# 全国产化HR系统 - 微服务架构

基于Spring Boot 3.2 + Spring Cloud 2023 + Spring Cloud Alibaba构建的全国产化HR系统，包含10个微服务模块。

## 技术栈

### 后端框架
- **Spring Boot 3.2.0** - 基础框架
- **Spring Cloud 2023.0.0** - 微服务框架
- **Spring Cloud Alibaba 2023.0.0.0-RC1** - 阿里微服务组件
- **MyBatis-Plus 3.5.5** - 数据访问层
- **Flowable 7.0.0** - 工作流引擎

### 数据库
- **达梦DM8** - 国产数据库（Oracle兼容）
- **Druid** - 数据库连接池

### 中间件
- **Nacos 2.3.0** - 注册中心 & 配置中心
- **RocketMQ 5.0** - 消息队列
- **Redis** - 缓存 & 分布式锁
- **Redisson** - Redis客户端

### 其他组件
- **Knife4j** - API文档
- **Hutool** - 工具库
- **MapStruct** - 对象映射

## 系统架构

### 微服务模块
| 模块 | 端口 | 功能描述 |
|------|------|----------|
| hr-common | - | 公共模块：基础实体、统一响应、异常处理、工具类 |
| hr-gateway | 8080 | API网关：路由、鉴权、限流、跨域 |
| hr-organization | 8081 | 组织架构：组织、岗位、编制、时态表管理 |
| hr-person | 8082 | 人员信息：入职、离职、异动、档案管理 |
| hr-salary | 8083 | 薪酬核算：薪资引擎、个税计算、社保公积金、分片批处理 |
| hr-attendance | 8084 | 考勤排班：打卡、排班、请假、加班、月考勤汇总 |
| hr-recruitment | 8085 | 招聘管理：需求、职位发布、简历库、面试、Offer |
| hr-performance | 8086 | 绩效管理：KPI/OKR/360评估、校准、结果应用 |
| hr-training | 8087 | 培训继任报表：课程、学分、九宫格、继任计划、报表 |
| hr-workflow | 8088 | 工作流引擎：流程定义、实例、审批、动态审批链 |

### 数据库设计
- **时态表设计**：组织架构表包含生效/失效日期，支持历史追溯
- **分区设计**：考勤表按月分区，薪资结果表按租户分区
- **多租户**：所有表包含tenant_id字段，支持SaaS多租户
- **软删除**：所有表包含is_deleted字段，支持逻辑删除

## 快速开始

### 环境要求
- JDK 17+
- Maven 3.8+
- Docker & Docker Compose（可选）
- 达梦DM8数据库

### 1. 数据库初始化
```sql
-- 创建数据库
CREATE DATABASE HRDB;

-- 执行各模块的DDL文件
-- hr-organization/src/main/resources/sql/hr-organization-schema.sql
-- hr-person/src/main/resources/sql/hr-person-schema.sql
-- ... 其他模块的DDL
```

### 2. 配置修改
修改各模块的`application.yml`中的数据库连接信息：
```yaml
spring:
  datasource:
    url: jdbc:dm://localhost:5236/HRDB
    username: hr_sys
    password: hr_sys_123
```

### 3. 启动服务
```bash
# 1. 编译项目
mvn clean package -DskipTests

# 2. 启动Nacos（如果使用Docker）
docker-compose up -d nacos

# 3. 启动各微服务（按依赖顺序）
java -jar hr-gateway/target/hr-gateway-1.0.0-SNAPSHOT.jar
java -jar hr-organization/target/hr-organization-1.0.0-SNAPSHOT.jar
java -jar hr-person/target/hr-person-1.0.0-SNAPSHOT.jar
java -jar hr-salary/target/hr-salary-1.0.0-SNAPSHOT.jar
# ... 其他服务
```

### 4. 访问接口
- API网关：http://localhost:8080
- 组织架构API：http://localhost:8080/api/v1/org/**
- 人员管理API：http://localhost:8080/api/v1/person/**
- API文档：http://localhost:8080/doc.html

## 核心功能

### 组织架构管理
- **组织树管理**：多层级组织架构，支持拖拽调整
- **岗位管理**：岗位编制、岗位说明书
- **时态表**：组织变更历史追溯，支持生效日期
- **编制管理**：编制控制、超编预警

### 人员全生命周期
- **入职管理**：多步骤入职流程，状态机控制
- **异动管理**：10种异动类型（调岗、晋升、降级等）
- **离职管理**：离职流程、离职交接
- **档案管理**：教育经历、工作经历、家庭信息

### 薪酬核算
- **薪资引擎**：多薪资组、多薪资项目
- **个税计算**：累计预扣法，支持年终奖单独计税
- **社保公积金**：自动计算，支持各地政策
- **分片批处理**：按租户+薪资组分片，每片500人

### 考勤排班
- **智能排班**：班次模板、排班规则
- **打卡管理**：多种打卡方式（GPS、WiFi、蓝牙）
- **请假加班**：在线申请、审批流程
- **月考勤汇总**：自动锁定，联动薪酬模块

### 招聘管理
- **简历库**：AI简历解析、智能查重、人才标签
- **面试管理**：多轮面试、面试官评价
- **Offer管理**：Offer模板、电子签章
- **入职衔接**：自动创建人员档案

### 绩效管理
- **多模式考核**：KPI、OKR、360度、BSC
- **强制分布**：正态分布算法，支持校准
- **结果应用**：联动调薪、晋升、培训
- **绩效面谈**：面谈记录、改进计划

### 培训继任
- **培训体系**：课程管理、学分制度
- **人才盘点**：九宫格、潜力评估
- **继任计划**：关键岗位继任、就绪度评估
- **发展计划**：个人发展IDP

### 工作流引擎
- **动态审批链**：SpEL表达式动态路由
- **多审批方式**：会签、或签、转交、加签、催办
- **超时处理**：自动通过/拒绝/升级
- **表单引擎**：动态表单，支持业务数据绑定

## 部署架构

### 开发环境
```
Nginx → Spring Cloud Gateway → 微服务集群 → 达梦DM8
        ↑
     Nacos注册中心
```

### 生产环境建议
- **高可用**：Nacos集群、Redis哨兵、RocketMQ集群
- **监控**：Prometheus + Grafana + SkyWalking
- **日志**：ELK/EFK日志收集
- **安全**：Spring Security + JWT + 接口限流

## 配置说明

### 多环境配置
```yaml
# application.yml
spring:
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:dev}

# application-dev.yml (开发环境)
# application-test.yml (测试环境)
# application-prod.yml (生产环境)
```

### 多数据源配置
系统支持多数据源，通过`@DataSource`注解切换：
```java
@Service
public class OrgService {
    @DataSource("master")
    public void masterOperation() { }
    
    @DataSource("slave")
    public void slaveOperation() { }
}
```

## 开发规范

### 代码规范
1. **包结构**：controller/service/impl/mapper/entity/dto/config/event
2. **命名规范**：遵循阿里巴巴Java开发手册
3. **注释规范**：类、方法、复杂逻辑必须添加注释
4. **日志规范**：使用Slf4j，关键操作记录INFO日志

### API设计规范
1. **RESTful风格**：资源化URL，HTTP方法语义化
2. **版本控制**：URL路径版本控制（/api/v1/）
3. **统一响应**：使用Result<T>统一包装响应
4. **错误处理**：全局异常处理器，统一错误码

### 数据库规范
1. **表名**：小写+下划线，复数形式
2. **字段名**：小写+下划线
3. **主键**：统一使用NUMBER(20)类型
4. **时间字段**：create_time, update_time使用TIMESTAMP

## 常见问题

### Q1: 如何添加新的微服务模块？
1. 在父POM的modules中添加新模块
2. 复制现有模块的目录结构
3. 修改pom.xml中的artifactId和依赖
4. 创建对应的数据库DDL
5. 在网关中配置路由规则

### Q2: 如何实现自定义业务逻辑？
1. 在service层实现业务逻辑
2. 使用Spring事件机制解耦
3. 复杂逻辑使用策略模式
4. 批量操作使用分片批处理

### Q3: 如何扩展工作流节点类型？
1. 继承BaseApprovalNodeHandler
2. 实现节点处理逻辑
3. 注册到WorkflowEngine
4. 在BPMN中配置节点类型

## 许可证

本项目采用Apache License 2.0开源协议。

## 联系方式

如有问题或建议，请提交Issue或联系项目维护者。