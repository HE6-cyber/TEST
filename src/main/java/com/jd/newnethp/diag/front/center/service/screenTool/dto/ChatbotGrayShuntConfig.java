package com.jd.newnethp.diag.front.center.service.screenTool.dto;

import lombok.Data;

import java.util.List;

/**
 * @ClassName ChatbotGrayShuntConfig
 * @Author gaoyanguo3
 * @Description
 * @Date 15:36 2025/6/26
 **/
@Data
public class ChatbotGrayShuntConfig {

    /**
     * 开关
     **/
    private Boolean switchStatus;
    /**
     * 白名单
     **/
    private List<String> whiteList;
    /**
     * 黑名单
     **/
    private List<String> blackList;
    /**
     * 比例
     **/
    private Integer shuntProportion;
}
