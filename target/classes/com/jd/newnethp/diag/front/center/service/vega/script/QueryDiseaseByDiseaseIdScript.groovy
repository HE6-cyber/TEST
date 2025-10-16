package com.jd.newnethp.diag.front.center.service.vega.script


import com.jd.fastjson.JSONObject
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.vega.core.annotation.JsfActuator
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger

/**
 * 根据疾病id查询疾病信息
 * 文档地址：https://joyspace.jd.com/pages/UnSNCxl8V7cN1AiKCQJm
 * @author zhangyafeng1
 * @date 2023-07-24 16:53
 */
class QueryDiseaseByDiseaseIdScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(QueryDiseaseByDiseaseIdScript.class);
    // 预发别名token[alias = 'jdhyf_es', token = '123456']，生产别名token[alias = 'health-disease', token = '912f0565bc914dc2bef345822ad9ed77']
    @JsfActuator(export = "com.jd.health.disease.api.DiseaseService", alias = 'health-disease', token = '912f0565bc914dc2bef345822ad9ed77')
    private JsfActuatorProxy jsfDiseaseService;

    @Override
    Object run(Binding binding) {
        Long diseaseId = null;
        try{
            if (binding.hasVariable("diseaseId")) {
                diseaseId = binding.getVariable("diseaseId") as Long;
            }
        } catch (NumberFormatException) {
            logger.error("QueryDiseaseByDiseaseIdScript->run,入参diseaseId不是数字,diseaseId:{}", binding.getVariable("diseaseId"));
            return null;
//            String diseaseIdStr = binding.getVariable("diseaseId");
//            diseaseId = Long.valueOf(diseaseIdStr);
        }
        logger.info("QueryDiseaseByDiseaseIdScript->run,diseaseId:{}", diseaseId);
        if (Objects.isNull(diseaseId)) {
            logger.error("QueryDiseaseByDiseaseIdScript->run,入参diseaseId为空");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        JSONObject diseaseDto = callRpcGetDiseaseInfoByDiseaseId(diseaseId);
        return diseaseDto;
    }

    /**
     * 根据Pin和问诊单号获取问诊单
     */
    private JSONObject callRpcGetDiseaseInfoByDiseaseId(Long diseaseId) {
        // 参数类型
        String[] parameterTypes = new String[]{"com.jd.health.disease.param.AccurateQueryParam"};
        // 参数对象
        Map param = new HashMap();
        param.put("diseaseId", diseaseId);
        Object[] args = new Object[]{param};
        //泛化调用
        Object jsfResultObj = jsfDiseaseService.generalizationInvoke("getDiseaseInfoByDiseaseId", parameterTypes, args);
        logger.info("QueryDiseaseByDiseaseIdScript->callRpcGetDiseaseInfoByDiseaseId,jsfResultObj:{}", JsonUtil.toJSONString(jsfResultObj))
        if (Objects.isNull(jsfResultObj)) {
            return null;
        }
        JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
        JSONObject data = jsonObject.getJSONObject("data");
        return data;
    }
}
