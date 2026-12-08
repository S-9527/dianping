package com.hmdp.adapter.inbound.web;

import com.hmdp.adapter.inbound.web.dto.ApiResult;
import com.hmdp.core.follow.FollowService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/follow")
public class FollowController {

    private final FollowService followService;

    public FollowController(FollowService followService) {
        this.followService = followService;
    }

    @PutMapping("/{id}/{isFollow}")
    public ApiResult follow(@PathVariable("id") Long followUserId,
                            @PathVariable("isFollow") Boolean isFollow) {
        followService.follow(UserContext.requireUserId(), followUserId, isFollow);
        return ApiResult.ok();
    }

    @GetMapping("/or/not/{id}")
    public ApiResult isFollow(@PathVariable("id") Long followUserId) {
        return ApiResult.ok(followService.isFollow(UserContext.requireUserId(), followUserId));
    }

    @GetMapping("/common/{id}")
    public ApiResult followCommons(@PathVariable Long id) {
        return ApiResult.ok(followService.findCommonFollows(UserContext.requireUserId(), id));
    }
}
