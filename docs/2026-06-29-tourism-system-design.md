# 旅游管理系统设计文档

## 项目概述

前后端分离架构旅游管理系统，包含游客前台和管理员后台。

- 前端：Vue3 + Element Plus + Vue Router + Axios + ECharts
- 后端：SpringBoot + MyBatis-Plus + MySQL + JWT + Validation
- 密码加密：MD5
- 开发顺序：数据库 → 后端 → 前端

## 数据库设计（7 张表）

### user 用户表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT PK | 主键 |
| username | VARCHAR(50) UNIQUE NOT NULL | 用户名 |
| password | VARCHAR(100) NOT NULL | 密码(MD5) |
| nickname | VARCHAR(50) | 昵称 |
| phone | VARCHAR(20) | 手机号 |
| email | VARCHAR(100) | 邮箱 |
| avatar | VARCHAR(255) | 头像URL |
| role | VARCHAR(20) DEFAULT 'user' | user/admin |
| status | INT DEFAULT 1 | 1正常 0禁用 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### category 线路分类表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT PK | 主键 |
| name | VARCHAR(50) NOT NULL | 分类名称 |
| description | VARCHAR(255) | 分类描述 |
| sort | INT DEFAULT 0 | 排序 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### tour_route 旅游线路表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT PK | 主键 |
| title | VARCHAR(100) NOT NULL | 线路标题 |
| cover_image | VARCHAR(255) | 封面图URL |
| category_id | BIGINT | 分类ID |
| price | DECIMAL(10,2) | 价格 |
| original_price | DECIMAL(10,2) | 原价 |
| days | INT | 出行天数 |
| destination | VARCHAR(100) | 目的地 |
| description | TEXT | 线路描述 |
| schedule | TEXT | 行程安排 |
| notice | TEXT | 出行须知 |
| images | TEXT | 图片URL列表(JSON数组) |
| tags | VARCHAR(255) | 标签(逗号分隔) |
| sales | INT DEFAULT 0 | 销量 |
| status | INT DEFAULT 1 | 1上架 0下架 |
| is_hot | INT DEFAULT 0 | 热门推荐 |
| is_recommend | INT DEFAULT 0 | 首页推荐 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### order 订单表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT PK | 主键 |
| order_no | VARCHAR(32) UNIQUE NOT NULL | 订单号(雪花ID) |
| user_id | BIGINT | 用户ID |
| route_id | BIGINT | 线路ID |
| route_title | VARCHAR(100) | 线路标题(冗余) |
| travel_date | DATE | 出行日期 |
| people_count | INT | 出行人数 |
| total_price | DECIMAL(10,2) | 总价 |
| contact_name | VARCHAR(50) | 联系人 |
| contact_phone | VARCHAR(20) | 联系电话 |
| status | VARCHAR(20) DEFAULT 'pending' | pending/paid/completed/cancelled |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### favorite 收藏表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT PK | 主键 |
| user_id | BIGINT | 用户ID |
| route_id | BIGINT | 线路ID |
| create_time | DATETIME | 创建时间 |

UNIQUE(user_id, route_id)

### article 资讯公告表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT PK | 主键 |
| title | VARCHAR(100) NOT NULL | 标题 |
| cover_image | VARCHAR(255) | 封面图 |
| summary | VARCHAR(500) | 摘要 |
| content | LONGTEXT | 正文 |
| type | VARCHAR(20) | notice/strategy/news |
| status | INT DEFAULT 1 | 1发布 0下架 |
| view_count | INT DEFAULT 0 | 浏览量 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### banner 轮播图表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT AUTO_INCREMENT PK | 主键 |
| title | VARCHAR(100) | 标题 |
| image_url | VARCHAR(255) | 图片URL |
| link_url | VARCHAR(255) | 跳转链接 |
| sort | INT DEFAULT 0 | 排序 |
| status | INT DEFAULT 1 | 1启用 0禁用 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

## 后端 API 设计（28 个接口）

