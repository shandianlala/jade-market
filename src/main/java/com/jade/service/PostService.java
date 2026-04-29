package com.jade.service;

import com.jade.dto.PostDTO;
import com.jade.dto.PostLikeDTO;
import com.jade.entity.Like;
import com.jade.entity.Merchant;
import com.jade.entity.Post;
import com.jade.entity.User;
import com.jade.repository.LikeRepository;
import com.jade.repository.MerchantRepository;
import com.jade.repository.PostRepository;
import com.jade.repository.UserRepository;
import com.jade.util.DTOMapper;
import com.jade.util.OSSUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PostService {
    
    @Autowired
    private PostRepository postRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private MerchantRepository merchantRepository;

    @Autowired
    private DTOMapper dtoMapper;
    
    @Autowired
    private LikeRepository likeRepository;
    
    public PostDTO createPost(Long userId, Long merchantId, LocalDateTime purchaseTime,
                          Post.PostType type, String content,
                          List<String> images, List<String> transactionScreenshots) {
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Merchant merchant = merchantRepository.findById(merchantId)
            .orElseThrow(() -> new RuntimeException("Merchant not found"));
        
        Post post = new Post();
        post.setUser(user);
        post.setMerchant(merchant);
        post.setPurchaseTime(purchaseTime);
        post.setType(type);
        post.setPlatform(merchant.getPlatform() != null ? merchant.getPlatform().name() : merchant.getCustomPlatform());
        post.setContent(content);
        post.setImagesOssMetadata(OSSUtil.convertToOSSMetadataList(images));
        post.setTransactionScreenshotOssMetadata(OSSUtil.convertToOSSMetadataList(transactionScreenshots));
        post.setStatus(Post.PostStatus.PENDING);
        
        Post savedPost = postRepository.save(post);
        return dtoMapper.toPostDTO(savedPost);
    }
    
    public Page<PostDTO> getUserPosts(Long userId, Pageable pageable) {
        return postRepository.findByUserIdOrderByCreateTimeDesc(userId, pageable)
            .map(dtoMapper::toPostDTO);
    }
    
    public Page<PostDTO> getPostsByStatus(Post.PostStatus status, Pageable pageable) {
        return postRepository.findByStatusOrderByCreateTimeDesc(status, pageable)
            .map(dtoMapper::toPostDTO);
    }
    
    public Page<PostDTO> getTopPosts(Pageable pageable) {
        return postRepository.findTopPosts(pageable)
            .map(dtoMapper::toPostDTO);
    }
    
    public Page<PostDTO> getPostsByMerchantId(Long merchantId, Pageable pageable) {
        return postRepository.findByMerchantIdOrderByCreateTimeDesc(merchantId, pageable)
            .map(dtoMapper::toPostDTO);
    }
    
    public Optional<PostDTO> getPostById(Long id) {
        return postRepository.findById(id)
            .map(dtoMapper::toPostDTO);
    }
    
    public PostDTO updatePostStatus(Long id, Post.PostStatus status) {
        Post post = postRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Post not found"));
        
        post.setStatus(status);
        Post savedPost = postRepository.save(post);
        return dtoMapper.toPostDTO(savedPost);
    }
    
    public void deletePost(Long id) {
        postRepository.deleteById(id);
    }

//    public boolean likePost(Long postId, Long userId) {
//        Post post = postRepository.findById(postId)
//            .orElseThrow(() -> new RuntimeException("Post not found"));
//
//        User user = userRepository.findById(userId)
//            .orElseThrow(() -> new RuntimeException("User not found"));
//
//        Optional<Like> existingLike = likeRepository.findByUserIdAndTargetIdAndType(userId, postId, Like.LikeType.POST);
//
//        if (existingLike.isPresent()) {
//            Like like = existingLike.get();
//            if (like.getStatus() == Like.LikeStatus.LIKE) {
//                return false; // Already liked
//            }
//            like.setStatus(Like.LikeStatus.LIKE);
//            likeRepository.save(like);
//        } else {
//            Like like = new Like();
//            like.setUser(user);
//            like.setTargetId(postId);
//            like.setTargetUserId(post.getUser().getId());
//            like.setType(Like.LikeType.POST);
//            like.setStatus(Like.LikeStatus.LIKE);
//            likeRepository.save(like);
//        }
//
//        // Update post like count
//        updatePostLikeCount(postId);
//        return true;
//    }
    
//    public boolean unlikePost(Long postId, Long userId) {
//        Post post = postRepository.findById(postId)
//            .orElseThrow(() -> new RuntimeException("Post not found"));
//
//        User user = userRepository.findById(userId)
//            .orElseThrow(() -> new RuntimeException("User not found"));
//
//        Optional<Like> existingLike = likeRepository.findByUserIdAndTargetIdAndType(userId, postId, Like.LikeType.POST);
//
//        if (existingLike.isPresent()) {
//            Like like = existingLike.get();
//            if (like.getStatus() == Like.LikeStatus.DISLIKE) {
//                return false; // Already unliked
//            }
//            like.setStatus(Like.LikeStatus.DISLIKE);
//            likeRepository.save(like);
//        } else {
//            Like like = new Like();
//            like.setUser(user);
//            like.setTargetId(postId);
//            like.setTargetUserId(post.getUser().getId());
//            like.setType(Like.LikeType.POST);
//            like.setStatus(Like.LikeStatus.DISLIKE);
//            likeRepository.save(like);
//        }
//
//        // Update post like count
//        updatePostLikeCount(postId);
//        return true;
//    }
    
//    private void updatePostLikeCount(Long postId) {
//        long likeCount = likeRepository.countByTargetIdAndTypeAndStatus(postId, Like.LikeType.POST, Like.LikeStatus.LIKE);
//        Post post = postRepository.findById(postId)
//            .orElseThrow(() -> new RuntimeException("Post not found"));
//        post.setLikeCount((int) likeCount);
//        postRepository.save(post);
//    }
    
    public boolean hasUserLikedPost(Long postId, Long userId) {
        return likeRepository.existsByUserIdAndTargetIdAndTypeAndStatus(
            userId, postId, Like.LikeType.POST, Like.LikeStatus.LIKE);
    }

    public Optional<Like> getUserLikedPost(Long postId, Long userId) {
        return likeRepository.findByUserIdAndTargetIdAndType(
                userId, postId, Like.LikeType.POST);
    }
    
//    public int getPostLikeCount(Long postId) {
//        return (int) likeRepository.countByTargetIdAndTypeAndStatus(
//            postId, Like.LikeType.POST, Like.LikeStatus.LIKE);
//    }

    /**
     * 更新用户的点赞状态
     */
    @Transactional
    public PostLikeDTO updateLikeStatus(Long userId, Long postId, Like.LikeStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

//      Optional<PostLike> existingLike = postLikeRepository.findByUserIdAndPostId(userId, postId);
        Optional<Like> existingLike = likeRepository.findByUserIdAndTargetIdAndType(userId, postId, Like.LikeType.POST);

        if (existingLike.isPresent()) {
            // 更新现有点赞记录的状态
            Like postLike = existingLike.get();
            Like.LikeStatus oldStatus = postLike.getStatus();
            postLike.setStatus(status);

            Like savedPostLike = likeRepository.save(postLike);

            // 更新帖子的点赞和点踩计数
            updatePostLikeCount(postId, oldStatus, status, post);

            return dtoMapper.toPostLikeDTO(savedPostLike);
        } else {
            // 创建新的点赞记录
            Like postLike = new Like();
            postLike.setUser(user);
            postLike.setTargetId(postId);
            postLike.setTargetUserId(post.getUser().getId());
            postLike.setType(Like.LikeType.POST);
            postLike.setStatus(status);

            Like savedPostLike = likeRepository.save(postLike);

            // 更新帖子的点赞和点踩计数（oldStatus为null）
            updatePostLikeCount(postId, null, status, post);

            return dtoMapper.toPostLikeDTO(savedPostLike);
        }
    }

    /**
     * 根据状态变化更新帖子点赞和点踩计数（单次数据库更新）
     */
    private void updatePostLikeCount(Long postId, Like.LikeStatus oldStatus, Like.LikeStatus newStatus, Post post) {
        if (oldStatus == newStatus) {
            return; // 状态未变化，不需要更新
        }

        int likeCount = post.getLikeCount();
        int dislikeCount = post.getDisLikeCount();

        if (oldStatus == Like.LikeStatus.LIKE && newStatus == Like.LikeStatus.DISLIKE) {
            // 从点赞变为点踩：减少点赞计数，增加点踩计数
            post.setLikeCount(Math.max(0, likeCount - 1));
            post.setDisLikeCount(dislikeCount + 1);
        } else if (oldStatus == Like.LikeStatus.DISLIKE && newStatus == Like.LikeStatus.LIKE) {
            // 从点踩变为点赞：减少点踩计数，增加点赞计数
            post.setDisLikeCount(Math.max(0, dislikeCount - 1));
            post.setLikeCount(likeCount + 1);
        } else if (oldStatus == null && newStatus == Like.LikeStatus.LIKE) {
            // 新点赞：增加点赞计数
            post.setLikeCount(likeCount + 1);
        } else if (oldStatus == null && newStatus == Like.LikeStatus.DISLIKE) {
            // 新点踩：增加点踩计数
            post.setDisLikeCount(dislikeCount + 1);
        }

        postRepository.save(post);
    }
}