package com.hmdp.application.dto;

import lombok.Data;

import java.util.List;

/** Feed 流滚动分页结果 */
@Data
public class ScrollResultView {
    private List<?> list;
    private Long minTime;
    private Integer offset;
}
