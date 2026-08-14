package com.prodev.interior.repository;
import com.prodev.interior.domain.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {
    // N+1 방지: 목록 응답이 process.processName까지 필요하므로 함께 로딩
    @Query("SELECT m FROM Material m LEFT JOIN FETCH m.process")
    List<Material> findAllWithProcess();

    // 마이그레이션: vatApplicable이 비어있는 기존 행을 itemType 기준으로 1회성 백필
    @Modifying
    @Query("UPDATE Material m SET m.vatApplicable = CASE WHEN m.itemType = com.prodev.interior.domain.ItemType.MATERIAL THEN true ELSE false END WHERE m.vatApplicable IS NULL")
    int backfillVatApplicable();
}
