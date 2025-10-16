package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.lang3.BooleanUtils
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 获取首页悬浮窗
 * @author zhangyafeng1
 * @date 2023-10-16 21:41
 */
class FrontFassGetIndexFloatingWindowScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetIndexFloatingWindowScript.class);
    private final String DUCC_KEY_PREFIX = "popups_floating_windows_";
    private final String DUCC_KEY_ITEM = "indexFloationgWindow";

    @Autowired
    private DuccUtil duccUtil;

    @Override
    Object run(Binding binding) {
        logger.info("FrontFassGetIndexFloatingWindowScript->run,binding:{}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();

        String tenantId = binding.getVariable("tenantId") as String;
        String pageId = binding.getVariable("pageId") as String;

        if (StringUtil.isBlank(tenantId) || StringUtil.isBlank(pageId)) {
            logger.error("FrontFassGetIndexFloatingWindowScript->run,参数错误，租户和pageId必传");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String duccKey = new StringBuilder(DUCC_KEY_PREFIX).append(pageId).append(FrontConstant.UNDER_LINE).append(tenantId).toString();
        String duccConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, duccKey, "{}");

        logger.info("FrontFassGetIndexFloatingWindowScript->run,duccKey:{}, duccConfig:{}", duccKey, duccConfig);

        JSONObject jsonConfig = JsonUtil.parseObject(duccConfig);
        JSONObject indexJsonConfig = jsonConfig.getJSONObject(DUCC_KEY_ITEM);

        // 检查启用禁用状态,true代表启用
        if (!BooleanUtils.toBoolean(indexJsonConfig.getBoolean("available"))) {
            // 未启用，直接返回空对象
            logger.info("FrontFassGetIndexFloatingWindowScript->run,已禁用");
            return resultMap;
        }

        // 返回图片和跳转链接
        resultMap.put("img", indexJsonConfig.getString("img"));
        resultMap.put("jumpUrl", indexJsonConfig.getString("jumpUrl"));
        logger.info("FrontFassGetIndexFloatingWindowScript->run,返回悬浮窗信息");
        return resultMap;
    }
}
