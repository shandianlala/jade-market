package com.jade.dto;

import com.jade.entity.Like;
import com.jade.entity.User;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * description
 *
 * @author shandianlala@gmail.com
 * @version 1.0
 * @date 2025-09-22 06:59
 */
@Data
public class LikeDTO {

    private Long id;

    private UserDTO user;

    private Long targetId;

    private Long targetUserId;

    private PostDTO post;

    private CommentDTO comment;

    private Like.LikeType type;

    private Like.LikeStatus status = Like.LikeStatus.UNKNOWN;

    private LocalDateTime createTime;

}
