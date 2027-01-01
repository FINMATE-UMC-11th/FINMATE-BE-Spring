package com.finmate.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * BaseEntity의 createdAt, updatedAt 자동 기록을 켠다.
 * 메인 클래스가 아닌 별도 설정으로 둬서 슬라이스 테스트에 영향을 주지 않는다.
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}
