package com.tourism.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("tour_route")
public class TourRoute {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String coverImage;
    private Long categoryId;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer days;
    private String destination;
    private String description;
    private String schedule;
    private String notice;
    private String images;
    private String tags;
    private Integer sales;
    private Integer status;
    private Integer isHot;
    private Integer isRecommend;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
