package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenPreActionConfig;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenPreActionItem;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @Classname ScreenUseTimesLimitVega
 * @Description 使用次数限制
 * @Date 2023/11/15 10:14 上午
 * @Created by xuheng
 */
public class ScreenPreActionUseTimesLimitVega extends SingletonScript {
    private String SCRIPT_KEY = ScreenPreActionUseTimesLimitVega.class.getSimpleName();
    private String KEY_ITEMID = "itemId";
    private String KEY_TIMES_LIMIT = "limit";
    private String KEY_NOT_PASS = "NotPass";
    @Autowired
    private JimRedisService jimRedisService;

    /**
     * 运行
     *
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("ScreenPreActionUseTimesLimitVega-->inter");
        Map<String, Object> result = new HashMap<>();
        try {
            //获取pin
            String pin = null;
            if (binding.hasVariable("pin")) {
                pin = (String) binding.getVariable("pin");
            }
            if (StringUtil.isBlank(pin)) {
                logger.error("ScreenPreActionUseTimesLimitVega paramObj.pin is blank");
                throw new BusinessException(AppBusinessErrorCode.WHITE_PIN_IS_NULL);
            }

            ScreenPreActionConfig preActionConfig = null;
            if (binding.hasVariable("param")) {
                preActionConfig = (ScreenPreActionConfig) binding.getVariable("param");
            }
            logger.info("获取preActionConfig配置={}", com.alibaba.fastjson.JSON.toJSONString(preActionConfig));
            if (Objects.isNull(preActionConfig)) {
                logger.error("ScreenPreActionUseTimesLimitVega paramObj.screenItemInfo is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Optional<ScreenPreActionItem> actionItemOp = getScriptInputMap(SCRIPT_KEY, preActionConfig);
            if (actionItemOp.isPresent()) {
                //默认配置文件是正确的
                ScreenPreActionItem screenPreActionItem = actionItemOp.get();
                Boolean timesLimit = this.checkTimesLimit(pin,screenPreActionItem.getScriptInputMap());
                if (!timesLimit) {
                    result.put(SCRIPT_KEY, KEY_NOT_PASS);
                }
            } else {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
        } catch (BusinessException e) {
            logger.error("ScreenPreActionUseTimesLimitVega#run BusinessException", e);
        } catch (Exception e) {
            logger.error("ScreenPreActionUseTimesLimitVega#run error", e);
            Profiler.businessAlarm("UmpCustom_ScreenPreActionUseTimesLimitVega_Error", String.format("ScreenPreActionUseTimesLimitVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        logger.info("ScreenPreActionUseTimesLimitVega--result={}", com.alibaba.fastjson.JSON.toJSONString(result));
        return result;

    }

    private Optional<ScreenPreActionItem> getScriptInputMap(String scriptKey, ScreenPreActionConfig preActionConfig) {
        List<ScreenPreActionItem> checkQueue = preActionConfig.getCheckQueue();
        if (CollectionUtil.isNotEmpty(checkQueue)) {
            Optional<ScreenPreActionItem> scriptInputMapOp = checkQueue.stream()
                    .filter(i -> i.getScript().equalsIgnoreCase(scriptKey)).findAny();
            if (scriptInputMapOp.isPresent()) {
                return scriptInputMapOp;
            }
        }
        return Optional.empty();
    }

    /**
     *
     * @param pin
     * @param input
     * @return
     */
    private Boolean checkTimesLimit(String pin, Map<String, Object> input) {
        if (MapUtils.isEmpty(input)){
            return true;
        }
        Integer limit = (Integer) input.get(KEY_TIMES_LIMIT);
        limit = limit == null ? 3 : limit;
        Long itemId = (Long) input.get(KEY_ITEMID);
        String key = SCRIPT_KEY + "_" + itemId + DateUtil.getDate() + "_" + pin;
        String s = jimRedisService.get(key);
        Integer integer = 0;
        if (StringUtil.isNotBlank(s)){
            integer = Integer.valueOf(s);
        }
        if (integer < limit) {
            ++integer;
            jimRedisService.setEx(key,integer.toString(),1, TimeUnit.DAYS);
            return true;
        }
        return false;
    }
}
