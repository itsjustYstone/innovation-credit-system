# 创新学分认证系统

## 项目简介

这是一个基于Java Swing的创新学分认证系统，支持学生、教师和管理员三种角色。

## 技术栈

- **语言**: Java 11
- **UI框架**: Swing
- **数据库**: MySQL 8.0
- **连接池**: Apache Commons DBCP2
- **ORM**: Apache Commons DBUtils

## 项目结构

```
InnovationCreditSystem/
├── src/main/java/com/university/credit/
│   ├── Main.java                    # 程序入口
│   ├── model/                       # 数据模型
│   │   ├── User.java
│   │   ├── Student.java
│   │   ├── Teacher.java
│   │   ├── CreditApplication.java
│   │   ├── CreditItem.java
│   │   └── CreditStandard.java
│   ├── dao/                         # 数据访问层
│   │   ├── UserDAO.java
│   │   ├── StudentDAO.java
│   │   ├── TeacherDAO.java
│   │   ├── CreditApplicationDAO.java
│   │   ├── CreditItemDAO.java
│   │   └── CreditStandardDAO.java
│   ├── service/                      # 业务逻辑层
│   │   ├── UserService.java
│   │   ├── StudentService.java
│   │   ├── TeacherService.java
│   │   ├── CreditApplicationService.java
│   │   └── CreditStandardService.java
│   ├── view/                        # 界面层
│   │   ├── LoginFrame.java          # 登录界面
│   │   ├── student/                 # 学生界面
│   │   ├── teacher/                 # 教师界面
│   │   └── admin/                   # 管理员界面
│   └── util/                        # 工具类
│       ├── DBUtil.java
│       ├── PasswordUtil.java
│       └── DateUtil.java
├── src/main/resources/
│   └── config.properties             # 数据库配置
├── database/
│   └── init.sql                     # 数据库初始化脚本
├── pom.xml                          # Maven配置文件
└── README.md
```

## 功能模块

### 学生功能
- 登录系统
- 查看认证标准
- 申请学分（选择教师、添加学分项、上传材料）
- 查看申请记录
- 修改密码

### 教师功能
- 登录系统
- 查看待审核申请
- 审核学分（输入认定学分、自动计算等级）
- 查看学分明细
- 修改密码

### 管理员功能
- 教师信息管理（添加/删除教师）
- 学生信息管理（添加学生/分配导师）
- 导师分配
- 学分统计（按状态/等级筛选、导出文件）
- 修改密码

## 快速开始

### 1. 环境要求
- JDK 11 或更高版本
- MySQL 8.0 或更高版本
- Maven 3.6+

### 2. 数据库配置

1. 创建数据库并导入初始化脚本：

```bash
mysql -u root -p < database/init.sql
```

2. 修改数据库连接配置：
   编辑 `src/main/resources/config.properties`：

```properties
db.url=jdbc:mysql://localhost:3306/innovation_credit
db.username=root
db.password=your_password
```

### 3. 编译运行

```bash
# 编译项目
mvn clean compile

# 运行程序
mvn exec:java -Dexec.mainClass="com.university.credit.Main"
```

### 4. 登录账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |

## 成绩等级规则

根据你的要求，实现的等级评定规则如下：

- **优秀**: 单项4分及以上，或两项3分及以上，或总分7分及以上
- **良好**: 单项3分及以上，或总分6分及以上
- **中等**: 总分5分及以上
- **及格**: 总分4分及以上
- **不及格**: 总分4分以下

## 认证标准说明

系统内置了以下学分类别：

### 学科竞赛
- 国际级/国家级/省级学科竞赛一等奖、二等奖、三等奖

### 技能训练
- CCF软件能力认证（不同分数段对应不同学分）
- 职业资格证书（高级/中级/初级）
- 专业相关培训（32学时以上）

### 创业活动
- 创业沙龙/讲座（4次以上）
- 学术会议参与

## 注意事项

1. 首次登录后请修改默认密码
2. 学分申请需要先分配指导教师
3. 教师审核时需要填写每一项的认定学分
4. 导出文件格式为CSV

## 开发说明

本项目采用MVC架构：
- **Model**: 数据模型类
- **View**: Swing界面组件
- **DAO**: 数据库访问
- **Service**: 业务逻辑

密码采用MD5加密存储。
