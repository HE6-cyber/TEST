package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 获取专家工作室楼层配置
 * @link https://joyspace.jd.com/pages/Pz9Uex59uUw6bEVi7rlk
 * @author zhangyafeng1
 * @date 2023-08-30 12:15
 */
class GetExpertStudioConfigScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(GetExpertStudioConfigScript.class);

    @Autowired
    private DuccUtil duccUtil;

    @Override
    Object run(Binding binding) {
        // 返回的结果对象
        Map result = new HashMap();
        String tenantId = "";
        String lineCode = "";
        if (binding.hasVariable("tenantId")) {
            tenantId = binding.getVariable("tenantId") as String;
        }
        if (binding.hasVariable("lineCode")) {
            lineCode = binding.getVariable("lineCode") as String;
        }

        if (StringUtil.isBlank(tenantId) || StringUtil.isBlank(lineCode)) {
            logger.error("GetExpertStudioConfigScript->run,参数为空错误,tenantId:{}, lineCode:{}, diseaseName:{}", tenantId, lineCode, diseaseName);
            return result;
        }

        // 拼接组装ducckey
        String duccKey = new StringBuilder("expert_studio_").append(lineCode).append(FrontConstant.UNDER_LINE).append(tenantId).toString();
        // 获取ducc配置，用现在的数据当默认值
        String config = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, duccKey, "{}");
        JSONObject jsonObject = JsonUtil.parseObject(config);


        result.put("title", jsonObject.get("title"));
        result.put("subtitle", jsonObject.get("subtitle"));
        result.put("cornerImg", jsonObject.get("cornerImg"));
        return result;
    }
}
