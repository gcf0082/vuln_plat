package com.vulnplanet.repository;

import com.vulnplanet.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    Page<Project> findByActiveTrue(Pageable pageable);
    
    boolean existsByName(String name);
    
    long countByStatus(String status);
}
