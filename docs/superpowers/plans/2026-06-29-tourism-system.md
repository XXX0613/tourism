# 旅游管理系统实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 从零搭建完整旅游管理系统（SpringBoot后端 + Vue3前台 + Vue3后台）

**Architecture:** 前后端分离，SpringBoot 三层架构(Controller/Service/Mapper)，Vue3 Composition API + Element Plus，JWT 认证，MD5 密码加密，Validation 参数校验

**Tech Stack:** SpringBoot 2.7+, MyBatis-Plus 3.5+, MySQL 8.0, JWT(jjwt 0.9.1), Vue3, Element Plus, Vue Router 4, Axios, ECharts, @wangeditor/editor

## Global Constraints

- 密码加密：MD5（Spring DigestUtils.md5DigestAsHex）
- 参数校验：Spring Validation 注解
- 统一返回：`Result` 类封装 `{code, message, data}`
- 数据库：MySQL 8.0，root/123456，库名 tourism_db
- 建表方式：生成 SQL 脚本 + MyBatis-Plus 辅助验证
- 开发顺序：后端全部完成 → 前台 → 后台
- 展示图片：使用网络公开实景图片 URL，不本地存储

---

## 文件结构映射

### 后端 `tourism-backend/`

```
pom.xml
src/main/java/com/tourism/
├── TourismApplication.java
├── common/
│   ├── Result.java              # 统一返回封装
│   └── GlobalExceptionHandler.java  # 全局异常处理
├── config/
│   ├── CorsConfig.java          # 跨域配置
│   ├── MyBatisPlusConfig.java   # MP分页插件
│   └── JwtInterceptor.java      # JWT拦截器
├── util/
│   └── JwtUtil.java             # JWT工具类
├── entity/
│   ├── User.java
│   ├── Category.java
│   ├── TourRoute.java
│   ├── Order.java
│   ├── Favorite.java
│   ├── Article.java
│   └── Banner.java
├── dto/
│   ├── LoginDTO.java
│   ├── RegisterDTO.java
│   ├── RouteQueryDTO.java
│   ├── OrderCreateDTO.java
│   └── PasswordDTO.java
├── mapper/
│   ├── UserMapper.java
│   ├── CategoryMapper.java
│   ├── TourRouteMapper.java
│   ├── OrderMapper.java
│   ├── FavoriteMapper.java
│   ├── ArticleMapper.java
│   └── BannerMapper.java
├── service/
│   ├── UserService.java
│   ├── CategoryService.java
│   ├── TourRouteService.java
│   ├── OrderService.java
│   ├── FavoriteService.java
│   ├── ArticleService.java
│   ├── BannerService.java
│   ├── DashboardService.java
│   └── impl/  (对应实现类)
├── controller/
│   ├── AuthController.java
│   ├── UserController.java
│   ├── CategoryController.java
│   ├── TourRouteController.java
│   ├── OrderController.java
│   ├── FavoriteController.java
│   ├── ArticleController.java
│   ├── BannerController.java
│   ├── DashboardController.java
│   └── UploadController.java
src/main/resources/
├── application.yml
└── db/
    └── tourism_db.sql
```

### 前台 `tourism-front/`

```
package.json  vite.config.js  index.html
src/
├── main.js  App.vue
├── api/
│   ├── request.js       # Axios实例+拦截器
│   ├── auth.js          # 登录/注册
│   ├── route.js         # 线路
│   ├── category.js      # 分类
│   ├── order.js         # 订单
│   ├── favorite.js      # 收藏
│   ├── article.js       # 资讯
│   └── banner.js        # 轮播图
├── router/index.js
├── views/
│   ├── Home.vue
│   ├── TourList.vue
│   ├── TourDetail.vue
│   ├── OrderConfirm.vue
│   ├── UserCenter.vue
│   ├── ArticleList.vue
│   └── ArticleDetail.vue
├── components/
│   ├── NavBar.vue
│   └── PageFooter.vue
└── assets/
    └── style.css
```

### 后台 `tourism-admin/`

```
package.json  vite.config.js  index.html
src/
├── main.js  App.vue
├── api/
│   ├── request.js
│   ├── admin.js         # 后台专用接口
│   └── ... (复用前台的api模块)
├── router/index.js
├── views/
│   ├── Login.vue
│   ├── Dashboard.vue
│   ├── RouteManage.vue
│   ├── CategoryManage.vue
│   ├── OrderManage.vue
│   ├── UserManage.vue
│   ├── ArticleManage.vue
│   └── BannerManage.vue
├── components/
│   └── AdminLayout.vue
└── assets/
    └── style.css
```

---

## 第一阶段：后端基础搭建

### Task 1: 创建 SpringBoot 项目骨架

**Files:**
- Create: `tourism-backend/pom.xml`
- Create: `tourism-backend/src/main/java/com/tourism/TourismApplication.java`
- Create: `tourism-backend/src/main/resources/application.yml`

**Produces:** 可启动的空 SpringBoot 项目

- [ ] **Step 1: 创建 pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>2.7.18</version>
    </parent>
    <groupId>com.tourism</groupId>
    <artifactId>tourism-backend</artifactId>
    <version>1.0.0</version>

    <properties>
        <java.version>8</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-boot-starter</artifactId>
            <version>3.5.5</version>
        </dependency>
        <dependency>
            <groupId>mysql</groupId>
            <artifactId>mysql-connector-java</artifactId>
            <version>8.0.33</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt</artifactId>
            <version>0.9.1</version>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: 创建启动类**

`TourismApplication.java`:
```java
package com.tourism;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.tourism.mapper")
public class TourismApplication {
    public static void main(String[] args) {
        SpringApplication.run(TourismApplication.class, args);
    }
}
```

- [ ] **Step 3: 创建 application.yml**

```yaml
server:
  port: 8088

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/tourism_db?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf-8
    username: root
    password: 123456
    driver-class-name: com.mysql.cj.jdbc.Driver
  servlet:
    multipart:
      max-file-size: 10MB

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl

upload:
  path: ./uploads
```

- [ ] **Step 4: 验证项目能启动**

```bash
cd D:/AI项目/旅游管理系统/tourism-backend
mvn spring-boot:run
```

---

### Task 2: SQL 建表脚本 + 测试数据

**Files:**
- Create: `tourism-backend/src/main/resources/db/tourism_db.sql`

**Produces:** 可导入 MySQL 的完整建库建表脚本

- [ ] **Step 1: 编写完整 SQL 脚本**

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS tourism_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tourism_db;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL,
  `password` VARCHAR(100) NOT NULL,
  `nickname` VARCHAR(50) DEFAULT '',
  `phone` VARCHAR(20) DEFAULT '',
  `email` VARCHAR(100) DEFAULT '',
  `avatar` VARCHAR(255) DEFAULT '',
  `role` VARCHAR(20) DEFAULT 'user',
  `status` INT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 线路分类表
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `description` VARCHAR(255) DEFAULT '',
  `sort` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 旅游线路表
