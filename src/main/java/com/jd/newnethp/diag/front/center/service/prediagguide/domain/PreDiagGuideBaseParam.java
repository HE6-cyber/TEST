package com.jd.newnethp.diag.front.center.service.prediagguide.domain;


import com.jd.newnethp.diag.front.center.service.commoncomponent.ComponentDataHandel;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.Map;
import java.util.concurrent.ConcurrentMap;

@Getter
@SuperBuilder
public class PreDiagGuideBaseParam implements ComponentDataHandel {
    /**
     * userPin
     */
    private final String userPin;

    /**
     * 场景
     */
    private final String scene;

    /**
     * 页面参数
     */
    @Getter(AccessLevel.NONE)
    private final Map<String,Object> paramMap;

    /**
     * 上下文参数
     */
    @Getter(AccessLevel.NONE)
    private final ConcurrentMap<String,Object> contextParam;

    /**
     * 获取上下文val
     * @param key
     * @param className
     * @param <T>
     * @return
     */
    public <T> T findContextVal(String key, Class<T> className) {
        return findVal(contextParam,key,className);
    }

    /**
     * 获取入参map
     * @param key
     * @param className
     * @param <T>
     * @return
     */
    public <T> T findParamVal(String key, Class<T> className) {
        return findVal(paramMap,key,className);
    }
}
