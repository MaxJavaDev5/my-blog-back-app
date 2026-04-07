package ru.yandex.practicum.blog.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import ru.yandex.practicum.blog.configuration.DataSourceConfiguration;
import ru.yandex.practicum.blog.model.Comment;
import ru.yandex.practicum.blog.model.Post;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(classes = {
        DataSourceConfiguration.class,
        JdbcCommentRepository.class,
        JdbcPostRepository.class
})
@TestPropertySource(locations = "classpath:test-application.properties")
public class JdbcCommentRepositoryTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM post_tags");
        jdbcTemplate.execute("DELETE FROM posts");
    }

    @Test
    void saveAndFind_shouldWork() {
        Long postId = createPost().getId();

        Comment comment = new Comment();
        comment.setText("Comment one");
        comment.setPostId(postId);
        Comment saved = commentRepository.save(comment);

        Optional<Comment> loaded = commentRepository.findById(saved.getId());
        assertTrue(loaded.isPresent());
        assertEquals("Comment one", loaded.get().getText());
    }

    @Test
    void findByPostId_shouldReturnList() {
        Long postId = createPost().getId();

        Comment c1 = new Comment();
        c1.setText("C1");
        c1.setPostId(postId);
        commentRepository.save(c1);

        Comment c2 = new Comment();
        c2.setText("C2");
        c2.setPostId(postId);
        commentRepository.save(c2);

        List<Comment> comments = commentRepository.findByPostId(postId);
        assertEquals(2, comments.size());
    }

    @Test
    void deleteById_shouldRemoveComment() {
        Long postId = createPost().getId();
        Comment c = new Comment();
        c.setText("Delete me");
        c.setPostId(postId);
        Comment saved = commentRepository.save(c);

        commentRepository.deleteById(saved.getId());

        Optional<Comment> loaded = commentRepository.findById(saved.getId());
        assertTrue(loaded.isEmpty());
    }

    private Post createPost() {
        Post post = new Post();
        post.setTitle("Post");
        post.setText("Text");
        post.setTags(List.of("tag"));
        post.setLikesCount(0);
        post.setCommentsCount(0);
        return postRepository.save(post);
    }
}

