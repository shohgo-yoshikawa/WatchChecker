# Java 21の開発環境
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

# プロジェクトのファイルをコピー
COPY . .

# Maven Wrapperに実行権限を付与してビルド
RUN chmod +x mvnw && ./mvnw -B -DskipTests package


# 実行専用のJava環境
FROM eclipse-temurin:21-jre

WORKDIR /app

# ビルドしたJarファイルをコピー
COPY --from=build /app/target/*.jar app.jar

# Renderのポート
EXPOSE 10000

# Spring Bootを起動
ENTRYPOINT ["java", "-jar", "app.jar"]