DROP TABLE IF EXISTS `tour_route`;
CREATE TABLE `tour_route` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(100) NOT NULL,
  `cover_image` VARCHAR(255) DEFAULT '',
  `category_id` BIGINT DEFAULT NULL,
  `price` DECIMAL(10,2) DEFAULT 0,
  `original_price` DECIMAL(10,2) DEFAULT 0,
  `days` INT DEFAULT 1,
  `destination` VARCHAR(100) DEFAULT '',
  `description` TEXT,
  `schedule` TEXT,
  `notice` TEXT,
  `images` TEXT,
  `tags` VARCHAR(255) DEFAULT '',
  `sales` INT DEFAULT 0,
  `status` INT DEFAULT 1,
  `is_hot` INT DEFAULT 0,
  `is_recommend` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单表
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_no` VARCHAR(32) NOT NULL,
  `user_id` BIGINT NOT NULL,
  `route_id` BIGINT NOT NULL,
  `route_title` VARCHAR(100) DEFAULT '',
  `travel_date` DATE DEFAULT NULL,
  `people_count` INT DEFAULT 1,
  `total_price` DECIMAL(10,2) DEFAULT 0,
  `contact_name` VARCHAR(50) DEFAULT '',
  `contact_phone` VARCHAR(20) DEFAULT '',
  `status` VARCHAR(20) DEFAULT 'pending',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 收藏表
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL,
  `route_id` BIGINT NOT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_route` (`user_id`, `route_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 资讯公告表
DROP TABLE IF EXISTS `article`;
CREATE TABLE `article` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(100) NOT NULL,
  `cover_image` VARCHAR(255) DEFAULT '',
  `summary` VARCHAR(500) DEFAULT '',
  `content` LONGTEXT,
  `type` VARCHAR(20) DEFAULT 'news',
  `status` INT DEFAULT 1,
  `view_count` INT DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 轮播图表
DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(100) DEFAULT '',
  `image_url` VARCHAR(255) DEFAULT '',
  `link_url` VARCHAR(255) DEFAULT '',
  `sort` INT DEFAULT 0,
  `status` INT DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入管理员
INSERT INTO `user` (`username`, `password`, `nickname`, `role`) VALUES
('admin', MD5('admin123'), '系统管理员', 'admin');

-- 插入分类
INSERT INTO `category` (`name`, `description`, `sort`) VALUES
('国内游', '国内热门旅游线路', 1),
('出境游', '海外精品旅游线路', 2),
('周边游', '周边短途休闲旅游', 3),
('定制游', '个性化定制旅游', 4);

-- 插入线路
INSERT INTO `tour_route` (`title`, `cover_image`, `category_id`, `price`, `original_price`, `days`, `destination`, `description`, `schedule`, `notice`, `images`, `tags`, `sales`, `status`, `is_hot`, `is_recommend`) VALUES
('桂林山水甲天下4日游', 'https://images.unsplash.com/photo-1537531383496-f4749b88b230?w=800', 1, 1899.00, 2399.00, 4, '桂林', '桂林山水甲天下，乘船游览漓江，感受阳朔西街风情', '第一天：抵达桂林，游览象鼻山\n第二天：乘船游漓江至阳朔\n第三天：阳朔骑行，银子岩\n第四天：龙脊梯田，返程', '请携带身份证，注意防晒', '["https://images.unsplash.com/photo-1537531383496-f4749b88b230?w=800","https://images.unsplash.com/photo-1529921879218-f99546d2a38e?w=800"]', '热门,推荐', 328, 1, 1, 1),
('三亚浪漫海岛5日游', 'https://images.unsplash.com/photo-1540202404-a2f29016b523?w=800', 1, 2999.00, 3599.00, 5, '三亚', '阳光沙滩海浪，享受热带海岛度假时光', '第一天：抵达三亚，自由活动\n第二天：蜈支洲岛一日游\n第三天：南山寺+天涯海角\n第四天：亚龙湾潜水\n第五天：免税店购物，返程', '注意防晒，自备泳衣', '["https://images.unsplash.com/photo-1540202404-a2f29016b523?w=800","https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800"]', '热门,海岛', 456, 1, 1, 1),
('云南丽江大理6日游', 'https://images.unsplash.com/photo-1528164344705-47542687000d?w=800', 1, 3299.00, 3999.00, 6, '云南', '丽江古城、大理洱海、玉龙雪山', '详细行程见正文', '高原地区注意防寒', '["https://images.unsplash.com/photo-1528164344705-47542687000d?w=800","https://images.unsplash.com/photo-1559827266-dfddfae44e28?w=800"]', '热门,推荐', 287, 1, 1, 0),
('泰国曼谷芭提雅7日游', 'https://images.unsplash.com/photo-1506665531195-3566af2b4dfa?w=800', 2, 4599.00, 5599.00, 7, '泰国', '大皇宫、芭提雅海滩、人妖秀', '详细行程见正文', '需要护照，提前办理签证', '["https://images.unsplash.com/photo-1506665531195-3566af2b4dfa?w=800","https://images.unsplash.com/photo-1552465011-b4e21bf6e79a?w=800"]', '出境,海岛', 198, 1, 1, 0),
('日本东京大阪6日游', 'https://images.unsplash.com/photo-1540959733332-eab4deabeeaf?w=800', 2, 6999.00, 7999.00, 6, '日本', '东京迪士尼、富士山、大阪心斋桥', '详细行程见正文', '需要护照，提前办理签证', '["https://images.unsplash.com/photo-1540959733332-eab4deabeeaf?w=800","https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?w=800"]', '出境,购物', 156, 1, 0, 0),
('杭州西湖乌镇3日游', 'https://images.unsplash.com/photo-1599571234909-29ed5d1321d6?w=800', 3, 899.00, 1299.00, 3, '杭州', '西湖泛舟、灵隐寺、乌镇水乡', '详细行程见正文', '周末出行，注意高峰', '["https://images.unsplash.com/photo-1599571234909-29ed5d1321d6?w=800","https://images.unsplash.com/photo-1580587771525-78b9dba3b914?w=800"]', '周边,短途', 521, 1, 0, 1),
('张家界森林公园4日游', 'https://images.unsplash.com/photo-1529921879218-f99546d2a38e?w=800', 1, 2199.00, 2699.00, 4, '张家界', '张家界国家森林公园、天门山、玻璃栈道', '详细行程见正文', '山区温差大，带外套', '["https://images.unsplash.com/photo-1529921879218-f99546d2a38e?w=800","https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800"]', '热门', 234, 1, 1, 0),
('西藏拉萨林芝8日游', 'https://images.unsplash.com/photo-1516026672322-bc52d61a55d5?w=800', 1, 5999.00, 6999.00, 8, '西藏', '布达拉宫、大昭寺、纳木错、林芝桃花', '详细行程见正文', '高原反应需注意，提前服用红景天', '["https://images.unsplash.com/photo-1516026672322-bc52d61a55d5?w=800","https://images.unsplash.com/photo-1559827266-dfddfae44e28?w=800"]', '推荐,深度', 89, 1, 0, 0);

-- 插入资讯
INSERT INTO `article` (`title`, `cover_image`, `summary`, `content`, `type`, `status`, `view_count`) VALUES
('2024年国庆旅游出行提示', 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800', '国庆假期旅游安全与文明出行提示', '详细正文内容...', 'notice', 1, 1024),
('云南旅游最全攻略', 'https://images.unsplash.com/photo-1528164344705-47542687000d?w=800', '云南旅游必去景点与美食推荐', '详细正文内容...', 'strategy', 1, 856),
('冬季出游注意事项', 'https://images.unsplash.com/photo-1476514525535-07fb3b4ae5f1?w=800', '冬季旅游安全与保暖建议', '详细正文内容...', 'news', 1, 532);

-- 插入轮播图
INSERT INTO `banner` (`title`, `image_url`, `link_url`, `sort`, `status`) VALUES
('桂林山水', 'https://images.unsplash.com/photo-1537531383496-f4749b88b230?w=1200', '/tour', 1, 1),
('三亚海岛', 'https://images.unsplash.com/photo-1540202404-a2f29016b523?w=1200', '/tour', 2, 1),
('云南风光', 'https://images.unsplash.com/photo-1528164344705-47542687000d?w=1200', '/tour', 3, 1);
```

- [ ] **Step 2: 导入数据库**

```bash
mysql -u root -p123456 < "D:/AI项目/旅游管理系统/tourism-backend/src/main/resources/db/tourism_db.sql"
```

---

### Task 3: 公共类 — Result + 异常处理 + CORS + MyBatis-Plus 配置

**Files:**
- Create: `src/main/java/com/tourism/common/Result.java`
- Create: `src/main/java/com/tourism/common/GlobalExceptionHandler.java`
- Create: `src/main/java/com/tourism/config/CorsConfig.java`
- Create: `src/main/java/com/tourism/config/MyBatisPlusConfig.java`

**Produces:** 统一返回封装、全局异常拦截、跨域支持、分页插件生效

- [ ] **Step 1: Result.java**

```java
package com.tourism.common;

public class Result<T> {
    private int code;
    private String message;
    private T data;

    public static <T> Result<T> ok() {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = "success";
        return r;
    }

    public static <T> Result<T> ok(T data) {
        Result<T> r = ok();
        r.data = data;
        return r;
    }

    public static <T> Result<T> error(int code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        return r;
    }

    public static <T> Result<T> error(String message) {
        return error(500, message);
    }

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
}
```

- [ ] **Step 2: GlobalExceptionHandler.java**

```java
package com.tourism.common;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<?> handleValidation(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldError().getDefaultMessage();
        return Result.error(400, msg);
    }

    @ExceptionHandler(RuntimeException.class)
    public Result<?> handleRuntime(RuntimeException e) {
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        return Result.error("服务器内部错误");
    }
}
```

- [ ] **Step 3: CorsConfig.java**

```java
package com.tourism.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOriginPattern("*");
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
```

- [ ] **Step 4: MyBatisPlusConfig.java**

```java
package com.tourism.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MyBatisPlusConfig {
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
```

---

### Task 4: JWT 工具类 + 拦截器

**Files:**
- Create: `src/main/java/com/tourism/util/JwtUtil.java`
- Create: `src/main/java/com/tourism/config/JwtInterceptor.java`
- Modify: `src/main/java/com/tourism/config/MyBatisPlusConfig.java` — 需要改为 WebMvcConfigurer 注册拦截器

**Produces:** JWT 生成/解析 + 请求拦截校验

- [ ] **Step 1: JwtUtil.java**

```java
package com.tourism.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.util.Date;

public class JwtUtil {
    private static final String SECRET = "tourism-system-secret-key-2024";
    private static final long EXPIRE = 7 * 24 * 60 * 60 * 1000; // 7天

    public static String generate(Long userId, String username, String role) {
        return Jwts.builder()
                .claim("userId", userId)
                .claim("username", username)
                .claim("role", role)
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRE))
                .signWith(SignatureAlgorithm.HS256, SECRET)
                .compact();
    }

    public static Claims parse(String token) {
        return Jwts.parser().setSigningKey(SECRET).parseClaimsJws(token).getBody();
    }

    public static Long getUserId(String token) {
        return parse(token).get("userId", Long.class);
    }

    public static String getRole(String token) {
        return parse(token).get("role", String.class);
    }
}
```

- [ ] **Step 2: JwtInterceptor.java**

```java
package com.tourism.config;

import com.tourism.util.JwtUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equals(request.getMethod())) return true;

        String path = request.getRequestURI();

        // 公开GET接口放行
        if (path.startsWith("/api/auth/")) return true;
        if ("GET".equals(request.getMethod())) {
            if (path.startsWith("/api/route/") || path.startsWith("/api/category/")
                    || path.startsWith("/api/article/") || path.startsWith("/api/banner/")) {
                return true;
            }
        }

        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            throw new RuntimeException("未登录，请先登录");
        }
        token = token.substring(7);

        try {
            JwtUtil.parse(token);
            // 后台接口需管理员角色
            if (path.startsWith("/api/dashboard") || isAdminPath(path)) {
                String role = JwtUtil.getRole(token);
                if (!"admin".equals(role)) {
                    throw new RuntimeException("无管理员权限");
                }
            }
            // 将userId存入request供Controller使用
            request.setAttribute("userId", JwtUtil.getUserId(token));
            return true;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("token无效或已过期");
        }
    }

    private boolean isAdminPath(String path) {
        // 需要管理员权限的 POST/PUT/DELETE 操作
        return (path.contains("/route") || path.contains("/category")
                || path.contains("/article") || path.contains("/banner"))
                && ("POST".equalsIgnoreCase("") || path.contains("/status"));
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        request.removeAttribute("userId");
    }
}
```

- [ ] **Step 3: 注册拦截器 — 新建 WebConfig.java**

```java
package com.tourism.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:./uploads/");
    }
}
```

---

## 第二阶段：实体 + Mapper + Service + Controller

### Task 5: 实体类（7个）

**Files:**
- Create: `src/main/java/com/tourism/entity/User.java`
- Create: `src/main/java/com/tourism/entity/Category.java`
- Create: `src/main/java/com/tourism/entity/TourRoute.java`
- Create: `src/main/java/com/tourism/entity/Order.java`
- Create: `src/main/java/com/tourism/entity/Favorite.java`
- Create: `src/main/java/com/tourism/entity/Article.java`
- Create: `src/main/java/com/tourism/entity/Banner.java`

**Produces:** 全部实体类，对应7张数据库表

- [ ] **Step 1: User.java**

```java
package com.tourism.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String phone;
    private String email;
    private String avatar;
    private String role;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
```

- [ ] **Step 2: Category.java**

```java
package com.tourism.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("category")
public class Category {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String description;
    private Integer sort;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
```

- [ ] **Step 3: TourRoute.java**

```java
package com.tourism.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("tour_route")
public class TourRoute {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String coverImage;
    private Long categoryId;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer days;
    private String destination;
    private String description;
    private String schedule;
    private String notice;
    private String images;
    private String tags;
    private Integer sales;
    private Integer status;
    private Integer isHot;
    private Integer isRecommend;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
```

- [ ] **Step 4: Order.java**

```java
package com.tourism.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("`order`")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long routeId;
    private String routeTitle;
    private LocalDate travelDate;
    private Integer peopleCount;
    private BigDecimal totalPrice;
    private String contactName;
    private String contactPhone;
    private String status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
```

- [ ] **Step 5: Favorite.java**

```java
package com.tourism.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("favorite")
public class Favorite {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long routeId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
```

- [ ] **Step 6: Article.java**

```java
package com.tourism.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("article")
public class Article {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String coverImage;
    private String summary;
    private String content;
    private String type;
    private Integer status;
    private Integer viewCount;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
```

- [ ] **Step 7: Banner.java**

```java
package com.tourism.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("banner")
public class Banner {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String imageUrl;
    private String linkUrl;
    private Integer sort;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
```

---

### Task 6: Mapper 接口（7个）

**Files:**
- Create: `src/main/java/com/tourism/mapper/UserMapper.java`
- Create: `src/main/java/com/tourism/mapper/CategoryMapper.java`
- Create: `src/main/java/com/tourism/mapper/TourRouteMapper.java`
- Create: `src/main/java/com/tourism/mapper/OrderMapper.java`
- Create: `src/main/java/com/tourism/mapper/FavoriteMapper.java`
- Create: `src/main/java/com/tourism/mapper/ArticleMapper.java`
- Create: `src/main/java/com/tourism/mapper/BannerMapper.java`

**Produces:** MyBatis-Plus BaseMapper，提供基础 CRUD 能力

- [ ] **Step 1: UserMapper.java**

```java
package com.tourism.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tourism.entity.User;

public interface UserMapper extends BaseMapper<User> {
}
```

其余6个 Mapper 模式相同，省略重复代码。每个均继承 `BaseMapper<对应Entity>`。

---

### Task 7: DTO 类

**Files:**
- Create: `src/main/java/com/tourism/dto/LoginDTO.java`
- Create: `src/main/java/com/tourism/dto/RegisterDTO.java`
- Create: `src/main/java/com/tourism/dto/PasswordDTO.java`
- Create: `src/main/java/com/tourism/dto/RouteQueryDTO.java`
- Create: `src/main/java/com/tourism/dto/OrderCreateDTO.java`

**Produces:** 请求参数校验对象

- [ ] **Step 1: LoginDTO.java**

```java
package com.tourism.dto;

import javax.validation.constraints.NotBlank;

public class LoginDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotBlank(message = "密码不能为空")
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
```

- [ ] **Step 2: RegisterDTO.java**

```java
package com.tourism.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class RegisterDTO {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度3-20位")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度6-20位")
    private String password;

    private String nickname;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
}
```

- [ ] **Step 3: PasswordDTO.java**

```java
package com.tourism.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class PasswordDTO {
    @NotBlank(message = "原密码不能为空")
    private String oldPassword;
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度6-20位")
    private String newPassword;

    public String getOldPassword() { return oldPassword; }
    public void setOldPassword(String oldPassword) { this.oldPassword = oldPassword; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
}
```

- [ ] **Step 4: OrderCreateDTO.java**

```java
package com.tourism.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class OrderCreateDTO {
    @NotNull(message = "线路ID不能为空")
    private Long routeId;
    @NotBlank(message = "出行日期不能为空")
    private String travelDate;
    @Min(value = 1, message = "出行人数至少1人")
    private Integer peopleCount;
    @NotBlank(message = "联系人不能为空")
    private String contactName;
    @NotBlank(message = "联系电话不能为空")
    private String contactPhone;

    public Long getRouteId() { return routeId; }
    public void setRouteId(Long routeId) { this.routeId = routeId; }
    public String getTravelDate() { return travelDate; }
    public void setTravelDate(String travelDate) { this.travelDate = travelDate; }
    public Integer getPeopleCount() { return peopleCount; }
    public void setPeopleCount(Integer peopleCount) { this.peopleCount = peopleCount; }
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
}
```

---

### Task 8: Auth 模块（登录/注册）

**Files:**
- Create: `src/main/java/com/tourism/service/UserService.java`
- Create: `src/main/java/com/tourism/service/impl/UserServiceImpl.java`
- Create: `src/main/java/com/tourism/controller/AuthController.java`

**Produces:** 用户注册、登录接口，返回 JWT token

- [ ] **Step 1: UserService.java**

```java
package com.tourism.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tourism.entity.User;

public interface UserService extends IService<User> {
    String login(String username, String password);
    void register(String username, String password, String nickname);
    void updatePassword(Long userId, String oldPassword, String newPassword);
}
```

- [ ] **Step 2: UserServiceImpl.java**

```java
package com.tourism.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tourism.entity.User;
import com.tourism.mapper.UserMapper;
import com.tourism.service.UserService;
import com.tourism.util.JwtUtil;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public String login(String username, String password) {
        String md5Pwd = DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
        User user = getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getPassword, md5Pwd));
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        return JwtUtil.generate(user.getId(), user.getUsername(), user.getRole());
    }

    @Override
    public void register(String username, String password, String nickname) {
        long count = count(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8)));
        user.setNickname(nickname != null ? nickname : username);
        user.setRole("user");
        save(user);
    }

    @Override
    public void updatePassword(Long userId, String oldPassword, String newPassword) {
        String oldMd5 = DigestUtils.md5DigestAsHex(oldPassword.getBytes(StandardCharsets.UTF_8));
        User user = getById(userId);
        if (!user.getPassword().equals(oldMd5)) {
            throw new RuntimeException("原密码错误");
        }
        user.setPassword(DigestUtils.md5DigestAsHex(newPassword.getBytes(StandardCharsets.UTF_8)));
        updateById(user);
    }
}
```

- [ ] **Step 3: AuthController.java**

```java
package com.tourism.controller;

import com.tourism.common.Result;
import com.tourism.dto.LoginDTO;
import com.tourism.dto.RegisterDTO;
import com.tourism.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<Map<String, String>> login(@Valid @RequestBody LoginDTO dto) {
        String token = userService.login(dto.getUsername(), dto.getPassword());
        Map<String, String> map = new HashMap<>();
        map.put("token", token);
        return Result.ok(map);
    }

    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto.getUsername(), dto.getPassword(), dto.getNickname());
        return Result.ok();
    }
}
```

---

### Task 9: User 控制器

**Files:**
- Create: `src/main/java/com/tourism/controller/UserController.java`

**Produces:** 获取/修改用户信息、修改密码

- [ ] **Step 1: UserController.java**

```java
package com.tourism.controller;

import com.tourism.common.Result;
import com.tourism.dto.PasswordDTO;
import com.tourism.entity.User;
import com.tourism.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/info")
    public Result<User> info(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getById(userId);
        user.setPassword(null);
        return Result.ok(user);
    }

    @PutMapping("/info")
    public Result<?> updateInfo(@RequestBody User form, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = new User();
        user.setId(userId);
        user.setNickname(form.getNickname());
        user.setPhone(form.getPhone());
        user.setEmail(form.getEmail());
        user.setAvatar(form.getAvatar());
        userService.updateById(user);
        return Result.ok();
    }

    @PutMapping("/password")
    public Result<?> updatePassword(@Valid @RequestBody PasswordDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updatePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        return Result.ok();
    }
}
```

---

### Task 10: Category 分类管理模块

**Files:**
- Create: `src/main/java/com/tourism/service/CategoryService.java` + impl
- Create: `src/main/java/com/tourism/controller/CategoryController.java`
- Create: `src/main/java/com/tourism/mapper/CategoryMapper.java`

**Produces:** 分类 CRUD 接口

- [ ] **Step 1: CategoryService.java**

```java
package com.tourism.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tourism.entity.Category;

public interface CategoryService extends IService<Category> {
}
```

- [ ] **Step 2: CategoryServiceImpl.java**

```java
package com.tourism.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tourism.entity.Category;
import com.tourism.mapper.CategoryMapper;
import com.tourism.service.CategoryService;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
}
```

- [ ] **Step 3: CategoryController.java**

```java
package com.tourism.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tourism.common.Result;
import com.tourism.entity.Category;
import com.tourism.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/list")
    public Result<List<Category>> list() {
        List<Category> list = categoryService.list(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort));
        return Result.ok(list);
    }

    @GetMapping("/page")
    public Result<Page<Category>> page(@RequestParam(defaultValue = "1") int pageNum,
                                        @RequestParam(defaultValue = "10") int pageSize) {
        Page<Category> page = categoryService.page(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort));
        return Result.ok(page);
    }

    @PostMapping
    public Result<?> add(@RequestBody Category category) {
        categoryService.save(category);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody Category category) {
        categoryService.updateById(category);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        categoryService.removeById(id);
        return Result.ok();
    }
}
```

---

### Task 11: TourRoute 线路管理模块

**Files:**
- Create: `src/main/java/com/tourism/service/TourRouteService.java` + impl
- Create: `src/main/java/com/tourism/controller/TourRouteController.java`

**Produces:** 前台线路搜索/详情，后台增删改/上下架

- [ ] **Step 1: TourRouteService.java**

```java
package com.tourism.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.tourism.entity.TourRoute;

public interface TourRouteService extends IService<TourRoute> {
    Page<TourRoute> frontPage(int pageNum, int pageSize, Long categoryId, Double minPrice,
                               Double maxPrice, Integer days, String keyword, String sort);
}
```

- [ ] **Step 2: TourRouteServiceImpl.java**

```java
package com.tourism.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tourism.entity.TourRoute;
import com.tourism.mapper.TourRouteMapper;
import com.tourism.service.TourRouteService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TourRouteServiceImpl extends ServiceImpl<TourRouteMapper, TourRoute> implements TourRouteService {

    @Override
    public Page<TourRoute> frontPage(int pageNum, int pageSize, Long categoryId, Double minPrice,
                                      Double maxPrice, Integer days, String keyword, String sort) {
        LambdaQueryWrapper<TourRoute> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TourRoute::getStatus, 1);

        if (categoryId != null) wrapper.eq(TourRoute::getCategoryId, categoryId);
        if (minPrice != null) wrapper.ge(TourRoute::getPrice, minPrice);
        if (maxPrice != null) wrapper.le(TourRoute::getPrice, maxPrice);
        if (days != null) wrapper.eq(TourRoute::getDays, days);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(TourRoute::getTitle, keyword)
                    .or().like(TourRoute::getDestination, keyword));
        }

        if ("price_asc".equals(sort)) wrapper.orderByAsc(TourRoute::getPrice);
        else if ("price_desc".equals(sort)) wrapper.orderByDesc(TourRoute::getPrice);
        else if ("sales".equals(sort)) wrapper.orderByDesc(TourRoute::getSales);
        else wrapper.orderByDesc(TourRoute::getCreateTime);

        return page(new Page<>(pageNum, pageSize), wrapper);
    }
}
```

- [ ] **Step 3: TourRouteController.java**

```java
package com.tourism.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tourism.common.Result;
import com.tourism.entity.TourRoute;
import com.tourism.service.TourRouteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/route")
public class TourRouteController {

    @Autowired
    private TourRouteService tourRouteService;

    @GetMapping("/page")
    public Result<Page<TourRoute>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Integer days,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sort) {
        return Result.ok(tourRouteService.frontPage(pageNum, pageSize, categoryId, minPrice, maxPrice, days, keyword, sort));
    }

    @GetMapping("/detail/{id}")
    public Result<TourRoute> detail(@PathVariable Long id) {
        return Result.ok(tourRouteService.getById(id));
    }

    @PostMapping
    public Result<?> add(@RequestBody TourRoute route) {
        tourRouteService.save(route);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody TourRoute route) {
        tourRouteService.updateById(route);
        return Result.ok();
    }

    @PutMapping("/status/{id}")
    public Result<?> status(@PathVariable Long id) {
        TourRoute route = tourRouteService.getById(id);
        route.setStatus(route.getStatus() == 1 ? 0 : 1);
        tourRouteService.updateById(route);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        tourRouteService.removeById(id);
        return Result.ok();
    }
}
```

---

### Task 12: Favorite 收藏模块

**Files:**
- Create: `src/main/java/com/tourism/service/FavoriteService.java` + impl
- Create: `src/main/java/com/tourism/controller/FavoriteController.java`

**Produces:** 收藏/取消/列表/检查接口

- [ ] **Step 1: FavoriteService.java + FavoriteServiceImpl.java**

```java
package com.tourism.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tourism.entity.Favorite;
import java.util.List;

public interface FavoriteService extends IService<Favorite> {
    void favorite(Long userId, Long routeId);
    void unfavorite(Long userId, Long routeId);
    List<Favorite> myFavorites(Long userId);
    boolean isFavorited(Long userId, Long routeId);
}
```

```java
package com.tourism.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tourism.entity.Favorite;
import com.tourism.mapper.FavoriteMapper;
import com.tourism.service.FavoriteService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    public void favorite(Long userId, Long routeId) {
        if (isFavorited(userId, routeId)) return;
        Favorite f = new Favorite();
        f.setUserId(userId);
        f.setRouteId(routeId);
        save(f);
    }

    public void unfavorite(Long userId, Long routeId) {
        remove(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).eq(Favorite::getRouteId, routeId));
    }

    public List<Favorite> myFavorites(Long userId) {
        return list(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).orderByDesc(Favorite::getCreateTime));
    }

    public boolean isFavorited(Long userId, Long routeId) {
        return count(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).eq(Favorite::getRouteId, routeId)) > 0;
    }
}
```

- [ ] **Step 2: FavoriteController.java**

```java
package com.tourism.controller;

import com.tourism.common.Result;
import com.tourism.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @PostMapping("/{routeId}")
    public Result<?> favorite(@PathVariable Long routeId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.favorite(userId, routeId);
        return Result.ok();
    }

    @DeleteMapping("/{routeId}")
    public Result<?> unfavorite(@PathVariable Long routeId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.unfavorite(userId, routeId);
        return Result.ok();
    }

    @GetMapping("/list")
    public Result<?> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.ok(favoriteService.myFavorites(userId));
    }

    @GetMapping("/check/{routeId}")
    public Result<Boolean> check(@PathVariable Long routeId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.ok(favoriteService.isFavorited(userId, routeId));
    }
}
```

---

### Task 13: Order 订单模块

**Files:**
- Create: `src/main/java/com/tourism/service/OrderService.java` + impl
- Create: `src/main/java/com/tourism/controller/OrderController.java`

**Produces:** 创建订单、前台订单列表、后台订单管理、取消/状态变更

- [ ] **Step 1: OrderService.java**

```java
package com.tourism.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tourism.entity.Order;
import java.util.Map;

public interface OrderService extends IService<Order> {
    String create(Long userId, Long routeId, String travelDate, Integer peopleCount,
                  String contactName, String contactPhone);
    void cancel(Long orderId, Long userId);
    void updateStatus(Long orderId, String status);
}
```

- [ ] **Step 2: OrderServiceImpl.java**

```java
package com.tourism.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tourism.entity.Order;
import com.tourism.entity.TourRoute;
import com.tourism.mapper.OrderMapper;
import com.tourism.service.OrderService;
import com.tourism.service.TourRouteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private TourRouteService tourRouteService;

    @Override
    public String create(Long userId, Long routeId, String travelDate, Integer peopleCount,
                          String contactName, String contactPhone) {
        TourRoute route = tourRouteService.getById(routeId);
        if (route == null || route.getStatus() == 0) {
            throw new RuntimeException("线路不存在或已下架");
        }

        String orderNo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", (int)(Math.random() * 10000));

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setRouteId(routeId);
        order.setRouteTitle(route.getTitle());
        order.setTravelDate(LocalDate.parse(travelDate));
        order.setPeopleCount(peopleCount);
        order.setTotalPrice(route.getPrice().multiply(new BigDecimal(peopleCount)));
        order.setContactName(contactName);
        order.setContactPhone(contactPhone);
        order.setStatus("pending");
        save(order);

        // 更新销量
        route.setSales(route.getSales() + 1);
        tourRouteService.updateById(route);

        return orderNo;
    }

    @Override
    public void cancel(Long orderId, Long userId) {
        Order order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在");
        }
        if (!"pending".equals(order.getStatus())) {
            throw new RuntimeException("只能取消待支付订单");
        }
        order.setStatus("cancelled");
        updateById(order);
    }

    @Override
    public void updateStatus(Long orderId, String status) {
        Order order = getById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        order.setStatus(status);
        updateById(order);
    }
}
```

- [ ] **Step 3: OrderController.java**

```java
package com.tourism.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tourism.common.Result;
import com.tourism.dto.OrderCreateDTO;
import com.tourism.entity.Order;
import com.tourism.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public Result<Map<String, String>> create(@Valid @RequestBody OrderCreateDTO dto,
                                               HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String orderNo = orderService.create(userId, dto.getRouteId(), dto.getTravelDate(),
                dto.getPeopleCount(), dto.getContactName(), dto.getContactPhone());
        return Result.ok(Map.of("orderNo", orderNo));
    }

    @GetMapping("/page")
    public Result<Page<Order>> page(@RequestParam(defaultValue = "1") int pageNum,
                                     @RequestParam(defaultValue = "10") int pageSize,
                                     @RequestParam(required = false) String status,
                                     HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(status != null && !status.isEmpty(), Order::getStatus, status)
                .orderByDesc(Order::getCreateTime);
        return Result.ok(orderService.page(new Page<>(pageNum, pageSize), wrapper));
    }

    @GetMapping("/all")
    public Result<Page<Order>> all(@RequestParam(defaultValue = "1") int pageNum,
                                    @RequestParam(defaultValue = "10") int pageSize,
                                    @RequestParam(required = false) String orderNo,
                                    @RequestParam(required = false) String status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .like(orderNo != null, Order::getOrderNo, orderNo)
                .eq(status != null && !status.isEmpty(), Order::getStatus, status)
                .orderByDesc(Order::getCreateTime);
        return Result.ok(orderService.page(new Page<>(pageNum, pageSize), wrapper));
    }

    @GetMapping("/detail/{id}")
    public Result<Order> detail(@PathVariable Long id) {
        return Result.ok(orderService.getById(id));
    }

    @PutMapping("/cancel/{id}")
    public Result<?> cancel(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.cancel(id, userId);
        return Result.ok();
    }

    @PutMapping("/status")
    public Result<?> status(@RequestBody Map<String, Object> body) {
        Long orderId = Long.valueOf(body.get("orderId").toString());
        String status = body.get("status").toString();
        orderService.updateStatus(orderId, status);
        return Result.ok();
    }
}
```

---

### Task 14: Article 资讯模块

**Files:**
- Create: `src/main/java/com/tourism/service/ArticleService.java` + impl
- Create: `src/main/java/com/tourism/controller/ArticleController.java`

**Produces:** 资讯CRUD（前台只读，后台读写）

- [ ] **Step 1: ArticleController.java**

```java
package com.tourism.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tourism.common.Result;
import com.tourism.entity.Article;
import com.tourism.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/article")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @GetMapping("/page")
    public Result<Page<Article>> page(@RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize,
                                       @RequestParam(required = false) String type) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, 1)
                .eq(type != null, Article::getType, type)
                .orderByDesc(Article::getCreateTime);
        return Result.ok(articleService.page(new Page<>(pageNum, pageSize), wrapper));
    }

    @GetMapping("/detail/{id}")
    public Result<Article> detail(@PathVariable Long id) {
        Article article = articleService.getById(id);
        article.setViewCount(article.getViewCount() + 1);
        articleService.updateById(article);
        return Result.ok(article);
    }

    @PostMapping
    public Result<?> add(@RequestBody Article article) {
        articleService.save(article);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody Article article) {
        articleService.updateById(article);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        articleService.removeById(id);
        return Result.ok();
    }
}
```

附: ArticleService.java 及 Impl（简单继承 IService/ServiceImpl，省略）

---

### Task 15: Banner 轮播图 + Dashboard 仪表盘 + Upload 上传

**Files:**
- Create: `src/main/java/com/tourism/controller/BannerController.java`
- Create: `src/main/java/com/tourism/controller/DashboardController.java`
- Create: `src/main/java/com/tourism/controller/UploadController.java`
- Create: 对应 Service 接口和实现类

**Produces:** 轮播图CRUD、后台数据统计、文件上传

- [ ] **Step 1: BannerController.java**

```java
package com.tourism.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tourism.common.Result;
import com.tourism.entity.Banner;
import com.tourism.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/banner")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    @GetMapping("/list")
    public Result<List<Banner>> list() {
        return Result.ok(bannerService.list(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1).orderByAsc(Banner::getSort)));
    }

    @GetMapping("/page")
    public Result<Page<Banner>> page(@RequestParam(defaultValue = "1") int pageNum,
                                      @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(bannerService.page(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Banner>().orderByAsc(Banner::getSort)));
    }

    @PostMapping
    public Result<?> add(@RequestBody Banner banner) { bannerService.save(banner); return Result.ok(); }

    @PutMapping
    public Result<?> update(@RequestBody Banner banner) { bannerService.updateById(banner); return Result.ok(); }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) { bannerService.removeById(id); return Result.ok(); }
}
```

- [ ] **Step 2: DashboardController.java**

```java
package com.tourism.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tourism.common.Result;
import com.tourism.entity.Order;
import com.tourism.entity.TourRoute;
import com.tourism.service.OrderService;
import com.tourism.service.TourRouteService;
import com.tourism.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired private UserService userService;
    @Autowired private TourRouteService tourRouteService;
    @Autowired private OrderService orderService;

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> map = new HashMap<>();
        map.put("userCount", userService.count());
        map.put("routeCount", tourRouteService.count());
        map.put("orderCount", orderService.count());

        List<Order> orders = orderService.list(new LambdaQueryWrapper<Order>().eq(Order::getStatus, "paid"));
        BigDecimal total = orders.stream().map(Order::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
        map.put("totalAmount", total);
        return Result.ok(map);
    }

    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> trend() {
        // 近30天每日订单数
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(29);
        List<Order> orders = orderService.list(new LambdaQueryWrapper<Order>()
                .ge(Order::getCreateTime, start).le(Order::getCreateTime, end.plusDays(1)));

        Map<LocalDate, Long> dayCount = orders.stream()
                .collect(Collectors.groupingBy(o -> o.getCreateTime().toLocalDate(), Collectors.counting()));

        List<Map<String, Object>> result = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            Map<String, Object> item = new HashMap<>();
            item.put("date", d.toString());
            item.put("count", dayCount.getOrDefault(d, 0L));
            result.add(item);
        }
        return Result.ok(result);
    }

    @GetMapping("/hot-routes")
    public Result<List<TourRoute>> hotRoutes() {
        return Result.ok(tourRouteService.list(new LambdaQueryWrapper<TourRoute>()
                .eq(TourRoute::getStatus, 1).orderByDesc(TourRoute::getSales).last("LIMIT 10")));
    }
}
```

- [ ] **Step 3: UploadController.java**

```java
package com.tourism.controller;

import com.tourism.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${upload.path:./uploads}")
    private String uploadPath;

    @PostMapping
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) throws IOException {
        File dir = new File(uploadPath);
        if (!dir.exists()) dir.mkdirs();

        String originalName = file.getOriginalFilename();
        String ext = originalName.substring(originalName.lastIndexOf("."));
        String newName = UUID.randomUUID().toString() + ext;

        file.transferTo(new File(dir, newName));
        Map<String, String> map = new HashMap<>();
        map.put("url", "/uploads/" + newName);
        return Result.ok(map);
    }
}
```

---

## 第三阶段：Vue3 前台

> 以下任务涉及大量 Vue3 单文件组件（SFC）代码。每个页面任务给出完整 `.vue` 文件代码。所有图片均使用 Unsplash 网络实景图片URL。由于篇幅限制，页面代码在实施时将逐一编写。本文给出任务清单和关键代码骨架。

### Task 16: 前台项目初始化

**Files:**
- Create: `tourism-front/package.json`, `vite.config.js`, `index.html`
- Create: `tourism-front/src/main.js`, `App.vue`
- Create: `tourism-front/src/api/request.js`, `auth.js`, `route.js`, `category.js`, `order.js`, `favorite.js`, `article.js`, `banner.js`
- Create: `tourism-front/src/router/index.js`
- Create: `tourism-front/src/components/NavBar.vue`, `PageFooter.vue`
- Create: `tourism-front/src/assets/style.css`

- [ ] **Step 1: 使用 Vite 创建 Vue3 项目**

```bash
cd "D:/AI项目/旅游管理系统"
npm create vite@latest tourism-front -- --template vue
cd tourism-front
npm install
npm install element-plus @element-plus/icons-vue vue-router@4 axios echarts
```

- [ ] **Step 2: 配置 main.js — 挂载 Element Plus、Router、Axios**

```javascript
// src/main.js
import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import './assets/style.css'

const app = createApp(App)
app.use(ElementPlus)
app.use(router)
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}
app.mount('#app')
```

- [ ] **Step 3: request.js — Axios 实例 + 拦截器**

```javascript
import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: 'http://localhost:8088/api',
  timeout: 10000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

request.interceptors.response.use(
  res => {
    if (res.data.code !== 200) {
      ElMessage.error(res.data.message || '请求失败')
      return Promise.reject(new Error(res.data.message))
    }
    return res.data
  },
  err => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    ElMessage.error(err.response?.data?.message || '网络错误')
    return Promise.reject(err)
  }
)

export default request
```

- [ ] **Step 4: API模块 — auth.js**

```javascript
import request from './request'

export const login = (data) => request.post('/auth/login', data)
export const register = (data) => request.post('/auth/register', data)
export const getUserInfo = () => request.get('/user/info')
export const updateUserInfo = (data) => request.put('/user/info', data)
export const updatePassword = (data) => request.put('/user/password', data)
```

- [ ] **Step 5: API模块 — route.js**

```javascript
import request from './request'

export const getRoutePage = (params) => request.get('/route/page', { params })
export const getRouteDetail = (id) => request.get(`/route/detail/${id}`)
```

- [ ] **Step 6: API模块 — 其余模块**

```javascript
// category.js
import request from './request'
export const getCategoryList = () => request.get('/category/list')

// order.js
import request from './request'
export const createOrder = (data) => request.post('/order', data)
export const getMyOrders = (params) => request.get('/order/page', { params })
export const getOrderDetail = (id) => request.get(`/order/detail/${id}`)
export const cancelOrder = (id) => request.put(`/order/cancel/${id}`)

// favorite.js
import request from './request'
export const addFavorite = (routeId) => request.post(`/favorite/${routeId}`)
export const removeFavorite = (routeId) => request.delete(`/favorite/${routeId}`)
export const getFavorites = () => request.get('/favorite/list')
export const checkFavorite = (routeId) => request.get(`/favorite/check/${routeId}`)

// article.js
import request from './request'
export const getArticlePage = (params) => request.get('/article/page', { params })
export const getArticleDetail = (id) => request.get(`/article/detail/${id}`)

// banner.js
import request from './request'
export const getBannerList = () => request.get('/banner/list')
export const getDashboardStats = () => request.get('/dashboard/stats')
export const getTrend = () => request.get('/dashboard/trend')
export const getHotRoutes = () => request.get('/dashboard/hot-routes')
```

- [ ] **Step 7: router/index.js**

```javascript
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'Home', component: () => import('../views/Home.vue') },
  { path: '/tour', name: 'TourList', component: () => import('../views/TourList.vue') },
  { path: '/tour/:id', name: 'TourDetail', component: () => import('../views/TourDetail.vue') },
  { path: '/order/confirm', name: 'OrderConfirm', component: () => import('../views/OrderConfirm.vue'), meta: { requireAuth: true } },
  { path: '/user', name: 'UserCenter', component: () => import('../views/UserCenter.vue'), meta: { requireAuth: true } },
  { path: '/article', name: 'ArticleList', component: () => import('../views/ArticleList.vue') },
  { path: '/article/:id', name: 'ArticleDetail', component: () => import('../views/ArticleDetail.vue') },
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
  if (to.meta.requireAuth && !localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    next('/')
  } else {
    next()
  }
})

export default router
```

- [ ] **Step 8: NavBar.vue（公共导航栏）**

```vue
<template>
  <el-header class="nav-header">
    <div class="nav-container">
      <div class="logo" @click="$router.push('/')">🏔️ 乐游旅游</div>
      <el-menu mode="horizontal" :default-active="activeMenu" router>
        <el-menu-item index="/">首页</el-menu-item>
        <el-menu-item index="/tour">旅游线路</el-menu-item>
        <el-menu-item index="/article">旅游资讯</el-menu-item>
      </el-menu>
      <div class="nav-right">
        <template v-if="token">
          <el-dropdown>
            <span class="user-info">{{ nickname || '用户' }}</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/user')">个人中心</el-dropdown-item>
                <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="primary" size="small" @click="showLogin = true">登录</el-button>
          <el-button size="small" @click="showReg = true">注册</el-button>
        </template>
      </div>
    </div>
    <!-- 登录/注册对话框（代码见完整实施） -->
  </el-header>
</template>
```

（完整实施时将继续编写 NavBar 的登录/注册对话框 script 部分）

- [ ] **Step 9: PageFooter.vue**

```vue
<template>
  <el-footer class="page-footer">
    <p>© 2024 乐游旅游管理系统 | 课程设计项目</p>
  </el-footer>
</template>
```

---

### Task 17: 前台页面 — 首页 Home.vue

**Files:**
- Create: `src/views/Home.vue`

**页面内容：** 轮播图 + 热门线路卡片 + 推荐线路 + 最新资讯 + 平台数据统计

实施时编写完整 SFC 组件（template + script setup + style scoped）

---

### Task 18: 前台页面 — 线路列表 TourList.vue

**页面内容：** 左侧分类筛选项 + 顶部搜索/排序栏 + 线路卡片网格 + 分页

---

### Task 19: 前台页面 — 线路详情 TourDetail.vue

**页面内容：** 线路图片/描述/行程展示 + 右侧日期人数选择 + 价格计算 + 收藏/预订按钮

---

### Task 20: 前台页面 — 订单确认 OrderConfirm.vue

**页面内容：** 线路信息确认 + 联系人表单（含校验） + 提交创建订单

---

### Task 21: 前台页面 — 个人中心 UserCenter.vue

**页面内容：** Tab切换（我的订单/我的收藏/个人信息）+ 订单状态管理 + 取消收藏

---

### Task 22: 前台页面 — 资讯列表 ArticleList.vue + 资讯详情 ArticleDetail.vue

---

## 第四阶段：Vue3 后台管理端

### Task 23: 后台项目初始化

- 同 Task 16 步骤创建 `tourism-admin`
- 主要差异：路由全部加 `/admin` 前缀，路由守卫检查 admin 角色
- 使用 AdminLayout.vue（侧边栏+顶栏布局）

### Task 24: 后台页面 — 登录 + 仪表盘

- `Login.vue` — 管理员登录页
- `Dashboard.vue` — ECharts 统计卡片 + 趋势图 + 热门线路排行

### Task 25: 后台页面 — 线路管理 + 分类管理

- `RouteManage.vue` — 表格 + 搜索 + 新增/编辑弹窗 + 上下架/删除
- `CategoryManage.vue` — 表格 + 新增/编辑弹窗

### Task 26: 后台页面 — 订单管理 + 用户管理 + 资讯管理 + 轮播图管理

- `OrderManage.vue` — 全部订单表格 + 搜索 + 状态修改
- `UserManage.vue` — 用户列表 + 搜索 + 状态管理
- `ArticleManage.vue` — 富文本编辑器(@wangeditor) + 增删改
- `BannerManage.vue` — 表格 + 新增/编辑弹窗

---

## 第五阶段：验证与收尾

### Task 27: 后端启动验证

```bash
# 1. 确保 MySQL 已启动且 tourism_db 已导入
# 2. 启动后端
cd tourism-backend
mvn spring-boot:run
# 3. 用 Postman 测试登录接口
curl -X POST http://localhost:8088/api/auth/login -H "Content-Type: application/json" -d '{"username":"admin","password":"admin123"}'
# 预期返回: {"code":200,"message":"success","data":{"token":"eyJ..."}}
```

### Task 28: 前台启动验证

```bash
cd tourism-front
npm run dev
# 浏览器访问 http://localhost:5173
# 验证：首页轮播图加载、线路列表筛选、注册/登录、收藏、下订单、个人中心
```

### Task 29: 后台启动验证

```bash
cd tourism-admin
npm run dev
# 浏览器访问 http://localhost:5174
# 验证：管理员登录、仪表盘数据、各管理模块CRUD
```
