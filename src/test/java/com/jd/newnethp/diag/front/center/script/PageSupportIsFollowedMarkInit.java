package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.vega.actuator.jsf.InvokeMeta;
import com.jd.newnethp.vega.actuator.jsf.JsfActuator;
import groovy.lang.Binding;
import groovy.lang.Script;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @date 2022-12-16 12:40
 */
class PageSupportIsFollowedMarkInit extends Script {
    private Logger logger = LoggerFactory.getLogger(getClass());

    static InvokeMeta scaleExportServiceJsf = new InvokeMeta();
    static String methodName;
    static {
        scaleExportServiceJsf.setAlias("jdhyf");
        scaleExportServiceJsf.setTimeout(5000);
        scaleExportServiceJsf.setToken("123456");
        scaleExportServiceJsf.setInterfaceId("com.jd.newnethp.diag.review.center.export.service.UserOperateMarkExport");
        methodName = "isRead";
    }

    @Override
    public Object run() {
        Binding binding = this.getBinding();
        JsfActuator actuator = (JsfActuator) binding.getVariable("vega-actuator-jsf");
        logger.info("DoctorFollowExport.isRead->run|:body:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        logger.info("DoctorFollowExport.isRead->run|:body:{}", paramObj);
        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        JSONObject contextParam = param.getJSONObject("contextParam");
        if(Objects.isNull(contextParam)){
            return null;
        }
        JSONObject diagInfo = contextParam.getJSONObject("diagInfo");
        if(Objects.isNull(diagInfo)){
            return null;
        }
        Object[] queryScaleInfoRegArgs = new Object[1];
        Long doctorId = diagInfo.getLong("receptionDoctorId") != null ? diagInfo.getLong("receptionDoctorId") : diagInfo.getLong("doctorId");
        Map map = new HashMap();
        map.put("appEnum", 2);
        map.put("operateType", 32);
        map.put("spare", 0);
        map.put("pin", diagInfo.getString("userPin") +"_" + doctorId);
        queryScaleInfoRegArgs[0] = map;
        logger.info("DoctorFollowExport.isRead->run|queryScaleInfoRegArgs:{}", JsonUtil.toJSONString(queryScaleInfoRegArgs));
        try {
            // 根据量表id查询题目信息
            Object jsfResultObj = actuator.invoke(scaleExportServiceJsf, methodName, getQueryScaleInfoParaTypes(), queryScaleInfoRegArgs);
            logger.info("DoctorFollowExport.isFollowed->run,jsfResultObj:{}", JsonUtil.toJSONString(jsfResultObj));
            Map<String, Object> jsfResult = (Map<String, Object>) jsfResultObj;
            logger.info("DoctorFollowExport->run|jsfResult:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult == null || BusinessErrorCode.SUCCESS.getCode() != jsfResult.get("code") || jsfResult.get("data") == null) {
                throw new RuntimeException("接口请求异常");
            }
            if (jsfResult.get("data") == null) {
                logger.error("DoctorFollowExport.isFollowed->run,data为空");
                return null;
            }
            Boolean result = (Boolean)jsfResult.get("data");
            Map mapResult = new HashMap();
            mapResult.put("isFollowedMark", result);
            return mapResult;
        } catch (Exception e) {
            logger.error("DoctorFollowExport.isRead->run|业务异常|Exception:{}", e);
        }
        return null;
    }

    private String[] getQueryScaleInfoParaTypes() {
        return new String[] {"com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO"};
    }
}
