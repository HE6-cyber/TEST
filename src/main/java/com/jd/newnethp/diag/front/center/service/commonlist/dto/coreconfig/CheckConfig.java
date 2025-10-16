package com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig;

import lombok.Data;

/**
 * 校验配置项
 * @author chenweixu3
 * @date 2023/3/22 4:47 PM
 **/
@Data
public class CheckConfig {

    /**
     * 校验类型（1：使用前端入参；2：使用解析后前端入参；）
     */
    private Integer checkType;
    /**
     * 校验el表达式
     */
    private String checkRuleEl;
    /**
     * 校验不通过返回异常码
     */
    private String errorCode;
    /**
     * 校验不通过返回异常说明
     */
    private String errorMsg;

}