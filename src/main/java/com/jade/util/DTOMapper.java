package com.jade.util;

import com.jade.dto.*;
import com.jade.entity.*;
import com.jade.repository.CommentRepository;
import com.jade.repository.PostRepository;
import com.jade.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class DTOMapper {

    @Autowired
    private OSSPresignedUrlUtil ossPresignedUrlUtil;
    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private UserRepository userRepository;

    public UserDTO toUserDTO(User user) {
        if (user == null) return null;
        
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
//        dto.setOpenId(user.getOpenId());
        dto.setNickname(user.getNickname());
        dto.setAvatarPresignedUrl(ossPresignedUrlUtil.generateSinglePresignedUrlFromMetadata(user.getAvatarOssMetadata()));
        dto.setCreateTime(user.getCreateTime());
        dto.setUpdateTime(user.getUpdateTime());
        dto.setIsAdmin(user.getIsAdmin());
        return dto;
    }

    public MerchantDTO toMerchantDTO(Merchant merchant) {
        if (merchant == null) return null;
        
        MerchantDTO dto = new MerchantDTO();
        dto.setId(merchant.getId());
        dto.setName(merchant.getName());
        dto.setPlatform(merchant.getPlatform() != null ? merchant.getPlatform().name() : null);
        dto.setCustomPlatform(merchant.getCustomPlatform());
        dto.setImageUrl(ossPresignedUrlUtil.generateSinglePresignedUrlFromMetadata(merchant.getImageOssMetadata()));
        dto.setDescription(merchant.getDescription());
        dto.setRecommendedCount(merchant.getRecommendedCount());
        dto.setNotRecommendedCount(merchant.getNotRecommendedCount());
        dto.setCreateTime(merchant.getCreateTime());
        dto.setUpdateTime(merchant.getUpdateTime());
        return dto;
    }

    public PostDTO toPostDTO(Post post) {
        if (post == null) return null;
        
        PostDTO dto = new PostDTO();
        dto.setId(post.getId());
        dto.setUser(toUserDTO(post.getUser()));
        dto.setMerchant(toMerchantDTO(post.getMerchant()));
        dto.setPurchaseTime(post.getPurchaseTime());
        dto.setType(post.getType().name());
        dto.setPlatform(post.getPlatform());
        dto.setContent(post.getContent());
        dto.setImagesPresignedUrls(ossPresignedUrlUtil.generatePresignedUrlsFromMetadata(post.getImagesOssMetadata()));
        dto.setTransactionScreenshotPresignedUrl(ossPresignedUrlUtil.generatePresignedUrlsFromMetadata(post.getTransactionScreenshotOssMetadata()));
        dto.setStatus(post.getStatus().name());
        dto.setLikeCount(post.getLikeCount());
        dto.setDisLikeCount(post.getDisLikeCount());
        dto.setCommentCount(post.getCommentCount());
        dto.setCreateTime(post.getCreateTime());
        return dto;
    }

    public CommentDTO toCommentDTO(Comment comment) {
        if (comment == null) return null;
        
        CommentDTO dto = new CommentDTO();
        dto.setId(comment.getId());
        dto.setPost(toPostDTO(comment.getPost()));
        dto.setUser(toUserDTO(comment.getUser()));
        dto.setParent(toCommentDTO(comment.getParent()));
        dto.setTargetUserId(comment.getTargetUserId());
        dto.setContent(comment.getContent());
        dto.setImagesPresignedUrls(ossPresignedUrlUtil.generatePresignedUrlsFromMetadata(comment.getImagesOssMetadata()));
        dto.setIpRegion(comment.getIpRegion());
        dto.setLikeCount(comment.getLikeCount());
        dto.setCreateTime(comment.getCreateTime());
        
        if (comment.getReplies() != null) {
            dto.setReplies(comment.getReplies().stream()
                .map(this::toCommentDTO)
                .collect(Collectors.toList()));
        }
        
        return dto;
    }

    public CommentDTO toCommentDTOWithoutRecursion(Comment comment) {
        if (comment == null) return null;

        CommentDTO dto = new CommentDTO();
        dto.setId(comment.getId());
        dto.setPost(toPostDTO(comment.getPost()));
        dto.setUser(toUserDTO(comment.getUser()));
        dto.setTargetUserId(comment.getTargetUserId());

        Comment parent = comment.getParent();
        if (parent != null) {
            CommentDTO parentDto = new CommentDTO();
            parentDto.setId(parent.getId());
            parentDto.setUser(toUserDTO(parent.getUser()));
            dto.setParent(parentDto);
            dto.setParentId(parent.getId());
        }

        dto.setContent(comment.getContent());
        dto.setImagesPresignedUrls(ossPresignedUrlUtil.generatePresignedUrlsFromMetadata(comment.getImagesOssMetadata()));
        dto.setIpRegion(comment.getIpRegion());
        dto.setLikeCount(comment.getLikeCount());
        dto.setCreateTime(comment.getCreateTime());

        return dto;
    }

    public List<UserDTO> toUserDTOList(List<User> users) {
        return users.stream()
            .map(this::toUserDTO)
            .collect(Collectors.toList());
    }

    public List<MerchantDTO> toMerchantDTOList(List<Merchant> merchants) {
        return merchants.stream()
            .map(this::toMerchantDTO)
            .collect(Collectors.toList());
    }

    public List<PostDTO> toPostDTOList(List<Post> posts) {
        return posts.stream()
            .map(this::toPostDTO)
            .collect(Collectors.toList());
    }

    public List<CommentDTO> toCommentDTOList(List<Comment> comments) {
        return comments.stream()
            .map(this::toCommentDTO)
            .collect(Collectors.toList());
    }

    public PostLikeDTO toPostLikeDTO(Like postLike) {
        if (postLike == null) return null;
        
        PostLikeDTO dto = new PostLikeDTO();
        dto.setId(postLike.getId());
        dto.setUser(toUserDTO(postLike.getUser()));
//        dto.setPost(toPostDTO(postLike.getPost()));
        dto.setCreateTime(postLike.getCreateTime());
        return dto;
    }

    public LikeDTO toLikeDTO(Like like) {
        if (like == null) return null;

        LikeDTO dto = new LikeDTO();
        dto.setId(like.getId());
        dto.setUser(toUserDTO(like.getUser()));
        dto.setTargetId(like.getTargetId());
        dto.setTargetUserId(like.getTargetUserId());
        dto.setType(like.getType());
        if (like.getType() == Like.LikeType.POST) {
            Optional<Post> post = postRepository.findById(like.getTargetId());
            post.ifPresent(p -> dto.setPost(toPostDTO(p)));
        } else {
            Optional<Comment> comment = commentRepository.findById(like.getTargetId());
            comment.ifPresent(c -> {
                dto.setComment(toCommentDTOWithoutRecursion(c));
                dto.setPost(toPostDTO(c.getPost()));
            });
        }
        dto.setCreateTime(like.getCreateTime());
        return dto;
    }

    public FeedbackDTO toFeedbackDTO(UserFeedback feedback) {
        if (feedback == null) return null;
        
        FeedbackDTO dto = new FeedbackDTO();
        dto.setId(feedback.getId());
        Optional<User> user = userRepository.findById(feedback.getUserId());
        user.ifPresent(u -> dto.setUser(toUserDTO(u)));
        dto.setContent(feedback.getContent());
        dto.setImages(ossPresignedUrlUtil.generatePresignedUrlsFromMetadata(feedback.getImagesOssMetadata()));
        
        dto.setCreateTime(feedback.getCreateTime());
        dto.setUpdateTime(feedback.getUpdateTime());
        return dto;
    }

//    public List<PostLikeDTO> toPostLikeDTOList(List<PostLike> postLikes) {
//        return postLikes.stream()
//            .map(this::toPostLikeDTO)
//            .collect(Collectors.toList());
//    }
}