package com.jd.newnethp.diag.front.center.service.rpc.jdsurvey.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.jdsurvey.SurveyOpenApiServiceRpc;
import com.jd.survey.rpc.client.ServiceResponse;
import com.jd.survey.rpc.client.jsf.SurveyOpenApiService;
import com.jd.survey.rpc.client.vo.AutoSurveyInfoRequest;
import com.jd.survey.rpc.client.vo.AutoSurveyInfoResponse;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 获取问卷链接
 * author zhangshaodi
 *
 * @date 2022/7/14 21:07
 */
@Service
public class SurveyOpenApiServiceRpcImpl implements SurveyOpenApiServiceRpc {
    private static final Logger logger = LogUtil.getLogger(SurveyOpenApiServiceRpcImpl.class);
    @Autowired
    private SurveyOpenApiService surveyOpenApiService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private JimRedisService jimRedisService;
    @Value("${ducc-env}")
    private String env;
    @Override
    @JProfiler(jKey = "rpc.surveyOpenApiService.getAutoSurveyInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String getAutoSurveyInfo(String surveyType,String source) {

        try {
            String cacheKey = env + "_nps_questionnaire_jumpUrl:"+surveyType+":"+source;
            logger.info("SurveyOpenApiServiceRpcImpl#getAutoSurveyInfo cacheKey={}",cacheKey);
            String cacheResult = jimRedisService.get(cacheKey);
            logger.info("SurveyOpenApiServiceRpcImpl#getAutoSurveyInfo cacheResult={}",cacheResult);
            if(StringUtil.isNotBlank(cacheResult)){
                return cacheResult;
            }

            AutoSurveyInfoRequest autoSurveyInfoRequest = new AutoSurveyInfoRequest();
            autoSurveyInfoRequest.setSurveyType(surveyType);
            autoSurveyInfoRequest.setSource(source);
            logger.info("SurveyOpenApiServiceRpcImpl#getAutoSurveyInfo autoSurveyInfoRequest={}",JsonUtil.toJSONString(autoSurveyInfoRequest));
            ServiceResponse<AutoSurveyInfoResponse> serviceResponse = surveyOpenApiService.getAutoSurveyInfo(autoSurveyInfoRequest);
            logger.info("SurveyOpenApiServiceRpcImpl#getAutoSurveyInfo serviceResponse={}",JsonUtil.toJSONString(serviceResponse));
            if (serviceResponse != null && "0".equals(serviceResponse.getCode())) {
                AutoSurveyInfoResponse result = serviceResponse.getResult();
                if (result != null && StringUtil.isNotBlank(result.getJumpUrl())){
                    jimRedisService.setEx(cacheKey, result.getJumpUrl(), 5, TimeUnit.MINUTES);
                    return result.getJumpUrl();
                }
            }
        } catch (Throwable e) {
            logger.error("SurveyOpenApiServiceRpcImpl#getAutoSurveyInfo -> has error ", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }
}
