package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSONObject
import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.jd.medicine.b2c.base.export.util.JsfResultUtil
import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.domain.request.JsfGwRequest
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.spring.SpringContextHolder
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.common.enums.DoctorServiceCardSceneEnum
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.export.patient.color.afterdiag.PrescriptionClinicSceneDTO
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO
import com.jd.ump.profiler.proxy.Profiler
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.MDC

/**
 * 门诊开药获取提单卡片场景值
 * author zhangshaodi
 * getPrescriptionClinicCardScene
 * @date 2023/3/31 15:14
 */
class GetPrescriptionClinicCardSceneFass extends Script{
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Override
    Object run() {
        Binding binding = this.getBinding();
        logger.info("GetPrescriptionClinicCardSceneFass param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            logger.error("GetPrescriptionClinicCardSceneFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Map<String, Map> param = (Map<String, Map>)paramObj;
        Map<String, Map> map = param.get("map");
        if(Objects.isNull(map)){
            logger.error("GetPrescriptionClinicCardSceneFass map is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        JsfGwRequest jsfGwRequest = new JsfGwRequest(map);
        String userPin = JsfGwRequest.getPin(map, true);
        if (StringUtil.isBlank(jsfGwRequest.getBody())) {
            return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.PARAM_INVALID);
        }
        JSONObject jsonObject = JsonUtil.parseObject(jsfGwRequest.getBody());
        if (Objects.isNull(jsonObject.getLong("doctorId"))) {
            return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.PARAM_INVALID);
        }
        Long doctorId = jsonObject.getLong("doctorId");
        String tenantType = jsonObject.getString("tenantType");
        if(StringUtil.isBlank(tenantType)){
            tenantType = "JD8888";
        }

        PrescriptionClinicSceneDTO prescriptionClinicScene = new PrescriptionClinicSceneDTO();
        if("JD1000".equals(tenantType)){
            Boolean judgeResult = judgeZeroPrescriptionClinicServiceWc(userPin, doctorId,tenantType);
            if (judgeResult) {
                prescriptionClinicScene.setBusinessScene(137);
            }
        }else{
            Boolean judgeResult = judgeZeroPrescriptionClinicService(userPin, doctorId,tenantType);
            // 产品要求屏蔽0元开药逻辑
            Boolean closePrescriptionClinicScene = closePrescriptionClinicScene(doctorId);
            if (judgeResult && closePrescriptionClinicScene) {
                prescriptionClinicScene.setBusinessScene(DoctorServiceCardSceneEnum.DIAG_AFTER_CENTER_ZERO_PRESCRIPTION_CLINIC.getScene());
            } else {
                prescriptionClinicScene.setBusinessScene(DoctorServiceCardSceneEnum.DIAG_AFTER_PRESCRIPTION_CLINIC.getScene());
            }
        }
        return prescriptionClinicScene;
    }

    // 产品要求屏蔽0元开药逻辑
    Boolean closePrescriptionClinicScene(Long doctorId){
        DuccUtil duccUtil = SpringContextHolder.getBean("duccUtil");
        Boolean zeroLogicSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "zeroLogicSwitch", true);
        Boolean zeroLogicShield = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, "zeroLogicShieldDoctorIdList", doctorId.toString());
        if (zeroLogicSwitch && !zeroLogicShield) {
            return true;
        }
        return false;
    }


    Boolean judgeZeroPrescriptionClinicService(String patientPin, Long doctorId,String tenantType) {
        logger.info("GetPrescriptionClinicCardSceneFass->judgeZeroPrescriptionClinicService->patientPin={}, doctorId={}", patientPin, doctorId);
        try {
            //查询医生主页获取开药门诊服务
            DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc = SpringContextHolder.getBean("doctorInfoForSearchExportServiceRpcImpl");
            DoctorBaseDTO doctorBase = doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(doctorId);
            if (Objects.isNull(doctorBase)) {
                return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.PARAM_INVALID);
            }
            //查询有没有0元开药门诊服务（有处方权默认开通此服务）
            Boolean judgeService = Objects.nonNull(doctorBase.getOperationalOpenRxStatus()) && doctorBase.getOperationalOpenRxStatus() == 1;
            if (!judgeService) {
                return false;
            }
            //查询有没有下过开药门诊的单子
            List<Map<String, Object>> diagInfoList = queryDiagOrderByScene(patientPin, doctorId, Lists.newArrayList(294, 388));
            if (CollectionUtil.isEmpty(diagInfoList)) {
                return true;
            }
        } catch (Exception e) {
            logger.error("GetPrescriptionClinicCardSceneFass->judgeZeroPrescriptionClinicService->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.JUDGE_ZERO_PRESCRIPTION_CLINIC_SERVICE, String.format("判断是否开通0元开药门诊服务方法异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        logger.info("GetPrescriptionClinicCardSceneFass->judgeZeroPrescriptionClinicService->result is false");
        return false;
    }

    private Boolean judgeZeroPrescriptionClinicServiceWc(String patientPin, Long doctorId,String tenantType) {
        logger.info("GetPrescriptionClinicCardSceneFass->judgeZeroPrescriptionClinicService->patientPin={}, doctorId={}", patientPin, doctorId);
        try {
            //查询医生主页获取开药门诊服务
            DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc = SpringContextHolder.getBean("doctorInfoForSearchExportServiceRpcImpl");
            DoctorBaseDTO doctorBase = doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(doctorId);
            if (Objects.isNull(doctorBase)) {
                throw new BusinessException(AppBusinessErrorCode.ON_OPEN_RX_RIGHT);
            }
            //查询有没有0元开药门诊服务（有处方权默认开通此服务）
            Boolean judgeService = Objects.nonNull(doctorBase.getOperationalOpenRxStatus()) && doctorBase.getOperationalOpenRxStatus() == 1;
            if (judgeService) {
                return true;
            }

        } catch (Exception e) {
            logger.error("GetPrescriptionClinicCardSceneFass->judgeZeroPrescriptionClinicService->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.JUDGE_ZERO_PRESCRIPTION_CLINIC_SERVICE, String.format("判断是否开通0元开药门诊服务方法异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        logger.info("GetPrescriptionClinicCardSceneFass->judgeZeroPrescriptionClinicService->result is false");
        throw new BusinessException(AppBusinessErrorCode.ON_OPEN_RX_RIGHT);
    }


    private List<Map<String, Object>> queryDiagOrderByScene(String patientPin, Long doctorId, List<Integer> businessScenes) {
        logger.info("GetPrescriptionClinicCardSceneFass->queryDiagOrderByScene->patientPin={}, doctorId={}, businessScenes={}", patientPin, doctorId, JsonUtil.toJSONString(businessScenes));
        List<Map<String, Object>> diagInfoList = null;
        try {
            Map<String, Object> extraParam = Maps.newHashMapWithExpectedSize(8);
            extraParam.put("businessSceneList", businessScenes);
            QueryDoctorPatientDiagParam param = new QueryDoctorPatientDiagParam();
            param.setUserPin(patientPin);
            param.setDoctorId(doctorId);
            param.setExtraParams(extraParam);
            param.setType(4);
            DoctorPatientExportRpc doctorPatientExportRpc = SpringContextHolder.getBean("doctorPatientExportRpcImpl");
            diagInfoList = doctorPatientExportRpc.queryDiagInfoList(param);
        } catch (Exception e) {
            logger.error("GetPrescriptionClinicCardSceneFass->queryDiagOrderByScene->error=", e);
        }
        return diagInfoList;
    }
}
