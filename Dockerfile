# MavenとJava 21が入った開発環境
FROM maven:3.9.16-eclipse-temurin-21 AS build

WORKDIR /app

# プロジェクトのファイルをコピー
COPY . .

# Spring Bootをビルド
RUN mvn -B -DskipTests package

# 実行専用のJava環境
FROM eclipse-temurin:21-jre

WORKDIR /app

# ビルドしたJarファイルをコピー
COPY --from=build /app/target/*.jar app.jar

# Renderのポート
EXPOSE 10000

# Spring Bootを起動
ENTRYPOINT ["java", "-jar", "app.jar"]