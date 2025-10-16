package com.jd.newnethp.diag.front.center.service.prediagguide.domain;


import lombok.Builder;
import lombok.Getter;

import java.util.Map;

@Builder
@Getter
public class PreDiagResult {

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
    private final String inquiryGuideScene;

    /**
     * 具体返回值
     */
    private final Map<String,Object> result;
}
