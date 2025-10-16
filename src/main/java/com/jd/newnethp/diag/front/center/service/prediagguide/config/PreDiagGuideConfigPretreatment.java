package com.jd.newnethp.diag.front.center.service.prediagguide.config;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BeanDependencyNode;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 预问诊配置预处理
 * @author zhangkai317
 * @data 2023年01月05日
 *
 */
public interface PreDiagGuideConfigPretreatment {

    String FINAL_DEMOTION_SCENE = "finalDefault";

    /**
     * 根据预问诊场景查询配置
     * @param scene
     * @return
     */
    BusinessConfig getConfigByScene(String scene);

    /**
     * 获取运行节点
     * @param scene
     * @return
     */
    List<BeanDependencyNode> getNodeByScene(String scene);

    /**
     * 获取json配置
     * @param scene
     * @return
     */
    List<JSONObject> getJsonConfigByScene(String scene);

    /**
     * 多线程获取超时时长
     * @return
     */
    long getTimeout(BusinessModuleEnum businessModuleEnum, String componentName);

    /**
     * 获取降级配置
     * @param scene
     * @return
     */
    PreDiagSceneDemotionConfig getDemotionConfig(String scene);

    @Getter
    @AllArgsConstructor
    class PreDiagSceneDemotionConfig{

        //是否自定义告警
        private final Boolean isAlarmWarning;

        /**
         * 是否抛出异常
         */
        private final Boolean isThrowError;

        /**
         * 最终降级场景
         */
        private final String finalDemotionScene;
    }

    @Getter
    @AllArgsConstructor
    class BusinessModelTimeoutConfig{

        //默认超时时长
        private final Long defaultTimeout;

        /**
         * 组件超时时长
         */
        private final Map<String,Long> componentTimeout;
    }


}
