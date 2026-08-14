package com.prodev.interior.repository;
import com.prodev.interior.domain.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    // N+1 방지: 전체 목록 조회 시 거래처(clientVendor)를 한 번에 함께 로딩
    @Query("SELECT p FROM Project p LEFT JOIN FETCH p.clientVendor")
    List<Project> findAllWithClientVendor();
}
