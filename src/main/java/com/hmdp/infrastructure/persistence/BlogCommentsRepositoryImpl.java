package com.hmdp.infrastructure.persistence;

import com.hmdp.domain.blog.BlogComments;
import com.hmdp.domain.blog.BlogCommentsRepository;
import com.hmdp.infrastructure.persistence.assembler.BlogAssembler;
import com.hmdp.infrastructure.persistence.mapper.BlogCommentsMapper;
import org.springframework.stereotype.Repository;

@Repository
public class BlogCommentsRepositoryImpl implements BlogCommentsRepository {

    private final BlogCommentsMapper blogCommentsMapper;
    private final BlogAssembler assembler;

    public BlogCommentsRepositoryImpl(BlogCommentsMapper blogCommentsMapper, BlogAssembler assembler) {
        this.blogCommentsMapper = blogCommentsMapper;
        this.assembler = assembler;
    }

    @Override
    public void save(BlogComments comments) {
        blogCommentsMapper.insert(assembler.toPO(comments));
    }
}
