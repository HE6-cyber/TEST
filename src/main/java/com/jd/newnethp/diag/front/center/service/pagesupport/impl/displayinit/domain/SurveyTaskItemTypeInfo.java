package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain;

import lombok.Data;

import java.util.List;

/**
 * @description: TODO
 * @author: wufan13
 * @date: 2024/1/4 11:02 AM
 */
@Data
public class SurveyTaskItemTypeInfo {

    /**
     * 任务类型
     */
    private Integer itemType;

    /**
     * 任务标题
     */
    private String itemTitle;

    /**
     * 任务项
     */
    private List<SurveyTaskItem> surveyTaskItems;
}