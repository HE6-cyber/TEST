package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.alibaba.fastjson.JSONObject;
import com.jd.health.medical.examination.export.dto.CheckReportUrlDTO;
import com.jd.health.medical.examination.export.param.QueryCheckReportParam;
import com.jd.health.medical.examination.export.service.CheckReportForManExportService;
import com.jd.healthy.cloud.pacs.export.workflow.dto.ReportMsgDetailDto;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TenantTypeUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.PictureInfo;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.OperateSourceEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.util.CustomerJsonDataUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DiagTypeCheckUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.LocaleResource;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.cloudvideo.ApplyReportExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.tenantcommon.TenantCommon;
import com.jd.newnethp.diag.message.center.export.util.DongDongSIdUtil;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagExtendsInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.PicInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.FamilyServiceCardInnerData;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagChannelEnum;
import com.jd.newnethp.trade.center.export.core.enums.BusinessSceneEnum;
import com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum;
import com.jd.newnethp.trade.center.export.core.enums.OrderSourceEnum;
import com.jd.pop.patient.client.util.DateUtils;
import com.jd.ump.profiler.CallerInfo;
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
 * DiagInfoOfflinelnit
 *
 * @author niutieliang
 * @date 2022-07-08 16:02
 */
@Service
public class DiagInfoOfflinelnit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DiagInfoOfflinelnit.class);

    private final static String JSON_FIELD_NAME_MENTALITYERP = "mentalityErp";

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private OrderServiceRpc orderServiceRpc;
    @Autowired
    private CheckReportForManExportService checkReportForManExportService;
    @Resource
    private TenantCommon tenantCommon;
    @Autowired
    private ApplyReportExportServiceRpc applyReportExportServiceRpc;

    @Autowired
    private CustomerJsonDataUtil customerJsonDataUtil;


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        DiagInfoTransferDTO diagInfo = null;
        try {
            if (sendMessageData.getParam().get("diagId")==null){
                return null;
            }
            Long diagId = Long.valueOf(sendMessageData.getParam().get("diagId") + "");
            Object userPinObj=sendMessageData.getParam().get("userPin");
            String userPin = userPinObj==null?null:userPinObj.toString();
            logger.debug("DiagInfoOfflinelnit#initData -> orderServiceRpc.getNethpDiagDetailByDiagId 入参 diagId={}, userPin={}", diagId, userPin);
            DiagDetailDTO diagDetailDTO = orderServiceRpc.getNethpDiagDetailByDiagId(diagId, userPin);
            logger.debug("DiagInfoOfflinelnit#initData -> orderServiceRpc.getNethpDiagDetailByDiagId 返回 result={}", JsonUtil.toJSONStringWithDateFormat(diagDetailDTO));
            diagInfo = buildDiagInfoTransferDTO(diagDetailDTO.getDiagInfoDTO(), diagDetailDTO.getDiagExtendsInfoDTO());
        } catch (Exception e) {
            logger.debug("DiagInfoOfflinelnit#initData -> has error", e);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        }
        logger.info("DiagInfoOfflinelnit#initData -> diagInfo={}", JsonUtil.toJSONString(diagInfo));
        return diagInfo;
    }

    private DiagInfoTransferDTO buildDiagInfoTransferDTO(DiagInfoDTO diagInfoDTO, DiagExtendsInfoDTO diagExtendsInfoDTO) {
        if (null == diagInfoDTO) {
            logger.debug("DiagInfoOfflinelnit#buildDiagInfoTransferDTO -> 问诊单为null，数据异常！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (diagInfoDTO.getCreated() == null) {
            logger.debug("DiagInfoOfflinelnit#buildDiagInfoTransferDTO -> 问诊单创建时间为null，数据异常！");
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
        diagInfoTransferDTO.setReceptionFirstDepartmentCode(diagInfoDTO.getReceptionFirstDepartmentCode());
        diagInfoTransferDTO.setReceptionFirstDepartmentName(diagInfoDTO.getReceptionFirstDepartmentName());
        diagInfoTransferDTO.setReceptionSecondDepartmentCode(diagInfoDTO.getReceptionSecondDepartmentCode());
        diagInfoTransferDTO.setReceptionSecondDepartmentName(diagInfoDTO.getReceptionSecondDepartmentName());
        diagInfoTransferDTO.setPayStatu(diagInfoDTO.getPayStatus());
        diagInfoTransferDTO.setBusinessData(diagInfoDTO.getBusinessData());
        diagInfoTransferDTO.setDiagType(diagInfoDTO.getDiagType());
        diagInfoTransferDTO.setReplyLimitNumbers(diagInfoDTO.getReplyLimitNumbers());
        diagInfoTransferDTO.setDiagLimitTimes(diagInfoDTO.getDiagLimitTimes());
        diagInfoTransferDTO.setMentalityErp(resolveMentalityErp(diagInfoDTO));
        diagInfoTransferDTO.setEvaluated(diagInfoDTO.getEvaluated());
        diagInfoTransferDTO.setVenderId(diagInfoDTO.getVenderId());
        diagInfoTransferDTO.setAppointmentTimeStr(DateUtil.formatDate(diagInfoDTO.getAppointmentTime(), FrontConstant.DATE_TIME_FORMAT));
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
            diagInfoTransferDTO.setPicInfos(diagExtendsInfoDTO.getPicInfos());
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
        //医生服务ID
        if(diagInfoDTO.getSkuId()!=null){
            diagInfoTransferDTO.setSkuId(diagInfoDTO.getSkuId());
        }
        // setBaseAmPm
        setBaseAmPm(businessData, diagInfoTransferDTO);
        // setCustomerJsonData
        boolean isXNKY = setCustomerJsonData(businessData, diagInfoTransferDTO);
        // setBaseCardHintContent
        setBaseCardHintContent(innerBusinessData, diagInfoTransferDTO);
        // setBaseDiagTypeDesc
        setBaseDiagTypeDesc(diagInfoTransferDTO, isXNKY);
        // setBaseResetDoctorPin
        setBaseResetDoctorPin(diagInfoTransferDTO);
        // setBaseSid
        setBaseSid(diagInfoTransferDTO);
        // set-CANCALED_HAVE_IN_HAND-sms-CancelReason
        setCancelReasonForCANCALED_HAVE_IN_HAND(diagInfoTransferDTO);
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
                logger.debug("DiagInfoOfflinelnit#resolveMentalityErp -> has error", e);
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
            logger.debug("DiagInfoOfflinelnit#resolveReportId -> has error", e);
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
                logger.debug("DiagInfoInit#configDiagToolInfo -> has error", e);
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
            logger.debug("DiagInfoInit#resolveTeamId -> has error", e);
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
                logger.debug("DiagInfoInit#resolveAiPreDiagSummary -> has error", e);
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
                logger.debug("DiagInfoInit#buildConsultationInfo -> has error", e);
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

    /**
     * 设置CustomerJsonData
     * 当为小鸟快验时，返回true，否则false
     */
    private boolean setCustomerJsonData(JSONObject businessData, DiagInfoTransferDTO diagInfoTransferDTO) {
        boolean isXNKY = false;
        InnerBusinessData innerBusinessData = diagInfoTransferDTO.getInnerBusinessDataObj();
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
                customerJsonDataMap.put("businessScene",innerBusinessData.getBusinessScene());
            }
        }
        customerJsonDataUtil.setCardHospitalIconByTenantType(customerJsonDataMap,diagInfoTransferDTO.getTenantType(),innerBusinessData.getBusinessScene());
        // 小鸟快验
        try {
            if (innerBusinessData != null && Integer.valueOf(1).equals(innerBusinessData.getBusinessScene()) || Integer.valueOf(47).equals(innerBusinessData.getBusinessScene())) {
                List<Long> reportIdList = innerBusinessData.getReportIdList();
                if (org.apache.commons.collections.CollectionUtils.isEmpty(reportIdList)) {
                    logger.debug("DiagInfoInit#setCustomerJsonData -> businessScene=1or47 but reportIdList is null");
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "DiagInfoInit#setCustomerJsonData -> businessScene=1or47 but reportIdList is null");
                }
                List<String> reportIds = new ArrayList<>();
                for (Long id : reportIdList){
                    reportIds.add(String.valueOf(id));
                }
                List<CheckReportUrlDTO> checkReportUrlDTOList = getCheckReportByOrderIdReportIds(reportIds, diagInfoTransferDTO.getUserPin());
                if (org.apache.commons.collections.CollectionUtils.isEmpty(checkReportUrlDTOList)){
                    logger.debug("DiagInfoInit#setCustomerJsonData -> checkReportUrlDTOList is null");
                    throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "DiagInfoInit#setCustomerJsonData -> checkReportUrlDTOList is null");
                }
                customerJsonDataMap.put("businessScene", innerBusinessData.getBusinessScene());
                customerJsonDataMap.put("checkReportUrlDTOList", checkReportUrlDTOList);
                isXNKY = true;
            }
        } catch (Exception e) {
            logger.debug("DiagInfoInit#setCustomerJsonData -> has error", e);
        }
        // 私域云影像
        try {
            if (innerBusinessData != null && Integer.valueOf(202).equals(innerBusinessData.getBusinessScene())) {
                JSONObject businessDataObj = JsonUtil.parseObject(diagInfoTransferDTO.getBusinessData());
                String reportIdStr = businessDataObj.getString(FrontConstant.CLOUD_VIDEO_REPORT_RECORD_KEY);
                if (StringUtil.isNotBlank(reportIdStr)) {
                    Long reportId = Long.parseLong(reportIdStr);
                    ReportMsgDetailDto reportMsgDetailDto = applyReportExportServiceRpc.queryByReportId(reportId);
                    List<CheckReportUrlDTO> checkReportUrlDTOList = new ArrayList<>(1);
                    CheckReportUrlDTO checkReportUrlDTO = new CheckReportUrlDTO();
                    checkReportUrlDTO.setUserPin(diagInfoTransferDTO.getUserPin());
                    checkReportUrlDTO.setOrderId(diagInfoTransferDTO.getOrderId() + "");
                    checkReportUrlDTO.setReportUrl(null);
                    String checkItemName=(StringUtil.isEmpty(reportMsgDetailDto.getBodyParts())?"":reportMsgDetailDto.getBodyParts()) + " " + (StringUtil.isEmpty(reportMsgDetailDto.getEquipmentName())?"":reportMsgDetailDto.getEquipmentName());
                    checkReportUrlDTO.setCheckItemName(checkItemName);
                    checkReportUrlDTO.setPatientId(diagInfoTransferDTO.getPatientId());
                    checkReportUrlDTO.setReportId(reportIdStr);
                    checkReportUrlDTOList.add(checkReportUrlDTO);
                    customerJsonDataMap.put("businessScene", innerBusinessData.getBusinessScene());
                    customerJsonDataMap.put("checkReportUrlDTOList", checkReportUrlDTOList);
                }
                isXNKY = true;
            }
        } catch (Exception e) {
            logger.debug("DiagInfoInit#setCustomerJsonData -> has error", e);
        }
        // 先医后药场景203、204、215，卡片00010001 00010010 患者端屏蔽 diagTypeDesc，后端在customerJsonData中给出标识
        if (innerBusinessData != null && duccUtil.hasUccConfigByValue(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.NOT_SHOW_DIAG_TYPE_DESC_SCENE_LIST, innerBusinessData.getBusinessScene() + "")) {
            customerJsonDataMap.put("diagTypeDescFlag", false);
        }
        diagInfoTransferDTO.setCustomerJsonData(JsonUtil.toJSONString(customerJsonDataMap));
        return isXNKY;
    }

    public List<CheckReportUrlDTO> getCheckReportByOrderIdReportIds(List<String> reportIds, String pin){
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.DiagInfoInit_getCheckReportByOrderIdReportIds");
        logger.debug("DiagInfoInit#getCheckReportByOrderIdReportIds -> reportIds:{}, pin:{}", JsonUtil.toJSONString(reportIds), pin);
        try {
            if (org.apache.commons.collections.CollectionUtils.isEmpty(reportIds) || StringUtils.isBlank(pin)) {
                logger.debug("DiagInfoInit#getCheckReportByOrderIdReportIds -> param is illegal");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "getCheckReportByOrderIdReportIds param is illegal");
            }
            QueryCheckReportParam queryCheckReportParam = new QueryCheckReportParam();
            queryCheckReportParam.setReportIds(reportIds);
            queryCheckReportParam.setPin(pin);
            JsfResult<List<CheckReportUrlDTO>> jsfResult = checkReportForManExportService.getCheckReportByOrderIdReportIds(queryCheckReportParam);
            logger.debug("DiagInfoInit#getCheckReportByOrderIdReportIds -> result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                if (jsfResult.getData() != null) {
                    return jsfResult.getData();
                }
            }
            logger.debug("DiagInfoInit#getCheckReportByOrderIdReportIds -> result:null");
            return null;
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("DiagInfoInit#getCheckReportByOrderIdReportIds -> has error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "DiagInfoInit#getCheckReportByOrderIdReportIds -> has error, cause exception before return.");
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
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
                if (BusinessSceneEnum.NUTRITIONAL_DEPARTMENT_SKU.getType().equals(innerBusinessData.getBusinessScene())) {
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

    private void setBaseDiagTypeDesc(DiagInfoTransferDTO diagInfoTransferDTO, boolean isXNKY) {
        //新增 门诊大厅判断，不过是基于 scene
        if(diagInfoTransferDTO.getInnerBusinessDataObj()!=null && Arrays.asList(FrontConstant.PATIENT_HALL_VIDEO_SCENE,FrontConstant.PATIENT_HALL_PHONE_SCENE,FrontConstant.PATIENT_HALL_TEXT_SCENE).contains(diagInfoTransferDTO.getInnerBusinessDataObj().getBusinessScene())){
            diagInfoTransferDTO.setBaseDiagTypeDesc("专家在线");
            return ;
        }
        Long venderId = diagInfoTransferDTO.getVenderId();
        Integer diagType = diagInfoTransferDTO.getDiagType();
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoTransferDTO.getInnerBusinessData(), InnerBusinessData.class);
        DiagTypeEnum diagTypeEnum = DiagTypeEnum.fromCode(diagType);
        String baseDiagTypeDesc = null;
        if (diagTypeEnum == null) {
            baseDiagTypeDesc = StringUtil.EMPTY;
        } else if (isXNKY) {
            baseDiagTypeDesc = "报告解读";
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
                    if(innerBusinessData != null && innerBusinessData.getBusinessScene() != null
                            && com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NON_DOCTOR_PHONE.getType().equals(innerBusinessData.getBusinessScene())){
                        baseDiagTypeDesc = "电话咨询";
                    }
                    break;
                case IMAGE_TEXT_COMMON:
                    if (DiagTypeCheckUtil.whetherApplyMedicine(diagInfoTransferDTO)) {
                        baseDiagTypeDesc = "开药门诊";
                        break;
                    } else if (VenderIdEnum.ANDING.getId().equals(venderId) || VenderIdEnum.HNZYY.getId().equals(venderId) || VenderIdEnum.NANKAI.getId().equals(venderId)) {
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
                    if(innerBusinessData != null && innerBusinessData.getBusinessScene() != null
                            && com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NON_DOCTOR_VIDEO.getType().equals(innerBusinessData.getBusinessScene())){
                        baseDiagTypeDesc = "视频咨询";
                    }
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
                    // 夜间速诊
                    if (diagInfoTransferDTO.getInnerBusinessDataObj() != null && com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NIGHT_FAST_DIAG.getType().equals(diagInfoTransferDTO.getInnerBusinessDataObj().getBusinessScene())) {
                        baseDiagTypeDesc = "夜间速诊";
                    } else {
                        baseDiagTypeDesc = "极速电话";
                    }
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

    private void setCancelReasonForCANCALED_HAVE_IN_HAND(DiagInfoTransferDTO diagInfoTransferDTO) {
        if ("CANCALED_HAVE_IN_HAND".equals(diagInfoTransferDTO.getEventType())) {
            if (OperateSourceEnum.USER.getCode().equals(diagInfoTransferDTO.getOperateSource()) && StringUtil.isBlank(diagInfoTransferDTO.getCancelReason())) {
                diagInfoTransferDTO.setCancelReason("用户申请退诊");
            }
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_DIAGINFOOFFLINE_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_DIAGINFOOFFLINE_OF_MESSAGE_DATA_INIT.getKey();
    }

}
