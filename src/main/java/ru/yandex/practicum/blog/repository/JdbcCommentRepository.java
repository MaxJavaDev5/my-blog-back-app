package ru.yandex.practicum.blog.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.blog.model.Comment;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcCommentRepository implements CommentRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcCommentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Comment save(Comment comment)
    {
        if (comment.getId() == null)
        {
            String sql = "insert into comments(text, post_id) values (?, ?)";
            jdbcTemplate.update(sql, comment.getText(), comment.getPostId());
            Long id = jdbcTemplate.queryForObject("select max(id) from comments", Long.class);
            comment.setId(id);
        } else {
            String sql = "update comments set text = ? where id = ?";
            jdbcTemplate.update(sql, comment.getText(), comment.getId());
        }
        return comment;
    }

    @Override
    public Optional<Comment> findById(Long id) {
        List<Comment> comments = jdbcTemplate.query(
                "select id, text, post_id from comments where id = ?",
                (rs, rowNum) -> {
                    Comment comment = new Comment();
                    comment.setId(rs.getLong("id"));
                    comment.setText(rs.getString("text"));
                    comment.setPostId(rs.getLong("post_id"));
                    return comment;
                },
                id
        );
        if (comments.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(comments.get(0));
    }

    @Override
    public List<Comment> findByPostId(Long postId) {
        return jdbcTemplate.query(
                "select id, text, post_id from comments where post_id = ? order by id",
                (rs, rowNum) -> {
                    Comment comment = new Comment();
                    comment.setId(rs.getLong("id"));
                    comment.setText(rs.getString("text"));
                    comment.setPostId(rs.getLong("post_id"));
                    return comment;
                },
                postId
        );
    }

    @Override
    public void deleteById(Long id) {

        jdbcTemplate.update("delete from comments where id = ?", id);
    }

    @Override
    public void deleteByPostId(Long postId) {

        jdbcTemplate.update("delete from comments where post_id = ?", postId);
    }

    @Override
    public int countByPostId(Long postId) {
        Integer count = jdbcTemplate.queryForObject(
                "select count(*) from comments where post_id = ?",
                Integer.class,
                postId
        );
        if (count == null) {
            return 0;
        }
        return count;
    }
}

