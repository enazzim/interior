package com.prodev.interior.config;

import com.prodev.interior.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

// "prod" 프로파일은 AWS 서버 배포(prod,web)와 데스크톱 앱 최초 실행(prod,desktop) 양쪽에서 함께 쓰인다.
// 데스크톱 앱은 최초 설치 시 시딩이 반드시 필요하므로, desktop 프로파일이 함께 있으면 예외적으로 허용하고
// 순수 서버 배포(prod 단독/prod,web)에서만 자동 재시딩을 막는다.
@Component
@RequiredArgsConstructor
@Profile("!prod | desktop")
public class DummyDataLoader implements CommandLineRunner {

    private final CompanyRepository companyRepository;
    private final DataSource dataSource;

    @Override
    public void run(String... args) throws Exception {
        // DB에 이미 데이터가 있으면 시드 쿼리 주입 전면 스킵!
        if (companyRepository.count() > 0) {
            System.out.println("ℹ️ [SYSTEM] DB에 이미 기존 데이터가 존재하여 SQL 시드 주입을 안전하게 스킵(Skip)합니다.");
            return;
        }

        // DB가 완전히 비어있는 극초기 1회만 data.sql 시드 쿼리 직접 실행
        System.out.println("🌱 [SYSTEM] DB가 빈 상태입니다. data.sql 기초 마스터 시드 쿼리를 직접 실행합니다...");
        try {
            ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
            populator.addScript(new ClassPathResource("data.sql"));
            populator.execute(dataSource);
            System.out.println("✅ [SYSTEM] data.sql 시드 쿼리 주입이 성공적으로 완료되었습니다!");
        } catch (Exception e) {
            System.err.println("⚠️ [SYSTEM] data.sql 시드 실행 중 안내: " + e.getMessage());
        }
    }
}
