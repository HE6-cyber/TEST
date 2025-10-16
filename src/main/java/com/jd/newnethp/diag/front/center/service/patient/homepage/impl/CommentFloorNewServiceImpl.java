package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.fastjson.JSON;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.domain.request.JsfGwRequest;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorEvaluationDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.EvaluationDTO;
import com.jd.newnethp.diag.front.center.service.generic.GenericService;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.CommentFloorDTO;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.trade.center.export.core.service.sensitive.SensitiveDiagMessageExport;
import com.jd.newnethp.trade.center.export.core.service.sensitive.dto.PageBean;
import com.jd.newnethp.trade.center.export.core.service.sensitive.dto.SensitiveMessageDTO;
import com.jd.newnethp.vega.core.VegaEngine;
import com.jd.newnethp.vega.core.VegaEngineRequest;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.evaluate.client.dto.*;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 评价接口
 */
@Component("commentNew")
public class CommentFloorNewServiceImpl implements FloorElementService {

    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private DuccUtil duccUtil;
    @Resource
    private GenericService genericService;
    @Resource
    private SensitiveDiagMessageExport sensitiveDiagMessageExport;
    @Resource
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;
    @Autowired
    private VegaEngine vegaEngine;

    @Override
    @SentinelResource(value = "commentFloor", defaultFallback = "defaultFallback")
    @JProfiler(jKey = "newnethp-diag-front-center.CommentFloorNewServiceImpl.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        if (map.get("genericParam") == null) {
            logger.info("CommentFloorNewServiceImpl-->getElement param is null");
            return null;
        }
        JsfGwRequest jsfGwRequest = new JsfGwRequest(map);
        String pin = jsfGwRequest.getPin();

