package com.prodev.interior.config;

import com.prodev.interior.repository.MaterialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// 자재/노무 항목별 VAT 과세 여부(vatApplicable) 필드 도입에 따른 1회성 데이터 백필.
// 기존에 등록된 자재는 자재비=과세(true), 노무비=비과세(false)로 채워 기존 견적 계산 결과를 그대로 보존한다.
// vatApplicable이 이미 채워진 행은 건드리지 않으므로 매 부팅마다 실행해도 안전(멱등)하다.
@Slf4j
@Component
@RequiredArgsConstructor
public class VatApplicableMigration implements CommandLineRunner {

    private final MaterialRepository materialRepository;

    @Override
    @Transactional
    public void run(String... args) {
        int updated = materialRepository.backfillVatApplicable();
        if (updated > 0) {
            log.info("[SYSTEM] vatApplicable 마이그레이션: 자재 {}건의 VAT 과세 여부를 itemType 기준으로 백필했습니다.", updated);
        }
    }
}
