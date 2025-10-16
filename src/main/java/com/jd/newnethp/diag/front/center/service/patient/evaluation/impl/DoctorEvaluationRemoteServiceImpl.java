package com.jd.newnethp.diag.front.center.service.patient.evaluation.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.jd.med.service.data.center.c.export.disease.dto.DiseaseTagStatsDTO;
import com.jd.med.service.data.center.c.export.disease.dto.DoctorDiseaseTagStatsDTO;
import com.jd.med.service.data.center.c.export.disease.export.DoctorDiseaseTagStatsExport;
import com.jd.med.service.data.center.c.export.disease.param.DoctorDiseaseTagStatsParam;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.evaluate.export.audit.DoctorEvaluationExportService;
import com.jd.medicine.basedata.evaluate.gw.export.dto.DoctorEvaluaionBODTO;
import com.jd.medicine.basedata.evaluate.gw.export.dto.DoctorEvaluationQueryDTO;
import com.jd.medicine.basedata.evaluate.gw.export.service.GwDoctorEvaluationReadExportService;
import com.jd.medicine.basedata.evaluate.gw.export.service.GwDoctorEvaluationWithTenantExportService;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.CommonBeanUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorEvaluationDTO;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.evaluate.client.dto.*;
import com.jdh.nethp.evaluate.client.service.NethpEvaluationCommonExport;
import com.jdh.nethp.evaluate.client.service.NethpEvaluationReadExportClient;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Class DoctorEvaluationRemoteServiceImpl
 *
 * @author jinxin25
 * @date 2019-12-11
 */
@Service
public class DoctorEvaluationRemoteServiceImpl implements DoctorEvaluationRemoteService {

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(DoctorEvaluationRemoteServiceImpl.class);

    /**
     * gwDoctorEvaluationWithTenantExportService
     */
    @Resource
    private GwDoctorEvaluationWithTenantExportService gwDoctorEvaluationWithTenantExportService;

    /**
     * 医生评价服务
     */
    @Autowired
    private DoctorEvaluationExportService doctorEvaluationExportService;
    /**
     * 评价列表查询接口
     */
    @Resource
    private GwDoctorEvaluationReadExportService gwDoctorEvaluationReadExportService;

    /**
     * 医生评价
     */
    @Resource
    private NethpEvaluationReadExportClient nethpEvaluationReadExportClient;

    @Resource
    private NethpEvaluationCommonExport nethpEvaluationCommonExport;

    @Autowired
    private DoctorDiseaseTagStatsExport doctorDiseaseTagStatsExport;

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 调用评价服务appToken
     */
    @Value("${com.jdh.nethp.evaluate.client.service.nethpEvaluationReadExportClient.token}")
    private String evaluationAppToken;

