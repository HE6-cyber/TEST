package com.jd.newnethp.diag.front.center.service.rpc.ai.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.health.triage.api.domain.AITriageRequestBo;
import com.jd.health.triage.api.domain.AITriageResultBo;
import com.jd.health.triage.api.response.ServiceResponse;
import com.jd.health.triage.api.service.IntelligentTriageService;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.base.common.util.http.client.SimpleHttpClient;
import com.jd.nethp.algorithm.engineering.cv.export.IntentIdentificationExport;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.AIInquiryQuestionsPruneParam;
import com.jd.newnethp.diag.front.center.common.domain.AIInquiryQuestionsPruneResult;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.ai.IntentIdentificationExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @Author zhangqi1011
 * @Date 2022/10/11 23:35
 * @PackageName:com.jd.newnethp.diag.front.center.service.rpc.ai.impl
 * @ClassName: IntentIdentificationExportRpcImpl
 * @Description: 问客服意图实现
 * @Version 1.0
 */
@Service
public class IntentIdentificationExportRpcImpl implements IntentIdentificationExportRpc {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(IntentIdentificationExportRpcImpl.class);


    /**
     * 分诊失败code
     */
    private static final int TRIAGE_FAIL_CODE = 101;
    /**
     * 分诊成功code
     */
    private static final int TRIAGE_SUCCESS_CODE = 0;

    /**
     * 反馈成功code
     */
    private static final int AI_TRIAGEFEEDBACK_SUCCESS_CODE = 0;
    /**
     * intentIdentificationExport
     */
    @Autowired
    private IntentIdentificationExport intentIdentificationExport;


    /**
     * jimRedisService
     */
    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private IntelligentTriageService intelligentTriageService;

    @Autowired
    private DuccUtil duccUtil;

    @Value("${ducc-env}")
    private String env;


