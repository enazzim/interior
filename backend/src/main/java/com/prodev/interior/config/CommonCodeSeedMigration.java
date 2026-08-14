package com.prodev.interior.config;

import com.prodev.interior.domain.CommonCode;
import com.prodev.interior.repository.CommonCodeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// 견적 추가경비 공통코드(EST_EXTRA_COST_TYPE) 기본 6종 1회성 시드.
// data.sql은 DB가 완전히 비어있을 때만 실행되므로, 이미 회사/자재 등 기존 데이터가 있던 DB에는
// 이번에 새로 추가된 common_codes 테이블이 빈 채로 남는다. 여기서 별도로 채워준다.
// 이미 한 건이라도 존재하면 아무 것도 하지 않으므로 매 부팅마다 실행해도 안전(멱등)하다.
@Slf4j
@Component
@RequiredArgsConstructor
public class CommonCodeSeedMigration implements CommandLineRunner {

    private final CommonCodeRepository commonCodeRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (commonCodeRepository.count() > 0) {
            return;
        }
        List<CommonCode> defaults = List.of(
                CommonCode.builder().codeGroup("EST_EXTRA_COST_TYPE").codeKey("DEMOLITION").codeValue("철거비").sortOrder(1).vatApplicable(false).build(),
                CommonCode.builder().codeGroup("EST_EXTRA_COST_TYPE").codeKey("TRANSPORT").codeValue("운반비").sortOrder(2).vatApplicable(false).build(),
                CommonCode.builder().codeGroup("EST_EXTRA_COST_TYPE").codeKey("PROTECTION").codeValue("양생(보양)비").sortOrder(3).vatApplicable(false).build(),
                CommonCode.builder().codeGroup("EST_EXTRA_COST_TYPE").codeKey("FACILITY").codeValue("설비비").sortOrder(4).vatApplicable(false).build(),
                CommonCode.builder().codeGroup("EST_EXTRA_COST_TYPE").codeKey("OVERHEAD").codeValue("제경비").sortOrder(5).vatApplicable(false).build(),
                CommonCode.builder().codeGroup("EST_EXTRA_COST_TYPE").codeKey("PROFIT").codeValue("이윤").sortOrder(6).vatApplicable(false).build()
        );
        commonCodeRepository.saveAll(defaults);
        log.info("[SYSTEM] 공통코드(EST_EXTRA_COST_TYPE) 기본 6종을 시드했습니다.");
    }
}
