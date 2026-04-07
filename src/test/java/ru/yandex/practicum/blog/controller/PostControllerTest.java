package ru.yandex.practicum.blog.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ru.yandex.practicum.blog.WebConfiguration;
import ru.yandex.practicum.blog.configuration.DataSourceConfiguration;

@SpringJUnitConfig(classes = {
        DataSourceConfiguration.class,
        WebConfiguration.class
})
@WebAppConfiguration
@TestPropertySource(locations = "classpath:test-application.properties")
public class PostControllerTest {

    @Autowired
    private WebApplicationContext wac;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mockMvc;
    private Long firstPostId;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();

        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM post_tags");
        jdbcTemplate.execute("DELETE FROM posts");

        jdbcTemplate.execute("INSERT INTO posts (title, text, likes_count, comments_count, image) VALUES ('Test title','Text 1',0,0,NULL)");
        firstPostId = jdbcTemplate.queryForObject("select max(id) from posts", Long.class);
        jdbcTemplate.update("INSERT INTO post_tags (post_id, tag) VALUES (?,?)", firstPostId, "java");
        jdbcTemplate.update("INSERT INTO post_tags (post_id, tag) VALUES (?,?)", firstPostId, "spring");

        jdbcTemplate.execute("INSERT INTO posts (title, text, likes_count, comments_count, image) VALUES ('Test title 2','Text 2',0,0,NULL)");
        Long secondId = jdbcTemplate.queryForObject("select max(id) from posts", Long.class);
        jdbcTemplate.update("INSERT INTO post_tags (post_id, tag) VALUES (?,?)", secondId, "java");
    }

    @Test
    void getPosts_returnsJsonArray() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts")
                        .param("search", "")
                        .param("pageNumber", "1")
                        .param("pageSize", "10"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void createPost_acceptsJson_andPersists() throws Exception {
        String json = """
                {"title":"Created","text":"Body","tags":["new","java"]}
                """;

        mockMvc.perform(MockMvcRequestBuilders.post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.jsonPath("$.title").value("Created"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.likesCount").value(0))
                .andExpect(MockMvcResultMatchers.jsonPath("$.commentsCount").value(0));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts")
                        .param("search", "Created")
                        .param("pageNumber", "1")
                        .param("pageSize", "10"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.posts", org.hamcrest.Matchers.hasSize(1)));
    }

    @Test
    void deletePost_ok() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.delete("/api/posts/{id}", firstPostId))
                .andExpect(MockMvcResultMatchers.status().isOk());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts")
                        .param("search", "")
                        .param("pageNumber", "1")
                        .param("pageSize", "10"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.posts", org.hamcrest.Matchers.hasSize(1)));
    }

    @Test
    void filterPosts_byTagsAndTitle() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/posts")
                        .param("search", "Test #java #spring")
                        .param("pageNumber", "1")
                        .param("pageSize", "10"))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.posts", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(MockMvcResultMatchers.jsonPath("$.posts[0].title").value("Test title"));
    }
}