    /**
     * @param param
     * @return
     */
    @Override
    public Map<String, Object> intentIdentification(Map<String, Object> param) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.ai.impl.IntentIdentificationExportRpcImpl.intentIdentification");
        try {
            logger.info("IntentIdentificationExportRpcImpl -> intentIdentification, param={}", JSON.toJSONString(param));
            Result<Map<String, Object>> result = intentIdentificationExport.intentIdentification(param);
            logger.info("IntentIdentificationExportRpcImpl -> intentIdentification, mapResult={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("IntentIdentificationExportRpcImpl -> intentIdentification, param={}", JSON.toJSONString(param), t);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    @Override
    public String isCovid19(String illnessDescription) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.ai.impl.IntentIdentificationExportRpcImpl.isCovid19");
        try {
            if(StringUtil.isBlank(illnessDescription)){
                illnessDescription = "";
            }
            String cacheKey = "IntentIdentificationExportRpcImpl_isCovid19_" + illnessDescription;
            String cacheResult = null;
            if(illnessDescription.length()<=50){
                cacheResult = jimRedisService.get(cacheKey);
            }
            if(StringUtil.isNotBlank(cacheResult)){
                return cacheResult;
            }
            Map<String, Object> param = new HashMap<>();
            param.put("sceneCode","people");
            param.put("illnessDescription", illnessDescription);


            logger.info("IntentIdentificationExportRpcImpl -> isCovid19, param={}", illnessDescription);
            Result<Map<String, Object>> result = intentIdentificationExport.intentIdentification(param);
            logger.info("IntentIdentificationExportRpcImpl -> isCovid19, mapResult={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                String result1 = (String)result.getData().get("result");
                if(illnessDescription.length()<=50){
                    jimRedisService.setEx(cacheKey, result1, 1, TimeUnit.DAYS);
                }
                return result1;
            }
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("IntentIdentificationExportRpcImpl -> isCovid19, param={}", JSON.toJSONString(illnessDescription), t);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    /**
     * 智能分诊2.0
     * 新增分诊号(必传)，支持生日、预分诊
     * https://cf.jd.com/pages/viewpage.action?pageId=191064819
     *
     * @param aiTriageRequestBo
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethpfront-rpc.IntentRecognitionServiceRpcImpl.getTriageResult", mState = {JProEnum.TP, JProEnum.FunctionError})
    public AITriageResultBo getTriageResult(AITriageRequestBo aiTriageRequestBo) {
        AITriageResultBo result = null;
        try {
            logger.info("IntentRecognitionServiceRpcImpl.getTriageResult请求入参triageId={},param={}", aiTriageRequestBo.getTriageId(), JsonUtil.toJSONString(aiTriageRequestBo));
            ServiceResponse<AITriageResultBo> aiTriageResult = intelligentTriageService.getAITriageResult(aiTriageRequestBo);
            logger.info("IntentRecognitionServiceRpcImpl.getTriageResult请求出参triageId={},result={}", aiTriageRequestBo.getTriageId(), JsonUtil.toJSONString(aiTriageResult));
            if (null == aiTriageResult) {
                return result;
            }
            //分诊成功
            if(Integer.valueOf(TRIAGE_SUCCESS_CODE).equals(aiTriageResult.getCode())){
                result = aiTriageResult.getData();
            }
            //没有分出来
            if(Integer.valueOf(TRIAGE_FAIL_CODE).equals(aiTriageResult.getCode())){
                //ump记录ai未分出科室的次数
                CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.COUNT_AI_TRIAGE_NOT_COVERAGE);
                UmpUtil.getInstance().end(callerInfo);
            }
        } catch (Exception e) {
            logger.error("IntentRecognitionServiceRpcImpl.getTriageResult调用rpc异常", e);
            Profiler.businessAlarm("newnethpfront-rpc.IntentRecognitionServiceRpcImpl.getTriageResult",String.format("调用智能分诊2.0处理失败，入参triageId=%s",aiTriageRequestBo.getTriageId()));
        }
        return result;
    }

    @Override
    public AIInquiryQuestionsPruneResult inquiryQuestionsPrune(AIInquiryQuestionsPruneParam aiInquiryQuestionsPruneParam) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.rpc.ai.impl.IntentIdentificationExportRpcImpl.inquiryQuestionsPrune");
        AIInquiryQuestionsPruneResult aiInquiryQuestionsPruneResult = null;
        try {
            Map<String,String> requestHeader = new HashMap<>();
            requestHeader.put("Content-Type","application/json");
            String url = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AI_INQUIRY_QUESTIONS_PRUNE_URL, FrontConstant.PRODUCTION_ENV.equals(env) ? "http://dtx-mm.jd.local/skin/inquiry/questions/prune":"http://dev.dtx-mm.jd.local/skin/inquiry/questions/prune");
            logger.info("IntentIdentificationExportRpcImpl -> inquiryQuestionsPrune, url={}, param={}", url,JSON.toJSONString(aiInquiryQuestionsPruneParam));
            String aiSenstiveResponse = SimpleHttpClient.simplePost(
                    url,
                    requestHeader,JsonUtil.toJSONString(aiInquiryQuestionsPruneParam));

            logger.info("IntentIdentificationExportRpcImpl -> inquiryQuestionsPrune, result={}", aiSenstiveResponse);
            if(StringUtil.isBlank(aiSenstiveResponse)){
                logger.info("IntentIdentificationExportRpcImpl->inquiryQuestionsPrune, resultEmpty");
                // 自定义报警
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_AI_INQUIRY_QUESTIONS_PRUNE_RESULT_EMPTY_ERROR, String.format("ai量表题目剪枝返回结果为空，logid:%s, 入参：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(aiInquiryQuestionsPruneParam)));
                return null;
            }
            JSONObject jsonObject = JsonUtil.parseObject(aiSenstiveResponse);
            Integer code = jsonObject.getInteger("code");
            if(Objects.equals(code,0)){
                aiInquiryQuestionsPruneResult = jsonObject.getObject("data",AIInquiryQuestionsPruneResult.class);
            }
        } catch (Throwable t) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("IntentIdentificationExportRpcImpl -> inquiryQuestionsPrune->error, param={}", JSON.toJSONString(aiInquiryQuestionsPruneParam), t);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        logger.info("IntentIdentificationExportRpcImpl-->inquiryQuestionsPrune, finalResult={}",JsonUtil.toJSONString(aiInquiryQuestionsPruneResult));
        return aiInquiryQuestionsPruneResult;


    }
}
