package com.hmdp.application.blog;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.hmdp.application.auth.CurrentUser;
import com.hmdp.application.dto.ScrollResultView;
import com.hmdp.application.dto.UserView;
import com.hmdp.common.constant.RedisConstants;
import com.hmdp.common.constant.SystemConstants;
import com.hmdp.common.exception.BizException;
import com.hmdp.domain.blog.Blog;
import com.hmdp.domain.blog.BlogRepository;
import com.hmdp.domain.follow.Follow;
import com.hmdp.domain.follow.FollowRepository;
import com.hmdp.domain.user.User;
import com.hmdp.domain.user.UserRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 笔记应用服务：发布、点赞、热门、Feed 流。
 */
@Service
public class BlogAppService {

    private final BlogRepository blogRepository;
    private final FollowRepository followRepository;
    private final UserRepository userRepository;
    private final StringRedisTemplate stringRedisTemplate;

    public BlogAppService(BlogRepository blogRepository,
                          FollowRepository followRepository,
                          UserRepository userRepository,
                          StringRedisTemplate stringRedisTemplate) {
        this.blogRepository = blogRepository;
        this.followRepository = followRepository;
        this.userRepository = userRepository;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public List<Blog> findHot(Integer current) {
        List<Blog> blogs = blogRepository.findHot(current, SystemConstants.MAX_PAGE_SIZE);
        if (blogs.isEmpty()) {
            return Collections.emptyList();
        }
        batchFillAuthors(blogs);
        blogs.forEach(this::markLiked);
        return blogs;
    }

    public Blog findById(Long id) {
        Blog blog = blogRepository.findById(id).orElseThrow(() -> new BizException("博客不存在"));
        fillAuthor(blog);
        markLiked(blog);
        return blog;
    }

    public List<Blog> findByUserId(Long userId, Integer current) {
        return blogRepository.findByUserId(userId, current, SystemConstants.MAX_PAGE_SIZE);
    }

    public List<Blog> findMine(Integer current) {
        return findByUserId(CurrentUser.requireUserId(), current);
    }

    /** 点赞 / 取消点赞（Redis ZSet 去重） */
    public void toggleLike(Long blogId) {
        Long userId = CurrentUser.requireUserId();
        String key = RedisConstants.BLOG_LIKED_KEY + blogId;
        Double score = stringRedisTemplate.opsForZSet().score(key, userId.toString());
        if (score == null) {
            if (blogRepository.increaseLiked(blogId)) {
                stringRedisTemplate.opsForZSet().add(key, userId.toString(), System.currentTimeMillis());
            }
        } else {
            if (blogRepository.decreaseLiked(blogId)) {
                stringRedisTemplate.opsForZSet().remove(key, userId.toString());
            }
        }
    }

    /** 点赞 Top5 用户 */
    public List<UserView> findLikedUsers(Long blogId) {
        String key = RedisConstants.BLOG_LIKED_KEY + blogId;
        Set<String> top5 = stringRedisTemplate.opsForZSet().range(key, 0, 4);
        if (top5 == null || top5.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> ids = top5.stream().map(Long::valueOf).collect(Collectors.toList());
        return userRepository.findAllByIds(ids).stream()
                .map(user -> {
                    UserView view = new UserView();
                    BeanUtil.copyProperties(user, view);
                    return view;
                })
                .collect(Collectors.toList());
    }

    /** 发布笔记，并推送到所有粉丝的收件箱（Feed） */
    public Long publish(Blog blog) {
        Long userId = CurrentUser.requireUserId();
        blog.setUserId(userId);
        blog.setLiked(0);
        blog.setComments(0);
        blogRepository.save(blog);

        List<Follow> followers = followRepository.findByFollowUserId(userId);
        for (Follow follow : followers) {
            String key = RedisConstants.FEED_KEY + follow.getUserId();
            stringRedisTemplate.opsForZSet()
                    .add(key, blog.getId().toString(), System.currentTimeMillis());
        }
        return blog.getId();
    }

    /** 滚动分页查询关注流 */
    public ScrollResultView queryFollowFeed(Long max, Integer offset) {
        Long userId = CurrentUser.requireUserId();
        String key = RedisConstants.FEED_KEY + userId;
        Set<ZSetOperations.TypedTuple<String>> tuples = stringRedisTemplate.opsForZSet()
                .reverseRangeByScoreWithScores(key, 0, max, offset, 2);
        if (tuples == null || tuples.isEmpty()) {
            return null;
        }
        List<Long> ids = new ArrayList<>(tuples.size());
        long minTime = 0;
        int os = 1;
        for (ZSetOperations.TypedTuple<String> tuple : tuples) {
            ids.add(Long.valueOf(tuple.getValue()));
            long time = tuple.getScore().longValue();
            if (time == minTime) {
                os++;
            } else {
                minTime = time;
                os = 1;
            }
        }
        List<Blog> blogs = blogRepository.findByIds(ids);
        for (Blog blog : blogs) {
            fillAuthor(blog);
            markLiked(blog);
        }
        ScrollResultView view = new ScrollResultView();
        view.setList(blogs);
        view.setOffset(os);
        view.setMinTime(minTime);
        return view;
    }

    private void markLiked(Blog blog) {
        UserView user = CurrentUser.get();
        if (user == null) {
            return;
        }
        String key = RedisConstants.BLOG_LIKED_KEY + blog.getId();
        Double score = stringRedisTemplate.opsForZSet().score(key, user.getId().toString());
        blog.setIsLike(score != null);
    }

    private void fillAuthor(Blog blog) {
        userRepository.findById(blog.getUserId()).ifPresent(user -> {
            blog.setName(user.getNickName());
            blog.setIcon(user.getIcon());
        });
    }

    /** 批量填充作者信息，避免 N+1 */
    private void batchFillAuthors(List<Blog> blogs) {
        List<Long> userIds = blogs.stream()
                .map(Blog::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (userIds.isEmpty()) {
            return;
        }
        Map<Long, User> userMap = userRepository.findAllByIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
        for (Blog blog : blogs) {
            User user = userMap.get(blog.getUserId());
            if (user != null) {
                blog.setName(user.getNickName());
                blog.setIcon(user.getIcon());
            }
        }
    }
}
