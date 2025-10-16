package com.jd.newnethp.diag.front.center.service.patient.afterdiag.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.common.util.StringUtils;
import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.param.UserServicePackageDoctorsParam;
import com.jd.health.patient.dto.PatientCertDTO;
import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.health.patient.param.PatientInfoParam;
import com.jd.hub.export.dto.WechatUserInfoDTO;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.domain.QueryAppendDoctorDiagInfoParam;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.common.utils.StringReplaceUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.dto.*;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientCertsDetailDTO;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoDetailDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.*;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.afterdiag.PrescriptionClinicSceneDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DiagAfterCenterDoctorInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DiagAfterCenterInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.PrescriptionClinicDoctorListParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorInfoForAfterDiagnoseDto;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PreAfterDiagOrderDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.QueryPrescriptionClinicService;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.dto.DiagRelationDTO;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.dto.PrescriptionClinicReportRelationDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.OrderListService;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.member.MemberInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.DoctorPatientInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.*;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.PatientExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userBeneficial.UserBeneficialExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.wechat.WechatExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.PayStatusEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.diag.review.center.export.dto.FollowUpPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoQueryDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.offlinemedical.OfflineMedicalRecordsDTO;
import com.jd.newnethp.diag.review.center.export.param.OfflineMedicalQueryEsListParam;
import com.jd.newnethp.in.diag.export.im.dto.DoctorPinPatientIdParam;
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam;
import com.jd.newnethp.trade.center.identify.export.param.QueryPatientDiagParam;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import com.jd.pop.nethp.base.export.dto.ProfessionInfoDTO;
import com.jd.pop.nethp.base.export.enums.ProfessionTypeEnum;
import com.jd.pop.nethp.base.export.service.DoctorInfoForDiagExportService;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.DoctorActivityDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.MedicalRecordInformationDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.params.DoctorActivityParam;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorListClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.diag.client.patientinformation.dto.PdDiagRelationDTO;
import com.jdh.nethp.doctor.diag.client.patientinformation.param.AppIdOpenIdRelationParam;
import com.jdh.nethp.doctor.diag.client.patientinformation.param.PdDiagRelationEsParam;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.MDC;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 诊后相关接口实现
 */
@Slf4j
@Service
public class AfterPreDiagorderServiceImpl implements AfterPreDiagorderService {

    @Resource
    private DoctorInfoForDiagExportService doctorInfoForDiagExportService;
    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Resource
    private PatientInfoExportServiceRpc patientInfoExportServiceRpc;
    @Resource
    @Setter
    private DuccUtil duccUtil;
    @Resource
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;
    @Resource
    private UserPrivacyExportRpc userPrivacyExportRpc;
    @Resource
    private OfflineMedicalQueryExportRpc offlineMedicalQueryExportRpc;

    /**
     * 医患信息rpc
     */
    @Autowired
    private DoctorPatientInfoExportRpc doctorPatientInfoExportRpc;

    @Autowired
    private DoctorListService doctorListService;

    /**
     * 医患订单rpc
     */
    @Autowired
    private DoctorPatientExportRpc doctorPatientExportRpc;

    /**
     * 微信 export
     */
    @Autowired
    private WechatExportRpc wechatExportRpc;

    /**
     * 追问包服务
     */
    @Autowired
    private RightsPackageExportRpc rightsPackageExportRpc;

    /**
     * imMessageExportRpc
     */
    @Autowired
    private ImMessageExportRpc imMessageExportRpc;

    @Autowired
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;

    /**
     * 订单查询
     */
    @Resource
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Autowired
    private QueryPrescriptionClinicService queryPrescriptionClinicService;
    @Resource
    private VegaService vegaService;

    @Autowired
    private UserBeneficialExportServiceRpc userBeneficialExportServiceRpc;

    @Autowired
    private MemberInfoExportRpc memberInfoExportRpc;

    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    @Resource
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Autowired
    private MedicalRecordReviewExportRpc medicalRecordReviewExportRpc;

    @Autowired
    private GrayscaleService grayscaleService;

    @Autowired
    private PatientExportRpc patientExportRpc;

    @Autowired
    private OrderListService orderListService;

    @Autowired
    private MedicalRecordActivityExportRpc medicalRecordActivityExportRpc;

    @Override
    public PatientInfoDetailDTO queryAfterDiagPatientInfo(Long doctorId, String userPin, String tenantId, Long rxId, Long patientId) {
        log.info("AfterPreDiagorderServiceImpl->queryAfterDiagPatientInfo->param->doctorId={}, patientPin={}, tenantId={}, rxId={}, patientId={}", doctorId, userPin, tenantId, rxId, patientId);
        PatientInfoDetailDTO patientInfoDetail = new PatientInfoDetailDTO();
        patientInfoDetail.setDoctorId(doctorId);
        Long queryDoctorId = doctorId;
        Long queryPatientId = patientId;
        try {

            //上线稳定后开关可去掉
            Boolean getPrescriptionClinicSceneSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_PRESCRIPTION_CLINIC_SCENE_SWITCH, false);
            if(getPrescriptionClinicSceneSwitch){
                patientInfoDetail = queryAfterDiagPatientInfoFass(doctorId,userPin,tenantId,rxId,patientId);
                return patientInfoDetail;
            }

            // 从处方列表和购药单列表跳转必传rxId处方id
            if (Objects.nonNull(rxId)) {
                RxInfoDTO rxInfo = rxCenterDoctorExportServiceRpc.findRxInfoByRxId(rxId);
                if (Objects.isNull(rxInfo) || Objects.isNull(rxInfo.getDoctorId()) || Objects.isNull(rxInfo.getPatientId())) {
                    log.error("AfterPreDiagorderServiceImpl->queryAfterDiagPatientInfo->findRxInfoByRxId error, rxId={}", rxId);
                    throw BusinessException.asBusinessException(AppBusinessErrorCode.AFTER_DIAG_PATIENT_INFO_QUERY_RX_INFO_ERROR);
                }
                // 购药单过来的请求不会传医生id，需要从处方信息里拿
                if (Objects.isNull(doctorId)) {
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
            PatientInfoDTO patientInfo = patientInfoExportServiceRpc.queryPatientInfo(patientInfoParam);
            if (Objects.isNull(patientInfo)) {
                log.error("AfterPreDiagorderServiceImpl->queryAfterDiagPatientInfo->患者被删除，patientPin={}. patientId={}", userPin, queryPatientId);
                return patientInfoDetail;
            }
            BeanUtil.copyProperties(patientInfo, patientInfoDetail);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            patientInfoDetail.setBirthday(Objects.nonNull(patientInfo.getBirthday()) ? sdf.format(patientInfo.getBirthday()) : null);
            patientInfoDetail.setEncryptPhone(patientInfo.getPhoneEncrypt());
            patientInfoDetail.setMaskPhone(patientInfo.getPhoneMask());
            List<PatientCertsDetailDTO> patientCertsDetailDTOS = buildPatientCertsDetailDTOs(patientInfo.getPatientCerts());
            patientInfoDetail.setPatientCerts(patientCertsDetailDTOS);
            Boolean res = userPrivacyExportRpc.getUserPrivacy(patientInfoDetail.getUserPin());
            if (Objects.nonNull(patientInfoDetail.getPatientName()) && !res) {
                patientInfoDetail.setPatientName(MaskUtil.maskPrivacyName(patientInfoDetail.getPatientName()));
            }

            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
            doctorDetailClientParam.setDoctorId(queryDoctorId);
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

    @Override
    @JProfiler(jKey = "AfterPreDiagorderServiceImpl.getAfterDiagPatientInfoNew", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PatientInfoDetailDTO getAfterDiagPatientInfoOld(Long doctorId, String patientPin, String tenantId, Long rxId) {
        log.info("AfterPreDiagorderServiceImpl->getAfterDiagPatientInfoOld->param->doctorId={}, patientPin={}, tenantId={}, rxId={}", doctorId, patientPin, tenantId, rxId);
        PatientInfoDetailDTO patientInfoDetail = new PatientInfoDetailDTO();
        Long queryDoctorId = doctorId;
        try {
            // 购药单页面进申请开药页面没有医生id，需要查一下处方
            if (Objects.isNull(doctorId)) {
                // 查询处方信息
                RxInfoDTO rxInfo = rxCenterDoctorExportServiceRpc.findRxInfoByRxId(rxId);
                if (Objects.isNull(rxInfo) || Objects.isNull(rxInfo.getDoctorId())) {
                    log.error("AfterPreDiagorderServiceImpl->getAfterDiagPatientInfoOld->findRxInfoByRxId error, rxId={}", rxId);
                    throw BusinessException.asBusinessException(AppBusinessErrorCode.AFTER_DIAG_PATIENT_INFO_QUERY_RX_INFO_ERROR);
                }
                queryDoctorId = Long.parseLong(rxInfo.getDoctorId());
            }
            patientInfoDetail.setDoctorId(queryDoctorId);
            // 开药门诊入口开关
            Boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.APPLY_PRESCRIBE_MEDICINE_SWITCH, true);
            if (!flag) {
                log.error("AfterPreDiagorderServiceImpl->getAfterDiagPatientInfoOld->服务已降级！");
                throw new BusinessException(AppBusinessErrorCode.DOCTOR_SERVICE_NOT_OPEN);
            }
            //查询医生主页获取开药门诊服务
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
            doctorDetailClientParam.setDoctorId(queryDoctorId);
            DoctorInfoDetailClientDTO doctorInfoDetailClient = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
            if (Objects.isNull(doctorInfoDetailClient)) {
                log.error("AfterPreDiagorderServiceImpl->getAfterDiagPatientInfoOld->没有查到医生信息");
                throw new BusinessException(AppBusinessErrorCode.DOCTOR_SERVICE_NOT_OPEN);
            }
            if (CollectionUtil.isEmpty(doctorInfoDetailClient.getDoctorServiceInfoClientDTO())) {
                log.error("AfterPreDiagorderServiceImpl->getAfterDiagPatientInfoOld->医生服务为空");
                throw new BusinessException(AppBusinessErrorCode.DOCTOR_SERVICE_NOT_OPEN);
            }
            patientInfoDetail.setDoctorPin(doctorInfoDetailClient.getDoctorPin());

            // 抽取开药门诊服务
            List<DoctorServiceInfoClientDTO> filterResult = doctorInfoDetailClient.getDoctorServiceInfoClientDTO().stream().filter(doctorService -> SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(doctorService.getSceneCode())).collect(Collectors.toList());
            log.info("DoctorBaseInfoServiceImpl->getAfterDiagPatientInfoOld->filterResult={}", JsonUtil.toJSONString(filterResult));
            boolean judgeRxStatus = Objects.nonNull(doctorInfoDetailClient.getOperationalOpenRxStatus()) && doctorInfoDetailClient.getOperationalOpenRxStatus() == 1;
            boolean judgePrescriptionClinicOrder = this.judgePrescriptionClinicOrder(patientPin, queryDoctorId, Lists.newArrayList(294, 388));
            boolean judgeHaveService = false;
            // 有开药门诊服务
            if (CollectionUtils.isNotEmpty(filterResult) && DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(filterResult.get(0).getOnSellStatus())) {
                judgeHaveService = true;
            }
            // 有0元开药门诊服务
            if (judgeRxStatus && judgePrescriptionClinicOrder) {
                judgeHaveService = true;
            }
            if (!judgeHaveService) {
                log.error("AfterPreDiagorderServiceImpl->getAfterDiagPatientInfoOld->不满足服务判断要求，filterResult={}, judgeRxStatus={}, judgePrescriptionClinicOrder={}", JsonUtil.toJSONString(filterResult), judgeRxStatus, judgePrescriptionClinicOrder);
                throw new BusinessException(AppBusinessErrorCode.DOCTOR_SERVICE_NOT_OPEN);
            }
            // 到此证明开通了开药门诊服务
            patientInfoDetail.setOpenService(true);

            // 查询诊后问诊单
            List<Map<String, Object>> diagAfterOrder = this.queryDiagAfterOrder(patientPin, queryDoctorId);
            if (CollectionUtils.isEmpty(diagAfterOrder) || Objects.isNull(diagAfterOrder.get(0)) || Objects.isNull(diagAfterOrder.get(0).get("patientId"))) {
                log.error("AfterPreDiagorderServiceImpl->getAfterDiagPatientInfoOld->诊后问诊单为空，diagAfterOrder={}", JsonUtil.toJSONString(diagAfterOrder));
                return patientInfoDetail;
            }
            //查询诊后报道问诊单是否已经删除
            Map<String, Object> diagAfterInfo = diagAfterOrder.get(0);
            DiagInfoDTO diagInfoDTO = JsonUtil.parseObject(JsonUtil.toJSONString(diagAfterInfo), DiagInfoDTO.class);
            PatientInfoParam patientInfoParam = new PatientInfoParam();
            patientInfoParam.setPatientId(diagInfoDTO.getPatientId());
            patientInfoParam.setUserPin(patientPin);
            patientInfoParam.setTenantId("8888");
            PatientInfoDTO patientInfo = patientInfoExportServiceRpc.queryPatientInfo(patientInfoParam);
            if (Objects.isNull(patientInfo)) {
                log.error("AfterPreDiagorderServiceImpl->getAfterDiagPatientInfoOld->患者被删除，patientPin={}. patientId={}", patientPin, diagAfterInfo.get("patientId"));
                return patientInfoDetail;
            }
            BeanUtil.copyProperties(patientInfo, patientInfoDetail);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            patientInfoDetail.setBirthday(Objects.nonNull(patientInfo.getBirthday()) ? sdf.format(patientInfo.getBirthday()) : null);
            patientInfoDetail.setEncryptPhone(patientInfo.getPhoneEncrypt());
            patientInfoDetail.setMaskPhone(patientInfo.getPhoneMask());
            List<PatientCertsDetailDTO> patientCertsDetailDTOS = buildPatientCertsDetailDTOs(patientInfo.getPatientCerts());
            patientInfoDetail.setPatientCerts(patientCertsDetailDTOS);
            // 用户姓名隐私
            Boolean res = userPrivacyExportRpc.getUserPrivacy(patientInfoDetail.getUserPin());
            if (Objects.nonNull(patientInfoDetail.getPatientName()) && !res) {
                patientInfoDetail.setPatientName(MaskUtil.maskPrivacyName(patientInfoDetail.getPatientName()));
            }
            // 0元开药门诊使用虚拟sku 预发skuId：9913447 线上skuId：100037737301
            if (judgeRxStatus && judgePrescriptionClinicOrder) {
                String virtualSkuId = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PRESCRIPTION_CLINIC_VIRTUAL_SKUID, "");
                if (StringUtil.isNotBlank(virtualSkuId)) {
                    patientInfoDetail.setSkuId(Long.parseLong(virtualSkuId));
                } else {
                    log.error("AfterPreDiagorderServiceImpl->getAfterDiagPatientInfoOld->not find skuid config");
                }
            } else {
                patientInfoDetail.setSkuId(filterResult.get(0).getSkuId());
            }
            patientInfoDetail.setSecondDepartId(doctorInfoDetailClient.getSecondDepartId());
            log.info("AfterPreDiagorderServiceImpl->getAfterDiagPatientInfoOld->patientInfoDetail={}", JsonUtil.toJSONString(patientInfoDetail));
        } catch (Exception e) {
            log.error("AfterPreDiagorderServiceImpl->getAfterDiagPatientInfoOld->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_AFTER_DIAG_PATIENT_INFO_ERROR, String.format("查询医患诊后报道最新患者信息异常NEW-》doctorId= %s, patientPin= %s, error= %s", queryDoctorId, patientPin, JsonUtil.toJSONString(e)));
        }
        return patientInfoDetail;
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
            List<Map<String, Object>> diagInfoList = doctorPatientExportRpc.queryDiagInfoList(param);
            if (CollectionUtil.isEmpty(diagInfoList)) {
                return true;
            }
        } catch (Exception e) {
            log.error("DoctorBaseInfoServiceImpl->judgePrescriptionClinicOrder->error=", e);
        }
        return false;
    }

    public List<PatientCertsDetailDTO> buildPatientCertsDetailDTOs(List<PatientCertDTO> patientCerts) {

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

    @Override
    public Pagination<OfflineMedicalRecordsDTO> drugPageDiseaseList(ApplyPrescriptionDrugListParam applyPrescriptionDrugListParam) {
        log.info("AfterPreDiagorderServiceImpl->drugPageDiseaseList->applyPrescriptionDrugListParam={}", JsonUtil.toJSONString(applyPrescriptionDrugListParam));
        try {
            OfflineMedicalQueryEsListParam param = new OfflineMedicalQueryEsListParam();
            BeanUtil.copyProperties(applyPrescriptionDrugListParam, param);
            Pagination<OfflineMedicalRecordsDTO> offlineMedicalRecords = offlineMedicalQueryExportRpc.queryOfflineMedicalRecordsPageList(param);
            if (Objects.isNull(applyPrescriptionDrugListParam.getRxId())) {
                return offlineMedicalRecords;
            }
            try {
                // 查询处方信息
                RxInfoDTO rxInfo = rxCenterDoctorExportServiceRpc.findRxInfoByRxId(applyPrescriptionDrugListParam.getRxId());
                if (Objects.isNull(rxInfo) || Objects.isNull(rxInfo.getDoctorId())) {
                    log.error("AfterPreDiagorderServiceImpl->drugPageDiseaseList->findRxInfoByRxId error, rxId={}", applyPrescriptionDrugListParam.getRxId());
                    throw BusinessException.asBusinessException(AppBusinessErrorCode.AFTER_DIAG_PATIENT_INFO_QUERY_RX_INFO_ERROR);
                }
                // 判断处方药品是否在复诊疾病中，在疾病中就将处方疾病放到第一位置默认选中
                if (StringUtil.isBlank(rxInfo.getDisease())) {
                    return offlineMedicalRecords;
                }
                List<String> diseaseList = Arrays.asList(rxInfo.getDisease().split(" "));
                List<OfflineMedicalRecordsDTO> recordList = offlineMedicalRecords.getData();
                if (CollectionUtil.isEmpty(diseaseList) || CollectionUtil.isEmpty(recordList)) {
                    return offlineMedicalRecords;
                }
                OfflineMedicalRecordsDTO topOfflineMedical = null;
                for (String disease : diseaseList) {
                    List<OfflineMedicalRecordsDTO> filterResult = recordList.stream().filter(r -> (Objects.nonNull(r.getDiagnosisDiseaseName()) && r.getDiagnosisDiseaseName().equals(disease))).collect(Collectors.toList());
                    if (CollectionUtil.isNotEmpty(filterResult)) {
                        topOfflineMedical = filterResult.get(0);
                        break;
                    }
                }
                if (Objects.nonNull(topOfflineMedical)) {
                    recordList.remove(topOfflineMedical);
                    recordList.add(0, topOfflineMedical);
                    offlineMedicalRecords.setData(recordList);
                }
            } catch (Throwable e) {
                log.error("AfterPreDiagorderServiceImpl->drugPageDiseaseList->error=", e);
                // 自定义报警
                Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_APPLY_PRESCRITION_DRUG_LIST_INFO_ERROR, System.currentTimeMillis(), String.format("查询开药门诊本次购药页面疾病列表异常, 异常信息=%s", JsonUtil.toJSONString(e)));
            }
            return offlineMedicalRecords;
        } catch (Throwable e) {
            log.error("AfterPreDiagorderServiceImpl->drugPageDiseaseList->error=", e);
            // 自定义报警
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_APPLY_PRESCRITION_DRUG_LIST_INFO_ERROR, System.currentTimeMillis(), String.format("查询开药门诊本次购药页面疾病列表异常, 异常信息=%s", JsonUtil.toJSONString(e)));
        }
        return null;
    }

    @Override
    public PrescriptionClinicSceneDTO getPrescriptionClinicScene(String userPin, Long doctorId) {
        log.info("AfterPreDiagorderServiceImpl->getPrescriptionClinicScene->userPin={}, doctorId={}", userPin, doctorId);
        PrescriptionClinicSceneDTO prescriptionClinicScene = new PrescriptionClinicSceneDTO();
        if (StringUtil.isEmpty(userPin) || Objects.isNull(doctorId)) {
            return prescriptionClinicScene;
        }
        Boolean judgeResult = this.judgeZeroPrescriptionClinicService(userPin, doctorId);

        // 产品要求屏蔽0元开药逻辑
        Boolean zeroLogicSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "zeroLogicSwitch", true);
        Boolean zeroLogicShield = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, "zeroLogicShieldDoctorIdList", doctorId.toString());

