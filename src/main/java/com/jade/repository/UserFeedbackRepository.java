package com.jade.repository;

import com.jade.entity.UserFeedback;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserFeedbackRepository extends JpaRepository<UserFeedback, Long> {
    
    Page<UserFeedback> findByUserIdOrderByCreateTimeDesc(Long userId, Pageable pageable);
    
    Page<UserFeedback> findAllByOrderByCreateTimeDesc(Pageable pageable);
}