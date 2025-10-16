package com.jd.newnethp.diag.front.center.service.patient.configBits;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.export.dto.ConfigBitsDTO;

import java.util.Map;

/**
 * 描述 设置卡片标签
 * author zhangshaodi
 *
 * @date 2022/3/13 12:12
 */
public interface ConfigBitsLabelRuleService {
    /**
     * 设置权益标签
     * @param configBitsDTO
     * @param preDiagContext
     */
    Boolean runCheck(ConfigBitsDTO configBitsDTO, ConfigBits configBits, ConfigBitsContext preDiagContext, Map<String, JSONObject> supplementConfig);
}
