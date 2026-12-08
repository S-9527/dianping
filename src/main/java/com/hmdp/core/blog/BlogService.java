package com.hmdp.core.blog;

import com.hmdp.core.port.FeedPort;
import com.hmdp.core.port.LikePort;
import com.hmdp.core.user.User;
import com.hmdp.core.user.UserRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 笔记用例：发布、点赞、热门、Feed 流。
 * 依赖 LikePort / FeedPort 两个端口，不直接碰 Redis。
 */
public class BlogService {

    public static final int MAX_PAGE_SIZE = 10;
    private static final String BLOG_LIKED_KEY = "blog:liked:";

    private final BlogRepository blogRepository;
    private final UserRepository userRepository;
    private final com.hmdp.core.follow.FollowRepository followRepository;
    private final LikePort likePort;
    private final FeedPort feedPort;

    public BlogService(BlogRepository blogRepository,
                       UserRepository userRepository,
                       com.hmdp.core.follow.FollowRepository followRepository,
                       LikePort likePort,
                       FeedPort feedPort) {
        this.blogRepository = blogRepository;
        this.userRepository = userRepository;
        this.followRepository = followRepository;
        this.likePort = likePort;
        this.feedPort = feedPort;
    }

    public List<Blog> findHot(int current, Long currentUserId) {
        List<Blog> blogs = blogRepository.findHot(current, MAX_PAGE_SIZE);
        if (blogs.isEmpty()) {
            return Collections.emptyList();
        }
        batchFillAuthors(blogs);
        for (Blog blog : blogs) {
            markLiked(blog, currentUserId);
        }
        return blogs;
    }

    public Blog findById(Long id, Long currentUserId) {
        Blog blog = blogRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("博客不存在"));
        fillAuthor(blog);
        markLiked(blog, currentUserId);
        return blog;
    }

    public List<Blog> findByUserId(Long userId, int current) {
        return blogRepository.findByUserId(userId, current, MAX_PAGE_SIZE);
    }

    /** 点赞 / 取消点赞 */
    public void toggleLike(Long blogId, Long userId) {
        String key = BLOG_LIKED_KEY + blogId;
        if (!likePort.isLiked(key, userId)) {
            if (blogRepository.increaseLiked(blogId)) {
                likePort.like(key, userId);
            }
        } else {
            if (blogRepository.decreaseLiked(blogId)) {
                likePort.unlike(key, userId);
            }
        }
    }

    public List<User> findLikedUsers(Long blogId) {
        List<Long> ids = likePort.topLikedUserIds(BLOG_LIKED_KEY + blogId, 5);
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        return userRepository.findAllByIds(ids);
    }

    /** 发布笔记并推送到粉丝收件箱 */
    public Long publish(Blog blog) {
        blogRepository.save(blog);
        List<com.hmdp.core.follow.Follow> followers =
                followRepository.findByFollowUserId(blog.getUserId());
        long now = System.currentTimeMillis();
        for (com.hmdp.core.follow.Follow follow : followers) {
            feedPort.push(follow.getUserId(), blog.getId(), now);
        }
        return blog.getId();
    }

    /** 关注流滚动分页 */
    public FeedPageResult queryFollowFeed(Long userId, long max, int offset) {
        FeedPort.FeedPage page = feedPort.reverseRangeByScore(userId, max, offset, 2);
        if (page.getIds().isEmpty()) {
            return null;
        }
        List<Blog> blogs = blogRepository.findByIds(page.getIds());
        for (Blog blog : blogs) {
            fillAuthor(blog);
            markLiked(blog, userId);
        }
        return new FeedPageResult(blogs, page.getMinTime(), page.getOffset());
    }

    private void markLiked(Blog blog, Long userId) {
        if (userId == null) {
            return;
        }
        blog.setIsLike(likePort.isLiked(BLOG_LIKED_KEY + blog.getId(), userId));
    }

    private void fillAuthor(Blog blog) {
        userRepository.findById(blog.getUserId()).ifPresent(user ->
                blog.markAuthor(user.getNickName(), user.getIcon()));
    }

    private void batchFillAuthors(List<Blog> blogs) {
        List<Long> ids = new ArrayList<>();
        for (Blog blog : blogs) {
            if (blog.getUserId() != null && !ids.contains(blog.getUserId())) {
                ids.add(blog.getUserId());
            }
        }
        if (ids.isEmpty()) {
            return;
        }
        Map<Long, User> map = new HashMap<>();
        for (User user : userRepository.findAllByIds(ids)) {
            map.put(user.getId(), user);
        }
        for (Blog blog : blogs) {
            User user = map.get(blog.getUserId());
            if (user != null) {
                blog.markAuthor(user.getNickName(), user.getIcon());
            }
        }
    }

    /** 关注流分页结果 */
    public static class FeedPageResult {
        private final List<Blog> list;
        private final long minTime;
        private final int offset;

        public FeedPageResult(List<Blog> list, long minTime, int offset) {
            this.list = list;
            this.minTime = minTime;
            this.offset = offset;
        }

        public List<Blog> getList() { return list; }
        public long getMinTime() { return minTime; }
        public int getOffset() { return offset; }
    }
}
