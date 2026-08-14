package com.prodev.interior.repository;

import com.prodev.interior.domain.CommonCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CommonCodeRepository extends JpaRepository<CommonCode, Long> {
    List<CommonCode> findByCodeGroupOrderBySortOrderAsc(String codeGroup);
    List<CommonCode> findAllByOrderByCodeGroupAscSortOrderAsc();
}
