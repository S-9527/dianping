package com.hmdp.core.blog;

import java.util.List;
import java.util.Optional;

public interface BlogRepository {

    Optional<Blog> findById(Long id);

    List<Blog> findHot(int page, int size);

    List<Blog> findByUserId(Long userId, int page, int size);

    List<Blog> findByIds(List<Long> ids);

    boolean increaseLiked(Long id);

    boolean decreaseLiked(Long id);

    void save(Blog blog);
}
