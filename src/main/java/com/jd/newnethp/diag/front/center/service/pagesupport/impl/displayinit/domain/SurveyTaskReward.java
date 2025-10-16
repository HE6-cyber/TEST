package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain;

import lombok.Data;

import java.util.List;

/**
 * 奖励
 * @author zhangkai317
 */
@Data
public class SurveyTaskReward {
    /**
     * 激励类型 1京豆 2优惠券 3追问包
     */
    private Integer rewardType;
    /**
     * 激励名称
     */
    private String rewardName;

    /**
     * 激励配置数据
     */
    private String rewardParam;

    /**
     * 激励数量
     */
    private Integer rewardCount;

    /**
     * 领取激励状态 1成功 2失败 3风控失败
     */
    private Integer receiveStatus;

    /**
     * 领取失败的戳
     */
    private String stamp;

    /**
     * 奖励icon
     */
    private String icon;

    /**
     * 奖励描述
     */
    private String desc;
    /**
     * 失败原因
     */
    private String failReason;
}
