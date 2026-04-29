package com.jade.service;

import com.jade.dto.UserDTO;
import com.jade.entity.User;
import com.jade.repository.UserRepository;
import com.jade.util.DTOMapper;
import com.jade.util.OSSUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private WeChatService weChatService;

    @Autowired
    private DTOMapper dtoMapper;
    
    public UserDTO loginOrRegister(String code) {
        String openId = weChatService.getOpenId(code);
        if (StringUtils.isEmpty(openId)) {
            return null;
        }
        
        Optional<User> existingUser = userRepository.findByOpenId(openId);
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            return dtoMapper.toUserDTO(user);
        } else {
            User newUser = new User();
            newUser.setOpenId(openId);
            User savedUser = userRepository.save(newUser);
            return dtoMapper.toUserDTO(savedUser);
        }
    }
    
    public UserDTO updateUserProfile(Long userId, String nickname, String avatarUrl) {
        User user = userRepository.findById(userId)
            .orElse(null);
        if (user == null) {
            return null;
        }
        
        if (StringUtils.isNotEmpty(nickname)) user.setNickname(nickname);
        if (StringUtils.isNotEmpty(avatarUrl)) user.setAvatarOssMetadata(OSSUtil.convertToOSSMetadata(avatarUrl));
        
        User savedUser = userRepository.save(user);
        return dtoMapper.toUserDTO(savedUser);
    }
    
    public Optional<UserDTO> getUserById(Long userId) {
        return userRepository.findById(userId)
            .map(dtoMapper::toUserDTO);
    }
}