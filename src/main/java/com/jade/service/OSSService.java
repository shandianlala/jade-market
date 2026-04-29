package com.jade.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;
import com.aliyun.oss.model.PutObjectRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URL;
import java.util.Date;
import java.util.UUID;

@Service
public class OSSService {
    
    @Autowired
    private OSS ossClient;
    
    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;
    
    public String uploadImage(MultipartFile file) throws IOException {
        String fileName = generateFileName(file.getOriginalFilename());
        
        PutObjectRequest putObjectRequest = new PutObjectRequest(
            bucketName, fileName, file.getInputStream());
        
        ossClient.putObject(putObjectRequest);

        GeneratePresignedUrlRequest generatePresignedUrlRequest = new GeneratePresignedUrlRequest(bucketName, fileName);
        generatePresignedUrlRequest.setExpiration(new Date(System.currentTimeMillis() + 3600 * 1000));
        URL generatePresignedUrl = ossClient.generatePresignedUrl(generatePresignedUrlRequest);
        String presignedUrlString = generatePresignedUrl.toString();
        presignedUrlString = presignedUrlString.replace("http://", "https://");
        return presignedUrlString;
    }
    
    private String generateFileName(String originalFileName) {
        String extension = "";
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        }
        return "images/" + UUID.randomUUID() + extension;
    }
    
    public void deleteImage(String imageUrl) {
        if (imageUrl != null && imageUrl.contains(bucketName + ".")) {
            String fileName = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
            ossClient.deleteObject(bucketName, "images/" + fileName);
        }
    }
}