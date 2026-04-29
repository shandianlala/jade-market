package com.jade.service;

import com.jade.dto.CommentDTO;
import com.jade.entity.*;
import com.jade.repository.CommentRepository;
import com.jade.repository.LikeRepository;
import com.jade.repository.PostRepository;
import com.jade.repository.UserRepository;
import com.jade.util.DTOMapper;
import com.jade.util.OSSUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommentService {
    
    @Autowired
    private CommentRepository commentRepository;
    
    @Autowired
    private PostRepository postRepository;
    
    @Autowired
    private UserRepository userRepository;
    


    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private DTOMapper dtoMapper;

    public boolean createComment(Long postId, Long userId, Long parentId,
                                String content, List<String> images, String ipRegion) {
        
        Post post = postRepository.findById(postId)
            .orElseThrow(() -> new RuntimeException("Post not found"));
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Comment comment = new Comment();
        comment.setPost(post);
        comment.setUser(user);
        comment.setContent(content);
        comment.setImagesOssMetadata(OSSUtil.convertToOSSMetadataList(images));
        comment.setIpRegion(ipRegion);
        
        if (parentId != null) {
            // 回复别人的评论，target_user_id为被回复评论的作者ID
            Comment parent = commentRepository.findById(parentId)
                .orElseThrow(() -> new RuntimeException("Parent comment not found"));
            comment.setParent(parent);
            comment.setTargetUserId(parent.getUser().getId());
        } else {
            // 直接评论帖子，target_user_id为发帖人的ID
            comment.setTargetUserId(post.getUser().getId());
        }
        
        Comment savedComment = commentRepository.save(comment);
        return savedComment != null;
    }
    
    public Page<CommentDTO> getPostComments(Long postId, Pageable pageable) {
        return commentRepository.findTopLevelCommentsByPostId(postId, pageable)
            .map(dtoMapper::toCommentDTO);
    }

    public long countByPostId(Long postId) {
        return commentRepository.countByPostId(postId);
    }
    
    public Page<CommentDTO> getUserComments(Long userId, Pageable pageable) {
        return commentRepository.findByUserIdOrderByCreateTimeDesc(userId, pageable)
            .map(dtoMapper::toCommentDTO);
    }
    
    public List<CommentDTO> getCommentReplies(Long commentId) {
        return commentRepository.findByParentId(commentId)
            .stream()
            .map(dtoMapper::toCommentDTO)
            .collect(Collectors.toList());
    }
    
    public Optional<CommentDTO> getCommentById(Long id) {
        return commentRepository.findById(id)
            .map(dtoMapper::toCommentDTO);
    }
    
    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }


    public List<CommentDTO> getAllPostCommentsWithReplies(Long postId, Long userId) {
        List<Comment> allComments = commentRepository.findByPostIdOrderByCreateTimeAsc(postId);
        // 构建评论ID到DTO的映射
        List<CommentDTO> allCommentDTOList = allComments.stream()
                .map(dtoMapper::toCommentDTOWithoutRecursion)
//              .peek(e -> e.setIsLike(commentLikeRepository.existsByCommentIdAndUserIdAndStatus(e.getId(), userId, CommentLike.LikeStatus.LIKED)))
                .peek(e -> e.setIsLike(likeRepository.existsByUserIdAndTargetIdAndTypeAndStatus(userId, e.getId(), Like.LikeType.COMMENT, Like.LikeStatus.LIKE)))
                .toList();
        // 对顶级评论按创建时间倒序排序
        List<CommentDTO> topLevelComments = allCommentDTOList.stream()
            .filter(comment -> comment.getParent() == null).sorted((c1, c2) -> c2.getCreateTime().compareTo(c1.getCreateTime())).toList();

        // 对二级及以下评论按创建时间正序排序
        List<CommentDTO> replyComments = allCommentDTOList.stream()
            .filter(comment -> comment.getParent() != null).toList();
        for (CommentDTO topLevelComment : topLevelComments) {
            List<CommentDTO> replies = replyComments.stream()
                    .filter(reply -> reply.getParentId() != null && reply.getParentId().equals(topLevelComment.getId()))
                    .toList();
            List<CommentDTO> result = new ArrayList<>(replies);
            Set<Long> subReplyIdSet = new HashSet<>(replies.stream().map(CommentDTO::getId).toList());
            while (!subReplyIdSet.isEmpty()) {
                Set<Long> finalSubReplyIdSet = subReplyIdSet;
                List<CommentDTO> list = replyComments.stream().filter(reply -> finalSubReplyIdSet.contains(reply.getParentId())).toList();
                result.addAll(list);
                subReplyIdSet = new HashSet<>(list.stream().map(CommentDTO::getId).toList());
            }
            result = result.stream().sorted(Comparator.comparing(CommentDTO::getCreateTime)).toList();
            topLevelComment.setReplies(result);
        }
        
        return topLevelComments;
    }
    
    public boolean likeComment(Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new RuntimeException("Comment not found"));
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Optional<Like> existingLike = likeRepository.findByUserIdAndTargetIdAndType(userId, commentId, Like.LikeType.COMMENT);
        
        if (existingLike.isPresent()) {
            Like like = existingLike.get();
            if (like.getStatus() == Like.LikeStatus.LIKE) {
                return false; // Already liked
            }
            like.setStatus(Like.LikeStatus.LIKE);
            likeRepository.save(like);
        } else {
            Like like = new Like();
            like.setUser(user);
            like.setTargetId(commentId);
            like.setTargetUserId(comment.getUser().getId());
            like.setType(Like.LikeType.COMMENT);
            like.setStatus(Like.LikeStatus.LIKE);
            likeRepository.save(like);
        }
        
        // Update comment like count
        updateCommentLikeCount(commentId);
        return true;
    }
    
    public boolean unlikeComment(Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new RuntimeException("Comment not found"));
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Optional<Like> existingLike = likeRepository.findByUserIdAndTargetIdAndType(userId, commentId, Like.LikeType.COMMENT);
        
        if (existingLike.isPresent()) {
            Like like = existingLike.get();
            if (like.getStatus() == Like.LikeStatus.DISLIKE) {
                return false; // Already unliked
            }
            like.setStatus(Like.LikeStatus.DISLIKE);
            likeRepository.save(like);
        } else {
            Like like = new Like();
            like.setUser(user);
            like.setTargetId(commentId);
            like.setTargetUserId(comment.getUser().getId());
            like.setType(Like.LikeType.COMMENT);
            like.setStatus(Like.LikeStatus.DISLIKE);
            likeRepository.save(like);
        }
        
        // Update comment like count
        updateCommentLikeCount(commentId);
        return true;
    }
    
    private void updateCommentLikeCount(Long commentId) {
        long likeCount = likeRepository.countByTargetIdAndTypeAndStatus(commentId, Like.LikeType.COMMENT, Like.LikeStatus.LIKE);
        Comment comment = commentRepository.findById(commentId)
            .orElseThrow(() -> new RuntimeException("Comment not found"));
        comment.setLikeCount((int) likeCount);
        commentRepository.save(comment);
    }
    
    public boolean hasUserLikedComment(Long commentId, Long userId) {
        return likeRepository.existsByUserIdAndTargetIdAndTypeAndStatus(
            userId, commentId, Like.LikeType.COMMENT, Like.LikeStatus.LIKE);
    }
    
    public int getCommentLikeCount(Long commentId) {
        return (int) likeRepository.countByTargetIdAndTypeAndStatus(
            commentId, Like.LikeType.COMMENT, Like.LikeStatus.LIKE);
    }
}