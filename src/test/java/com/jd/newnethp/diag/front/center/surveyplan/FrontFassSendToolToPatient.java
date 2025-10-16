package com.jd.newnethp.diag.front.center.surveyplan;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @className: FrontFassSendToolToPatient
 * @description: 发送随访量表给患者
 * https://cf.jd.com/pages/viewpage.action?pageId=407013381
 * @author: guoyi11
 * @date: 2023/6/12
 **/
public class FrontFassSendToolToPatient extends SingletonScript {
//    @JsfActuator(export = "com.jd.nethp.survey.plan.center.client.service.SurveyPlanSendExportClient", alias = "yanfa03_online", token = "authorization9527",, timeout = 1000)
    @JsfActuator(export = "com.jd.nethp.survey.plan.center.client.service.SurveyPlanSendExportClient", alias = "jdhyf", token = "123456",timeout = 1000)
    private JsfActuatorProxy jsfActuatorProxy;

    public static String surveyMethodName = "sendToolToPatient";

    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassSendToolToPatient-binding={}", JSON.toJSON(binding));
        JsfResult jsfResult = new JsfResult();
        Map variables = binding.getVariables();
        if(MapUtils.isEmpty(variables)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = new JSONObject(variables);
        //任务类型
        Integer taskType = param.getInteger("taskType");
        Long toolId = param.getLong("toolId");
        String doctorPin =param.getString("doctorPin");
        Long patientId = param.getLong("patientId");
//        String sid = param.getString("sid");
        Integer inquireType = param.getInteger("inquireType");
        Integer scaleType = param.getInteger("scaleType");
        String tenantId = param.getString("tenantId");
        Integer sendObjectType = param.getInteger("sendObjectType");
        Long orgId = param.getLong("orgId");
        String orgName = param.getString("orgName");
        String userPin = param.getString("pin");
        //参数校验
        if (null == taskType || null == toolId || null == patientId || StringUtils.isBlank(tenantId) || null == sendObjectType
            || StringUtils.isBlank(userPin)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if(sendObjectType == 1){
            if (StringUtils.isBlank(doctorPin) ) {
                jsfResult.setCode(BusinessErrorCode.ILLEGAL_ARG_ERROR.getCode());
                jsfResult.setMsg("doctorPin 不能为空");
                throw new BusinessException(RpcResultErrorCode.buildErrorResult(jsfResult));
            }
        }else if (sendObjectType == 3) {
            if (StringUtils.isBlank(orgName) || null == orgId ) {
                jsfResult.setCode(BusinessErrorCode.ILLEGAL_ARG_ERROR.getCode());
                jsfResult.setMsg("orgName 和orgId 不能为空");
                throw new BusinessException(RpcResultErrorCode.buildErrorResult(jsfResult));
            }
        }else {
            jsfResult.setCode(BusinessErrorCode.ILLEGAL_ARG_ERROR.getCode());
            jsfResult.setMsg("sendObjectType 传值错误");
            throw new BusinessException(RpcResultErrorCode.buildErrorResult(jsfResult));
        }

        // 查询会话id
        String sid = null;
        if(sendObjectType == 1) {
            sid = getSid(doctorPin,tenantId,userPin,patientId);
            if (null ==sid){
                jsfResult.setCode(BusinessErrorCode.ILLEGAL_ARG_ERROR.getCode());
                jsfResult.setMsg("医患关系不存在");
                throw new BusinessException(RpcResultErrorCode.buildErrorResult(jsfResult));
            }
        }
        logger.info("FrontFassSendToolToPatient-sid={}", sid);
        String[] itemParameterTypes = new String[]{"com.jd.nethp.survey.plan.center.client.dto.SendThingToPatientClientParam", "com.jd.medicine.b2c.base.export.domain.NhpClientInfo"};
        Map paramMap = new HashMap();
        paramMap.put("taskType",taskType);
        paramMap.put("toolId",toolId);
        paramMap.put("doctorPin",doctorPin);
        paramMap.put("patientId",patientId);
        paramMap.put("sid",sid);
        paramMap.put("inquireType",inquireType);
        paramMap.put("scaleType",scaleType);
        paramMap.put("tenantId",tenantId);
        paramMap.put("sendObjectType",sendObjectType);
        paramMap.put("orgId",orgId);
        paramMap.put("orgName",orgName);
        paramMap.put("userPin",userPin);

        Map buildClientInfo = buildClientInfo();
        Object[] itemArgs = new Object[2];
        itemArgs[0] = paramMap;
        itemArgs[1] = buildClientInfo;

        logger.info("FrontFassSendToolToPatient->run,itemArgs={}", JsonUtil.toJSONString(itemArgs));
        Object itemJsfResultObj = jsfActuatorProxy.generalizationInvoke(surveyMethodName, itemParameterTypes, itemArgs);
        logger.info("FrontFassSendToolToPatient->run,itemJsfResultObj={}", JsonUtil.toJSONString(itemJsfResultObj));
        Map result = new HashMap();
        if (Objects.isNull(itemJsfResultObj)) {
            jsfResult.setCode(BusinessErrorCode.UNKNOWN_ERROR.getCode());
            jsfResult.setMsg("发送随访计划异常");
            throw new BusinessException(RpcResultErrorCode.buildErrorResult(jsfResult));
        }

        JSONObject surveyItem = JsonUtil.parseObject(JsonUtil.toJSONString(itemJsfResultObj));
        String code =  surveyItem.getString("code");
        if (!"0000".equals(code)) {
            jsfResult.setCode(code);
            jsfResult.setMsg(surveyItem.getString("msg"));
            throw new BusinessException(RpcResultErrorCode.buildErrorResult(jsfResult));
        }

        String data = surveyItem.getString("data");
        result.put("surveyLink", data);
        logger.info("FrontFassSendToolToPatient - result={}" ,JSON.toJSON(result));
        return result;
    }


    private Map buildClientInfo() {
        Map map = new HashMap();
        map.put("appCode", FrontConstant.APP_ID);
        map.put("appToken", "QueryItemByItemIdFass");
        map.put("clientIp", IpUtil.getInet4AddressNoException());
        return map;
    }

    /**
     * 获取会话id
     * @return
     */
    private String getSid(String doctorPin,String tenantId ,String userPin,Long patientId) {
        QueryEsListParam queryEsListParam = new QueryEsListParam();
        queryEsListParam.setPageSize(1);
        queryEsListParam.setUserPin(userPin);
        queryEsListParam.setPageIndex(1);
        queryEsListParam.setTenantType(Arrays.asList(tenantId));
        queryEsListParam.setPatientId(patientId);
        queryEsListParam.setDoctorPin(doctorPin);
        Pagination<QueryDiagListDTO> pagination = diagInfoQueryExportRpc.queryNethpDiagInfoList(queryEsListParam);
        if (null == pagination || null == pagination.getData() || CollectionUtil.isEmpty(pagination.getData())) {
            logger.info("FrontFassSendToolToPatient patientId-getSid is null");
            // 查询当前userPin下 的会话
            queryEsListParam.setPatientId(null);
            Pagination<QueryDiagListDTO> paginationNoPatientId = diagInfoQueryExportRpc.queryNethpDiagInfoList(queryEsListParam);
            if (null == paginationNoPatientId || null == paginationNoPatientId.getData() || CollectionUtil.isEmpty(paginationNoPatientId.getData())) {
                logger.info("FrontFassSendToolToPatient no patientId-getSid is null");
                return null;
            }
            pagination = paginationNoPatientId;
        }

        QueryDiagListDTO queryDiagListDTO = pagination.getData().get(0);
        if (null == queryDiagListDTO.getInnerBusinessDataInfo()) {
            return null;
        }

        return queryDiagListDTO.getInnerBusinessDataInfo().getSid();
    }
}