        DoctorEvaluaionBOClientDTO evaluaionBOClientDTO;
        Object element;
        Long doctorId = null;
        Map queryParam = new HashMap();
        String genericParam = map.get("genericParam").toString();
        if (StringUtil.hasBlank(genericParam)) {
            logger.error("CommentFloorNewServiceImpl-->getElement genericParam is blank");
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        logger.info("CommentFloorNewServiceImpl-->getElement genericParam val={}",JsonUtil.toJSONString(genericParam));
        Map<String, Object> genericParamMap = JsonUtil.parseObject(genericParam, Map.class);
        List<Map<String, Object>> queryParamList = (List<Map<String, Object>>) genericParamMap.get("queryParam");
        if (CollectionUtils.isEmpty(queryParamList)) {
            logger.error("CommentFloorNewServiceImpl-->getElement queryParamList is null");
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        logger.info("CommentFloorNewServiceImpl-->getElement queryParam val={}", JsonUtil.toJSONString(queryParamList.get(0)));
        if (MapUtils.isEmpty(queryParamList.get(0))) {
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        doctorId = Objects.nonNull(queryParamList.get(0).get("doctorId")) ? Long.valueOf(queryParamList.get(0).get("doctorId").toString()) : null;
        DoctorEvaluationClientParam param = new DoctorEvaluationClientParam();
        param.setDoctorId(doctorId);
        if (Objects.nonNull(queryParamList.get(0).get("diseases"))) {
            Set<String> diseaseSet = new HashSet<>((List<String>) queryParamList.get(0).get("diseases"));
            param.setDiseases(diseaseSet);
        }
        queryParam.put("pageNo",queryParamList.get(0).get("pageNo"));
        queryParam.put("pageSize",queryParamList.get(0).get("pageSize"));
        if (map.containsKey("pageFrom")){
            String pageFrom = map.get("pageFrom").toString();
            if (Objects.equals("evaluationList",pageFrom)){
                //查询评价类型   0-查询所有的   1-查询不包括无效的
                param.setQueryType(0);
            }
        }else{
                param.setQueryType(1);
        }
        queryParam.put("userPin",pin);
        param.setPageNo(Objects.nonNull(queryParamList.get(0).get("pageNo")) ? (Integer) queryParamList.get(0).get("pageNo") : null);
        param.setTenantId(Objects.nonNull(queryParamList.get(0).get("tenantId")) ? (String) queryParamList.get(0).get("tenantId") : null);
        param.setPageSize(Objects.nonNull(queryParamList.get(0).get("pageSize")) ? (Integer) queryParamList.get(0).get("pageSize") : null);
        param.setSortType(Objects.nonNull(queryParamList.get(0).get("sortType")) ? (Integer) queryParamList.get(0).get("sortType") : null);
        param.setSortType(Objects.nonNull(queryParamList.get(0).get("sortType")) ? (Integer) queryParamList.get(0).get("sortType") : null);

        evaluaionBOClientDTO = doctorEvaluationRemoteService.getEvaluation(param);
        //线上评价
        queryParam.put("channelId",1);
        DoctorEvaluationDTO onLineResult = buildEvaluation(evaluaionBOClientDTO, doctorId, queryParam);

        CommentFloorDTO  commentFloorDTO = new CommentFloorDTO();
        commentFloorDTO.setShowFloor(true);

        //切量
        EvaluationWhiteParam evaluationWhiteParam = new EvaluationWhiteParam();
        evaluationWhiteParam.setDoctorId(doctorId);
        evaluationWhiteParam.setQueryType(1);

        EvaluationWhiteDTO evaluationWhiteDTO = doctorEvaluationRemoteService.checkEvaluateWhitelist(evaluationWhiteParam);
        String tenantId = Objects.nonNull(queryParamList.get(0).get("tenantId")) ? (String) queryParamList.get(0).get("tenantId") : null;
        //是否是在灰度中 如果在灰度中，并且是JD8888租户才有线下评价
        if (evaluationWhiteDTO != null && Objects.equals(evaluationWhiteDTO.getQueryResult(),1)
                && Objects.equals(tenantId, TenantTypeEnum.JD_JD.getCode())){
            //线下评价
            param.setChannelId(2);
            DoctorEvaluaionBOClientDTO offLineEvaluationClient = doctorEvaluationRemoteService.getEvaluation(param);
            queryParam.put("channelId",2);

            DoctorEvaluationDTO offLineResult = buildEvaluation(offLineEvaluationClient, doctorId, queryParam);
            commentFloorDTO.setOffLineDoctorEvaluationDTO(offLineResult);
            //线上评价
            commentFloorDTO.setOnLineDoctorEvaluationDTO(onLineResult);
            if (evaluaionBOClientDTO == null || evaluaionBOClientDTO.getPagination() == null
                    || CollectionUtils.isEmpty(evaluaionBOClientDTO.getPagination().getData())) {
                //如果线下评价为空，则隐藏楼层
                if (offLineEvaluationClient == null || offLineEvaluationClient.getPagination() == null
                        || CollectionUtils.isEmpty(offLineEvaluationClient.getPagination().getData())){
                    commentFloorDTO.setShowFloor(false);
                    return commentFloorDTO;
                }
                //线下不为空  默认线中线下
                commentFloorDTO.setSelectTab((byte)2);
            }else {
                //线上不为空 默认线中线上
                commentFloorDTO.setSelectTab((byte)1);
            }
            return commentFloorDTO;
        }
        if (evaluaionBOClientDTO != null && !CollectionUtils.isEmpty(evaluaionBOClientDTO.getPagination().getData())) {
            commentFloorDTO.setOnLineDoctorEvaluationDTO(onLineResult);
            commentFloorDTO.setSelectTab((byte)1);
            element = commentFloorDTO;
            return element;
        }

        commentFloorDTO.setShowFloor(false);
        return commentFloorDTO;
    }

    private DoctorEvaluationDTO buildEvaluation(DoctorEvaluaionBOClientDTO evaluaionBOClientDTO, Long doctorId, Map queryParam) {
        if (evaluaionBOClientDTO == null){
            return  new DoctorEvaluationDTO();
        }
        logger.info("evaluaionBOClientDTOList val={}", JSON.toJSONString(evaluaionBOClientDTO));
        DoctorEvaluationDTO result = new DoctorEvaluationDTO();
        List<Long> orderIdList = convert2DoctorEvaluation(evaluaionBOClientDTO, result);
        Map<Long, SensitiveMessageDTO> sensitiveMessageMap = getSensitiveMessageDTO(orderIdList);
        logger.info("setDisplayDiag");
        setDisplayDiag(sensitiveMessageMap,result);
        logger.info("complete");
        // 通过fass补充返回数据
        fillDataByFass(doctorId, result, queryParam);
        return result;
    }

    /**
     * 设置是否展示问诊单
     * @param sensitiveMessageMap
     * @param evaluationDTO
     */
    private void setDisplayDiag(Map<Long, SensitiveMessageDTO> sensitiveMessageMap,DoctorEvaluationDTO evaluationDTO){
        //是否展示"查看脱敏记录"
        Boolean displayDesensitizationSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.DISPLAY_DESENSITIZATION_SWITCH, false);
        List<EvaluationDTO> evaluationDTOList = evaluationDTO.getEvaluationDTOList();
        if(CollectionUtils.isEmpty(evaluationDTOList)){
            return;
        }
        for (EvaluationDTO ett : evaluationDTOList) {
            Long orderId = ett.getDiagOrderId();
            if(orderId==null){
                continue;
            }
            if (!displayDesensitizationSwitch) {
                continue;
            }
            if(sensitiveMessageMap.containsKey(orderId)){
                ett.setDisplayDesensitization(1);
            }
        }

    }

    /**
     * 查询脱敏记录（恒哥建议开单线程查单个，考虑交易需要开发上线）
     * @param orderIdList
     * @return
     */
    private Map<Long, SensitiveMessageDTO> getSensitiveMessageDTO(List<Long> orderIdList){
        //是否展示"查看脱敏记录"
        Boolean displayDesensitizationSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.DISPLAY_DESENSITIZATION_SWITCH, false);
        if (!displayDesensitizationSwitch) {
            return new HashMap<>();
        }
        List<SensitiveMessageDTO> result=new ArrayList<>();
        Map<Long, SensitiveMessageDTO> orderSensitiveMap=new HashMap<>();
        for (Long orderId : orderIdList) {
            List<SensitiveMessageDTO> sensitiveMessageDTOS = querySensitiveMessage(orderId);
            if(CollectionUtils.isEmpty(sensitiveMessageDTOS)){
                continue;
            }
            result.addAll(sensitiveMessageDTOS);
        }
        for (SensitiveMessageDTO item : result) {
            orderSensitiveMap.put(item.getOrderId(),item);
        }
        return orderSensitiveMap;
    }

