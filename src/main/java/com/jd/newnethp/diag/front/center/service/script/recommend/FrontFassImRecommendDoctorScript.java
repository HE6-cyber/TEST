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
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO;
import com.jd.nethp.rx.doctor.export.dto.RxDetailDTO;
import com.jd.nethp.rx.doctor.export.param.RxQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.DoctorCompConstants;
import com.jd.newnethp.diag.front.center.common.constants.DoctorListConfigConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SkuAndCouponResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SkuCouponDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.newuser.NewUserService;
import com.jd.newnethp.diag.front.center.service.patient.order.SubmitOrderPageService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.ElectricMedicalRecordServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 诊中IM推荐医生脚本
 * 接口文档：https://joyspace.jd.com/pages/Ut7aFK3phaUOMvAvBTur
 * @author pengdeman
 */
public class FrontFassImRecommendDoctorScript extends SingletonScript {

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
    private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc;
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource
    private SubmitOrderPageService submitOrderPageService;

    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private NewUserService newUserService;

    @Resource
    private VegaService vegaService;

    @Override
    public Object run(Binding binding) {
        Map<String, Object> result = new HashMap<>();
        String pin = null;
        Long diagId = null;
        try {
            logger.info("FrontFassImRecommendDoctorScript->param={}", JsonUtil.toJSONString(binding));
            if (Objects.isNull(binding.getVariable("pin")) || Objects.isNull(binding.getVariable("diagId"))) {
                logger.error("FrontFassImRecommendDoctorScript->param error! param={}", JsonUtil.toJSONString(binding));
                return result;
            }
            pin = (String) binding.getVariable("pin");
            diagId = (Long) binding.getVariable("diagId");
            Integer channel = Objects.isNull(binding.getVariable("channel")) ? 3 : (Integer) binding.getVariable("channel");
            boolean needDiseaseOption = Objects.isNull(binding.getVariable("needDiseaseOption")) || (Boolean) binding.getVariable("needDiseaseOption");
            DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(pin, diagId);
            if (Objects.isNull(diagInfoDTO)) {
                logger.error("FrontFassImRecommendDoctorScript->queryDiagInfoByDiagId is null, pin={}, diagId={}", pin, diagId);
                return result;
            }
            logger.info("zxczxczcxzxcz={}",JsonUtil.toJSONString(diagInfoDTO));
            String innerBusinessData = diagInfoDTO.getInnerBusinessData();
            Map fastDiag = null;
            // 是否是快速问诊
            if (StringUtil.isNotBlank(innerBusinessData)){
                InnerBusinessData innerBusinessData1 = JsonUtil.parseObject(innerBusinessData, InnerBusinessData.class);
                // 快速问诊
                fastDiag = businessFastDiagCard(pin,innerBusinessData1.getBusinessScene(),diagId,diagInfoDTO, channel);
            }
            if (MapUtils.isNotEmpty(fastDiag)){
                result.put("fastDiag",fastDiag);
            }
            Integer sortItem = Objects.isNull(binding.getVariable("sortItem")) ? null : (Integer) binding.getVariable("sortItem");
            Map<String, Object> searchParamMap = new HashMap<>();
            searchParamMap.put("pageNo", 1);
            searchParamMap.put("pageSize", 2);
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
            userInfo.put("age", diagInfoDTO.getPatientBirthday());
            ext.put("userInfo", userInfo);
            Map<String, Object> diagInfo = new HashMap<>();
            diagInfo.put("diseaseDesc", diagInfoDTO.getDiseaseDesc());
            diagInfo.put("rxDiagnosis", this.buildDiseaseNameList(pin, diagInfoDTO));
            diagInfo.put("docLv1DepartName", diagInfoDTO.getReceptionFirstDepartmentName());
            diagInfo.put("docLv2DepartName", diagInfoDTO.getReceptionSecondDepartmentName());
            ext.put("diagInfo", diagInfo);
            searchParamMap.put("ext", ext);
            PageABTestDTO pageABTestDTO = new PageABTestDTO();
            pageABTestDTO.setPin(pin);
            pageABTestDTO.setPageName("showTimesCard");
            //试金石判断 是否需要展示次卡，如果
            PageTouchstoneResult pageTouchstone = grayscaleService.pageTouchstone(pageABTestDTO);
            if (StringUtil.equals(pageTouchstone.getLabel(),"new2")
                    || StringUtil.equals(pageTouchstone.getLabel(),"new3")){
                Boolean plus = isPlus(pin);
                logger.info("FrontFassImRecommendDoctorScript->run|pin={},plus={}",pin,plus);
                // 构建次卡服务信息
                Map recommendScriptMap = new HashMap();
                recommendScriptMap.put("userPin",pin);
                recommendScriptMap.put("diagInfoDTO",diagInfoDTO);
                recommendScriptMap.put("isPlus",plus);
                recommendScriptMap.put("pageTouchstone",pageTouchstone);
                Map res = (Map)vegaService.executeScript("ImRecommentMultiUseCardScript", recommendScriptMap);
                if (MapUtils.isNotEmpty(res)){
                    result.put("multiUseCard",res);
                }
            }
            result.put("multiUseCardAbTest",pageTouchstone.getBuriedStr());


            Map<String, Object> searchResult = unifiedSearchPortalExportRpc.search("diagCompletedDoctorList", searchParamMap);
            if (Objects.isNull(searchResult) || java.util.Objects.isNull(searchResult.get("doctorInfoList"))) {
                logger.error("FrontFassImRecommendDoctorScript->unifiedSearchPortalExportRpc.search没有推荐出医生，pin={}, searchResult={}", pin, JsonUtil.toJSONString(searchResult));
                return result;
            }
            List<Map<String, Object>> doctorInfoList = (List<Map<String, Object>>) searchResult.get("doctorInfoList");
            List<Long> doctorIds = doctorInfoList.stream().map(doctorInfo -> doctorInfo.get("doctorId")).filter(Objects::nonNull).map(Object::toString).map(Long::parseLong).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(doctorIds)) {
                logger.error("FrontFassImRecommendDoctorScript->医生id过滤后不存在符合条件的医生id！，pin={}, searchResult={}", pin, JsonUtil.toJSONString(searchResult));
                return result;
            }
            // 测试医生id白名单
//            List<Long> testDoctorIdList = duccUtil.getListConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "order_detail_recommend_doctor_test_doctor_id_config", Long.class);
//            if (CollectionUtil.isNotEmpty(testDoctorIdList)) {
//                doctorIds.addAll(testDoctorIdList);
//            }
            String stringConfig = duccUtil.getStringConfig(DuccResource.DOCTOR_CONFIG, DoctorListConfigConstants.DOCTOR_LIST_IM_RECOMMEND_DOCTOR_LIST, "");
            DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
            doctorListSearchSuppor.setPin(pin);
            doctorListSearchSuppor.setChannel(channel);
            String diseaseDomainName = null;
            if (Objects.nonNull(binding.getVariable("diseaseDomainName"))) {
                diseaseDomainName = (String) binding.getVariable("diseaseDomainName");
            }
            doctorListSearchSuppor.putParamContextObject("diagId",diagId);
            doctorListSearchSuppor.putParamContextObject("diagId",diagId);
            doctorListSearchSuppor.putParamContextObject("diagType",diagInfoDTO.getDiagType());
            doctorListSearchSuppor.putParamContextObject("cancelStatus",diagInfoDTO.getCancelStatus());
            doctorListSearchSuppor.putParamContextObject("patientId",diagInfoDTO.getPatientId());
            //doctorListSearchSuppor.setParamContext(new HashMap<>());
            doctorListSearchSuppor.putParamContextObject(DoctorCompConstants.QUERY_SENTENCE,diseaseDomainName);
            List<DoctorListItemDTO> doctorListItemDTOList = doctorListService.queryDoctorListFrame(stringConfig, doctorIds, null, doctorListSearchSuppor, null);
            if (CollectionUtil.isNotEmpty(doctorListItemDTOList)){
                for (DoctorListItemDTO doctorListItemDTO : doctorListItemDTOList) {
                    Map<String, Object> extendInfo = doctorListItemDTO.getExtendInfo();
                    if (MapUtils.isNotEmpty(extendInfo) && extendInfo.containsKey("doctorHomeUrl")){
                        String string = extendInfo.get("doctorHomeUrl").toString();
                        string = string + "&doctor_source=im_chat_recommendation";
                        extendInfo.put("doctorHomeUrl",string);
                    }
                }
            }
            result.put("recommendDoctorList", doctorListItemDTOList);
            if (MapUtils.isNotEmpty(fastDiag) && fastDiag.keySet().size() > 1){
                //有推荐极速问诊
                result.put("recommendDoctorListTitle", "推荐专家服务");
            }
            // 筛选区域
            result.put("comprehensiveSort", this.buildComprehensiveSortList(sortItem));
            // 疾病方向聚合列表
            result.put("diseaseDomainList",searchResult.get("diseaseDomainList"));
            result.put("bottomButtonText", "查看更多医生");
            if (Objects.isNull(diseaseDomainName) && Objects.nonNull(searchResult.get("diseaseDomainList"))) {
                List<Map<String, Object>> diseaseDomainList = (List<Map<String, Object>>) searchResult.get("diseaseDomainList");
                if (CollectionUtil.isNotEmpty(diseaseDomainList) && Objects.nonNull(diseaseDomainList.get(0))) {
                    Map<String, Object> diseaseDomain = diseaseDomainList.get(0);
                    if (Objects.nonNull(diseaseDomain.get("diseaseDomainName"))) {
                        diseaseDomainName = diseaseDomain.get("diseaseDomainName").toString();
                    }
                }
            }
            result.put("bottomButtonUrl", "https://m.healthjd.com/doctorHospitalList/?querySentence="+(Objects.nonNull(diseaseDomainName) ? diseaseDomainName : ""));
            result.put("traceId", searchResult.get("logId"));
            result.put("reportABSet", searchResult.get("reportABSet"));
            result.put("extendInfo", CovertResultUtil.getFinalResult(doctorListSearchSuppor.getExtendInfo()));

        } catch (Exception e) {
            logger.error("FrontFassImRecommendDoctorScript->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassImRecommendDoctorScript_error, String.format("IM诊中推荐医生脚本FrontFassImRecommendDoctorScript异常, pin=%s, diagId=%s, logId=%s, error=%s", pin, diagId, MDC.get(SystemConstant.RX_LOGID), e));
        }
        logger.info("FrontFassImRecommendDoctorScript->result={}", JsonUtil.toJSONString(result));
        return result;
    }

