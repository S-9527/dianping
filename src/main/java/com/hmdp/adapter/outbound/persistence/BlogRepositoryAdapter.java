package com.hmdp.adapter.outbound.persistence;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hmdp.adapter.outbound.persistence.mapper.BlogMapper;
import com.hmdp.adapter.outbound.persistence.po.BlogPO;
import com.hmdp.core.blog.Blog;
import com.hmdp.core.blog.BlogRepository;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class BlogRepositoryAdapter implements BlogRepository {

    private final BlogMapper blogMapper;
    private final Assemblers assemblers;

    public BlogRepositoryAdapter(BlogMapper blogMapper, Assemblers assemblers) {
        this.blogMapper = blogMapper;
        this.assemblers = assemblers;
    }

    @Override
    public Optional<Blog> findById(Long id) {
        return Optional.ofNullable(assemblers.toBlog(blogMapper.selectById(id)));
    }

    @Override
    public List<Blog> findHot(int page, int size) {
        Page<BlogPO> result = blogMapper.selectPage(new Page<>(page, size),
                new QueryWrapper<BlogPO>().orderByDesc("liked"));
        return result.getRecords().stream().map(assemblers::toBlog).collect(Collectors.toList());
    }

    @Override
    public List<Blog> findByUserId(Long userId, int page, int size) {
        Page<BlogPO> result = blogMapper.selectPage(new Page<>(page, size),
                new QueryWrapper<BlogPO>().eq("user_id", userId));
        return result.getRecords().stream().map(assemblers::toBlog).collect(Collectors.toList());
    }

    @Override
    public List<Blog> findByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        String idStr = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        return blogMapper.selectList(new QueryWrapper<BlogPO>()
                        .in("id", ids).last("order by field(id," + idStr + ")"))
                .stream().map(assemblers::toBlog).collect(Collectors.toList());
    }

    @Override
    public boolean increaseLiked(Long id) {
        return blogMapper.update(null,
                new UpdateWrapper<BlogPO>().setSql("liked = liked + 1").eq("id", id)) > 0;
    }

    @Override
    public boolean decreaseLiked(Long id) {
        return blogMapper.update(null,
                new UpdateWrapper<BlogPO>().setSql("liked = liked - 1").eq("id", id)) > 0;
    }

    @Override
    public void save(Blog blog) {
        BlogPO po = assemblers.toPO(blog);
        blogMapper.insert(po);
        blog.setId(po.getId());
    }
}
