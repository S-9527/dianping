package com.hmdp.domain.blog;

import java.util.List;
import java.util.Optional;

public interface BlogRepository {

    Optional<Blog> findById(Long id);

    void save(Blog blog);

    List<Blog> findHot(int page, int size);

    List<Blog> findByUserId(Long userId, int page, int size);

    List<Blog> findByIds(List<Long> ids);

    /** 点赞数 +1，返回是否成功 */
    boolean increaseLiked(Long id);

    /** 点赞数 -1，返回是否成功 */
    boolean decreaseLiked(Long id);
}
