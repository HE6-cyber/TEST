//package com.jd.newnethp.diag.front.center.script.diagList;
//
//import com.alibaba.fastjson.TypeReference;
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.newnethp.diag.front.center.common.enums.*;
//import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
//import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
//import com.jd.newnethp.diag.front.center.service.commonlist.constants.BusinessLineEnum;
//import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
//import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
//import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
//import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
//import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
//import com.jd.order.purchase.config.domain.RequestParam;
//import com.jd.ump.profiler.CallerInfo;
//import groovy.lang.Binding;
//import org.apache.commons.collections.MapUtils;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.internal.util.MockUtil;
//import org.powermock.core.classloader.annotations.PowerMockIgnore;
//import org.powermock.core.classloader.annotations.PrepareForTest;
//import org.powermock.modules.junit4.PowerMockRunner;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.util.CollectionUtils;
//
//import java.util.*;
//import java.util.concurrent.ConcurrentHashMap;
//
///**
// * 问诊单列表数据加工-构建样式信息（依赖：diagListCalculateDiagOrderStatus）
// * @author chenweixu3
// * @date 2023/5/4 6:12 PM
// **/
//@RunWith(PowerMockRunner.class)
//@PrepareForTest({ MockUtil.class})
//@PowerMockIgnore({"javax.management.*","javax.crypto.*"})
//public class DiagListBuildStyleInfoFassTest extends SingletonScript {
//
//    @Test
//    public void test(){
//        Map<String, Object> param = new HashMap<>();
//        param.put("queryBean", "diagListDataQuery");
//        BeanConfig beanConfig = new BeanConfig();
//        beanConfig.setBeanName("DiagListBuildStyleInfoFass");
//        beanConfig.setFaasBeanName("DiagListBuildStyleInfoFass");
//        param.put("beanConfig", beanConfig);
//        Map map = new HashMap();
//        Map<String, Object> contextParam = new HashMap<>();
//        contextParam.put("requestParam", new RequestParam());
//        ListBaseContext context = ListBaseContext.builder()
//                .businessLine(BusinessLineEnum.DIAG_LIST.getBusinessLine())
//                .userPin("chenweixu")
//                .pageParam(map)
//                .contextParam(contextParam)
//                .build();
//        buildResultMap(context);
//        param.put("context", context);
//        final Binding binding = new Binding(param);
//        run(binding);
//        DiagOrderListItemResult diagListDataQuery = (DiagOrderListItemResult) context.getProcessResultData().get("diagListDataQuery").get(0);
//        System.out.println(diagListDataQuery.getDiagLabelName());
//    }
//
//    private void buildResultMap(ListBaseContext context) {
//        ConcurrentHashMap<String, Map<String, ?>> queryResultData = new ConcurrentHashMap<>();
//        Map<String, Object> map = new HashMap<>();
//        List<Object> processDataList = new ArrayList<>();
//        String diagOrderListItemResultStr = "{\"businessData\":\"{\\\"timeEnd\\\":1677038400000,\\\"treatmentLocation\\\":\\\"全科\\\",\\\"timeStart\\\":1677027600000,\\\"phoneCountryCode\\\":\\\"86\\\",\\\"hospitalId\\\":16211954401,\\\"segment\\\":1,\\\"scheduleDay\\\":1676995200000,\\\"registerType\\\":1,\\\"hospitalName\\\":\\\"测试医院\\\",\\\"scheduleId\\\":3821279695383}\",\"businessScene\":71,\"businessStatus\":0,\"businessType\":19,\"cancelStatus\":0,\"checkInvoice\":true,\"diagId\":22091209047466,\"diagStatus\":11,\"diagType\":40019,\"diagnoseStatus\":11,\"diseaseDesc\":\"哈啊哈哈哈哈哈哈哈哈哈哈哈哈哈好\",\"doctorHeadPortrait\":\"jfs/t1/93264/8/34033/36410/63969b4cE16dc82ff/465e8d0f0ed55692.jpg\",\"doctorId\":311412132771,\"doctorName\":\"测试zouyu11\",\"firstDepartment\":\"精神心理科\",\"keys\":[\"病情描述\",\"就诊人\",\"下单时间\"],\"orderDueSum\":0.000000,\"orderId\":260051060793,\"orderStatus\":\"finishDiag\",\"orderSum\":0.000000,\"orderTime\":1676983887000,\"originalAppointmentTime\":\"2023-02-22 09:00:00\",\"originalOrderTime\":\"2023-02-21 20:51:27\",\"patientAge\":\"30岁\",\"patientName\":\"*伟旭\",\"patientSex\":1,\"payStatus\":82,\"professionType\":1,\"professionTypeName\":\"医生\",\"secondDepartment\":\"老年精神科\",\"serviceType\":4,\"showAppointmentTime\":\"2023.02.22 (周三) 09:00\",\"showOrderTime\":\"2023.02.21 20:51\",\"source\":1,\"status\":1,\"tenantType\":\"JD8888\",\"triageSchedule\":2,\"values\":[\"哈啊哈哈哈哈哈哈哈哈哈哈哈哈哈好\",\"*伟旭 30岁 男\",\"2023.02.21 20:51\"],\"venderId\":8888}";
//        String queryDiagListDTOStr = "{\"appointmentTime\":\"2023-02-22 09:00:00\",\"businessData\":\"{\\\"timeEnd\\\":1677038400000,\\\"treatmentLocation\\\":\\\"全科\\\",\\\"timeStart\\\":1677027600000,\\\"phoneCountryCode\\\":\\\"86\\\",\\\"hospitalId\\\":16211954401,\\\"segment\\\":1,\\\"scheduleDay\\\":1676995200000,\\\"registerType\\\":1,\\\"hospitalName\\\":\\\"测试医院\\\",\\\"scheduleId\\\":3821279695383}\",\"businessIdentification\":\"0010000000\",\"businessStatus\":0,\"businessType\":19,\"cancelStatus\":0,\"channel\":2,\"created\":1676983886000,\"diagType\":40019,\"diagnoseEndCode\":21,\"diagnoseEndReason\":\"完成诊断\",\"diagnoseEndTime\":1677081602000,\"diagnoseStartTime\":1676983989000,\"diagnoseStatus\":11,\"diseaseDesc\":\"哈啊哈哈哈哈哈哈哈哈哈哈哈哈哈好\",\"diseasePic\":\"\",\"docPrice\":0.000000,\"doctorId\":311412132771,\"doctorName\":\"测试zouyu11\",\"doctorPin\":\"小鱼_zouy\",\"evaluated\":true,\"firstDepartmentCode\":69,\"firstDepartmentName\":\"精神心理科\",\"hasRx\":false,\"hospitalCode\":16211954401,\"hospitalName\":\"测试医院--里啦啦啦啦啦啦啦啦啦啦啦啦啦很长很长很长很长很长医院\",\"id\":298458529,\"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessScene\\\":71,\\\"customerTags\\\":[24],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1023338},{\\\"affiliation\\\":436,\\\"id\\\":1400725}],\\\"doctorPartnerData\\\":{},\\\"endOrgId\\\":\\\"1251\\\",\\\"isTrade\\\":2,\\\"patientInitials\\\":\\\"C\\\",\\\"patientPinyin\\\":\\\"CWX\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"1\\\",\\\"productId\\\":9518047,\\\"realDoctorName\\\":\\\"测试zouyu11\\\",\\\"receptionPin\\\":\\\"小鱼_zouy\\\",\\\"sid\\\":\\\"dyf2-b2f0a9ae02c23994b175a341686f9ddc\\\",\\\"sidStyle\\\":2,\\\"submitOrgId\\\":\\\"0\\\"}\",\"innerBusinessDataInfo\":{\"autoReferral\":1,\"businessScene\":71,\"customerTags\":[24],\"doctorAffiliationList\":[{\"affiliationName\":\"京东互医\",\"affiliation\":3,\"id\":1023338},{\"affiliation\":436,\"id\":1400725}],\"doctorPartnerData\":{},\"endOrgId\":\"1251\",\"isTrade\":2,\"patientInitials\":\"C\",\"patientPinyin\":\"CWX\",\"payTimeOut\":900,\"persistenceType\":\"1\",\"productId\":9518047,\"realDoctorName\":\"测试zouyu11\",\"receptionPin\":\"小鱼_zouy\",\"sid\":\"dyf2-b2f0a9ae02c23994b175a341686f9ddc\",\"sidStyle\":2,\"submitOrgId\":\"0\"},\"modified\":1679673608000,\"needRx\":false,\"orderDueSum\":0.000000,\"orderId\":260051060793,\"orderSum\":0.000000,\"orderTime\":\"2023-02-21 20:51:27\",\"orderType\":135,\"patientAgeString\":\"30岁\",\"patientBirthday\":\"1993-01-01\",\"patientId\":1183855331563,\"patientName\":\"陈伟旭\",\"patientPhone\":\"15122813089\",\"patientSex\":1,\"payStatus\":82,\"payTime\":\"2023-02-21 20:51:27\",\"payType\":4,\"platformDiagId\":22091209047466,\"receptionDoctorId\":311412132771,\"receptionDoctorName\":\"测试zouyu11\",\"receptionDoctorPin\":\"小鱼_zouy\",\"receptionFirstDepartmentCode\":69,\"receptionFirstDepartmentName\":\"精神心理科\",\"receptionHospitalCode\":16211954401,\"receptionHospitalName\":\"测试医院--里啦啦啦啦啦啦啦啦啦啦啦啦啦很长很长很长很长很长医院\",\"receptionSecondDepartmentCode\":7300223,\"receptionSecondDepartmentName\":\"老年精神科\",\"receptionSkuId\":9518047,\"rxStatus\":0,\"secondDepartmentCode\":7300223,\"secondDepartmentName\":\"老年精神科\",\"serviceType\":4,\"skuId\":9518047,\"status\":1,\"subsystemDiagSource\":1,\"tenantType\":\"JD8888\",\"topicType\":1,\"userPhone\":\"15122813089\",\"userPin\":\"jd_489bc8e5605a6\",\"venderId\":8888}";
//        DiagOrderListItemResult diagOrderListItemResult = JsonUtil.parseObject(diagOrderListItemResultStr, new TypeReference<DiagOrderListItemResult>(){});
//        QueryDiagListDTO queryDiagListDTO = JsonUtil.parseObject(queryDiagListDTOStr, new TypeReference<QueryDiagListDTO>(){});
//        map.put(queryDiagListDTO.getPlatformDiagId() + "", queryDiagListDTO);
//        context.putQueryResultData("diagListDataQuery", map);
//        processDataList.add(diagOrderListItemResult);
//        context.putProcessResultData("diagListDataQuery", processDataList);
//    }
//
//    private Logger logger = LoggerFactory.getLogger(getClass());
//
//    @Override
//    public Object run(Binding binding) {
//        CallerInfo callerInfo = UmpUtil.getInstance().start("ListDataProcess.diagList.DiagListBuildStyleInfoFass");
//        try {
//            String queryBean = (String) binding.getVariable("queryBean");
//            BeanConfig beanConfig = (BeanConfig) binding.getVariable("beanConfig");
//            ListBaseContext context = (ListBaseContext) binding.getVariable("context");
//            logger.debug("DiagListBuildStyleInfoFass#process -> queryBean={}, beanConfig={}, context={}", queryBean, JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
//            Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
//            List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
//            if (MapUtils.isEmpty(queryDataMap) || CollectionUtils.isEmpty(processDataList)) {
//                return null;
//            }
//            for (DiagOrderListItemResult item : processDataList) {
//                buildStyleInfo(item, queryDataMap.get(item.getDiagId() + ""));
//            }
//            logger.debug("DiagListBuildStyleInfoFass#process -> return context={}", JsonUtil.toJSONString(context.getProcessResultData()));
//        } catch (Throwable t) {
//            UmpUtil.getInstance().error(callerInfo);
//            throw t;
//        } finally {
//            UmpUtil.getInstance().end(callerInfo);
//        }
//        return null;
//    }
//
//    private void buildStyleInfo(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
//        if (Objects.isNull(diagOrderListItemResult) || Objects.isNull(queryDiagListDTO)) {
//            return;
//        }
//        List<String> styleList = new ArrayList<>(10);
//        diagOrderListItemResult.setStyleList(styleList);
//        //1.问诊完成的时候需要盖戳
//        if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(diagOrderListItemResult.getOrderStatus())) {
//            styleList.add(DiagOrderListStyleEnum.FINISH_STAMP.getCode());
//        }
//
//        InnerBusinessData innerBusinessData = JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData(), InnerBusinessData.class);
//        boolean overSeas = BusinessSceneEnum.OVERSEAS.getType().equals(innerBusinessData.getBusinessScene());
//        Integer businessScene = innerBusinessData.getBusinessScene();
//        //默认展示文案
//        if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(queryDiagListDTO.getServiceType()) || DiagTypeEnum.CARE.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by text" : "图文问诊");
//        }
//        if(ServiceTypeEnum.VIDEO.getId().equals(queryDiagListDTO.getServiceType())){
//            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by video" : "视频问诊");
//        }
//        if(ServiceTypeEnum.PHONE.getId().equals(queryDiagListDTO.getServiceType())){
//            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by phone" : "电话问诊");
//        }
//        if(DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by text" : "团队问诊");
//        }
//        if(DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by text" : "专家会诊");
//        }
//        if(DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName(overSeas ? "Consult by text" : "预约加号");
//        }
//        if(VenderIdEnum.ANDING.getId().equals(queryDiagListDTO.getVenderId())){
//            if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(queryDiagListDTO.getServiceType())){
//                diagOrderListItemResult.setDiagLabelName("在线复诊");
//            }
//            if(ServiceTypeEnum.VIDEO.getId().equals(queryDiagListDTO.getServiceType())){
//                diagOrderListItemResult.setDiagLabelName("视频问诊");
//            }
//            if(ServiceTypeEnum.PHONE.getId().equals(queryDiagListDTO.getServiceType())){
//                diagOrderListItemResult.setDiagLabelName("电话问诊");
//            }
//        }
//        if(VenderIdEnum.HNZYY.getId().equals(queryDiagListDTO.getVenderId())){
//            if(DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(queryDiagListDTO.getDiagType())){
//                diagOrderListItemResult.setDiagLabelName("在线复诊");
//            }
//            if(DiagTypeEnum.IMAGE_TEXT_HEALTH_INQUIRY.getId().equals(queryDiagListDTO.getDiagType())){
//                diagOrderListItemResult.setDiagLabelName("健康咨询");
//            }
//            if(DiagTypeEnum.IMAGE_TEXT_SPECIAL_SERVICE.getId().equals(queryDiagListDTO.getDiagType())){
//                diagOrderListItemResult.setDiagLabelName("特需服务");
//            }
//        }
//
//        if(VenderIdEnum.NANKAI.getId().equals(queryDiagListDTO.getVenderId())){
//            if(DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(queryDiagListDTO.getDiagType())){
//                diagOrderListItemResult.setDiagLabelName("在线复诊");
//            }
//            if(DiagTypeEnum.IMAGE_TEXT_HEALTH_INQUIRY.getId().equals(queryDiagListDTO.getDiagType())){
//                diagOrderListItemResult.setDiagLabelName("健康咨询");
//            }
//        }
//        if (DiagTypeEnum.PHONE_FAST_DIAG.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName("极速电话");
//        }
//        if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName("随访服务");
//        }
//        if (com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum.QUESTION.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName("医患问答");
//        }
//        if (DiagTypeEnum.INDIAG_PHONE.getId().equals(queryDiagListDTO.getDiagType())){
//            diagOrderListItemResult.setDiagLabelName("诊中电话");
//        }
//        // 权益私人医生标签处理
//        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_DIAG.getType(), businessScene)) {
//            diagOrderListItemResult.setDiagLabelName(Objects.equals(1, diagOrderListItemResult.getProfessionType()) || Objects.isNull(diagOrderListItemResult.getProfessionType()) ? "私人医生" : "会员服务");
//        }
//        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_TEXT_IMAGE_DIAG.getType(), businessScene)) {
//            diagOrderListItemResult.setDiagLabelName(Objects.equals(1, diagOrderListItemResult.getProfessionType()) || Objects.isNull(diagOrderListItemResult.getProfessionType()) ? "私人医生-图文问诊" : "会员服务-图文咨询");
//        }
//        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_PHONE_DIAG.getType(), businessScene)) {
//            diagOrderListItemResult.setDiagLabelName(Objects.equals(1, diagOrderListItemResult.getProfessionType()) || Objects.isNull(diagOrderListItemResult.getProfessionType()) ? "私人医生-电话问诊" : "会员服务-电话咨询");
//        }
//        if (Objects.equals(BusinessSceneEnum.NEW_PRIVATE_DOCTOR_VEDIO_DIAG.getType(), businessScene)) {
//            diagOrderListItemResult.setDiagLabelName(Objects.equals(1, diagOrderListItemResult.getProfessionType()) || Objects.isNull(diagOrderListItemResult.getProfessionType()) ? "私人医生-视频问诊" : "会员服务-视频咨询");
//        }
//    }
//
//}