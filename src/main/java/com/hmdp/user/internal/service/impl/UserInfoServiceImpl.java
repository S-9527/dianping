package com.hmdp.user.internal.service.impl;

import com.hmdp.user.api.entity.UserInfo;
import com.hmdp.user.internal.mapper.UserInfoMapper;
import com.hmdp.user.api.service.IUserInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements IUserInfoService {

}
