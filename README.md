# JadeMarket — 玉器红黑榜

一个基于微信小程序的玉器/珠宝购物分享与商家评价平台。用户可以在不同电商平台（抖音、小红书、淘宝）分享购物体验，对商家进行推荐/不推荐评价，帮助他人避坑或发现好店。

## 技术栈

| 层级 | 技术 |
|------|------|
| 框架 | Spring Boot 3.2 |
| 语言 | Java 17 |
| 认证 | Spring Security + JWT |
| ORM | Spring Data JPA / Hibernate |
| 数据库 | MySQL 8 |
| 存储 | 阿里云 OSS（图片/文件） |
| 文档 | Swagger / OpenAPI (SpringDoc) |
| 构建 | Maven |
| 其他 | Lombok, Bean Validation |

## 功能模块

### 用户系统
- 微信小程序登录（通过 code 换取 openid）
- JWT 令牌认证
- 用户资料管理（昵称、头像）

### 帖子管理
- 创建购物分享帖子（关联商家、购买时间、平台来源）
- 帖子状态流转（待审核 → 审核中 → 已通过 → 已拒绝）
- 图片上传（阿里云 OSS）
- 交易截图上传
- 帖子分页查询、按用户/状态筛选
- 商家维度帖子聚合

### 评论系统
- 发表评论，支持图片
- 评论回复（嵌套结构）
- IP 归属地记录
- 评论点赞/取消点赞
- 帖子评论数统计

### 点赞系统
- 帖子点赞/取消点赞
- 评论点赞/取消点赞
- 点赞状态查询
- 点赞/点踩计数

### 商家管理
- 商家 CRUD（支持多平台：抖音/小红书/淘宝 + 自定义平台）
- 商家名称唯一性校验
- 商家描述、图片
- 推荐/不推荐数量动态计算

### 商家推荐
- 用户对商家进行推荐/不推荐
- 推荐状态查询与更新
- 推荐计数聚合（用户推荐 + 帖子推荐）

### 个人中心
- 我的帖子列表
- 我的评论/收到的评论
- 我的点赞/收到的点赞
- 未读评论和点赞数量
- 用户访问时间记录

### 反馈与运营
- 用户反馈提交
- 管理员反馈列表查询
- 管理员权限校验

## 快速开始

### 前置要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- 阿里云 OSS 服务（用于图片存储）
- 微信小程序 AppId 和 AppSecret

### 配置

复制 `src/main/resources/application.yml` 中的配置，通过环境变量或直接修改配置文件：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/jade_market?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: your-db-password

aliyun:
  oss:
    endpoint: oss-cn-shenzhen.aliyuncs.com
    access-key-id: your-aliyun-access-key
    access-key-secret: your-aliyun-access-secret
    bucket-name: your-bucket
    custom-domain: https://your-custom-domain.com

wechat:
  app-id: your-wechat-app-id
  app-secret: your-wechat-app-secret

jwt:
  secret: your-jwt-secret
  expiration: 86400000
```

### 构建与运行

```bash
# 编译打包
mvn clean package -DskipTests

# 运行（开发环境）
java -jar target/jade-market-1.0.0.jar --spring.profiles.active=dev

# 运行（生产环境）
java -jar target/jade-market-1.0.0.jar --spring.profiles.active=prod
```

### API 文档

启动后访问：`http://localhost:8080/swagger-ui/index.html`

## 项目结构

```
src/main/java/com/jade/
├── aspect/          # 日志切面
├── config/          # 安全、OSS、Swagger 等配置
├── controller/      # RESTful API 控制器
├── dto/             # 数据传输对象
├── entity/          # JPA 实体
├── repository/      # 数据访问层
├── service/         # 业务逻辑层
└── util/            # 工具类（JWT、OSS、DTO 映射）
```

## 许可证

MIT
