package ru.yandex.practicum.blog.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.blog.dto.CommentDto;
import ru.yandex.practicum.blog.service.CommentService;

import java.util.List;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public List<CommentDto> getComments(@PathVariable("postId") Long postId)
    {
        return commentService.getComments(postId);
    }

    @GetMapping("/{commentId}")
    public CommentDto getComment(@PathVariable("postId") Long postId,
                                 @PathVariable("commentId") Long commentId) {
        return commentService.getComment(postId, commentId);
    }

    @PostMapping
    public CommentDto createComment(@PathVariable("postId") Long postId,
                                    @RequestBody CommentDto request) {
        request.setPostId(postId);
        return commentService.createComment(request);
    }

    @PutMapping("/{commentId}")
    public CommentDto updateComment(@PathVariable("postId") Long postId,
                                    @PathVariable("commentId") Long commentId,
                                    @RequestBody CommentDto request) {
        request.setId(commentId);
        request.setPostId(postId);
        return commentService.updateComment(postId, commentId, request);
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteComment(@PathVariable("postId") Long postId,
                              @PathVariable("commentId") Long commentId) {
        commentService.deleteComment(postId, commentId);
    }
}

