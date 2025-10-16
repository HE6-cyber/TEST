package com.jd.newnethp.diag.front.center.service.vega.script.seo;

import com.google.common.collect.Maps;
import com.jd.fastjson.JSON;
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
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.GoodAtInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.HospitalInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.YellowPageDoctorInfoSearchRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.yellow.YellowPageDoctorInfoClientDTO;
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
 * seo静态化医生列表信息查询接口
 * @author pengdeman
 */
public class FrontFassSeoDoctorListForSeoStaticScript extends SingletonScript {
    @Autowired
    private DoctorListService doctorListService;
    @Autowired
    private YellowPageDoctorInfoSearchRpc yellowPageDoctorInfoSearchRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassSeoDoctorListForSeoStaticScript->run,binding={}",JsonUtil.toJSONString(binding));
        Map resMap = new HashMap();
        try {
            Map<String, Object> param = binding.getVariables();
            // [{"doctorId":8772112,"isSettled":"1"},{"doctorId":7893904,"isSettled":"0"}]
            List<Map<String, Object>> doctorInfoList = (List<Map<String, Object>>) param.get("doctorInfoList");
            List<Long> doctorIdListSettle = doctorInfoList.stream()
                    .filter(doctorInfo -> ("1".equals(doctorInfo.get("isSettled")) && Objects.nonNull(doctorInfo.get("doctorId"))))
                    .map(doctorInfo -> Long.parseLong(doctorInfo.get("doctorId").toString())).collect(Collectors.toList());
            List<Long> doctorIdListUnsettle = doctorInfoList.stream()
                    .filter(doctorInfo -> ("0".equals(doctorInfo.get("isSettled")) && Objects.nonNull(doctorInfo.get("doctorId"))))
                    .map(doctorInfo -> Long.parseLong(doctorInfo.get("doctorId").toString())).collect(Collectors.toList());
            logger.info("FrontFassSeoDoctorListForSeoStaticScript->run, doctorIdListSettle={}, doctorIdListUnsettle={}",JsonUtil.toJSONString(doctorIdListSettle),JsonUtil.toJSONString(doctorIdListUnsettle));
            Map<Long,String> doctorMap = new HashMap<>();
            doctorInfoList.forEach(info -> doctorMap.put(Long.valueOf((String)info.get("doctorId")), (String)info.get("isSettled")));
            List<DoctorListItemDTO> doctorListItems = new LinkedList<>();
            if(CollectionUtil.isNotEmpty(doctorIdListSettle)){
                doctorListItems = aysnQueryDoctorListFrame(doctorIdListSettle,param,doctorMap,MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)).get();
            }
            List<DoctorListItemDTO> doctorListUnsettledItems = new LinkedList<>();
            if(CollectionUtil.isNotEmpty(doctorIdListUnsettle)){
                YellowPageDoctorListQueryClientParam yellowPageDoctorListQueryClientParam = new YellowPageDoctorListQueryClientParam();
                yellowPageDoctorListQueryClientParam.setYellowPageDocIdSet((Set<Long>) doctorIdListUnsettle);
                yellowPageDoctorListQueryClientParam.setPageIndex(1);
                yellowPageDoctorListQueryClientParam.setPageSize(doctorIdListUnsettle.size());
                Pagination<YellowPageDoctorInfoClientDTO> result = yellowPageDoctorInfoSearchRpc.queryDoctorInfoFromEsWithPage(yellowPageDoctorListQueryClientParam);
                logger.info("FrontFassSeoDoctorListForSeoStaticScript->run, result={}",JsonUtil.toJSONString(result));
                if(result != null && CollectionUtil.isNotEmpty(result.getData())){
                    List<YellowPageDoctorInfoClientDTO> yellowPageDoctorInfos = result.getData();
                    for(YellowPageDoctorInfoClientDTO dto : yellowPageDoctorInfos){
                        DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
                        doctorListItemDTO.setDoctorId(dto.getYellowPagesDocId());
                        DoctorBaseInfoDTO doctorBaseInfoDTO = new DoctorBaseInfoDTO();
                        doctorBaseInfoDTO.setDoctorId(dto.getYellowPagesDocId());
                        doctorBaseInfoDTO.setDoctorName(dto.getDocName());
                        doctorBaseInfoDTO.setDoctorHeadPic(dto.getDocHeadPic());
                        doctorBaseInfoDTO.setDoctorTitleName(dto.getDocTitleName());
                        doctorBaseInfoDTO.setPersonalProfile(dto.getDocIntro());
                        doctorBaseInfoDTO.setSettled("1".equals(doctorMap.get(dto.getYellowPagesDocId())));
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
                        List<DoctorTagDTO> generalLabel = this.buildGeneralLabel(dto.getHospitalGrade(), commonLabelConfig);
                        doctorListItemDTO.getDoctorLabel().setGeneralLabel(generalLabel);
                        doctorListItemDTO.setDoctorInfo(doctorBaseInfoDTO);
                        doctorListUnsettledItems.add(doctorListItemDTO);
                    }
                }
            }
            doctorListItems.addAll(doctorListUnsettledItems);
            resMap.put("doctorListItems",doctorListItems);
            return resMap;
        }catch (Exception e){
            logger.error("FrontFassSeoDoctorListScript->run,error",e);
        }
        return resMap;
    }
    private List<DoctorTagDTO> buildGeneralLabel(Integer hospitalGradeId, Map<String, Object> commonLabelConfig) {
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
            return JSON.parseObject(commonLabelConfigString, Map.class);
        } catch (Exception e) {
            logger.error("FrontFassSeoDoctorListForSeoStaticScript->parseCommonLabelConfig->error=", e);
        }
        return commonLabelConfig;
    }

    @Async("threadPoolTaskExecutor")
    Future<List<DoctorListItemDTO>> aysnQueryDoctorListFrame(List<Long> doctorIdListSettle, Map<String, Object> param, Map<Long, String> doctorMap, String logId, String traceId) {
        try{
            String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "DOCTOR_LIST_seo_search_doctor_list", "");
            DoctorListSearchSupportDTO support = new DoctorListSearchSupportDTO();
            support.setPin((String) param.get("pin"));
            support.setChannel(Objects.isNull(param.get("channel")) ? 2 : Integer.parseInt(param.get("channel").toString()));
            support.setParamContext(new HashMap<>());
            List<DoctorListItemDTO> doctorListItemDTOS = doctorListService.queryDoctorListFrame(config,doctorIdListSettle,null,support,null);
            if (CollectionUtil.isEmpty(doctorListItemDTOS)) {
                support.getParamContext().put("tenantType", "JD1000");
                doctorListItemDTOS = doctorListService.queryDoctorListFrame(config,doctorIdListSettle,null,support,null);
            }
            for (DoctorListItemDTO doctorListItemDTO:doctorListItemDTOS){
                DoctorBaseInfoDTO doctorInfo = doctorListItemDTO.getDoctorInfo();
                doctorInfo.setSettled("1".equals(doctorMap.get(doctorListItemDTO.getDoctorId())));
            }
            LogSDKUtil.setTraceId(logId, traceId);
            return new AsyncResult<>(doctorListItemDTOS);
        }catch (Exception e){
            logger.error("FrontFassSeoDoctorListForSeoStaticScript#queryDoctorListFrame -> 执行异常", e);
            return new AsyncResult<>(null);
        }finally {
            LogSDKUtil.setTraceIdNull();
        }
    }

}