    /**
     * 查询脱敏数据
     * @param orderId
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.CommentFloorServiceImpl.querySensitiveMessage", mState = {JProEnum.TP, JProEnum.FunctionError})
    private List<SensitiveMessageDTO> querySensitiveMessage(Long orderId){
        List<SensitiveMessageDTO> sensitiveMessages=new ArrayList<>();
        com.jd.medicine.b2c.base.export.domain.JsfResult<PageBean<SensitiveMessageDTO>> jsfResult
                = sensitiveDiagMessageExport.sensitiveDiagDetial(orderId, 1,1);
        logger.info("jsfResult data value={}", JsonUtil.toJSONString(jsfResult.getData()));
        if (jsfResult.isSuccess() && org.apache.commons.collections.CollectionUtils.isNotEmpty(jsfResult.getData().getResultList())) {
            sensitiveMessages = jsfResult.getData().getResultList();
            logger.info("CommentFloorServiceImpl querySensitiveMessage result{}", JsonUtil.toJSONString(sensitiveMessages));
            return sensitiveMessages;
        }
        return sensitiveMessages;
    }

    /**
     * 转换成DoctorEvaluation，并返回订单id
     *
     * @param evaluationBOClientDTO
     * @param evaluationDTO
     * @return
     */
    private List<Long> convert2DoctorEvaluation(DoctorEvaluaionBOClientDTO evaluationBOClientDTO, DoctorEvaluationDTO evaluationDTO) {
        List<Long> orderIdList = new ArrayList<>();
            BeanUtils.copyProperties(evaluationBOClientDTO, evaluationDTO);
            if(evaluationBOClientDTO.getPagination()!=null && !CollectionUtils.isEmpty(evaluationBOClientDTO.getPagination().getData())){
                List<DoctorEvaluationClientDTO> evaluationClientDTOS = evaluationBOClientDTO.getPagination().getData();
                logger.info("evaluationClientDTOS val={}",JSON.toJSONString(evaluationClientDTOS));
                List<EvaluationDTO> evaluationDTOList =new ArrayList<>();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                for (DoctorEvaluationClientDTO item : evaluationClientDTOS) {
                    EvaluationDTO target=new EvaluationDTO();
                    BeanUtils.copyProperties(item, target);
                    if (item.getCreated() != null) {
                        target.setCreatedStr(sdf.format(item.getCreated()));
                    }

                    Boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "remove_field_switch", true);
                    if (flag) {
                        // 修复信息安全漏洞，去除敏感数据返回
                        target.setDisease(null);
                        target.setDiseaseDescription(null);
                        target.setUserPin(null);
                    }

                    logger.info("target val={}",JSON.toJSONString(target));
                    evaluationDTOList.add(target);
                }
                evaluationDTO.setEvaluationDTOList(evaluationDTOList);
            }
            Pagination<DoctorEvaluationClientDTO> pagination = evaluationBOClientDTO.getPagination();
            if (pagination == null || CollectionUtils.isEmpty(pagination.getData())) {
                return orderIdList;
            }
            //List<DoctorEvaluationClientDTO> doctorEvaluationClientDTOList = pagination.getData();
            //List<EvaluationDTO> DoctorEvaluationClientDTOList = new ArrayList<>();
            //BeanUtils.copyProperties(doctorEvaluationClientDTOList, DoctorEvaluationClientDTOList);
            //evaluationDTO.setEvaluationDTOList(DoctorEvaluationClientDTOList);
            List<DiseaseLabelClientDTO> diseaseLabels = evaluationBOClientDTO.getDiseaseLabels();
            boolean complianceSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.COMPLIANCE_SWITCH , false);
            if (complianceSwitch) {
                for (DiseaseLabelClientDTO diseaseLabel : diseaseLabels) {
                    diseaseLabel.setCount(null);
                    evaluationDTO.setDefaultPositiveCount(null);
                }
            }
            evaluationDTO.setDiseaseLabels(diseaseLabels);
            for (EvaluationDTO ett : evaluationDTO.getEvaluationDTOList()) {
                if (ett.getDiagOrderId() == null) {
                    continue;
                }
                orderIdList.add(ett.getDiagOrderId());
            }
            logger.info("evaluationDTO val={}",JSON.toJSONString(evaluationDTO));
            
        return orderIdList;
    }

    /**
     *
     * 返回成功，无数据
     */
    public Object defaultFallback() {
        logger.warn("DoctorBasicExportImpl-->getCommomFloorElementDefaultFallback limit");
        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMOMFLOORELEMENT_KEY, System.currentTimeMillis(), "DoctorBasicExportImpl.getCommomFloorElement");
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVICE_LIMIT);
    }

    private void fillDataByFass(Long doctorId, DoctorEvaluationDTO doctorEvaluationDTO,Map queryParam) {
        VegaEngineRequest vegaRequest = new VegaEngineRequest.Builder()
                .scriptId("CommentFloorServiceFassImpl")
                .addVariable("doctorId", doctorId)
                .addVariable("doctorEvaluationDTO", doctorEvaluationDTO)
                .addVariable("queryParam",queryParam)
                .build();
        try {
            getVegaData(vegaRequest);
        } catch (Exception e) {
            Profiler.businessAlarm(UmpCustomKeyConstant.FASS_EXECUTE_ERROR,"Fass组件执行异常-CommentFloorServiceFassImpl,logId=" + MDC.get(SystemConstant.RX_LOGID));
            logger.error("CommentFloorServiceImpl#fillDataByFass -> has error", e);
        }
    }

    public Object getVegaData(VegaEngineRequest vegaEngineRequest) {
        Object result = null;
        if (Objects.isNull(vegaEngineRequest)) {
            return result;
        }
        try {
            result = vegaEngine.evaluate(vegaEngineRequest);
            logger.info("CommentFloorServiceImpl#getVegaData -> faasBeanName={}, result={}", vegaEngineRequest.getScriptId(), JsonUtil.toJSONString(result));
        } catch (Throwable t) {
            BusinessException businessException = getBusinessException(t);
            if (Objects.nonNull(businessException)) {
                logger.error("CommentFloorServiceImpl#getVegaData -> has business error", t);
                throw businessException;
            }
            logger.error("CommentFloorServiceImpl#getVegaData -> has unknown error", t);
            throw t;
        }
        return result;
    }

    private BusinessException getBusinessException(Throwable throwable) {
        if (Objects.isNull(throwable)) {
            return null;
        }
        if (throwable instanceof BusinessException) {
            return (BusinessException) throwable;
        } else {
            return getBusinessException(throwable.getCause());
        }
    }

}