package com.example.damai0213zjq.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传服务。
 */
public interface UploadService {

    String upload(MultipartFile file, String type);
}
