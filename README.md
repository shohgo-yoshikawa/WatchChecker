# Watch Checker - Backend

腕時計管理Webアプリケーション「Watch Checker」のバックエンドです。

JavaとSpring Bootを使用してREST APIを構築し、時計情報・稼働記録・メンテナンス情報・中古市場の価格情報を管理します。

## Demo

**Application**

https://watchchecker-front.onrender.com

**Frontend Repository**

https://github.com/shohgo-yoshikawa/watchchecker-front

**Backend Repository**

https://github.com/shohgo-yoshikawa/WatchChecker

※無料プランのサーバーを使用しているため、一定時間アクセスがない場合、初回アクセス時に起動まで約1分かかることがあります。

## 制作背景・目的

複数の腕時計を所有する中で、時計ごとの使用状況やメンテナンス時期を一元管理したいと考え、制作しました。

フロントエンドにはReact、バックエンドにはSpring Bootを採用し、REST APIを通じてデータを連携する構成にしています。

## 主な機能

### 1. 時計情報管理API

- 時計一覧の取得
- 時計詳細情報の取得
- 時計の新規登録
- 時計情報の更新
- 時計の削除
- ブランド一覧の取得
- 最終使用日の更新

### 2. ログイン認証

- ログイン・ログアウト
- BCryptによるパスワード照合
- HttpSessionによるログイン状態の管理
- LoginCheckInterceptorによるAPIアクセス時の認証チェック
- 未ログイン時にHTTP 401を返却

### 3. 中古市場価格取得API

- API.SH経由でChrono24の中古時計情報を取得
- 日本国内の出品を優先して検索
- 国内の出品がない場合は海外も含めて再検索
- 掲載価格の中央値を算出
- Frankfurter APIを利用してUSDからJPYに換算
- 取得した価格情報をデータベースに保存

### 4. 中古価格履歴管理

- 時計ごとの価格履歴を保存
- 最新の価格情報を取得
- 最新2件の価格を比較
- 前回からの価格差を算出
- 値上がり・値下がり・変化なしを判定

## API一覧

### 認証API

ベースURL：`/api/auth`

| HTTPメソッド | エンドポイント | 処理 |
|---|---|---|
| POST | `/api/auth/login` | ログイン |
| GET | `/api/auth/me` | ログイン状態の確認 |
| POST | `/api/auth/logout` | ログアウト |

### 時計管理API

ベースURL：`/api/watches`

| HTTPメソッド | エンドポイント | 処理 |
|---|---|---|
| GET | `/api/watches` | 時計一覧取得 |
| GET | `/api/watches/{id}` | 時計詳細取得 |
| POST | `/api/watches` | 時計登録 |
| PUT | `/api/watches/{id}` | 時計情報更新 |
| DELETE | `/api/watches/{id}` | 時計削除 |
| POST | `/api/watches/{id}/use` | 稼働記録 |

### ブランド管理API

ベースURL：`/api/brands`

| HTTPメソッド | エンドポイント | 処理 |
|---|---|---|
| GET | `/api/brands` | ブランド一覧取得 |

### 中古価格取得API

ベースURL：`/api/market`

| HTTPメソッド | エンドポイント | 処理 |
|---|---|---|
| GET | `/api/market/chrono24/{watchId}/{reference}` | 中古価格の取得 |
| GET | `/api/market/chrono24/{watchId}/history` | 保存済み価格履歴の取得 |

## 使用技術

### Backend

- Java 21
- Spring Boot 4.0.8
- Spring WebMVC
- Spring Security
- Spring Validation
- MyBatis 4.0.1
- Thymeleaf
- Lombok

### Database

- TiDB Cloud
- MySQL Connector/J

### External API

- API.SH（Chrono24中古時計情報）
- Frankfurter API（為替レート取得）

### Infrastructure

- Docker
- Render
- Maven

## データベース構成

主に以下の4つのテーブルを使用しています。

| テーブル | 管理する情報 |
|---|---|
| admins | ログインID・パスワードハッシュ |
| brands | 時計ブランド |
| watches | 時計の基本情報・稼働・メンテナンス情報 |
| watch_market_prices | 中古価格・為替レート・掲載件数・取得履歴 |

### テーブル間の関連

- brands と watches：brand_id によって関連付け
- watches と watch_market_prices：watch_id によって関連付け
- admins：ログイン認証情報を管理

## システム構成


