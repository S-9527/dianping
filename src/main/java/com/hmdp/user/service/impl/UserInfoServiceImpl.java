package com.hmdp.user.service.impl;

import com.hmdp.user.entity.UserInfo;
import com.hmdp.user.mapper.UserInfoMapper;
import com.hmdp.user.service.IUserInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements IUserInfoService {

}
