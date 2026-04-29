package com.jade.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OSSUtil {

    private static final Pattern OSS_URL_PATTERN = Pattern.compile(
            "^https?://([^.]+)\\.([^/]+)/(.+)$"
    );

    public static JsonNode parseOSSURL(String url) {
        if (!StringUtils.hasText(url)) {
            return null;
        }

        try {
            URI uri = new URI(url);
            String host = uri.getHost();
            String path = uri.getPath();

            if (host == null || path == null) {
                return null;
            }

            Matcher matcher = OSS_URL_PATTERN.matcher(url);
            if (matcher.matches()) {
                String bucket = matcher.group(1);
                String endpoint = matcher.group(2);
                String objectKey = matcher.group(3);

                // 去除objectKey中的查询参数
                int queryIndex = objectKey.indexOf("?");
                if (queryIndex != -1) {
                    objectKey = objectKey.substring(0, queryIndex);
                }

                ObjectMapper objectMapper = new ObjectMapper();
                ObjectNode result = objectMapper.createObjectNode();
                result.put("bucket", bucket);
                result.put("objectKey", objectKey);
                result.put("endpoint", endpoint);
                result.put("originalUrl", url);
                return result;
            }

            return null;
        } catch (URISyntaxException e) {
            return null;
        }
    }

    public static String convertToOSSMetadata(String url) {
        JsonNode ossInfo = parseOSSURL(url);
        if (ossInfo == null) {
            return null;
        }

        ObjectMapper objectMapper = new ObjectMapper();
        ArrayNode metadataArray = objectMapper.createArrayNode();
        ObjectNode metadata = objectMapper.createObjectNode();
        metadata.put("bucket", ossInfo.get("bucket").asText());
        metadata.put("objectKey", ossInfo.get("objectKey").asText());
        metadataArray.add(metadata);

        return metadataArray.toString();
    }

    public static String convertToOSSMetadataList(List<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return null;
        }

        ObjectMapper objectMapper = new ObjectMapper();
        ArrayNode metadataArray = objectMapper.createArrayNode();
        for (String url : urls) {
            JsonNode ossInfo = parseOSSURL(url);
            if (ossInfo != null) {
                ObjectNode metadata = objectMapper.createObjectNode();
                metadata.put("bucket", ossInfo.get("bucket").asText());
                metadata.put("objectKey", ossInfo.get("objectKey").asText());
                metadataArray.add(metadata);
            }
        }

        return metadataArray.isEmpty() ? null : metadataArray.toString();
    }

    public static List<String> extractOSSURLsFromMetadata(String metadataJson) {
        if (!StringUtils.hasText(metadataJson)) {
            return new ArrayList<>();
        }

        List<String> urls = new ArrayList<>();
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode metadataArray = objectMapper.readTree(metadataJson);
            if (metadataArray.isArray()) {
                for (JsonNode metadata : metadataArray) {
                    String bucket = metadata.get("bucket").asText();
                    String objectKey = metadata.get("objectKey").asText();
                    String endpoint = metadata.has("endpoint") ? metadata.get("endpoint").asText() : null;
                    
                    if (bucket != null && objectKey != null) {
                        String url = String.format("https://%s.%s/%s", bucket, endpoint != null ? endpoint : "oss-cn-hangzhou.aliyuncs.com", objectKey);
                        urls.add(url);
                    }
                }
            }
        } catch (Exception e) {
            // 如果解析失败，返回空列表
        }
        return urls;
    }

    public static boolean isOSSURL(String url) {
        return parseOSSURL(url) != null;
    }
}