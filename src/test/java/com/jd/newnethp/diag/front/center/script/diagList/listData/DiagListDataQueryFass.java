//package com.jd.newnethp.diag.front.center.script.diagList.listData;
//
//import com.alibaba.fastjson.JSONObject;
//import com.google.common.collect.Maps;
//import com.jd.medicine.b2c.base.export.domain.Pagination;
//import com.jd.medicine.base.common.util.CollectionUtil;
//import com.jd.medicine.base.common.util.DateUtil;
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.medicine.base.common.util.StringUtil;
//import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
//import com.jd.newnethp.diag.front.center.common.domain.NhpDiagOrderGroupDTO;
//import com.jd.newnethp.diag.front.center.common.enums.*;
//import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
//import com.jd.newnethp.diag.front.center.common.utils.PatientAgeUtil;
//import com.jd.newnethp.diag.front.center.export.dto.param.DiagOrderListParam;
//import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
//import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListConstants;
//import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
//import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.BeanConfig;
//import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager;
//import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
//import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
//import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
//import com.jd.newnethp.diag.front.center.service.utils.SensitiveFiltrationUtil;
//import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
//import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
//import com.jd.newnethp.trade.center.export.core.enums.PayStatusEnum;
//import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
//import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
//import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
//import com.jd.pop.patient.client.util.DateUtils;
//import groovy.lang.Binding;
//import org.apache.commons.collections.CollectionUtils;
//import org.apache.commons.collections.MapUtils;
//import org.apache.commons.lang3.time.DateFormatUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.util.*;
//
///**
// * @author xuheng
// * @Classname DiagListDataQueryFass
// * @Description 问诊单列表
// * @Date 2025/2/17 14:25
// */
//public class DiagListDataQueryFass extends SingletonScript {
//    /**
//     * 医生排板时间端map
//     */
//    private static Map<Integer,String> segmentMap = Maps.newHashMap();
//    static {
//        segmentMap.put(1,"上午");
//        segmentMap.put(2,"下午");
//        segmentMap.put(3,"晚上");
//    }
//
//    @Autowired
//    private DuccUtil duccUtil;
//    @Autowired
//    private ListDuccConfigManager listDuccConfigManager;
//    @Autowired
//    private PatientHealthRecordRpc patientHealthRecordRpc;
//    @Autowired
//    private DiagDetailInfoRpc diagDetailInfoRpc;
//    @Autowired
//    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
//    @Autowired
//    private SensitiveFiltrationUtil sensitiveFiltrationUtil;
//    @Override
//    public Object run(Binding binding) {
//        BeanConfig beanConfig = (BeanConfig) binding.getVariable("beanConfig");
//        ListBaseContext context = (ListBaseContext) binding.getVariable("context");
//        logger.info("DiagListDataQueryFass#ListDataQuery -> beanConfig={}, context={}", JsonUtil.toJSONString(beanConfig), JsonUtil.toJSONString(context));
//        DiagOrderListParam requestParam = (DiagOrderListParam) context.getContextParam().get("requestParam");
//        // 兼容用户隐私设置
//        replacePatientName(requestParam);
//        // 查询入参设置
//        setDiagListAcceptConfig(requestParam);
//        // 构建ES查询参数
//        QueryEsListParam queryEsListParam = builderQueryEsListParamParam(requestParam);
//        Pagination<QueryDiagListDTO> rpcResult = diagInfoQueryExportRpc.queryNethpDiagInfoList(queryEsListParam);
//        if (Objects.isNull(rpcResult)) {
//            logger.info("DiagListDataQueryFass#queryList -> rpcResult is null");
//            return null;
//        }
//        List<QueryDiagListDTO> dataList = rpcResult.getData();
//        if (CollectionUtil.isEmpty(dataList)) {
//            logger.info("DiagListDataQueryFass#queryList -> dataList is empty");
//            return null;
//        }
//        // 将查询结果放入上下文
//        putQueryResultData(context, beanConfig.getBeanName(), dataList);
//        // 将查询结果转换后放入上下文
//        putProcessResultData(context, beanConfig.getBeanName(), dataList);
//        return null;
//    }
//
//
//    private void replacePatientName(DiagOrderListParam requestParam) {
//        if (Objects.nonNull(requestParam.getUserPin()) && Objects.nonNull(requestParam.getPatientId())) {
//            IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
//            intHosPatientInfoDTO.setUserPin(requestParam.getUserPin());
//            intHosPatientInfoDTO.setPatientId(requestParam.getPatientId());
//            IntHosPatientInfoDTO patientInfo = patientHealthRecordRpc.getPatientDetailInfo(intHosPatientInfoDTO);
//            if (Objects.nonNull(patientInfo) && Objects.nonNull(patientInfo.getPatientName())) {
//                requestParam.setPatientName(patientInfo.getPatientName());
//            } else {
//                requestParam.setPatientName(null);
//            }
//        }
//    }
//
//    private void setDiagListAcceptConfig(DiagOrderListParam diagOrderListParam) {
//        try {
//            String pageSource;
//            // 纯私域按租户赋值，其他按入参加兜底赋值
//            if (duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.PRIVATE_TENANT_TYPE, diagOrderListParam.getTenantType())) {
//                pageSource = diagOrderListParam.getTenantType();
//            } else {
//                pageSource = diagOrderListParam.getPageSource();
//                if (StringUtil.isBlank(pageSource)) {
//                    pageSource = "default";
//                }
//            }
//            if (StringUtil.isBlank(pageSource)) {
//                logger.info("DiagListDataQueryFass#setDiagListAcceptConfig -> pageSource is blank");
//                return;
//            }
//
//            // 查询配置信息
//            JSONObject diagListAcceptConfig = listDuccConfigManager.getDiagListAcceptConfig();
//            if (Objects.isNull(diagListAcceptConfig)) {
//                logger.info("DiagListDataQueryFass#setDiagListAcceptConfig -> diagListAcceptConfig is null");
//                return;
//            }
//            JSONObject pageSourceAcceptConfig = diagListAcceptConfig.getJSONObject(pageSource);
//            if (Objects.isNull(pageSourceAcceptConfig)) {
//                pageSourceAcceptConfig = diagListAcceptConfig.getJSONObject("default");
//            }
//            if (Objects.isNull(pageSourceAcceptConfig)) {
//                logger.info("DiagListDataQueryFass#setDiagListAcceptConfig -> pageSourceAcceptConfig is null");
//                return;
//            }
//            // 设置租户信息
//            diagOrderListParam.setAcceptTenantType(splitAndToList(pageSourceAcceptConfig.getString("tenantType"), String.class));
//            // 设置source信息
//            diagOrderListParam.setAcceptBusinessScene(splitAndToList(pageSourceAcceptConfig.getString("businessScene"), Integer.class));
//            // 设置问诊单类型信息
//            diagOrderListParam.setAcceptDiagTypes(splitAndToList(pageSourceAcceptConfig.getString("diagType"), Integer.class));
//            // 设置场景值信息
//            diagOrderListParam.setAcceptSource(splitAndToList(pageSourceAcceptConfig.getString("source"), Integer.class));
//            // 通道信息
//            diagOrderListParam.setAcceptChannel(splitAndToList(pageSourceAcceptConfig.getString("channel"), Integer.class));
//            // 服务类型
//            diagOrderListParam.setAcceptServiceType(splitAndToList(pageSourceAcceptConfig.getString("serviceType"), Integer.class));
//            // 业务类型
//            diagOrderListParam.setAcceptBusinessType(splitAndToList(pageSourceAcceptConfig.getString("businessType"), Integer.class));
//            // 需屏蔽的问诊单类型
//            diagOrderListParam.setNotAcceptDiagTypes(splitAndToList(pageSourceAcceptConfig.getString("not_diagType"), Integer.class));
//            // 需屏蔽的场景值
//            diagOrderListParam.setNotAcceptBusinessScene(splitAndToList(pageSourceAcceptConfig.getString("not_businessScene"), Integer.class));
//            // 租户类型追加
//            diagOrderListParam.setTenantMode(splitAndToList(pageSourceAcceptConfig.getString("tenant_mode"), String.class));
//        } catch (Throwable e) {
//            logger.error("DiagListDataQueryFass#setDiagListAcceptConfig -> has error", e);
//        }
//    }
//
//    private static <T> List<T> splitAndToList(String value, Class<T> clazz) {
//        if (StringUtil.isBlank(value)) {
//            return null;
//        }
//        String[] split = value.split(ListConstants.SEPARATOR_COMMA);
//        return JsonUtil.parseArray(JsonUtil.toJSONString(split), clazz);
//    }
//
//    private QueryEsListParam builderQueryEsListParamParam(DiagOrderListParam diagOrderListParam) {
//        QueryEsListParam queryEsListParam = new QueryEsListParam();
//        queryEsListParam.setPageIndex(diagOrderListParam.getPageIndex());
//        if (diagOrderListParam.getPageSize() <= ListConstants.DIAG_LIST_PAGE_SIZE_MIN) {
//            queryEsListParam.setPageSize(ListConstants.DIAG_LIST_PAGE_SIZE_MIN);
//        } else if (diagOrderListParam.getPageSize() >= ListConstants.DIAG_LIST_PAGE_SIZE_MAX) {
//            queryEsListParam.setPageSize(ListConstants.DIAG_LIST_PAGE_SIZE_MAX);
//        } else {
//            queryEsListParam.setPageSize(diagOrderListParam.getPageSize());
//        }
//        if (StringUtil.isNotBlank(diagOrderListParam.getUserPin())) {
//            queryEsListParam.setUserPin(diagOrderListParam.getUserPin());
//        }
//        if (Objects.nonNull(diagOrderListParam.getPatientId())) {
//            queryEsListParam.setPatientId(diagOrderListParam.getPatientId());
//        }
//        if (StringUtil.isNotBlank(diagOrderListParam.getPatientName())) {
//            queryEsListParam.setPatientName(diagOrderListParam.getPatientName());
//        }
//        // 设置购药父单Id
//        setDiagIds(queryEsListParam, diagOrderListParam);
//        queryEsListParam.setVenderId(diagOrderListParam.getVenderId());
//        // 计算并设置状态
//        setStatus(queryEsListParam, diagOrderListParam);
//        if (diagOrderListParam.getChannel() != null) {
//            queryEsListParam.setChannel(Collections.singletonList(diagOrderListParam.getChannel()));
//        }
//        if (diagOrderListParam.getSource() != null) {
//            queryEsListParam.setSource(Collections.singletonList(diagOrderListParam.getSource()));
//        }
//        if (StringUtil.isNotBlank(diagOrderListParam.getTenantType())) {
//            queryEsListParam.setTenantType(Collections.singletonList(diagOrderListParam.getTenantType()));
//        }
//        if (CollectionUtils.isNotEmpty(diagOrderListParam.getAcceptDiagTypes())) {
//            List<Integer> diagTypesAcceptIntList = new ArrayList<>();
//            for (Integer diagType : diagOrderListParam.getAcceptDiagTypes()) {
//                if (Objects.equals(DiagTypeEnum.VIDEO_FAST_DIAG.getId(), diagType)) {
//                    Map<String, List<Map<String, List<String>>>> videoFastTypeMap = getVideoFastType();
//                    if (MapUtils.isEmpty(queryEsListParam.getOrDynamicParam())) {
//                        queryEsListParam.setOrDynamicParam(videoFastTypeMap);
//                    } else {
//                        queryEsListParam.getOrDynamicParam().putAll(videoFastTypeMap);
//                    }
//                    continue;
//                }
//                diagTypesAcceptIntList.add(diagType);
//            }
//            queryEsListParam.setDiagTypeList(diagTypesAcceptIntList);
//        }
//        if (CollectionUtils.isNotEmpty(diagOrderListParam.getAcceptTenantType())) {
//            queryEsListParam.setTenantType(diagOrderListParam.getAcceptTenantType());
//        }
//        if (CollectionUtils.isNotEmpty(diagOrderListParam.getAcceptBusinessScene())) {
//            queryEsListParam.setBusinessScene(diagOrderListParam.getAcceptBusinessScene());
//        }
//        if (CollectionUtils.isNotEmpty(diagOrderListParam.getAcceptBusinessType())) {
//            queryEsListParam.setBusinessType(diagOrderListParam.getAcceptBusinessType());
//        }
//        if (CollectionUtils.isNotEmpty(diagOrderListParam.getAcceptChannel())) {
//            queryEsListParam.setChannel(diagOrderListParam.getAcceptChannel());
//        }
//        if (CollectionUtils.isNotEmpty(diagOrderListParam.getAcceptServiceType())) {
//            queryEsListParam.setServiceType(diagOrderListParam.getAcceptServiceType());
//        }
//        if (CollectionUtils.isNotEmpty(diagOrderListParam.getAcceptSource())) {
//            queryEsListParam.setSource(diagOrderListParam.getAcceptSource());
//        }
//        if (CollectionUtil.isNotEmpty(diagOrderListParam.getNotAcceptDiagTypes())) {
//            queryEsListParam.setWithoutDiagTypes(diagOrderListParam.getNotAcceptDiagTypes());
//        }
//        if (CollectionUtils.isNotEmpty(diagOrderListParam.getNotAcceptBusinessScene())) {
//            queryEsListParam.setWithoutBusinessScene(diagOrderListParam.getNotAcceptBusinessScene());
//        }
//
//        if (doesFieldExist(queryEsListParam.getClass(),"tenantMode") && CollectionUtils.isNotEmpty(diagOrderListParam.getTenantMode())) {
//            queryEsListParam.setTenantMode(diagOrderListParam.getTenantMode());
//        }
//        return queryEsListParam;
//    }
//
//    public static boolean doesFieldExist(Class<?> clazz, String fieldName) {
//        try {
//            clazz.getDeclaredField(fieldName);
//            return true;
//        } catch (NoSuchFieldException e) {
//            return false;
//        }
//    }
//
//    private void setStatus(QueryEsListParam queryEsListParam, DiagOrderListParam diagOrderListParam) {
//        String statusFiltering = diagOrderListParam.getStatusFiltering();
//        if (StringUtil.isBlank(statusFiltering)) {
//            return;
//        }
//        if (statusFiltering.equals("waitPay")) {
//            queryEsListParam.setDiagnoseStatus(Arrays.asList(1, 17));
//            queryEsListParam.setPayStatus(Arrays.asList(81));
//            queryEsListParam.setCancelStatus(Arrays.asList(0, 39, 40, 43));
//        } else if (statusFiltering.equals("waitDiag")) {
//            queryEsListParam.setDiagnoseStatus(Arrays.asList(1, 15, 17));
//            queryEsListParam.setPayStatus(Arrays.asList(82));
//            queryEsListParam.setCancelStatus(Arrays.asList(0, 39, 40, 43));
//        } else if (statusFiltering.equals("inDiag")) {
//            queryEsListParam.setDiagnoseStatus(Arrays.asList(2));
//            queryEsListParam.setPayStatus(Arrays.asList(82));
//            queryEsListParam.setCancelStatus(Arrays.asList(0, 39, 40, 43));
//        } else if (statusFiltering.equals("finishDiag")) {
//            queryEsListParam.setOrDynamicParam(finish());
//            queryEsListParam.setCancelStatus(Arrays.asList(41, 42));
//        }
//    }
//
//    private Map<String, List<Map<String, List<String>>>> finish() {
//        Map<String, List<Map<String, List<String>>>> finishedMap = new HashMap<>();
//        List<Map<String, List<String>>> diagTypeList = new ArrayList<>();
//        Map<String, List<String>> cancelStatus = new HashMap<>();
//        cancelStatus.put("cancelStatus", Arrays.asList("0", "39", "40", "43"));
//        Map<String, List<String>> diagnoseStatusMap = new HashMap<>();
//        diagnoseStatusMap.put("diagnoseStatus", Arrays.asList("11"));
//        diagTypeList.add(cancelStatus);
//        diagTypeList.add(diagnoseStatusMap);
//        finishedMap.put("cancelStatus", diagTypeList);
//        return finishedMap;
//    }
//
//    /**
//     * 获取极速视频参数，参数【明辉】提供
//     * {"diagTypeList":[{"diagTypeList":["20000"]},{"diagnoseStatus":["1","2","10"]}]}}
//     */
//    private Map<String, List<Map<String, List<String>>>> getVideoFastType() {
//        Map<String, List<Map<String, List<String>>>> videoFastMap = new HashMap<>();
//        List<Map<String, List<String>>> diagTypeList = new ArrayList<>();
//        Map<String, List<String>> diagTypeListMap = new HashMap<>();
//        diagTypeListMap.put(ListConstants.DIAG_LIST_VIDEO_FAST_KEY, Arrays.asList(DiagTypeEnum.VIDEO_FAST_DIAG.getId().toString()));
//        Map<String, List<String>> diagnoseStatusMap = new HashMap<>();
//        diagnoseStatusMap.put("diagnoseStatus", Arrays.asList("1", "2", "11"));
//        diagTypeList.add(diagTypeListMap);
//        diagTypeList.add(diagnoseStatusMap);
//        videoFastMap.put(ListConstants.DIAG_LIST_VIDEO_FAST_KEY, diagTypeList);
//        return videoFastMap;
//    }
//
//    /**
//     * 设置父购药单
//     */
//    private void setDiagIds(QueryEsListParam queryEsListParam, DiagOrderListParam diagOrderListParam) {
//        if (diagOrderListParam.getDrugParentOrderId() != null && diagOrderListParam.getDrugParentOrderId() > 0) {
//            List<NhpDiagOrderGroupDTO> nhpDiagOrderGroupDTOS = diagDetailInfoRpc.selectByGroupIdAndUserPin(diagOrderListParam.getUserPin(), diagOrderListParam.getDrugParentOrderId() + "", GroupTypeEnum.B2C_DISEASE_TRIAGE.getCode());
//            if (CollectionUtil.isEmpty(nhpDiagOrderGroupDTOS)) {
//                logger.info("DiagListDataQueryFass#builderQueryEsListParamParam -> 根据购药父单:{},查询不到问诊订单", diagOrderListParam.getDrugParentOrderId());
//                return;
//            }
//            List<Long> diagIds = new ArrayList<>();
//            for (NhpDiagOrderGroupDTO nhpDiagOrderGroupDTO : nhpDiagOrderGroupDTOS) {
//                if (nhpDiagOrderGroupDTO.getDiagId() != null && nhpDiagOrderGroupDTO.getDiagId() > 0) {
//                    diagIds.add(nhpDiagOrderGroupDTO.getDiagId());
//                }
//            }
//            if (CollectionUtil.isEmpty(diagIds)) {
//                logger.info("DiagListDataQueryFass#builderQueryEsListParamParam -> 根据购药父单:{},提取不出任何问诊订单", diagOrderListParam.getDrugParentOrderId());
//                return;
//            }
//            queryEsListParam.setDiagIds(diagIds);
//        }
//    }
//
//    private void putQueryResultData(ListBaseContext context, String queryBean, List<QueryDiagListDTO> dataList) {
//        if (CollectionUtil.isEmpty(dataList)) {
//            logger.info("DiagListDataQueryFass#putQueryResultData -> dataList is empty");
//            return;
//        }
//        Map<String, Object> queryResultMap = new HashMap<>();
//        for (QueryDiagListDTO item : dataList) {
//            InnerBusinessData innerBusinessDataInfo = item.getInnerBusinessDataInfo();
//            //组装下单医生信息
//            if (innerBusinessDataInfo != null && doesFieldExist(InnerBusinessData.class,"allowReplyDoctorList")){
//                innerBusinessDataInfo.getAllowReplyDoctorList().stream().filter(doctor -> doctor.getSort() == 0).findFirst().ifPresent(doctor -> {
//                    item.setDoctorName(doctor.getDoctorName());
//                    item.setDoctorId(doctor.getDoctorId());
//                    item.setSkuId(doctor.getSkuId());
//                    item.setDoctorPin(doctor.getDoctorPin());
//                });
//            }
//            queryResultMap.put(item.getPlatformDiagId() + "", item);
//        }
//        logger.info("DiagListDataQueryFass#putQueryResultData -> queryResultData={}", JsonUtil.toJSONString(queryResultMap));
//        context.putQueryResultData(queryBean, queryResultMap);
//    }
//
//    private void putProcessResultData(ListBaseContext context, String queryBean, List<QueryDiagListDTO> dataList) {
//        if (CollectionUtil.isEmpty(dataList)) {
//            logger.info("DiagListDataQueryFass#putProcessResultData -> dataList is empty");
//            return;
//        }
//        List<Object> resultData = new ArrayList<>(dataList.size());
//        for (QueryDiagListDTO item : dataList) {
//            DiagOrderListItemResult diagOrderListItemResult = new DiagOrderListItemResult();
//            diagOrderListItemResult.setDiagId(item.getPlatformDiagId());
//            diagOrderListItemResult.setOrderId(item.getOrderId());
//            diagOrderListItemResult.setDiagStatus(item.getDiagnoseStatus());
//            diagOrderListItemResult.setPayStatus(item.getPayStatus());
//            diagOrderListItemResult.setCancelStatus(item.getCancelStatus());
//            diagOrderListItemResult.setCancelReason(item.getCancelReason());
//            diagOrderListItemResult.setCancelCode(item.getCancelCode());
//            diagOrderListItemResult.setDiagnoseStatus(item.getDiagnoseStatus());
//            diagOrderListItemResult.setDoctorId(item.getReceptionDoctorId() != null ? item.getReceptionDoctorId() : item.getDoctorId());
//            diagOrderListItemResult.setServiceType(item.getServiceType());
//            diagOrderListItemResult.setBusinessType(item.getBusinessType());
//            diagOrderListItemResult.setDiagType(item.getDiagType());
//            diagOrderListItemResult.setSource(item.getSubsystemDiagSource());
//            diagOrderListItemResult.setOrderDueSum(item.getOrderDueSum());
//            diagOrderListItemResult.setOrderSum(item.getOrderSum());
//            diagOrderListItemResult.setDiseaseDesc(sensitiveFiltrationUtil.maskKeeperDetection(item.getDiseaseDesc(), "loadResult_desc"));
//            if (StringUtil.isBlank(item.getDiseaseDesc())){
//                diagOrderListItemResult.setDiseaseDesc("待补充");
//            }
//            Date orderTime = DateUtil.parseDateWithPatterns(item.getOrderTime(), "yyyy-MM-dd HH:mm:ss");
//            diagOrderListItemResult.setOriginalOrderTime(DateFormatUtils.format(orderTime, "yyyy-MM-dd HH:mm:ss"));
//            diagOrderListItemResult.setShowOrderTime(DateFormatUtils.format(orderTime, "yyyy.MM.dd HH:mm"));
//            diagOrderListItemResult.setOrderTime(orderTime);
//            diagOrderListItemResult.setVenderId(item.getVenderId());
//            diagOrderListItemResult.setTenantType(item.getTenantType());
//            diagOrderListItemResult.setPatientName(item.getPatientName());
//            Date patientBirthday = DateUtil.parseDateWithPatterns(item.getPatientBirthday(), "yyyy-MM-dd");
//            diagOrderListItemResult.setPatientAge(DateUtils.birthdayToAge(patientBirthday, orderTime));
//            diagOrderListItemResult.setPatientSex(item.getPatientSex());
//            diagOrderListItemResult.setBusinessData(item.getBusinessData());
//            diagOrderListItemResult.setBusinessStatus(item.getBusinessStatus());
//            InnerBusinessData innerBusinessData = item.getInnerBusinessDataInfo();
//            if (innerBusinessData != null) {
//                diagOrderListItemResult.setBusinessScene(innerBusinessData.getBusinessScene());
//                if (BusinessSceneEnum.OVERSEAS.getType().equals(innerBusinessData.getBusinessScene())) {
//                    diagOrderListItemResult.setPatientAge(PatientAgeUtil.englishAgeString(patientBirthday, orderTime));
//                }
//            }
//            if (orderTime.after(listDuccConfigManager.getStaticInvoiceStartDate())) {
//                diagOrderListItemResult.setCheckInvoice(Boolean.TRUE);
//            }
//            Date appointmentTime = DateUtil.parseDateWithPatterns(item.getAppointmentTime(), "yyyy-MM-dd HH:mm:ss");
//
//
//            if (appointmentTime != null) {
//                diagOrderListItemResult.setOriginalAppointmentTime(DateFormatUtils.format(appointmentTime, "yyyy-MM-dd HH:mm:ss"));
//                //SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd (EEEE) HH:mm");
//                //String strAppointmentTime = sdf.format(appointmentTime);
//                //diagOrderListItemResult.setOriginalAppointmentTime(DateFormatUtils.format(appointmentTime, "yyyy-MM-dd HH:mm:ss"));
//                // SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd (EEEE) HH:mm");
//                //String strAppointmentTime = sdf.format(appointmentTime);
//                Integer segment = null;
//                if (Objects.nonNull(item.getBusinessData())){
//                    segment = JsonUtil.parseObject(item.getBusinessData()).getInteger("segment");
//                }
//                String strAppointmentTime = getAppointmentTime(appointmentTime, segment);
//                // String strAppointmentTime = com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil.formatDate(appointmentTime, com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil.PATTERN_WEEK_NOON_KK_MINUTE);
//                diagOrderListItemResult.setShowAppointmentTime(strAppointmentTime);
//            }
//            // 便捷复诊增加逻辑@张凯
//            if (duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.CONVENIENT_FOLLOW_SCENE_LIST, String.valueOf(diagOrderListItemResult.getBusinessScene()))) {
//                // 待接诊未取消 进入问诊要提示
//                if (
//                        DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagOrderListItemResult.getDiagStatus())
//                                &&
//                                !(
//                                        CancelStatusEnum.CANCELED.getCancelStatus().equals(diagOrderListItemResult.getCancelStatus())
//                                                ||
//                                                CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagOrderListItemResult.getCancelStatus())
//                                )
//                                &&
//                                Objects.equals(PayStatusEnum.PAID.getPayStatus(), diagOrderListItemResult.getPayStatus())
//                ) {
//                    diagOrderListItemResult.setInImFlag(2);
//                    diagOrderListItemResult.setInImToast(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.CONVENIENT_FOLLOW_IN_IM_TOAST, "您和医生还在沟通中，便捷复诊将在问诊结束后生效"));
//                }
//            }
//            resultData.add(diagOrderListItemResult);
//        }
//        logger.info("DiagListDataQueryFass#putProcessResultData -> resultData={}", JsonUtil.toJSONString(resultData));
//        context.putProcessResultData(queryBean, resultData);
//    }
//
//    /**
//     * 获取预约时间
//     * @param appointmentTime
//     * @param segment
//     * @return
//     */
//    private String getAppointmentTime(Date appointmentTime, Integer segment) {
//        String strAppointmentTime = null;
//        if (Objects.nonNull(segment)) {
//            strAppointmentTime  = com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil.formatDate(appointmentTime, com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil.PATTERN_WEEK_NOON_KK_MINUTE);
//            for (Integer key : segmentMap.keySet()) {
//                boolean contains = strAppointmentTime.contains(segmentMap.get(key));
//                if (contains) {
//                    strAppointmentTime = strAppointmentTime.replaceAll(segmentMap.get(key), segmentMap.get(segment));
//                }
//            }
//        }
//        return strAppointmentTime;
//    }
//}
