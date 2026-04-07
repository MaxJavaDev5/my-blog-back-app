package ru.yandex.practicum.blog.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import ru.yandex.practicum.blog.configuration.DataSourceConfiguration;
import ru.yandex.practicum.blog.model.Post;

import org.springframework.jdbc.core.JdbcTemplate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(classes = {
        DataSourceConfiguration.class,
        JdbcPostRepository.class
})
@TestPropertySource(locations = "classpath:test-application.properties")
public class JdbcPostRepositoryTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PostRepository repository;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM post_tags");
        jdbcTemplate.execute("DELETE FROM posts");
    }

    @Test
    void save_shouldAddPost() {
        Post post = new Post();
        post.setTitle("TestTitleOne");
        post.setText("TestTextOne");
        post.setTags(List.of("TestTagFirst", "TestTagSecond"));
        post.setLikesCount(0);
        post.setCommentsCount(0);

        Post saved = repository.save(post);
        Optional<Post> loaded = repository.findById(saved.getId());

        assertTrue(loaded.isPresent());
        assertEquals("TestTitleOne", loaded.get().getTitle());
        assertEquals(2, loaded.get().getTags().size());
    }

    @Test
    void findByFilter_shouldFilterByTitleAndTags() {
        Post first = new Post();
        first.setTitle("TestTitleFirstSecond");
        first.setText("TestTextA");
        first.setTags(List.of("TestTagFirst", "TestTagSecond"));
        first.setLikesCount(0);
        first.setCommentsCount(0);
        repository.save(first);

        Post second = new Post();
        second.setTitle("TestTitleFirstOnly");
        second.setText("TestTextB");
        second.setTags(List.of("TestTagFirst"));
        second.setLikesCount(0);
        second.setCommentsCount(0);
        repository.save(second);

        List<Post> filtered = repository.findByFilter("TestTitleFirst", List.of("TestTagFirst", "TestTagSecond"), 0, 10);
        assertEquals(1, filtered.size());
        assertEquals("TestTitleFirstSecond", filtered.get(0).getTitle());
    }

    @Test
    void deleteById_shouldRemovePost() {
        Post post = new Post();
        post.setTitle("TestTitleDelete");
        post.setText("TestTextDelete");
        post.setTags(List.of("TestTagDelete"));
        post.setLikesCount(0);
        post.setCommentsCount(0);

        Post saved = repository.save(post);
        repository.deleteById(saved.getId());

        Optional<Post> loaded = repository.findById(saved.getId());
        assertTrue(loaded.isEmpty());
    }
}

