package com.vulnplanet.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {
    
    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;
    
    @Value("${app.upload.max-size:10485760}")
    private long maxFileSize;
    
    @Value("${app.upload.allowed-types:image/png,image/jpeg,image/gif,application/pdf,text/plain,application/zip,application/x-zip-compressed}")
    private String[] allowedTypes;
    
    @PostConstruct
    public void init() {
        try {
            // 使用绝对路径
            String absoluteUploadDir = uploadDir.startsWith(".") 
                ? System.getProperty("user.dir") + uploadDir.substring(1) 
                : uploadDir;
            Path path = Paths.get(absoluteUploadDir);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                System.out.println("创建上传目录：" + path);
            }
            
            // 创建临时目录
            Path tempPath = Paths.get(absoluteUploadDir, "temp");
            if (!Files.exists(tempPath)) {
                Files.createDirectories(tempPath);
                System.out.println("创建临时上传目录：" + tempPath);
            }
        } catch (IOException e) {
            throw new RuntimeException("无法创建上传目录：" + e.getMessage(), e);
        }
    }
    
    public StoredFile saveFile(MultipartFile file, String subDir) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        
        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("文件大小超过限制（最大 10MB）");
        }
        
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        
        String contentType = file.getContentType();
        if (contentType != null && !isAllowedType(contentType)) {
            throw new IllegalArgumentException("不支持的文件类型：" + contentType);
        }
        
        String extension = getFileExtension(originalName);
        String newFilename = UUID.randomUUID().toString() + extension;
        
        Path subDirPath = Paths.get(uploadDir.startsWith(".") 
            ? System.getProperty("user.dir") + uploadDir.substring(1) 
            : uploadDir, subDir);
        if (!Files.exists(subDirPath)) {
            Files.createDirectories(subDirPath);
        }
        
        Path filePath = subDirPath.resolve(newFilename);
        file.transferTo(filePath.toFile());
        
        StoredFile storedFile = new StoredFile();
        storedFile.setFilename(newFilename);
        storedFile.setOriginalName(originalName);
        storedFile.setFileType(contentType != null ? contentType : "application/octet-stream");
        storedFile.setFileSize(file.getSize());
        storedFile.setFilePath("/uploads/" + subDir + "/" + newFilename);
        
        return storedFile;
    }
    
    public void deleteFile(String filename, String subDir) throws IOException {
        Path uploadPath = Paths.get(uploadDir.startsWith(".") 
            ? System.getProperty("user.dir") + uploadDir.substring(1) 
            : uploadDir);
        Path filePath = uploadPath.resolve(subDir).resolve(filename);
        if (Files.exists(filePath)) {
            Files.delete(filePath);
        }
    }
    
    private boolean isAllowedType(String contentType) {
        for (String allowed : allowedTypes) {
            if (allowed.equalsIgnoreCase(contentType)) {
                return true;
            }
        }
        return false;
    }
    
    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot > 0) {
            return filename.substring(lastDot).toLowerCase();
        }
        return "";
    }
    
    public static class StoredFile {
        private String filename;
        private String originalName;
        private String fileType;
        private Long fileSize;
        private String filePath;
        
        public String getFilename() { return filename; }
        public void setFilename(String filename) { this.filename = filename; }
        public String getOriginalName() { return originalName; }
        public void setOriginalName(String originalName) { this.originalName = originalName; }
        public String getFileType() { return fileType; }
        public void setFileType(String fileType) { this.fileType = fileType; }
        public Long getFileSize() { return fileSize; }
        public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
        public String getFilePath() { return filePath; }
        public void setFilePath(String filePath) { this.filePath = filePath; }
    }
}
