package com.prodev.interior.service;

import com.prodev.interior.domain.CommonCode;
import com.prodev.interior.dto.CommonCodeDTO;
import com.prodev.interior.repository.CommonCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommonCodeService {

    private final CommonCodeRepository commonCodeRepository;

    public List<CommonCode> getAllCommonCodes() {
        return commonCodeRepository.findAllByOrderByCodeGroupAscSortOrderAsc();
    }

    public List<CommonCode> getCommonCodesByGroup(String codeGroup) {
        return commonCodeRepository.findByCodeGroupOrderBySortOrderAsc(codeGroup);
    }

    public CommonCode getCommonCodeById(Long codeId) {
        return commonCodeRepository.findById(codeId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid common code ID: " + codeId));
    }

    @Transactional
    public CommonCode createCommonCode(CommonCodeDTO dto) {
        CommonCode commonCode = CommonCode.builder()
                .codeGroup(dto.getCodeGroup())
                .codeKey(dto.getCodeKey())
                .codeValue(dto.getCodeValue())
                .sortOrder(dto.getSortOrder())
                .vatApplicable(dto.getVatApplicable())
                .build();
        return commonCodeRepository.save(commonCode);
    }

    @Transactional
    public CommonCode updateCommonCode(Long codeId, CommonCodeDTO dto) {
        CommonCode commonCode = getCommonCodeById(codeId);
        commonCode.updateCode(dto.getCodeGroup(), dto.getCodeKey(), dto.getCodeValue(), dto.getSortOrder(), dto.getVatApplicable());
        return commonCode;
    }

    @Transactional
    public void deleteCommonCode(Long codeId) {
        CommonCode commonCode = getCommonCodeById(codeId);
        commonCodeRepository.delete(commonCode);
    }
}
