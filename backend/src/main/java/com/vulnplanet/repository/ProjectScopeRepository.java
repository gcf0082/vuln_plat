package com.vulnplanet.repository;

import com.vulnplanet.entity.ProjectScope;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectScopeRepository extends JpaRepository<ProjectScope, Long> {
    List<ProjectScope> findByProjectId(Long projectId);
    
    void deleteByProjectId(Long projectId);
}
