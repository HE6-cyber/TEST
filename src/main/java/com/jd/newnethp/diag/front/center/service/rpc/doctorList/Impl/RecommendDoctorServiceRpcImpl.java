package com.jd.newnethp.diag.front.center.service.rpc.doctorList.Impl;

import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.health.patient.param.PatientInfoParam;
import com.jd.jdh.algorithm.common.engineering.dto.AlgorithmJsfResult;
import com.jd.jdh.algorithm.engineering.system.center.proxy.dto.ProxyRequestDTO;
import com.jd.jdh.algorithm.engineering.system.center.proxy.export.ProxyServiceExport;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.QueryRecommendDoctorParam;
import com.jd.newnethp.diag.front.center.common.utils.AgeUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.AreaService;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.RecommendDoctorServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.domain.AlgorithmAreaId;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.domain.AlgorithmPatientInfo;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.domain.AlgorithmRecommendDTO;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.domain.AlgorithmTriageDepartInfo;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoExportServiceRpc;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.DoctorInfoDetailDTO;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.content.common.constants.AppConstants;
import com.jdh.user.front.jsf.export.DoctorListExport;
import com.jdh.user.front.jsf.export.dto.ClientInfo;
import com.jdh.user.front.jsf.export.dto.DoctorListResultDTO;
import com.jdh.user.front.jsf.export.dto.GetDoctorListBySearchParamDTO;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Author liliting1
 * @Date 2024/1/29
 * @Description: 查询算法推荐医生列表
 * @Version 1.0
 */
@Service
@Slf4j
public class RecommendDoctorServiceRpcImpl implements RecommendDoctorServiceRpc {

    private static final Logger logger = LoggerFactory.getLogger(RecommendDoctorServiceRpcImpl.class);

    @Resource
    private ProxyServiceExport proxyServiceExport;

    @Autowired
    private AreaService areaService;

    @Resource
    private PatientInfoExportServiceRpc patientInfoExportServiceRpc;

    @Autowired
    private DoctorListExport doctorListExport;


    private ProxyRequestDTO buildRequestDTO(QueryRecommendDoctorParam param) {
        ProxyRequestDTO proxyRequestDTO = new ProxyRequestDTO();
        proxyRequestDTO.setPvId(param.getPvId());
        proxyRequestDTO.setPageSize(param.getPageSize());
        proxyRequestDTO.setDeviceId(param.getDeviceId());
        proxyRequestDTO.setPin(param.getPin());
        if (CollectionUtil.isNotEmpty(param.getDiseaseSet())) {
            Map<String, Object> filterMap = new HashMap();
            Set<Integer> integerSet = param.getDiseaseSet().stream().map(e -> e.getDiseaseDomainId()).collect(Collectors.toSet());
            filterMap.put("diseaseDomainIds", integerSet);
            proxyRequestDTO.setFilterMap(filterMap);
        }
        Map<String, Object> extMap = new HashMap();
        extMap.put("logId", param.getLogId());
        extMap.put("diseaseDesc", param.getDiseaseDesc());
        extMap.put("sortType", param.getSortType());
        PatientInfoParam patientInfoParam = new PatientInfoParam();
        patientInfoParam.setPatientId(param.getPatientId());
        patientInfoParam.setUserPin(param.getPin());
        patientInfoParam.setTenantId(FrontConstant.JD_TENANT_ID);
        PatientInfoDTO patientInfoDTO = patientInfoExportServiceRpc.queryPatientInfo(patientInfoParam);
        if (patientInfoDTO != null) {
            AlgorithmPatientInfo newPatientInfoDTO = new AlgorithmPatientInfo();
            Integer age = AgeUtil.getAge(patientInfoDTO.getBirthday());
            newPatientInfoDTO.setAge(age);
            //主数据的是【1男，2女】
            //算法的是 0男 1女
            Integer sex = patientInfoDTO.getSex() == 1 ? 0 : 1;
            newPatientInfoDTO.setSex(sex);
            newPatientInfoDTO.setPatientId(patientInfoDTO.getPatientId());
            extMap.put("patientInfo", newPatientInfoDTO);
        }
        if (param.getLon() != null && param.getLon() != null) {
            Division division = areaService.getDivison(param.getLon(), param.getLat());
            if (division != null) {
                AlgorithmAreaId areaId = new AlgorithmAreaId();
                areaId.setProvinceId(division.getProvinceId());
                areaId.setCityId(division.getCityId());
                areaId.setCountyId(division.getDistrictId());
                areaId.setTownId(division.getTownId());
                extMap.put("areaIds", areaId);
            }
            HashMap latlon = new HashMap();
            latlon.put("latitude", param.getLat());
            latlon.put("longitude", param.getLon());
            extMap.put("latlon", latlon);
        }

        AlgorithmTriageDepartInfo triageDepartInfo = new AlgorithmTriageDepartInfo();
        triageDepartInfo.setFirstDepartmentId(param.getFirstDepartmentId());
        triageDepartInfo.setSecondDepartmentId(param.getSecondDepartmentId());

        extMap.put("triageDepartInfo", triageDepartInfo);
        extMap.put("diseaseDomainAgg", param.getNeedOption() ? 1 : 0);

        proxyRequestDTO.setExtMap(extMap);
        return proxyRequestDTO;
    }

