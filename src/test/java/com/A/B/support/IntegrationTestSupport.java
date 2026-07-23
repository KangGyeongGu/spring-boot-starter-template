package com.A.B.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 실 DB 에 커밋이 발생하는 풀컨텍스트 통합 테스트의 공통 토대.
 *
 * <p>여러 HTTP 요청에 걸친 종단(E2E) 플로우 — 요청 사이의 커밋 경계 자체가 검증 대상인 경우
 * (로그인→재발급→회전→재사용 탐지, 탈퇴 등) — 에 상속한다. 단일 요청·읽기전용·서비스단 검증만
 * 필요하면 이 베이스 대신 {@code @Transactional} 롤백이나 슬라이스({@link RepositoryTestSupport})로 충분하다.
 *
 * <p>격리에 {@code @Transactional} 롤백을 쓰지 않는 이유: 이 테스트들은 각 요청이 실제로 커밋되는
 * 것을 검증하는데(예: 재사용 탐지 시 토큰 폐기는 401 응답에도 살아남아야 한다), 테스트를 하나의
 * 트랜잭션으로 감싸면 아무것도 커밋되지 않아 그 성질을 증명할 수 없다. 대신 각 테스트 전
 * {@link DatabaseCleanup} 으로 전 테이블을 비워 상태 독립을 보장한다.
 * ({@code @BeforeEach} 로 두어 이전 실행이 남긴 데이터·중단된 실행에도 클린 상태에서 시작한다.)
 */
@SpringBootTest
@AutoConfigureMockMvc
@Tag("integration")
@ActiveProfiles("local")
@Import(DatabaseCleanup.class)
public abstract class IntegrationTestSupport {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    private DatabaseCleanup databaseCleanup;

    @BeforeEach
    void cleanDatabase() {
        databaseCleanup.execute();
    }
}
