package com.jd.newnethp.diag.front.center.service.prediagguide.domain;

import lombok.Builder;
import lombok.Getter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 预问诊入参
 * @author zhangkai317
 * @date 2023年02月01日
 */
@Builder
@Getter
public class PreDiagParam {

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
}
