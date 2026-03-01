package com.vulnplanet.service;

import com.vulnplanet.dto.attachment.AttachmentDTO;
import com.vulnplanet.entity.User;
import com.vulnplanet.entity.Vulnerability;
import com.vulnplanet.entity.VulnerabilityAttachment;
import com.vulnplanet.exception.ResourceNotFoundException;
import com.vulnplanet.repository.UserRepository;
import com.vulnplanet.repository.VulnerabilityAttachmentRepository;
import com.vulnplanet.repository.VulnerabilityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AttachmentService {
    
    private final VulnerabilityAttachmentRepository attachmentRepository;
    private final VulnerabilityRepository vulnerabilityRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    
    public AttachmentService(
            VulnerabilityAttachmentRepository attachmentRepository,
            VulnerabilityRepository vulnerabilityRepository,
            UserRepository userRepository,
            FileStorageService fileStorageService) {
        this.attachmentRepository = attachmentRepository;
        this.vulnerabilityRepository = vulnerabilityRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }
    
    @Transactional
    public AttachmentDTO uploadAttachment(Long vulnerabilityId, MultipartFile file, Long uploadedBy) {
        User user = userRepository.findById(uploadedBy)
            .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));
        
        try {
            // 如果没有指定 vulnerabilityId，先保存到临时目录
            String subDir = vulnerabilityId != null 
                ? "vulnerabilities/" + vulnerabilityId 
                : "temp/" + uploadedBy;
            
            FileStorageService.StoredFile storedFile = fileStorageService.saveFile(file, subDir);
            
            VulnerabilityAttachment attachment = new VulnerabilityAttachment();
            
            // 如果指定了 vulnerabilityId，立即关联
            if (vulnerabilityId != null) {
                Vulnerability vulnerability = vulnerabilityRepository.findById(vulnerabilityId)
                    .orElseThrow(() -> new ResourceNotFoundException("漏洞不存在"));
                attachment.setVulnerability(vulnerability);
            }
            
            attachment.setFilename(storedFile.getFilename());
            attachment.setOriginalName(storedFile.getOriginalName());
            attachment.setFileType(storedFile.getFileType());
            attachment.setFileSize(storedFile.getFileSize());
            attachment.setFileUrl(storedFile.getFilePath());
            attachment.setUploadedBy(user);
            
            VulnerabilityAttachment saved = attachmentRepository.save(attachment);
            return mapToDTO(saved);
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败：" + e.getMessage(), e);
        }
    }
    
    @Transactional
    public List<AttachmentDTO> linkAttachmentsToVulnerability(Long vulnerabilityId, List<Long> attachmentIds) {
        if (attachmentIds == null || attachmentIds.isEmpty()) {
            return List.of();
        }
        
        Vulnerability vulnerability = vulnerabilityRepository.findById(vulnerabilityId)
            .orElseThrow(() -> new ResourceNotFoundException("漏洞不存在"));
        
        List<VulnerabilityAttachment> attachments = attachmentRepository.findAllById(attachmentIds);
        List<AttachmentDTO> result = new ArrayList<>();
        
        for (VulnerabilityAttachment attachment : attachments) {
            // 只关联未关联漏洞的附件（临时附件）
            if (attachment.getVulnerability() == null) {
                attachment.setVulnerability(vulnerability);
                VulnerabilityAttachment saved = attachmentRepository.save(attachment);
                result.add(mapToDTO(saved));
            }
        }
        
        return result;
    }
    
    public List<AttachmentDTO> getAttachmentsByVulnerability(Long vulnerabilityId) {
        return attachmentRepository.findByVulnerabilityId(vulnerabilityId)
            .stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    @Transactional
    public void deleteAttachment(Long id) {
        VulnerabilityAttachment attachment = attachmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("附件不存在"));
        
        try {
            fileStorageService.deleteFile(attachment.getFilename(), 
                "vulnerabilities/" + attachment.getVulnerability().getId());
        } catch (IOException e) {
            throw new RuntimeException("删除文件失败：" + e.getMessage(), e);
        }
        
        attachmentRepository.delete(attachment);
    }
    
    @Transactional
    public void deleteAllByVulnerability(Long vulnerabilityId) {
        List<VulnerabilityAttachment> attachments = attachmentRepository.findByVulnerabilityId(vulnerabilityId);
        for (VulnerabilityAttachment attachment : attachments) {
            try {
                fileStorageService.deleteFile(attachment.getFilename(), 
                    "vulnerabilities/" + vulnerabilityId);
            } catch (IOException e) {
                throw new RuntimeException("删除文件失败：" + e.getMessage(), e);
            }
        }
        attachmentRepository.deleteByVulnerabilityId(vulnerabilityId);
    }
    
    private AttachmentDTO mapToDTO(VulnerabilityAttachment attachment) {
        AttachmentDTO dto = new AttachmentDTO();
        dto.setId(attachment.getId());
        dto.setFilename(attachment.getFilename());
        dto.setOriginalName(attachment.getOriginalName());
        dto.setFileType(attachment.getFileType());
        dto.setFileSize(attachment.getFileSize());
        dto.setFileUrl(attachment.getFileUrl());
        dto.setUploadedBy(attachment.getUploadedBy().getId());
        dto.setUploadedAt(attachment.getUploadedAt());
        return dto;
    }
}
