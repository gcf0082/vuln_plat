package com.vulnplanet.dto.attachment;

import org.springframework.web.multipart.MultipartFile;

public class UploadAttachmentRequest {
    
    private Long vulnerabilityId;
    private MultipartFile file;
    
    public Long getVulnerabilityId() { return vulnerabilityId; }
    public void setVulnerabilityId(Long vulnerabilityId) { this.vulnerabilityId = vulnerabilityId; }
    public MultipartFile getFile() { return file; }
    public void setFile(MultipartFile file) { this.file = file; }
}
