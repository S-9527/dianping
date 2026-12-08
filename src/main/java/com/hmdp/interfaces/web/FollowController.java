package com.hmdp.interfaces.web;

import com.hmdp.application.follow.FollowAppService;
import com.hmdp.common.result.Result;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/follow")
public class FollowController {

    @Resource
    private FollowAppService followAppService;

    @PutMapping("/{id}/{isFollow}")
    public Result follow(@PathVariable("id") Long followUserId,
                         @PathVariable("isFollow") Boolean isFollow) {
        followAppService.follow(followUserId, isFollow);
        return Result.ok();
    }

    @GetMapping("/or/not/{id}")
    public Result isFollow(@PathVariable("id") Long followUserId) {
        return Result.ok(followAppService.isFollow(followUserId));
    }

    @GetMapping("/common/{id}")
    public Result followCommons(@PathVariable Long id) {
        return Result.ok(followAppService.findCommonFollows(id));
    }
}
