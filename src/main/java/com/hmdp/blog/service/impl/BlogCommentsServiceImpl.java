package com.hmdp.blog.service.impl;

import com.hmdp.blog.entity.BlogComments;
import com.hmdp.blog.mapper.BlogCommentsMapper;
import com.hmdp.blog.service.IBlogCommentsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;


@Service
public class BlogCommentsServiceImpl extends ServiceImpl<BlogCommentsMapper, BlogComments> implements IBlogCommentsService {

}
