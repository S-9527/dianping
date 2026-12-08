package com.hmdp.adapter.outbound.persistence;

import com.hmdp.adapter.outbound.persistence.mapper.BlogCommentsMapper;
import com.hmdp.core.blog.BlogComments;
import com.hmdp.core.blog.BlogCommentsRepository;
import org.springframework.stereotype.Repository;

@Repository
public class BlogCommentsRepositoryAdapter implements BlogCommentsRepository {

    private final BlogCommentsMapper mapper;
    private final Assemblers assemblers;

    public BlogCommentsRepositoryAdapter(BlogCommentsMapper mapper, Assemblers assemblers) {
        this.mapper = mapper;
        this.assemblers = assemblers;
    }

    @Override
    public void save(BlogComments comments) {
        mapper.insert(assemblers.toPO(comments));
    }
}
