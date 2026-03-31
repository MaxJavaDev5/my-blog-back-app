package ru.yandex.practicum.blog.service;

import org.springframework.stereotype.Service;
import ru.yandex.practicum.blog.dto.PostDto;
import ru.yandex.practicum.blog.dto.PostListResponse;
import ru.yandex.practicum.blog.model.Post;
import ru.yandex.practicum.blog.repository.CommentRepository;
import ru.yandex.practicum.blog.repository.PostRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PostService {

    private static final int PREVIEW_MAX_LENGTH = 128;

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    public PostService(PostRepository postRepository, CommentRepository commentRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }

    public PostListResponse getPosts(String search, int pageNumber, int pageSize) {
        SearchParams params = parseSearch(search);

        long totalCount = postRepository.countByFilter(params.titleSubstring, params.tags);
        int lastPage;
        if (totalCount == 0) {
            lastPage = 1;
        } else {
            lastPage = (int) ((totalCount + pageSize - 1) / pageSize);
        }

        int safePageNumber = pageNumber;
        if (safePageNumber < 1) {
            safePageNumber = 1;
        } else if (safePageNumber > lastPage) {
            safePageNumber = lastPage;
        }

        int offset = (safePageNumber - 1) * pageSize;

        List<Post> posts = postRepository.findByFilter(params.titleSubstring, params.tags, offset, pageSize);

        PostListResponse response = new PostListResponse();
        List<PostDto> postDtos = new ArrayList<>();
        for (Post post : posts) {
            PostDto dto = convertToPostDto(post, true);
            postDtos.add(dto);
        }
        response.setPosts(postDtos);
        response.setHasPrev(safePageNumber > 1);
        response.setHasNext(safePageNumber < lastPage);
        response.setLastPage(lastPage);
        return response;
    }

    public PostDto getPost(Long id) {
        Post post = findPostOrThrow(id);
        return convertToPostDto(post, false);
    }

    public PostDto createPost(PostDto request) {
        Post post = new Post();
        post.setTitle(request.getTitle());
        post.setText(request.getText());
        post.setTags(new ArrayList<>(request.getTags()));
        post.setLikesCount(0);
        post.setCommentsCount(0);

        Post saved = postRepository.save(post);
        return convertToPostDto(saved, false);
    }

    public PostDto updatePost(Long id, PostDto request) {
        Post existing = findPostOrThrow(id);
        existing.setTitle(request.getTitle());
        existing.setText(request.getText());
        existing.setTags(new ArrayList<>(request.getTags()));
        Post saved = postRepository.save(existing);
        return convertToPostDto(saved, false);
    }

    public void deletePost(Long id) {
        commentRepository.deleteByPostId(id);
        postRepository.deleteById(id);
    }

    public int incrementLikes(Long id) {
        findPostOrThrow(id);
        return postRepository.incrementLikes(id);
    }

    public void updateImage(Long id, byte[] imageBytes, String contentType) {
        findPostOrThrow(id);
        postRepository.updateImage(id, imageBytes, contentType);
    }

    public PostImageResult getImage(Long id) {
        Post post = findPostOrThrow(id);
        if (post.getImage() == null) {
            return null;
        }
        PostImageResult result = new PostImageResult();
        result.setContentType("image/jpeg");
        result.setBytes(post.getImage());
        return result;
    }

    private Post findPostOrThrow(Long id) {
        Optional<Post> optional = postRepository.findById(id);
        if (optional.isEmpty()) {
            throw new IllegalArgumentException("Post not found: " + id);
        }
        Post post = optional.get();
        int commentsCount = commentRepository.countByPostId(id);
        post.setCommentsCount(commentsCount);
        return post;
    }

    private PostDto convertToPostDto(Post post, boolean trimText) {
        PostDto dto = new PostDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        if (trimText && post.getText() != null && post.getText().length() > PREVIEW_MAX_LENGTH) {
            dto.setText(post.getText().substring(0, PREVIEW_MAX_LENGTH) + "…");
        } else {
            dto.setText(post.getText());
        }
        dto.setTags(new ArrayList<>(post.getTags()));
        dto.setLikesCount(post.getLikesCount());
        dto.setCommentsCount(post.getCommentsCount());
        return dto;
    }

    private SearchParams parseSearch(String search) {
        SearchParams params = new SearchParams();
        if (search == null || search.isBlank()) {
            return params;
        }
        String[] parts = search.split(" ");
        List<String> tags = new ArrayList<>();
        List<String> words = new ArrayList<>();
        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (trimmed.startsWith("#") && trimmed.length() > 1) {
                tags.add(trimmed.substring(1));
            } else {
                words.add(trimmed);
            }
        }
        params.tags = tags;
        if (!words.isEmpty()) {
            params.titleSubstring = String.join(" ", words);
        }
        return params;
    }

    private static class SearchParams {
        private String titleSubstring;
        private List<String> tags = new ArrayList<>();
    }

    public static class PostImageResult {
        private byte[] bytes;
        private String contentType;

        public byte[] getBytes() {
            return bytes;
        }

        public void setBytes(byte[] bytes) {
            this.bytes = bytes;
        }

        public String getContentType() {
            return contentType;
        }

        public void setContentType(String contentType) {
            this.contentType = contentType;
        }
    }
}

