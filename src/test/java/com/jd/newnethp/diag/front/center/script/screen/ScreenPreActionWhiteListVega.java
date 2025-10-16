package com.jd.newnethp.diag.front.center.script.screen;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenPreActionConfig;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenPreActionItem;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * Created with JD.com
 * link : https://joyspace.jd.com/pages/ej4SJFuPuxgC3nDJnvm9
 *
 * @Author: sunkuankuan1
 * @Date: 2023/10/17/17:36
 * @Description: 检测工具-检测项详情-校验白名单pin脚本
 */
public class ScreenPreActionWhiteListVega extends SingletonScript {

    private String SCRIPT_KEY = ScreenPreActionWhiteListVega.class.getSimpleName();
    private String KEY_NOT_PASS = "NotPass";
    /**
     * 算法服务
     */
    @Autowired
    AlgorithmServiceRpc algorithmServiceRpc;

    /**
     * 运行
     *
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("ScreenPreActionWhiteListVega-->inter");
        Map<String, Object> result = new HashMap<>();
        try {
            //获取pin
            String pin = null;
            if (binding.hasVariable("pin")) {
                pin = (String) binding.getVariable("pin");
            }
            if (StringUtil.isBlank(pin)) {
                logger.error("ScreenPreActionWhiteListVega paramObj.pin is blank");
                throw new BusinessException(AppBusinessErrorCode.WHITE_PIN_IS_NULL);
            }

            ScreenPreActionConfig preActionConfig = null;
            if (binding.hasVariable("param")) {
                preActionConfig = (ScreenPreActionConfig) binding.getVariable("param");
            }
            logger.info("获取preActionConfig配置={}",JSON.toJSONString(preActionConfig));
            if (Objects.isNull(preActionConfig)) {
                logger.error("ScreenPreActionWhiteListVega paramObj.screenItemInfo is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Optional<ScreenPreActionItem> actionItemOp = getScriptInputMap(SCRIPT_KEY, preActionConfig);
            if (actionItemOp.isPresent()) {
                //默认配置文件是正确的
                ScreenPreActionItem screenPreActionItem = actionItemOp.get();
                Boolean inWhiteList = this.checkWhiteList(pin, (String) screenPreActionItem.getScriptInputMap().get("sceneCode"));
                if (!inWhiteList) {
                    result.put(SCRIPT_KEY, KEY_NOT_PASS);
                }
            } else {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
        } catch (BusinessException e) {
            logger.error("ScreenPreActionWhiteListVega#run BusinessException", e);
            result.put(SCRIPT_KEY, KEY_NOT_PASS);
        } catch (Exception e) {
            logger.error("ScreenPreActionWhiteListVega#run error", e);
            result.put(SCRIPT_KEY, KEY_NOT_PASS);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREEN_PRE_ACTION_WHITELIST_VEGA_ERROR, String.format("ScreenWhiteListCheckVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        logger.info("ScreenPreActionWhiteListVega--result={}",JSON.toJSONString(result));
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
     * 白名单校验
     *
     * @param pin
     * @return
     */
    private Boolean checkWhiteList(String pin, String sceneCode) {
        JSONObject paramMap = new JSONObject();
        paramMap.put("scene", "shoppingAssistant");
        paramMap.put("chainName", "userPinFilter");

        JSONObject paramBody = new JSONObject();
        paramBody.put("sceneCode", sceneCode);
        paramBody.put("userPin", pin);
        paramMap.put("body", paramBody);
        logger.info("调用白名单接口入参={}",JSON.toJSONString(paramMap));
        Object result = algorithmServiceRpc.inferByJsonString(paramMap.toJSONString());
        logger.info("调用白名单接口出参={}",JSON.toJSONString(result));
        if (Objects.nonNull(result)) {
            JSONObject resultMap = JSON.parseObject(JSON.toJSONString(result));
            if (MapUtil.isNotEmpty(resultMap)
                    && "YES".equalsIgnoreCase(resultMap.getString("is_filtered"))) {
                return true;
            }
        }
        return false;
    }
}
