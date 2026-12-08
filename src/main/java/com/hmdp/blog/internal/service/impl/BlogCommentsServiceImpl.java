package com.hmdp.blog.internal.service.impl;

import com.hmdp.blog.api.entity.BlogComments;
import com.hmdp.blog.internal.mapper.BlogCommentsMapper;
import com.hmdp.blog.api.service.IBlogCommentsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;


@Service
public class BlogCommentsServiceImpl extends ServiceImpl<BlogCommentsMapper, BlogComments> implements IBlogCommentsService {

}
