package com.A.B.support;

import com.A.B.config.JpaConfig;
import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * 영속 계층(리포지토리) 슬라이스 통합 테스트의 공통 토대.
 *
 * <p>쿼리·엔티티 매핑·DB 제약을 검증할 때 상속한다. {@code @DataJpaTest} 가 각 테스트를
 * 트랜잭션으로 감싸 끝에 롤백하므로(Spring 공식 기본) 별도 정리가 필요 없다.
 *
 * <p>기본값인 임베디드 DB 대체를 끄고({@code replace = NONE}) 실 PostgreSQL + Flyway 에 붙여
 * 매핑·제약·마이그레이션까지 실제로 검증한다. 슬라이스는 일반 {@code @Configuration} 을 로드하지
 * 않으므로 Auditing 설정({@link JpaConfig})을 명시로 포함한다.
 *
 * <p>여러 HTTP 요청에 걸친 풀스택 플로우는 이 베이스가 아니라
 * {@link IntegrationTestSupport} 를 상속한다.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaConfig.class)
@Tag("integration")
@ActiveProfiles("local")
public abstract class RepositoryTestSupport {
}
