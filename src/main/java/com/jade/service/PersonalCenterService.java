package com.jade.service;

import com.jade.dto.CommentDTO;
import com.jade.dto.LikeDTO;
import com.jade.dto.PostDTO;
import com.jade.dto.UnreadCountDTO;
import com.jade.entity.Like;
import com.jade.entity.UserAccessTime;
import com.jade.repository.CommentRepository;
import com.jade.repository.LikeRepository;
import com.jade.repository.PostRepository;
import com.jade.repository.UserAccessTimeRepository;
import com.jade.util.DTOMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class PersonalCenterService {
    
    @Autowired
    private PostRepository postRepository;
    
    @Autowired
    private CommentRepository commentRepository;


    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private DTOMapper dtoMapper;
    
    @Autowired
    private UserAccessTimeRepository userAccessTimeRepository;
    
    public Page<PostDTO> getUserPosts(Long userId, Pageable pageable) {
        return postRepository.findByUserIdOrderByCreateTimeDesc(userId, pageable)
            .map(dtoMapper::toPostDTO);
    }
    
    public Page<CommentDTO> getUserComments(Long userId, Pageable pageable) {
        return commentRepository.findByUserIdOrderByCreateTimeDesc(userId, pageable)
            .map(dtoMapper::toCommentDTOWithoutRecursion);
    }

    public Page<CommentDTO> getCommentsReceived(Long userId, Pageable pageable) {
        return commentRepository.findByTargetUserIdOrderByCreateTimeDesc(userId, pageable)
                .map(dtoMapper::toCommentDTOWithoutRecursion);
    }
    
    public Page<LikeDTO> getUserLikes(Long userId, Pageable pageable) {
        return likeRepository.findByUserIdAndStatusOrderByCreateTimeDesc(userId, Like.LikeStatus.LIKE, pageable)
                .map(dtoMapper::toLikeDTO);
    }
    
    public Page<LikeDTO> getLikesReceived(Long userId, Pageable pageable) {
        return likeRepository.findByTargetUserIdAndStatusOrderByCreateTimeDesc(userId, Like.LikeStatus.LIKE, pageable)
                .map(dtoMapper::toLikeDTO);
    }
    
    public UnreadCountDTO getUnreadCounts(Long userId) {
        Optional<UserAccessTime> userAccessTime = userAccessTimeRepository.findByUserId(userId);
        
        LocalDateTime commentViewTime = userAccessTime.map(UserAccessTime::getCommentReceivedViewTime).orElse(null);
        LocalDateTime likeViewTime = userAccessTime.map(UserAccessTime::getLikeReceivedViewTime).orElse(null);
        
        Integer unreadCommentsCount = getUnreadCommentsCount(userId, commentViewTime);
        Integer unreadLikesCount = getUnreadLikesCount(userId, likeViewTime);
        
        return new UnreadCountDTO(userId, unreadCommentsCount, unreadLikesCount);
    }
    
    private Integer getUnreadCommentsCount(Long userId, LocalDateTime lastViewTime) {
        if (lastViewTime == null) {
            return Math.toIntExact(commentRepository.countByTargetUserId(userId));
        }
        
        return Math.toIntExact(commentRepository.countByTargetUserIdAndCreateTimeAfter(userId, lastViewTime));
    }
    
    private Integer getUnreadLikesCount(Long userId, LocalDateTime lastViewTime) {
        if (lastViewTime == null) {
            return Math.toIntExact(likeRepository.countByTargetUserIdAndStatus(userId, Like.LikeStatus.LIKE));
        }
        
        return Math.toIntExact(likeRepository.countByTargetUserIdAndStatusAndCreateTimeAfter(userId, Like.LikeStatus.LIKE, lastViewTime));
    }
    

}