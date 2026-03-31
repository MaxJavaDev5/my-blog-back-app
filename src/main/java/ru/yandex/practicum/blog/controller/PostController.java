package ru.yandex.practicum.blog.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.yandex.practicum.blog.dto.CreatePostRequest;
import ru.yandex.practicum.blog.dto.PostDto;
import ru.yandex.practicum.blog.dto.PostListResponse;
import ru.yandex.practicum.blog.dto.UpdatePostRequest;
import ru.yandex.practicum.blog.service.PostService;
import ru.yandex.practicum.blog.service.PostService.PostImageResult;

import java.io.IOException;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService)
    {
        this.postService = postService;
    }

    @GetMapping
    public PostListResponse getPosts(@RequestParam("search") String search,
                                     @RequestParam("pageNumber") int pageNumber,
                                     @RequestParam("pageSize") int pageSize)
    {
        return postService.getPosts(search, pageNumber, pageSize);
    }

    @PostMapping("/{id}")
    public PostDto getPost(@PathVariable("id") Long id)
    {

        return postService.getPost(id);
    }

    @PostMapping
    public PostDto createPost(@RequestBody CreatePostRequest request)
    {
        PostDto postDto = new PostDto();
        postDto.setTitle(request.getTitle());
        postDto.setText(request.getText());
        postDto.setTags(request.getTags());
        return postService.createPost(postDto);
    }

    @PutMapping("/{id}")
    public PostDto updatePost(@PathVariable("id") Long id,
                              @RequestBody UpdatePostRequest request)
    {
        PostDto postDto = new PostDto();
        postDto.setId(request.getId());
        postDto.setTitle(request.getTitle());
        postDto.setText(request.getText());
        postDto.setTags(request.getTags());
        return postService.updatePost(id, postDto);
    }

    @DeleteMapping("/{id}")
    public void deletePost(@PathVariable("id") Long id)
    {

        postService.deletePost(id);
    }

    @PostMapping("/{id}/likes")
    public int incrementLikes(@PathVariable("id") Long id)
    {
        return postService.incrementLikes(id);
    }

    @PutMapping("/{id}/image")
    public void updateImage(@PathVariable("id") Long id,
                            @RequestParam("image") MultipartFile image) throws IOException
    {
        byte[] bytes = image.getBytes();
        String contentType = image.getContentType();
        postService.updateImage(id, bytes, contentType);
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable("id") Long id)
    {
        PostImageResult result = postService.getImage(id);
        if (result == null) {
            return ResponseEntity.notFound().build();
        }
        MediaType contentType;
        if (result.getContentType() != null) {
            contentType = MediaType.parseMediaType(result.getContentType());
        } else {
            contentType = MediaType.IMAGE_JPEG;
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, contentType.toString())
                .body(result.getBytes());
    }
}

