package com.example.testspringweb.services.impl;

import com.example.testspringweb.common.CommonConstant;
import com.example.testspringweb.models.Comment;
import com.example.testspringweb.repository.CommentRepository;
import com.example.testspringweb.services.CommentService;
import com.example.testspringweb.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;

    private final UserService userService;

    @Override
    public Page<Comment> getAllCommentByHouseId(Long idHouse, Pageable pageable) {
        return commentRepository.getAllCommentByHouseId(idHouse, pageable);
    }

    @Override
    public Comment createComment(Comment commentRequest) {
        String username = userService.getUsername(commentRequest.getIdUser());
        Comment comment = new Comment();
        comment.setCreatedAt(new Date());
        comment.setIdUser(commentRequest.getIdUser());
        comment.setIdHouse(commentRequest.getIdHouse());
        comment.setStatus(CommonConstant.ACTIVE);
        comment.setContent(commentRequest.getContent());
        comment.setUsername(username);
        return commentRepository.save(comment);
    }

    @Override
    public boolean deleteComment(Long idComment, Long idUser) {
        Optional<Comment> optionalComment = commentRepository.findById(idComment);
        if (optionalComment.isEmpty()) {
            return false;
        }
        if (!optionalComment.get().getIdUser().equals(idUser)) {
            return false;
        }
        optionalComment.get().setStatus(CommonConstant.INACTIVE);
        optionalComment.get().setUpdatedAt(new Date());
        commentRepository.save(optionalComment.get());
        return true;
    }
}
