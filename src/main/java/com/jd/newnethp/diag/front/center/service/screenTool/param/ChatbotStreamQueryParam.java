package com.jd.newnethp.diag.front.center.service.screenTool.param;

import lombok.Data;

import java.io.Serializable;

@Data
public class ChatbotStreamQueryParam implements Serializable {
    /**
     * 类型
     */
    private String type;
    /**
     * 文本
     */
    private String content;
    /**
     * 自定义数据
     */
    private String customJsonData;
    /**
     * 图片url
     */
    private String url;


}
