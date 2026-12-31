# Bloom Backend

블룸 백엔드 API 서버입니다.

- [기술 스택](#기술-스택)
- [시작하기](#시작하기)
- [프로젝트 구조](#프로젝트-구조)
- [코드 컨벤션](#코드-컨벤션)
- [깃 컨벤션](#깃-컨벤션)
- [코드 리뷰 규칙](#코드-리뷰-규칙)

## 기술 스택

| 분류 | 기술 |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 4.1.0 |
| DB | PostgreSQL 18, Flyway |
| ORM | Spring Data JPA, QueryDSL |
| 인증 | Spring Security, JWT |
| 파일 저장소 | AWS S3 |
| API 문서 | springdoc-openapi (Swagger UI) |
| CI | GitHub Actions |
| 코드 리뷰 | CodeRabbit |

## 시작하기

JDK 17과 Docker가 필요합니다.

```bash
# 1. 환경 변수 준비 후 .env의 JWT_SECRET 채우기 (생성: openssl rand -base64 48)
cp .env.example .env

# 2. PostgreSQL 실행
docker compose up -d

# 3. 서버 실행
./gradlew bootRun

# 테스트 (PostgreSQL이 실행 중이어야 합니다)
./gradlew test
```

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- 헬스 체크: http://localhost:8080/actuator/health

### 프로파일

| 프로파일 | 용도 |
| --- | --- |
| `local` | 로컬 개발 (기본값). SQL과 바인딩 값 로깅 |
| `test` | 테스트 |
| `prod` | 운영. Swagger 비활성화 |

### DB 스키마 변경

스키마는 Flyway로만 변경합니다. 엔티티를 추가하거나 수정할 때 `src/main/resources/db/migration`에 마이그레이션 파일을 함께 추가해 주세요. 엔티티와 스키마가 다르면 서버가 실행되지 않습니다.

- 파일명: `V{번호}__{설명}.sql` (예: `V2__create_users.sql`)
- 이미 머지된 마이그레이션 파일은 수정하지 않고 새 버전을 추가합니다.

## 프로젝트 구조

도메인형 아키텍처를 사용합니다.

```
com.bloom
├─ global
│   ├─ apiPayLoad      # 공통 응답(ApiResponse)
│   │   ├─ code        # 응답 코드
│   │   ├─ exception   # GeneralException
│   │   └─ handler     # GlobalExceptionHandler
│   ├─ config          # Security, JPA, Swagger 설정
│   ├─ entity          # BaseTimeEntity
│   ├─ file            # S3 업로드
│   ├─ security        # JWT 인증
│   └─ util
└─ domain
    └─ example         # 새 도메인을 만들 때 참고하는 예제
        ├─ controller
        ├─ service
        ├─ dto
        │   ├─ req
        │   └─ res
        ├─ entity      # 엔티티
        ├─ exception   # 도메인 에러 코드
        └─ repository
```

새 도메인은 `domain/example`을 참고해 만들고, 필요한 하위 패키지만 추가합니다.

## 코드 컨벤션

### 네이밍

| 대상 | 규칙 | 예시 |
| --- | --- | --- |
| 클래스 | `PascalCase` | `UserService` |
| 변수 / 메서드 | `camelCase` | `handleDelete` |
| 상수 | `UPPER_SNAKE_CASE` | `MAX_FILE_SIZE` |

언더바(`_`)는 클래스명과 상수에만 사용할 수 있습니다.

### DTO

- `dto/req`, `dto/res`로 분류합니다.
- 이름은 `UserRequestDTO`, `UserResponseDTO` 형식을 따릅니다.
- 기능별로 파일을 나눕니다.
- 최대한 `record`를 사용합니다.

### 응답 형식

모든 API는 `ApiResponse`로 응답합니다.

```json
{
  "isSuccess": true,
  "code": "COMMON_200",
  "message": "요청에 성공하였습니다.",
  "data": {
    "id": 10,
    "createdAt": "2026-01-09T12:00:00"
  }
}
```

```java
return ApiResponse.onSuccess(data);
```

### 에러 코드

형식은 `{DOMAIN}_{HTTP_STATUS}_{SEQ}`이고, `SEQ`는 01~99입니다.

| HTTP Status | Error Code | Message | Cause |
| --- | --- | --- | --- |
| 400 | AUTH_400_07 | 토큰 값이 필요합니다. | token 누락 |

도메인별로 `BaseCode`를 구현한 enum을 만들고 `GeneralException`으로 던지면 공통 형식으로 응답합니다.

```java
throw new GeneralException(AuthErrorCode.TOKEN_REQUIRED);
```

## 깃 컨벤션

### 브랜치 역할

| 브랜치 | 역할 |
| --- | --- |
| `main` | 항상 배포 가능한 상태. 운영 서버에 올라가는 코드이며, 직접 작업하지 않고 PR로만 머지 |
| `develop` | 다음 배포를 준비하는 통합 브랜치. 테스트와 리뷰 대상 |
| `feat/*`, `chore/*`, `refactor/*` 등 | 실제 개발 브랜치. 이슈 단위로 만들고 `develop`으로 PR |

### 브랜치 이름

`Prefix/#이슈번호-설명` 형식이며, 설명은 kebab-case로 씁니다.

| Prefix | 설명 | 예시 |
| --- | --- | --- |
| `feat` | 새로운 기능 추가 | `feat/#10-login-api` |
| `fix` | 버그 수정 | `fix/#23-header-layout` |
| `docs` | 문서 수정 | `docs/#5-update-readme` |
| `style` | 코드 포맷팅 (로직 변경 없음) | `style/#12-format-code` |
| `refactor` | 코드 리팩토링 | `refactor/#30-user-service` |
| `test` | 테스트 코드 추가/수정 | `test/#15-login-test` |
| `chore` | 설정 파일, 패키지 매니저 등 | `chore/#2-setting-eslint` |
| `hotfix` | 긴급한 버그 수정 (운영 반영) | `hotfix/#99-payment-error` |
| `deploy` | 배포 관련 작업 | `deploy/#42-prod-release` |

### 커밋 메시지

```
type: Subject (#이슈번호)

Body (선택: 무엇을, 왜 변경했는지)

Footer (선택: Closes #이슈번호)
```

- 제목은 50자 이내를 권장합니다.
- 이슈 번호는 필요할 때만 적습니다.
- 태그는 소문자로 씁니다.

| 태그 | 설명 | 예시 |
| --- | --- | --- |
| `feat` | 새로운 기능 추가 | `feat: 회원가입 API 구현 (#10)` |
| `fix` | 버그 수정 | `fix: 로그인 토큰 만료 오류 수정 (#23)` |
| `docs` | 문서 수정 | `docs: API 명세서 업데이트 (#5)` |
| `style` | 코드 스타일 변경 | `style: 코드 포맷팅 적용 (#12)` |
| `refactor` | 리팩토링 (기능 변경 없음) | `refactor: 사용자 조회 로직 개선 (#30)` |
| `test` | 테스트 코드 추가 및 수정 | `test: 회원가입 성공 테스트 코드 작성 (#15)` |
| `chore` | 빌드 업무, 패키지 매니저 설정 등 | `chore: 라이브러리 버전 업데이트 (#2)` |
| `rename` | 파일 혹은 폴더명 수정/이동 | `rename: 이미지 경로 변경 (#8)` |
| `remove` | 파일 삭제 | `remove: 사용하지 않는 로고 삭제 (#9)` |
| `deploy` | 배포 관련 작업 | `deploy: v1.2.0 운영 배포` |

### 이슈

[이슈 템플릿](.github/ISSUE_TEMPLATE)(Setting / Feature / BugFix / Deploy) 중 하나를 골라 작성합니다. 제목은 템플릿의 머리말 뒤에 작업 내용을 이어 씁니다. (예: `✨ Feature - 소셜 로그인 기능 구현`)

### PR

[PR 템플릿](.github/PULL_REQUEST_TEMPLATE.md)에 맞춰 작성합니다.

- 제목: `[Prefix] 작업 내용 요약` (예: `[FEAT] 소셜 로그인 기능 구현`)
- 관련 이슈: `Closes #10`
- **최소 2명이 승인(Approve)해야 머지할 수 있습니다.**

## 코드 리뷰 규칙

피어 리뷰 담당자와 선착순 1명이 리뷰하고, CodeRabbit이 함께 리뷰합니다.

| 리뷰어 | 코드 작성자 |
| --- | --- |
| 동균 | 원정 |
| 원정 | 예원 |
| 예원 | 수연 |
| 수연 | 은우 |
| 은우 | 동균 |

리뷰 코멘트에는 중요도를 표시합니다. ([참고: 뱅크샐러드 코드 리뷰 문화](https://blog.banksalad.com/tech/banksalad-code-review-culture/))

| 태그 | 의미 | 리뷰 상태 | 작성자의 대응 |
| --- | --- | --- | --- |
| **P1** | 꼭 반영해주세요 | Request changes | 반영하거나, 합리적인 의견으로 리뷰어를 설득 |
| **P2** | 적극적으로 고려해주세요 | Request changes | 수용하거나, 어렵다면 의견을 들어 토론 |
| **P3** | 웬만하면 반영해 주세요 | Comment | 수용하거나, 반영하지 못하는 이유 또는 다음 반영 계획을 명시 |
| **P4** | 반영해도 좋고 넘어가도 좋습니다 | Approve | 고민해 보는 정도로 충분 |
| **P5** | 그냥 사소한 의견입니다 | Approve | 무시해도 무방 |