    /**
     * Method getEvaluation
     *
     * @param queryDTO of type DoctorEvaluationQueryDTO
     * @return DoctorEvaluaionBODTO
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorEvaluationRemoteServiceImpl.getEvaluation", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorEvaluaionBODTO getEvaluation(DoctorEvaluationQueryDTO queryDTO) {

        logger.info("DoctorEvaluationRemoteServiceImpl->getEvaluation,queryDTO:{}", queryDTO);
        try {
            JsfResult<DoctorEvaluaionBODTO> evaluation = gwDoctorEvaluationWithTenantExportService.getEvaluation(queryDTO);
            logger.info("DoctorEvaluationRemoteServiceImpl->getEvaluation,rpc result:{}", JsonUtil.toJSONString(evaluation));
            if(evaluation != null && BusinessErrorCode.SUCCESS.getCode().equals(evaluation.getCode())) {
                return evaluation.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorEvaluationRemoteServiceImpl->getEvaluation,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "com.jd.medicine.basedata.evaluate.gw.export.service.GwDoctorEvaluationWithTenantExportService.getEvaluation error");
    }

    /**
     * Method getEvaluationLimit
     *
     * @param tenantIds of type List<String>
     * @param doctorId of type Long
     * @param limitCount of type int
     * @return DoctorEvaluaionBODTO
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorEvaluationRemoteServiceImpl.getEvaluationLimit", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorEvaluaionBODTO getEvaluationLimit(List<String> tenantIds, Long doctorId, int limitCount) {
        logger.info("DoctorEvaluationRemoteServiceImpl->getEvaluationLimit,tenantIds:{},doctorId:{},limitCount:{}", tenantIds, doctorId, limitCount);
        try {
            JsfResult<DoctorEvaluaionBODTO> evaluation = gwDoctorEvaluationWithTenantExportService.getEvaluationLimit(tenantIds, doctorId, limitCount);
            logger.info("DoctorEvaluationRemoteServiceImpl->getEvaluationLimit,rpc result:{}", JsonUtil.toJSONString(evaluation));
            if(evaluation != null && BusinessErrorCode.SUCCESS.getCode().equals(evaluation.getCode())) {
                return evaluation.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorEvaluationRemoteServiceImpl->getEvaluationLimit,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "com.jd.medicine.basedata.evaluate.gw.export.service.GwDoctorEvaluationWithTenantExportService.getEvaluationLimit error");
    }

    /**
     * Method getEvaluationDoctorOwn
     *
     * @param tenantIds of type List<String>
     * @param doctorId of type Long
     * @param pageNo of type int
     * @param pageSize of type int
     * @return DoctorEvaluaionBODTO
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorEvaluationRemoteServiceImpl.getEvaluationDoctorOwn", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorEvaluaionBODTO getEvaluationDoctorOwn(List<String> tenantIds, Long doctorId, int pageNo, int pageSize) {
        logger.info("DoctorEvaluationRemoteServiceImpl->getEvaluationDoctorOwn,tenantIds:{},doctorId:{},pageNo:{},pageSize:{}", tenantIds, doctorId, pageNo, pageSize);
        try {
            JsfResult<DoctorEvaluaionBODTO> evaluation = gwDoctorEvaluationWithTenantExportService.getEvaluationDoctorOwn(tenantIds, doctorId, pageNo, pageSize);
            logger.info("DoctorEvaluationRemoteServiceImpl->getEvaluationDoctorOwn,rpc result:{}", JsonUtil.toJSONString(evaluation));
            if(evaluation != null && BusinessErrorCode.SUCCESS.getCode().equals(evaluation.getCode())) {
                return evaluation.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorEvaluationRemoteServiceImpl->getEvaluationDoctorOwn,cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "com.jd.medicine.basedata.evaluate.gw.export.service.GwDoctorEvaluationWithTenantExportService.getEvaluationDoctorOwn error");
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorEvaluationRemoteServiceImpl.getEvaluationLimitByDoctorId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorEvaluaionBODTO getEvaluationLimit(Long doctorId, int pageSize) {
        logger.info("DoctorEvaluationRemoteServiceImpl->getEvaluationLimit.before,doctorId:{},pageSize={}", doctorId, pageSize);
        try {
            JsfResult<DoctorEvaluaionBODTO> result = gwDoctorEvaluationReadExportService.getEvaluationLimit(doctorId, pageSize);
            logger.info("DoctorEvaluationRemoteServiceImpl->getEvaluationLimit.after,doctorId={},pageSize={},result:{}", doctorId, pageSize, JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorEvaluationRemoteServiceImpl->getEvaluationLimit, cause error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "com.jd.medicine.basedata.evaluate.gw.export.service.GwDoctorEvaluationReadExportService.getEvaluationLimit error");
    }

    /**
     * 根据医生ID批量查询好评率
     *
     * @param doctorIdList
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorEvaluationRemoteServiceImpl.getPositiveByDoctorIds", mState = {JProEnum.TP, JProEnum.FunctionError})
    public HashMap<Long, Double> getPositiveByDoctorIds(List<Long> doctorIdList) {
        try {
            logger.info("DoctorEvaluationRemoteServiceImpl->getPositiveByDoctorIds,param doctorIdList={}", JsonUtil.toJSONString(doctorIdList));
            JsfResult<HashMap<Long, Double>> result = doctorEvaluationExportService.getPositiveByDoctorIds(doctorIdList);
            logger.info("DoctorEvaluationRemoteServiceImpl->getPositiveByDoctorIds,param result={}", JsonUtil.toJSONString(result));
            if(result != null  && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorEvaluationRemoteServiceImpl->getPositiveByDoctorIds,param,error", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorEvaluationRemoteServiceImpl.queryDoctorDiseaseLabel", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorDiseaseLabelClientDTO> queryDoctorDiseaseLabel(List<DoctorDiseaseLabelParam> doctorDiseaseLabelParams) {
        try {
            Boolean diseaseLabelSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.DISEASE_LABEL_RPC_SWITCH);
            if(Objects.equals(diseaseLabelSwitch,Boolean.TRUE)){
                if(CollectionUtil.isEmpty(doctorDiseaseLabelParams)){
                    return null;
                }
                DoctorDiseaseTagStatsParam tagStatsParam = new DoctorDiseaseTagStatsParam();
                tagStatsParam.setDoctorIds(doctorDiseaseLabelParams.stream().map(DoctorDiseaseLabelParam::getDoctorId).collect(Collectors.toList()));
                List<DoctorDiseaseTagStatsDTO> doctorDiseaseTagStatsDTOS = queryDoctorDiseaseTagStats(tagStatsParam);
                return transformDoctorDiseaseLabelList(doctorDiseaseLabelParams,doctorDiseaseTagStatsDTOS);
            }else{
                logger.info("DoctorEvaluationRemoteServiceImpl->queryDoctorDiseaseLabel,param doctorDiseaseLabelParams={}", JsonUtil.toJSONString(doctorDiseaseLabelParams));
                JsfResult<List<DoctorDiseaseLabelClientDTO>> result = nethpEvaluationReadExportClient.queryDoctorDiseaseLabel(doctorDiseaseLabelParams, ClientUtil.buildNhpClientInfo(null));
                logger.info("DoctorEvaluationRemoteServiceImpl->queryDoctorDiseaseLabel, result={}", JsonUtil.toJSONString(result));
                if(result != null  && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
                    return result.getData();
                }
            }
        } catch (Throwable e) {
            logger.error("DoctorEvaluationRemoteServiceImpl->queryDoctorDiseaseLabel,param,error", e);
        }
        return null;
    }



    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorEvaluationRemoteServiceImpl.getDoctorEvaluationByOrderIds", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorEvaluationDTO> getDoctorEvaluationByOrderIds(EvaluationDiagClientParam param) {
        try {
            JsfResult<List<DoctorEvaluationClientDTO>> jsfResult = nethpEvaluationReadExportClient.getEvaluationByOrderIds(param, ClientUtil.buildClientInfo(evaluationAppToken));
            logger.info("DoctorEvaluationRemoteServiceImpl->getDoctorEvaluationByOrderIds jsf-> result={}", JsonUtil.toJSONString(jsfResult));
            if (Objects.nonNull(jsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                List<DoctorEvaluationClientDTO> doctorEvaluationClientDTOS = jsfResult.getData();
                List<DoctorEvaluationDTO> doctorEvaluationList = CommonBeanUtil.copyListProperties(DoctorEvaluationDTO.class, doctorEvaluationClientDTOS);
                return doctorEvaluationList;
            }
        } catch (Throwable e) {
            logger.error("DoctorEvaluationRemoteServiceImpl->getDoctorEvaluationByOrderIds,error", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorEvaluationRemoteServiceImpl.getLast30GoodEvaluation", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SimpleEvaluationDTO> getLast30GoodEvaluation(String userPin,String tenantId) {
        logger.info("DoctorEvaluationRemoteServiceImpl->getLast30GoodEvaluation userPin={},tenantId={}", userPin,tenantId);
        try {
            GoodEvaluationParam goodEvaluationParam = new GoodEvaluationParam();
            goodEvaluationParam.setTenantId(tenantId);
            logger.info("DoctorEvaluationRemoteServiceImpl->getLast30GoodEvaluation goodEvaluationParam={},userPin={}", JsonUtil.toJSONString(goodEvaluationParam),userPin);
            JsfResult<List<SimpleEvaluationDTO>> jsfResult = nethpEvaluationReadExportClient.getLast30GoodEvaluation(goodEvaluationParam, ClientUtil.buildClientInfo(evaluationAppToken));
            logger.info("DoctorEvaluationRemoteServiceImpl->getLast30GoodEvaluation result={},userPin={}", JsonUtil.toJSONString(jsfResult),userPin);
            if (Objects.nonNull(jsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorEvaluationRemoteServiceImpl->getLast30GoodEvaluation,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorEvaluationRemoteServiceImpl.queryDoctorDiseaseLabelMap", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<Long, DoctorDiseaseLabelClientDTO> queryDoctorDiseaseLabelMap(List<DoctorDiseaseLabelParam> doctorDiseaseLabelParams) {
        try {
            Boolean diseaseLabelSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.DISEASE_LABEL_RPC_SWITCH);
            if(Objects.equals(diseaseLabelSwitch,Boolean.TRUE)){
                if(CollectionUtil.isEmpty(doctorDiseaseLabelParams)){
                    return null;
                }
                DoctorDiseaseTagStatsParam tagStatsParam = new DoctorDiseaseTagStatsParam();
                tagStatsParam.setDoctorIds(doctorDiseaseLabelParams.stream().map(DoctorDiseaseLabelParam::getDoctorId).collect(Collectors.toList()));
                List<DoctorDiseaseTagStatsDTO> doctorDiseaseTagStatsDTOS = queryDoctorDiseaseTagStats(tagStatsParam);
                List<DoctorDiseaseLabelClientDTO> diseaseLabelClientDTOS = transformDoctorDiseaseLabelList(doctorDiseaseLabelParams, doctorDiseaseTagStatsDTOS);
                if(CollectionUtil.isNotEmpty(diseaseLabelClientDTOS)){
                    return diseaseLabelClientDTOS.stream().collect(Collectors.toMap(DoctorDiseaseLabelClientDTO::getDoctorId, Function.identity(), (key1, key2) -> key2));
                }
            }else{
                logger.info("DoctorEvaluationRemoteServiceImpl->queryDoctorDiseaseLabelMap,param doctorDiseaseLabelParams={}", JsonUtil.toJSONString(doctorDiseaseLabelParams));
                if(CollectionUtil.isEmpty(doctorDiseaseLabelParams)){
                    return new HashMap<>(0);
                }
                JsfResult<List<DoctorDiseaseLabelClientDTO>> result = nethpEvaluationReadExportClient.queryDoctorDiseaseLabel(doctorDiseaseLabelParams, ClientUtil.buildNhpClientInfo(null));
                logger.info("DoctorEvaluationRemoteServiceImpl->queryDoctorDiseaseLabelMap,param result={}", JsonUtil.toJSONString(result));
                if(result != null  && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && CollectionUtil.isNotEmpty(result.getData())){
                    return result.getData().stream().collect(Collectors.toMap(DoctorDiseaseLabelClientDTO::getDoctorId, Function.identity(), (key1, key2) -> key2));
                }
            }

        } catch (Throwable e) {
            logger.error("DoctorEvaluationRemoteServiceImpl->queryDoctorDiseaseLabel,param,error", e);
        }
        return new HashMap<>(0);
    }

    /**
     * @param param
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center..DoctorEvaluationRemoteServiceImpl.getLast3MonthGoodEvaluation", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<GoodEvaluationDoctorDTO> getLast3MonthGoodEvaluation(GoodEvaluationParam param) {
        logger.info("DoctorEvaluationRemoteServiceImpl.getLast3MonthGoodEvaluation param={}", JSON.toJSONString(param));
        try {
            JsfResult<List<GoodEvaluationDoctorDTO>> jsfResult = nethpEvaluationReadExportClient.getLast3MonthGoodEvaluation(param, ClientUtil.buildClientInfo(evaluationAppToken));
            logger.info("DoctorEvaluationRemoteServiceImpl->getLast30GoodEvaluation result={}", JsonUtil.toJSONString(jsfResult));
            if (Objects.nonNull(jsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorEvaluationRemoteServiceImpl->getLast3MonthGoodEvaluation,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.rpc.nethpEvaluationReadExportClient.getEvaluation", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorEvaluaionBOClientDTO getEvaluation(DoctorEvaluationClientParam param) {
        logger.info("DoctorEvaluationRemoteServiceImpl.getEvaluation param={}", JSON.toJSONString(param));
        try {
            JsfResult<DoctorEvaluaionBOClientDTO> jsfResult = nethpEvaluationReadExportClient.getEvaluation(param, ClientUtil.buildClientInfo(evaluationAppToken));
            logger.info("DoctorEvaluationRemoteServiceImpl.getEvaluation result={}", JsonUtil.toJSONString(jsfResult));
            if (Objects.nonNull(jsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorEvaluationRemoteServiceImpl.getEvaluation,error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.rpc.queryShowPennantEvaluateData.getEvaluation", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PennantEvaluationDTO queryShowPennantEvaluateData(PennantEvaluateQueryParam param) {
        logger.info("DoctorEvaluationRemoteServiceImpl.queryShowPennantEvaluateData param={}", JSON.toJSONString(param));
        try {
            JsfResult<PennantEvaluationDTO> jsfResult = nethpEvaluationReadExportClient.queryShowPennantEvaluateData(param, ClientUtil.buildClientInfo(evaluationAppToken));
            logger.info("DoctorEvaluationRemoteServiceImpl.queryShowPennantEvaluateData result={}", JsonUtil.toJSONString(jsfResult));
            if (Objects.nonNull(jsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorEvaluationRemoteServiceImpl.queryShowPennantEvaluateData,error", e);
        }
        return null;
    }

    /**
     * 根据患者pid查询线下评价
     * @param param
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.rpc.queryShowPennantEvaluateData.queryEvaluationByPatientInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorEvaluationClientDTO queryEvaluationByPatientInfo(EvaluationPatientClientParam param) {
        logger.info("DoctorEvaluationRemoteServiceImpl.queryEvaluationByPatientInfo param={}", JSON.toJSONString(param));
        try {
            JsfResult<DoctorEvaluationClientDTO> doctorEvaluationClientDTOJsfResult = nethpEvaluationReadExportClient.queryEvaluationByPatient(param, ClientUtil.buildClientInfo(evaluationAppToken));
            logger.info("DoctorEvaluationRemoteServiceImpl.queryEvaluationByPatientInfo result={}", JsonUtil.toJSONString(doctorEvaluationClientDTOJsfResult));
            if (Objects.nonNull(doctorEvaluationClientDTOJsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(doctorEvaluationClientDTOJsfResult.getCode()) ) {
                return doctorEvaluationClientDTOJsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorEvaluationRemoteServiceImpl.queryEvaluationByPatientInfo,error", e);
        }
        return null;
    }

    @Override
    public EvaluationWhiteDTO checkEvaluateWhitelist(EvaluationWhiteParam param) {
        logger.info("DoctorEvaluationRemoteServiceImpl.checkEvaluateWhitelist param={}", JSON.toJSONString(param));
        try {
            JsfResult<EvaluationWhiteDTO> evaluationWhiteDTOJsfResult = nethpEvaluationCommonExport.checkEvaluateWhitelist(param,ClientUtil.buildNhpClientInfo());
            logger.info("DoctorEvaluationRemoteServiceImpl.checkEvaluateWhitelist result={}", JsonUtil.toJSONString(evaluationWhiteDTOJsfResult));
            if (Objects.nonNull(evaluationWhiteDTOJsfResult) && BusinessErrorCode.SUCCESS.getCode().equals(evaluationWhiteDTOJsfResult.getCode()) ) {
                return evaluationWhiteDTOJsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorEvaluationRemoteServiceImpl.checkEvaluateWhitelist,error", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.rpc.queryDoctorDiseaseTagStats",
            mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorDiseaseTagStatsDTO> queryDoctorDiseaseTagStats(DoctorDiseaseTagStatsParam param) {
        logger.info("DoctorDiseaseTagStatsServiceImpl.queryDoctorDiseaseTagStats param={}", JSON.toJSONString(param));
        try {
            JsfResult<List<DoctorDiseaseTagStatsDTO>> result = doctorDiseaseTagStatsExport.queryDoctorDiseaseTagStats(
                    param,
                    RxClientUtil.getNhpClientInfo()
            );

            logger.info("DoctorDiseaseTagStatsServiceImpl.queryDoctorDiseaseTagStats result={}",
                    JsonUtil.toJSONString(result));

            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorDiseaseTagStatsServiceImpl.queryDoctorDiseaseTagStats error", e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.rpc.queryDoctorDiseaseTagStatsMap",
            mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<Long, DoctorDiseaseTagStatsDTO> queryDoctorDiseaseTagStatsMap(DoctorDiseaseTagStatsParam param) {
        logger.info("DoctorDiseaseTagStatsServiceImpl.queryDoctorDiseaseTagStatsMap param={}",
                JSON.toJSONString(param));

        try {
            JsfResult<List<DoctorDiseaseTagStatsDTO>> result = doctorDiseaseTagStatsExport.queryDoctorDiseaseTagStats(
                    param,
                    RxClientUtil.getNhpClientInfo()
            );

            logger.info("DoctorDiseaseTagStatsServiceImpl.queryDoctorDiseaseTagStatsMap result={}",
                    JsonUtil.toJSONString(result));

            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData().stream()
                        .collect(Collectors.toMap(
                                DoctorDiseaseTagStatsDTO::getDoctorId,
                                Function.identity(),
                                (existing, replacement) -> existing
                        ));
            }
        } catch (Throwable e) {
            logger.error("DoctorDiseaseTagStatsServiceImpl.queryDoctorDiseaseTagStatsMap error", e);
        }
        return null;
    }


    /**
     * 将DoctorDiseaseTagStatsDTO对象转换成DoctorDiseaseLabelClientDTO
     * @param doctorDiseaseLabelParams
     * @param doctorDiseaseTagStatsDTOS
     * @return
     */
    private List<DoctorDiseaseLabelClientDTO> transformDoctorDiseaseLabelList(List<DoctorDiseaseLabelParam> doctorDiseaseLabelParams,List<DoctorDiseaseTagStatsDTO> doctorDiseaseTagStatsDTOS){
        if(CollectionUtil.isNotEmpty(doctorDiseaseTagStatsDTOS)) {
            Map<Long, DoctorDiseaseLabelParam> doctorIdToParamMap = doctorDiseaseLabelParams.stream()
                    .collect(Collectors.toMap(
                            DoctorDiseaseLabelParam::getDoctorId,  // 假设 getDoctorId() 返回 Long
                            param -> param                         // 值就是对象本身
                    ));
            // 转换成原来的对象
            List<DoctorDiseaseLabelClientDTO> list = Lists.newArrayList();
            for (DoctorDiseaseTagStatsDTO dto : doctorDiseaseTagStatsDTOS){
                DoctorDiseaseLabelClientDTO doctorDiseaseLabelClientDTO = new DoctorDiseaseLabelClientDTO();
                doctorDiseaseLabelClientDTO.setDoctorId(dto.getDoctorId());
                DoctorDiseaseLabelParam doctorDiseaseLabelParam = doctorIdToParamMap.get(dto.getDoctorId());
                String tenantId = "JD8888";
                if(Objects.nonNull(doctorDiseaseLabelParam) && StringUtil.isNotBlank(doctorDiseaseLabelParam.getTenantId())){
                    tenantId = doctorDiseaseLabelParam.getTenantId();
                }
                doctorDiseaseLabelClientDTO.setTenantId(tenantId);
                List<DiseaseTagStatsDTO> diseaseTagStats = dto.getDiseaseTagStats();
                if(CollectionUtil.isNotEmpty(diseaseTagStats)){
                    List<DiseaseLabelClientDTO> diseaseLabelClientDTOS = Lists.newArrayList();
                    for(DiseaseTagStatsDTO diseaseTagStatsDTO : diseaseTagStats){
                        DiseaseLabelClientDTO diseaseLabelClientDTO = new DiseaseLabelClientDTO();
                        diseaseLabelClientDTO.setCount(diseaseTagStatsDTO.getNum());
                        diseaseLabelClientDTO.setDisease(diseaseTagStatsDTO.getTagName());
                        diseaseLabelClientDTOS.add(diseaseLabelClientDTO);
                    }
                    doctorDiseaseLabelClientDTO.setDiseaseLabelClientDTOS(diseaseLabelClientDTOS);
                }
                list.add(doctorDiseaseLabelClientDTO);
            }
            return list;
        }

        return null;
    }
}















