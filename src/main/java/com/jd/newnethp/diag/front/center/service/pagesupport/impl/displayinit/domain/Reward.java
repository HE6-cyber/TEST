package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain;

import lombok.Data;

import java.util.List;

/**
 * 奖励
 * @author zhangkai317
 */
@Data
public class Reward {

    /**
     * 失败文案
     */
    private String failWord;

    /**
     * 背景图
     */
    private String backgroundImage;

    /**
     * 成功领取的奖励
     */

    private List<SurveyTaskReward> successList;

    /**
     * 领取失败的奖励
     */
    private List<SurveyTaskReward> failList;
}
