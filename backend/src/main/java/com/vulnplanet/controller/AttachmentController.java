package com.vulnplanet.controller;

import com.vulnplanet.dto.ApiResponse;
import com.vulnplanet.dto.attachment.AttachmentDTO;
import com.vulnplanet.service.AttachmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/attachments")
public class AttachmentController {
    
    private final AttachmentService attachmentService;
    
    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }
    
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<AttachmentDTO>> uploadAttachment(
            @RequestParam(value = "vulnerabilityId", required = false) Long vulnerabilityId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "uploadedBy", defaultValue = "3") Long uploadedBy) {
        AttachmentDTO attachment = attachmentService.uploadAttachment(vulnerabilityId, file, uploadedBy);
        return ResponseEntity.ok(ApiResponse.success(attachment, "附件上传成功"));
    }
    
    @PostMapping("/link")
    public ResponseEntity<ApiResponse<List<AttachmentDTO>>> linkAttachmentsToVulnerability(
            @RequestParam Long vulnerabilityId,
            @RequestBody List<Long> attachmentIds) {
        List<AttachmentDTO> attachments = attachmentService.linkAttachmentsToVulnerability(vulnerabilityId, attachmentIds);
        return ResponseEntity.ok(ApiResponse.success(attachments, "附件关联成功"));
    }
    
    @GetMapping("/vulnerability/{vulnerabilityId}")
    public ResponseEntity<ApiResponse<List<AttachmentDTO>>> getAttachmentsByVulnerability(
            @PathVariable Long vulnerabilityId) {
        List<AttachmentDTO> attachments = attachmentService.getAttachmentsByVulnerability(vulnerabilityId);
        return ResponseEntity.ok(ApiResponse.success(attachments));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAttachment(@PathVariable Long id) {
        attachmentService.deleteAttachment(id);
        return ResponseEntity.ok(ApiResponse.success(null, "附件删除成功"));
    }
}