    private Map businessFastDiagCard(String pin, Integer businessScene,Long diagId,DiagInfoDTO diagInfoDTO, Integer channel) {
        if (businessScene == null || !duccUtil.hasConfigByValue(DuccResource.DOCTOR_CONFIG, "ImRecommendDoctorFastCardBusinessScene", businessScene)){
            return null;
        }
        Map<String, Object> extendData = new HashMap<>();


        // 查询plus权益次数
        try {
            String finalPin = pin;
            CompletableFuture<Integer> plusRemainFutrue = CompletableFuture.supplyAsync(() -> isPlusUser(finalPin), threadPoolTaskExecutor);
            //inquiryGuideScene=6 ------> businessScene=37
            String json = "{\"businessScene\":37,\"tenantType\":\"JD8888\",\"channel\":" + channel + "}";
            logger.info("FrontFassImRecommendDoctorScript->businessFastDiagCard, json={}", json);
            SkuAndCouponResultDTO skuAndCouponResultDTO = submitOrderPageService.getCardShowSkuInfoList(37, finalPin, null, json, JsonUtil.parseObject(json));

            Integer plusRemain = plusRemainFutrue.get(1000, TimeUnit.MILLISECONDS);
            SkuCouponDTO skuCouponDTO = skuAndCouponResultDTO.getSkuCouponList().stream().findFirst().orElse(null);
            List list = new ArrayList();
            Map map = null;
            if (skuCouponDTO != null) {
                map = fastDiagCard(skuCouponDTO,plusRemain,diagId, diagInfoDTO);
                // 极速新人券标签
                JSONObject bodyJson = new JSONObject();
                bodyJson.put("userPin", finalPin);
                bodyJson.put("sceneCode", "QuickDiagNewUser");
                bodyJson.put("sourcePage", "im");
                Object fastDiagNewUserLabel = newUserService.getNewUserLabel(bodyJson);
                if (Objects.nonNull(fastDiagNewUserLabel)) {
                    Map<String, Object> fastDiagNewUserLabelInfo = (Map<String, Object>) fastDiagNewUserLabel;
                    map.put("fastDiagNewUserLabel", fastDiagNewUserLabel);
                    map.put("bubbleIcon", fastDiagNewUserLabelInfo.get("labelUrl"));
                }
            }
            if (MapUtils.isNotEmpty(map)){
                list.add(map);
            }
            if (CollectionUtil.isNotEmpty(list)){
                extendData.put("fastDiagTitle","极速问诊服务");
                extendData.put("fastDiagList",list);
            }
        }catch (Throwable e){
            logger.error("ImRecommendServiceExtendScript.businessFastDiagCard",e);
        }
        return extendData;
    }

