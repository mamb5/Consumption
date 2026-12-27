# Consumption · 剁手日记

微信记账小程序，支持收支记录、分类统计、个人和共享账本、邀请码以及周、月、自定义周期预算。前端在 `frontend/`，Spring Boot 服务在 `backend/`。本地联调需要同时运行后端和小程序编译器。

## 开发环境

| 组件 | 版本 | 依据 |
| --- | --- | --- |
| Node.js / npm | 20.19.4 / 10.8.2 | 本项目开发机版本，建议复现时使用 |
| uni-app / 微信小程序编译包 | 3.0.0-4080720251210001 | frontend/package-lock.json |
| Vue / Vite | 3.4.21 / 5.2.8 | frontend/package-lock.json |
| Java / Maven | JDK 17 / Maven 3.9.x | 项目指定 Java 17，开发机使用 Maven 3.9.16 |
| Spring Boot / MyBatis-Plus | 3.1.5 / 3.5.6 | backend/pom.xml |
| MySQL | 建议 8.0 | 仓库未锁定数据库服务端的小版本 |
| 微信开发者工具 | 稳定版 | 用于导入和预览编译产物 |

## 1. 获取源码并准备数据库

```sh
git clone https://github.com/mamb5/Consumption.git
cd Consumption
mysql -u root -p
```

在 MySQL 提示符中执行，再用 `exit` 退出。

```sql
CREATE DATABASE IF NOT EXISTS wechat CHARACTER SET utf8mb4;
```

后端默认连接本机 3306 端口的 wechat 库，默认账号 root。启动时会执行 `backend/src/main/resources/db/schema.sql` 建表及 `data.sql` 写入示例数据，请使用独立开发库。如需修改连接，设置 `SPRING_DATASOURCE_URL` 和 `SPRING_DATASOURCE_USERNAME`。

## 2. 启动后端

在第一个终端从仓库根目录执行以下命令。将引号内的占位文本替换为自己的配置。AppID 和 AppSecret 必须属于同一个微信小程序。

```sh
cd backend
export DB_PASSWORD='数据库密码'
export WECHAT_APP_ID='小程序AppID'
export WECHAT_SECRET='小程序AppSecret'
export JWT_SECRET="$(openssl rand -base64 64 | tr -d '\n')"
mvn spring-boot:run
```

默认服务地址为 `http://localhost:9999`。JWT_SECRET 是 Base64 编码的签名密钥，上述命令适合首次本地启动。需要跨重启保持登录时，请在私有环境配置中复用该值。密钥仅配置在后端。

## 3. 启动微信小程序

打开第二个终端，在仓库根目录执行：

```sh
cd frontend
npm ci
npm run dev:mp-weixin
```

在 `frontend/src/manifest.json` 将 `mp-weixin.appid` 设为与后端一致的 AppID。等待编译完成，在微信开发者工具选择「导入项目」，选择 **frontend/dist/dev/mp-weixin**。开发期间保持两个终端运行，修改源码后编译器会更新产物。

开发者工具本地调试时，接口默认走 `http://localhost:9999`。如出现合法域名提示，在工具的「详情 → 本地设置」开启不校验合法域名选项。真机的 localhost 指向手机自身，联调时需在 `frontend/src/utils/config.js` 设置手机可访问的服务地址，再重新编译。

## 4. 验证启动

在开发者工具点击微信登录，在 Network 面板确认 `POST /auth/wechat-login` 返回成功。进入「记一笔」保存一笔小额支出，再到「账单」核对金额。连接失败时先检查后端是否监听 9999 和前端请求地址。微信返回 code 或 AppID 错误时，核对开发者工具、manifest 和后端使用的 AppID。

## 构建

| 目的 | 执行目录 | 命令与产物 |
| --- | --- | --- |
| 小程序发布构建 | frontend | npm run build:mp-weixin，产物在 dist/build/mp-weixin |
| 后端打包 | backend | mvn clean package，产物在 target/consumption-date-0.0.1-SNAPSHOT.jar |

发布前将前端配置中的示例域名替换为实际 HTTPS API 地址，在微信后台配置 request 合法域名，再导入发布构建产物。后端部署时配置数据库及上述环境变量，使用 `java -jar target/consumption-date-0.0.1-SNAPSHOT.jar` 启动。生产库应单独管理建表和迁移，并设置 `SPRING_SQL_INIT_MODE=never` 停用示例数据初始化。
