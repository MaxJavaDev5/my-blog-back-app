create table if not exists posts (
    id bigserial primary key,
    title varchar(512) not null,
    text text not null,
    likes_count integer not null default 0,
    comments_count integer not null default 0,
    image bytea
);

create table if not exists comments (
    id bigserial primary key,
    text text not null,
    post_id bigint not null,
    constraint fk_comments_posts
        foreign key (post_id) references posts (id)
        on delete cascade
);

create table if not exists post_tags (
    post_id bigint not null,
    tag varchar(64) not null,
    constraint fk_post_tags_posts
        foreign key (post_id) references posts (id)
        on delete cascade
);

