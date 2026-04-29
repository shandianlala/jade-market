package com.jade.controller;

import com.jade.dto.ResultDO;
import com.jade.service.OSSService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/upload")
@Tag(name = "文件上传接口", description = "文件上传和管理相关接口")
public class FileUploadController {
    
    @Autowired
    private OSSService ossService;
    
    @PostMapping(value = "/image", consumes = "multipart/form-data")
    @Operation(summary = "上传图片", description = "上传图片文件到OSS存储")
    public ResponseEntity<ResultDO<String>> uploadImage(
            @Parameter(description = "图片文件", required = true)
            @RequestParam("file") MultipartFile file) {
        try {
            String imageUrl = ossService.uploadImage(file);
            return ResponseEntity.ok(ResultDO.success(imageUrl));
        } catch (IOException e) {
            return ResponseEntity.badRequest().body(ResultDO.failure("文件上传失败"));
        }
    }
    
//    @DeleteMapping("/image")
//    @Operation(summary = "删除图片", description = "从OSS存储中删除指定图片")
//    public ResponseEntity<ResultDO<Void>> deleteImage(
//            @Parameter(description = "图片URL", required = true)
//            @RequestParam String imageUrl) {
//        ossService.deleteImage(imageUrl);
//        return ResponseEntity.ok(ResultDO.success(null));
//    }
}