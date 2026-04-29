//package com.jade.service;
//
//import com.jade.repository.LikeRepository;
//import com.jade.repository.PostRepository;
//import com.jade.repository.UserRepository;
//import com.jade.util.DTOMapper;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//@Service
//public class PostLikeService {
//
////    @Autowired
////    private PostLikeRepository postLikeRepository;
//
//    @Autowired
//    private PostRepository postRepository;
//
//    @Autowired
//    private UserRepository userRepository;
//
//    @Autowired
//    private PostService postService;
//
//    @Autowired
//    private DTOMapper dtoMapper;
//
//    @Autowired
//    private LikeRepository likeRepository;
//
///*
//    public Page<PostLikeDTO> getUserLikes(Long userId, Pageable pageable) {
//        return postLikeRepository.findByUserIdOrderByCreateTimeDesc(userId, pageable)
//            .map(dtoMapper::toPostLikeDTO);
//    }
//
//    public Page<PostLikeDTO> getLikesOnUserPosts(Long userId, Pageable pageable) {
//        return postLikeRepository.findLikesOnUserPosts(userId, pageable)
//            .map(dtoMapper::toPostLikeDTO);
//    }
//    */
//
////    public Optional<PostLike> hasUserLikedPost(Long userId, Long postId) {
////        return postLikeRepository.findByUserIdAndPostId(userId, postId);
////    }
//
//
//}