        if (Objects.nonNull(judgeResult) && judgeResult && zeroLogicSwitch && !zeroLogicShield) {
            prescriptionClinicScene.setBusinessScene(DoctorServiceCardSceneEnum.DIAG_AFTER_CENTER_ZERO_PRESCRIPTION_CLINIC.getScene());
        } else {
            prescriptionClinicScene.setBusinessScene(DoctorServiceCardSceneEnum.DIAG_AFTER_PRESCRIPTION_CLINIC.getScene());
        }
        return prescriptionClinicScene;
    }
    @Override
    public PrescriptionClinicSceneDTO getPrescriptionClinicSceneFass(Map map) {
        log.info("AfterPreDiagorderServiceImpl->getPrescriptionClinicSceneFass->map={}", map);
        Map param = new HashMap<String,Map>();
        param.put("map",map);
        PrescriptionClinicSceneDTO prescriptionClinicSceneDTO = (PrescriptionClinicSceneDTO)vegaService.getData("getPrescriptionClinicCardScene", param);
        log.info("AfterPreDiagorderServiceImpl->getPrescriptionClinicSceneFass vegaService.getData prescriptionClinicSceneDTO:{}",prescriptionClinicSceneDTO);
        return prescriptionClinicSceneDTO;
    }

    @Override
    public Boolean checkExistDiagAfter(Long doctorId, String userPin) {
        log.info("AfterPreDiagorderServiceImpl->checkExistDiagAfter->doctorId={}, userPin={}", doctorId, userPin);
        if (Objects.isNull(doctorId) || StringUtil.isBlank(userPin)) {
            return Boolean.FALSE;
        }
        try {
            QueryEsListParam queryEsListParam = new QueryEsListParam();
            queryEsListParam.setPageSize(1);
            queryEsListParam.setPageIndex(1);
            queryEsListParam.setDoctorId(doctorId);
            queryEsListParam.setUserPin(userPin);
            queryEsListParam.setDiagTypeList(Collections.singletonList(10001));
            Pagination<QueryDiagListDTO> diagInfoList = diagInfoQueryExportRpc.queryNethpDiagInfoList(queryEsListParam);
            if (Objects.nonNull(diagInfoList) && CollectionUtil.isNotEmpty(diagInfoList.getData())) {
                return Boolean.TRUE;
            }
        } catch (Exception e) {
            log.error("AfterPreDiagorderServiceImpl->checkExistDiagAfter->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.CHECK_EXIST_DIAG_AFTER_ERROR, System.currentTimeMillis(), String.format("校验是否存在诊后订单异常：traceId=%s, error= %s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return Boolean.FALSE;
    }

    @Override
    public DiagAfterCenterInfoDTO prescriptionClinicDoctorList(PrescriptionClinicDoctorListParam param) {
        log.info("AfterPreDiagorderServiceImpl -> prescriptionClinicDoctorList->param={}", JsonUtil.toJSONString(param));
        //如果没有登录(userPin为空),就查询openIds
        //如果已经登录了(userPin不为空),就查询openIds的返回,并删除不为userPin的医生关系列表
        List<WechatUserInfoDTO> appIdAneOpenIdList = this.getAllOpenId(param.getAppId(), param.getOpenId());
        if (CollectionUtils.isEmpty(appIdAneOpenIdList)) {
            log.info("AfterPreDiagorderServiceImpl->prescriptionClinicDoctorList->未查询到用户的openid,request:{}", JsonUtil.toJSONString(param));
            return null;
        }
        List<DiagRelationDTO> scanDoctorRelationByOpenIds = null;
        //如有没有登录,查询openIds
        //如果已经登录,查询openIds下,查询userPin为空的,和当前userPin的.(同理排除同一个unionId下,其他userPin的数据)
        if (StringUtils.isBlank(param.getUserPin())) {
            log.info("AfterPreDiagorderServiceImpl -> prescriptionClinicDoctorList 查询未登录扫码医生列表");
            scanDoctorRelationByOpenIds = this.getScanDoctorRelationByOpenIds(param.getTenantType(), appIdAneOpenIdList);
        } else {
            log.info("AfterPreDiagorderServiceImpl -> prescriptionClinicDoctorList 查询已登录扫码医生列表");
            scanDoctorRelationByOpenIds = this.getScanDoctorRelationByOpenIdsAndUserPin(param.getTenantType(), appIdAneOpenIdList, param.getUserPin());
        }

        if (CollectionUtils.isEmpty(scanDoctorRelationByOpenIds)) {
            log.info("AfterPreDiagorderServiceImpl->prescriptionClinicDoctorList->查询医生管理数据为空,request:{}", JsonUtil.toJSONString(param));
            return null;
        }
        Integer doctorNum = CollectionUtil.isEmpty(scanDoctorRelationByOpenIds) ? 0 : scanDoctorRelationByOpenIds.size();
        log.info("AfterPreDiagorderServiceImpl -> prescriptionClinicDoctorList 1-doctorNum={}", doctorNum);

        //获得所有doctorId
        Set<Long> doctorList = scanDoctorRelationByOpenIds.stream().map(DiagRelationDTO::getDoctorId).collect(Collectors.toSet());
        Map<Long, DiagRelationDTO> doctorDiagRelationMap = scanDoctorRelationByOpenIds.stream().collect(Collectors.toMap(DiagRelationDTO::getDoctorId, Function.identity()));
        if (MapUtils.isEmpty(doctorDiagRelationMap)) {
            log.error("AfterPreDiagorderServiceImpl -> prescriptionClinicDoctorList:buildDoctorDiagRelationMap 构建医患关系不存在");
            return null;
        }

        String config;
        if (StringUtils.isNotBlank(param.getTenantType())) {
            config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorListConfigConstants.DOCTOR_LIST_SCAN_FOLLOW_DOCTORS_TO_LOGGED+"_new", "");
        } else {
            //登录前的配置
            config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorListConfigConstants.DOCTOR_LIST_SCAN_FOLLOW_DOCTORS, "");
        }
        if (StringUtil.isBlank(config)) {
            log.error("AfterPreDiagorderServiceImpl -> prescriptionClinicDoctorList:config 医患框架DUCC配置为空={}", DoctorListConfigConstants.DOCTOR_LIST_SCAN_FOLLOW_DOCTORS);
            return null;
        }
        //依托医生列表框架获取医生信息
        DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        //放入数据
        doctorListSearchSuppor.setLogId(MDC.get(SystemConstant.RX_LOGID));
        doctorListSearchSuppor.setChannel(param.getChannel());
        doctorListSearchSuppor.setPin(param.getUserPin());
        doctorListSearchSuppor.getParamContext().put("doctorDiagRelationMap", doctorDiagRelationMap);
        doctorListSearchSuppor.getParamContext().put("tenantType", param.getTenantType());
        doctorListSearchSuppor.getParamContext().put("businessSource", param.getBusinessSource());
        doctorListSearchSuppor.getParamContext().put("appId", param.getAppId());
        doctorListSearchSuppor.getParamContext().put("channel", param.getChannel());
        doctorListSearchSuppor.getParamContext().put("openId", param.getOpenId());
        doctorListSearchSuppor.getParamContext().put("hy_entry", param.getHy_entry());

        List<DoctorListItemDTO> doctorListItemDTOList = doctorListService.queryDoctorListFrame(config, Lists.newArrayList(doctorList), null, doctorListSearchSuppor, null);
        if (CollectionUtil.isEmpty(doctorListItemDTOList)) {
            log.info("AfterPreDiagorderServiceImpl -> prescriptionClinicDoctorList 查扫码医生框架列表为空");
            return null;
        }
        log.info("AfterPreDiagorderServiceImpl -> prescriptionClinicDoctorList 2-doctorNum={}", doctorListItemDTOList.size());

        //拆分处方权和非处方权并排序
        DiagAfterCenterInfoDTO diagAfterCenterInfoDTO = this.splitSortDoctorListItemDTOList(doctorListItemDTOList);
        return diagAfterCenterInfoDTO;
    }

    /**
     * 封装方法:拆分处方权医生和非处方权医生并排序
     */
    private DiagAfterCenterInfoDTO splitSortDoctorListItemDTOList(List<DoctorListItemDTO> doctorListItemDTOList) {
        log.info("AfterPreDiagorderServiceImpl -> splitSortDoctorListItemDTOList start 拆分前扫码医生个数={}", doctorListItemDTOList.size());

        //初始化
        DiagAfterCenterInfoDTO diagAfterCenterInfoDTO = new DiagAfterCenterInfoDTO();

        //拆分与排序
        //处方权医生集合
//        List<DoctorListItemDTO> rxDoctorListItemDTOList = doctorListItemDTOList.stream().filter(item -> Integer.valueOf(1).equals(item.getOperationalOpenRxStatus())).sorted(Comparator.comparing(DoctorListItemDTO::getReportTime, Comparator.nullsLast(Date::compareTo))).collect(Collectors.toList());
        List<DoctorListItemDTO> rxDoctorListItemDTOList = doctorListItemDTOList.stream().filter(item -> Integer.valueOf(1).equals(item.getOperationalOpenRxStatus())).sorted(this::doctorSorted).collect(Collectors.toList());
        //非处方权医生集合
        List<DoctorListItemDTO> noRxDoctorListItemDTOList = doctorListItemDTOList.stream().filter(item -> !Integer.valueOf(1).equals(item.getOperationalOpenRxStatus())).sorted(this::doctorSorted).collect(Collectors.toList());

//        Collections.reverse(rxDoctorListItemDTOList);
//        Collections.reverse(noRxDoctorListItemDTOList);

        //数据转换
        List<DiagAfterCenterDoctorInfoDTO> rxDoctorList = this.convertDoctorListItemDTOList(rxDoctorListItemDTOList);
        List<DiagAfterCenterDoctorInfoDTO> noRxDoctorList = this.convertDoctorListItemDTOList(noRxDoctorListItemDTOList);

        //组装返回
        if (CollectionUtil.isNotEmpty(rxDoctorList)) {
            log.info("AfterPreDiagorderServiceImpl -> splitSortDoctorListItemDTOList 处方权医生个数={}", rxDoctorList.size());
            diagAfterCenterInfoDTO.setRxDoctorList(rxDoctorList);
        }
        if (CollectionUtil.isNotEmpty(noRxDoctorList)) {
            log.info("AfterPreDiagorderServiceImpl -> splitSortDoctorListItemDTOList 无处方权医生个数={}", noRxDoctorList.size());
            diagAfterCenterInfoDTO.setNoRxDoctorList(noRxDoctorList);
        }
        diagAfterCenterInfoDTO.setDoctorNum(doctorListItemDTOList.size());
        return diagAfterCenterInfoDTO;
    }



    /**
     * 私人医生按时间排序置顶
     * @param o1
     * @param o2
     * @return
     */
    private int doctorSorted(DoctorListItemDTO o1,DoctorListItemDTO o2){
        Map<String, Object> extendInfo = o1.getExtendInfo();
        Map<String, Object> extendInfo2 = o2.getExtendInfo();
        boolean o1Private = MapUtils.isNotEmpty(extendInfo) && (Boolean) extendInfo.get("isPrivateDoctor");
        boolean o2Private = MapUtils.isNotEmpty(extendInfo2) && (Boolean) extendInfo2.get("isPrivateDoctor");
        // 都是私人医生时按照时间倒序
        if (o1Private && o2Private) {
            return ((Date)extendInfo2.get("createTime")).compareTo((Date)extendInfo.get("createTime"));
        } else if (o1Private) {
            return -1;
        } else if (o2Private) {
            return 1;
        } else if (Objects.isNull(o1.getReportTime()) && Objects.isNull(o2.getReportTime())) {
            return 0;
        } else if (Objects.isNull(o1.getReportTime())) {
            return 1;
        } else if (Objects.isNull(o2.getReportTime())) {
            return -1;
        } else {
            return o2.getReportTime().compareTo(o1.getReportTime());
        }
    }

    /**
     * 封装方法:诊后问诊医生列表转换
     */
    private List<DiagAfterCenterDoctorInfoDTO> convertDoctorListItemDTOList(List<DoctorListItemDTO> sourceList) {
        if (CollectionUtil.isEmpty(sourceList)) {
            return null;
        }
        List<DiagAfterCenterDoctorInfoDTO> targetList = new ArrayList<>();
        for (DoctorListItemDTO source : sourceList) {
            DiagAfterCenterDoctorInfoDTO target = this.convertDoctorListItemDTO(source);
            if (null != target) {
                targetList.add(target);
            }
        }
        return targetList;
    }

    /**
     * 封装方法:DoctorListItemDTO 2 DiagAfterCenterDoctorInfoDTO
     */
    private DiagAfterCenterDoctorInfoDTO convertDoctorListItemDTO(DoctorListItemDTO source) {
        if (null == source) {
            return null;
        }
        DiagAfterCenterDoctorInfoDTO target = new DiagAfterCenterDoctorInfoDTO();
        target.setDoctorId(source.getDoctorId());
        target.setDoctorInfo(source.getDoctorInfo());
        target.setHospitalInfo(source.getHospitalInfo());
        target.setPriceDiscountsVolunteerDiag(source.getPriceDiscountsVolunteerDiag());
        target.setServiceList(source.getServiceList());
        target.setDoctorButtonInfoDTO(source.getDoctorButtonInfoDTO());
        target.setReportStatus(source.getReportStatus());
        target.setDoctorServiceInfo(source.getDoctorServiceInfo());
        target.setExtendInfo(source.getExtendInfo());
        target.setReportStatusPicUrl(source.getReportStatusPicUrl());
        return target;
    }

    @Override
    @JProfiler(jKey = "AfterPreDiagorderServiceImpl.judgePrescriptionClinicReportRelation", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PrescriptionClinicReportRelationDTO judgePrescriptionClinicReportRelation(String patientPin, Long doctorId) {
        log.info("AfterPreDiagorderServiceImpl->judgePrescriptionClinicReportRelation->patientPin={}, doctorId={}", patientPin, doctorId);
        PrescriptionClinicReportRelationDTO prescriptionClinicReportRelation = new PrescriptionClinicReportRelationDTO();
        try {
            if (StringUtil.isEmpty(patientPin) || Objects.isNull(doctorId)) {
                log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicReportRelation->param error");
                return null;
            }
            //查询医患是否存在诊后报道问诊单
            List<Map<String, Object>> diagAfterInfos = this.queryDiagAfterOrder(patientPin, doctorId);
            if (CollectionUtil.isEmpty(diagAfterInfos)) {
                return null;
            }
            //查询诊后报道问诊单是否已经删除
            Map<String, Object> diagAfterInfo = diagAfterInfos.get(0);
            if (MapUtils.isNotEmpty(diagAfterInfo) && Objects.nonNull(diagAfterInfo.get("patientId"))) {
                //问诊单信息
                DiagInfoDTO diagInfoDTO = JsonUtil.parseObject(JsonUtil.toJSONString(diagAfterInfo), DiagInfoDTO.class);
                prescriptionClinicReportRelation.setDiagInfoDTO(diagInfoDTO);

                PatientInfoParam patientInfoParam = new PatientInfoParam();
                patientInfoParam.setPatientId(Long.parseLong(diagAfterInfo.get("patientId").toString()));
                patientInfoParam.setUserPin(patientPin);
                patientInfoParam.setTenantId("8888");
                PatientInfoDTO patientInfo = patientInfoExportServiceRpc.queryPatientInfo(patientInfoParam);
                if (Objects.nonNull(patientInfo)) {
                    prescriptionClinicReportRelation.setPatientInfoDTO(patientInfo);
                    return prescriptionClinicReportRelation;
                }
                log.info("AfterPreDiagorderServiceImpl->judgePrescriptionClinicReportRelation->patient is delete");
            }
        } catch (Exception e) {
            log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicReportRelation->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.JUDGE_PRESCRIPTION_CLINIC_REPORT_RELATION, String.format("判断开药门诊报道关系方法异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        log.info("AfterPreDiagorderServiceImpl->judgePrescriptionClinicReportRelation->result is null");
        return null;
    }

    @Override
    @JProfiler(jKey = "AfterPreDiagorderServiceImpl.judgePrescriptionClinicService", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean judgePrescriptionClinicService(String patientPin, Long doctorId) {
        log.info("AfterPreDiagorderServiceImpl->judgePrescriptionClinicService->patientPin={}, doctorId={}", patientPin, doctorId);
        try {
            if (Objects.isNull(doctorId)) {
                log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicService->doctorId is null");
                return false;
            }
            //查询医生主页获取开药门诊服务
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
            doctorDetailClientParam.setDoctorId(doctorId);
            DoctorInfoDetailClientDTO doctorInfoDetailClient = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
            if (Objects.isNull(doctorInfoDetailClient)) {
                log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicService->doctorInfo is null");
                return false;
            }
            if (CollectionUtil.isNotEmpty(doctorInfoDetailClient.getDoctorServiceInfoClientDTO())) {
                List<DoctorServiceInfoClientDTO> filterResult = doctorInfoDetailClient.getDoctorServiceInfoClientDTO().stream()
                        .filter(doctorServiceInfo -> (SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(doctorServiceInfo.getSceneCode()) && DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorServiceInfo.getOnSellStatus())))
                        .collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(filterResult)) {
                    return true;
                }
            }
            //查询有没有0元开药门诊服务（有处方权默认开通此服务）
            boolean judgeRxStatus = Objects.nonNull(doctorInfoDetailClient.getOperationalOpenRxStatus()) && doctorInfoDetailClient.getOperationalOpenRxStatus() == 1;
            if (!judgeRxStatus) {
                log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicService->not rx");
                return false;
            }
            // 如果没有患者pin，则是未登陆场景，只判断是否开通0元开药门诊服务即可，不需要是否为首单逻辑
            if (StringUtil.isEmpty(patientPin)) {
                log.info("AfterPreDiagorderServiceImpl->judgePrescriptionClinicService->not login");
                return true;
            }
            //查询有没有下过开药门诊的单子(付费和0元开药门诊)
            List<Map<String, Object>> diagInfoList = this.queryDiagOrderByScene(patientPin, doctorId, Lists.newArrayList(294, 388));
            if (CollectionUtil.isEmpty(diagInfoList)) {
                return true;
            }
        } catch (Exception e) {
            log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicService->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.JUDGE_PRESCRIPTION_CLINIC_SERVICE, String.format("判断是否开通开药门诊服务方法异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        log.info("AfterPreDiagorderServiceImpl->judgePrescriptionClinicService->result is false");
        return false;
    }

    @Override
    public Boolean judgePrescriptionClinicServiceAndRelation(String patientPin, Long doctorId) {
        log.info("AfterPreDiagorderServiceImpl->judgePrescriptionClinicServiceAndRelation->patientPin={}, doctorId={}", patientPin, doctorId);
        try {
            if (Objects.isNull(doctorId) || Objects.isNull(patientPin)) {
                log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicServiceAndRelation->doctorId or patientPin is null");
                return false;
            }
            // 判断医患是否有报道关系
            List<Map<String, Object>> diagAfterOrder = this.queryDiagAfterOrder(patientPin, doctorId);
            if (CollectionUtil.isEmpty(diagAfterOrder)) {
                return false;
            }

            //查询医生主页获取开药门诊服务
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
            doctorDetailClientParam.setDoctorId(doctorId);
            DoctorInfoDetailClientDTO doctorInfoDetailClient = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
            if (Objects.isNull(doctorInfoDetailClient)) {
                log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicServiceAndRelation->doctorinfo is null");
                return false;
            }
            if (CollectionUtil.isNotEmpty(doctorInfoDetailClient.getDoctorServiceInfoClientDTO())) {
                List<DoctorServiceInfoClientDTO> filterResult = doctorInfoDetailClient.getDoctorServiceInfoClientDTO().stream()
                        .filter(doctorServiceInfo -> (SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(doctorServiceInfo.getSceneCode()) && DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorServiceInfo.getOnSellStatus())))
                        .collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(filterResult)) {
                    return true;
                }
            }
            //查询有没有0元开药门诊服务（有处方权默认开通此服务）
            boolean judgeRxStatus = Objects.nonNull(doctorInfoDetailClient.getOperationalOpenRxStatus()) && doctorInfoDetailClient.getOperationalOpenRxStatus() == 1;
            if (!judgeRxStatus) {
                log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicServiceAndRelation->not rx");
                return false;
            }
            //查询有没有下过开药门诊的单子(付费和0元开药门诊)
            List<Map<String, Object>> diagInfoList = this.queryDiagOrderByScene(patientPin, doctorId, Lists.newArrayList(294, 388));
            if (CollectionUtil.isEmpty(diagInfoList)) {
                return true;
            }
        } catch (Exception e) {
            log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicServiceAndRelation->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.JUDGE_PRESCRIPTION_CLINIC_SERVICE, String.format("判断是否开通开药门诊服务方法异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        log.info("AfterPreDiagorderServiceImpl->judgePrescriptionClinicServiceAndRelation->result is false");
        return false;
    }

    @Override
    public Boolean judgePrescriptionClinicShow(String patientPin, Long doctorId) {
        log.info("AfterPreDiagorderServiceImpl->judgePrescriptionClinicShow->patientPin={}, doctorId={}", patientPin, doctorId);
        try {
            if (Objects.isNull(doctorId) || Objects.isNull(patientPin)) {
                log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicShow->doctorId or patientPin is null");
                return false;
            }
            // 判断医患是否有报道关系
            List<Map<String, Object>> diagAfterOrder = this.queryDiagAfterOrder(patientPin, doctorId);
            if (CollectionUtil.isEmpty(diagAfterOrder)) {
                return false;
            }
            //查询医生主页获取开药门诊服务
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
            doctorDetailClientParam.setDoctorId(doctorId);
            DoctorInfoDetailClientDTO doctorInfoDetailClient = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
            if (Objects.isNull(doctorInfoDetailClient)) {
                log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicShow->doctorinfo is null");
                return false;
            }
            if (CollectionUtil.isNotEmpty(doctorInfoDetailClient.getDoctorServiceInfoClientDTO())) {
                List<DoctorServiceInfoClientDTO> filterResult = doctorInfoDetailClient.getDoctorServiceInfoClientDTO().stream()
                        .filter(doctorServiceInfo -> (SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(doctorServiceInfo.getSceneCode()) && DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorServiceInfo.getOnSellStatus())))
                        .collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(filterResult)) {
                    log.info("AfterPreDiagorderServiceImpl->judgePrescriptionClinicShow->judgePrescriptionClinicShow is true");
                    return true;
                }
            }
        } catch (Exception e) {
            log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicShow->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.JUDGE_PRESCRIPTION_CLINIC_SERVICE, String.format("判断是否展示开药门诊服务方法异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        log.info("AfterPreDiagorderServiceImpl->judgePrescriptionClinicShow->result is false");
        return false;
    }

    @Override
    @JProfiler(jKey = "AfterPreDiagorderServiceImpl.batchJudgePrescriptionClinicService", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<Long, Boolean> batchJudgePrescriptionClinicService(String patientPin, List<Long> doctorIdList) {
        log.info("AfterPreDiagorderServiceImpl->batchJudgePrescriptionClinicService->patientPin={}, doctorIdList={}", patientPin, JsonUtil.toJSONString(doctorIdList));
        ConcurrentHashMap<Long, Boolean> result = new ConcurrentHashMap<>();
        try {
            if (CollectionUtil.isEmpty(doctorIdList)) {
                log.error("AfterPreDiagorderServiceImpl->batchJudgePrescriptionClinicService->doctorIdList is null");
                return result;
            }
            List<DoctorInfoClientDTO> doctorInfoClients = doctorSearchRpc.queryDoctorInfoByIdsForEs(doctorIdList, -1, -1, TenantTypeRelationEnum.JD_JD.getCode());
            if (CollectionUtil.isEmpty(doctorInfoClients)) {
                return result;
            }
            Boolean logicSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "judgeOpenService_switch", true);
            Collection<Future<Map<Long, Boolean>>> futures = new ArrayList<>();
            for (DoctorInfoClientDTO doctorInfo : doctorInfoClients) {
                if (logicSwitch) {
                    Future<Map<Long, Boolean>> futureResult = queryPrescriptionClinicService.judgeOpenServiceNew(patientPin, doctorInfo);
                    futures.add(futureResult);
                } else {
                    Future<Map<Long, Boolean>> futureResult = queryPrescriptionClinicService.judgeOpenService(patientPin, doctorInfo);
                    futures.add(futureResult);
                }
            }
            for (Future<Map<Long, Boolean>> future : futures) {
                try {
                    result.putAll(future.get(1, TimeUnit.SECONDS));
                } catch (Exception e) {
                    log.error("AfterPreDiagorderServiceImpl-->batchJudgePrescriptionClinicService->future.get", e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.JUDGE_PRESCRIPTION_CLINIC_SERVICE, String.format("批量判断是否开通开药门诊服务多线程处理异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
                }
            }
        } catch (Exception e) {
            log.error("AfterPreDiagorderServiceImpl->batchJudgePrescriptionClinicService->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.JUDGE_PRESCRIPTION_CLINIC_SERVICE, String.format("批量判断是否开通开药门诊服务方法异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        log.info("AfterPreDiagorderServiceImpl->batchJudgePrescriptionClinicService->result={}", JsonUtil.toJSONString(result));
        return result;
    }

    @Override
    @JProfiler(jKey = "AfterPreDiagorderServiceImpl.judgeZeroPrescriptionClinicService", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean judgeZeroPrescriptionClinicService(String patientPin, Long doctorId) {
        log.info("AfterPreDiagorderServiceImpl->judgeZeroPrescriptionClinicService->patientPin={}, doctorId={}", patientPin, doctorId);
        try {
            if (Objects.isNull(doctorId)) {
                log.error("AfterPreDiagorderServiceImpl->judgeZeroPrescriptionClinicService->doctorId is null");
                return false;
            }
            //查询医生主页获取开药门诊服务
            DoctorBaseDTO doctorBase = doctorInfoForSearchExportServiceRpc.queryDoctorInfoByDoctorId(doctorId);
            if (Objects.isNull(doctorBase)) {
                return false;
            }
            //查询有没有0元开药门诊服务（有处方权默认开通此服务）
            Boolean judgeService = Objects.nonNull(doctorBase.getOperationalOpenRxStatus()) && doctorBase.getOperationalOpenRxStatus() == 1;
            if (!judgeService) {
                return false;
            }
            //查询有没有下过开药门诊的单子
            List<Map<String, Object>> diagInfoList = this.queryDiagOrderByScene(patientPin, doctorId, Lists.newArrayList(294, 388));
            if (CollectionUtil.isEmpty(diagInfoList)) {
                return true;
            }
        } catch (Exception e) {
            log.error("AfterPreDiagorderServiceImpl->judgeZeroPrescriptionClinicService->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.JUDGE_ZERO_PRESCRIPTION_CLINIC_SERVICE, String.format("判断是否开通0元开药门诊服务方法异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        log.info("AfterPreDiagorderServiceImpl->judgeZeroPrescriptionClinicService->result is false");
        return false;
    }

    @Override
    public List<Map<String, Object>> queryDiagOrderByScene(String patientPin, Long doctorId, List<Integer> businessScenes) {
        log.info("AfterPreDiagorderServiceImpl->queryDiagOrderByScene->patientPin={}, doctorId={}, businessScenes={}", patientPin, doctorId, JsonUtil.toJSONString(businessScenes));
        List<Map<String, Object>> diagInfoList = null;
        try {
            Map<String, Object> extraParam = Maps.newHashMapWithExpectedSize(8);
            extraParam.put("businessSceneList", businessScenes);
            QueryDoctorPatientDiagParam param = new QueryDoctorPatientDiagParam();
            param.setUserPin(patientPin);
            param.setDoctorId(doctorId);
            param.setExtraParams(extraParam);
            param.setType(4);
            diagInfoList = doctorPatientExportRpc.queryDiagInfoList(param);
        } catch (Exception e) {
            log.error("AfterPreDiagorderServiceImpl->queryDiagOrderByScene->error=", e);
        }
        return diagInfoList;
    }

    /**
     * 查询诊后问诊单信息
     *
     * @param patientPin 患者pin
     * @param doctorId   医生id
     * @return 诊后问诊单信息
     */
    @AngelEyeInvoker(description = "查询诊后问诊单信息", paraDesc = "patientPin#doctorId")
    @Override
    public List<Map<String, Object>> queryDiagAfterOrder(String patientPin, Long doctorId) {
        log.info("AfterPreDiagorderServiceImpl->queryDiagAfterOrder->patientPin={}, doctorId={}", patientPin, doctorId);
        List<Map<String, Object>> diagInfoList = null;
        try {
            diagInfoList = doctorPatientExportRpc.queryDiagAfterOrder(patientPin, doctorId);
        } catch (Exception e) {
            log.error("AfterPreDiagorderServiceImpl->queryDiagAfterOrder->error=", e);
        }
        return diagInfoList;
    }

    /**
     * 诊后去开药url跳转：根据openId跳转不同页面url接口
     *
     * @param skipAfterDiagUrlParam
     * @return skipAfterDiagUrl
     */
    @Override
    public String skipAfterDiagUrl(SkipAfterDiagUrlParam skipAfterDiagUrlParam) {
        //获取扫码医生信息
        log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl openId={}", skipAfterDiagUrlParam.getOpenId());
        List<WechatUserInfoDTO> appIdAneOpenIdList = this.getAllOpenId(skipAfterDiagUrlParam.getAppId(), skipAfterDiagUrlParam.getOpenId());
        if (CollectionUtils.isEmpty(appIdAneOpenIdList)) {
            log.info("AfterPreDiagorderServiceImpl->prescriptionClinicDoctorList|未查询到用户的openid,skipAfterDiagUrlParam:{}", JsonUtil.toJSONString(skipAfterDiagUrlParam));
            return null;
        }
        List<DiagRelationDTO> scanDoctorRelationByOpenIds;
        //如有没有登录,查询openIds
        //如果已经登录,查询openIds下,查询userPin为空的,和当前userPin的.(同理排除同一个unionId下,其他userPin的数据)
        if (StringUtils.isBlank(skipAfterDiagUrlParam.getUserPin())) {
            log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl 查询未登录扫码医生列表");
            scanDoctorRelationByOpenIds = this.getScanDoctorRelationByOpenIds(skipAfterDiagUrlParam.getTenantType(), appIdAneOpenIdList);
        } else {
            log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl 查询已登录扫码医生列表");
            scanDoctorRelationByOpenIds = this.getScanDoctorRelationByOpenIdsAndUserPin(skipAfterDiagUrlParam.getTenantType(), appIdAneOpenIdList, skipAfterDiagUrlParam.getUserPin());
        }
        Integer doctorNum = CollectionUtil.isEmpty(scanDoctorRelationByOpenIds) ? 0 : scanDoctorRelationByOpenIds.size();
        log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl doctorNum={}", doctorNum);
        String skipUrl = "";
        if (doctorNum != 1) {
            //医生列表页面
            log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl 查有多个扫码医生，跳转医生列表页");
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("businessSource", DiagAfterBusinessSourceEnum.PRESCRIPTION_CLINIC.getType());
            paramMap.put("appId", skipAfterDiagUrlParam.getAppId());
            paramMap.put("openId", skipAfterDiagUrlParam.getOpenId());
            paramMap.put("doctorId", "");
            paramMap.put("userPin", skipAfterDiagUrlParam.getUserPin());
            paramMap.put("tenantType", skipAfterDiagUrlParam.getTenantType());
            paramMap.put("hy_entry", skipAfterDiagUrlParam.getHy_entry());
            skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_1.getId());
            skipUrl = getAbBaseUrl(skipUrl, skipAfterDiagUrlParam.getUserPin(), paramMap);
            return skipUrl;
        }

        //获得所有doctorId
        Set<Long> doctorList = scanDoctorRelationByOpenIds.stream().map(DiagRelationDTO::getDoctorId).collect(Collectors.toSet());
        Map<Long, DiagRelationDTO> doctorDiagRelationMap = scanDoctorRelationByOpenIds.stream().collect(Collectors.toMap(DiagRelationDTO::getDoctorId, Function.identity()));
        log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl -> doctorDiagRelationMap={}", JsonUtil.toJSONString(doctorDiagRelationMap));
        if (null == doctorDiagRelationMap || doctorDiagRelationMap.size() == 0) {
            log.error("AfterPreDiagorderServiceImpl -> prescriptionClinicDoctorList:buildDoctorDiagRelationMap 构建医患关系不存在");
            return null;
        }

        //仅一个医生时
        List<Long> doctorIdList = Lists.newArrayList(doctorList);
        log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl 查仅一个扫码医生，进一步跳转逻辑处理");
        String patientPin = this.getPatientPinByParam(skipAfterDiagUrlParam);
        log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl patientPin={}", patientPin);
        Long doctorId = doctorIdList.get(0);
        log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl doctorId={}", doctorId);

        // 医药合作的医生跳转
        try{
            DoctorActivityParam doctorActivityParam = new DoctorActivityParam();
            doctorActivityParam.setDoctorId(doctorId);
            DoctorActivityDTO doctorActivityDTO = medicalRecordActivityExportRpc.queryDoctorActivityByDoc(doctorActivityParam);
            if(doctorActivityDTO != null){
                log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl activityUrl={}", doctorActivityDTO.getActivityUrl());
                String url = "pages/jump/secondjump/index?encode_url=" + URLEncoder.encode(doctorActivityDTO.getActivityUrl(), StandardCharsets.UTF_8.toString());
                url = "/pages/login/transfer/transfer?path=" + URLEncoder.encode(url, StandardCharsets.UTF_8.toString())+"&appId=wx91d27dbf599dff74&needLogin=0";
                return url;
            }
        }catch (Exception e){
            log.error("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl 医药合作的医生跳转:", e);
        }

        //判断医生是否有报到关系
        DiagRelationDTO diagRelationDTO = doctorDiagRelationMap.get(doctorId);
        //Boolean haveRelationFlag = null != diagRelationDTO && null != diagRelationDTO.getDiagId() && diagRelationDTO.getDiagId().equals(10001L);
        boolean haveRelationFlag = null != diagRelationDTO && ReportStatusEnum.REPORT_STATUS_3.getCode().equals(diagRelationDTO.getReportStatus());
        log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl haveRelationFlag={}", haveRelationFlag);

        //判断医生是否开通开药问诊服务
        Boolean openFlag;
        Boolean logicSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "judgeOpenService_switch", true);
        if (logicSwitch) {
            openFlag = this.judgePrescriptionClinicServiceNew(patientPin, doctorId);
        } else {
            openFlag = this.judgePrescriptionClinicService(patientPin, doctorId);
        }
        log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl openFlag={}", openFlag);

        //判断逻辑跳转
        if (haveRelationFlag && openFlag) {
            //跳转患者侧(souce=患者)，小程序原生医生诊室页
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("appId", skipAfterDiagUrlParam.getAppId());
            paramMap.put("businessSource", DiagAfterBusinessSourceEnum.MEDICAL_RECORD_AUDIT.getType());
            paramMap.put("openId", skipAfterDiagUrlParam.getOpenId());
            paramMap.put("doctorId", doctorId);
            paramMap.put("userPin", skipAfterDiagUrlParam.getUserPin());
            paramMap.put("tenantType", skipAfterDiagUrlParam.getTenantType());
            paramMap.put("hy_entry", skipAfterDiagUrlParam.getHy_entry());
            skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
            return skipUrl;
        }
        if (haveRelationFlag && !openFlag) {
            //跳转医生侧(souce=医生)，小程序原生医生诊室页
            log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl 查有医患关系且未开通服务，跳转[医生侧]医生诊室页");
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("appId", skipAfterDiagUrlParam.getAppId());
            paramMap.put("businessSource", DiagAfterBusinessSourceEnum.MEDICAL_RECORD_AUDIT.getType());
            paramMap.put("openId", skipAfterDiagUrlParam.getOpenId());
            paramMap.put("doctorId", doctorId);
            paramMap.put("userPin", skipAfterDiagUrlParam.getUserPin());
            paramMap.put("tenantType", skipAfterDiagUrlParam.getTenantType());
            paramMap.put("hy_entry", skipAfterDiagUrlParam.getHy_entry());
            skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
            return skipUrl;
        }
        if (!haveRelationFlag && openFlag) {
            //跳转患者侧(souce=患者)，小程序原生医生诊室页
            log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl 查无医患关系且开通服务，跳转[患者侧]医生诊室页");
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("appId", skipAfterDiagUrlParam.getAppId());
            paramMap.put("businessSource", DiagAfterBusinessSourceEnum.MEDICAL_RECORD_AUDIT.getType());
            paramMap.put("openId", skipAfterDiagUrlParam.getOpenId());
            paramMap.put("doctorId", doctorId);
            paramMap.put("userPin", skipAfterDiagUrlParam.getUserPin());
            paramMap.put("tenantType", skipAfterDiagUrlParam.getTenantType());
            paramMap.put("hy_entry", skipAfterDiagUrlParam.getHy_entry());
            skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_6.getId());
            return skipUrl;
        }
        if (!haveRelationFlag && !openFlag) {
            //跳转医生侧(souce=医生)，小程序原生医生诊室页
            log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl 查无医患关系且无开通服务，跳转[医生侧]医生诊室页");
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("appId", skipAfterDiagUrlParam.getAppId());
            paramMap.put("businessSource", DiagAfterBusinessSourceEnum.MEDICAL_RECORD_AUDIT.getType());
            paramMap.put("openId", skipAfterDiagUrlParam.getOpenId());
            paramMap.put("doctorId", doctorId);
            paramMap.put("userPin", skipAfterDiagUrlParam.getUserPin());
            paramMap.put("tenantType", skipAfterDiagUrlParam.getTenantType());
            paramMap.put("hy_entry", skipAfterDiagUrlParam.getHy_entry());
            skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_6.getId());
            return skipUrl;
        }
        log.info("AfterPreDiagorderServiceImpl -> skipAfterDiagUrl 查无适配场景");
        return null;
    }

    private Boolean judgePrescriptionClinicServiceNew(String patientPin, Long doctorId) {
        log.info("AfterPreDiagorderServiceImpl->judgePrescriptionClinicServiceNew->patientPin={}, doctorId={}", patientPin, doctorId);
        try {
            if (Objects.isNull(doctorId)) {
                log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicServiceNew->doctorId is null");
                return false;
            }
            //查询医生主页获取开药门诊服务
            DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
            doctorDetailClientParam.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
            doctorDetailClientParam.setDoctorId(doctorId);
            DoctorInfoDetailClientDTO doctorInfoDetailClient = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
            if (Objects.isNull(doctorInfoDetailClient)) {
                log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicServiceNew->doctorInfo is null");
                return false;
            }
            if (CollectionUtil.isNotEmpty(doctorInfoDetailClient.getDoctorServiceInfoClientDTO())) {
                List<DoctorServiceInfoClientDTO> filterResult = doctorInfoDetailClient.getDoctorServiceInfoClientDTO().stream()
                        .filter(doctorServiceInfo -> (SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(doctorServiceInfo.getSceneCode()) && DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorServiceInfo.getOnSellStatus())))
                        .collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(filterResult)) {
                    return true;
                }
            }
        } catch (Exception e) {
            log.error("AfterPreDiagorderServiceImpl->judgePrescriptionClinicServiceNew->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.JUDGE_PRESCRIPTION_CLINIC_SERVICE, String.format("判断是否开通开药门诊服务new方法异常，logid=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        log.info("AfterPreDiagorderServiceImpl->judgePrescriptionClinicServiceNew->result is false");
        return false;
    }

    /**
     * 诊后：小程序登录跳转链接
     *
     * @param skipAuthAfterDiagUrlParam
     */
    @Override
    public String skipAuthAfterDiagUrl(SkipAuthAfterDiagUrlParam skipAuthAfterDiagUrlParam) {
        //仅一个医生时
        String patientPin = skipAuthAfterDiagUrlParam.getUserPin();
        log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl patientPin={}", patientPin);
        Long doctorId = skipAuthAfterDiagUrlParam.getDoctorId();
        log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl doctorId={}", doctorId);

        //判断医生是否有报到关系
        PrescriptionClinicReportRelationDTO clinicReportRelationDTO = this.judgePrescriptionClinicReportRelation(patientPin, doctorId);
        log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl 获取医患关系及问诊单信息, clinicReportRelationDTO={}", JsonUtil.toJSONString(clinicReportRelationDTO));
        Boolean haveRelationFlag = null != clinicReportRelationDTO && null != clinicReportRelationDTO.getPatientInfoDTO();
        log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl haveRelationFlag={}", haveRelationFlag);
        //判断是否有就诊人信息和实名信息
        PatientInfoDTO patientInfoDTO = null != clinicReportRelationDTO ? clinicReportRelationDTO.getPatientInfoDTO() : null;
        String skipUrl = "";
        Boolean havePatientFlag = null != patientInfoDTO;
        log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl havePatientFlag={}", havePatientFlag);
        Boolean realNameFlag;
        if (!havePatientFlag) {
            //开药门诊-添加就诊人||就诊人选择";
            log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl 查无就诊人信息，跳转到就诊人链接");
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("businessSource", skipAuthAfterDiagUrlParam.getBusinessSource());
            paramMap.put("openId", skipAuthAfterDiagUrlParam.getOpenId());
            paramMap.put("doctorId", doctorId);
            paramMap.put("userPin", skipAuthAfterDiagUrlParam.getUserPin());
            paramMap.put("tenantType", skipAuthAfterDiagUrlParam.getTenantType());
            paramMap.put("hy_entry", skipAuthAfterDiagUrlParam.getHy_entry());
            skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_10.getId());
            return skipUrl;
        }

        //有就诊人
        realNameFlag = null == patientInfoDTO.getVerifyStatus() ? Boolean.FALSE : patientInfoDTO.getVerifyStatus().equals(3);
        log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl realNameFlag={}", realNameFlag);
        if (haveRelationFlag && !realNameFlag) {
            log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl 有医患关系，无实名认证信息，跳转到实名认证页");
            //跳转实名认证页
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("businessSource", skipAuthAfterDiagUrlParam.getBusinessSource());
            paramMap.put("openId", skipAuthAfterDiagUrlParam.getOpenId());
            paramMap.put("doctorId", doctorId);
            paramMap.put("userPin", skipAuthAfterDiagUrlParam.getUserPin());
            paramMap.put("tenantType", skipAuthAfterDiagUrlParam.getTenantType());
            paramMap.put("hy_entry", skipAuthAfterDiagUrlParam.getHy_entry());
            skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_8.getId());
            return skipUrl;
        }

        //查询是否存在正在进行的问诊单
        DiagInfoDTO diagInfoDTO = this.getUnderInquireDiag(patientPin, doctorId);
        if (null != diagInfoDTO) {
            log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl 存在正在进行的问诊单，跳转");
            log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl diagInfoDTO={}", JsonUtil.toJSONString(diagInfoDTO));

            if(PayStatusEnum.WAIT_PAY.getPayStatus().equals(diagInfoDTO.getPayStatus())){
                //如果是待支付,跳 问诊单列表
                Map<String, Object> paramMap = new HashMap();
                String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_16.getId());
                log.info("AfterPreDiagorderServiceImpl->skipAuthAfterDiagUrl|有进行待支付订单:{}", baseUrl);
                return baseUrl;
            }

            //跳转正在进行的问诊单页面
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("businessSource", skipAuthAfterDiagUrlParam.getBusinessSource());
            paramMap.put("diagId", diagInfoDTO.getPlatformDiagId());
            paramMap.put("openId", skipAuthAfterDiagUrlParam.getOpenId());
            paramMap.put("doctorId", doctorId);
            paramMap.put("userPin", skipAuthAfterDiagUrlParam.getUserPin());
            paramMap.put("tenantType", skipAuthAfterDiagUrlParam.getTenantType());
            paramMap.put("hy_entry", skipAuthAfterDiagUrlParam.getHy_entry());
            skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_14.getId());
            return skipUrl;
        }

        //判断是否存在追问包
        String doctorPin = this.getDoctorPinByDoctorId(skipAuthAfterDiagUrlParam.getTenantType(), doctorId);
        PatientRelationBaseDTO lastPatientRelationBaseDTO = this.getLastPatientRelationBaseDTO(skipAuthAfterDiagUrlParam.getTenantType(), patientInfoDTO.getPatientId(), doctorPin);
        Long diagId;
        if (lastPatientRelationBaseDTO != null) {
            //批量查询订单信息,获得sid
            List<Map<String, Object>> maps = diagDetailInfoRpc.queryDiagInfoListByDiagIds(Lists.newArrayList(lastPatientRelationBaseDTO.getDiagId()));
            if (CollectionUtils.isEmpty(maps)) {
                log.info("AfterPreDiagorderServiceImpl->skipAuthAfterDiagUrl->返回订单信息为空,,diagIds:{}", lastPatientRelationBaseDTO.getDiagId());
                Map<String, Object> paramMap = new HashMap<>();
                paramMap.put("businessSource", skipAuthAfterDiagUrlParam.getBusinessSource());
                paramMap.put("appId", skipAuthAfterDiagUrlParam.getAppId());
                paramMap.put("openId", skipAuthAfterDiagUrlParam.getOpenId());
                paramMap.put("doctorId", doctorId);
                paramMap.put("userPin", skipAuthAfterDiagUrlParam.getUserPin());
                paramMap.put("tenantType", skipAuthAfterDiagUrlParam.getTenantType());
                paramMap.put("hy_entry", skipAuthAfterDiagUrlParam.getHy_entry());
                skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
                return skipUrl;
            }
            diagId = lastPatientRelationBaseDTO.getDiagId();

            //通过sid查询追问包次数,优先使用gid, 然后使用sid
            String sessionId = null;
            Map<String, Object> objectMap = maps.get(0);


            if (Objects.nonNull(objectMap.get("innerBusinessData"))) {
                JSONObject jsonObject = JsonUtil.parseObject(String.valueOf(objectMap.get("innerBusinessData")));
                // 以gid为准
                if (Objects.nonNull(jsonObject) && Objects.nonNull(jsonObject.get("gid"))) {
                    sessionId = jsonObject.get("gid").toString();
                } else if (Objects.nonNull(jsonObject) && Objects.nonNull(jsonObject.get("sid"))) {
                    sessionId = jsonObject.get("sid").toString();
                }
            }

            if (Objects.nonNull(sessionId)) {
                log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl sessionId={}", sessionId);
                RightsPackageDTO rightsPackageDTO = new RightsPackageDTO();
                rightsPackageDTO.setSid(sessionId);
                rightsPackageDTO.setTenantType(skipAuthAfterDiagUrlParam.getTenantType());
                FollowUpPackageDTO followUpPackageRestInfo = rightsPackageExportRpc.getFollowUpPackageRestInfo(rightsPackageDTO);
                if (null != followUpPackageRestInfo) {
                    log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl 存在追问包信息 followUpPackageRestInfo={}", JsonUtil.toJSONString(followUpPackageRestInfo));
                    Integer followUpPackageNum = followUpPackageRestInfo.getFollowUpPackageNum();
                    if (followUpPackageNum > 0) {
                        log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl 存在追问包信息且有剩余次数");
                        // 如果有追问包的问诊单 ,跳转im
                        Map<String, Object> paramMap = new HashMap();
                        paramMap.put("diagId", diagId);
                        skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_14.getId());
                        return skipUrl;
                    }
                }

            }
        }

        String privateSkipUrl = getPrivateSkipUrl(patientPin, doctorPin, doctorId);
        if(StringUtil.isNotBlank(privateSkipUrl)){
            return privateSkipUrl;
        }

        if (haveRelationFlag && realNameFlag) {
            //确认疾病信息页面
            log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl 存在医患关系且实名，跳转确认疾病信息页");
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("businessSource", skipAuthAfterDiagUrlParam.getBusinessSource());
            paramMap.put("openId", skipAuthAfterDiagUrlParam.getOpenId());
            paramMap.put("doctorId", doctorId);
            paramMap.put("userPin", skipAuthAfterDiagUrlParam.getUserPin());
            paramMap.put("tenantType", skipAuthAfterDiagUrlParam.getTenantType());
            paramMap.put("hy_entry", skipAuthAfterDiagUrlParam.getHy_entry());
            skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_9.getId());
            return skipUrl;
        }

        if (!haveRelationFlag && !havePatientFlag) {
            //开药门诊-添加就诊人";
            log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl 查无医患关系且无就诊人，跳转添加就诊人页");
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("businessSource", skipAuthAfterDiagUrlParam.getBusinessSource());
            paramMap.put("openId", skipAuthAfterDiagUrlParam.getOpenId());
            paramMap.put("doctorId", doctorId);
            paramMap.put("userPin", skipAuthAfterDiagUrlParam.getUserPin());
            paramMap.put("tenantType", skipAuthAfterDiagUrlParam.getTenantType());
            paramMap.put("hy_entry", skipAuthAfterDiagUrlParam.getHy_entry());
            skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_10.getId());
            return skipUrl;
        }
        if (!haveRelationFlag && havePatientFlag) {
            //开药门诊-就诊人信息";
            log.info("AfterPreDiagorderServiceImpl -> skipAuthAfterDiagUrl 查无医患关系且有就诊人，跳转选择就诊人页");
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("businessSource", skipAuthAfterDiagUrlParam.getBusinessSource());
            paramMap.put("openId", skipAuthAfterDiagUrlParam.getOpenId());
            paramMap.put("doctorId", doctorId);
            paramMap.put("userPin", skipAuthAfterDiagUrlParam.getUserPin());
            paramMap.put("tenantType", skipAuthAfterDiagUrlParam.getTenantType());
            paramMap.put("hy_entry", skipAuthAfterDiagUrlParam.getHy_entry());
            skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_11.getId());
            return skipUrl;
        }
        return "";
    }

    /**
     * 封装方法:获取正在进行的问诊单信息
     */
    private DiagInfoDTO getUnderInquireDiag(String patientPin, Long doctorId) {
        String afgerDiagDiagnosingDiagTypeList = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_DIAGNOSING_DIAG_TYPE_LIST, "[]");
        List<Integer> diagTypeList = JsonUtil.parseArray(afgerDiagDiagnosingDiagTypeList, Integer.class);
        Map<String, Object> extraParam = new HashMap<>();
        extraParam.put("diagTypeList", diagTypeList);
        QueryDoctorPatientDiagParam queryDoctorPatientDiagParam = new QueryDoctorPatientDiagParam();
        queryDoctorPatientDiagParam.setDoctorId(doctorId);
        //3 为进行中的问诊单
        queryDoctorPatientDiagParam.setType(3);
        queryDoctorPatientDiagParam.setUserPin(patientPin);
        queryDoctorPatientDiagParam.setExtraParams(extraParam);

