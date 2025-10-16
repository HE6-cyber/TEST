package com.jd.newnethp.diag.front.center.service.commoncomponent;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.Set;

/**
 * @author zhangkai317
 * @date 2023年03月28日21:49:37
 *
 * 通用组件配置处理
 */
public interface CommonComponentConfigHandel {

    String INFO_PREFIX = "ConfigHandel_";

    /**
     * 忽略代码组件异常
     * @param module
     * @param scene
     * @return
     */
    boolean isIgnoreComponentAlarm(String module,String scene,String name);


    /**
     * 是否抛出异常
     * @param scene
     * @param component
     * @return
     */
    boolean isIgnoreThrowError(String module,String scene,String component);


    @Getter
    @AllArgsConstructor
    class IgnoreThrowError{

        /**
         * 忽略抛异常场景
         */
        Set<String> ignoreScene;

        /**
         * 忽略抛异常组件
         */
        Set<String> ignoreComponent;

        /**
         * 忽略抛异常的场景加组件
         */
        Map<String,Set<String>> ignoreSceneComponent;
    }
}
