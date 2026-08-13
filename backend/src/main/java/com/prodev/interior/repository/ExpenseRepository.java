package com.prodev.interior.repository;

import com.prodev.interior.domain.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByProjectProjectIdOrderByExpenseDateDesc(Long projectId);
    void deleteByProjectProjectId(Long projectId);

    // N+1 방지: 프로젝트 목록 응답 시 필요한 process/vendor 이름까지 한 번에 로딩
    @Query("SELECT e FROM Expense e LEFT JOIN FETCH e.process LEFT JOIN FETCH e.vendor " +
           "WHERE e.project.projectId = :projectId ORDER BY e.expenseDate DESC")
    List<Expense> findByProjectIdWithDetails(@Param("projectId") Long projectId);

    // N+1 방지: 여러 현장의 지출 내역을 한 번의 쿼리로 조회
    List<Expense> findByProjectProjectIdIn(List<Long> projectIds);

    // N+1 방지: 대시보드 집계용 - 전체 지출을 공정/거래처와 함께 한 번에 로딩
    @Query("SELECT e FROM Expense e LEFT JOIN FETCH e.process LEFT JOIN FETCH e.vendor")
    List<Expense> findAllWithProcessAndVendor();
}