//        List<Map<String, Object>> underInquireList = doctorPatientExportRpc.queryDiagInfoList(queryDoctorPatientDiagParam);
        QueryAppendDoctorDiagInfoParam queryAppendDoctorDiagInfoParam = new QueryAppendDoctorDiagInfoParam();
        queryAppendDoctorDiagInfoParam.setDoctorId(doctorId);
        queryAppendDoctorDiagInfoParam.setUserPin(patientPin);
        queryAppendDoctorDiagInfoParam.setCommonQueryCondition(queryDoctorPatientDiagParam);
        queryAppendDoctorDiagInfoParam.setAppendDoctorDiagType(Lists.newArrayList(10037));
        List<Map<String, Object>> underInquireList = orderListService.queryDoingAppendDoctorDiagInfo(queryAppendDoctorDiagInfoParam);
        if (CollectionUtil.isEmpty(underInquireList)) {
            return null;
        }

        List<DiagInfoDTO> diagInfoDTOList = JsonUtil.parseArray(JsonUtil.toJSONString(underInquireList), DiagInfoDTO.class);
        return diagInfoDTOList.get(0);
    }

    /**
     * 封装方法:获取患者pin信息
     */
    private String getPatientPinByParam(SkipAfterDiagUrlParam skipAfterDiagUrlParam) {
        if (StringUtil.isNotBlank(skipAfterDiagUrlParam.getUserPin())) {
            return skipAfterDiagUrlParam.getUserPin();
        }
        return "";
    }

    /**
     * 1.判断这个openid是否有userPin
     * <p>
     * 1.1 如有有
     * 1.1.1判断是否有报道关系(10001单)
     * 1.1.1.1如有有 患者IM会话(调整为 登录后跳转的中间页)
     * 1.1.1.2如果没有 到诊室url
     * <p>
     * 1.2 如果没有(没有登录,或者openId换userPin失败) 返回随访登录地址
     *
     * @param request
     * @return
     */
    @Override
    public QuerySurveyJumpTargetResponseDTO querySurveyJumpTarget(QuerySurveyJumpTargetParam request) {
        log.info("AfterPreDiagorderServiceImpl->querySurveyJumpTarget|request:{}", JsonUtil.toJSONString(request));
        QuerySurveyJumpTargetResponseDTO responseDTO = new QuerySurveyJumpTargetResponseDTO();
        String tenantType = request.getTenantType();
        String appId = request.getAppId();
        String openId = request.getOpenId();
        Long doctorId = request.getDoctorId();
        String userPin = request.getUserPin();
        String businessSource = request.getBusinessSource();
        String hy_entry = request.getHy_entry();
        if (StringUtils.isBlank(appId) || StringUtils.isBlank(openId) || Objects.isNull(doctorId)) {
            throw new IllegalArgumentException("请求参数异常");
        }
        //如果userPin为空,说明没有登录
        if (StringUtils.isBlank(userPin)) {
            userPin = wechatExportRpc.getUserPinByAppIdOpenId(appId, openId);
            //置换userPin失败,则去登录
            if (StringUtils.isBlank(userPin)) {
                //调到登录
                Map<String, Object> paramMap = new HashMap<>();
                paramMap.put("businessSource", businessSource);
                paramMap.put("appId", appId);
                paramMap.put("openId", openId);
                paramMap.put("doctorId", doctorId);
                paramMap.put("tenantType", tenantType);
                paramMap.put("hy_entry", hy_entry);
                String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
                responseDTO.setUrl(baseUrl);
                return responseDTO;
            }
        }

        DiagInfoDTO diagId10001 = this.get10001DiagByUserPin(userPin, doctorId);
        if (diagId10001 == null) {
            if(Objects.equals(request.getBusinessSource(),DiagAfterBusinessSourceEnum.MEDICAL_RECORD_AUDIT.getType())){
                MedicalRecordInformationDTO medicalRecordInformationDTO = medicalRecordReviewExportRpc.queryMedicalRecordInformationByUserPinAndDoctorId(userPin, doctorId, tenantType);
                if(Objects.isNull(medicalRecordInformationDTO)){
                    //就诊人信息填写url
                    Map<String, Object> paramMap = new HashMap<>();
                    paramMap.put("businessSource", businessSource);
                    paramMap.put("userPin", userPin);
                    paramMap.put("tenantType", tenantType);
                    paramMap.put("doctorId", doctorId);
                    paramMap.put("hy_entry", hy_entry);
                    String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
                    responseDTO.setUrl(baseUrl);
                    return responseDTO;
                }
            }
            //到诊室url
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("businessSource", businessSource);
            paramMap.put("appId", appId);
            paramMap.put("openId", openId);
            paramMap.put("doctorId", doctorId);
            paramMap.put("tenantType", tenantType);
            paramMap.put("hy_entry", hy_entry);
            String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_6.getId());
            responseDTO.setUrl(baseUrl);
            return responseDTO;
        }



        //登录后的中间页
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("businessSource", businessSource);
        paramMap.put("appId", appId);
        paramMap.put("openId", openId);
        paramMap.put("doctorId", doctorId);
        paramMap.put("tenantType", tenantType);
        paramMap.put("hy_entry", hy_entry);
        String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
        responseDTO.setUrl(baseUrl);
        return responseDTO;
    }

    @Override
    public QueryMedicalRecordJumpTargetResponseDTO queryMedicalRecordJumpTarget(QueryMedicalRecordJumpTargetParam request) {
        log.info("AfterPreDiagorderServiceImpl->querySurveyJumpTarget|request:{}", JsonUtil.toJSONString(request));
        QueryMedicalRecordJumpTargetResponseDTO responseDTO = new QueryMedicalRecordJumpTargetResponseDTO();
        String tenantType = request.getTenantType();
        String appId = request.getAppId();
        String openId = request.getOpenId();
        Long doctorId = request.getDoctorId();
        String userPin = request.getUserPin();
        String businessSource = request.getBusinessSource();
        String hy_entry = request.getHy_entry();
        if (StringUtils.isBlank(appId) || StringUtils.isBlank(openId) || Objects.isNull(doctorId)) {
            throw new IllegalArgumentException("请求参数异常");
        }
        //如果userPin为空,说明没有登录
        if (StringUtils.isBlank(userPin)) {
            userPin = wechatExportRpc.getUserPinByAppIdOpenId(appId, openId);
            //置换userPin失败,则去登录
            if (StringUtils.isBlank(userPin)) {
                //调到登录
                Map<String, Object> paramMap = new HashMap<>();
                paramMap.put("businessSource", businessSource);
                paramMap.put("appId", appId);
                paramMap.put("openId", openId);
                paramMap.put("doctorId", doctorId);
                paramMap.put("tenantType", tenantType);
                paramMap.put("hy_entry", hy_entry);
                String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
                responseDTO.setUrl(baseUrl);
                return responseDTO;
            }
        }

        DiagInfoDTO diagId10001 = this.get10001DiagByUserPin(userPin, doctorId);
        // 有诊后服务单跳转到后置中间页
        if(Objects.nonNull(diagId10001)){
            //登录后的中间页
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("businessSource", businessSource);
            paramMap.put("appId", appId);
            paramMap.put("openId", openId);
            paramMap.put("doctorId", doctorId);
            paramMap.put("tenantType", tenantType);
            paramMap.put("hy_entry", hy_entry);
            String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
            responseDTO.setUrl(baseUrl);
            return responseDTO;
        }

        // 查看是否有病历审核资料
        MedicalRecordInformationDTO medicalRecordInformationDTO = medicalRecordReviewExportRpc.queryMedicalRecordInformationByUserPinAndDoctorId(userPin, doctorId, tenantType);
        // 有病历审核资料跳转到后置中间页
        if(Objects.nonNull(medicalRecordInformationDTO)){
            //就诊人信息填写url
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("businessSource", businessSource);
            paramMap.put("userPin", userPin);
            paramMap.put("tenantType", tenantType);
            paramMap.put("openId", openId);
            paramMap.put("doctorId", doctorId);
            paramMap.put("appId", appId);
            paramMap.put("hy_entry", hy_entry);
            String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
            responseDTO.setUrl(baseUrl);
            return responseDTO;
        }
        //到诊室url
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("businessSource", businessSource);
        paramMap.put("appId", appId);
        paramMap.put("openId", openId);
        paramMap.put("doctorId", doctorId);
        paramMap.put("tenantType", tenantType);
        paramMap.put("hy_entry", hy_entry);
        String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_6.getId());
        responseDTO.setUrl(baseUrl);
        return responseDTO;
    }

    /**
     * - 随访登录后分流页面接口(随访服务)
     * <p>
     * 1. 判断是否有报道关系(10001单)
     * <p>
     * 1.1 有报道关系 患者IM会话(url+ 单号)
     * 1.2 没有报道关系 就诊人信息(url)
     *
     * @param request
     * @return
     */
    @Override
    public QueryLoggedSurveyJumpTargetResponseDTO queryLoggedSurveyJumpTarget(QueryLoggedSurveyJumpTargetParam request) {
        log.info("AfterPreDiagorderServiceImpl->queryLoggedSurveyJumpTarget|request:{}", JsonUtil.toJSONString(request));
        String tenantType = request.getTenantType();
        Long doctorId = request.getDoctorId();
        String userPin = request.getUserPin();
        String businessSource = request.getBusinessSource();
        String hy_entry = request.getHy_entry();
        if (StringUtils.isBlank(userPin) || doctorId == null) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        QueryLoggedSurveyJumpTargetResponseDTO responseDTO = new QueryLoggedSurveyJumpTargetResponseDTO();
        //获得医患的 10001报道单
        DiagInfoDTO diag10001 = this.get10001DiagByUserPin(userPin, doctorId);
        if (diag10001 == null) {
            //就诊人信息填写url
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("businessSource", businessSource);
            paramMap.put("userPin", userPin);
            paramMap.put("tenantType", tenantType);
            paramMap.put("doctorId", doctorId);
            paramMap.put("hy_entry", hy_entry);
            String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_10.getId());
            responseDTO.setUrl(baseUrl);
            return responseDTO;
        }
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("businessSource", businessSource);
        paramMap.put("userPin", userPin);
        paramMap.put("tenantType", tenantType);
        paramMap.put("doctorId", doctorId);
        paramMap.put("diagId", diag10001.getPlatformDiagId());
        paramMap.put("hy_entry", hy_entry);
        String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_14.getId());
        //患者IM会话(url+ 单号)
        responseDTO.setUrl(baseUrl);
        return responseDTO;
    }

    @Override
    public QueryLoggedMedicalRecordTargetResponseDTO queryLoggedMedicalRecordJumpTarget(QueryLoggedMedicalRecordTargetParam request) {

        log.info("AfterPreDiagorderServiceImpl->queryLoggedSurveyJumpTarget|request:{}", JsonUtil.toJSONString(request));
        String tenantType = request.getTenantType();
        Long doctorId = request.getDoctorId();
        String userPin = request.getUserPin();
        String businessSource = request.getBusinessSource();
        String hy_entry = request.getHy_entry();
        if (StringUtils.isBlank(userPin) || doctorId == null) {
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        QueryLoggedMedicalRecordTargetResponseDTO responseDTO = new QueryLoggedMedicalRecordTargetResponseDTO();

        // 处理诊后报道，获得医患的 10001报道单 私人医生次卡,何星要求改成诊后判断优先
        //DiagInfoDTO diag10001BackUp = this.get10001DiagByUserPin(userPin, doctorId);
        List<Long> diag10001 = this.get10001DiagIdByUserPin(userPin, doctorId);
        if(Objects.nonNull(diag10001) && diag10001.size() > 0){
            // 处理私人医生
            String privateSkipUrl = this.getPrivateSkipUrl(userPin, doctorId);
            if (StringUtil.isNotBlank(privateSkipUrl)) {
                responseDTO.setUrl(privateSkipUrl);
                return responseDTO;
            }
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("businessSource", businessSource);
            paramMap.put("userPin", userPin);
            paramMap.put("tenantType", tenantType);
            paramMap.put("doctorId", doctorId);
            //paramMap.put("diagId", diag10001.getPlatformDiagId());
            paramMap.put("diagId", diag10001.get(0));
            paramMap.put("hy_entry", hy_entry);
            String baseUrl = null;
            if(TenantTypeEnum.JD_WEICAI.getCode().equals(tenantType)){
                baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_20.getId());
            }else{
                baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_14.getId());
            }
            //患者IM会话(url+ 单号)
            responseDTO.setUrl(baseUrl);
            return responseDTO;
        }
        // 处理病例病例，是否有病例
        MedicalRecordInformationDTO medicalRecordInformationDTO = medicalRecordReviewExportRpc.queryMedicalRecordInformationByUserPinAndDoctorId(userPin, doctorId, tenantType);
        if(Objects.isNull(medicalRecordInformationDTO)){
            //就诊人信息填写url
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("businessSource", businessSource);
            paramMap.put("userPin", userPin);
            paramMap.put("tenantType", tenantType);
            paramMap.put("doctorId", doctorId);
            paramMap.put("hy_entry", hy_entry);
            String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_17.getId());
            baseUrl = getMedicalRecordPageAbBaseUrl(baseUrl, userPin, paramMap);
            responseDTO.setUrl(baseUrl);
            return responseDTO;
        } else {
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("businessSource", "waitDiagnosis");
            paramMap.put("userPin", userPin);
            paramMap.put("tenantType", tenantType);
            paramMap.put("doctorId", doctorId);
            paramMap.put("hy_entry", hy_entry);
            String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_18.getId());
            baseUrl = getMedicalRecordPageAbBaseUrl(baseUrl, userPin, paramMap);
            responseDTO.setUrl(baseUrl);
            return responseDTO;
        }
    }

    private String getMedicalRecordPageAbBaseUrl(String baseUrl, String userPin, Map<String, Object> paramMap) {
        // 根据试金石替换为新地址
        try{
            PageABTestDTO pageABTestDTO = new PageABTestDTO();
            pageABTestDTO.setPageName(GrayscaleConstants.AFTER_DIAG_MEDICAL_RECORD_PAGE_AB);
            String abPin = userPin;
            if(abPin == null){
                abPin = (String) paramMap.get("openId");
            }
            pageABTestDTO.setPin(abPin);
            pageABTestDTO.setBoolDefaultValue(false);
            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pageABTestDTO);
            log.info("AfterPreDiagorderServiceImpl->getMedicalRecordPageAbBaseUrl routeAB pageTouchstoneResult:{}", JsonUtil.toJSONString(pageTouchstoneResult));
            if(pageTouchstoneResult != null){
                String ab = pageTouchstoneResult.getGrayscaleResultString();
                log.info("AfterPreDiagorderServiceImpl->getMedicalRecordPageAbBaseUrl routeAB ab:{}", ab);
                //实验
                if ("A".equals(ab)) {
                    String newUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_22.getId());
                    baseUrl = newUrl;
                }
            }
        }catch (Exception e){
            log.info("AfterPreDiagorderServiceImpl->getMedicalRecordPageAbBaseUrl routeAB error",e);
        }
        return baseUrl;
    }

    /**
     * - 医生列表服务
     * 查询医生扫描的多个医生(查询该用户关注了多少个公众号,返回多个openid。通过openid查询李治,返回医生pin集合。里面会有10001的问诊单就代表有报道) 铁亮,李治
     * 查询医生报道信息(10001单)
     * 有报道关系
     * 医患是否有进行中的问诊单(德慧)
     * 有进行中的问诊单
     * 医患IM页面url
     * 没有进行中的问诊单
     * 选择服务页面url
     * 没有报道关系
     * 诊室页url
     * 查询主数据的医生信息
     *
     * @param request
     * @return
     */
    @Override
    public QueryScanFollowDoctorListResponseDTO queryScanFollowDoctorList(QueryScanFollowDoctorListParam request) {
        log.info("AfterPreDiagorderServiceImpl->queryScanFollowDoctorList|request:{}", JsonUtil.toJSONString(request));
        String tenantType = request.getTenantType();
        String appId = request.getAppId();
        String openId = request.getOpenId();
        String businessSource = request.getBusinessSource();
        Integer channel = request.getChannel();
        //登录后会有这个值
        String userPin = request.getUserPin();
        String hy_entry = request.getHy_entry();
        QueryScanFollowDoctorListResponseDTO responseDTO = new QueryScanFollowDoctorListResponseDTO();

        //如果没有登录(userPin为空),就查询openIds
        //如果已经登录了(userPin不为空),就查询openIds的返回,并删除不为userPin的医生关系列表
        List<WechatUserInfoDTO> appIdAneOpenIdList = this.getAllOpenId(appId, openId);
        if (CollectionUtils.isEmpty(appIdAneOpenIdList)) {
            log.info("AfterPreDiagorderServiceImpl->queryScanFollowDoctorList|未查询到用户的openid,request:{}", JsonUtil.toJSONString(request));
            return responseDTO;
        }
        List<DiagRelationDTO> scanDoctorRelationByOpenIds = null;
        //如有没有登录,查询openIds
        //如果已经登录,查询openIds下,查询userPin为空的,和当前userPin的.(同理排除同一个unionId下,其他userPin的数据)
        if (StringUtils.isBlank(userPin)) {
            scanDoctorRelationByOpenIds = this.getScanDoctorRelationByOpenIds(tenantType, appIdAneOpenIdList);
        } else {
            scanDoctorRelationByOpenIds = this.getScanDoctorRelationByOpenIdsAndUserPin(tenantType, appIdAneOpenIdList, userPin);
        }

        if (CollectionUtils.isEmpty(scanDoctorRelationByOpenIds)) {
            log.info("AfterPreDiagorderServiceImpl->queryScanFollowDoctorList|查询医生管理数据为空,request:{}", JsonUtil.toJSONString(request));
            return responseDTO;
        }

        //获得所有doctorId
        Set<Long> doctorList = scanDoctorRelationByOpenIds.stream().map(DiagRelationDTO::getDoctorId).collect(Collectors.toSet());
        Map<Long, DiagRelationDTO> doctorDiagRelationMap = scanDoctorRelationByOpenIds.stream().collect(Collectors.toMap(DiagRelationDTO::getDoctorId, Function.identity()));

        String config = null;
        if (org.apache.commons.lang3.StringUtils.isNotBlank(userPin)) {
            config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorListConfigConstants.DOCTOR_LIST_SCAN_FOLLOW_DOCTORS_TO_LOGGED+"_new", "");
        } else {
            //登录前的配置
            config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorListConfigConstants.DOCTOR_LIST_SCAN_FOLLOW_DOCTORS, "");
        }
        DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setLogId(MDC.get(SystemConstant.RX_LOGID));
        doctorListSearchSuppor.setPin(userPin);
        doctorListSearchSuppor.setChannel(channel);
        //放入数据
        doctorListSearchSuppor.getParamContext().put("doctorDiagRelationMap", doctorDiagRelationMap);
        doctorListSearchSuppor.getParamContext().put("tenantType", tenantType);
        doctorListSearchSuppor.getParamContext().put("businessSource", businessSource);
        doctorListSearchSuppor.getParamContext().put("appId", appId);
        doctorListSearchSuppor.getParamContext().put("openId", openId);
        doctorListSearchSuppor.getParamContext().put("hy_entry", hy_entry);

        List<DoctorListItemDTO> doctorListItemDTOList = doctorListService.queryDoctorListFrame(config, Lists.newArrayList(doctorList), null, doctorListSearchSuppor, null);
        doctorListItemDTOList.sort(this::doctorSorted);
        Pagination<DoctorListItemDTO> doctorPagination = new Pagination<>();
        doctorPagination.setData(doctorListItemDTOList);
        doctorPagination.setTotalCount(doctorListItemDTOList.size());
        responseDTO.setDoctorPagination(doctorPagination);
        log.info("AfterPreDiagorderServiceImpl->queryScanFollowDoctorList|返回数据:{}", JsonUtil.toJSONString(doctorPagination));
        return responseDTO;
    }


    /**
     * 1. 查询是否扫描过多个医生(查询该用户关注了多少个公众号,返回多个openid。通过openid查询李治,返回医生pin集合。里面会有10001的问诊单就代表有报道) 铁亮,李治
     * 1.1 多个医生  跳转到多个医生列表
     * 1.2 单个医生 跳转到登录后的中间页
     *
     * @param request
     * @return
     */
    @Override
    public QueryAskDoctorJumpTargetResponseDTO queryAskDoctorJumpTarget(QueryAskDoctorJumpTargetParam request) {
        log.info("AfterPreDiagorderServiceImpl->queryAskDoctorJumpTarget|request:{}", JsonUtil.toJSONString(request));
        QueryAskDoctorJumpTargetResponseDTO responseDTO = new QueryAskDoctorJumpTargetResponseDTO();
        String tenantType = request.getTenantType();
        String appId = request.getAppId();
        String openId = request.getOpenId();
        String businessSource = request.getBusinessSource();
        String hy_entry = request.getHy_entry();
        //登录后会有这个值
        String userPin = request.getUserPin();

        //如果没有登录(userPin为空),就查询openIds
        //如果已经登录了(userPin不为空),就查询openIds的返回,并删除不为userPin的医生关系列表
        List<WechatUserInfoDTO> appIdAneOpenIdList = this.getAllOpenId(appId, openId);
        if (CollectionUtils.isEmpty(appIdAneOpenIdList)) {
            log.info("AfterPreDiagorderServiceImpl->queryAskDoctorJumpTarget|未查询到用户的openid,request:{}", JsonUtil.toJSONString(request));
            //返回空白页
            Map<String, Object> paramMap = new HashMap();
            paramMap.put("businessSource", businessSource);
            paramMap.put("appId", appId);
            paramMap.put("openId", openId);
            paramMap.put("tenantType", tenantType);
            paramMap.put("hy_entry", hy_entry);
            String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_1.getId());
            responseDTO.setUrl(baseUrl);
            return responseDTO;
        }
        List<DiagRelationDTO> scanDoctorRelationByOpenIds = null;
        //如有没有登录,查询openIds
        //如果已经登录,查询openIds下,查询userPin为空的,和当前userPin的.(同理排除同一个unionId下,其他userPin的数据)
        if (StringUtils.isBlank(userPin)) {
            scanDoctorRelationByOpenIds = this.getScanDoctorRelationByOpenIds(tenantType, appIdAneOpenIdList);
        } else {
            scanDoctorRelationByOpenIds = this.getScanDoctorRelationByOpenIdsAndUserPin(tenantType, appIdAneOpenIdList, userPin);
        }

        // 20230802 (何星)改成直接返回列表页
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("businessSource", businessSource);
        paramMap.put("appId", appId);
        paramMap.put("openId", openId);
        paramMap.put("tenantType", tenantType);
        paramMap.put("hy_entry", hy_entry);
        String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_1.getId());
        baseUrl = getAbBaseUrl(baseUrl, userPin, paramMap);

        responseDTO.setUrl(baseUrl);
        return responseDTO;

