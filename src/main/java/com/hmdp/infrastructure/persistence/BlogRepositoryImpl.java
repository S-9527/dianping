package com.hmdp.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hmdp.domain.blog.Blog;
import com.hmdp.domain.blog.BlogRepository;
import com.hmdp.infrastructure.persistence.assembler.BlogAssembler;
import com.hmdp.infrastructure.persistence.mapper.BlogMapper;
import com.hmdp.infrastructure.persistence.po.BlogPO;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class BlogRepositoryImpl implements BlogRepository {

    private final BlogMapper blogMapper;
    private final BlogAssembler assembler;

    public BlogRepositoryImpl(BlogMapper blogMapper, BlogAssembler assembler) {
        this.blogMapper = blogMapper;
        this.assembler = assembler;
    }

    @Override
    public Optional<Blog> findById(Long id) {
        return Optional.ofNullable(assembler.toDomain(blogMapper.selectById(id)));
    }

    @Override
    public void save(Blog blog) {
        BlogPO po = assembler.toPO(blog);
        blogMapper.insert(po);
        blog.setId(po.getId());
    }

    @Override
    public List<Blog> findHot(int page, int size) {
        Page<BlogPO> result = blogMapper.selectPage(new Page<>(page, size),
                new QueryWrapper<BlogPO>().orderByDesc("liked"));
        return result.getRecords().stream().map(assembler::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Blog> findByUserId(Long userId, int page, int size) {
        Page<BlogPO> result = blogMapper.selectPage(new Page<>(page, size),
                new QueryWrapper<BlogPO>().eq("user_id", userId));
        return result.getRecords().stream().map(assembler::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Blog> findByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        String idStr = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        List<BlogPO> pos = blogMapper.selectList(
                new QueryWrapper<BlogPO>().in("id", ids).last("order by field(id," + idStr + ")"));
        return pos.stream().map(assembler::toDomain).collect(Collectors.toList());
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
}
