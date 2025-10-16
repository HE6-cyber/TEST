package com.jd.newnethp.diag.front.center.service.script.recommend;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.doctor.illcase.audit.export.dto.electricmedical.DiseaseBaseDTO;
import com.jd.doctor.illcase.audit.export.dto.electricmedical.ElectricMedicalRecordDTO;
import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.rx.doctor.export.dto.RxDetailDTO;
import com.jd.nethp.rx.doctor.export.param.RxQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.DoctorListConfigConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.ElectricMedicalRecordServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.RxCenterPatientExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 患友问诊底部推荐
 * 接口文档：https://joyspace.jd.com/pages/Ut7aFK3phaUOMvAvBTur
 * @author pengdeman
 */
public class FrontFassPatientFriendPageRecommendDoctorListScript extends SingletonScript {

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
    private RxCenterPatientExportServiceRpc rxCenterPatientExportServiceRpc;
    @Autowired
    private ElectricMedicalRecordServiceRpc electricMedicalRecordServiceRpc;
    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Autowired
    private JimRedisService jimRedisService;

    private static final String CACHE_KEY_PREFIX = "PatientFriendPageRecommendDoctorList:ip:";

    private static final Integer LIMIT_COUNT = 15;
    @Override
    public Object run(Binding binding) {
        Map<String, Object> result = new HashMap<>();
        String pin = null;
        Long diagId = null;
        try {
            logger.info("FrontFassPatientFriendPageRecommendDoctorListScript->param={}", JsonUtil.toJSONString(binding));
            if (!binding.hasVariable("diagId")) {
                logger.error("FrontFassPatientFriendPageRecommendDoctorListScript->param error! param={}", JsonUtil.toJSONString(binding));
                return result;
            }
            if (binding.hasVariable("pin")) {
                pin = (String) binding.getVariable("pin");
            }
            if (binding.hasVariable("ip")) {
                String ip = (String) binding.getVariable("ip");
                String key = CACHE_KEY_PREFIX + ip;
                String s = jimRedisService.get(key);
                logger.info("FrontFassPatientFriendPageRecommendDoctorListScript->key={},value={}", key,s);
                if (StringUtil.isNotEmpty(s)){
                    Integer num = Integer.valueOf(s);
                    if (num > LIMIT_COUNT){
                        logger.error("FrontFassPatientFriendPageRecommendDoctorListScript->ip={}，binds={},疑似刷子，已为您拦截，请关注",ip, JsonUtil.toJSONString(binding));
                        //Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_QUERYDOCTORLIST_KEY, String.format("【患友问诊-推荐医生列表页】一分钟超过%s次，疑似是刷子已为您拦截，请关注, pin=%s, ip=%s, logId=%s",LIMIT_COUNT, pin, ip, MDC.get(SystemConstant.RX_LOGID)));
                        return null;
                    }
                    jimRedisService.incBy(key,1);
                }else {
                    jimRedisService.setEx(key,"1",60, TimeUnit.SECONDS);
                }
            }

            Integer pageSize = 3;
            if (binding.hasVariable("pageSize")) {
                pageSize = (Integer) binding.getVariable("pageSize");
            }
            if (pageSize > 5){
                pageSize = 5;
            }

            diagId = Long.valueOf(binding.getVariable("diagId").toString());
            Integer channel = Objects.isNull(binding.getVariable("channel")) ? 3 : (Integer) binding.getVariable("channel");
            boolean needDiseaseOption = Objects.isNull(binding.getVariable("needDiseaseOption")) || (Boolean) binding.getVariable("needDiseaseOption");
            DiagInfoDTO diagInfoDTO = null;
            try {
                 diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(null, diagId);
            }catch (Exception e){
                logger.error("FrontFassPatientFriendPageRecommendDoctorListScript->queryDiagInfoByDiagId-error, pin={}, diagId={}", pin, diagId);
            }
            if (Objects.isNull(diagInfoDTO) || diagInfoDTO.getPlatformDiagId() == null) {
                logger.info("FrontFassPatientFriendPageRecommendDoctorListScript->queryDiagInfoByDiagId is null, pin={}, diagId={}", pin, diagId);
                return result;
            }
            Integer sortItem = Objects.isNull(binding.getVariable("sortItem")) ? null : (Integer) binding.getVariable("sortItem");
            Map<String, Object> searchParamMap = new HashMap<>();
            searchParamMap.put("pageNo", 1);
            searchParamMap.put("pageSize", pageSize);
            //searchParamMap.put("querySentence", this.buildQuerySentence(pin, diagInfoDTO));
            // 疾病方向搜索，前端点击某个疾病方向标签进行二次搜索
            if (Objects.nonNull(binding.getVariable("diseaseDomainId"))) {
                searchParamMap.put("diseaseDomainList", Lists.newArrayList(binding.getVariable("diseaseDomainId")));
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
            Map<String, Object> searchResult = unifiedSearchPortalExportRpc.search("patientFriendPageDoctorList", searchParamMap);
            if (Objects.isNull(searchResult) || Objects.isNull(searchResult.get("doctorInfoList"))) {
                logger.error("FrontFassPatientFriendPageRecommendDoctorListScript->unifiedSearchPortalExportRpc.search没有推荐出医生，pin={}, searchResult={}", pin, JsonUtil.toJSONString(searchResult));
                return result;
            }
            List<Map<String, Object>> doctorInfoList = (List<Map<String, Object>>) searchResult.get("doctorInfoList");
            List<Long> doctorIds = doctorInfoList.stream().map(doctorInfo -> doctorInfo.get("doctorId")).filter(Objects::nonNull).map(Object::toString).map(Long::parseLong).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(doctorIds)) {
                logger.error("FrontFassPatientFriendPageRecommendDoctorListScript->医生id过滤后不存在符合条件的医生id！，pin={}, searchResult={}", pin, JsonUtil.toJSONString(searchResult));
                return result;
            }

            String stringConfig = duccUtil.getStringConfig(DuccResource.DOCTOR_CONFIG, DoctorListConfigConstants.DOCTOR_LIST_IM_RECOMMEND_DOCTOR_LIST, "");
            DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
            doctorListSearchSuppor.setPin(pin);
            doctorListSearchSuppor.setChannel(channel);
            doctorListSearchSuppor.setParamContext(new HashMap<>());
            List<DoctorListItemDTO> doctorListItemDTOList = doctorListService.queryDoctorListFrame(stringConfig, doctorIds, null, doctorListSearchSuppor, null);
            result.put("recommendDoctorList", doctorListItemDTOList);
            // 筛选区域
            result.put("comprehensiveSort", this.buildComprehensiveSortList(sortItem));
            // 疾病方向聚合列表
            result.put("diseaseDomainList",searchResult.get("diseaseDomainList"));
            result.put("bottomButtonText", "若您还有其他问题，也可以<span>按科室找医生></span>");
//            String diseaseDomainName = null;
//            if (Objects.nonNull(binding.getVariable("diseaseDomainName"))) {
//                diseaseDomainName = (String) binding.getVariable("diseaseDomainName");
//            }
//            if (Objects.isNull(diseaseDomainName) && Objects.nonNull(searchResult.get("diseaseDomainList"))) {
//                List<Map<String, Object>> diseaseDomainList = (List<Map<String, Object>>) searchResult.get("diseaseDomainList");
//                if (CollectionUtil.isNotEmpty(diseaseDomainList) && Objects.nonNull(diseaseDomainList.get(0))) {
//                    Map<String, Object> diseaseDomain = diseaseDomainList.get(0);
//                    if (Objects.nonNull(diseaseDomain.get("diseaseDomainName"))) {
//                        diseaseDomainName = diseaseDomain.get("diseaseDomainName").toString();
//                    }
//                }
//            }
            Long departId = diagInfoDTO.getReceptionFirstDepartmentCode();
            Long secondDepartId = diagInfoDTO.getReceptionSecondDepartmentCode();
            if (departId == null || secondDepartId == null){
                departId = diagInfoDTO.getFirstDepartmentCode();
                secondDepartId = diagInfoDTO.getSecondDepartmentCode();
            }

            // result.put("bottomButtonUrl", "https://m.healthjd.com/doctorHospitalList/?querySentence="+(Objects.nonNull(diseaseDomainName) ? diseaseDomainName : ""));
            // https://m.healthjd.com/doctorHospitalList/2?departmentId=5&secondDepartId=7300016
            result.put("bottomButtonUrl", "https://m.healthjd.com/doctorHospitalList/2?saveDoctorListClickHistory=true&departmentId="+departId+"&secondDepartId="+secondDepartId);
            result.put("traceId", searchResult.get("logId"));
            result.put("reportABSet", searchResult.get("reportABSet"));
        } catch (Exception e) {
            logger.error("FrontFassPatientFriendPageRecommendDoctorListScript->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_QUERYDOCTORLIST_KEY, String.format("患友问诊页处理异常, pin=%s, diagId=%s, logId=%s, error=%s", pin, diagId, MDC.get(SystemConstant.RX_LOGID), e));
        }
        logger.info("FrontFassPatientFriendPageRecommendDoctorListScript->result={}", JsonUtil.toJSONString(result));
        return result;
    }

    private List<String> buildDiseaseNameList(String pin, DiagInfoDTO diagInfoDTO) {
        List<String> diseaseList = new ArrayList<>();
        try {
            Boolean findRxInfoSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "judgeSurveyPlanServiceSort_findRxInfo_switch", false);
            if (findRxInfoSwitch) {
                com.jd.pop.nethp.auditrx.export.dto.RxInfoDTO rxInfoDTO = rxCenterPatientExportServiceRpc.getLastRxInfoByDiagId(diagInfoDTO.getPlatformDiagId(), pin);
                if (Objects.nonNull(rxInfoDTO) && StringUtil.isNotBlank(rxInfoDTO.getDisease())) {
                    List<JSONObject> diseaseJsonList = JsonUtil.parseArray(rxInfoDTO.getDisease(), JSONObject.class);
                    for (JSONObject diseaseJson : diseaseJsonList) {
                        if (Objects.isNull(diseaseJson.get("name"))) {
                            continue;
                        }
                        logger.info("FrontFassPatientFriendPageRecommendDoctorListScript->diseaseName={}", diseaseJson.get("name"));
                        diseaseList.add(diseaseJson.get("name").toString());
                    }
                }
            } else {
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
                            logger.info("FrontFassPatientFriendPageRecommendDoctorListScript->buildDiseaseNameList->disease not json",e);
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
            }
            if (CollectionUtil.isEmpty(diseaseList)) {
                List<ElectricMedicalRecordDTO> electricMedicalRecords = electricMedicalRecordServiceRpc.queryEmRecordByDiagId("FrontFassPatientFriendPageRecommendDoctorListScript", diagInfoDTO.getPlatformDiagId());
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
            logger.error("FrontFassPatientFriendPageRecommendDoctorListScript->buildDiseaseNameList->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_QUERYDOCTORLIST_KEY, String.format("患友问诊页查询疾病信息异常, pin=%s, diagId=%s, logId=%s", pin, diagInfoDTO.getPlatformDiagId(), MDC.get(SystemConstant.RX_LOGID)));
        }
        logger.info("FrontFassPatientFriendPageRecommendDoctorListScript->buildDiseaseNameList->diseaseList={}", diseaseList);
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
                List<ElectricMedicalRecordDTO> electricMedicalRecords = electricMedicalRecordServiceRpc.queryEmRecordByDiagId("FrontFassPatientFriendPageRecommendDoctorListScript", diagInfoDTO.getPlatformDiagId());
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
            logger.error("FrontFassPatientFriendPageRecommendDoctorListScript->buildDiseaseListInfo->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_QUERYDOCTORLIST_KEY, String.format("患友问诊页查询疾病信息异常, pin=%s, diagId=%s, logId=%s", pin, diagInfoDTO.getPlatformDiagId(), MDC.get(SystemConstant.RX_LOGID)));
        }
        logger.info("FrontFassPatientFriendPageRecommendDoctorListScript->buildDiseaseListInfo->diseaseStr={}", diseaseStr);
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
            logger.info("FrontFassPatientFriendPageRecommendDoctorListScript,经纬度 格式不对:{},{}",lng,lat);
            return null;
        }
        P2pServiceRequest request=new P2pServiceRequest();
        request.setLongitude(lngConv);
        request.setLatitude(latConv);
        request.setLbsType(LbsTypeEnum.JD_TYPE);
        return lbsServiceRpc.getDivisionByP2p(request);
    }
}