//        if (CollectionUtils.isEmpty(scanDoctorRelationByOpenIds)) {
//            //返回空白页
//            Map<String, Object> paramMap = new HashMap<>();
//            paramMap.put("businessSource", businessSource);
//            paramMap.put("appId", appId);
//            paramMap.put("openId", openId);
//            paramMap.put("tenantType", tenantType);
//            String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_1.getId());
//            responseDTO.setUrl(baseUrl);
//            return responseDTO;
//        }
//
//        if (scanDoctorRelationByOpenIds.size() > 1) {
//            //如果是多个医生,则跳转多个医生的url
//            Map<String, Object> paramMap = new HashMap<>();
//            paramMap.put("businessSource", businessSource);
//            paramMap.put("appId", appId);
//            paramMap.put("openId", openId);
//            paramMap.put("tenantType", tenantType);
//            String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_1.getId());
//            responseDTO.setUrl(baseUrl);
//            return responseDTO;
//        }
//        //只有一个医生
//        DiagRelationDTO doctorInfo = scanDoctorRelationByOpenIds.get(0);
//
//        //不是报到单,就去医生诊室
//        if (!DiagTypeEnum.AFTER_IMAGE_TEXT.getId().equals(doctorInfo.getDiagType())) {
//            Long doctorId = doctorInfo.getDoctorId();
//            // 只有一个医生直接跳问医生登录中间页
//            Map<String, Object> paramMap = new HashMap<>();
//            paramMap.put("businessSource", businessSource);
//            paramMap.put("appId", appId);
//            paramMap.put("openId", openId);
//            paramMap.put("tenantType", tenantType);
//            paramMap.put("doctorId", doctorId);
//            String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_6.getId());
//            responseDTO.setUrl(baseUrl);
//            return responseDTO;
//        }
//
//        //否则就去中间页
//        Long doctorId = doctorInfo.getDoctorId();
//        // 只有一个医生直接跳问医生登录中间页
//        Map<String, Object> paramMap = new HashMap<>();
//        paramMap.put("businessSource", businessSource);
//        paramMap.put("appId", appId);
//        paramMap.put("openId", openId);
//        paramMap.put("tenantType", tenantType);
//        paramMap.put("doctorId", doctorId);
//        String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
//        responseDTO.setUrl(baseUrl);
//        return responseDTO;
    }

    private String getAbBaseUrl(String baseUrl, String userPin, Map<String, Object> paramMap) {
        // 根据试金石替换为新地址
        try{
            PageABTestDTO pageABTestDTO = new PageABTestDTO();
            pageABTestDTO.setPageName(GrayscaleConstants.AFTER_DIAG_DOCTOR_LIST_AB);
            String abPin = userPin;
            if(abPin == null){
                abPin = (String) paramMap.get("openId");
            }
            pageABTestDTO.setPin(abPin);
            pageABTestDTO.setBoolDefaultValue(false);
            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pageABTestDTO);
            log.info("AfterPreDiagorderServiceImpl->queryAskDoctorJumpTarget routeAB pageTouchstoneResult:{}", JsonUtil.toJSONString(pageTouchstoneResult));
            if(pageTouchstoneResult != null){
                String ab = pageTouchstoneResult.getGrayscaleResultString();
                log.info("AfterPreDiagorderServiceImpl->queryAskDoctorJumpTarget routeAB ab:{}", ab);
                //实验
                if ("B".equals(ab)) {
                    String newUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_21.getId());
                    baseUrl = newUrl;
                }
            }
        }catch (Exception e){
            log.info("AfterPreDiagorderServiceImpl->queryAskDoctorJumpTarget routeAB error",e);
        }
        return baseUrl;
    }

    /**
     * 获得扫描的医生关系
     * <p>
     * 默认查询200条记录 并且  排除非医的记录
     *
     * @param tenantType
     * @param openIds
     * @return
     */
    private List<DiagRelationDTO> getScanDoctorRelationByOpenIdsAndUserPin(String tenantType, List<WechatUserInfoDTO> openIds, String userPin) {
        Set<String> excludeUserPins = openIds.stream()
                .map(WechatUserInfoDTO::getUserPin)
                .filter(o -> !StringUtils.equals(userPin, o))
                .collect(Collectors.toSet());

        List<AppIdOpenIdRelationParam> appIdOpenIdRelationParams = new ArrayList<>();
        for (WechatUserInfoDTO appIdAndOpenId : openIds) {
            AppIdOpenIdRelationParam appIdOpenIdRelationParam = new AppIdOpenIdRelationParam();
            appIdOpenIdRelationParam.setAppId(appIdAndOpenId.getAppId());
            appIdOpenIdRelationParam.setOpenId(appIdAndOpenId.getOpenId());
            appIdOpenIdRelationParams.add(appIdOpenIdRelationParam);
        }

        PdDiagRelationEsParam param = new PdDiagRelationEsParam();
        param.setAppIdOpenIdRelationParams(appIdOpenIdRelationParams);
        //1000000001 扫码没有报道的
        //10001 报道的
        param.setDiagTypes(Lists.newArrayList(DiagTypeEnum.AFTER_IMAGE_TEXT.getId(), 1000000001));
        param.setTenantType(tenantType);
        param.setPageSize(200);
        param.setStartIndex(1);
        //增加排除的医生
        param.setExcludeUserPins(Lists.newArrayList(excludeUserPins));
        Pagination<PdDiagRelationDTO> pdDiagRelationDTOPagination = doctorPatientInfoExportRpc.queryPdDiagRelationDtoList(param);
        List<PdDiagRelationDTO> data = pdDiagRelationDTOPagination.getData();
        if (CollectionUtils.isEmpty(data)) {
            log.info("AfterPreDiagorderServiceImpl->getScanDoctorRelationByOpenIdsAndUserPin,查询关系为空:{}", JsonUtil.toJSONString(param));
            return Collections.emptyList();
        }

        if (StringUtils.isNotBlank(userPin)) {
            //登录后只展示为空的和 当前登录人的记录
            data = data.stream()
                    .filter(Objects::nonNull)
                    .filter(o -> o.getUserPin() == null || StringUtils.equals(o.getUserPin(), userPin))
                    .collect(Collectors.toList());
        } else {
            //未登录时会有多个患者pin，还有没有空userpin，此时会存在多个doctorPin关联关系，取最新的记录
            data = data.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(data)) {
            log.info("AfterPreDiagorderServiceImpl->getScanDoctorRelationByOpenIdsAndUserPin,查询关系为空:{}", JsonUtil.toJSONString(param));
            return Collections.emptyList();
        }

        Map<String, PdDiagRelationDTO> diagRelationFinal = data.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(PdDiagRelationDTO::getDoctorPin, Collectors.collectingAndThen(Collectors.reducing((c1, c2) -> (c2.getCreated().compareTo(c1.getCreated()) < 0) ? c1 : c2), Optional::get)));

        //过滤非医
        List<String> doctorPins = diagRelationFinal.values().stream().map(PdDiagRelationDTO::getDoctorPin).collect(Collectors.toList());
        List<DoctorInfoClientDTO> doctorInfoClientDTOS = this.batchQueryDoctorInfoByPinList(doctorPins, tenantType);
        if (CollectionUtils.isEmpty(doctorInfoClientDTOS)) {
            log.info("AfterPreDiagorderServiceImpl->getScanDoctorRelationByOpenIdsAndUserPin|返回医生信息异常,doctorPins:{}", JsonUtil.toJSONString(doctorPins));
            return Collections.emptyList();
        }

        Map<String, Long> doctorPinAndIdMap = new HashMap<>();

        for (DoctorInfoClientDTO doctorInfoClientDTO : doctorInfoClientDTOS) {
            if (CollectionUtils.isEmpty(doctorInfoClientDTO.getProfessionInfoList())) {
                log.info("AfterPreDiagorderServiceImpl->getScanDoctorRelationByOpenIdsAndUserPin医生职业为空,不进行展示.{}", doctorInfoClientDTO.getPin());
                continue;
            }
            List<ProfessionInfoClientDTO> professionInfoList = doctorInfoClientDTO.getProfessionInfoList();
            Set<Integer> professionSet = professionInfoList.stream().map(ProfessionInfoClientDTO::getProfessionType).collect(Collectors.toSet());
            //医生
            if (!professionSet.contains(ProfessionTypeEnum.PROFESSION_DOCTOR.getType())) {
                log.info("AfterPreDiagorderServiceImpl->getScanDoctorRelationByOpenIdsAndUserPin|doctor不是医生,不进行展示:{}", doctorInfoClientDTO.getPin());
                continue;
            }
            doctorPinAndIdMap.put(doctorInfoClientDTO.getPin(), doctorInfoClientDTO.getDocId());
        }

        List<PdDiagRelationDTO> collect = diagRelationFinal.values().stream().filter(o -> doctorPinAndIdMap.containsKey(o.getDoctorPin())).collect(Collectors.toList());

        //获取ducc配置链接集合
        Integer showDoctorCount = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_SCAN_DOCTOR_COUNT, 50);
        //如果大于50个医生,只取50个
        if(collect.size() > showDoctorCount){
            collect = collect.subList(0,showDoctorCount);
        }
        List<DiagRelationDTO> result = new ArrayList<>();
        collect.forEach(o -> {
            DiagRelationDTO diagRelationDTO = new DiagRelationDTO();
            BeanUtils.copyProperties(o, diagRelationDTO);
            diagRelationDTO.setDoctorId(doctorPinAndIdMap.get(diagRelationDTO.getDoctorPin()));
            result.add(diagRelationDTO);
        });

        log.info("AfterPreDiagorderServiceImpl->getScanDoctorRelationByOpenIdsAndUserPin->获得最终的数据:{}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 获得扫描的医生关系
     * <p>
     * 默认查询200条记录 并且  排除非医的记录
     *
     * @param tenantType
     * @param openIds
     * @return
     */
    private List<DiagRelationDTO> getScanDoctorRelationByOpenIds(String tenantType, List<WechatUserInfoDTO> openIds) {
        List<AppIdOpenIdRelationParam> appIdOpenIdRelationParams = new ArrayList<>();
        for (WechatUserInfoDTO appIdAndOpenId : openIds) {
            AppIdOpenIdRelationParam appIdOpenIdRelationParam = new AppIdOpenIdRelationParam();
            appIdOpenIdRelationParam.setAppId(appIdAndOpenId.getAppId());
            appIdOpenIdRelationParam.setOpenId(appIdAndOpenId.getOpenId());
            appIdOpenIdRelationParams.add(appIdOpenIdRelationParam);
        }

        PdDiagRelationEsParam param = new PdDiagRelationEsParam();
        param.setAppIdOpenIdRelationParams(appIdOpenIdRelationParams);
        //1000000001 扫码没有报道的
        //10001 报道的
        param.setDiagTypes(Lists.newArrayList(DiagTypeEnum.AFTER_IMAGE_TEXT.getId(), 1000000001));
        param.setTenantType(tenantType);
        param.setPageSize(200);
        param.setStartIndex(1);
        Pagination<PdDiagRelationDTO> pdDiagRelationDTOPagination = doctorPatientInfoExportRpc.queryPdDiagRelationDtoList(param);
        List<PdDiagRelationDTO> data = pdDiagRelationDTOPagination.getData();
        if (CollectionUtils.isEmpty(data)) {
            return Collections.emptyList();
        }

        //未登录时会有多个患者pin，还有没有空userpin，此时会存在多个doctorPin关联关系，取最新的记录
        Map<String, PdDiagRelationDTO> diagRelationFinal = data.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(PdDiagRelationDTO::getDoctorPin, Collectors.collectingAndThen(Collectors.reducing((c1, c2) -> (c2.getCreated().compareTo(c1.getCreated()) < 0) ? c1 : c2), Optional::get)));


        //过滤非医
        List<String> doctorPins = diagRelationFinal.values().stream().map(PdDiagRelationDTO::getDoctorPin).collect(Collectors.toList());
        List<DoctorInfoClientDTO> doctorInfoClientDTOS = this.batchQueryDoctorInfoByPinList(doctorPins, tenantType);
        if (CollectionUtils.isEmpty(doctorInfoClientDTOS)) {
            log.info("AfterPreDiagorderServiceImpl->getScanDoctorRelationByOpenIds|返回医生信息异常,doctorPins:{}", JsonUtil.toJSONString(doctorPins));
            return Collections.emptyList();
        }

        Map<String, Long> doctorPinAndIdMap = new HashMap<>();
        for (DoctorInfoClientDTO doctorInfoClientDTO : doctorInfoClientDTOS) {
            if (CollectionUtils.isEmpty(doctorInfoClientDTO.getProfessionInfoList())) {
                continue;
            }
            List<ProfessionInfoClientDTO> professionInfoList = doctorInfoClientDTO.getProfessionInfoList();
            Set<Integer> professionSet = professionInfoList.stream().map(ProfessionInfoClientDTO::getProfessionType).collect(Collectors.toSet());
            //医生
            if (!professionSet.contains(ProfessionTypeEnum.PROFESSION_DOCTOR.getType())) {
                continue;
            }
            doctorPinAndIdMap.put(doctorInfoClientDTO.getPin(), doctorInfoClientDTO.getDocId());
        }

        List<PdDiagRelationDTO> collect = diagRelationFinal.values().stream().filter(o -> doctorPinAndIdMap.containsKey(o.getDoctorPin()))
                .collect(Collectors.toList());

        //获取ducc配置链接集合
        Integer showDoctorCount = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_SCAN_DOCTOR_COUNT, 50);
        //如果大于50个医生,只取50个
        if(collect.size() > showDoctorCount){
            collect = collect.subList(0, showDoctorCount);
        }

        List<DiagRelationDTO> result = new ArrayList<>();
        collect.forEach(o -> {
            DiagRelationDTO diagRelationDTO = new DiagRelationDTO();
            BeanUtils.copyProperties(o, diagRelationDTO);
            diagRelationDTO.setDoctorId(doctorPinAndIdMap.get(diagRelationDTO.getDoctorPin()));
            result.add(diagRelationDTO);
        });

        log.info("AfterPreDiagorderServiceImpl->getScanDoctorRelationByOpenIds->获得最终的数据:{}", JsonUtil.toJSONString(result));
        return result;
    }

    /**
     * 批量查询医生
     *
     * 由于该接口医生集合不能超过100
     * @param doctorPins
     * @param tenantType
     * @return
     */
    private List<DoctorInfoClientDTO> batchQueryDoctorInfoByPinList(List<String> doctorPins, String tenantType){
        int queryCount = 200;
        if(doctorPins.size() < queryCount){
            DoctorListClientParam param = new DoctorListClientParam();
            param.setDoctorPinSet(Sets.newHashSet(doctorPins));
            //不限制测试医生
            param.setBaseTestDoctor(-1);
            param.setTenantId(tenantType);
            param.setPageIndex(1);
            param.setPageSize(queryCount);
            //通过pin会查出多个docid 所以只查询未注销的
//            param.setStatus(-1);
            List<DoctorInfoClientDTO> doctorInfoClients = doctorSearchRpc.queryDoctorInfoByEsParam(param);

            return doctorInfoClients;
        }

        List<List<String>> partitions = Lists.partition(doctorPins, queryCount);
        List<DoctorInfoClientDTO> allDoctorInfoClientDTOS = new ArrayList<>();
        for(List<String> partition : partitions){
            DoctorListClientParam param = new DoctorListClientParam();
            param.setDoctorPinSet(Sets.newHashSet(partition));
            //不限制测试医生
            param.setBaseTestDoctor(-1);
            param.setTenantId(tenantType);
            param.setPageIndex(1);
            param.setPageSize(queryCount);
            //通过pin会查出多个docid 所以只查询未注销的
//            param.setStatus(-1);
            List<DoctorInfoClientDTO> doctorInfoClientDTOS = doctorSearchRpc.queryDoctorInfoByEsParam(param);
            if(CollectionUtils.isNotEmpty(doctorInfoClientDTOS)){
                allDoctorInfoClientDTOS.addAll(doctorInfoClientDTOS);
            }
        }
        return allDoctorInfoClientDTOS;
    }

    /**
     * 到登录之后的问医生页面,就已经确定了唯一的医生了
     * <p>
     * - 问医生登录后分流页面接口(问医生)
     * 判断是否有报道关系(10001单),
     * 有报道关系
     * 医患是否有进行中的问诊单(德慧)
     * 有进行中的问诊单
     * 医患IM页面url
     * 没有进行中的问诊单
     * 选择服务页面url
     * 没有报道关系
     * 就诊人信息(url)[张凯]
     *
     * @param request
     * @return
     */
    @Override
    public QueryLoggedAskDoctorJumpTargetResponseDTO queryLoggedAskDoctorJumpTarget(QueryLoggedAskDoctorJumpTargetParam request) {
        log.info("AfterPreDiagorderServiceImpl->queryLoggedAskDoctorJumpTarget|request:{}", JsonUtil.toJSONString(request));
        QueryLoggedAskDoctorJumpTargetResponseDTO responseDTO = new QueryLoggedAskDoctorJumpTargetResponseDTO();
        String appId = request.getAppId();
        String openId = request.getOpenId();
        String tenantType = request.getTenantType();
        Long doctorId = request.getDoctorId();
        String userPin = request.getUserPin();
        String businessSource = request.getBusinessSource();
        String hy_entry = request.getHy_entry();

        if (StringUtils.isBlank(userPin) || Objects.isNull(doctorId) || Objects.isNull(businessSource) || Objects.isNull(tenantType)) {
            log.error("AfterPreDiagorderServiceImpl -> queryLoggedAskDoctorJumpTarget 跳转参数缺失, request={}", request);
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        DiagInfoDTO diag10001 = this.get10001DiagByUserPin(userPin, doctorId);
        if (diag10001 == null || Objects.isNull(diag10001.getPatientId())) {
            log.info("AfterPreDiagorderServiceImpl -> queryLoggedAskDoctorJumpTarget 查无10001单,跳转到={}", DiagAfterSkipUrlEnum.SKIP_URL_10.getName());
            //就诊人信息填写url
            Map<String, Object> paramMap = new HashMap();
            paramMap.put("appId", appId);
            paramMap.put("openId", openId);
            paramMap.put("businessSource", businessSource);
            paramMap.put("userPin", userPin);
            paramMap.put("doctorId", doctorId);
            paramMap.put("tenantType", tenantType);
            paramMap.put("hy_entry", hy_entry);
            String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_10.getId());
            responseDTO.setUrl(baseUrl);
            return responseDTO;
        }

        Long patientId = diag10001.getPatientId();

        //查询是否存在正在进行的问诊单
        DiagInfoDTO diagInfoDTO = this.getUnderInquireDiag(userPin, doctorId);
        if (diagInfoDTO != null) {
            log.info("AfterPreDiagorderServiceImpl -> queryLoggedAskDoctorJumpTarget 有进行的问诊单,跳转到={}", DiagAfterSkipUrlEnum.SKIP_URL_14.getName());
            Long platformDiagId = diagInfoDTO.getPlatformDiagId();

            if(PayStatusEnum.WAIT_PAY.getPayStatus().equals(diagInfoDTO.getPayStatus())){
                //如果是待支付,跳 问诊单列表
                Map<String, Object> paramMap = new HashMap();
                String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_16.getId());
                responseDTO.setUrl(baseUrl);
                log.info("AfterPreDiagorderServiceImpl->queryLoggedAskDoctorJumpTarget|有进行待支付订单:{}", baseUrl);
                return responseDTO;
            }

            // 如果有进行进行中的问诊单 ,跳转im
            Map<String, Object> paramMap = new HashMap();
            paramMap.put("diagId", platformDiagId);
            paramMap.put("tenantType", tenantType);
            String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_14.getId());
            responseDTO.setUrl(baseUrl);
            return responseDTO;
        }

        String doctorPin = this.getDoctorPinByDoctorId(tenantType, doctorId);
        PatientRelationBaseDTO lastPatientRelationBaseDTO = this.getLastPatientRelationBaseDTO(tenantType, patientId, doctorPin);
        if (lastPatientRelationBaseDTO != null) {
            //批量查询订单信息,获得sid
            List<Map<String, Object>> maps = diagDetailInfoRpc.queryDiagInfoListByDiagIds(Lists.newArrayList(lastPatientRelationBaseDTO.getDiagId()));
            if (CollectionUtils.isEmpty(maps)) {
                log.info("DiagAfterScanFollowDoctorsButtonUnitImpl->getDoctorFollowUpPackageMap|返回订单信息为空,,diagIds:{}", lastPatientRelationBaseDTO.getDiagId());
                //如果没有进行中的问诊单, 跳转到选择服务页面
                log.info("AfterPreDiagorderServiceImpl -> queryLoggedAskDoctorJumpTarget 查无进行的问诊单,跳转到={}", DiagAfterSkipUrlEnum.SKIP_URL_12.getName());
                Map<String, Object> paramMap = new HashMap();
                paramMap.put("businessSource", businessSource);
                paramMap.put("userPin", userPin);
                paramMap.put("tenantType", tenantType);
                paramMap.put("doctorId", doctorId);
                paramMap.put("patientId", patientId);
                paramMap.put("hy_entry", hy_entry);
                String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_12.getId());
                responseDTO.setUrl(baseUrl);
                return responseDTO;
            }
            Long diagId = lastPatientRelationBaseDTO.getDiagId();

            //通过sid查询追问包次数,优先使用gid, 然后使用sid
            String sessionId = null;
            Map<String, Object> objectMap = maps.get(0);

            if (Objects.nonNull(objectMap.get("innerBusinessData"))) {
                JSONObject jsonObject = JsonUtil.parseObject(String.valueOf(objectMap.get("innerBusinessData")));
                // 以gid为准
                if (Objects.nonNull(jsonObject) && Objects.nonNull(jsonObject.get("gid"))) {
                    sessionId = jsonObject.get("gid").toString();
                } else if (Objects.nonNull(jsonObject) && Objects.nonNull(jsonObject.get("sid"))) {
                    sessionId = jsonObject.get("sid").toString();
                }
            }


            if (Objects.nonNull(sessionId)) {
                RightsPackageDTO rightsPackageDTO = new RightsPackageDTO();
                rightsPackageDTO.setSid(sessionId);
                rightsPackageDTO.setTenantType(tenantType);
                FollowUpPackageDTO followUpPackageRestInfo = rightsPackageExportRpc.getFollowUpPackageRestInfo(rightsPackageDTO);
                if (followUpPackageRestInfo != null) {
                    Integer followUpPackageNum = followUpPackageRestInfo.getFollowUpPackageNum();
                    if (followUpPackageNum != null && followUpPackageNum > 0) {
                        log.info("AfterPreDiagorderServiceImpl -> queryLoggedAskDoctorJumpTarget 有追问包,跳转到={}", DiagAfterSkipUrlEnum.SKIP_URL_14.getName());
                        // 如果有进行进行中的问诊单 ,跳转im
                        Map<String, Object> paramMap = new HashMap();
                        paramMap.put("diagId", diagId);
                        String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_14.getId());
                        responseDTO.setUrl(baseUrl);
                        return responseDTO;
                    }
                }
            }
        }

        String privateSkipUrl = getPrivateSkipUrl(userPin, doctorPin, doctorId);
        if(StringUtil.isNotBlank(privateSkipUrl)){
            responseDTO.setUrl(privateSkipUrl);
            return responseDTO;
        }
        log.info("AfterPreDiagorderServiceImpl -> queryLoggedAskDoctorJumpTarget 查无进行的问诊, request={}", request);
        //如果没有进行中的问诊单, 跳转到选择服务页面
        Map<String, Object> paramMap = new HashMap();
        paramMap.put("businessSource", businessSource);
        paramMap.put("userPin", userPin);
        paramMap.put("tenantType", tenantType);
        paramMap.put("doctorId", doctorId);
        paramMap.put("patientId", patientId);
        paramMap.put("hy_entry", hy_entry);
        String baseUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_12.getId());
        responseDTO.setUrl(baseUrl);
        return responseDTO;
    }


    private String getPrivateSkipUrl(String userPin,Long doctorId){
        return getPrivateSkipUrl(userPin, null, doctorId);
    }

    private String getPrivateSkipUrl(String userPin,String doctorPin,Long doctorId){
        List<IntHosPatientInfoDTO> intHosPatientInfoDTOS = patientHealthRecordRpc.getPatientInfoList(userPin);
        if(CollectionUtil.isEmpty(intHosPatientInfoDTOS)){
            return null;
        }
        Set<Long> patientIds = intHosPatientInfoDTOS.stream()
                .map(IntHosPatientInfoDTO::getPatientId)
                .collect(Collectors.toSet());

        MemberInfoQueryDTO memberInfoQueryDTO = new MemberInfoQueryDTO();
        memberInfoQueryDTO.setQueryType(3);
        memberInfoQueryDTO.setPatientPin(userPin);
        memberInfoQueryDTO.setDoctorId(doctorId);
        memberInfoQueryDTO.setMemberTypeList(Lists.newArrayList(2,4));

        List<MemberInfoDTO> memberInfoDTOS = memberInfoExportRpc.queryMultiDimensionByCondition(memberInfoQueryDTO);
        if (CollectionUtil.isEmpty(memberInfoDTOS)) {
            return null;
        }
        /*Date date = new Date();
        Optional<MemberInfoDTO> firstMemberOpt = memberInfoDTOS.stream()
                .filter(memberInfoDTO -> memberInfoDTO.getMemberStartTime().getTime() <= date.getTime()
                        && memberInfoDTO.getMemberEndTime().getTime() >= date.getTime() && patientIds.contains(memberInfoDTO.getPatientId())).max(Comparator.comparing(MemberInfoDTO::getMemberStartTime));
        if (!firstMemberOpt.isPresent()) {
            return null;
        }

        Map<String, Object> paramMap = Maps.newHashMap();
        MemberInfoDTO firstMember = firstMemberOpt.get();
        paramMap.put("diagId", firstMember.getDiagId());
        return this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_14.getId());*/

        //过滤得到进行中的私人医生订单
        Date date = new Date();
        List<MemberInfoDTO> inDiagMemberOpt = memberInfoDTOS.stream()
                .filter(memberInfoDTO -> memberInfoDTO.getMemberStartTime().getTime() <= date.getTime()
                        && memberInfoDTO.getMemberEndTime().getTime() >= date.getTime() && patientIds.contains(memberInfoDTO.getPatientId())).collect(Collectors.toList());

        if( CollectionUtil.isEmpty(inDiagMemberOpt) ){
            return null;
        }
        String skipUrl;
        if( Objects.equals(1,inDiagMemberOpt.size()) ){
            Map<String, Object> paramMap = Maps.newHashMap();
            MemberInfoDTO firstMember = inDiagMemberOpt.get(0);
            paramMap.put("diagId", firstMember.getDiagId());
            skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_14.getId());
            log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO SKIP_URL_14={}", skipUrl);
        }else{
            Map<String, Object> paramMap = Maps.newHashMap();
            skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_19.getId());
            log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO SKIP_URL_19={}", skipUrl);
        }
        return skipUrl;
    }

    private UserServicePackageAllFieldDTO getNewPrivateDoctor(String userPin,Long doctorId){
        // 查询新私人医生
        UserServicePackageDoctorsParam userServicePackageDoctorsParam = new UserServicePackageDoctorsParam();
        userServicePackageDoctorsParam.setUserPin(userPin);
        userServicePackageDoctorsParam.setDoctorIds(Lists.newArrayList(doctorId));
        userServicePackageDoctorsParam.setRightProvider(208);
        // TODO @张凯 处理一下 编译不通过
//        userServicePackageDoctorsParam.setServicePackageStatus(Lists.newArrayList(ServicePackageStatusExportEnum.EXCHANGED.getCode()));
        List<UserServicePackageAllFieldDTO> newPrivateDoctors = userBeneficialExportServiceRpc.queryPackageByPatientAndDoctorIds(userServicePackageDoctorsParam);
        if(CollectionUtil.isEmpty(newPrivateDoctors)){
            return null;
        }
        UserServicePackageAllFieldDTO userServicePackageAllFieldDTO = newPrivateDoctors.get(0);

        List<PatientBaseInfoDTO> patientBaseInfoDTOS = patientInfoQueryExportServiceRpc.queryPatientInfoList(userPin);

        if(CollectionUtil.isEmpty(patientBaseInfoDTOS)){
            return null;
        }

        return patientBaseInfoDTOS.stream()
                .filter(p -> Objects.equals(String.valueOf(p.getPatientId()), userServicePackageAllFieldDTO.getVicePin()))
                .findFirst()
                .map(patient -> userServicePackageAllFieldDTO)
                .orElse(null);
    }

    /**
     * 获得openId 多个公众号的所有openId
     *
     * @param appId
     * @param openId
     * @return
     */
    private List<WechatUserInfoDTO> getAllOpenId(String appId, String openId) {
        List<WechatUserInfoDTO> wxUserInfoList = wechatExportRpc.getWXUserInfoList(appId, openId);
        if (CollectionUtils.isEmpty(wxUserInfoList)) {
            return Collections.emptyList();
        }
        log.info("AfterPreDiagorderServiceImpl->getAllOpenId|获得所有openIds.appId:{},openId:{},openIds:{}", appId, openId, JsonUtil.toJSONString(wxUserInfoList));
        return wxUserInfoList;
    }

    /**
     * 获得医患 10001 订单
     *
     * @param userPin
     * @param doctorId
     * @return
     */
    private DiagInfoDTO get10001DiagByUserPin(String userPin, Long doctorId) {
        List<Map<String, Object>> maps = doctorPatientExportRpc.queryDiagAfterOrder(userPin, doctorId);
        if (CollectionUtils.isEmpty(maps)) {
            return null;
        }
        Map<String, Object> platformDiag = maps.get(0);
        DiagInfoDTO diagInfoDTO = JsonUtil.parseObject(JsonUtil.toJSONString(platformDiag), DiagInfoDTO.class);
        log.info("AfterPreDiagorderServiceImpl->get10001DiagIdByUserPin|返回医患10001订单,userPin:{},doctorId:{},diagInfoDTO:{}", userPin, doctorId, JsonUtil.toJSONString(diagInfoDTO));
        return diagInfoDTO;
    }

    /**
     * 获得医患 10001 问诊单id
     *
     * @param userPin
     * @param doctorId
     * @return
     */
    private List<Long> get10001DiagIdByUserPin(String userPin, Long doctorId) {
        QueryDoctorPatientDiagParam param = new QueryDoctorPatientDiagParam();
        param.setUserPin(userPin);
        param.setDoctorId(doctorId);
        param.setType(2);
        Map<String, Object> extraParams = new HashMap<>();
        extraParams.put("diagTypeList", Arrays.asList(DiagTypeEnum.AFTER_IMAGE_TEXT.getId()));
        param.setExtraParams(extraParams);
        log.info("AfterPreDiagorderServiceImpl->get10001DiagIdByUserPin, param:{}", JsonUtil.toJSONString(param));
        List<Long> diagIds = doctorPatientExportRpc.queryDiagIdList(param);
        log.info("AfterPreDiagorderServiceImpl->get10001DiagIdByUserPin, result,userPin:{},doctorId:{},diagIds:{}", userPin, doctorId, diagIds);
        return diagIds;
    }

    /**
     * 获得最新的relationId
     *
     * @param tenantType
     * @param patientId
     * @param doctorPin
     * @return
     */
    private PatientRelationBaseDTO getLastPatientRelationBaseDTO(String tenantType, Long patientId, String doctorPin) {
        DoctorPinPatientIdParam patientIdParam = new DoctorPinPatientIdParam();
        patientIdParam.setDoctorPin(doctorPin);
        patientIdParam.setPatientId(patientId);
        patientIdParam.setTenantType(tenantType);

        List<PatientRelationBaseDTO> batchRelation = imMessageExportRpc.getBatchRelation(Lists.newArrayList(patientIdParam));
        if (CollectionUtils.isEmpty(batchRelation)) {
            return null;
        }
        PatientRelationBaseDTO patientRelationBaseDTO = batchRelation.get(0);
        log.info("AfterPreDiagorderServiceImpl->getLastRelationId|tenantType:{},patientId:{},doctorPin:{},PatientRelationBaseDTO:{}", tenantType, patientId, doctorPin, JsonUtil.toJSONString(patientRelationBaseDTO));
        return patientRelationBaseDTO;
    }


    /**
     * 通过 医生id 获得 医生pin
     *
     * @param tenantType
     * @param doctorId
     * @return
     */
    private String getDoctorPinByDoctorId(String tenantType, Long doctorId) {
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setTenantId(tenantType);
        doctorDetailClientParam.setDoctorId(doctorId);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
        if (doctorInfoDetailClientDTO == null) {
            log.info("AfterPreDiagorderServiceImpl->getDoctorPinByDoctorId 查询医生数据异常:{}", JsonUtil.toJSONString(doctorDetailClientParam));
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String doctorPin = doctorInfoDetailClientDTO.getDoctorPin();
        log.info("AfterPreDiagorderServiceImpl->getDoctorPinByDoctorId|获得医生pin,doctorId:{},doctorPin:{}", doctorId, doctorPin);
        return doctorPin;
    }

    @Override
    public PreAfterDiagOrderDTO getPreAfterDiagOrderInfo(String userPin, Long doctorId, Integer businessType, Integer serviceTypeId) {
        if (doctorId == null || businessType == null || serviceTypeId == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        PreAfterDiagOrderDTO preAfterDiagOrderDTO = new PreAfterDiagOrderDTO();
        DoctorInfoForAfterDiagnoseDto dto = new DoctorInfoForAfterDiagnoseDto();
        // 默认是1展示我是他的xxx
        preAfterDiagOrderDTO.setTreatmentParam(1);
        log.info("AfterPreDiagorderServiceImpl#getPreAfterDiagOrderInfo -> doctorId={}, businessType={}, serviceTypeId={}", doctorId, businessType, serviceTypeId);
        JsfResult<DoctorDiagDTO> result = doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType(doctorId, businessType, serviceTypeId);
        log.info("AfterPreDiagorderServiceImpl#getPreAfterDiagOrderInfo -> result={}", JsonUtil.toJSONStringWithDateFormat(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            DoctorDiagDTO resultData = result.getData();
            dto.setDoctorId(resultData.getDoctorId());
            dto.setImageUrl(resultData.getDoctorHeadPic());
            dto.setDoctorName(resultData.getDoctorName());
            dto.setDoctorTitle(resultData.getDoctorTitleName());
            dto.setHospitalName(resultData.getHospitalName());
            dto.setSecondDepartId(resultData.getSecondDepartId());
            dto.setSecondDepartName(resultData.getSecondDepartName());
            // 诊后文案合规，需返给前端医生职业信息。与艳国沟通，该接口返回医生职业信息虽为List，实际只会存在一个元素，故get(0)
            List<ProfessionInfoDTO> professionInfoList = resultData.getProfessionInfoList();
            if (professionInfoList != null && professionInfoList.size() > 0) {
                ProfessionInfoDTO professionInfoDTO = professionInfoList.get(0);
                dto.setProfessionType(professionInfoDTO.getProfessionType());
                dto.setProfessionTypeName(professionInfoDTO.getProfessionName());
            }
            // 兜底：若无医生职业信息，当做医生处理
            else {
                dto.setProfessionType(ProfessionTypeEnum.PROFESSION_DOCTOR.getType());
                dto.setProfessionTypeName(ProfessionTypeEnum.PROFESSION_DOCTOR.getDesc());
            }
            // 诊后文案合规，返回不同的提示文案
            if (ProfessionTypeEnum.PROFESSION_DOCTOR.getType().equals(dto.getProfessionType())) {
                dto.setPromptMessage("请完善复诊信息，有机会获得京东健康优惠券大礼包");
            } else {
                dto.setPromptMessage("请完善用户信息，有机会获得京东健康优惠券大礼包");
            }
            // 默认诊后管理场景86,职业是非医则为361
            if (dto.getProfessionType() != 1) {
                preAfterDiagOrderDTO.setBusinessScene("361");
            } else {
                preAfterDiagOrderDTO.setBusinessScene("86");
            }
            // 新添加医生skuId
            for (DoctorSKUDTO doctorSKUDTO : resultData.getSkus()) {
                if (doctorSKUDTO.getBusinessType().intValue() == businessType.intValue()) {
                    dto.setSkuId(doctorSKUDTO.getSkuId());
                }
            }
            preAfterDiagOrderDTO.setDoctorInfo(dto);
            // 针灸师特殊逻辑，如果是针灸师businessScene传61，其他跟老的保持一致extendData中的extendData
            if (professionInfoList != null && professionInfoList.size() > 0) {
                for (ProfessionInfoDTO infoDTO : professionInfoList) {
                    if (ProfessionTypeEnum.PROFESSION_TCM_HEALTH_CARE.getType().equals(infoDTO.getProfessionType())) {
                        preAfterDiagOrderDTO.setTreatmentParam(2);
                        JSONObject extendData = new JSONObject();
                        extendData.put("professionType", infoDTO.getProfessionType());
                        preAfterDiagOrderDTO.setParamExtendData(extendData.toJSONString());
                        preAfterDiagOrderDTO.setBusinessScene("61");
                        break;
                    }
                }
            }
            // 用户报到是否需要上传病例逻辑
            registrationPicUpload(preAfterDiagOrderDTO, resultData);
            return preAfterDiagOrderDTO;
        }
        return null;
    }

    /**
     * 用户报到是否需要上传病例
     *
     * @param preAfterDiagOrderDTO 返回对象
     *                             由于诊后报道患者病历后置需求业务调整,以下代码从业务上已经废弃
     */
    @Deprecated
    private void registrationPicUpload(PreAfterDiagOrderDTO preAfterDiagOrderDTO, DoctorDiagDTO resultData) {
        // 异常情况默认可不上传病例
        preAfterDiagOrderDTO.setUploadPic(false);
        try {

            Boolean logicSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.REGISTRATION_PIC_UPLOAD_SWITCH, true);
            if (logicSwitch) {

                if (Objects.isNull(resultData.getDepartmentId()) && Objects.isNull(resultData.getSecondDepartId())) {
                    UmpUtil.getInstance().businessAlarm(UmpKeyConstant.REGISTRATION_PIC_UPLOAD, System.currentTimeMillis(), "该医生一级二级科室均为空!");
                    log.info("AfterPreDiagorderServiceImpl -> registrationPicUpload -> departmentId is null, resultData={}", JsonUtil.toJSONString(resultData));
                    return;
                }

                String departmentIdsConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.REGISTRATION_PIC_UPLOAD_DEPARTMENT_ID_KEY, "");
                if (StringUtil.isNotBlank(departmentIdsConfig)) {
                    String[] departmentIds = departmentIdsConfig.split(",");
                    log.info("AfterPreDiagorderServiceImpl -> registrationPicUpload -> departmentIds={}, departmentId={}, secondDepartId={}", JsonUtil.toJSONString(departmentIds), resultData.getDepartmentId(), resultData.getSecondDepartId());
                    if (ArrayUtils.contains(departmentIds, resultData.getDepartmentId().toString()) || ArrayUtils.contains(departmentIds, resultData.getSecondDepartId().toString())) {
                        preAfterDiagOrderDTO.setUploadPic(true);
                    }
                }

            } else {

                if (Objects.isNull(preAfterDiagOrderDTO.getDoctorInfo()) || Objects.isNull(preAfterDiagOrderDTO.getDoctorInfo().getDoctorId())) {
                    UmpUtil.getInstance().businessAlarm(UmpKeyConstant.REGISTRATION_PIC_UPLOAD, System.currentTimeMillis(), "用户报到是否需要上传病例逻辑异常!");
                    log.info("AfterPreDiagorderServiceImpl -> registrationPicUpload -> 用户报到是否需要上传病例逻辑异常!");
                    return;
                }

                DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
                doctorDetailClientParam.setDoctorId(Long.parseLong(preAfterDiagOrderDTO.getDoctorInfo().getDoctorId().toString()));
                if (StringUtil.isBlank(resultData.getTenantId())) {
                    doctorDetailClientParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
                } else {
                    doctorDetailClientParam.setTenantId(resultData.getTenantId());
                }
                DoctorInfoDetailClientDTO doctorInfo = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
                if (Objects.isNull(doctorInfo)) {
                    UmpUtil.getInstance().businessAlarm(UmpKeyConstant.REGISTRATION_PIC_UPLOAD, System.currentTimeMillis(), "用户报到是否需要上传病例逻辑未查到医生信息!");
                    log.info("AfterPreDiagorderServiceImpl -> registrationPicUpload -> 用户报到是否需要上传病例逻辑未查到医生信息!");
                    return;
                }

                if (Objects.isNull(doctorInfo.getDoctorTagDTOMap()) || Objects.isNull(doctorInfo.getDoctorTagDTOMap().get(1))) {
                    log.info("AfterPreDiagorderServiceImpl -> registrationPicUpload -> 用户报到是否需要上传病例逻辑医生信息内未查到有类型是1的标签集合!");
                    return;
                }

                log.info("AfterPreDiagorderServiceImpl -> registrationPicUpload -> DoctorTagDTOMap={}", JsonUtil.toJSONString(doctorInfo.getDoctorTagDTOMap()));
                List<DoctorTagClientDTO> doctorTags = doctorInfo.getDoctorTagDTOMap().get(1);
                if (CollectionUtil.isNotEmpty(doctorTags)) {
                    long size = doctorTags.stream().filter(dt -> dt.getDictionaryId().equals(10137L)).count();
                    if (size > 0) {
                        preAfterDiagOrderDTO.setUploadPic(true);
                    }
                }
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().businessAlarm(UmpKeyConstant.REGISTRATION_PIC_UPLOAD, System.currentTimeMillis(), "用户报到是否需要上传病例逻辑查询医生信息异常!");
            log.info("AfterPreDiagorderServiceImpl -> registrationPicUpload error", e);
        }
    }

    @Override
    public String getSkipUrl(Map<String, Object> paramMap, Integer skipType) {
        //获取ducc配置链接集合
        String urlListStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.AFTER_DIAG_SKIP_URL_LIST, "");
        List<AfterDiagDuccSkipUrlDTO> urlDTOList = JsonUtil.parseArray(urlListStr, AfterDiagDuccSkipUrlDTO.class);
        if (CollectionUtil.isEmpty(urlDTOList)) {
            log.info("AfterPreDiagorderServiceImpl->getSkipUrl|诊后跳转链接未配置, skipType={}", skipType);
            return "";
        }
        //过滤筛选跳转地址
        Optional<AfterDiagDuccSkipUrlDTO> optional = urlDTOList.stream().filter(item -> item.getSkipType().equals(skipType)).findFirst();
        if (!optional.isPresent()) {
            return "";
        }
        AfterDiagDuccSkipUrlDTO afterDiagDuccSkipUrlDTO = optional.get();
        String url = afterDiagDuccSkipUrlDTO.getAppUrl();
        url = StringReplaceUtil.replace(paramMap, url);
        return url;
    }
    private PatientInfoDetailDTO queryAfterDiagPatientInfoFass(Long doctorId, String userPin, String tenantId, Long rxId, Long patientId) {
        Map param = new HashMap<String,Object>();
        if(StringUtil.isBlank(tenantId)){
            tenantId = "JD8888";
        }

        param.put("doctorId",doctorId);
        param.put("userPin",userPin);
        param.put("tenantId",tenantId);
        param.put("rxId",rxId);
        param.put("patientId",patientId);
        String beanName = "queryAfterDiagPatientInfo"+tenantId;

        PatientInfoDetailDTO patientInfoDetail = (PatientInfoDetailDTO)vegaService.getData(beanName, param);
        log.info("AfterPreDiagorderServiceImpl->queryAfterDiagPatientInfoFass vegaService.getData patientInfoDetail:{}",JsonUtil.toJSONString(patientInfoDetail));
        return patientInfoDetail;
    }
}