//package com.jade.repository;
//
//import com.jade.entity.PostLike;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.stereotype.Repository;
//
//import java.util.List;
//import java.util.Optional;
//
//@Repository
//public interface PostLikeRepository extends JpaRepository<PostLike, Long> {
//    Optional<PostLike> findByUserIdAndPostId(Long userId, Long postId);
//    boolean existsByUserIdAndPostId(Long userId, Long postId);
//    Page<PostLike> findByUserIdOrderByCreateTimeDesc(Long userId, Pageable pageable);
//
//    @Query("SELECT pl FROM PostLike pl WHERE pl.post.user.id = :userId ORDER BY pl.createTime DESC")
//    Page<PostLike> findLikesOnUserPosts(Long userId, Pageable pageable);
//
//    @Query("SELECT pl FROM PostLike pl WHERE pl.post.id = :postId")
//    List<PostLike> findByPostId(Long postId);
//}