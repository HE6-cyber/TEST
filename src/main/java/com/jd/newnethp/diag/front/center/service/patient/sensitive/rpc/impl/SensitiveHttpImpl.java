package com.jd.newnethp.diag.front.center.service.patient.sensitive.rpc.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.base.common.util.http.client.SimpleHttpClient;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.domain.AiSensitiveResponse;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.param.AiSensitiveDiagSessionParam;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.param.AiSensitiveParam;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.rpc.SensitiveHttp;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * AI脱敏服务
 *
 * @author dupenglun
 * @date 2021-12-15 18:32
 */
@Slf4j
@Service
public class SensitiveHttpImpl implements SensitiveHttp {


    @Resource
    private DuccUtil duccUtil;

    private static final String AI_SUCCESS_CODE = "1";

    /**
     * 问诊单会话脱敏
     * @param aiSensitiveDiagSessionParams
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SensitiveHttpImpl.diagSessionSensitive", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<AiSensitiveDiagSessionParam> diagSessionSensitive(List<AiSensitiveDiagSessionParam> aiSensitiveDiagSessionParams) {
        log.info("SensitiveDiagInfoRpcImpl-->diagSessionSensitive, aiSensitiveDiagSessionParams:{}", JSON.toJSONString(aiSensitiveDiagSessionParams, SerializerFeature.DisableCircularReferenceDetect));
        if (CollectionUtil.isEmpty(aiSensitiveDiagSessionParams)) {
            return null;
        }
        AiSensitiveParam aiSensitiveParam = new AiSensitiveParam();
        aiSensitiveParam.setSource("nethp-diagfront");
        aiSensitiveParam.setData(aiSensitiveDiagSessionParams);
        //判断开关，是否调用ai接口
        if(!duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM,DuccConstant.QUERY_AI_SWITCH,true)){
            return null;
        }
        //获取请求地址
        String aiSensitiveHttpUrl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AI_SENSITIVE_HTTP_URL, "");
        if (StringUtil.isBlank(aiSensitiveHttpUrl)) {
            log.error("SensitiveHttpImpl-->diagSessionSensitive, aiSensitiveHttpUrl is null");
            //链接获取未空，触发报警
            Profiler.businessAlarm(UmpKeyConstant.AI_SENSITIVE_REQUEST_URL_NULL, System.currentTimeMillis(), "AI脱敏请求URL配置为空");
            return null;
        }
        try {
            String aiSenstiveResponse = SimpleHttpClient.simplePost(aiSensitiveHttpUrl, null, JSON.toJSONString(aiSensitiveParam, SerializerFeature.DisableCircularReferenceDetect));
            log.info("SensitiveDiagInfoRpcImpl-->diagSessionSensitive, aiSenstiveResponse:{}", aiSenstiveResponse);
            if (StringUtil.isBlank(aiSenstiveResponse)) {
                return null;
            }
            AiSensitiveResponse aiSensitiveResponse = JsonUtil.parseObject(aiSenstiveResponse, AiSensitiveResponse.class);
            if(!AI_SUCCESS_CODE.equals(aiSensitiveResponse.getCode())){
                log.error("SensitiveDiagInfoRpcImpl-->diagSessionSensitive,resultcode error");
                return null;
            }
            return aiSensitiveResponse.getData();
        } catch (Throwable e) {
            log.error("SensitiveHttpImpl-->diagSessionSensitive, error");
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }
}
