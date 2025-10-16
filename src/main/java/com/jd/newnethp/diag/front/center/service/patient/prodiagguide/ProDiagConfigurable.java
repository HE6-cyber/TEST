package com.jd.newnethp.diag.front.center.service.patient.prodiagguide;

import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.GreetingConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ProDiagConfigurable {

    /**
     * 获取导诊语配置明细
     * @param duccKey
     * @return
     */
    GreetingConfig getGuideDetail(String duccKey,Map<String,Object> env);

    /**
     * 获取导诊语核心配置
     * @return
     */
    BusinessConfig getGuideCore();

    /**
     * 获取签名配置
     * @return
     */
    String getSignConfig(String duccKey);

    /**
     * 是否报警
     * @param specialParam
     * @return true 报警 false 不报警
     */
    boolean isAlarmWarning(String specialParam);

    /**
     * 获取分诊配置
     * @return
     */
    AITriageConfig getAiTriageConfig();

    @Getter
    @AllArgsConstructor
    class AITriageConfig{
        // 需要答题的预问诊场景值
        private final Set<String> needAnswerInquiryGuideScene;

        private final Map<String,List<ObtainScaleConditionConfig>> mapping;
    }

    /**
     * 获取量表条件配置
     */
    @Getter
    @AllArgsConstructor
    class ObtainScaleConditionConfig{
        private final List<Long> departmentCodes;

        private final Long scaleId;
    }
}




