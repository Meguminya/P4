# ECS 部署指南

## 基本信息

| 项目 | 值 |
|------|-----|
| 服务器公网 IP | 8.218.177.122 |
| 域名 | semkmfycc.asia |
| 前端框架 | Vue 3 (Vue CLI) |
| 后端框架 | Spring Boot 4.0.3 + Java 21 |
| 数据库 | H2 文件模式（重启不丢数据） |
| Web 服务器 | Nginx（反向代理前端 + 后端） |
| 部署方式 | Docker Compose（frontend + backend） |

---

## 目录

- [一、域名 DNS 配置（必须第一步做）](#一域名-dns-配置必须第一步做)
- [二、ECS 安全组配置](#二ecs-安全组配置)
- [三、服务器准备与 Docker 安装](#三服务器准备与-docker-安装)
- [四、把项目文件传到服务器](#四把项目文件传到服务器)
- [五、启动项目](#五启动项目)
- [六、验证部署是否成功](#六验证部署是否成功)
- [七、Nginx 配置说明](#七nginx-配置说明)
- [八、日常维护命令](#八日常维护命令)
- [九、常见问题排查](#九常见问题排查)
- [附录 1：项目文件清单](#附录-1项目文件清单)
- [附录 2：架构图](#附录-2架构图)

---

## 一、域名 DNS 配置（必须第一步做）

> 这是把域名 `semkmfycc.asia` 指向你的服务器 IP `8.218.177.122` 的步骤，**不做的话域名无法访问网站**。

### 操作步骤

1. 登录 [阿里云控制台](https://www.aliyun.com/)
2. 进入 **域名管理** → 找到 `semkmfycc.asia`
3. 点击 **解析设置** → **添加记录**
4. 添加以下两条 A 记录：

| 记录类型 | 主机记录 | 解析线路 | 记录值 | TTL |
|:-------:|:-------:|:--------:|:-----:|:---:|
| **A** | **@** | 默认 | **8.218.177.122** | 10 分钟 |
| **A** | **www** | 默认 | **8.218.177.122** | 10 分钟 |

### 配置含义

- `@` 表示根域名 → 访问 `http://semkmfycc.asia` 到达你的服务器
- `www` 表示子域名 → 访问 `http://www.semkmfycc.asia` 也到达你的服务器
- A 记录：把域名指向一个 IPv4 地址

### 验证 DNS 是否生效

配置后等待 **5~30 分钟**，然后在你的**本地电脑**上测试：

```bash
# Windows 打开 CMD 或 PowerShell 执行
ping semkmfycc.asia
```

如果显示 `来自 8.218.177.122 的回复`，说明 DNS 解析成功。

---

## 二、ECS 安全组配置

安全组相当于服务器的"防火墙"，必须开放相应端口才能访问。

### 操作步骤

1. 登录阿里云 ECS 控制台 → 找到你的实例
2. 点击 **安全组** → **配置规则** → **入方向**
3. 添加以下规则：

| 优先级 | 协议类型 | 端口范围 | 授权对象 | 说明 |
|:-----:|:-------:|:-------:|:-------:|:----|
| 1 | TCP | **22** | 0.0.0.0/0 | SSH 远程连接（建议改你的本机 IP） |
| 2 | TCP | **80** | 0.0.0.0/0 | HTTP 网站访问（必须开放） |
| 3 | TCP | **443** | 0.0.0.0/0 | HTTPS（以后配 SSL 证书用） |

> **安全原则**：只需开放 22（SSH）和 80（HTTP）就够了。后端 API 通过 Nginx 的 `/api` 路径转发，不需要开放 8080 端口。

---

## 三、服务器准备与 Docker 安装

### 3.1 登录服务器

打开你本地电脑的终端（CMD 或 PowerShell）：

```bash
ssh root@8.218.177.122
```

如果忘记密码，去阿里云 ECS 控制台 → 实例 → **重置实例密码**，重启后生效。

### 3.2 检查 Docker

登录服务器后执行：

```bash
# 查看 Docker 版本
docker --version

# 查看 Docker Compose 版本
docker compose version
```

如果显示版本号（如 `Docker version 24.x.x`），说明已安装，跳到第 3.4 步。

### 3.3 安装 Docker（如果未安装）

在服务器上执行以下命令：

```bash
# 一键安装 Docker
curl -fsSL https://get.docker.com | sh
```

安装完成后继续。

### 3.4 启动 Docker 并设置开机自启

```bash
# 启动 Docker 服务
systemctl start docker

# 设置开机自启（服务器重启后 Docker 自动运行）
systemctl enable docker

# 验证运行状态（显示 active (running) 即为正常）
systemctl status docker
```

---

## 四、把项目文件传到服务器

有**两种方式**，任选一种。

### 方式 A：用 Git 拉取（推荐，以后更新也方便）

```bash
# 先在服务器上创建项目目录
mkdir -p /opt/projects
cd /opt/projects

# 克隆你的仓库（把下面的地址换成你的真实仓库地址）
git clone <你的仓库地址> demo

# 进入项目目录
cd /opt/projects/demo
```

### 方式 B：从本地电脑压缩上传

在你的**本地电脑**上操作（**不是服务器**，是 Windows 上的操作）：

```bash
# 1. 打开 PowerShell 或 CMD，进入项目根目录
cd g:\11idea\demo

# 2. 查看项目根目录有哪些文件（确认路径）
dir

# 3. 压缩项目（排除不需要的文件夹）
#    如果报错 tar 命令不可用，改用下面的压缩方式
#    在 PowerShell 中执行：
tar -czf demo.tar.gz --exclude=node_modules --exclude=.git --exclude=backend/.gradle frontend backend docker-compose.yml

# 4. 上传到服务器
scp demo.tar.gz root@8.218.177.122:/opt/projects/

# 5. 然后切换到 SSH 登录服务器的窗口，在服务器上执行解压
cd /opt/projects
tar -xzf demo.tar.gz

# 6. 解压后检查文件
ls -la
# 应该能看到：docker-compose.yml  frontend/  backend/
```

---

cd /opt/projects/demo

# 拉取最新代码
git pull

cd /opt/projects/demo/backend
./gradlew bootJar

# 停掉旧进程，启动新版本
java -jar build/libs/backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=mysql
cd /opt/projects/demo/frontend
npm run build



## 五、启动项目

### 5.1 执行启动命令

```bash
# 确保在项目根目录（有 docker-compose.yml 的目录）
cd /opt/projects/demo

# 查看当前目录下的文件确认位置
ls

# 构建并启动所有服务（后台运行）
docker compose up -d
```



> **这条命令做了什么？**
> - `docker compose` — Docker 编排工具
> - `up` — 构建并启动所有服务
> - `-d` — 后台运行（不占用终端窗口）

### 5.2 查看启动状态

```bash
# 查看所有容器的运行状态
docker compose ps
```

**正常显示效果：**

| NAME | SERVICE | STATUS | PORTS |
|------|---------|--------|-------|
| demo-backend | backend | **Up** | 127.0.0.1:8080 → 8080 |
| demo-frontend | frontend | **Up** | 0.0.0.0:80 → 80 |

两个服务的 STATUS 都显示 `Up`，说明启动成功！

### 5.3 如果启动失败（查看日志）



```bash
# 查看所有日志
docker compose logs

# 只查看后端日志（排查后端问题）
docker compose logs backend

# 只查看前端日志
docker compose logs frontend

# 实时追踪日志（按 Ctrl+C 退出）
docker compose logs -f
```

---

## 六、验证部署是否成功

### 6.1 访问网站首页（最重要）

在浏览器地址栏输入：
```
http://semkmfycc.asia
```
**或者直接用 IP 访问：**
```
http://8.218.177.122
```

看到你的网站页面 → **前端部署成功！** ✅

### 6.2 验证后端 API

在浏览器地址栏输入：
```
http://semkmfycc.asia/api/你的API路径
```
或者在服务器上直接测试：

```bash
# 在 SSH 连接服务器的窗口中执行
curl http://localhost:8080/api/你的API路径
```

### 6.3 验证 Swagger 文档（需要先开放 8080 端口）

> 如果想从浏览器访问 Swagger 或 H2 Console，可以临时把 docker-compose.yml 中 backeend 的 `127.0.0.1:8080:8080` 改为 `8080:8080`，然后重启：
> ```bash
> docker compose down
> docker compose up -d
> ```
> 之后访问 `http://8.218.177.122:8080/swagger-ui.html`

---

## 七、Nginx 配置说明

已配置好的 [nginx.conf](file:///g:/11idea/demo/frontend/nginx.conf) 内容：

```nginx
server {
    listen 80;
    server_name semkmfycc.asia www.semkmfycc.asia;

    location / {
        root /usr/share/nginx/html;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://backend:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

### 每个配置的含义

| 配置 | 解释 |
|------|------|
| `listen 80` | Nginx 监听服务器的 80 端口（HTTP 默认端口） |
| `server_name semkmfycc.asia` | 只有访问这个域名时才匹配此配置 |
| **`location /`** | **处理前端页面请求** |
| `root /usr/share/nginx/html` | 前端静态文件存放目录（Vue 构建产物） |
| `index index.html` | 默认首页文件 |
| `try_files $uri $uri/ /index.html` | 支持 Vue Router 路由——刷新页面不会 404 |
| **`location /api`** | **处理后端 API 请求** |
| `proxy_pass http://backend:8080` | 把请求转发给 Docker 内部的后端容器 |
| `proxy_set_header` | 把用户的真实信息（IP、域名）传给后端 |

### 请求转发流程

```
用户在浏览器访问: http://semkmfycc.asia/login
                            │
                            ▼
                  Nginx 收到请求（80端口）
                            │
                    ┌───────┴───────┐
                    ▼               ▼
              路径是 /login     路径是 /api/login
             （没有 /api 前缀）  （有 /api 前缀）
                    │               │
                    ▼               ▼
              返回 index.html   转发给后端容器
              Vue Router 处理    http://backend:8080/api/login
```

---

## 八、日常维护命令

### 8.1 启动 / 停止 / 重启

```bash
# 进入项目目录（每次操作前先 cd 到这里）
cd /opt/projects/demo

# 启动所有服务
docker compose up -d

# 停止所有服务（不删除数据）
docker compose down

# 重启所有服务
docker compose restart

# 查看运行状态
docker compose ps
```

### 8.2 查看日志

```bash
cd /opt/projects/demo

# 查看所有服务的最新日志
docker compose logs --tail=100

# 实时追踪日志（按 Ctrl+C 退出）
docker compose logs -f

# 只看后端日志
docker compose logs -f backend
```

### 8.3 更新代码后重新部署

```bash
cd /opt/projects/demo

# 如果代码是通过 Git 管理的，先拉取最新代码
git pull

# 重新构建镜像并启动（--build 强制重新构建）
docker compose up -d --build
```

### 8.4 彻底重来（删除所有数据，慎用！）

```bash
cd /opt/projects/demo

# 停止并删除容器、网络、数据卷（数据会丢失！）
docker compose down -v

# 重新构建并启动
docker compose up -d --build
```

---

## 九、常见问题排查

### Q1：浏览器访问显示"无法访问此网站"

可能的原因和排查步骤：

```bash
# ① 在服务器上检查 Nginx 是否在监听 80 端口
curl http://localhost

# ② 检查 Docker 容器是否在运行
docker compose ps

# ③ 检查安全组是否开放了 80 端口
#    去阿里云 ECS 控制台检查安全组规则
```

### Q2：页面能打开，但提示"网络错误"或 API 请求失败

```bash
# ① 检查后端日志是否有错误
docker compose logs backend

# ② 在服务器内部直接测试后端是否正常
curl http://localhost:8080/api/你的API路径

# ③ 通过 Nginx 测试转发是否正常
curl http://localhost/api/你的API路径
```

### Q3：容器启动失败，端口被占用

```bash
# 检查 80 端口是否被其他程序占用
netstat -tlnp | grep 80

# 如果有其他程序占用了 80 端口，先停掉
# 常见的是 nginx 或 apache
systemctl stop nginx   # 停掉系统自带的 Nginx
```

### Q4：第一次启动后没有初始数据

```bash
# 检查后端日志中的 SQL 初始化情况
docker compose logs backend | grep -i sql

# 如果显示 "Initializing database" 相关日志，说明正常
# 如果显示 "Skipping" 说明没执行初始化脚本
```

---

## 附录 1：项目文件清单

以下是为部署创建/修改的文件：

| 文件路径 | 操作 | 作用 |
|---------|:---:|:----|
| [frontend/nginx.conf](file:///g:/11idea/demo/frontend/nginx.conf) | ✅ 修改 | server_name 改为 `semkmfycc.asia` |
| [backend/Dockerfile](file:///g:/11idea/demo/backend/Dockerfile) | ✅ 新建 | 后端容器化构建文件 |
| [docker-compose.yml](file:///g:/11idea/demo/docker-compose.yml) | ✅ 新建 | 编排 frontend + backend 两个容器 |
| 本文档 | ✅ 新建 | 部署操作指南 |

---

## 附录 2：架构图

```
用户浏览器访问: http://semkmfycc.asia
         │
         ▼
┌─── ECS 服务器 (8.218.177.122) ─────────────────┐
│  安全组：已开放 22(SSH)  80(HTTP)                │
│                                                  │
│  ┌── Docker Compose 内部网络 ─────────────────┐  │
│  │                                              │  │
│  │  ┌──────────────┐       ┌──────────────┐   │  │
│  │  │   frontend    │       │   backend     │   │  │
│  │  │   (Nginx)     │──────→│ (Spring Boot) │   │  │
│  │  │   端口 80     │ /api/ │   端口 8080   │   │  │
│  │  └──────────────┘       └──────┬───────┘   │  │
│  │                                 │            │  │
│  │                                 ▼            │  │
│  │                        ┌──────────────┐     │  │
│  │                        │  H2 数据库    │     │  │
│  │                        │  文件持久化    │     │  │
│  │                        │ ./data/rbacdb │     │  │
│  │                        └──────────────┘     │  │
│  └──────────────────────────────────────────────┘  │
└────────────────────────────────────────────────────┘
```
