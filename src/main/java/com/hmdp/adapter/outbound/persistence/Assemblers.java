package com.hmdp.adapter.outbound.persistence;

import com.hmdp.adapter.outbound.persistence.mapper.VoucherMapper;
import com.hmdp.adapter.outbound.persistence.po.*;
import com.hmdp.core.blog.Blog;
import com.hmdp.core.blog.BlogComments;
import com.hmdp.core.follow.Follow;
import com.hmdp.core.seckill.VoucherOrder;
import com.hmdp.core.shop.Shop;
import com.hmdp.core.shop.ShopType;
import com.hmdp.core.user.User;
import com.hmdp.core.user.UserInfo;
import com.hmdp.core.voucher.SeckillVoucher;
import com.hmdp.core.voucher.Voucher;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

/**
 * PO ↔ 领域对象 的转换集中地。
 *
 * 这里用 Spring 的 BeanUtils 只是为了省代码；
 * 核心（com.hmdp.core）完全不知道这个类的存在。
 */
@Component
public class Assemblers {

    public User toUser(UserPO po) {
        if (po == null) return null;
        User u = new User();
        BeanUtils.copyProperties(po, u);
        return u;
    }

    public UserPO toPO(User u) {
        if (u == null) return null;
        UserPO po = new UserPO();
        BeanUtils.copyProperties(u, po);
        return po;
    }

    public UserInfo toUserInfo(UserInfoPO po) {
        if (po == null) return null;
        UserInfo info = new UserInfo();
        BeanUtils.copyProperties(po, info);
        return info;
    }

    public UserInfoPO toPO(UserInfo info) {
        if (info == null) return null;
        UserInfoPO po = new UserInfoPO();
        BeanUtils.copyProperties(info, po);
        return po;
    }

    public Shop toShop(ShopPO po) {
        if (po == null) return null;
        Shop s = new Shop();
        BeanUtils.copyProperties(po, s);
        return s;
    }

    public ShopPO toPO(Shop s) {
        if (s == null) return null;
        ShopPO po = new ShopPO();
        BeanUtils.copyProperties(s, po);
        return po;
    }

    public ShopType toShopType(ShopTypePO po) {
        if (po == null) return null;
        ShopType t = new ShopType();
        BeanUtils.copyProperties(po, t);
        return t;
    }

    public Blog toBlog(BlogPO po) {
        if (po == null) return null;
        Blog b = new Blog();
        BeanUtils.copyProperties(po, b);
        return b;
    }

    public BlogPO toPO(Blog b) {
        if (b == null) return null;
        BlogPO po = new BlogPO();
        BeanUtils.copyProperties(b, po);
        return po;
    }

    public BlogCommentsPO toPO(BlogComments c) {
        if (c == null) return null;
        BlogCommentsPO po = new BlogCommentsPO();
        BeanUtils.copyProperties(c, po);
        return po;
    }

    public Follow toFollow(FollowPO po) {
        if (po == null) return null;
        Follow f = new Follow();
        BeanUtils.copyProperties(po, f);
        return f;
    }

    public FollowPO toPO(Follow f) {
        if (f == null) return null;
        FollowPO po = new FollowPO();
        BeanUtils.copyProperties(f, po);
        return po;
    }

    public Voucher toVoucher(VoucherPO po) {
        if (po == null) return null;
        Voucher v = new Voucher();
        BeanUtils.copyProperties(po, v);
        return v;
    }

    public Voucher toVoucher(VoucherMapper.VoucherWithSeckillView view) {
        if (view == null) return null;
        Voucher v = new Voucher();
        BeanUtils.copyProperties(view, v);
        return v;
    }

    public VoucherPO toPO(Voucher v) {
        if (v == null) return null;
        VoucherPO po = new VoucherPO();
        BeanUtils.copyProperties(v, po);
        return po;
    }

    public SeckillVoucher toSeckillVoucher(SeckillVoucherPO po) {
        if (po == null) return null;
        SeckillVoucher sv = new SeckillVoucher();
        BeanUtils.copyProperties(po, sv);
        return sv;
    }

    public SeckillVoucherPO toPO(SeckillVoucher sv) {
        if (sv == null) return null;
        SeckillVoucherPO po = new SeckillVoucherPO();
        BeanUtils.copyProperties(sv, po);
        return po;
    }

    public VoucherOrder toOrder(VoucherOrderPO po) {
        if (po == null) return null;
        VoucherOrder o = new VoucherOrder();
        BeanUtils.copyProperties(po, o);
        return o;
    }

    public VoucherOrderPO toPO(VoucherOrder o) {
        if (o == null) return null;
        VoucherOrderPO po = new VoucherOrderPO();
        BeanUtils.copyProperties(o, po);
        return po;
    }
}
