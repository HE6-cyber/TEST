package com.jd.newnethp.diag.front.center.service.patient.iconbubble.domain;

import lombok.Data;

/**
 * 用户身份标签信息
 */
@Data
public class DiagnoseBubble {
    /**
     * 用标签图片
     */
    private String tipImg;
    /**
     * 用户标签类型 0 普通 1 PLUS 2 新人
     */
    private Integer bubbleType;
}
