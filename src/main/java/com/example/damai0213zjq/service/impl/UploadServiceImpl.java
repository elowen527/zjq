package com.example.damai0213zjq.service.impl;

import com.example.damai0213zjq.exception.BusinessException;
import com.example.damai0213zjq.service.UploadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

/**
 * 文件上传服务实现：类型与大小校验、UUID 重命名、本地存储。
 */
@Slf4j
@Service
public class UploadServiceImpl implements UploadService {

    private static final long MAX_SIZE = 5 * 1024 * 1024L;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    @Override
    public String upload(MultipartFile file, String type) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的图片");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new BusinessException("上传图片不能超过 5MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("只允许上传图片文件");
        }
        String originalFilename = StringUtils.cleanPath(
                file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        String extension = StringUtils.getFilenameExtension(originalFilename);
        if (extension == null || !ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new BusinessException("仅支持 jpg、jpeg、png、gif、webp 格式");
        }

        String subDir = "banner".equalsIgnoreCase(type) ? "banner" : "box";
        String filename = UUID.randomUUID().toString().replace("-", "") + "." + extension.toLowerCase();
        try {
            Path directory = Paths.get(uploadDir, subDir).toAbsolutePath().normalize();
            Files.createDirectories(directory);
            file.transferTo(directory.resolve(filename).toFile());
        } catch (Exception e) {
            log.error("图片保存失败", e);
            throw new BusinessException(500, "图片保存失败，请稍后重试");
        }
        String url = "/uploads/" + subDir + "/" + filename;
        log.info("图片上传成功：{}", url);
        return url;
    }
}
