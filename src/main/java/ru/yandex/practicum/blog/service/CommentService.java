package ru.yandex.practicum.blog.service;

import org.springframework.stereotype.Service;
import ru.yandex.practicum.blog.dto.CommentDto;
import ru.yandex.practicum.blog.model.Comment;
import ru.yandex.practicum.blog.repository.CommentRepository;
import ru.yandex.practicum.blog.repository.PostRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    public CommentService(CommentRepository commentRepository, PostRepository postRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
    }

    public List<CommentDto> getComments(Long postId) {
        List<Comment> comments = commentRepository.findByPostId(postId);
        List<CommentDto> result = new ArrayList<>();
        for (Comment comment : comments) {
            result.add(convertToDto(comment));
        }
        return result;
    }

    public CommentDto getComment(Long postId, Long commentId) {
        Comment comment = findCommentOrThrow(commentId);
        return convertToDto(comment);
    }

    public CommentDto createComment(CommentDto request) {
        if (request.getPostId() == null) {
            throw new IllegalArgumentException("postId is required");
        }
        postRepository.findById(request.getPostId())
                .orElseThrow(() -> new IllegalArgumentException("Post not found: " + request.getPostId()));

        Comment comment = new Comment();
        comment.setText(request.getText());
        comment.setPostId(request.getPostId());

        Comment saved = commentRepository.save(comment);
        return convertToDto(saved);
    }

    public CommentDto updateComment(Long postId, Long commentId, CommentDto request) {
        Comment existing = findCommentOrThrow(commentId);
        if (!postId.equals(existing.getPostId())) {
            throw new IllegalArgumentException("Comment does not belong to post");
        }
        existing.setText(request.getText());
        Comment saved = commentRepository.save(existing);
        return convertToDto(saved);
    }

    public void deleteComment(Long postId, Long commentId) {
        Comment existing = findCommentOrThrow(commentId);
        if (!postId.equals(existing.getPostId())) {
            throw new IllegalArgumentException("Comment does not belong to post");
        }
        commentRepository.deleteById(commentId);
    }

    private Comment findCommentOrThrow(Long id) {
        Optional<Comment> optional = commentRepository.findById(id);
        if (optional.isEmpty()) {
            throw new IllegalArgumentException("Comment not found: " + id);
        }
        return optional.get();
    }

    private CommentDto convertToDto(Comment comment) {
        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setText(comment.getText());
        dto.setPostId(comment.getPostId());
        return dto;
    }
}

