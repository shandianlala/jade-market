package com.jade.controller;

import com.jade.dto.LoginRequest;
import com.jade.dto.LoginResponse;
import com.jade.dto.ResultDO;
import com.jade.dto.UpdateProfileRequest;
import com.jade.dto.UserDTO;
import com.jade.service.UserService;
import com.jade.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@Tag(name = "用户管理接口", description = "用户登录、注册和个人信息管理相关接口")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/login")
    @Operation(summary = "用户登录/注册", description = "微信小程序用户登录或注册")
    public ResponseEntity<ResultDO<LoginResponse>> login(@RequestBody LoginRequest request) {
        UserDTO user = userService.loginOrRegister(request.getCode());
        if (user == null) {
            return ResponseEntity.badRequest().body(ResultDO.failure("登录失败，无法获取OpenID"));
        }
        
        String token = jwtUtil.generateToken(user.getId());
        LoginResponse loginResponse = new LoginResponse(user, token);
        
        return ResponseEntity.ok(ResultDO.success(loginResponse));
    }
    
    @PostMapping("/{userId}")
    @Operation(summary = "更新用户资料", description = "更新用户的昵称和头像信息")
    public ResponseEntity<ResultDO<UserDTO>> updateProfile(
            @PathVariable Long userId,
            @RequestBody UpdateProfileRequest request) {
        UserDTO user = userService.updateUserProfile(userId, request.getNickname(), request.getAvatarUrl());
        if (user == null) {
            return ResponseEntity.badRequest().body(ResultDO.failure("更新失败，用户不存在"));
        }
        return ResponseEntity.ok(ResultDO.success(user));
    }
    
    @GetMapping("/{userId}")
    @Operation(summary = "获取用户信息", description = "根据用户ID获取用户详细信息")
    public ResponseEntity<ResultDO<UserDTO>> getUser(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long userId) {
        Optional<UserDTO> user = userService.getUserById(userId);

        return user.map(userDTO -> ResponseEntity.ok(ResultDO.success(userDTO)))
                .orElseGet(() -> ResponseEntity.badRequest().body(ResultDO.failure("用户不存在")));
    }
}