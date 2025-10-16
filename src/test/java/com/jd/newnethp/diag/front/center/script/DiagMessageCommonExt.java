package com.jd.newnethp.diag.front.center.vegascript;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.vega.actuator.jsf.InvokeMeta;
import com.jd.newnethp.vega.actuator.jsf.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
//获取卡片链接
public class DiagMessageCommonExt extends SingletonScript {
    /**
     *  通过内置的JsfResource进行JSF泛化调用
     */
    //@JsfActuator(export = "com.jd.newnethp.survey.plan.client.service.task.query.SurveyItemQueryClient", alias = "yanfa03_online", token = "authorization9527")
    //private JsfActuatorProxy surveyItemQueryClient;
    static InvokeMeta surveyItemQueryClient = new InvokeMeta();
    static String methodName;
    static {
        surveyItemQueryClient.setAlias("yanfa03_online");
        surveyItemQueryClient.setTimeout(5000);
        surveyItemQueryClient.setToken("authorization9527");
        surveyItemQueryClient.setInterfaceId("com.jd.newnethp.survey.plan.client.service.task.query.SurveyItemQueryClient");
        methodName = "queryItemByItemId";
    }
    /**
     *  私人医生查看服务时长
     */
    @com.jd.newnethp.vega.core.annotation.JsfActuator(export = "com.jd.newnethp.diag.review.center.export.service.MemberInfoExport", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy memberInfoExport;

    @Override
    public Object run(Binding binding) {
        DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) binding.getVariable("diagInfo");
        JSONObject diagExtInfo = ( JSONObject) binding.getVariable("diagExtInfo");
        JsfActuator actuator = (JsfActuator) binding.getVariable("vega-actuator-jsf");


        // 心理咨询场景查询跳转链接
        ArrayList<Integer> businessSceneTypeList = Lists.newArrayList(318,319,320,483,504);
        if(businessSceneTypeList.contains(diagInfo.getInnerBusinessDataObj().getBusinessScene()) && null!=diagInfo.getBusinessData() ){
            String businessData = diagInfo.getBusinessData();
            JSONObject businessDataJson = JSONObject.parseObject(businessData);
            if (businessDataJson.containsKey("surveyItemIdList")) {
                List<Integer> surveyItemIdList = (List<Integer>) businessDataJson.get("surveyItemIdList");
                if (null!=surveyItemIdList && surveyItemIdList.size() == 2) {
                    diagExtInfo.put("depressedJumpUrl",queryJumpUrl(diagInfo, surveyItemIdList.get(0),actuator));
                    diagExtInfo.put("depressedSurveyId", surveyItemIdList.get(0));
                    diagExtInfo.put("anxietyJumpUrl",queryJumpUrl(diagInfo, surveyItemIdList.get(1),actuator));
                    diagExtInfo.put("anxietySurveyId", surveyItemIdList.get(1));
                }
                if (null!=surveyItemIdList && surveyItemIdList.size() >= 3) {
                    diagExtInfo.put("depressedJumpUrl",queryJumpUrl(diagInfo, surveyItemIdList.get(0),actuator));
                    diagExtInfo.put("depressedSurveyId", surveyItemIdList.get(0));
                    diagExtInfo.put("anxietyJumpUrl",queryJumpUrl(diagInfo, surveyItemIdList.get(1),actuator));
                    diagExtInfo.put("anxietySurveyId", surveyItemIdList.get(1));
                    diagExtInfo.put("diseaseJumpUrl",queryJumpUrl(diagInfo, surveyItemIdList.get(2),actuator));
                    diagExtInfo.put("diseaseSurveyId", surveyItemIdList.get(2));
                }
            }
        }
        // 私人医生
        ArrayList<Integer> businessScenePrivateTypeList = Lists.newArrayList(496);
        if(businessScenePrivateTypeList.contains(diagInfo.getInnerBusinessDataObj().getBusinessScene()) ){
            Object memberEndTime = queryMemberEndTime(diagInfo.getPlatformDiagId(),diagInfo.getUserPin());
            diagExtInfo.put("memberEndTime",memberEndTime);
        }
        return null;
    }


    //请求量表跳转数据
    private Object queryJumpUrl(DiagInfoTransferDTO diagInfo,Object itemId,JsfActuator actuator) {
        //构建订单接口的查询参数
        JSONObject queryParam = new JSONObject();
        queryParam.put("businessLine",1);
        queryParam.put("tenantType",diagInfo.getTenantType());
        queryParam.put("itemId",itemId);
        JSONObject clintInfo = new JSONObject();
        clintInfo.put("appToken", FrontConstant.JDOS_APP_NAME);
        clintInfo.put("appCode",FrontConstant.JDOS_APP_NAME);

        //泛化调用
        // Object jsfResultObj = surveyItemQueryClient.generalizationInvoke("queryItemByItemId", new Object[]{queryParam, clintInfo});
        Object jsfResultObj = actuator.invoke(surveyItemQueryClient, methodName, new String[]{"com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskItemQueryParam","com.jd.medicine.b2c.base.export.domain.NhpClientInfo"}, new Object[]{queryParam, clintInfo});

        logger.info("DiagMessageCommonExt->run,jsfResultObj:{}", JsonUtil.toJSONString(jsfResultObj));
        if (null != jsfResultObj) {
            JSONObject surveyItemInfo = JSONObject.parseObject(JsonUtil.toJSONString(jsfResultObj));
            if ("0000".equals(surveyItemInfo.get("code"))) {
                JSONObject itemInfo = (JSONObject) surveyItemInfo.get("data");
                if (null != itemInfo) {
                    return itemInfo.get("jumpUrl");
                }
            }
        }
        return null;
    }
    //查询会员服务时长
    private Object queryMemberEndTime(Object diagId,Object userPin) {
        //构建订单接口的查询参数
        JSONObject memberInfoDTO = new JSONObject();
        memberInfoDTO.put("patientPin",userPin);
        memberInfoDTO.put("diagId",diagId);
        memberInfoDTO.put("memberType",4);


        //泛化调用
        Object jsfResultObj = memberInfoExport.generalizationInvoke("queryByPatientPinAndDiagIdAndType", new Object[]{memberInfoDTO});

        logger.info("DiagMessageCommonExt->queryMemberEndTime,jsfResultObj:{}", JsonUtil.toJSONString(jsfResultObj));
        if (null != jsfResultObj) {
            JSONObject memberInfoResult = JSONObject.parseObject(JsonUtil.toJSONString(jsfResultObj));
            if ("0000".equals(memberInfoResult.get("code")) && null != memberInfoResult.get("data")) {
                JSONObject memberInfo = (JSONObject) memberInfoResult.get("data");
                if (null != memberInfo) {
                    return memberInfo.get("memberEndTime");
                }
            }
        }
        return null;
    }
}