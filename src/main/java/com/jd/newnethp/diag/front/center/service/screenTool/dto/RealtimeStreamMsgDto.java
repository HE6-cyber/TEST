package com.jd.newnethp.diag.front.center.service.screenTool.dto;

import lombok.Data;

@Data
public class RealtimeStreamMsgDto {

    /**
     * 流式消息内容
     */
    private String text;
    /**
     * 是否结束标记
     */
    private Boolean isfinish;
    /**
     * 是否异常标记
     */
    private Boolean isError;

    /**
     * 意图
     */
    private String intent;
    /**
     * 是否是自定义回复文案
     */
    private Integer isCustomText;
}
