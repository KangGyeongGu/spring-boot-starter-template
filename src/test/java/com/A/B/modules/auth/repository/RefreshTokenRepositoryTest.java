package com.A.B.modules.auth.repository;

import com.A.B.config.JpaConfig;
import com.A.B.modules.auth.domain.Member;
import com.A.B.modules.auth.domain.RefreshToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@Import(JpaConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Tag("integration")
@ActiveProfiles("local")
class RefreshTokenRepositoryTest {

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private MemberRepository memberRepository;

    private Long memberId;
    private Long otherMemberId;

    @BeforeEach
    void seedMembers() {
        memberId = memberRepository.save(Member.create(null, "member")).getId();
        otherMemberId = memberRepository.save(Member.create(null, "other")).getId();
    }

    private Instant future() {
        return Instant.now().plusSeconds(3600);
    }

    @Test
    void saveAndFindByTokenHash() {
        refreshTokenRepository.save(RefreshToken.create(memberId, "hash-1", future()));

        assertThat(refreshTokenRepository.findByTokenHash("hash-1")).isPresent();
        assertThat(refreshTokenRepository.findByTokenHash("missing")).isEmpty();
    }

    @Test
    void deleteByTokenHash() {
        refreshTokenRepository.save(RefreshToken.create(memberId, "hash-1", future()));

        refreshTokenRepository.deleteByTokenHash("hash-1");

        assertThat(refreshTokenRepository.findByTokenHash("hash-1")).isEmpty();
    }

    @Test
    void deleteByMemberId_removesOnlyThatMembersTokens() {
        refreshTokenRepository.save(RefreshToken.create(memberId, "hash-1", future()));
        refreshTokenRepository.save(RefreshToken.create(memberId, "hash-2", future()));
        refreshTokenRepository.save(RefreshToken.create(otherMemberId, "hash-3", future()));

        refreshTokenRepository.deleteByMemberId(memberId);

        assertThat(refreshTokenRepository.findByTokenHash("hash-1")).isEmpty();
        assertThat(refreshTokenRepository.findByTokenHash("hash-2")).isEmpty();
        assertThat(refreshTokenRepository.findByTokenHash("hash-3")).isPresent();
    }

    @Test
    void markUsed_secondCallReturnsZero() {
        refreshTokenRepository.save(RefreshToken.create(memberId, "hash-1", future()));

        assertThat(refreshTokenRepository.markUsed("hash-1", Instant.now())).isEqualTo(1);
        assertThat(refreshTokenRepository.markUsed("hash-1", Instant.now())).isZero();
    }

    @Test
    void deleteByExpiresAtBefore_removesExpiredOnly() {
        refreshTokenRepository.save(RefreshToken.create(memberId, "expired", Instant.now().minusSeconds(10)));
        refreshTokenRepository.save(RefreshToken.create(memberId, "fresh", future()));

        long removed = refreshTokenRepository.deleteByExpiresAtBefore(Instant.now());

        assertThat(removed).isEqualTo(1);
        assertThat(refreshTokenRepository.findByTokenHash("expired")).isEmpty();
        assertThat(refreshTokenRepository.findByTokenHash("fresh")).isPresent();
    }
}