    private Integer isPlusUser(String userPin) {
        PlusBeneficialRemainParamDTO paramDTO = new PlusBeneficialRemainParamDTO();
        paramDTO.setUserPin(userPin);
        paramDTO.setBeneficialProviderList(Lists.newArrayList(16, 202));
        PlusBeneficialRemainDTO dto = beneficialJdPlusExportServiceRpc.queryPlusBeneficialRemainV2(paramDTO);
        if (dto != null){
            return dto.getCount();
        }
        return 0;
    }

    private Boolean  isPlus(String userPin) {
        return isPlusUser(userPin) > 0;
    }
    private static Map fastDiagCard(SkuCouponDTO skuCouponDTO, Integer plusRemain,Long diagId,DiagInfoDTO diagInfoDTO) {
        BigDecimal price = skuCouponDTO.getShowSkuInfoDTO().getPrice();
        String title = skuCouponDTO.getShowSkuInfoDTO().getTitle();
        List<Map<String, Object>> subtitleList = null;
        if (CollectionUtil.isNotEmpty(skuCouponDTO.getShowSkuInfoDTO().getSubtitleList())){
            subtitleList = Arrays.asList(skuCouponDTO.getShowSkuInfoDTO().getSubtitleList().get(0));
        }
        Map<String, Object> map = new HashMap<>();
        map.put("title", title);
        map.put("titleIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/244219/19/25336/5588/673daa6dF37700d83/d5babf962cc2c3ce.png");
        map.put("price", price);
        map.put("skuId", skuCouponDTO.getShowSkuInfoDTO().getSkuId());
        if (plusRemain != null && plusRemain > 0 && price.compareTo(new BigDecimal("19.9")) >= 0) {
            map.put("price", price.subtract(new BigDecimal(10)));
            map.put("bubbleIcon", "https://img14.360buyimg.com/imagetools/jfs/t1/248156/6/25232/16321/673dad2fF74d4d46f/2d1edb3ef19589cc.png");
        }
        map.put("skuImage", "https://img11.360buyimg.com/imagetools/jfs/t1/132909/23/49016/30405/673dad2fFccd16c11/528e97306d3daacd.png");
        if (CollectionUtil.isNotEmpty(subtitleList)){
            map.put("subtitleList", subtitleList);
        }
        map.put("btnText", "去咨询");
        map.put("jumpUrl", "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=6&pageFrom=RecForUcs");
        // 匿名用户不带diagId
        if(null!=diagId && null!=diagInfoDTO.getPatientId()){
            // 只有!(10004||10005 ) &取消才带主诉 || 10001 带主诉
            Integer diagType = diagInfoDTO.getDiagType();
            if(10001 == diagType){
                map.put("jumpUrl", "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=6&pageFrom=RecForUcs&diagId="+diagId);
            }else{
                if(10004 != diagType && 10005 != diagType){
                    if (CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfoDTO.getCancelStatus())
                            || CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfoDTO.getCancelStatus())){
                        map.put("jumpUrl", "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=6&pageFrom=RecForUcs&diagId="+diagId);
                    }
                }
            }
        }
        map.put("onlineIcon", "https://img13.360buyimg.com/imagetools/jfs/t1/143973/26/48656/34071/004e5001F7c85b086/e067c01e97063a8c.gif");
        return map;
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
                    if(StringUtil.isBlank(disease)){
                        continue;
                    }
                    List<JSONObject> diseaseJsonList = Lists.newArrayList();
                    try{
                        diseaseJsonList = JsonUtil.parseArray(disease, JSONObject.class);
                    }catch (Exception e){
                        logger.info("FrontFassImRecommendDoctorScript->buildDiseaseNameList->disease not json",e);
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
            logger.error("FrontFassImRecommendDoctorScript->buildDiseaseNameList->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassImRecommendDoctorScript_error, String.format("IM诊中推荐医生脚本FrontFassImRecommendDoctorScript查询疾病信息异常, pin=%s, diagId=%s, logId=%s", pin, diagInfoDTO.getPlatformDiagId(), MDC.get(SystemConstant.RX_LOGID)));
        }
        logger.info("FrontFassImRecommendDoctorScript->buildDiseaseNameList->diseaseList={}", diseaseList);
        return diseaseList;
    }

    /**
     * 构建综合排序筛选项
     * @return List<Map<String, Object>>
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