    @Override
    public AlgorithmRecommendDTO queryRecommendDoctorList(QueryRecommendDoctorParam param) {
        try {
            ProxyRequestDTO proxyRequestDTO = buildRequestDTO(param);
            log.info("RecommendDoctorServiceRpcImpl->queryRecommendDoctorList->rpc-before,sceneCode={},param={}", param.getSceneCode(), JsonUtil.toJSONString(proxyRequestDTO));
            AlgorithmJsfResult proxy = proxyServiceExport.proxy(param.getSceneCode(), proxyRequestDTO);
            log.info("RecommendDoctorServiceRpcImpl->queryRecommendDoctorList->rpc-end,result={}", JsonUtil.toJSONString(proxy));
            if (proxy.isSuccess()) {
                Map<String, Object> data = (Map<String, Object>) proxy.getData();
                AlgorithmRecommendDTO algorithmRecommendDTO = JsonUtil.parseObject(JsonUtil.toJSONString(data), AlgorithmRecommendDTO.class);
                if (algorithmRecommendDTO == null || CollectionUtil.isEmpty(algorithmRecommendDTO.getContent())) {
                    log.error("queryRecommendDoctorList->算法推荐接口未推出医生!!!!");
                    return null;
                }
                algorithmRecommendDTO.setTraceId(proxy.getTraceId());
                return algorithmRecommendDTO;
            }
        } catch (Throwable e) {
            logger.error("RecommendDoctorServiceRpcImpl->queryRecommendDoctorList->rpc异常", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_QUERYDOCTORLIST_KEY, String.format("获取推荐医生列表异常，logid=%s," +
                    " error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }


    @Override
    @JProfiler(jKey = "RecommendDoctorServiceRpcImpl.getDoctorListForAIDoctor", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorListResultDTO getDoctorListForAIDoctor(GetDoctorListBySearchParamDTO param) {
        logger.info("RecommendDoctorServiceRpcImpl-->getDoctorListForAIDoctor param:{}", JsonUtil.toJSONString(param));

        ClientInfo clientInfo = new ClientInfo(FrontConstant.APP_ID, FrontConstant.APP_NAME, IpUtil.getInet4AddressNoException(), null);

        Result<DoctorListResultDTO> jsfResult = doctorListExport.getDoctorListForAIDoctor(param, clientInfo);
        logger.info("RecommendDoctorServiceRpcImpl-->getDoctorListForAIDoctor result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            return jsfResult.getData();
        }
        return null;
    }


}
