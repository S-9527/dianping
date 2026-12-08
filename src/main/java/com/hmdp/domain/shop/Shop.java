package com.hmdp.domain.shop;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商铺聚合根。
 */
@Data
public class Shop implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private Long typeId;
    private String images;
    private String area;
    private String address;
    private Double x;
    private Double y;
    private Long avgPrice;
    private Integer sold;
    private Integer comments;
    private Integer score;
    private String openHours;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 距离，非持久化字段，用于"附近商铺"查询结果 */
    private Double distance;

    /**
     * 领域行为：判断坐标是否合法。
     * 与其在 Service 里 if (x == null || y == null)，不如让领域对象自己回答。
     */
    public boolean hasValidCoordinate() {
        return x != null && y != null;
    }
}
