package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Classname ScreenDiseaseDescVega
 * @Description 检测工具-主诉生成
 * @Date 2023/9/13 11:29 上午
 * @Created by xuheng
 */
@Deprecated
public class ScreenDiseaseDescVega extends SingletonScript {
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("ScreenDiseaseDescVega-->inter");
        Map map = null;
        try {
            Object screenRecordId = binding.getVariable("screenRecordId");
            if (Objects.isNull(screenRecordId)) {
                logger.error("ScreenDataCheckVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("scene","skin");
            jsonObject.put("chainName","disease.check");
            Map<String, Object> paramsMap = new HashMap<>();
            paramsMap.put("screenRecordId",screenRecordId);
            paramsMap.put("version",4);
            paramsMap.put("suitGen", Boolean.TRUE);
            jsonObject.put("body",paramsMap);
            String jsonString = JsonUtil.toJSONString(jsonObject);
            Object o = algorithmServiceRpc.inferByJsonString(jsonString);
            if (Objects.nonNull(o)){
                JSONObject result = JsonUtil.parseObject(JsonUtil.toJSONString(o));
                Integer code = result.getInteger("code");
                if (Integer.valueOf(0).equals(code)){
                    Object data = result.get("data");
                    map = JsonUtil.parseObject(JsonUtil.toJSONString(data), Map.class);
                }
            }
        } catch (Exception e) {
            logger.error("ScreenDiseaseDescVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENDISEASEDESCVEGA_ERROR, String.format("ScreenDiseaseDescVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

}
