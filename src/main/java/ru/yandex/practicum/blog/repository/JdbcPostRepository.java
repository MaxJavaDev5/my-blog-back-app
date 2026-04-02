package ru.yandex.practicum.blog.repository;

import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import ru.yandex.practicum.blog.model.Post;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcPostRepository implements PostRepository {

    private final JdbcTemplate jdbcTemplate;

    public JdbcPostRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Post save(Post post) {
        if (post.getId() == null) {
            Long id = insert(post);
            post.setId(id);
        } else {
            update(post);
        }
        return post;
    }

    private Long insert(Post post) {
        String sql = "insert into posts(title, text, likes_count, comments_count, image) " +
                "values (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, post.getTitle());
            ps.setString(2, post.getText());
            ps.setInt(3, post.getLikesCount());
            ps.setInt(4, post.getCommentsCount());
            ps.setBytes(5, post.getImage());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        if (key == null) {
            throw new IllegalStateException("Failed to get id for new post");
        }
        Long id = key.longValue();
        saveTags(id, post.getTags());
        return id;
    }

    private void update(Post post) {
        String sql = "update posts set title = ?, text = ? where id = ?";
        jdbcTemplate.update(sql, post.getTitle(), post.getText(), post.getId());
        jdbcTemplate.update("delete from post_tags where post_id = ?", post.getId());
        saveTags(post.getId(), post.getTags());
    }

    private void saveTags(Long postId, List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return;
        }
        String sql = "insert into post_tags(post_id, tag) values (?, ?)";
        for (String tag : tags) {
            jdbcTemplate.update(sql, postId, tag);
        }
    }

    @Override
    public Optional<Post> findById(Long id) {
        String sql = "select p.id, p.title, p.text, p.likes_count, p.comments_count, p.image, pt.tag " +
                "from posts p " +
                "left join post_tags pt on p.id = pt.post_id " +
                "where p.id = ?";
        List<Post> posts = mapPosts(jdbcTemplate.queryForList(sql, id));
        return posts.stream().findFirst();
    }

    @Override
    public void deleteById(Long id) {
        jdbcTemplate.update("delete from posts where id = ?", id);
    }

    @Override
    public int incrementLikes(Long id) {
        jdbcTemplate.update("update posts set likes_count = likes_count + 1 where id = ?", id);
        Integer likes = jdbcTemplate.queryForObject("select likes_count from posts where id = ?", Integer.class, id);
        if (likes == null) {
            throw new IllegalStateException("Post not found: " + id);
        }
        return likes;
    }

    @Override
    public void updateImage(Long id, byte[] image, String contentType) {
        jdbcTemplate.update("update posts set image = ? where id = ?", image, id);
    }

    @Override
    public long countByFilter(String titleSubstring, List<String> tags) {
        StringBuilder sql = new StringBuilder();
        List<Object> params = new ArrayList<>();

        sql.append("select count(distinct p.id) from posts p ");
        if (!tags.isEmpty()) {
            sql.append("join post_tags pt on p.id = pt.post_id ");
        }
        sql.append("where 1=1 ");

        if (titleSubstring != null && !titleSubstring.isBlank()) {
            sql.append("and lower(p.title) like ? ");
            params.add("%" + titleSubstring.toLowerCase() + "%");
        }

        if (!tags.isEmpty()) {
            sql.append("and pt.tag in (");
            for (int i = 0; i < tags.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
                params.add(tags.get(i));
            }
            sql.append(") ");
            sql.append("group by p.id having count(distinct pt.tag) = ? ");
            params.add(tags.size());

            List<Long> counts = jdbcTemplate.queryForList(sql.toString(), params.toArray(), Long.class);
            return (long) counts.size();
        } else {
            return DataAccessUtils.requiredSingleResult(
                    jdbcTemplate.queryForList(sql.toString(), params.toArray(), Long.class)
            );
        }
    }

    @Override
    public List<Post> findByFilter(String titleSubstring, List<String> tags, int offset, int limit) {
        StringBuilder sql = new StringBuilder();
        List<Object> params = new ArrayList<>();

        sql.append("select p.id, p.title, p.text, p.likes_count, p.comments_count, p.image, pt.tag ")
                .append("from posts p ");

        sql.append("left join post_tags pt on p.id = pt.post_id ");

        sql.append("where 1=1 ");

        if (titleSubstring != null && !titleSubstring.isBlank()) {
            sql.append("and lower(p.title) like ? ");
            params.add("%" + titleSubstring.toLowerCase() + "%");
        }

        if (!tags.isEmpty()) {
            sql.append("and p.id in (select pt2.post_id from post_tags pt2 where pt2.tag in (");
            for (int i = 0; i < tags.size(); i++) {
                if (i > 0) {
                    sql.append(",");
                }
                sql.append("?");
                params.add(tags.get(i));
            }
            sql.append(") group by pt2.post_id having count(distinct pt2.tag) = ?) ");
            params.add(tags.size());
        }

        sql.append("order by p.id desc ");
        sql.append("offset ? rows fetch next ? rows only");
        params.add(offset);
        params.add(limit);

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql.toString(), params.toArray());
        return mapPosts(rows);
    }

    private List<Post> mapPosts(List<Map<String, Object>> rows) {
        Map<Long, Post> postsById = new HashMap<>();

        for (Map<String, Object> row : rows) {
            Long id = ((Number) row.get("ID")).longValue();
            Post post = postsById.get(id);
            if (post == null) {
                post = new Post();
                post.setId(id);
                post.setTitle((String) row.get("TITLE"));
                post.setText((String) row.get("TEXT"));
                post.setLikesCount(((Number) row.get("LIKES_COUNT")).intValue());
                post.setCommentsCount(((Number) row.get("COMMENTS_COUNT")).intValue());
                post.setImage((byte[]) row.get("IMAGE"));
                postsById.put(id, post);
            }
            Object tagValue = row.get("TAG");
            if (tagValue != null) {
                post.getTags().add((String) tagValue);
            }
        }

        return new ArrayList<>(postsById.values());
    }
}

