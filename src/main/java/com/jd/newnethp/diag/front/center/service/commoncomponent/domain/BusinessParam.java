package com.jd.newnethp.diag.front.center.service.commoncomponent.domain;


import lombok.Builder;
import lombok.Getter;

import java.util.Map;
import java.util.concurrent.ConcurrentMap;

/**
 * 业务组件运行入参
 * @author zhangkai317
 * @data 2023年03月01日
 */
@Builder
@Getter
public class BusinessParam {

    private final String userPin;

    /**
     * 业务线---不同业务线返回的数据不同,需要胶水层支持
     */
    private final String businessLine;

    /**
     * 预问诊场景
     */
    private final String scene;

    /**
     * 前端链接入参
     */
    private final Map<String,Object> paramMap;

    /**
     * 上下文参数
     */
    private final ConcurrentMap<String,Object> contextParam;

}
