package com.jd.newnethp.diag.front.center.script.screen;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Created with JD.com
 * link : https://joyspace.jd.com/pages/ej4SJFuPuxgC3nDJnvm9
 *
 * @Author: likaikai9
 * @Date: 2023/10/17/17:36
 * @Description: 检测工具-检测项详情-校验白名单pin脚本
 */
@Deprecated
public class ScreenWhiteListCheckVega extends SingletonScript {

    private static String CHECK_SCREENINFO_FASS = "checkScreenFass";
    private String SCRIPT_KEY = "ScreenWhiteListCheckVega";
    private String KEY_SCENE_CODE = "sceneCode";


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
        logger.info("ScreenWhiteListCheckVega-->inter");
        Map<String, Object> result = new HashMap<>();
        try {
            //获取pin
            String pin = null;
            if (binding.hasVariable("pin")) {
                pin = (String) binding.getVariable("pin");
            }
            if (StringUtil.isBlank(pin)) {
                logger.error("ScreenWhiteListCheckVega paramObj.pin is blank");
                throw new BusinessException(AppBusinessErrorCode.WHITE_PIN_IS_NULL);
            }

            ScreenItemInfo screenItemInfo = null;
            if (binding.hasVariable("param")) {
                screenItemInfo = (ScreenItemInfo) binding.getVariable("param");
            }
            if (Objects.isNull(screenItemInfo)) {
                logger.error("ScreenWhiteListCheckVega paramObj.screenItemInfo is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            String sceneCode = "";
            //已经执行到此处,ext 信息不可能为空
            Map<String, Object> checkMap = screenItemInfo.getScreenDetailsExt().get(CHECK_SCREENINFO_FASS);
            if (MapUtils.isNotEmpty(checkMap)) {
                //拿到脚本执行参数
                Map<String, Object> scriptParamMap = (Map<String, Object>) checkMap.get(SCRIPT_KEY);
                if (scriptParamMap != null && !scriptParamMap.isEmpty()) {
                    sceneCode = (String) scriptParamMap.get(KEY_SCENE_CODE);
                }
            }
            if (StringUtil.isBlank(sceneCode)) {
                throw new BusinessException(AppBusinessErrorCode.WHITE_SCENE_CODE_IS_NULL);
            }
            // pin校验
            if (!this.checkWhiteList(pin, sceneCode)){
                throw new BusinessException(AppBusinessErrorCode.WHITE_PIN_IS_ERROR);
            }
        } catch (BusinessException e) {
            logger.error("ScreenWhiteListCheckVega#run BusinessException", e);
            throw e;
        } catch (Exception e) {
            logger.error("ScreenWhiteListCheckVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENWHITELISTCHECKVEGA_ERROR, String.format("ScreenWhiteListCheckVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return result;

    }

    /**
     * 白名单校验 todo 处理host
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

        Object result = algorithmServiceRpc.inferByJsonString(paramMap.toJSONString());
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
