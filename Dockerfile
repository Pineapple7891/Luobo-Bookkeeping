# ---------- 前端构建 ----------
FROM node:20-alpine AS fe
WORKDIR /app/frontend
COPY frontend/package.json frontend/package-lock.json frontend/.npmrc ./
# 项目 .npmrc 中的缓存路径是 Windows 本机设置，容器内改用 /tmp
RUN npm ci --cache /tmp/npm-cache --no-audit --no-fund
COPY frontend/ ./
# vite outDir = ../src/main/resources/static
RUN npm run build

# ---------- 后端构建 ----------
FROM maven:3.9-eclipse-temurin-8 AS be
WORKDIR /be
COPY pom.xml .
COPY .mvn .mvn
COPY src ./src
COPY --from=fe /app/src/main/resources/static ./src/main/resources/static
RUN mvn -q -DskipTests package

# ---------- 运行镜像 ----------
# Java 8 + glibc 基础镜像，保证 sqlite-jdbc 的本地库可加载
FROM eclipse-temurin:8-jre-jammy
WORKDIR /app
COPY --from=be /be/target/ai-bookkeeping-0.0.1.jar /app/app.jar
RUN mkdir -p /app/data
ENV APP_DATA_DIR=/app/data
EXPOSE 9999
ENTRYPOINT ["java", "-jar", "/app/app.jar"]