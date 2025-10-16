package com.jd.newnethp.diag.front.center.service.screenTool;

import lombok.Data;

import java.util.Date;

@Data
public class SurveyAnswerNotifyMsg {

    /**
     * 问卷ID
     */
    private Long surveyId;
    /**
     * 表中其中信息入库后的记录ID
     */
    private Long answerId;
    /**
     * 答卷标题
     */
    private String surveyTitle;
    /**
     * 填答具体内容
     */
    private String questionAnswer;
    /**
     * 是否有效填答 0无效问卷  1有效问卷
     */
    private int valid;
    /**
     * 区分不同的业务渠道类型，如
     * NPS_ZGBAPP_XXXXXXX
     */
    private String bussinessSource;
    /**
     * 京东pin
     */
    private String userPin;
    /**
     * 填答开始时间
     */
    private Date startTime;
    /**
     * 填答结束时间
     */
    private Date endTime;


    private int exception;
    /**
     * 业务扩展字段一
     */
    private String ext1;
    /**
     * 业务扩展字段二
     */
    private String ext2;
    /**
     * 业务扩展字段三
     */
    private String ext3;
    /**
     * 业务扩展字段四
     */
    private String ext4;
    /**
     * 业务扩展字段五
     */
    private String ext5;
    /**
     * 业务扩展字段六
     */
    private String ext6;
}
