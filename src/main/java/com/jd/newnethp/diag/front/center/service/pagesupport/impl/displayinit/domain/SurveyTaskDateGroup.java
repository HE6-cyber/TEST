package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain;

import lombok.Data;

import java.util.Date;

/**
 * 任务组
 */
@Data
public class SurveyTaskDateGroup {

    private Long taskGroupId;
    /**
     * 日期组序号
     */
    private Integer groupLevel;
    /**
     * 触发日期
     */
    private Date dateGroupTime;
    /**
     * 随访日期组名称
     */
    private String dateGroupName;
    /**
     * 任务项数量
     */
    private Integer itemCount;
    /**
     * 向某一类人发送 1.患者，2.医生
     */
    private Long sendToKindPeople;
    /**
     * 任务组起点 1：首诊结束后；2：术后；3：就诊后；4：治疗结束后
     */
    private Integer taskStartPoint;
    /**
     * 任务状态 1未进行 2进行中 3已领奖 4已完成
     */
    private Integer taskStatus;
    /**
     * 完成时间
     */
    private Date completeTime;

    /**
     * 时间线类型-1:过去,0:今天,1:将来
     */
    private Integer timeLineType;

    /**
     * 选中
     */
    private Boolean checked;

    /**
     * 星期
     */
    private String weekName;
}
