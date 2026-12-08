package com.hmdp.shop.api.service;

import com.hmdp.common.result.Result;
import com.hmdp.shop.api.entity.ShopType;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;


public interface IShopTypeService extends IService<ShopType> {

    Result querySort();
}
