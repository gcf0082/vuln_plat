package com.vulnplanet.service;

import com.vulnplanet.dto.PageResponse;
import com.vulnplanet.dto.project.CreateProjectRequest;
import com.vulnplanet.dto.project.ProjectResponse;
import com.vulnplanet.dto.project.UpdateProjectRequest;
import com.vulnplanet.entity.Project;
import com.vulnplanet.entity.ProjectScope;
import com.vulnplanet.exception.BusinessException;
import com.vulnplanet.repository.ProjectRepository;
import com.vulnplanet.repository.ProjectScopeRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProjectService {
    
    private final ProjectRepository projectRepository;
    private final ProjectScopeRepository projectScopeRepository;
    
    public ProjectService(ProjectRepository projectRepository, ProjectScopeRepository projectScopeRepository) {
        this.projectRepository = projectRepository;
        this.projectScopeRepository = projectScopeRepository;
    }
    
    @Transactional(readOnly = true)
    public PageResponse<ProjectResponse> getProjects(int page, int size, String sort, String order) {
        Sort.Direction direction = "asc".equalsIgnoreCase(order) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sortSpec = Sort.by(direction, sort != null ? sort : "createdAt");
        Pageable pageable = PageRequest.of(page, size, sortSpec);
        
        org.springframework.data.domain.Page<Project> projectPage = projectRepository.findByActiveTrue(pageable);
        org.springframework.data.domain.Page<ProjectResponse> responsePage = projectPage.map(this::toResponse);
        return PageResponse.of(responsePage);
    }
    
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) {
        Project project = projectRepository.findById(id)
            .orElseThrow(() -> new BusinessException(404, "Project not found"));
        return toResponse(project);
    }
    
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (projectRepository.existsByName(request.getName())) {
            throw new BusinessException(400, "Project name already exists");
        }
        
        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setLogoUrl(request.getLogoUrl());
        project.setActive(true);
        
        Project saved = projectRepository.save(project);
        
        if (request.getScopes() != null) {
            for (CreateProjectRequest.ScopeRequest scopeReq : request.getScopes()) {
                ProjectScope scope = new ProjectScope();
                scope.setProject(saved);
                scope.setTarget(scopeReq.getTarget());
                scope.setType(scopeReq.getType());
                scope.setRemark(scopeReq.getRemark());
                projectScopeRepository.save(scope);
            }
        }
        
        return getProjectById(saved.getId());
    }
    
    public ProjectResponse updateProject(Long id, UpdateProjectRequest request) {
        Project project = projectRepository.findById(id)
            .orElseThrow(() -> new BusinessException(404, "Project not found"));
        
        if (request.getName() != null) {
            if (!project.getName().equals(request.getName()) && 
                projectRepository.existsByName(request.getName())) {
                throw new BusinessException(400, "Project name already exists");
            }
            project.setName(request.getName());
        }
        
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        
        if (request.getLogoUrl() != null) {
            project.setLogoUrl(request.getLogoUrl());
        }
        
        if (request.getActive() != null) {
            project.setActive(request.getActive());
        }
        
        Project updated = projectRepository.save(project);
        return getProjectById(updated.getId());
    }
    
    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new BusinessException(404, "Project not found");
        }
        projectRepository.deleteById(id);
    }
    
    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setId(project.getId());
        response.setName(project.getName());
        response.setDescription(project.getDescription());
        response.setLogoUrl(project.getLogoUrl());
        response.setActive(project.getActive());
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());
        
        var scopes = projectScopeRepository.findByProjectId(project.getId());
        response.setScopes(scopes.stream().map(scope -> {
            ProjectResponse.ScopeResponse scopeResponse = new ProjectResponse.ScopeResponse();
            scopeResponse.setId(scope.getId());
            scopeResponse.setTarget(scope.getTarget());
            scopeResponse.setType(scope.getType());
            scopeResponse.setRemark(scope.getRemark());
            return scopeResponse;
        }).toList());
        
        return response;
    }
}