统一返回格式：
```json
{ "code": 200, "message": "success", "data": {} }
```

### 认证 `/api/auth`
- POST `/login` — 登录，返回JWT token
- POST `/register` — 用户注册

### 用户 `/api/user`
- GET `/info` — 当前用户信息
- PUT `/info` — 修改个人信息
- PUT `/password` — 修改密码

### 分类 `/api/category`
- GET `/list` — 全部分类(前台)
- GET `/page` — 分页(后台)
- POST — 新增(后台)
- PUT — 修改(后台)
- DELETE `/{id}` — 删除(后台)

### 线路 `/api/route`
- GET `/page` — 前台分页搜索
- GET `/detail/{id}` — 详情
- POST — 新增(后台)
- PUT — 修改(后台)
- PUT `/status/{id}` — 上下架(后台)
- DELETE `/{id}` — 删除(后台)

### 收藏 `/api/favorite`
- POST `/{routeId}` — 收藏
- DELETE `/{routeId}` — 取消收藏
- GET `/list` — 我的收藏
- GET `/check/{routeId}` — 是否已收藏

### 订单 `/api/order`
- POST — 创建订单
- GET `/page` — 我的订单(前台)
- GET `/all` — 全部订单(后台)
- GET `/detail/{id}` — 订单详情
- PUT `/cancel/{id}` — 取消订单
- PUT `/status` — 修改状态(后台)

### 资讯 `/api/article`
- GET `/page` — 前台分页
- GET `/detail/{id}` — 详情
- POST — 发布(后台)
- PUT — 编辑(后台)
- DELETE `/{id}` — 删除(后台)

### 轮播图 `/api/banner`
- GET `/list` — 前台列表
- GET `/page` — 后台分页
- POST — 新增(后台)
- PUT — 修改(后台)
- DELETE `/{id}` — 删除(后台)

### 仪表盘 `/api/dashboard`
- GET `/stats` — 核心统计
- GET `/trend` — 30天订单趋势
- GET `/hot-routes` — 热门线路Top10

### 上传 `/api/upload`
- POST — 单文件上传

## 权限设计

- 公开接口：`/api/auth/**`、GET `/api/route/**`、GET `/api/category/**`、GET `/api/article/**`、GET `/api/banner/**`
- 用户接口：JWT 校验，role 为 user 或 admin
- 管理员接口：JWT 校验 + role=admin

## 前端路由设计

### 前台（7 个路由）
- `/` — 首页（轮播图、热门线路、推荐、资讯、统计数据）
- `/tour` — 线路列表（筛选、搜索、排序、分页卡片）
- `/tour/:id` — 线路详情（详情、日期/人数选择、收藏、预订）
- `/order/confirm` — 订单确认（信息确认、联系人表单）
- `/user` — 个人中心（订单管理、收藏、个人信息）
- `/article` — 资讯列表
- `/article/:id` — 资讯详情

### 后台（8 个路由）
- `/admin/login` — 管理员登录
- `/admin/dashboard` — 仪表盘（统计卡片+ECharts图表）
- `/admin/route` — 线路管理
- `/admin/category` — 分类管理
- `/admin/order` — 订单管理
- `/admin/user` — 用户管理
- `/admin/article` — 资讯管理
- `/admin/banner` — 轮播图管理

## 技术选型

| 层面 | 技术 |
|------|------|
| 前端框架 | Vue3 (Composition API) |
| UI组件 | Element Plus |
| 路由 | Vue Router 4 |
| HTTP | Axios |
| 图表 | ECharts |
| 富文本 | @wangeditor/editor |
| 后端框架 | SpringBoot 2.7+ |
| ORM | MyBatis-Plus 3.5+ |
| 认证 | JWT (jjwt) |
| 校验 | Spring Validation |
| 密码加密 | MD5 (DigestUtils) |
| 数据库 | MySQL 8.0 |
| 连接池 | SpringBoot 原生 HikariCP |
| 上传 | Spring MultipartFile |
| 跨域 | Spring CORS |