```mermaid
flowchart TD
    A[React Frontend]
    B[Spring Boot REST API]
    C[Controller]
    D[MyBatis Mapper]
    E[TiDB Cloud]
    F[Chrono24ApiService]
    G[API.SH]
    H[Chrono24]
    I[Frankfurter API]

    A -->|Axios / HTTP| B
    B --> C
    C -->|時計情報の取得・更新| D
    D --> E
    C -->|中古価格取得依頼| F
    F -->|出品情報検索| G
    G --> H
    F -->|為替レート取得| I
    F -->|価格履歴の保存・取得| D
```


## 開発時に工夫した点

### 1. REST APIによるフロントエンドとの連携

ReactとSpring Bootを分離し、REST APIを通じてデータを連携する構成にしました。

HTTPメソッドを用途に応じて使い分け、登録・取得・更新・削除の処理を実装しています。

また、対象データが存在しない場合にはHTTP 404、削除や稼働記録が正常に完了した場合にはHTTP 204を返すなど、処理結果に応じてステータスコードを使い分けています。

### 2. セッションを利用したログイン認証

Spring BootのHttpSessionを利用してログイン状態を管理しています。

ログイン時にはBCryptPasswordEncoderでパスワードを照合し、認証情報をセッションに保存します。

また、独自のLoginCheckInterceptorを実装し、認証が必要なAPIへのアクセス時にログイン状態を確認する仕組みを構築しました。

### 3. MyBatisによるデータベース操作

MyBatisのアノテーションを利用してSQLを記述しています。

時計情報とブランド情報をJOINで結合するほか、検索・登録・更新・削除などのデータベース操作を実装しました。

### 4. 外部APIとの連携

Chrono24の掲載価格を取得し、中央値を算出する処理を実装しました。

国内の出品情報を優先し、該当データがない場合は海外も含めて検索する仕組みにしています。

また、Frankfurter APIから為替レートを取得し、USDで取得した価格を日本円に換算しています。

### 5. 価格履歴の管理

取得した中古価格をデータベースに保存し、最新2件の価格情報を比較することで価格変動を表示できるようにしました。

## ディレクトリ構成

```text
WatchChecker/
├── src/
│   ├── main/
│   │   ├── java/com/yoshikawa/watchchecker/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── domain/
│   │   │   ├── mapper/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── application-cloud.properties
│   │       ├── static/
│   │       └── templates/
│   └── test/
├── .dockerignore
├── .gitignore
├── Dockerfile
├── pom.xml
├── mvnw
└── README.md
```

※既存のThymeleaf画面関連のファイルも含まれています。React連携版ではREST APIを利用します。

## ローカル環境での起動方法

### 必要な環境

- Java 21
- MySQL互換データベース
- Maven（Maven Wrapperを利用可能）

### 1. リポジトリをクローン

```bash
git clone https://github.com/shohgo-yoshikawa/WatchChecker.git
cd WatchChecker
```

### 2. データベースの準備

MySQL互換データベースに `watchchecker_db` を作成し、必要なテーブルを準備します。

### 3. ローカル設定ファイルの作成

`src/main/resources/application.properties` を作成し、ローカルデータベースの接続情報とAPIキーを設定します。

接続情報やAPIキーはGitHubに公開しないでください。

### 4. アプリケーションの起動

プロジェクトのルートディレクトリ（pom.xmlがあるフォルダ）で実行します。

```bash
./mvnw spring-boot:run
```

バックエンドは通常、以下のURLで起動します。

http://localhost:8080

APIの例：
- 時計一覧取得：GET /api/watches
- ログイン：POST /api/auth/login

※Reactフロントエンドも別途起動してください。

## 環境変数

クラウド環境では、以下の環境変数を使用します。

| 環境変数 | 用途 |
|---|---|
| `DB_URL` | データベース接続先 |
| `DB_USERNAME` | データベース接続ユーザー |
| `DB_PASSWORD` | データベース接続パスワード |
| `APISH_API_KEY` | API.SHのAPIキー |
| `FRONTEND_URL` | Reactフロントエンドの接続元URL |

秘密情報はRenderの環境変数として設定し、ソースコードには直接記述しない構成です。

## 関連リポジトリ

- Frontend: https://github.com/shohgo-yoshikawa/watchchecker-front
- Backend: https://github.com/shohgo-yoshikawa/WatchChecker

---

Developed as an individual project.http://localhost:8080/http://localhost:8080/