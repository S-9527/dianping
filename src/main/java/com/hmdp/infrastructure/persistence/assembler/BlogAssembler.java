package com.hmdp.infrastructure.persistence.assembler;

import com.hmdp.domain.blog.Blog;
import com.hmdp.domain.blog.BlogComments;
import com.hmdp.infrastructure.persistence.po.BlogCommentsPO;
import com.hmdp.infrastructure.persistence.po.BlogPO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class BlogAssembler {

    public Blog toDomain(BlogPO po) {
        if (po == null) {
            return null;
        }
        Blog blog = new Blog();
        BeanUtils.copyProperties(po, blog);
        return blog;
    }

    public BlogPO toPO(Blog blog) {
        if (blog == null) {
            return null;
        }
        BlogPO po = new BlogPO();
        BeanUtils.copyProperties(blog, po);
        return po;
    }

    public BlogCommentsPO toPO(BlogComments comments) {
        if (comments == null) {
            return null;
        }
        BlogCommentsPO po = new BlogCommentsPO();
        BeanUtils.copyProperties(comments, po);
        return po;
    }
}
