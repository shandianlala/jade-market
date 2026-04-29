//package com.jade.repository;
//
//import com.jade.entity.CommentLike;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;
//
//import java.util.Optional;
//
//@Repository
//public interface CommentLikeRepository extends JpaRepository<CommentLike, Long> {
//
//    Optional<CommentLike> findByCommentIdAndUserId(Long commentId, Long userId);
//
//    boolean existsByCommentIdAndUserIdAndStatus(Long commentId, Long userId, CommentLike.LikeStatus status);
//
//    long countByCommentIdAndStatus(Long commentId, CommentLike.LikeStatus status);
//
//    @Query("SELECT COUNT(cl) FROM CommentLike cl WHERE cl.comment.id = :commentId AND cl.status = 'LIKED'")
//    long countLikesByCommentId(@Param("commentId") Long commentId);
//}