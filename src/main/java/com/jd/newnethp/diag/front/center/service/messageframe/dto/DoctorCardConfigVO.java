package com.jd.newnethp.diag.front.center.service.messageframe.dto;

import lombok.Data;

/**
 * @Description: 通过ducc配置 医生接诊后推送的医生卡片 接单数 好评率 响应时长的阈值 决定是否显示该值
 * @Author:liuliangliang1
 * @date:2022/9/24 16:44
 */
@Data
public class DoctorCardConfigVO {

    /**
     * 好评率
     */
    private Double goodRatio;

    /**
     * 接单数
     */
    private Double orderReceiveNum;

    /**
     * 响应时长
     */
    private Double responseTime;
}
