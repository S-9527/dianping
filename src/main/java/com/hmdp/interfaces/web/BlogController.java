package com.hmdp.interfaces.web;

import com.hmdp.application.blog.BlogAppService;
import com.hmdp.common.result.Result;
import com.hmdp.domain.blog.Blog;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/blog")
public class BlogController {

    @Resource
    private BlogAppService blogAppService;

    @PostMapping
    public Result saveBlog(@RequestBody Blog blog) {
        return Result.ok(blogAppService.publish(blog));
    }

    @PutMapping("/like/{id}")
    public Result likeBlog(@PathVariable("id") Long id) {
        blogAppService.toggleLike(id);
        return Result.ok();
    }

    @GetMapping("/of/me")
    public Result queryMyBlog(@RequestParam(value = "current", defaultValue = "1") Integer current) {
        return Result.ok(blogAppService.findMine(current));
    }

    @GetMapping("/hot")
    public Result queryHotBlog(@RequestParam(value = "current", defaultValue = "1") Integer current) {
        return Result.ok(blogAppService.findHot(current));
    }

    @GetMapping("/{id}")
    public Result queryById(@PathVariable("id") Long id) {
        return Result.ok(blogAppService.findById(id));
    }

    @GetMapping("/likes/{id}")
    public Result queryBlogLikes(@PathVariable("id") Long id) {
        return Result.ok(blogAppService.findLikedUsers(id));
    }

    @GetMapping("/of/user")
    public Result queryBlogByUserId(
            @RequestParam(value = "current", defaultValue = "1") Integer current,
            @RequestParam("id") Long id) {
        return Result.ok(blogAppService.findByUserId(id, current));
    }

    @GetMapping("/of/follow")
    public Result queryBlogOfFollow(
            @RequestParam("lastId") Long max,
            @RequestParam(value = "offset", defaultValue = "0") Integer offset) {
        return Result.ok(blogAppService.queryFollowFeed(max, offset));
    }
}
