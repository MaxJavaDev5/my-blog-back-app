package ru.yandex.practicum.blog.repository;

import ru.yandex.practicum.blog.model.Post;

import java.util.List;
import java.util.Optional;

public interface PostRepository {

    Post save(Post post);

    Optional<Post> findById(Long id);

    void deleteById(Long id);

    int incrementLikes(Long id);

    void updateImage(Long id, byte[] image, String contentType);

    long countByFilter(String titleSubstring, List<String> tags);

    List<Post> findByFilter(String titleSubstring, List<String> tags, int offset, int limit);
}

