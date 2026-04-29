package com.jade.util;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
@Component
public class OSSPresignedUrlUtil implements InitializingBean {

    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${aliyun.oss.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.oss.access-key-secret}")
    private String accessKeySecret;

    // 添加自定义域名配置
    @Value("${aliyun.oss.custom-domain:}")
    private String customDomain;

    private OSS ossClient;

    @Override
    public void afterPropertiesSet() throws Exception {
        ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

    }

    public String generatePresignedUrl(String bucket, String objectKey) {

        try {
            // 设置URL过期时间为1小时
            Date expiration = new Date(System.currentTimeMillis() + 3600 * 1000);
            
            GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(bucket, objectKey);
            request.setExpiration(expiration);
            
            URL url = ossClient.generatePresignedUrl(request);

            // 如果配置了自定义域名，则替换URL中的域名部分
//            if (customDomain != null && !customDomain.isEmpty()) {
//                String originalUrl = url.toString();
//                // 将默认域名替换为自定义域名
//                String customUrl = originalUrl.replaceFirst("https?://[^/]+", customDomain);
//                return customUrl;
//            }
            String presignedUrlString = url.toString();
            presignedUrlString = presignedUrlString.replace("http://", "https://");

            return presignedUrlString;
        } catch (Exception e) {
            log.error("generatePresignedUrl error", e);
            return null;
        }
    }


    public String generatePresignedUrlV2(String bucket, String objectKey) {
        // 设置URL过期时间为1小时
        Date expiration = new Date(System.currentTimeMillis() + 3600 * 1000);
        GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(bucket, objectKey);
        request.setExpiration(expiration);
        URL url = ossClient.generatePresignedUrl(request);
        return url.toString();
    }

    public List<String> generatePresignedUrlsFromMetadata(String ossMetadataJson) {
        if (ossMetadataJson == null || ossMetadataJson.trim().isEmpty()) {
            return new ArrayList<>();
        }

        List<String> presignedUrls = new ArrayList<>();
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode metadataArray = objectMapper.readTree(ossMetadataJson);
            if (metadataArray.isArray()) {
                for (JsonNode metadata : metadataArray) {
                    String bucket = metadata.get("bucket").asText();
                    String objectKey = metadata.get("objectKey").asText();
                    
                    if (bucket != null && objectKey != null) {
                        String presignedUrl = generatePresignedUrl(bucket, objectKey);
                        presignedUrls.add(presignedUrl);
                    }
                }
            }
        } catch (Exception e) {
            // 如果解析失败，返回空列表
        }
        return presignedUrls;
    }

    public String generateSinglePresignedUrlFromMetadata(String ossMetadataJson) {
        if (ossMetadataJson == null || ossMetadataJson.trim().isEmpty()) {
            return null;
        }

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode metadataArray = objectMapper.readTree(ossMetadataJson);
            if (metadataArray.isArray() && metadataArray.size() > 0) {
                JsonNode metadata = metadataArray.get(0);
                String bucket = metadata.get("bucket").asText();
                String objectKey = metadata.get("objectKey").asText();
                
                if (bucket != null && objectKey != null) {
                    return generatePresignedUrl(bucket, objectKey);
                }
            }
        } catch (Exception e) {
            // 如果解析失败，返回null
        }
        return null;
    }
}