package com.jd.newnethp.diag.front.center.service.screenTool.dto;

import lombok.Data;

import java.util.Map;

@Data
public class UserTagNewsDTO {
    /**
     * 内容ID
     */
    private String contentId;
    /**
     * 内容类型 1、userTagNews用户标签消息 2、hotQuery热门问答 3、hotTip热门贴士 4、personalQuery个性化问答
     */
    private String contentType;
    private String tagName;
    private String tagCode;
    private String title;
    private String endText;
    //存储全量的标签问题，其中key=code,value=内容
    private Map<String, String> newsMap;
    //用于临时存储已确定的内容code
    private String newsCode;
    //用于临时存储已确定的内容
    private String newsContent;
    /**
     * 子标签
     */
    private String subTagCode;
    /**
     * 用户query
     */
    private String query;
    /**
     * query对应回复
     */
    private String queryResponse;
    /**
     * query高亮文本
     */
    private String highlights;
    /**
     * 一级类目
     */
    private String firstCategoryIds;
    /**
     * 三级类目
     */
    private String thirdCategoryIds;
}
