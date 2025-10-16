package com.jd.newnethp.diag.front.center.script

import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.jd.health.patient.dto.PatientCertDTO
import com.jd.health.patient.dto.PatientInfoDTO
import com.jd.health.patient.param.PatientInfoParam
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.spring.SpringContextHolder
import com.jd.medicine.base.common.util.BeanUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.enums.SubmitOrderBusinessSceneEnum
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientCertsDetailDTO
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoDetailDTO
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoExportServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam
import com.jd.ump.profiler.proxy.Profiler
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO
import org.apache.commons.collections.CollectionUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.text.SimpleDateFormat
import java.util.stream.Collectors

/**
 * 描述
 * author zhangshaodi
 * @date 2023/4/27 16:20
 */
class QueryAfterDiagPatientInfoJD8888Fass extends Script{
    private Logger log = LoggerFactory.getLogger(getClass());
    @Override
    Object run() {

        Binding binding = this.getBinding();
        log.info("QueryAfterDiagPatientInfoJD8888Fass param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            log.error("QueryAfterDiagPatientInfoJD8888Fass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Map<String, Object> param = (Map<String, Object>)paramObj;
//        Object doctorIdObject = param.get("doctorId");
//        if(Objects.isNull(doctorIdObject)){
//            log.error("QueryAfterDiagPatientInfoJD8888Fass doctorIdObject is null");
//            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
//        }
//        Long doctorId = (Long)doctorIdObject;

//        Object patientIdObject = param.get("patientId");
//        if(Objects.isNull(patientIdObject)){
//            log.error("QueryAfterDiagPatientInfoJD8888Fass patientIdObject is null");
//            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
//        }
//        Long patientId = (Long)patientIdObject;

        Object userPinObject = param.get("userPin");
        if(Objects.isNull(userPinObject)){
            log.error("QueryAfterDiagPatientInfoJD8888Fass userPinObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String userPin = (String)userPinObject;

        PatientInfoDetailDTO patientInfoDetail = new PatientInfoDetailDTO();
        Long queryDoctorId = null;
        Long queryPatientId = null;
        if (Objects.nonNull(param.get("doctorId"))) {
            Long doctorId = (Long) param.get("doctorId");
            patientInfoDetail.setDoctorId(doctorId);
            queryDoctorId = doctorId;
        }
        if (Objects.nonNull(param.get("patientId"))) {
            queryPatientId = (Long) param.get("patientId");
        }

        Long rxId = null;
        Object rxIdObject = param.get("rxId");
        if(!Objects.isNull(rxIdObject)){
            rxId = (Long)rxIdObject;
        }

        try {
            // 从处方列表和购药单列表跳转必传rxId处方id
            if (Objects.nonNull(rxId)) {
                RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc = SpringContextHolder.getBean("rxCenterDoctorExportServiceRpcImpl");
                RxInfoDTO rxInfo = rxCenterDoctorExportServiceRpc.findRxInfoByRxId(rxId);
                if (Objects.isNull(rxInfo) || Objects.isNull(rxInfo.getDoctorId()) || Objects.isNull(rxInfo.getPatientId())) {
                    log.error("QueryAfterDiagPatientInfoJD8888Fass->queryAfterDiagPatientInfo->findRxInfoByRxId error, rxId={}", rxId);
                    throw BusinessException.asBusinessException(AppBusinessErrorCode.AFTER_DIAG_PATIENT_INFO_QUERY_RX_INFO_ERROR);
                }
                // 购药单过来的请求不会传医生id，需要从处方信息里拿
                if (Objects.isNull(queryDoctorId)) {
                    queryDoctorId = Long.parseLong(rxInfo.getDoctorId());
                    patientInfoDetail.setDoctorId(queryDoctorId);
                }
                // 从处方列表和购药单列表跳转请求的需要从处方信息上拿患者id
                queryPatientId = rxInfo.getPatientId();
            }

            // 若处方中就诊人pid被删除, 跳医生主页
            PatientInfoParam patientInfoParam = new PatientInfoParam();
            patientInfoParam.setPatientId(queryPatientId);
            patientInfoParam.setUserPin(userPin);
            patientInfoParam.setTenantId("8888");
            PatientInfoExportServiceRpc patientInfoExportServiceRpc = SpringContextHolder.getBean("patientInfoExportServiceRpcImpl");
            PatientInfoDTO patientInfo = patientInfoExportServiceRpc.queryPatientInfo(patientInfoParam);
            if (Objects.isNull(patientInfo)) {
                log.error("QueryAfterDiagPatientInfoJD8888Fass->queryAfterDiagPatientInfo->患者被删除，patientPin={}. patientId={}", userPin, queryPatientId);
                return patientInfoDetail;
            }
            BeanUtil.copyProperties(patientInfo, patientInfoDetail);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            patientInfoDetail.setBirthday(Objects.nonNull(patientInfo.getBirthday()) ? sdf.format(patientInfo.getBirthday()) : null);
            patientInfoDetail.setEncryptPhone(patientInfo.getPhoneEncrypt());
            patientInfoDetail.setMaskPhone(patientInfo.getPhoneMask());
            List<PatientCertsDetailDTO> patientCertsDetailDTOS = buildPatientCertsDetailDTOs(patientInfo.getPatientCerts());
            patientInfoDetail.setPatientCerts(patientCertsDetailDTOS);
            UserPrivacyExportRpc userPrivacyExportRpc = SpringContextHolder.getBean("userPrivacyExportRpcImpl");
            Boolean res = userPrivacyExportRpc.getUserPrivacy(patientInfoDetail.getUserPin());
            if (Objects.nonNull(patientInfoDetail.getPatientName()) && !res) {
                patientInfoDetail.setPatientName(MaskUtil.maskPrivacyName(patientInfoDetail.getPatientName()));
            }

            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
            doctorDetailClientParam.setDoctorId(queryDoctorId);
            DoctorSearchRpc doctorSearchRpc = SpringContextHolder.getBean("doctorSearchRpcImpl");
            DoctorInfoDetailClientDTO doctorInfoDetailClient = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
            if (Objects.isNull(doctorInfoDetailClient)) {
                log.error("AfterPreDiagorderServiceImpl->queryAfterDiagPatientInfo->没有查到医生信息");
                throw new BusinessException(AppBusinessErrorCode.DOCTOR_SERVICE_NOT_OPEN);
            }
            if (CollectionUtil.isEmpty(doctorInfoDetailClient.getDoctorServiceInfoClientDTO())) {
                log.error("AfterPreDiagorderServiceImpl->queryAfterDiagPatientInfo->医生服务为空");
                throw new BusinessException(AppBusinessErrorCode.DOCTOR_SERVICE_NOT_OPEN);
            }
            patientInfoDetail.setDoctorPin(doctorInfoDetailClient.getDoctorPin());
            patientInfoDetail.setSecondDepartId(doctorInfoDetailClient.getSecondDepartId());

            // 判断付费开药门诊
            List<DoctorServiceInfoClientDTO> filterResult = doctorInfoDetailClient.getDoctorServiceInfoClientDTO().stream().filter(doctorService -> SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(doctorService.getSceneCode())).collect(Collectors.toList());
            log.info("AfterPreDiagorderServiceImpl->queryAfterDiagPatientInfo->filterResult={}", JsonUtil.toJSONString(filterResult));
            if (CollectionUtils.isEmpty(filterResult) || !DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(filterResult.get(0).getOnSellStatus())) {
                throw new BusinessException(AppBusinessErrorCode.DOCTOR_SERVICE_NOT_OPEN);
            }
            // 判断0元开药门诊
            boolean judgeRxStatus = Objects.nonNull(doctorInfoDetailClient.getOperationalOpenRxStatus()) && doctorInfoDetailClient.getOperationalOpenRxStatus() == 1;
            boolean judgePrescriptionClinicOrder = this.judgePrescriptionClinicOrder(userPin, queryDoctorId, Lists.newArrayList(294, 388));
            // 到此证明开通了开药门诊服务
            patientInfoDetail.setOpenService(true);

            DuccUtil duccUtil = SpringContextHolder.getBean("duccUtil");
            // 产品要求屏蔽0元开药逻辑
            Boolean zeroLogicSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "zeroLogicSwitch", true);
            Boolean zeroLogicShield = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, "zeroLogicShieldDoctorIdList", doctorInfoDetailClient.getDoctorId().toString());

            // 0元开药门诊使用虚拟sku 预发skuId：9913447 线上skuId：100037737301
            if (judgeRxStatus && judgePrescriptionClinicOrder && zeroLogicSwitch && !zeroLogicShield) {
                String virtualSkuId = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PRESCRIPTION_CLINIC_VIRTUAL_SKUID, "");
                if (StringUtil.isNotBlank(virtualSkuId)) {
                    patientInfoDetail.setSkuId(Long.parseLong(virtualSkuId));
                } else {
                    log.error("AfterPreDiagorderServiceImpl->queryAfterDiagPatientInfo->not find skuid config");
                }
            } else {
                patientInfoDetail.setSkuId(filterResult.get(0).getSkuId());
            }
            log.info("AfterPreDiagorderServiceImpl->queryAfterDiagPatientInfo->patientInfoDetail={}", JsonUtil.toJSONString(patientInfoDetail));

        } catch (Exception e) {
            log.error("AfterPreDiagorderServiceImpl->queryAfterDiagPatientInfo->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_AFTER_DIAG_PATIENT_INFO_ERROR, String.format("查询医患诊后报道最新患者信息发生错误-》doctorId= %s, patientPin= %s, error= %s", queryDoctorId, userPin, JsonUtil.toJSONString(e)));
        }
        return patientInfoDetail;
    }

    private List<PatientCertsDetailDTO> buildPatientCertsDetailDTOs(List<PatientCertDTO> patientCerts) {

        List<PatientCertsDetailDTO> patientCertsDetailDTOs = new ArrayList<>();

        if (CollectionUtils.isNotEmpty(patientCerts)) {
            for (PatientCertDTO patientCertDTO : patientCerts) {
                PatientCertsDetailDTO patientCertsDetailDTO = new PatientCertsDetailDTO();
                patientCertsDetailDTO.setPatientCertId(patientCertDTO.getPatientCertId());
                patientCertsDetailDTO.setPatientId(patientCertDTO.getPatientId());
                patientCertsDetailDTO.setIdCardType(patientCertDTO.getCertType());
                patientCertsDetailDTO.setIdCardNum(patientCertDTO.getCertNum());
                patientCertsDetailDTO.setIdCardNumEncrypt(patientCertDTO.getCertNumEncrypt());
                patientCertsDetailDTO.setIdCardNumMask(patientCertDTO.getCertNumMask());
                patientCertsDetailDTO.setVerifyStatus(patientCertDTO.getVerifyStatus());
                patientCertsDetailDTO.setEffectiveStartDate(patientCertDTO.getEffectiveStartDate());
                patientCertsDetailDTO.setEffectiveEndDate(patientCertDTO.getEffectiveEndDate());
                patientCertsDetailDTO.setCreateUser(patientCertDTO.getCreateUser());
                patientCertsDetailDTO.setUpdateUser(patientCertDTO.getUpdateUser());
                patientCertsDetailDTOs.add(patientCertsDetailDTO);
            }
        }

        return patientCertsDetailDTOs;
    }

    /**
     * 判断是否有开药门诊问诊单
     *
     * @param patientPin     患者pin
     * @param doctorId       医生id
     * @param businessScenes 提单场景294/388
     * @return 判断结果
     */
    private boolean judgePrescriptionClinicOrder(String patientPin, Long doctorId, ArrayList<Integer> businessScenes) {
        try {
            Map<String, Object> extraParam = Maps.newHashMapWithExpectedSize(8);
            extraParam.put("businessSceneList", businessScenes);
            QueryDoctorPatientDiagParam param = new QueryDoctorPatientDiagParam();
            param.setUserPin(patientPin);
            param.setDoctorId(doctorId);
            param.setExtraParams(extraParam);
            param.setType(4);

            DoctorPatientExportRpc doctorPatientExportRpc = SpringContextHolder.getBean("doctorPatientExportRpcImpl");
            List<Map<String, Object>> diagInfoList = doctorPatientExportRpc.queryDiagInfoList(param);
            if (CollectionUtil.isEmpty(diagInfoList)) {
                return true;
            }
        } catch (Exception e) {
            log.error("DoctorBaseInfoServiceImpl->judgePrescriptionClinicOrder->error=", e);
        }
        return false;
    }
}
