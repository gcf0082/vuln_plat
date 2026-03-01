package com.vulnplanet.service;

import com.vulnplanet.dto.project.CreateProjectRequest;
import com.vulnplanet.dto.project.ProjectResponse;
import com.vulnplanet.dto.project.UpdateProjectRequest;
import com.vulnplanet.entity.Project;
import com.vulnplanet.exception.BusinessException;
import com.vulnplanet.repository.ProjectRepository;
import com.vulnplanet.repository.ProjectScopeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {
    
    @Mock
    private ProjectRepository projectRepository;
    
    @Mock
    private ProjectScopeRepository projectScopeRepository;
    
    @InjectMocks
    private ProjectService projectService;
    
    private Project testProject;
    
    @BeforeEach
    void setUp() {
        testProject = new Project();
        testProject.setId(1L);
        testProject.setName("Test Project");
        testProject.setDescription("Test Description");
        testProject.setActive(true);
    }
    
    @Test
    void test_getProjectById_success() {
        // given
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        
        // when
        ProjectResponse result = projectService.getProjectById(1L);
        
        // then
        assertNotNull(result);
        assertEquals("Test Project", result.getName());
        verify(projectRepository).findById(1L);
    }
    
    @Test
    void test_getProjectById_notFound() {
        // given
        when(projectRepository.findById(999L)).thenReturn(Optional.empty());
        
        // when & then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            projectService.getProjectById(999L);
        });
        assertEquals(404, exception.getCode());
        assertEquals("Project not found", exception.getMessage());
    }
    
    @Test
    void test_createProject_success() {
        // given
        CreateProjectRequest request = new CreateProjectRequest();
        request.setName("New Project");
        request.setDescription("New Description");
        
        Project savedProject = new Project();
        savedProject.setId(2L);
        savedProject.setName("New Project");
        savedProject.setDescription("New Description");
        savedProject.setActive(true);
        
        when(projectRepository.existsByName("New Project")).thenReturn(false);
        when(projectRepository.save(any(Project.class))).thenReturn(savedProject);
        when(projectRepository.findById(2L)).thenReturn(Optional.of(savedProject));
        
        // when
        ProjectResponse result = projectService.createProject(request);
        
        // then
        assertNotNull(result);
        assertEquals("New Project", result.getName());
        verify(projectRepository).save(any(Project.class));
    }
    
    @Test
    void test_createProject_duplicateName() {
        // given
        CreateProjectRequest request = new CreateProjectRequest();
        request.setName("Existing Project");
        
        when(projectRepository.existsByName("Existing Project")).thenReturn(true);
        
        // when & then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            projectService.createProject(request);
        });
        assertEquals(400, exception.getCode());
        assertEquals("Project name already exists", exception.getMessage());
    }
    
    @Test
    void test_updateProject_success() {
        // given
        UpdateProjectRequest request = new UpdateProjectRequest();
        request.setName("Updated Project");
        
        when(projectRepository.findById(1L)).thenReturn(Optional.of(testProject));
        when(projectRepository.existsByName("Updated Project")).thenReturn(false);
        when(projectRepository.save(any(Project.class))).thenReturn(testProject);
        
        // when
        ProjectResponse result = projectService.updateProject(1L, request);
        
        // then
        assertNotNull(result);
        assertEquals("Updated Project", result.getName());
        verify(projectRepository).save(testProject);
    }
    
    @Test
    void test_deleteProject_success() {
        // given
        when(projectRepository.existsById(1L)).thenReturn(true);
        
        // when
        projectService.deleteProject(1L);
        
        // then
        verify(projectRepository).deleteById(1L);
    }
    
    @Test
    void test_deleteProject_notFound() {
        // given
        when(projectRepository.existsById(999L)).thenReturn(false);
        
        // when & then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            projectService.deleteProject(999L);
        });
        assertEquals(404, exception.getCode());
    }
}
