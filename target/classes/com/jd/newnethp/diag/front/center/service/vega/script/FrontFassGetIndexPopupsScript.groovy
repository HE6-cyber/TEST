package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONArray
import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.lang3.BooleanUtils
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime

/**
 * 获取弹窗
 * @author zhangyafeng1
 * @date 2023-10-16 17:02
 */
class FrontFassGetIndexPopupsScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassGetIndexPopupsScript.class);

    private final String DUCC_KEY_PREFIX = "popups_floating_windows_";
    private final String DUCC_KEY_ITEM = "indexPopups";



    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @Override
    Object run(Binding binding) {
        logger.info("FrontFassGetIndexPopupsScript->run,binding:{}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();

        String tenantId = binding.getVariable("tenantId") as String;
        String pageId = binding.getVariable("pageId") as String;
        String pin = binding.getVariable("pin") as String;

        if (StringUtil.isBlank(tenantId) || StringUtil.isBlank(pageId)) {
            logger.error("FrontFassGetIndexPopupsScript->run,参数错误，租户和item必传");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        String duccKey = new StringBuilder(DUCC_KEY_PREFIX).append(pageId).append(FrontConstant.UNDER_LINE).append(tenantId).toString();
        String duccConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, duccKey, "{}");

        logger.info("FrontFassGetIndexPopupsScript->run,duccKey:{}, duccConfig:{}", duccKey, duccConfig);

        JSONObject jsonConfig = JsonUtil.parseObject(duccConfig);
        JSONObject indexJsonConfig = jsonConfig.getJSONObject(DUCC_KEY_ITEM);

        // 检查启用禁用状态,true代表启用
        if (!BooleanUtils.toBoolean(indexJsonConfig.getBoolean("available"))) {
            // 未启用，直接返回空对象
            logger.info("FrontFassGetIndexPopupsScript->run,已禁用");
            return resultMap;
        }

        // 检查有效期
        JSONArray dateRange = indexJsonConfig.getJSONArray("dateRange");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = TimeUtil.stringTolocalDateTime(dateRange.getString(0));
        LocalDateTime end = TimeUtil.stringTolocalDateTime(dateRange.getString(1));
        if (now.isBefore(start) || now.isAfter(end)) {
            logger.info("FrontFassGetIndexPopupsScript->run,不在有效期");
            // 当前时间早于start 或 当前时间晚于end，直接返回空对象
            return resultMap;
        }

        // 检查是否登录，用户未登录就不必检查弹出频率了，每次都弹窗
        if (StringUtil.isBlank(pin)) {
            resultMap.put("img", indexJsonConfig.getString("img"));
            resultMap.put("jumpUrl", indexJsonConfig.getString("jumpUrl"));
            logger.info("FrontFassGetIndexPopupsScript->run,未登录");
            return resultMap;
        }

        // 用户登录了，检查弹出频率
        UserOperateMarkDTO dto = buildUserOperateMarkDTO(pin, indexJsonConfig);
        Boolean isRead = userOperateMarkExportRpc.isRead(dto);
        if (isRead) {
            logger.info("FrontFassGetIndexPopupsScript->run,已弹出过未到下次可弹出时间");
            // 返回true表示已经弹过窗了，本次不再弹窗
            return resultMap;
        }
        // 计算弹窗超时时间，单位为秒
        Long timeOutLong = Long.valueOf(indexJsonConfig.getInteger("frequency")*3600);
        // 返回图片和下次弹窗时间
        resultMap.put("img", indexJsonConfig.getString("img"));
        resultMap.put("jumpUrl", indexJsonConfig.getString("jumpUrl"));
        // 多少秒过期，也就是多少秒之后可以再次弹窗
        resultMap.put("timeout", timeOutLong);
        resultMap.put("appEnum", indexJsonConfig.getInteger("appEnum"));
        resultMap.put("operateType", indexJsonConfig.getLong("operateType"));
        resultMap.put("spare", indexJsonConfig.getLong("spare"));
        logger.info("FrontFassGetIndexPopupsScript->run,返回弹窗信息");
        return resultMap;
    }

    /**
     * 构造参数
     * @param pin
     * @return
     */
    private static UserOperateMarkDTO buildUserOperateMarkDTO(String pin, JSONObject indexJsonConfig) {
        UserOperateMarkDTO dto = new UserOperateMarkDTO();
        dto.setPin(pin);
        dto.setAppEnum(indexJsonConfig.getInteger("appEnum"));
        dto.setOperateType(indexJsonConfig.getLong("operateType"));
        // 传固定值0
        dto.setSpare(indexJsonConfig.getLong("spare"));
        return dto;
    }
}
