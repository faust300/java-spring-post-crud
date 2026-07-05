# Spring Board API

Spring Boot REST API project for signup, JWT login, board posts, comments, likes, and view counts. It has no frontend UI.

## Package Structure

```text
src/main/java/com/example/boardapi
+-- BoardApiApplication.java
+-- config
+-- controller
+-- dto
+-- entity
+-- exception
+-- repository
+-- security
+-- service
```

This is a layer-based structure. Controllers, services, repositories, entities, DTOs, security classes, config classes, and exception handling classes are grouped by their technical role.

## Features

- Signup: `POST /api/auth/signup`
- Login and JWT issue: `POST /api/auth/login`
- Post list/detail: `GET /api/posts`, `GET /api/posts/{postId}`
- Post create/update/delete: `POST /api/posts`, `PUT /api/posts/{postId}`, `DELETE /api/posts/{postId}`
- Comment create/update/delete: `POST /api/posts/{postId}/comments`, `PUT /api/posts/comments/{commentId}`, `DELETE /api/posts/comments/{commentId}`
- Post like toggle: `PATCH /api/posts/{postId}/like`
- Comment like toggle: `PATCH /api/posts/comments/{commentId}/like`
- View count: `GET /api/posts/{postId}` increases `viewCount`

## Requirements

- JDK 17+
- Maven 3.9+

The current machine has Java 8 as the default `java`, and `mvn` is not installed, so I could not run a local build here.

```powershell
cd C:\Users\faust\Documents\spring-board-api
mvn spring-boot:run
```

H2 console:

```text
http://localhost:8080/h2-console
```

## Request Examples

### Signup

```http
POST /api/auth/signup
Content-Type: application/json

{
  "username": "alice",
  "email": "alice@example.com",
  "password": "password123"
}
```

### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "alice",
  "password": "password123"
}
```

Use the returned `accessToken` as a bearer token:

```http
Authorization: Bearer <accessToken>
```

### Create Post

```http
POST /api/posts
Authorization: Bearer <accessToken>
Content-Type: application/json

{
  "title": "First post",
  "content": "Hello."
}
```

### Create Comment

```http
POST /api/posts/1/comments
Authorization: Bearer <accessToken>
Content-Type: application/json

{
  "content": "First comment."
}
```

### Toggle Post Like

```http
PATCH /api/posts/1/like
Authorization: Bearer <accessToken>
```

### Toggle Comment Like

```http
PATCH /api/posts/comments/1/like
Authorization: Bearer <accessToken>
```

## Database

This project uses an in-memory H2 database for easy local testing. To use MySQL or PostgreSQL, replace the datasource settings in `src/main/resources/application.yml`.

Likes are stored in one generic table:

```text
likes
+-- id
+-- target_type  POST or COMMENT
+-- target_id    post id or comment id
+-- user_id
+-- created_at
```

The unique key is `(target_type, target_id, user_id)`, so one user can like the same target only once.
