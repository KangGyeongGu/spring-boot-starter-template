# (CORE) Spring Boot Starter Template

공통 응답·예외, 보안·JWT, WebSocket 포함 Spring Boot 스타터

</br>

## Coverage

> [Wiki](https://github.com/KangGyeongGu/spring-boot-starter-template/wiki)

- **공통 인프라**
- **보안 · JWT**
- **WebSocket(STOMP)**
- **테스트 체계**

</br>

## Stack
- Spring Boot 3.5.16
- Java 21
- Gradle
- PostgreSQL
- Flyway
- Spring Security 
- JWT(jjwt 0.12)
- Spring Data JPA
- WebSocket STOMP

</br>

## Getting Started

| # | 대상 | 변경 | 방법 |
|---|---|---|---|
| 1 | 패키지 `com.A.B` | 새 패키지 | IDE 리팩터링 |
| 2 | 진입점 `BApplication` | 새 이름 | IDE 리팩터링 |
| 3 | `settings.gradle` 의 `rootProject.name` | 새 프로젝트명 | 수기 |
| 4 | `build.gradle` 의 `group` | 새 패키지 | 수기 |
| 5 | `ApiResponseAdvice` 의 `@RestControllerAdvice(basePackages = "com.A.B")` | 새 패키지 | 수기 |
| 7 | `scripts/local/docker-compose.yml` 의 `container_name` · `POSTGRES_DB` · `POSTGRES_USER` · healthcheck | 새 프로젝트명 | 수기 |

</br>

## Configuration

추후 기능 확장 등에 따라 유지하되 초기 스프린트에서 사용하지 않는 경우 `.env` 설정 토글 방식으로 빈 등록에서 제외한다.

| 키 | 값 | 동작                                                                                                |
|---|---|---------------------------------------------------------------------------------------------------|
| `WEBSOCKET_ENABLED` | `true` / `false` | WebSocket. 명시적으로 `true` 여야 활성                                                                               |

</br>

## Removal

사용하지 않는 기능은 아래 목록 삭제로 제거한다.

### WebSocket

| 대상 | 위치 |
|---|---|
| 코드 | `src/main/java/**/websocket/` 전체 |
| 테스트 | `src/test/java/**/websocket/` 전체 |
| 의존성 | `build.gradle` 의 `spring-boot-starter-websocket` |
| 설정 | `application.yml` 의 `app.websocket` · `.env` 의 `WEBSOCKET_ENABLED` |

