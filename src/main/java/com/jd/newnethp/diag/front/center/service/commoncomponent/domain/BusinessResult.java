package com.jd.newnethp.diag.front.center.service.commoncomponent.domain;

import lombok.Builder;
import lombok.Getter;

import java.util.Map;

/**
 * 业务组件出参
 */
@Builder
@Getter
public class BusinessResult {
    /**
     * 用户pin
     */
    private final String userPin;

    /**
     * 业务线
     */
    private final String businessLine;

    /**
     * 预问诊场景值
     */
    private final String scene;

    /**
     * 具体返回值
     */
    private final Map<String,Object> result;
}
