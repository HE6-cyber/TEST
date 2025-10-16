package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain;

import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemDTO;
import lombok.Data;

import java.util.List;

/**
 * 随访计划item
 */
@Data
public class SurveyTaskItem {
    private SurveyTaskItemDTO surveyTaskItemDTO;

    /**
     * 转换后的奖励
     * 京豆和沟通轮次是取随访返回的奖励count数量,优惠券是所有的项相加
     */
    private List<SurveyTaskReward> rewardList;

    /**
     * 按钮名称
     */
    private String buttonName;

    /**
     * 按钮点击后要做的事
     * 1：请求，2：请求并跳转，3：请求并弹窗，4：只跳转，5：toast提示，6：只展示按钮
     */
    private Integer operationType;

    /**
     * 是否有奖励
     * 0 :无奖励,1:有奖励
     */
    private Integer haveReward;

    /**
     * icon
     */
    private String icon;

    /**
     * 标题
     */
    private String title;

    /**
     * 跳转链接
     */
    private String jumpURL;

    /**
     * 中文数字
     */
    private String chineseNum;

    /**
     * 奖励描述
     */
    private String itemRewardDesc;

    /**
     * 任务类型
     */
    private Integer itemType;
}
