package ru.yandex.practicum.blog.service;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.yandex.practicum.blog.dto.PostDto;
import ru.yandex.practicum.blog.dto.PostListResponse;
import ru.yandex.practicum.blog.repository.JdbcCommentRepository;
import ru.yandex.practicum.blog.repository.JdbcPostRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PostServiceTest {

    private PostService postService;

    @BeforeEach
    void setUp() throws SQLException {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:post_service_test_" + System.nanoTime()
                + ";DB_CLOSE_DELAY=-1;MODE=PostgreSQL");
        dataSource.setUser("sa");
        dataSource.setPassword("");

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("create table posts(" +
                    "id bigserial primary key," +
                    "title varchar(512) not null," +
                    "text text not null," +
                    "likes_count integer not null default 0," +
                    "comments_count integer not null default 0," +
                    "image bytea" +
                    ")");
            statement.execute("create table comments(" +
                    "id bigserial primary key," +
                    "text text not null," +
                    "post_id bigint not null)");
            statement.execute("create table post_tags(" +
                    "post_id bigint not null," +
                    "tag varchar(64) not null)");
        }

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        JdbcPostRepository postRepository = new JdbcPostRepository(jdbcTemplate);
        JdbcCommentRepository commentRepository = new JdbcCommentRepository(jdbcTemplate);
        postService = new PostService(postRepository, commentRepository);

        PostDto post1 = new PostDto();
        post1.setTitle("First post");
        post1.setText("Some text");
        post1.setTags(List.of("java", "spring"));
        postService.createPost(post1);

        PostDto post2 = new PostDto();
        post2.setTitle("Second post");
        post2.setText("Other text");
        post2.setTags(List.of("spring"));
        postService.createPost(post2);
    }

    @Test
    void getPosts_shouldReturnPagedList() {
        PostListResponse response = postService.getPosts("", 1, 10);
        assertFalse(response.getPosts().isEmpty());
        assertEquals(1, response.getLastPage());
    }

    @Test
    void createPost_shouldSetZeroCounts() {
        PostDto request = new PostDto();
        request.setTitle("New");
        request.setText("New text");
        request.setTags(List.of("tag"));

        PostDto created = postService.createPost(request);

        assertNotNull(created.getId());
        assertEquals(0, created.getLikesCount());
        assertEquals(0, created.getCommentsCount());
    }
}

