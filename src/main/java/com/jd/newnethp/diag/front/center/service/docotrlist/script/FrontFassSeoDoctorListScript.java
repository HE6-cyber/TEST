package com.jd.newnethp.diag.front.center.service.docotrlist.script;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.fastjson.JSON;
import com.jd.health.disease.domian.DiseaseAndRelatedInfoBo;
import com.jd.health.disease.domian.DiseaseDepartDetailBo;
import com.jd.health.disease.domian.PageResult;
import com.jd.health.disease.enums.DiseaseAndRelatedInfoFieldEnum;
import com.jd.health.disease.param.PageQueryDiseaseInfoHotParam;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorLabelConstants;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.GoodAtInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.HospitalInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.disease.DiseaseServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.YellowPageDoctorInfoSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorListClientParam;
import com.jdh.nethp.doctor.base.client.dto.yellow.YellowPageDoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.page.EsSearchPagination;
import com.jdh.nethp.doctor.base.client.param.yellow.YellowPageDoctorListQueryClientParam;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;

import java.util.*;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * 查找seo医生列表
 * @author lijingyi30
 * @date 2023-12-15 19:33
 */
public class FrontFassSeoDoctorListScript extends SingletonScript {
    @Autowired
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;
    @Autowired
    private DoctorListService doctorListService;
    @Autowired
    private YellowPageDoctorInfoSearchRpc yellowPageDoctorInfoSearchRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DiseaseServiceRpc diseaseServiceRpc;
    @Autowired
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;
    @Autowired
    private HospitalBaseInfoService hospitalBaseInfoService;
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassSeoDoctorListScript->run,binding={}",JsonUtil.toJSONString(binding));
        Map resMap = new HashMap();
        try {
            List<Map<String, Object>> doctorInfoList = new ArrayList<>();
            Map<String, Object> param = binding.getVariables();
            Map<String, Object> paramMap = (Map<String, Object>) binding.getVariables().get("extendInfo");
            Map<String, Object> searchParamJson = (Map<String, Object>) paramMap.get("searchParamJson");
            searchParamJson.put("pageSize",param.get("pageSize"));
            searchParamJson.put("pageIndex",param.get("pageIndex"));
            Map<String, Object> searchResult = unifiedSearchPortalExportRpc.search((String) paramMap.get("sceneCode"),searchParamJson);
            if (Objects.isNull(searchResult) || Objects.isNull(searchResult.get("doctorInfoList")) || CollectionUtil.isEmpty((List) searchResult.get("doctorInfoList"))) {
                logger.error("FrontFassSeoDoctorListScript->unifiedSearchPortalExportRpc.search 没有查到数据！param={}",JsonUtil.toJSONString(param));
                this.supplementaryDoctorData(paramMap, searchParamJson, doctorInfoList);
            } else {
                doctorInfoList = (List<Map<String, Object>>) searchResult.get("doctorInfoList");
            }
            if (CollectionUtil.isEmpty(doctorInfoList)) {
                logger.error("FrontFassSeoDoctorListScript->No Data found, binding={}", JsonUtil.toJSONString(binding));
                UmpUtil.getInstance().startAndEnd("FrontFassSeoDoctorListScript_no_data_found_count");
                return resMap;
            }
            logger.info("FrontFassSeoDoctorListScript->doctorInfoList={}", JsonUtil.toJSONString(doctorInfoList));
            List<Long> doctorIdListSettle = doctorInfoList.stream().filter(doctorInfo -> "1".equals(doctorInfo.get("isSettled"))).map(doctorInfo -> doctorInfo.get("doctorId")).filter(Objects::nonNull).map(Object::toString).map(Long::parseLong).collect(Collectors.toList());
            List<Long> doctorIdListUnsettle = doctorInfoList.stream().filter(doctorInfo -> "0".equals(doctorInfo.get("isSettled"))).map(doctorInfo -> doctorInfo.get("doctorId")).filter(Objects::nonNull).map(Object::toString).map(Long::parseLong).collect(Collectors.toList());
            logger.info("FrontFassSeoDoctorListScript->run,doctorIdListSettle={},doctorIdListUnsettle={}",JsonUtil.toJSONString(doctorIdListSettle),JsonUtil.toJSONString(doctorIdListUnsettle));
            Map<Long,String> doctorMap = new HashMap<>();
            for(Map<String, Object> doctorInfo:doctorInfoList){
                doctorMap.put(Long.valueOf((String) doctorInfo.get("doctorId")),(String) doctorInfo.get("isSettled"));
            }
            List<DoctorListItemDTO> doctorListItemDTOS = new LinkedList<>();
            if(CollectionUtil.isNotEmpty(doctorIdListSettle)){
                doctorListItemDTOS = aysnQueryDoctorListFrame(doctorIdListSettle,param,doctorMap,MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)).get();
            }
            List<DoctorListItemDTO> doctorListUnsettledItemDTOS = new LinkedList<>();
            if(CollectionUtil.isNotEmpty(doctorIdListUnsettle)){
                YellowPageDoctorListQueryClientParam yellowPageDoctorListQueryClientParam = new YellowPageDoctorListQueryClientParam();
                yellowPageDoctorListQueryClientParam.setYellowPageDocIdSet((Set<Long>) doctorIdListUnsettle);
                yellowPageDoctorListQueryClientParam.setPageIndex(1);
                yellowPageDoctorListQueryClientParam.setPageSize(doctorIdListUnsettle.size());
                Pagination<YellowPageDoctorInfoClientDTO> result = yellowPageDoctorInfoSearchRpc.queryDoctorInfoFromEsWithPage(yellowPageDoctorListQueryClientParam);
                logger.info("FrontFassSeoDoctorListScript->run,result=FrontFassSeoDoctorListScript->run,result={}",JsonUtil.toJSONString(result));
                if(result != null && CollectionUtil.isNotEmpty(result.getData())){
                    List<YellowPageDoctorInfoClientDTO> yellowPageDoctorInfoClientDTOS = result.getData();
                    for(YellowPageDoctorInfoClientDTO dto:yellowPageDoctorInfoClientDTOS){
                        DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
                        DoctorBaseInfoDTO doctorBaseInfoDTO = new DoctorBaseInfoDTO();
                        doctorBaseInfoDTO.setDoctorId(dto.getYellowPagesDocId());
                        doctorBaseInfoDTO.setDoctorName(dto.getDocName());
                        doctorBaseInfoDTO.setDoctorHeadPic(dto.getDocHeadPic());
                        doctorBaseInfoDTO.setDoctorTitleName(dto.getDocTitleName());
                        doctorBaseInfoDTO.setPersonalProfile(dto.getDocIntro());
                        doctorBaseInfoDTO.setSettled(doctorMap.get(dto.getYellowPagesDocId())=="1" ? true : false);
                        GoodAtInfoDTO goodAtInfoDTO = new GoodAtInfoDTO();
                        goodAtInfoDTO.setDoctorGoodAtDesc("擅长");
                        goodAtInfoDTO.setDoctorGoodAt(dto.getDocGoodAt());
                        doctorListItemDTO.setGoodAtInfo(goodAtInfoDTO);
                        HospitalInfoDTO hospitalInfoDTO = new HospitalInfoDTO();
                        hospitalInfoDTO.setHospitalName(dto.getHospitalName());
                        hospitalInfoDTO.setHospitalId(dto.getHospitalId());
                        hospitalInfoDTO.setSecondDepartId(dto.getDepartId());
                        hospitalInfoDTO.setSecondDepartName(dto.getSecondDepartName());
                        hospitalInfoDTO.setDepartmentId(dto.getDepartId());
                        hospitalInfoDTO.setDepartmentName(dto.getDepartName());
                        hospitalInfoDTO.setHospitalGradeId(dto.getHospitalGrade());
                        hospitalInfoDTO.setHospitalGradeName(dto.getHospitalGradeName());
                        hospitalInfoDTO.setHospitalName(dto.getHospitalName());
                        doctorListItemDTO.setHospitalInfo(hospitalInfoDTO);
                        Map<String, Object> commonLabelConfig = this.parseCommonLabelConfig();
                        Map<Long, Boolean> localLabelYn = new HashMap<>();
                        List<DoctorTagDTO> generalLabel = this.buildGeneralLabel(dto.getHospitalGrade(),dto.getYellowPagesDocId(), commonLabelConfig, localLabelYn);
                        doctorListItemDTO.getDoctorLabel().setGeneralLabel(generalLabel);
                        doctorListItemDTO.setDoctorInfo(doctorBaseInfoDTO);
                        doctorListUnsettledItemDTOS.add(doctorListItemDTO);
                    }
                }
            }
            doctorListItemDTOS.addAll(doctorListUnsettledItemDTOS);
            resMap.put("doctorListItemDTOS",doctorListItemDTOS);
            return resMap;
        }catch (Exception e){
            logger.error("FrontFassSeoDoctorListScript->run,error",e);
        }
        return resMap;
    }

    /**
     * 如果搜索没有查出医生则使用疾病名称查询科室id去查询医生补全医生列表
     * @param searchParamJson 入参
     * @param doctorInfoList 返回医生id信息
     */
    private void supplementaryDoctorData(Map<String, Object> paramMap, Map<String, Object> searchParamJson, List<Map<String, Object>> doctorInfoList) {
        try {
            if (Objects.nonNull(searchParamJson.get("querySentence")) && (Objects.nonNull(searchParamJson.get("hospitalId")) || Objects.nonNull(searchParamJson.get("provinceId")))) {
                UmpUtil.getInstance().startAndEnd("SEO_hospital_and_area_disease_supplementary_doctor_list_count");
                PageQueryDiseaseInfoHotParam pageQueryDiseaseInfoHotParam = new PageQueryDiseaseInfoHotParam();
                pageQueryDiseaseInfoHotParam.setPageNo(1);
                pageQueryDiseaseInfoHotParam.setPageSize(1);
                pageQueryDiseaseInfoHotParam.setDiseaseAndRelatedInfoFields(Sets.newHashSet(DiseaseAndRelatedInfoFieldEnum.values()));
                pageQueryDiseaseInfoHotParam.setAccurateDiseaseName(searchParamJson.get("querySentence").toString());
                PageResult<DiseaseAndRelatedInfoBo> diseaseAndRelatedInfo = diseaseServiceRpc.pageQueryDiseaseInfoByParamHot("FrontFassSeoDoctorListScript", pageQueryDiseaseInfoHotParam);
                if (Objects.nonNull(diseaseAndRelatedInfo) && Objects.nonNull(diseaseAndRelatedInfo.getData()) && CollectionUtil.isNotEmpty(diseaseAndRelatedInfo.getData())) {
                    DiseaseAndRelatedInfoBo data = diseaseAndRelatedInfo.getData().get(0);
                    if (Objects.nonNull(data) && CollectionUtil.isNotEmpty(data.getDiseaseDepartDetailBoList())) {
                        Optional<DiseaseDepartDetailBo> firstDepartment = data.getDiseaseDepartDetailBoList().stream().filter(d -> d.getDepartLevel() == 1).findFirst();
                        Optional<DiseaseDepartDetailBo> secondDepartment = data.getDiseaseDepartDetailBoList().stream().filter(d -> d.getDepartLevel() == 2).findFirst();
                        DoctorListClientParam doctorListClientParam = new DoctorListClientParam();
                        doctorListClientParam.setPageIndex(1);
                        doctorListClientParam.setPageSize(10);
                        doctorListClientParam.setTenantId("JD8888");
                        if (Objects.nonNull(searchParamJson.get("hospitalId"))) {
                            doctorListClientParam.setHospitalIdSet(Sets.newHashSet(Long.parseLong(searchParamJson.get("hospitalId").toString())));
                        }
                        if (Objects.nonNull(searchParamJson.get("provinceId"))) {
                            doctorListClientParam.setProvinceId(Integer.parseInt(searchParamJson.get("provinceId").toString()));
                        }
                        if (secondDepartment.isPresent() && Objects.nonNull(secondDepartment.get().getDepartmentId())) {
                            doctorListClientParam.setSecondDepartmentId(Math.toIntExact(secondDepartment.get().getDepartmentId()));
                        }else if (firstDepartment.isPresent() && Objects.nonNull(firstDepartment.get().getDepartmentId())) {
                            doctorListClientParam.setDepartmentId(Math.toIntExact(firstDepartment.get().getDepartmentId()));
                        }
                        EsSearchPagination<DoctorInfoClientDTO> doctorInfoClientDTOEsSearchPagination = doctorInfoForSearchExportServiceRpc.queryDoctorInfoListBySearchAfter(doctorListClientParam);
                        if (Objects.nonNull(doctorInfoClientDTOEsSearchPagination) && CollectionUtil.isNotEmpty(doctorInfoClientDTOEsSearchPagination.getData())) {
                            for (DoctorInfoClientDTO d : doctorInfoClientDTOEsSearchPagination.getData()) {
                                Map<String, Object> doctorInfo = new HashMap<>();
                                doctorInfo.put("isSettled", "1");
                                doctorInfo.put("doctorId", d.getDocId());
                                doctorInfoList.add(doctorInfo);
                            }
                        } else {
                            // 如果查不到则使用疾病查出的科室id再查一遍
                            doctorListClientParam.setHospitalIdSet(null);
                            EsSearchPagination<DoctorInfoClientDTO> dtoEsSearchPagination = doctorInfoForSearchExportServiceRpc.queryDoctorInfoListBySearchAfter(doctorListClientParam);
                            if (Objects.nonNull(dtoEsSearchPagination) && CollectionUtil.isNotEmpty(dtoEsSearchPagination.getData())) {
                                for (DoctorInfoClientDTO d : dtoEsSearchPagination.getData()) {
                                    Map<String, Object> doctorInfo = new HashMap<>();
                                    doctorInfo.put("isSettled", "1");
                                    doctorInfo.put("doctorId", d.getDocId());
                                    doctorInfoList.add(doctorInfo);
                                }
                            } else {
                                logger.error("FrontFassSeoDoctorListScript->使用疾病查出的科室id再查一遍 没有查到数据！doctorInfoClientDTOEsSearchPagination={}", JsonUtil.toJSONString(doctorInfoClientDTOEsSearchPagination));
                            }
                        }
                    } else {
                        logger.error("FrontFassSeoDoctorListScript->diseaseAndRelatedInfo.getData().get(0)为空！data={}", JsonUtil.toJSONString(data));
                    }
                } else {
                    logger.error("FrontFassSeoDoctorListScript->diseaseServiceRpc.pageQueryDiseaseInfoByParamHot 没有查到数据！diseaseAndRelatedInfo={}", JsonUtil.toJSONString(diseaseAndRelatedInfo));
                }
            } else if (Objects.nonNull(searchParamJson.get("hospitalId")) && Objects.nonNull(searchParamJson.get("secondDepartmentId"))) {
                searchParamJson.put("hospitalId" , null);
                Map<String, Object> searchResult = unifiedSearchPortalExportRpc.search((String) paramMap.get("sceneCode"),searchParamJson);
                if (Objects.nonNull(searchResult) && Objects.nonNull(searchResult.get("doctorInfoList"))) {
                    doctorInfoList.addAll((List<Map<String, Object>>) searchResult.get("doctorInfoList"));
                }
                logger.info("FrontFassSeoDoctorListScript->m端医院科室页补充医生规则，去掉医院id查询信息 doctorInfoList={}", JsonUtil.toJSONString(doctorInfoList));
            } else {
                // 搜索接口无结果，但是入参不满足补全医生列表条件
                logger.error("FrontFassSeoDoctorListScript->No Data found and param is missing, searchParamJson={}", JsonUtil.toJSONString(searchParamJson));
                UmpUtil.getInstance().startAndEnd("FrontFassSeoDoctorListScript_no_data_found_and_param_missing_count");
            }
        } catch (Exception e) {
            logger.error("FrontFassSeoDoctorListScript->supplementaryDoctorData error=", e);
        }
    }

    private List<DoctorTagDTO> buildGeneralLabel(Integer hospitalGradeId,Long doctorId, Map<String, Object> commonLabelConfig, Map<Long, Boolean> localLabelYn) {
        List<DoctorTagDTO> generalLabel = new LinkedList<>();
        // 三甲标签
        if(Objects.nonNull(hospitalGradeId) && hospitalGradeId == 3 && Objects.nonNull(commonLabelConfig.get(DoctorLabelConstants.TOP_THREE_HOSPITALS))){
            generalLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorLabelConstants.TOP_THREE_HOSPITALS).toString(), DoctorTagDTO.class));
        }
        return generalLabel;
    }

    /**
     * 解析普通标签配置
     *
     * @return 普通标签
     */
    private Map<String, Object> parseCommonLabelConfig() {
        Map<String, Object> commonLabelConfig = Maps.newHashMapWithExpectedSize(16);
        try {
            String commonLabelConfigString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorLabelConstants.COMMON_LABEL_CONFIG);
            if (StringUtil.isEmpty(commonLabelConfigString)) {
                return commonLabelConfig;
            }
            commonLabelConfig = JSON.parseObject(commonLabelConfigString, Map.class);
            logger.info("doctor_list_frame_doctorLabel->parseCommonLabelConfig->commonLabelConfig={}", JsonUtil.toJSONString(commonLabelConfig));
            return commonLabelConfig;
        } catch (Exception e) {
            logger.error("doctor_list_frame_doctorLabel->parseCommonLabelConfig->error=", e);
        }
        return commonLabelConfig;
    }

    @Async("threadPoolTaskExecutor")
    Future<List<DoctorListItemDTO>> aysnQueryDoctorListFrame(List<Long> doctorIdListSettle, Map<String, Object> param, Map<Long, String> doctorMap, String logId, String traceId) {
        try{
            String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "DOCTOR_LIST_seo_search_doctor_list", "");
            DoctorListSearchSupportDTO support = new DoctorListSearchSupportDTO();
            support.setPin((String) param.get("pin"));
            support.setChannel((Integer) param.get("channel"));
            support.setParamContext(new HashMap<>());
            List<DoctorListItemDTO> doctorListItemDTOS = doctorListService.queryDoctorListFrame(config,doctorIdListSettle,null,support,null);
            for (DoctorListItemDTO doctorListItemDTO:doctorListItemDTOS){
                DoctorBaseInfoDTO doctorInfo = doctorListItemDTO.getDoctorInfo();
                doctorInfo.setSettled(doctorMap.get(doctorListItemDTO.getDoctorId())=="1" ? true : false);
            }
            LogSDKUtil.setTraceId(logId, traceId);
            return new AsyncResult<>(doctorListItemDTOS);
        }catch (Exception e){
            logger.error("FrontFassSeoDoctorListScript#queryDoctorListFrame -> 执行异常", e);
            return new AsyncResult<>(null);
        }finally {
            LogSDKUtil.setTraceIdNull();
        }
    }

}
