package com.hmdp.adapter.inbound.web;

import com.hmdp.adapter.inbound.web.dto.ApiResult;
import com.hmdp.core.blog.Blog;
import com.hmdp.core.blog.BlogService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/blog")
public class BlogController {

    private final BlogService blogService;

    public BlogController(BlogService blogService) {
        this.blogService = blogService;
    }

    @PostMapping
    public ApiResult saveBlog(@RequestBody Blog blog) {
        Long userId = UserContext.requireUserId();
        Blog toPublish = Blog.publish(userId, blog.getTitle(), blog.getImages(), blog.getContent());
        toPublish.setShopId(blog.getShopId());
        return ApiResult.ok(blogService.publish(toPublish));
    }

    @PutMapping("/like/{id}")
    public ApiResult likeBlog(@PathVariable("id") Long id) {
        blogService.toggleLike(id, UserContext.requireUserId());
        return ApiResult.ok();
    }

    @GetMapping("/of/me")
    public ApiResult queryMyBlog(@RequestParam(value = "current", defaultValue = "1") Integer current) {
        return ApiResult.ok(blogService.findByUserId(UserContext.requireUserId(), current));
    }

    @GetMapping("/hot")
    public ApiResult queryHotBlog(@RequestParam(value = "current", defaultValue = "1") Integer current) {
        return ApiResult.ok(blogService.findHot(current, UserContext.currentUserIdOrNull()));
    }

    @GetMapping("/{id}")
    public ApiResult queryById(@PathVariable("id") Long id) {
        return ApiResult.ok(blogService.findById(id, UserContext.currentUserIdOrNull()));
    }

    @GetMapping("/likes/{id}")
    public ApiResult queryBlogLikes(@PathVariable("id") Long id) {
        return ApiResult.ok(blogService.findLikedUsers(id));
    }

    @GetMapping("/of/user")
    public ApiResult queryBlogByUserId(
            @RequestParam(value = "current", defaultValue = "1") Integer current,
            @RequestParam("id") Long id) {
        return ApiResult.ok(blogService.findByUserId(id, current));
    }

    @GetMapping("/of/follow")
    public ApiResult queryBlogOfFollow(
            @RequestParam("lastId") Long max,
            @RequestParam(value = "offset", defaultValue = "0") Integer offset) {
        BlogService.FeedPageResult result =
                blogService.queryFollowFeed(UserContext.requireUserId(), max, offset);
        if (result == null) {
            return ApiResult.ok();
        }
        java.util.Map<String, Object> body = new java.util.HashMap<>();
        body.put("list", result.getList());
        body.put("minTime", result.getMinTime());
        body.put("offset", result.getOffset());
        return ApiResult.ok(body);
    }
}
