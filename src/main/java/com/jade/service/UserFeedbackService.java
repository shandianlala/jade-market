package com.jade.service;

import com.jade.dto.CreateFeedbackRequest;
import com.jade.dto.FeedbackDTO;
import com.jade.entity.UserFeedback;
import com.jade.repository.UserFeedbackRepository;
import com.jade.util.DTOMapper;
import com.jade.util.OSSUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserFeedbackService {
    
    @Autowired
    private UserFeedbackRepository userFeedbackRepository;
    
    @Autowired
    private DTOMapper dtoMapper;
    
    @Transactional
    public FeedbackDTO createFeedback(CreateFeedbackRequest request) {
        UserFeedback feedback = new UserFeedback();
        feedback.setUserId(request.getUserId());
        feedback.setContent(request.getContent());
        feedback.setImagesOssMetadata(OSSUtil.convertToOSSMetadataList(request.getImages()));
        UserFeedback savedFeedback = userFeedbackRepository.save(feedback);
        return dtoMapper.toFeedbackDTO(savedFeedback);
    }
    
    public Page<FeedbackDTO> getUserFeedbacks(Long userId, Pageable pageable) {
        Page<UserFeedback> feedbacks = userFeedbackRepository.findByUserIdOrderByCreateTimeDesc(userId, pageable);
        return feedbacks.map(dtoMapper::toFeedbackDTO);
    }
    
    public Page<FeedbackDTO> getAllFeedbacks(Pageable pageable) {
        Page<UserFeedback> feedbacks = userFeedbackRepository.findAllByOrderByCreateTimeDesc(pageable);
        return feedbacks.map(dtoMapper::toFeedbackDTO);
    }
}