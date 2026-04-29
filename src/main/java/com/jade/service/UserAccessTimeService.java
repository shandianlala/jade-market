package com.jade.service;

import com.jade.entity.UserAccessTime;
import com.jade.repository.UserAccessTimeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserAccessTimeService {
    
    @Autowired
    private UserAccessTimeRepository userAccessTimeRepository;
    
    @Transactional
    public void updateCommentReceivedViewTime(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        Optional<UserAccessTime> existing = userAccessTimeRepository.findByUserId(userId);
        
        if (existing.isPresent()) {
            userAccessTimeRepository.updateCommentReceivedViewTime(userId, now);
        } else {
            UserAccessTime userAccessTime = new UserAccessTime();
            userAccessTime.setUserId(userId);
            userAccessTime.setCommentReceivedViewTime(now);
            userAccessTimeRepository.save(userAccessTime);
        }
    }
    
    @Transactional
    public void updateLikeReceivedViewTime(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        Optional<UserAccessTime> existing = userAccessTimeRepository.findByUserId(userId);
        
        if (existing.isPresent()) {
            userAccessTimeRepository.updateLikeReceivedViewTime(userId, now);
        } else {
            UserAccessTime userAccessTime = new UserAccessTime();
            userAccessTime.setUserId(userId);
            userAccessTime.setLikeReceivedViewTime(now);
            userAccessTimeRepository.save(userAccessTime);
        }
    }
    
    public Optional<UserAccessTime> getUserAccessTime(Long userId) {
        return userAccessTimeRepository.findByUserId(userId);
    }
}