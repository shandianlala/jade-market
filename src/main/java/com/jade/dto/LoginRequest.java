package com.jade.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public class LoginRequest {
    
    @Schema(description = "微信登录code", required = true)
    private String code;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

}