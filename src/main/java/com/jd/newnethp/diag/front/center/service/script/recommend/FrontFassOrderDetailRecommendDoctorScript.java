package com.jd.newnethp.diag.front.center.service.script.recommend;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.doctor.illcase.audit.export.dto.electricmedical.DiseaseBaseDTO;
import com.jd.doctor.illcase.audit.export.dto.electricmedical.ElectricMedicalRecordDTO;
import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.rx.doctor.export.dto.RxDetailDTO;
import com.jd.nethp.rx.doctor.export.param.RxQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.constants.DoctorListConfigConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.coupon.FinalPriceCouponDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.ElectricMedicalRecordServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.PayStatusEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单详情页推荐医生列表
 * @author pengdeman
 */
public class FrontFassOrderDetailRecommendDoctorScript extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private LbsServiceRpc lbsServiceRpc;
    @Autowired
    private DoctorListService doctorListService;
    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;
    @Autowired
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;
    @Autowired
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;
    @Autowired
    private ElectricMedicalRecordServiceRpc electricMedicalRecordServiceRpc;

    @Autowired
    private VegaService vegaService;

    @Override
    public Object run(Binding binding) {
        Map<String, Object> result = new HashMap<>();
        String pin = null;
        Long diagId = null;
        try {
            logger.info("FrontFassOrderDetailRecommendDoctorScript->param={}", JsonUtil.toJSONString(binding));
            if (Objects.isNull(binding.getVariable("pin")) || Objects.isNull(binding.getVariable("diagId"))) {
                logger.error("FrontFassOrderDetailRecommendDoctorScript->param error! param={}", JsonUtil.toJSONString(binding));
                return result;
            }
            pin = (String) binding.getVariable("pin");
            diagId = (Long) binding.getVariable("diagId");
            Integer channel = Objects.isNull(binding.getVariable("channel")) ? 3 : (Integer) binding.getVariable("channel");
            // 【互医&京购&药急送】买药秒送（药急送）京购小程序和主流程需求 https://joyspace.jd.com/pages/RUUcPN9DqgN7ECKPlj6V 需要屏蔽channel=20的 不推荐医生服务
            if(20==channel){
                return result;
            }
            boolean needDiseaseOption = Objects.isNull(binding.getVariable("needDiseaseOption")) || (Boolean) binding.getVariable("needDiseaseOption");
            DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(pin, diagId);
            if (Objects.isNull(diagInfoDTO)) {
                logger.error("FrontFassOrderDetailRecommendDoctorScript->queryDiagInfoByDiagId is null, pin={}, diagId={}", pin, diagId);
                return result;
            }
            Integer sortItem = Objects.isNull(binding.getVariable("sortItem")) ? null : (Integer) binding.getVariable("sortItem");
            logger.info("FrontFassOrderDetailRecommendDoctorScript->diagnoseStatus={} cancelStatus={} payStatus={}", diagInfoDTO.getDiagnoseStatus(), diagInfoDTO.getCancelStatus(), diagInfoDTO.getPayStatus());
            // 已取消
            boolean canceled = CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfoDTO.getCancelStatus()) || CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfoDTO.getCancelStatus());
            // 退款中
            boolean inRefund = PayStatusEnum.PAID.getPayStatus().equals(diagInfoDTO.getPayStatus()) && canceled;
            // 已完成
            boolean finishDiag = DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagInfoDTO.getDiagnoseStatus()) && PayStatusEnum.PAID.getPayStatus().equals(diagInfoDTO.getPayStatus());
            // 已退框
            boolean finishRefund = PayStatusEnum.REFUND.getPayStatus().equals(diagInfoDTO.getPayStatus());
            if (!canceled && !inRefund && !finishDiag && !finishRefund) {
                logger.error("FrontFassOrderDetailRecommendDoctorScript->不满足推荐规则！canceled={}, inRefund={}, finishDiag={}, finishRefund={}", canceled, inRefund, finishDiag, finishRefund);
                return result;
            }

            Map<String, Object> searchParamMap = new HashMap<>();
            searchParamMap.put("pageNo", 1);
            searchParamMap.put("pageSize", 10);
            //searchParamMap.put("querySentence", this.buildQuerySentence(pin, diagInfoDTO));
            // 疾病方向搜索，前端点击某个疾病方向标签进行二次搜索
            if (Objects.nonNull(binding.getVariable("diseaseDomainId"))) {
                searchParamMap.put("diseaseDomainList", Lists.newArrayList(binding.getVariable("diseaseDomainId")));
            }
            // cancelCode 13 - 患者情况建议线下就医 - 医生取消
            searchParamMap.put("templateCode", (Objects.isNull(diagInfoDTO.getCancelCode()) || !Objects.equals(diagInfoDTO.getCancelCode(), 13)) ? "diag_cancel_other" : "diag_cancel_offline");
            // 召回剔除当前被取消医生
            if (Objects.nonNull(diagInfoDTO.getReceptionDoctorId())) {
                searchParamMap.put("excludeDocIds", Lists.newArrayList(diagInfoDTO.getReceptionDoctorId()));
            }
            // 是否返回疾病方向聚合 0否1是 diseaseDomainList
            searchParamMap.put("diseaseDomainAgg", needDiseaseOption ? 1 : 0);
            if (Objects.nonNull(sortItem) && Objects.equals(sortItem, 2)) {
                Division division = this.getDivison(binding.getVariable("longitude"), binding.getVariable("latitude"));
                if (Objects.nonNull(division) && Objects.nonNull(division.getProvinceId())) {
                    searchParamMap.put("provinceId", division.getProvinceId());
                }
            }
            if (Objects.nonNull(sortItem) && Objects.equals(sortItem, 4)) {
                searchParamMap.put("isExpert", true);
            }
            if (Objects.nonNull(sortItem) && (Objects.equals(sortItem, 1)
                    || Objects.equals(sortItem, 3) || Objects.equals(sortItem, 5))) {
                searchParamMap.put("sortItem", binding.getVariable("sortItem"));
            }
            Map<String, Object> ext = new HashMap<>();
            ext.put("cancelCode", diagInfoDTO.getCancelCode());
            Map<String, Object> coordinate = new HashMap<>();
            coordinate.put("longitude", binding.getVariable("longitude"));
            coordinate.put("latitude", binding.getVariable("latitude"));
            ext.put("coordinate", coordinate);
            Map<String, Object> userInfo = new HashMap<>();
            // 主数据性别1男2女，搜索0男1女
            userInfo.put("sex", diagInfoDTO.getPatientSex() == 1 ? 0 : 1);
            userInfo.put("birthday", diagInfoDTO.getPatientBirthday());
            ext.put("userInfo", userInfo);
            Map<String, Object> diagInfo = new HashMap<>();
            diagInfo.put("diseaseDesc", diagInfoDTO.getDiseaseDesc());
            diagInfo.put("rxDiagnosis", this.buildDiseaseNameList(pin, diagInfoDTO));
            diagInfo.put("docLv1DepartName", diagInfoDTO.getReceptionFirstDepartmentName());
            diagInfo.put("docLv2DepartName", diagInfoDTO.getReceptionSecondDepartmentName());
            ext.put("diagInfo", diagInfo);
            searchParamMap.put("ext", ext);
            Map<String, Object> searchResult = unifiedSearchPortalExportRpc.search("diagCompletedDoctorList", searchParamMap);
            if (Objects.isNull(searchResult) || java.util.Objects.isNull(searchResult.get("doctorInfoList"))) {
                logger.error("FrontFassOrderDetailRecommendDoctorScript->unifiedSearchPortalExportRpc.search没有推荐出医生，pin={}, searchResult={}", pin, JsonUtil.toJSONString(searchResult));
                return result;
            }
            List<Map<String, Object>> doctorInfoList = (List<Map<String, Object>>) searchResult.get("doctorInfoList");
            List<Long> doctorIds = doctorInfoList.stream().map(doctorInfo -> doctorInfo.get("doctorId")).filter(Objects::nonNull).map(Object::toString).map(Long::parseLong).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(doctorIds)) {
                logger.error("FrontFassOrderDetailRecommendDoctorScript->医生id过滤后不存在符合条件的医生id！，pin={}, searchResult={}", pin, JsonUtil.toJSONString(searchResult));
                return result;
            }
            String diseaseDomainName = null;
            if (Objects.nonNull(binding.getVariable("diseaseDomainName"))) {
                diseaseDomainName = (String) binding.getVariable("diseaseDomainName");
            }
            String stringConfig = duccUtil.getStringConfig(DuccResource.DOCTOR_CONFIG, DoctorListConfigConstants.DOCTOR_LIST_ORDER_DETAIL_RECOMMEND_DOCTOR_LIST, "");
            DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
            doctorListSearchSuppor.setPin(pin);
            doctorListSearchSuppor.setChannel(channel);
            //doctorListSearchSuppor.setParamContext(new HashMap<>());
            //疾病标签作为猜你想问的querySentence
            doctorListSearchSuppor.putParamContextObject(DoctorCompConstants.QUERY_SENTENCE,diseaseDomainName);
            List<DoctorListItemDTO> doctorListItemDTOList = doctorListService.queryDoctorListFrame(stringConfig, doctorIds, null, doctorListSearchSuppor, null);
