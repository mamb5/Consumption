# 剁手日记

微信记账小程序，支持个人账本、共享邀请与周期预算。

- frontend：uni-app，进入目录后运行 npm ci 和 npm run dev:mp-weixin。
- backend：Spring Boot + MySQL，配置 DB_PASSWORD、WECHAT_APP_ID、WECHAT_SECRET 和 JWT_SECRET 后运行 mvn spring-boot:run。JWT_SECRET 使用 Base64 编码的至少 64 字节随机密钥。
