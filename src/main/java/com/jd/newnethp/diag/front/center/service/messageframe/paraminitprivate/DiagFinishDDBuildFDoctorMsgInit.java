package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TenantTypeUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.PictureInfo;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DiagTypeCheckUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.LocaleResource;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.ReportExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.OrderListService;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.tenantcommon.TenantCommon;
import com.jd.newnethp.diag.message.center.export.util.DongDongSIdUtil;
import com.jd.newnethp.diag.patient.center.export.core.dto.*;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.FamilyServiceCardInnerData;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagChannelEnum;
import com.jd.newnethp.diag.review.center.export.dto.NewnethpFamilyDoctorFirstOrderDTO;
import com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum;
import com.jd.newnethp.trade.center.export.core.enums.OrderSourceEnum;
import com.jd.pop.patient.client.util.DateUtils;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * 问诊单完事件咚咚消息 - 家庭医生 单聊消息初始化
 *
 * @author chenweixu3
 * @date 2021-04-14 18:27
 */
@Service
public class DiagFinishDDBuildFDoctorMsgInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DiagFinishDDBuildFDoctorMsgInit.class);

    private final static String JSON_FIELD_NAME_MENTALITYERP = "mentalityErp";

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private OrderListService orderListService;
    @Autowired
    private ReportExportRpc reportExportRpc;
    @Autowired
    private OrderServiceRpc orderServiceRpc;
    @Resource
    private TenantCommon tenantCommon;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        DiagInfoTransferDTO diagFinishDDbuildFDoctorMsgList = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("DiagFinishDDBuildFDoctorMsgInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            if (StringUtil.isNotBlank(diagInfo.getUserPin()) && diagInfo.getBeneficialPackageId() != null) {
                NewnethpFamilyDoctorFirstOrderDTO familyDoctorFirstOrderDTO = orderListService.queryFamilyDoctorFirstOrderByUserPinAndBeneficialPackageId(diagInfo.getUserPin(), diagInfo.getBeneficialPackageId());
                if (familyDoctorFirstOrderDTO != null && StringUtil.isNotBlank(familyDoctorFirstOrderDTO.getSid())) {
                    // 查单聊最新单
                    PatientRelationBaseDTO patientRelationBaseDTO = reportExportRpc.getPatientRelationBysid(familyDoctorFirstOrderDTO.getSid());
                    if (patientRelationBaseDTO != null && patientRelationBaseDTO.getDiagId() != null) {
                        DiagDetailDTO diagDetailDTO = orderServiceRpc.getNethpDiagDetailByDiagId(patientRelationBaseDTO.getDiagId(), patientRelationBaseDTO.getUserPin());
                        if (diagDetailDTO != null) {
                            diagFinishDDbuildFDoctorMsgList = buildDiagInfoTransferDTO(diagDetailDTO.getDiagInfoDTO(), diagDetailDTO.getDiagExtendsInfoDTO());
                        }
                    }
                }
            }
        } catch (DataInitException de) {
            logger.error("DiagFinishDDBuildFDoctorMsgInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.error("DiagFinishDDBuildFDoctorMsgInit#initData -> has error", e);
        }
        logger.info("DiagFinishDDBuildFDoctorMsgInit#initData -> diagFinishDDbuildFDoctorMsgList={}", JsonUtil.toJSONString(diagFinishDDbuildFDoctorMsgList));
        return diagFinishDDbuildFDoctorMsgList;
    }

    private DiagInfoTransferDTO buildDiagInfoTransferDTO(DiagInfoDTO diagInfoDTO, DiagExtendsInfoDTO diagExtendsInfoDTO) {
        if (null == diagInfoDTO) {
            logger.debug("DiagFinishDDBuildFDoctorMsgInit#buildDiagInfoTransferDTO -> 问诊单为null，数据异常！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (diagInfoDTO.getCreated() == null) {
            logger.debug("DiagFinishDDBuildFDoctorMsgInit#buildDiagInfoTransferDTO -> 问诊单创建时间为null，数据异常！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DiagInfoTransferDTO diagInfoTransferDTO = new DiagInfoTransferDTO();
        diagInfoTransferDTO.setPlatformDiagId(diagInfoDTO.getPlatformDiagId());
        diagInfoTransferDTO.setBusinessType(diagInfoDTO.getBusinessType());
        diagInfoTransferDTO.setAppointmentPhone(diagInfoDTO.getAppointmentPhone());
        diagInfoTransferDTO.setAppointmentTime(diagInfoDTO.getAppointmentTime());
        diagInfoTransferDTO.setCancelCode(diagInfoDTO.getCancelCode());
        diagInfoTransferDTO.setCancelReason(diagInfoDTO.getCancelReason());
        diagInfoTransferDTO.setCancelReasonCode(diagInfoDTO.getCancelReasonCode());
        diagInfoTransferDTO.setDiagnoseEndTime(diagInfoDTO.getDiagnoseEndTime());
        diagInfoTransferDTO.setDiagnoseStatus(diagInfoDTO.getDiagnoseStatus());
        diagInfoTransferDTO.setCancelStatus(diagInfoDTO.getCancelStatus());
        diagInfoTransferDTO.setSubsystemDiagSource(diagInfoDTO.getSubsystemDiagSource());
        diagInfoTransferDTO.setDiagnoseStartTime(diagInfoDTO.getDiagnoseStartTime());
        diagInfoTransferDTO.setDiseaseDesc(diagInfoDTO.getDiseaseDesc());
        diagInfoTransferDTO.setOrderId(diagInfoDTO.getOrderId());
        diagInfoTransferDTO.setOrderTime(diagInfoDTO.getOrderTime());
        diagInfoTransferDTO.setPatientBirthday(diagInfoDTO.getPatientBirthday());
        diagInfoTransferDTO.setPatientSex(diagInfoDTO.getPatientSex());
        diagInfoTransferDTO.setPatientId(diagInfoDTO.getPatientId());
        diagInfoTransferDTO.setPatientName(diagInfoDTO.getPatientName());
        diagInfoTransferDTO.setServiceType(diagInfoDTO.getServiceType());
        diagInfoTransferDTO.setUserPhone(diagInfoDTO.getUserPhone());
        diagInfoTransferDTO.setPatientPhone(diagInfoDTO.getPatientPhone());
        diagInfoTransferDTO.setUserPin(diagInfoDTO.getUserPin());
        diagInfoTransferDTO.setTreatmentMessage(diagInfoDTO.getTreatmentMessage());
        diagInfoTransferDTO.setChannel(diagInfoDTO.getChannel());
        diagInfoTransferDTO.setDoctorName(StringUtils.isNotBlank(diagInfoDTO.getReceptionDoctorName()) ? diagInfoDTO.getReceptionDoctorName() : diagInfoDTO.getDoctorName());
        diagInfoTransferDTO.setReceptionDoctorName(diagInfoDTO.getReceptionDoctorName());
        diagInfoTransferDTO.setDoctorId(diagInfoDTO.getReceptionDoctorId() != null ? diagInfoDTO.getReceptionDoctorId() : diagInfoDTO.getDoctorId());
        diagInfoTransferDTO.setDoctorPin(StringUtils.isNotBlank(diagInfoDTO.getReceptionDoctorPin()) ? diagInfoDTO.getReceptionDoctorPin() : diagInfoDTO.getDoctorPin());
        diagInfoTransferDTO.setReceptionDoctorPin(diagInfoDTO.getReceptionDoctorPin());
        diagInfoTransferDTO.setPayStatu(diagInfoDTO.getPayStatus());
        diagInfoTransferDTO.setBusinessData(diagInfoDTO.getBusinessData());
        diagInfoTransferDTO.setDiagType(diagInfoDTO.getDiagType());
        diagInfoTransferDTO.setReplyLimitNumbers(diagInfoDTO.getReplyLimitNumbers());
        diagInfoTransferDTO.setDiagLimitTimes(diagInfoDTO.getDiagLimitTimes());
        diagInfoTransferDTO.setMentalityErp(resolveMentalityErp(diagInfoDTO));
        diagInfoTransferDTO.setEvaluated(diagInfoDTO.getEvaluated());
        diagInfoTransferDTO.setVenderId(diagInfoDTO.getVenderId());
        try {
            if(tenantCommon.enablePublicPrivateTenant()){
                //适配公私域打通
                String venderName = TenantTypeUtil.getVenderName(diagInfoDTO.getTenantType());
                if(!StringUtil.isBlank(venderName)){
                    diagInfoTransferDTO.setVenderName(venderName);
                }else{
                    diagInfoTransferDTO.setVenderName(Objects.requireNonNull(VenderIdEnum.fromCode(diagInfoDTO.getVenderId())).getDesc());
                }
            }else{
                diagInfoTransferDTO.setVenderName(Objects.requireNonNull(VenderIdEnum.fromCode(diagInfoDTO.getVenderId())).getDesc());
            }
        } catch (Exception e) {
            diagInfoTransferDTO.setVenderName("");
        }
        diagInfoTransferDTO.setPayTime(diagInfoDTO.getPayTime());
        diagInfoTransferDTO.setSidStyle(DongDongSIdUtil.resolveSidStyleByInnerBusinessDataInDiagInfo(diagInfoDTO.getInnerBusinessData()));
        diagInfoTransferDTO.setReceptionFirstDepartmentName(diagInfoDTO.getReceptionFirstDepartmentName() == null ? "" : diagInfoDTO.getReceptionFirstDepartmentName());
        diagInfoTransferDTO.setReceptionSecondDepartmentName(diagInfoDTO.getReceptionSecondDepartmentName() == null ? "" : diagInfoDTO.getReceptionSecondDepartmentName());
        diagInfoTransferDTO.setFirstDepartmentName(diagInfoDTO.getFirstDepartmentName());
        diagInfoTransferDTO.setSecondDepartmentName(diagInfoDTO.getSecondDepartmentName());
        diagInfoTransferDTO.setPayTime(diagInfoDTO.getPayTime());
        diagInfoTransferDTO.setOrderSum(diagInfoDTO.getOrderSum());
        diagInfoTransferDTO.setReceptionHospitalName(diagInfoDTO.getReceptionHospitalName());
        diagInfoTransferDTO.setReceptionAssistantDoctorPin(diagInfoDTO.getReceptionAssistantDoctorPin());
        diagInfoTransferDTO.setInnerBusinessData(diagInfoDTO.getInnerBusinessData());
        if (diagExtendsInfoDTO != null) {
            diagInfoTransferDTO.setDiseasePic(diagExtendsInfoDTO.getDiseasePic());
            diagInfoTransferDTO.setReceptionDocJobType(diagExtendsInfoDTO.getReceptionDocJobType());
        }
        diagInfoTransferDTO.setReportId(resolveReportId(diagInfoDTO));
        // 问诊表信息
        configDiagToolInfo(diagInfoDTO, diagInfoTransferDTO);
        diagInfoTransferDTO.setTenantType(diagInfoDTO.getTenantType());
        diagInfoTransferDTO.setLocale(whetherGlobalDiag(diagInfoTransferDTO));
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
        if (innerBusinessData != null) {
            diagInfoTransferDTO.setInnerBusinessDataObj(innerBusinessData);
            FamilyServiceCardInnerData familyServiceCardInnerData = innerBusinessData.getFamilyServiceCardInnerData();
            if (familyServiceCardInnerData != null) {
                diagInfoTransferDTO.setBeneficialId(familyServiceCardInnerData.getBeneficialId());
                diagInfoTransferDTO.setBeneficialAttribute(familyServiceCardInnerData.getBeneficialAttribute());
                diagInfoTransferDTO.setBeneficialPackageId(familyServiceCardInnerData.getPackageId());
            }
        }
        diagInfoTransferDTO.setTeamId(resolveTeamId(diagInfoDTO));
        diagInfoTransferDTO.setGid(diagInfoDTO.getGid());
        JSONObject businessData = JsonUtil.parseObject(diagInfoDTO.getBusinessData());
        if (businessData != null) {
            String assistantPin = (String) businessData.get("assistantPin");
            diagInfoTransferDTO.setAssistantPin(assistantPin);
            if (businessData.containsKey("beneficialPackageId")) {
                // 家庭医生付费定向单群聊 透传权益包id
                diagInfoTransferDTO.setBeneficialPackageId(businessData.getLong("beneficialPackageId"));
            }
        }
        diagInfoTransferDTO.setSid(diagInfoDTO.getSid());
        diagInfoTransferDTO.setAiPreDiagSummary(resolveAiPreDiagSummary(diagInfoDTO));
        // 会诊相关信息
        buildConsultationInfo(diagInfoDTO, diagInfoTransferDTO);
        // setPatientAgeString
        diagInfoTransferDTO.setPatientAgeString(LocaleResource.getI18nAge(DateUtils.birthdayToAge(diagInfoTransferDTO.getPatientBirthday(), diagInfoTransferDTO.getOrderTime()), diagInfoTransferDTO.getLocale()));
        // setBaseAmPm
        setBaseAmPm(businessData, diagInfoTransferDTO);
        // setCustomerJsonData
        setCustomerJsonData(businessData, diagInfoTransferDTO);
        // setBaseCardHintContent
        setBaseCardHintContent(innerBusinessData, diagInfoTransferDTO);
        // setBaseDiagTypeDesc
        setBaseDiagTypeDesc(diagInfoTransferDTO);
        // setBaseResetDoctorPin
        setBaseResetDoctorPin(diagInfoTransferDTO);
        // setBaseSid
        setBaseSid(diagInfoTransferDTO);
        return diagInfoTransferDTO;
    }

    private String resolveMentalityErp(DiagInfoDTO diagInfoDTO) {
        String innerBusinessData = diagInfoDTO.getInnerBusinessData();
        if (!StringUtils.isBlank(innerBusinessData)) {
            try {
                JSONObject jsonObject = JsonUtil.parseObject(innerBusinessData);
                if (jsonObject != null && jsonObject.containsKey(JSON_FIELD_NAME_MENTALITYERP)) {
                    return jsonObject.getString(JSON_FIELD_NAME_MENTALITYERP);
                }
            } catch (Exception e) {
                logger.debug("DiagFinishDDBuildFDoctorMsgInit#resolveMentalityErp -> has error", e);
            }
        }
        return null;
    }

    private String resolveReportId(DiagInfoDTO diagInfoDTO) {
        String businessData = diagInfoDTO.getBusinessData();
        try {
            if (!StringUtil.isEmpty(businessData)) {
                JSONObject jsonObject = JsonUtil.parseObject(businessData);
                if (jsonObject != null && jsonObject.containsKey("reportId")) {
                    return jsonObject.getString("reportId");
                }
            }
        } catch (Exception e) {
            logger.debug("DiagFinishDDBuildFDoctorMsgInit#resolveReportId -> has error", e);
        }
        return null;
    }

    private void configDiagToolInfo(DiagInfoDTO refDiagInfoDTO, DiagInfoTransferDTO diagInfoTransferDTO) {
        String businessData = refDiagInfoDTO.getBusinessData();
        if (!StringUtils.isBlank(businessData)) {
            try {
                JSONObject jsonObject = JsonUtil.parseObject(businessData);
                if (jsonObject != null) {
                    Long toolId = jsonObject.getLong("toolId");
                    Long ticketId = jsonObject.getLong("ticketId");
                    if (toolId != null && ticketId != null) {
                        diagInfoTransferDTO.setDiagToolId(toolId);
                        diagInfoTransferDTO.setDiagTicketId(ticketId);
                    }
                }
            } catch (Exception e) {
                logger.debug("DiagFinishDDBuildFDoctorMsgInit#configDiagToolInfo -> has error", e);
            }
        }
    }

    private Locale whetherGlobalDiag(DiagInfoTransferDTO diagInfoTransferDTO) {
        Locale locale = Locale.CHINA;
        if (diagInfoTransferDTO == null || StringUtil.isEmpty(diagInfoTransferDTO.getInnerBusinessData())) {
            return locale;
        }
        InnerBusinessData innerBusinessData = null;
        try {
            innerBusinessData = JsonUtil.parseObject(diagInfoTransferDTO.getInnerBusinessData(), InnerBusinessData.class);
        } catch (Exception e) {
            // do nothing
        }
        if (innerBusinessData != null && BusinessSceneEnum.OVERSEAS.getType().equals(innerBusinessData.getBusinessScene())) {
            locale = Locale.US;
        }
        return locale;
    }

    private Long resolveTeamId(DiagInfoDTO diagInfoDTO) {
        String businessData = diagInfoDTO.getBusinessData();
        try {
            if (!StringUtil.isEmpty(businessData)) {
                JSONObject jsonObject = JsonUtil.parseObject(businessData);
                if(jsonObject != null && jsonObject.containsKey("teamId")) {
                    return jsonObject.getLong("teamId");
                }
            }
        } catch (Exception e) {
            logger.debug("DiagFinishDDBuildFDoctorMsgInit#resolveTeamId -> has error", e);
        }
        return null;
    }

    private String resolveAiPreDiagSummary(DiagInfoDTO diagInfoDTO) {
        String innerBusinessData = diagInfoDTO.getInnerBusinessData();
        if (!StringUtils.isBlank(innerBusinessData)) {
            try {
                InnerBusinessData ibd = JsonUtil.parseObject(innerBusinessData, InnerBusinessData.class);
                if (ibd != null && !StringUtil.isBlank(ibd.getAiPreDiagSummary())) {
                    return ibd.getAiPreDiagSummary();
                }
            } catch (Exception e) {
                logger.debug("DiagFinishDDBuildFDoctorMsgInit#resolveAiPreDiagSummary -> has error", e);
            }
        }
        return null;
    }

    private void buildConsultationInfo(DiagInfoDTO refDiagInfoDTO, DiagInfoTransferDTO diagInfoTransferDTO){
        String businessData = refDiagInfoDTO.getBusinessData();
        if (!StringUtils.isBlank(businessData)) {
            try {
                JSONObject jsonObject = JsonUtil.parseObject(businessData);
                if (jsonObject != null) {
                    Long baseDiagId = jsonObject.getLong("baseDiagId");
                    String gdiagSid = jsonObject.getString("gdiagSid");
                    Long gdiagId = jsonObject.getLong("gdiagId");
                    String receptionDoctorPin = jsonObject.getString("receptionDoctorPin");
                    String sponsorDoctorPin = jsonObject.getString("sponsorDoctorPin");
                    String sponsorDoctorName = jsonObject.getString("sponsorDoctorName");
                    if (baseDiagId != null && gdiagSid != null) {
                        diagInfoTransferDTO.setBaseDiagId(baseDiagId);
                        diagInfoTransferDTO.setGdiagSid(gdiagSid);
                        diagInfoTransferDTO.setGdiagId(gdiagId);
                        diagInfoTransferDTO.setGdiagReceptionDoctorPin(receptionDoctorPin);
                        diagInfoTransferDTO.setGdiagSponsorDoctorPin(sponsorDoctorPin);
                        diagInfoTransferDTO.setGdiagSponsorDoctorName(sponsorDoctorName);
                    }
                }
            } catch (Exception e) {
                logger.debug("DiagFinishDDBuildFDoctorMsgInit#buildConsultationInfo -> has error", e);
            }
        }
    }

    private void setBaseAmPm(JSONObject businessData, DiagInfoTransferDTO diagInfoTransferDTO) {
        if (null != businessData && null != businessData.getInteger("segment")) {
            switch (businessData.getInteger("segment")){
                case 1:
                    diagInfoTransferDTO.setBaseAmPm("上午");
                    break;
                case 2:
                    diagInfoTransferDTO.setBaseAmPm("下午");
                    break;
                case 3:
                    diagInfoTransferDTO.setBaseAmPm("晚上");
                    break;
                default:
                    break;
            }
        }
    }

    private void setCustomerJsonData(JSONObject businessData, DiagInfoTransferDTO diagInfoTransferDTO) {
        // 1. 大图
        Map<String, Object> customerJsonDataMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(diagInfoTransferDTO.getPicInfos())) {
            List<PictureInfo> pictureInfos = new ArrayList<>();
            for (PicInfoDTO picInfoDTO : diagInfoTransferDTO.getPicInfos()) {
                PictureInfo pictureInfo = bulidPictureInfo(picInfoDTO);
                pictureInfos.add(pictureInfo);
            }
            customerJsonDataMap.put("pictureInfos", pictureInfos);
        }
        // 2. reportId
        if (null != businessData && businessData.containsKey("reportId") && StringUtil.isNotBlank(businessData.getString("reportId"))) {
            customerJsonDataMap.put("reportId", businessData.getString("reportId"));
            customerJsonDataMap.put("reportType", 1);
            if(businessData.containsKey("reportSourceId")){
                customerJsonDataMap.put("reportSourceId",businessData.getInteger("reportSourceId"));
            }
            if(diagInfoTransferDTO.getInnerBusinessDataObj() != null){
                customerJsonDataMap.put("businessScene",diagInfoTransferDTO.getInnerBusinessDataObj().getBusinessScene());
            }
        }
        diagInfoTransferDTO.setCustomerJsonData(JsonUtil.toJSONString(customerJsonDataMap));
    }

    private PictureInfo bulidPictureInfo(PicInfoDTO picInfoDTO){
        PictureInfo pictureInfo = new PictureInfo();
        pictureInfo.setOriginalImgKey(picInfoDTO.getPicKey());
        if (picInfoDTO.getPicInfoDTO() != null) {
            pictureInfo.setOriginalImgUrl(picInfoDTO.getPicInfoDTO().getUrlInfo());
            pictureInfo.setOriginalImgHeight(picInfoDTO.getPicInfoDTO().getPicHigh());
            pictureInfo.setOriginalImgWidth(picInfoDTO.getPicInfoDTO().getPicWide());
        }
        if (picInfoDTO.getSmallPicInfoDTO() != null) {
            pictureInfo.setCompressImgHeight(picInfoDTO.getSmallPicInfoDTO().getPicHigh());
            pictureInfo.setCompressImgWidth(picInfoDTO.getSmallPicInfoDTO().getPicWide());
            pictureInfo.setCompressImgUrl(picInfoDTO.getSmallPicInfoDTO().getUrlInfo());
            pictureInfo.setCompressImgShortUrl(picInfoDTO.getSmallPicInfoDTO().getCompressUrl());
        }
        return pictureInfo;
    }

    private void setBaseCardHintContent(InnerBusinessData innerBusinessData, DiagInfoTransferDTO diagInfoTransferDTO) {
        // 公私域打通，新增私域医院不展示温馨提示
        if (!duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.PUBLIC_PRIVATE_TENANT_LIST, diagInfoTransferDTO.getTenantType())) {
            if (null != innerBusinessData) {
                if (com.jd.newnethp.trade.center.export.core.enums.BusinessSceneEnum.NUTRITIONAL_DEPARTMENT_SKU.getType().equals(innerBusinessData.getBusinessScene())) {
                    // 提示信息：互联网医院将保证您的隐私安全，请放心咨询。
                    diagInfoTransferDTO.setBaseCardHintContent(LocaleResource.getI18nMsg("互联网医院将保证您的隐私安全，请放心咨询。", diagInfoTransferDTO.getLocale()));
                } else {
                    diagInfoTransferDTO.setBaseCardHintContent(LocaleResource.getI18nMsg("互联网医院将保证您的隐私安全，请放心与医生问诊。", diagInfoTransferDTO.getLocale()));
                }
            } else {
                diagInfoTransferDTO.setBaseCardHintContent(LocaleResource.getI18nMsg("互联网医院将保证您的隐私安全，请放心与医生问诊。", diagInfoTransferDTO.getLocale()));
            }
        }
    }

    private void setBaseDiagTypeDesc(DiagInfoTransferDTO diagInfoTransferDTO) {
        Long venderId = diagInfoTransferDTO.getVenderId();
        Integer diagType = diagInfoTransferDTO.getDiagType();
        DiagTypeEnum diagTypeEnum = DiagTypeEnum.fromCode(diagType);
        String baseDiagTypeDesc = null;
        if (diagTypeEnum == null) {
            baseDiagTypeDesc = StringUtil.EMPTY;
        } else if (VenderIdEnum.BDSGYY.getId().equals(venderId)) {
            baseDiagTypeDesc = StringUtil.EMPTY;
        } else {
            switch (diagTypeEnum) {
                case IMAGE_TEXT_YUN_DTP:
                    baseDiagTypeDesc = "云DTP";
                    break;
                case AFTER_IMAGE_TEXT:
                    baseDiagTypeDesc = "诊后管理";
                    break;
                case PHONE:
                    baseDiagTypeDesc = "电话问诊";
                    break;
                case IMAGE_TEXT_COMMON:
                    if (VenderIdEnum.ANDING.getId().equals(venderId) || VenderIdEnum.HNZYY.getId().equals(venderId) || VenderIdEnum.NANKAI.getId().equals(venderId)) {
                        baseDiagTypeDesc = "在线复诊";
                        break;
                    } else {
                        baseDiagTypeDesc = LocaleResource.getI18nMsg("普通图文", diagInfoTransferDTO.getLocale());
                        break;
                    }
                case IMAGE_TEXT_DRUG_STORE_DIAG:
                    baseDiagTypeDesc = "药诊店";
                    break;
                case IMAGE_TEXT_FAMILY_SERVICE_PACK:
                    baseDiagTypeDesc = "私人医生服务";
                    break;
                case IMAGE_TEXT_PHYSICAL_EXAMINATION:
                    baseDiagTypeDesc = "员工体检";
                    break;
                case IMAGE_TEXT_FAST_DIAG:
                    if (DiagTypeCheckUtil.whetherReportReadingOrder(diagInfoTransferDTO)) {
                        baseDiagTypeDesc = "报告解读";
                        break;
                    } else if (DiagTypeCheckUtil.whetherMedicineEnterpriseSkuOrder(diagInfoTransferDTO)) {
                        baseDiagTypeDesc = "健康咨询";
                        break;
                    } else {
                        baseDiagTypeDesc = "极速问诊";
                        break;
                    }
                case IMAGE_TEXT_SHOP_RX_DIAG:
                    baseDiagTypeDesc = "购药店送";
                    break;
                case IMAGE_TEXT_MEDICINE_RX_DIAG:
                    baseDiagTypeDesc = "复诊续方";
                    break;
                case VIDEO:
                    baseDiagTypeDesc = "视频问诊";
                    break;
                case PHONE_MENTALITY:
                    baseDiagTypeDesc = "心理咨询";
                    break;
                case IMAGE_TEXT_FULL_TIME:
                    baseDiagTypeDesc = "秒问京医";
                    break;
                case IMAGE_TEXT_HEALTH_INQUIRY:
                    baseDiagTypeDesc = "健康咨询";
                    break;
                case IMAGE_TEXT_SPECIAL_SERVICE:
                    baseDiagTypeDesc = "特需服务";
                    break;
                case IMAGE_TEXT_FDOCTOR_SINGLE_SERVICE:
                case IMAGE_TEXT_FDOCTOR_GROUP_SERVICE:
                case IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE:
                    baseDiagTypeDesc = "家庭医生";
                    break;
                case IMAGE_TEXT_EXPERT_TEAM:
                    baseDiagTypeDesc = "团队问诊";
                    break;
                case PHONE_FAST_DIAG:
                    baseDiagTypeDesc = "极速电话";
                    break;
                default:
                    baseDiagTypeDesc = StringUtil.EMPTY;
                    break;
            }
        }
        diagInfoTransferDTO.setBaseDiagTypeDesc(baseDiagTypeDesc);
    }

    private void setBaseResetDoctorPin(DiagInfoTransferDTO diagInfoTransferDTO) {
        String baseResetDoctorPin = diagInfoTransferDTO.getDoctorPin();
        if (!StringUtil.isBlank(diagInfoTransferDTO.getReceptionAssistantDoctorPin())) {
            baseResetDoctorPin = diagInfoTransferDTO.getReceptionAssistantDoctorPin();
        }
        if (!StringUtil.hasBlank(diagInfoTransferDTO.getToPin())){
            baseResetDoctorPin = diagInfoTransferDTO.getToPin();
        }
        diagInfoTransferDTO.setBaseResetDoctorPin(baseResetDoctorPin);
    }

    private void setBaseSid(DiagInfoTransferDTO diagInfoTransferDTO) {
        String baseSid = null;
        try {
            String gid = diagInfoTransferDTO.getGid();
            String sid = diagInfoTransferDTO.getSid();
            Integer sidStyle = diagInfoTransferDTO.getSidStyle();
            if (StringUtil.isNotBlank(gid)) {
                baseSid = gid;
            } else if (StringUtil.isNotBlank(sid)) {
                baseSid = sid;
            } else {
                // 药诊店bpin
                if (DiagTypeCheckUtil.whetherYaoZhenDianBpinOrder(diagInfoTransferDTO.getDiagType(), diagInfoTransferDTO.getSubsystemDiagSource())) {
                    baseSid = DongDongSIdUtil.genSid1(diagInfoTransferDTO.getPlatformDiagId(), DongDongSIdUtil.SID_STYLE_WITH_DIAGID);
                }
                // 百度 || 名医汇
                else if (OrderSourceEnum.BAIDU_DIAGNOSE.getId().equals(diagInfoTransferDTO.getSubsystemDiagSource()) || OrderSourceEnum.MINGYIHUI_DIAGNOSE.getId().equals(diagInfoTransferDTO.getSubsystemDiagSource())) {
                    if (DiagChannelEnum.BAIDU_HAS_JDPIN.getChannel().equals(diagInfoTransferDTO.getChannel())) {
                        baseSid = DongDongSIdUtil.genSid2(diagInfoTransferDTO.getPatientId(), diagInfoTransferDTO.getDoctorPin(), DongDongSIdUtil.SID_STYLE_WITH_PATIENTID_AND_DOCTORPIN);
                    } else {
                        baseSid = DongDongSIdUtil.genSid1(diagInfoTransferDTO.getPlatformDiagId(), DongDongSIdUtil.SID_STYLE_WITH_DIAGID);
                    }
                }
                else if (sidStyle == null || DongDongSIdUtil.SID_STYLE_WITH_DIAGID.equals(sidStyle)) {
                    baseSid = DongDongSIdUtil.genSid1(diagInfoTransferDTO.getPlatformDiagId(), sidStyle);
                }
                else if (DongDongSIdUtil.SID_STYLE_WITH_PATIENTID_AND_DOCTORPIN.equals(sidStyle)) {
                    baseSid = DongDongSIdUtil.genSid2(diagInfoTransferDTO.getPatientId(), diagInfoTransferDTO.getDoctorPin(), sidStyle);
                }
                else if (DongDongSIdUtil.SID_STYLE_WITH_RIGHTSID_AND_USERPIN.equals(sidStyle)) {
                    baseSid = DongDongSIdUtil.genSid5(diagInfoTransferDTO.getBeneficialId(), diagInfoTransferDTO.getUserPin(), sidStyle);
                }
            }
        } catch (Exception e) {
            logger.debug("DiagInfoInit#setBaseSid -> has error", e);
        }
        diagInfoTransferDTO.setBaseSid(baseSid);
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_DIAGFINISHDDBUILDFDOCTORMSGLIST_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_DIAGFINISHDDBUILDFDOCTORMSGLIST_OF_MESSAGE_DATA_INIT.getKey();
    }

}