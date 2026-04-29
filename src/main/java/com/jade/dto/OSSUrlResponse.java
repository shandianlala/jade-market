package com.jade.dto;

import java.util.List;

public class OSSUrlResponse {
    private List<String> presignedUrls;
    private String singlePresignedUrl;

    public OSSUrlResponse() {}

    public OSSUrlResponse(List<String> presignedUrls) {
        this.presignedUrls = presignedUrls;
    }

    public OSSUrlResponse(String singlePresignedUrl) {
        this.singlePresignedUrl = singlePresignedUrl;
    }

    public List<String> getPresignedUrls() {
        return presignedUrls;
    }

    public void setPresignedUrls(List<String> presignedUrls) {
        this.presignedUrls = presignedUrls;
    }

    public String getSinglePresignedUrl() {
        return singlePresignedUrl;
    }

    public void setSinglePresignedUrl(String singlePresignedUrl) {
        this.singlePresignedUrl = singlePresignedUrl;
    }
}