//            result.put("doctorList", doctorListItemDTOList);
            // 根据currentPrice重置jdPriceDesc字段的值
            for (DoctorListItemDTO doctorListItemDTO : doctorListItemDTOList){
                Map<String, Object> extendInfo = doctorListItemDTO.getExtendInfo();
                if(MapUtils.isNotEmpty(extendInfo) && extendInfo.containsKey("showServiceInfo")){
                    Object showServiceInfo = extendInfo.get("showServiceInfo");
                    List<DoctorServiceInfo> showServiceList = (List<DoctorServiceInfo>) showServiceInfo;
                    for (DoctorServiceInfo doctorServiceInfo : showServiceList) {
                        if (StringUtil.isBlank(doctorServiceInfo.getFinalPriceFlag())) {
                            continue;
                        }
                        // 目前只给接了到手价的价格重置jdPriceDesc
                        doctorServiceInfo.setJdPriceDesc("￥" + doctorServiceInfo.getCurrentPrice().setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + "起");
                    }
                }
            }
            result.put("doctorList", CovertResultUtil.getFinalResult(doctorListItemDTOList));
            // 筛选区域
            result.put("aggList", this.buildComprehensiveSortList(sortItem));
            // 疾病方向聚合列表
            result.put("diseaseDomainList",searchResult.get("diseaseDomainList"));
            Map<String, Object> moreDoctorButton = new HashMap<>();
            moreDoctorButton.put("more", "查看更多医生");

            if (Objects.isNull(diseaseDomainName) && Objects.nonNull(searchResult.get("diseaseDomainList"))) {
                List<Map<String, Object>> diseaseDomainList = (List<Map<String, Object>>) searchResult.get("diseaseDomainList");
                if (CollectionUtil.isNotEmpty(diseaseDomainList) && Objects.nonNull(diseaseDomainList.get(0))) {
                    Map<String, Object> diseaseDomain = diseaseDomainList.get(0);
                    if (Objects.nonNull(diseaseDomain.get("diseaseDomainName"))) {
                        diseaseDomainName = diseaseDomain.get("diseaseDomainName").toString();
                    }
                }
            }
            moreDoctorButton.put("jumpUrl", "https://m.healthjd.com/doctorHospitalList/?querySentence="+(Objects.nonNull(diseaseDomainName) ? diseaseDomainName : ""));
            result.put("moreDoctorButton", moreDoctorButton);
            result.put("title", "知名专家在线问诊");
            result.put("subTitleText", "根据您的诊疗情况，您可以选择其他专家问诊");
            result.put("traceId", searchResult.get("logId"));
            result.put("reportABSet", searchResult.get("reportABSet"));
            // 执行优惠信息组件脚本
            Map<String, Object> param = new HashMap<>();
            param.put("pin", pin);

            // 去重的plus券
            Set<String> plusCouponDuplicateSet = new HashSet<>();
            List<FinalPriceCouponDTO> unrepeatedFinalPriceCouponList = new ArrayList<>();
            logger.info("FrontFassOrderDetailRecommendDoctorScript->run-list，pin={}, doctorListItemDTOList={}", pin, JsonUtil.toJSONString(doctorListItemDTOList));
            List<CouponForSkuDTO> componentSkuList = new ArrayList<>();
            for (DoctorListItemDTO doctorListItemDTO : doctorListItemDTOList){
                CouponForSkuDTO couponForSkuDTO = new CouponForSkuDTO();
                couponForSkuDTO.setDoctorId(doctorListItemDTO.getDoctorId());
                List<Long> skus = new ArrayList<>();
                if(CollectionUtil.isEmpty(doctorListItemDTO.getServiceList())){
                    continue;
                }
                Map<String, Object> extendInfo = doctorListItemDTO.getExtendInfo();
                if(MapUtils.isNotEmpty(extendInfo) && extendInfo.containsKey("showServiceInfo")){
//                    Object showServiceInfo = extendInfo.get("showServiceInfo");
                    List<DoctorServiceInfo> showServiceList = (List<DoctorServiceInfo>) extendInfo.get("showServiceInfo");
//                    List<DoctorServiceInfo> showServiceList = JsonUtil.parseArray(JsonUtil.toJSONString(showServiceInfo), DoctorServiceInfo.class);
                    for (DoctorServiceInfo doctorServiceInfo : showServiceList) {
                        List<FinalPriceCouponDTO> canUseCouponList = doctorServiceInfo.getCanUseCouponList();
                        if (CollectionUtil.isNotEmpty(canUseCouponList)) {
                            for (FinalPriceCouponDTO couponDTO : canUseCouponList) {
                                if (Objects.equals(31, couponDTO.getCouponType())) {
                                    String plusCouponDuplicateStr = couponDTO.getQuota() + "_" + couponDTO.getDiscount();
                                    if (!plusCouponDuplicateSet.contains(plusCouponDuplicateStr)) {
                                        plusCouponDuplicateSet.add(plusCouponDuplicateStr);
                                        unrepeatedFinalPriceCouponList.add(couponDTO);
                                    }
                                }
                            }
                        }
                    }
                }
                for (Services services : doctorListItemDTO.getServiceList()){
                    skus.add(services.getSkuId());
                }
                couponForSkuDTO.setPin(pin);
                couponForSkuDTO.setSkus(skus);
                componentSkuList.add(couponForSkuDTO);
                if(componentSkuList.size()>=10){
                    break;
                }
            }
            logger.error("FrontFassOrderDetailRecommendDoctorScript->run-coupon，pin={}, unrepeatedFinalPriceCouponList={}", pin, JsonUtil.toJSONString(unrepeatedFinalPriceCouponList));
            param.put("unrepeatedFinalPriceCouponList", unrepeatedFinalPriceCouponList);
            param.put("componentSkuList", componentSkuList);
            logger.info("FrontFassOrderDetailRecommendDoctorScript->execute-FrontFassDoctorDetailCouponExtendScript-param={}", JsonUtil.toJSONString(param));
            // 调用优惠信息组件
            Object res = vegaService.executeScript("FrontFassDoctorDetailCouponExtendScript", param);
            logger.info("FrontFassOrderDetailRecommendDoctorScript->execute-FrontFassDoctorDetailCouponExtendScript-res={}", JsonUtil.toJSONString(res));
            if (Objects.nonNull(res)) {
                Map<String,Object> resMap = (Map<String, Object>) res;
                result.put("recommendDoctorCantUseCoupon", resMap);
            }
            result.put("extendInfo", CovertResultUtil.getFinalResult(doctorListSearchSuppor.getExtendInfo()));

        } catch (Exception e) {
            logger.error("FrontFassOrderDetailRecommendDoctorScript->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassOrderDetailRecommendDoctorScript_error, String.format("IM诊中推荐医生脚本FrontFassOrderDetailRecommendDoctorScript异常, pin=%s, diagId=%s, logId=%s, error=%s", pin, diagId, MDC.get(SystemConstant.RX_LOGID), e));
        }

        logger.info("FrontFassOrderDetailRecommendDoctorScript->result={}", JsonUtil.toJSONString(result));
        return result;
    }

    private List<String> buildDiseaseNameList(String pin, DiagInfoDTO diagInfoDTO) {
        List<String> diseaseList = new ArrayList<>();
        try {
            RxQueryParam qeQueryParam = new RxQueryParam();
            qeQueryParam.setDiagId(diagInfoDTO.getPlatformDiagId());
            qeQueryParam.setDoctorPin(diagInfoDTO.getReceptionDoctorPin());
            List<RxDetailDTO> rxInfoByDiagId = rxCenterDoctorExportServiceRpc.findRxInfoByDiagId(qeQueryParam);
            if (CollectionUtil.isNotEmpty(rxInfoByDiagId)) {
                for (RxDetailDTO rxDetailDTO : rxInfoByDiagId) {
                    if(rxDetailDTO.getRxInfoDTO() == null || StringUtil.isBlank(rxDetailDTO.getRxInfoDTO().getDisease())){
                        continue;
                    }
                    String disease = rxDetailDTO.getRxInfoDTO().getDisease();
//                    List<JSONObject> diseaseJsonList = JsonUtil.parseArray(disease, JSONObject.class);
                    List<JSONObject> diseaseJsonList = null;
                    try{
                        diseaseJsonList = JsonUtil.parseArray(disease, JSONObject.class);
                    }catch (Exception e){
                        logger.info("FrontFassOrderDetailRecommendDoctorScript->buildDiseaseNameList->disease not json",e);
                        diseaseList.add(disease);
                        continue;
                    }
                    if(CollectionUtil.isEmpty(diseaseJsonList)){
                        continue;
                    }
                    for (JSONObject diseaseJson : diseaseJsonList) {
                        if (Objects.isNull(diseaseJson.getString("name"))) {
                            continue;
                        }
                        diseaseList.add(diseaseJson.getString("name"));
                    }
                }
            }
            if (CollectionUtil.isEmpty(diseaseList)) {
                List<ElectricMedicalRecordDTO> electricMedicalRecords = electricMedicalRecordServiceRpc.queryEmRecordByDiagId("FrontFassImRecommendDoctorScript", diagInfoDTO.getPlatformDiagId());
                if (CollectionUtil.isNotEmpty(electricMedicalRecords)) {
                    for (ElectricMedicalRecordDTO electricMedicalRecord : electricMedicalRecords) {
                        if (CollectionUtil.isEmpty(electricMedicalRecord.getDiseaseNameList())) {
                            continue;
                        }
                        for (DiseaseBaseDTO diseaseInfo : electricMedicalRecord.getDiseaseNameList()) {
                            if (Objects.isNull(diseaseInfo.getDiseaseName())) {
                                continue;
                            }
                            diseaseList.add(diseaseInfo.getDiseaseName());
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("FrontFassOrderDetailRecommendDoctorScript->buildDiseaseNameList->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassImRecommendDoctorScript_error, String.format("IM诊中推荐医生脚本FrontFassOrderDetailRecommendDoctorScript查询疾病信息异常, pin=%s, diagId=%s, logId=%s", pin, diagInfoDTO.getPlatformDiagId(), MDC.get(SystemConstant.RX_LOGID)));
        }
        logger.info("FrontFassOrderDetailRecommendDoctorScript->buildDiseaseNameList->diseaseList={}", diseaseList);
        return diseaseList;
    }

    /**
     * 构建综合排序筛选项
     * @return
     */
    private List<Map<String, Object>> buildComprehensiveSortList(Integer sortItem) {
        List<Map<String, Object>> comprehensiveSortList = new ArrayList<>();
        Map<String, Object> zhpx = new HashMap<>();
        zhpx.put("text", "综合推荐");
        zhpx.put("id", 1);
        zhpx.put("selected", Objects.isNull(sortItem) || Objects.equals(sortItem, 1));
        comprehensiveSortList.add(zhpx);
        Map<String, Object> bdys = new HashMap<>();
        bdys.put("text", "本地医生");
        bdys.put("id", 2);
        bdys.put("selected", Objects.equals(sortItem, 2));
        comprehensiveSortList.add(bdys);
        Map<String, Object> hpyx = new HashMap<>();
        hpyx.put("text", "好评优先");
        hpyx.put("id", 3);
        hpyx.put("selected", Objects.equals(sortItem, 3));
        comprehensiveSortList.add(hpyx);
        Map<String, Object> hfjs = new HashMap<>();
        hfjs.put("text", "回复极速");
        hfjs.put("id", 5);
        hfjs.put("selected", Objects.equals(sortItem, 5));
        comprehensiveSortList.add(hfjs);
        Map<String, Object> zmzj = new HashMap<>();
        zmzj.put("text", "知名专家");
        zmzj.put("id", 4);
        zmzj.put("selected", Objects.equals(sortItem, 4));
        comprehensiveSortList.add(zmzj);
        return comprehensiveSortList;
    }

    /**
     * 构建搜索词
     * 规则：优先使用处方或电子病例诊断疾病 > 主诉+年龄+性别 > 科室信息
     * @param pin 用户pin
     * @param diagInfoDTO 问诊单信息
     * @return querySentence
     */
    private Object buildQuerySentence(String pin, DiagInfoDTO diagInfoDTO) {
        String diseaseStr = this.buildDiseaseStr(pin, diagInfoDTO);
        if (StringUtil.isNotBlank(diseaseStr)) {
            return diseaseStr;
        } else if (Objects.nonNull(diagInfoDTO.getDiseaseDesc())) {
            return diagInfoDTO.getDiseaseDesc();
        } else {
            return Objects.isNull(diagInfoDTO.getReceptionSecondDepartmentName())?diagInfoDTO.getReceptionFirstDepartmentName():diagInfoDTO.getReceptionSecondDepartmentName();
        }
    }

    /**
     * 构建处方或电子病例诊断疾病
     * @param pin 用户pin
     * @param diagInfoDTO 问诊单信息
     * @return 疾病信息集合
     */
    private String buildDiseaseStr(String pin, DiagInfoDTO diagInfoDTO) {
        StringBuilder diseaseStr = new StringBuilder();
        try {
            RxQueryParam qeQueryParam = new RxQueryParam();
            qeQueryParam.setDiagId(diagInfoDTO.getPlatformDiagId());
            qeQueryParam.setDoctorPin(diagInfoDTO.getReceptionDoctorPin());
            List<RxDetailDTO> rxInfoByDiagId = rxCenterDoctorExportServiceRpc.findRxInfoByDiagId(qeQueryParam);
            if (CollectionUtil.isNotEmpty(rxInfoByDiagId)) {
                for (RxDetailDTO rxDetailDTO : rxInfoByDiagId) {
                    if(rxDetailDTO.getRxInfoDTO() == null || StringUtil.isBlank(rxDetailDTO.getRxInfoDTO().getDisease())){
                        continue;
                    }
                    String disease = rxDetailDTO.getRxInfoDTO().getDisease();
                    List<JSONObject> diseaseJsonList = JsonUtil.parseArray(disease, JSONObject.class);
                    if(CollectionUtil.isEmpty(diseaseJsonList)){
                        continue;
                    }
                    for (JSONObject diseaseJson : diseaseJsonList) {
                        if (Objects.isNull(diseaseJson.getString("name"))) {
                            continue;
                        }
                        diseaseStr.append(diseaseJson.getString("name")).append(",");
                    }
                }
            }
            if (diseaseStr.length() == 0) {
                List<ElectricMedicalRecordDTO> electricMedicalRecords = electricMedicalRecordServiceRpc.queryEmRecordByDiagId("FrontFassImRecommendDoctorScript", diagInfoDTO.getPlatformDiagId());
                if (CollectionUtil.isNotEmpty(electricMedicalRecords)) {
                    for (ElectricMedicalRecordDTO electricMedicalRecord : electricMedicalRecords) {
                        if (CollectionUtil.isEmpty(electricMedicalRecord.getDiseaseNameList())) {
                            continue;
                        }
                        for (DiseaseBaseDTO diseaseInfo : electricMedicalRecord.getDiseaseNameList()) {
                            if (Objects.isNull(diseaseInfo.getDiseaseName())) {
                                continue;
                            }
                            diseaseStr.append(diseaseInfo.getDiseaseName()).append(",");
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("FrontFassImRecommendDoctorScript->buildDiseaseListInfo->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassImRecommendDoctorScript_error, String.format("IM诊中推荐医生脚本FrontFassImRecommendDoctorScript查询疾病信息异常, pin=%s, diagId=%s, logId=%s", pin, diagInfoDTO.getPlatformDiagId(), MDC.get(SystemConstant.RX_LOGID)));
        }
        logger.info("FrontFassImRecommendDoctorScript->buildDiseaseListInfo->diseaseStr={}", diseaseStr);
        return diseaseStr.toString();
    }

    private Division getDivison(Object lng, Object lat){
        if(Objects.isNull(lng) || Objects.isNull(lat)){
            return null;
        }
        Double lngConv = null;
        Double latConv = null;
        try{
            lngConv = Double.valueOf(lng.toString());
            latConv = Double.valueOf(lat.toString());
        }catch (Exception e){
            logger.info("FrontFassImRecommendDoctorScript,经纬度 格式不对:{},{}",lng,lat);
            return null;
        }
        P2pServiceRequest request=new P2pServiceRequest();
        request.setLongitude(lngConv);
        request.setLatitude(latConv);
        request.setLbsType(LbsTypeEnum.JD_TYPE);
        return lbsServiceRpc.getDivisionByP2p(request);
    }
}
