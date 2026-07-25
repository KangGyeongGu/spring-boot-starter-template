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

## Configuration

전략에 따라 .env 주입 및 프로파일 토글 제어를 원칙으로 한다.

### toggles
| 키 | 값 | 동작 |
|---|---|---|
| `WEBSOCKET_ENABLED` | `true` / `false` | WebSocket. **미설정 시 켜짐**, 끄려면 `false` |
