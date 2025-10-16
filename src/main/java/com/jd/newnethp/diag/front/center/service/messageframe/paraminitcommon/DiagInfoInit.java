package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.health.medical.examination.export.dto.CheckReportUrlDTO;
import com.jd.health.medical.examination.export.param.QueryCheckReportParam;
import com.jd.health.medical.examination.export.service.CheckReportForManExportService;
import com.jd.healthy.cloud.pacs.export.workflow.dto.ReportMsgDetailDto;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.ServiceTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TenantTypeUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ShowContentKeyEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager;
import com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.ContentReplaceUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.PictureInfo;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.OperateSourceEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.util.CustomerJsonDataUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DiagTypeCheckUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.LocaleResource;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.cloudvideo.ApplyReportExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.tenantcommon.TenantCommon;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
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
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.regex.Matcher;

/**
 * 问诊单信息详情（含自定义扩展信息）初始化
 *
 * @author chenweixu3
 * @date 2021-04-12 18:27
 */
@Service
public class DiagInfoInit implements MessageDataInit {

    private final static Logger logger = LogUtil.getLogger(DiagInfoInit.class);
    private final static String JSON_FIELD_NAME_MENTALITYERP = "mentalityErp";
    // 医生职业类型：1=医生
    private final static String doctorProfessionType = "1";
    // 处方事件中userPin的拼接前缀
    private final static String RX_USER_PIN_PREFIX = "drugstore_";
    // 咚咚客服sid在businessData中的key
    private final static String DD_KE_FU_SID_KEY = "ddKeFuSid";

    // 小时保标识
    private final static String TIMELY_SHIELD = "timelyShield";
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
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private ListDuccConfigManager listDuccConfigManager;
    @Autowired
    private VegaService vegaService;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        DiagInfoTransferDTO diagInfo = null;
        try {
            Long diagId = Long.valueOf(sendMessageData.getParam().get("diagId") + "");
            Object userPinObj = sendMessageData.getParam().get("userPin");
            String userPin = userPinObj == null ? null : userPinObj.toString();
            NethpDiagEventParam nethpDiagEventParam = null;
            try {
                nethpDiagEventParam = JsonUtil.parseObject(JsonUtil.toJSONString(sendMessageData.getParam().get("diagEventParam")), NethpDiagEventParam.class);
            } catch (Exception e) {
                // 忽略，因为有的地方调用并不是通过问诊单事件，该值只有在问诊单事件时才存在
            }
            logger.info("DiagInfoInit#initData -> before query diagId={}, userPin={}", diagId, userPin);
            DiagDetailDTO diagDetailDTO;
            // 处方事件中userPin的拼接前缀，导致问诊单查询id与pin不匹配查不到问诊单信息，解决方案：判断pin包含该前缀，截掉前缀查询，若查不到拼接上再次查询
            if (StringUtil.isNotBlank(userPin) && userPin.startsWith(RX_USER_PIN_PREFIX)) {
                String cutOutUserPin = userPin;
                cutOutUserPin = cutOutUserPin.replace(RX_USER_PIN_PREFIX, "");
                diagDetailDTO = orderServiceRpc.getNethpDiagDetailByDiagId(diagId, cutOutUserPin);
                if (Objects.isNull(diagDetailDTO)) {
                    diagDetailDTO = orderServiceRpc.getNethpDiagDetailByDiagId(diagId, userPin);
                }
            } else {
                diagDetailDTO = orderServiceRpc.getNethpDiagDetailByDiagId(diagId, userPin);
            }
            if (Objects.isNull(diagDetailDTO)) {
                logger.error("DiagInfoInit.error#initData -> orderServiceRpc.getNethpDiagDetailByDiagId is null, diagId={}, userPin={}", diagId, userPin);
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            diagInfo = buildDiagInfoTransferDTO(diagDetailDTO.getDiagInfoDTO(), diagDetailDTO.getDiagExtendsInfoDTO(), nethpDiagEventParam);
        } catch (Exception e) {
            logger.error("DiagInfoInit.error#initData -> has error", e);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        }
        logger.info("DiagInfoInit#initData -> diagInfo={}", JsonUtil.toJSONString(diagInfo));
        return diagInfo;
    }

    private DiagInfoTransferDTO buildDiagInfoTransferDTO(DiagInfoDTO diagInfoDTO, DiagExtendsInfoDTO diagExtendsInfoDTO, NethpDiagEventParam nethpDiagEventParam) {
        if (null == diagInfoDTO) {
            logger.debug("DiagInfoInit#buildDiagInfoTransferDTO -> 问诊单为null，数据异常！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (diagInfoDTO.getCreated() == null) {
            logger.debug("DiagInfoInit#buildDiagInfoTransferDTO -> 问诊单创建时间为null，数据异常！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DiagInfoTransferDTO diagInfoTransferDTO = new DiagInfoTransferDTO();
        diagInfoTransferDTO.setPlatformDiagId(diagInfoDTO.getPlatformDiagId());
        diagInfoTransferDTO.setParentDiagId(diagInfoDTO.getParentDiagid());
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
        if (StringUtil.isNotBlank(diagInfoDTO.getDiseaseDesc())) {
            diagInfoTransferDTO.setDiseaseDesc(Matcher.quoteReplacement(diagInfoDTO.getDiseaseDesc()).replaceAll("\n", ""));
        }
        diagInfoTransferDTO.setOrderId(diagInfoDTO.getOrderId());
        diagInfoTransferDTO.setOrderTime(diagInfoDTO.getOrderTime());
        diagInfoTransferDTO.setPatientBirthday(diagInfoDTO.getPatientBirthday());
        diagInfoTransferDTO.setPatientSex(diagInfoDTO.getPatientSex());
        diagInfoTransferDTO.setPatientId(diagInfoDTO.getPatientId());
        diagInfoTransferDTO.setPatientName(diagInfoDTO.getPatientName());
        diagInfoTransferDTO.setServiceType(diagInfoDTO.getServiceType());
        diagInfoTransferDTO.setUserPhone(diagInfoDTO.getUserPhone());
        diagInfoTransferDTO.setPatientPhone(diagInfoDTO.getPatientPhone());
        diagInfoTransferDTO.setBaseUserPhone(StringUtils.isNotBlank(diagInfoDTO.getAppointmentPhone()) ? diagInfoDTO.getAppointmentPhone() : diagInfoDTO.getUserPhone());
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
        diagInfoTransferDTO.setAppointmentTimeStr(DateUtil.formatDate(diagInfoDTO.getAppointmentTime(),"MM-dd HH:mm"));
        diagInfoTransferDTO.setModified(diagInfoDTO.getModified());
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
        diagInfoTransferDTO.setFirstDepartmentCode(diagInfoDTO.getFirstDepartmentCode());
        diagInfoTransferDTO.setSecondDepartmentName(diagInfoDTO.getSecondDepartmentName());
        diagInfoTransferDTO.setSecondDepartmentCode(diagInfoDTO.getSecondDepartmentCode());
        diagInfoTransferDTO.setPayTime(diagInfoDTO.getPayTime());
        diagInfoTransferDTO.setOrderSum(diagInfoDTO.getOrderSum());
        diagInfoTransferDTO.setHospitalName(diagInfoDTO.getHospitalName());
        diagInfoTransferDTO.setReceptionHospitalName(diagInfoDTO.getReceptionHospitalName());
        diagInfoTransferDTO.setReceptionAssistantDoctorPin(diagInfoDTO.getReceptionAssistantDoctorPin());
        diagInfoTransferDTO.setInnerBusinessData(diagInfoDTO.getInnerBusinessData());
        JSONObject jsonObject = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData());
        if (jsonObject != null) {
            String businessGraySign = jsonObject.get("businessGraySign") + "";
            if (StringUtil.isNotBlank(businessGraySign)) {
                diagInfoTransferDTO.setBusinessGraySign(businessGraySign);
            }
        }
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

        JSONObject innerBusinessDataJson = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData());
        if(innerBusinessDataJson != null){
            JSONArray insuranceDataList = innerBusinessDataJson.getJSONArray("insuranceDataList");
            if(org.apache.commons.collections4.CollectionUtils.isNotEmpty(insuranceDataList)){
                for (Object o : insuranceDataList) {
                    JSONObject insuranceData = JsonUtil.parseObject(JsonUtil.toJSONString(o));
                    if(TIMELY_SHIELD.equals(insuranceData.getString("policyTypeId"))){
                        diagInfoTransferDTO.setHourPolicyFlowId(insuranceData.getString("policyFlowId"));
                    }
                }
            }
        }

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
        // 补充医生信息
        setDoctorInfo(diagInfoTransferDTO);
        // 会诊相关信息
        buildConsultationInfo(diagInfoDTO, diagInfoTransferDTO);
        // setPatientAgeString
        diagInfoTransferDTO.setPatientAgeString(LocaleResource.getI18nAge(DateUtils.birthdayToAge(diagInfoTransferDTO.getPatientBirthday(), diagInfoTransferDTO.getOrderTime()), diagInfoTransferDTO.getLocale()));
        // 医生服务ID
        if(diagInfoDTO.getSkuId()!=null){
            diagInfoTransferDTO.setSkuId(diagInfoDTO.getSkuId());
        }
        // 主诉补充卡，是否弹量表逻辑
        setScaleDiseaseCustomJsonData(diagInfoDTO,diagInfoTransferDTO);
        // setBaseAmPm
        setBaseAmPm(businessData, diagInfoTransferDTO);
        // setCustomerJsonData
        boolean isXNKY = setCustomerJsonData(businessData, diagInfoTransferDTO);
        // setBaseCardHintContent
        setBaseCardHintContent(diagInfoTransferDTO);
        // setBaseDiagTypeDesc
        setBaseDiagTypeDesc(diagInfoTransferDTO, isXNKY);
        // setBaseResetDoctorPin
        setBaseResetDoctorPin(diagInfoTransferDTO);
        // setBaseSid
        setBaseSid(diagInfoTransferDTO);
        // setMqOriginSource
        setMqOriginSource(diagInfoTransferDTO, nethpDiagEventParam);
        // set-CANCALED_HAVE_IN_HAND-sms-CancelReason
        setCancelReasonForCANCALED_HAVE_IN_HAND(diagInfoTransferDTO);
        // 设置服务名称-名医在线
        setServiceTypeName(diagInfoTransferDTO);
        return diagInfoTransferDTO;
    }

    private void setScaleDiseaseCustomJsonData(DiagInfoDTO diagInfoDTO, DiagInfoTransferDTO diagInfoTransferDTO) {
        // 配合前端上线，前端上线完成后，打开开关走新逻辑
        if (duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "00010155_switch", false)) {
            String innerBusinessDataString = diagInfoDTO.getInnerBusinessData();
            com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = JsonUtil.parseObject(innerBusinessDataString, com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData.class);
            if (Objects.isNull(innerBusinessData) ||
                    Objects.isNull(innerBusinessData.getScaleId()) ||
                    StringUtil.isBlank(innerBusinessData.getScaleName())
            ) {
                return;
            }
            Map<String, Object> customerJsonDataMap = new HashMap<>();
            customerJsonDataMap.put("title", "评估任务");
            customerJsonDataMap.put("titleIco", "https://img12.360buyimg.com/imagetools/jfs/t1/98491/24/27301/1870/64917280Ff6adf695/01ce5cc003dc4f69.png");
            customerJsonDataMap.put("content", "为了更准确地评估您的情况，请务必补充以下信息。");
            List<JSONObject> sheetList = new ArrayList<>();
            JSONObject scaleInfo = new JSONObject();
            scaleInfo.put("title", innerBusinessData.getScaleName());
            scaleInfo.put("ico", "https://img14.360buyimg.com/imagetools/jfs/t1/177020/23/39230/1047/6491725bFa5e0974d/718a1c8b5e1271a6.png");
            scaleInfo.put("buttonName", "去填写");
            scaleInfo.put("scaleId", innerBusinessData.getScaleId());
            scaleInfo.put("sheetType", "1");
            sheetList.add(scaleInfo);
            customerJsonDataMap.put("sheetList", sheetList);
            diagInfoTransferDTO.setScaleDiseaseCustomJsonData(JsonUtil.toJSONString(customerJsonDataMap));
        } else {
            String innerBusinessDataString = diagInfoDTO.getInnerBusinessData();
            com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = JsonUtil.parseObject(innerBusinessDataString,com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData.class);
            if(innerBusinessData==null){
                return ;
            }
            Long scaleId = innerBusinessData.getScaleId();
            Map<String, Object> customerJsonDataMap = new HashMap<>();
            String diseaseTitle = "病情补充";
            Integer serviceType = diagInfoDTO.getServiceType();
            if(serviceType==2 || serviceType==3){
                diseaseTitle = "补充资料";
            }
            customerJsonDataMap.put("title",diseaseTitle);
            customerJsonDataMap.put("titleIco","https://img12.360buyimg.com/imagetools/jfs/t1/98491/24/27301/1870/64917280Ff6adf695/01ce5cc003dc4f69.png");
            customerJsonDataMap.put("content","为了更准确地评估您的情况，请务必补充以下信息。");

            List<JSONObject> sheetList = new ArrayList<>();
            if(scaleId!=null){
                JSONObject scaleInfo = new JSONObject();
                scaleInfo.put("title",innerBusinessData.getScaleName());
                scaleInfo.put("ico","https://img14.360buyimg.com/imagetools/jfs/t1/177020/23/39230/1047/6491725bFa5e0974d/718a1c8b5e1271a6.png");
                scaleInfo.put("buttonName","去填写");
                scaleInfo.put("scaleId",scaleId);
                scaleInfo.put("sheetType","1");
                sheetList.add(scaleInfo);
            }
            String consultantTitle = "健康史信息";
            String buttonName = "去填写";
            if(serviceType==2 || serviceType==3){
                consultantTitle = "信息资料补充";
                buttonName = "去补充";
            }
            JSONObject consultantInformation = new JSONObject();
            consultantInformation.put("title",consultantTitle);
            consultantInformation.put("ico","https://img10.360buyimg.com/imagetools/jfs/t1/172178/14/27601/1591/6491727cF4375934f/ec4738d515b21b4a.png");
            consultantInformation.put("buttonName",buttonName);
            consultantInformation.put("buttonUrl","https://laputa.jd.com/healthRecords/recordsInfo/basicInformation?tenantUnid=8888_3_hy-patient_22_qymIAe&patientId="+diagInfoDTO.getPatientId());
            consultantInformation.put("sheetType","2");
            sheetList.add(consultantInformation);
            customerJsonDataMap.put("sheetList",sheetList);
            diagInfoTransferDTO.setScaleDiseaseCustomJsonData(JsonUtil.toJSONString(customerJsonDataMap));
        }
    }

    private void setServiceTypeName(DiagInfoTransferDTO diagInfoTransferDTO) {
        String serviceTypeName = ServiceTypeEnum.getNameFromId(diagInfoTransferDTO.getServiceType());
        //名医在线短信文案显示内容
        if (StringUtils.isNotEmpty(serviceTypeName)){
            serviceTypeName = serviceTypeName.replace("问诊","");
        }
        diagInfoTransferDTO.setServiceTypeStr(serviceTypeName);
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
                logger.debug("DiagInfoInit#resolveMentalityErp -> has error", e);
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
            logger.debug("DiagInfoInit#resolveReportId -> has error", e);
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
        Map<String, Object> customerJsonDataMap = new HashMap<>();

        InnerBusinessData innerBusinessData = diagInfoTransferDTO.getInnerBusinessDataObj();
        Integer businessScene = Objects.nonNull(innerBusinessData) ? innerBusinessData.getBusinessScene() : null;
        String innerBusinessDataStr = diagInfoTransferDTO.getInnerBusinessData();

        // 设置咚咚客服会话ID
        if (Objects.nonNull(businessData)) {
            String ddKeFuSid = businessData.getString(DD_KE_FU_SID_KEY);
            if (StringUtil.isNotBlank(ddKeFuSid)){
                customerJsonDataMap.put(DD_KE_FU_SID_KEY, ddKeFuSid);
            }
        }

        // 主诉大图
        if (!CollectionUtils.isEmpty(diagInfoTransferDTO.getPicInfos())) {
            List<PictureInfo> pictureInfos = new ArrayList<>();
            for (PicInfoDTO picInfoDTO : diagInfoTransferDTO.getPicInfos()) {
                PictureInfo pictureInfo = bulidPictureInfo(picInfoDTO);
                pictureInfos.add(pictureInfo);
            }
            customerJsonDataMap.put("pictureInfos", pictureInfos);
        }

        // 报告解读类型通用处理
        if (StringUtil.isNotEmpty(innerBusinessDataStr)) {
            JSONObject innerBusinessDataJson = JsonUtil.parseObject(innerBusinessDataStr);
            if (Objects.nonNull(innerBusinessDataJson)) {
                List<JSONObject> diagReportDataList = JsonUtil.parseArray(innerBusinessDataJson.getString("diagReportDataList"), JSONObject.class);
                if (Objects.nonNull(diagReportDataList) && !diagReportDataList.isEmpty()) {
                    String diagReportTypeMapConfStr = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "checkReportUrlDTOList_diagReportTypeMap", "");
                    if (StringUtil.isNotBlank(diagReportTypeMapConfStr)) {
                        JSONObject diagReportTypeMapConfJson = JsonUtil.parseObject(diagReportTypeMapConfStr);
                        if (Objects.nonNull(diagReportTypeMapConfJson)) {
                            JSONObject checkItemNames = diagReportTypeMapConfJson.getJSONObject("checkItemNames");
                            JSONArray reportCardBlackSceneList = diagReportTypeMapConfJson.getJSONArray("reportCardBlackSceneList");
                            if (!reportCardBlackSceneList.contains(businessScene)) {
                                List<JSONObject> checkReportUrlDTOList = new ArrayList<>();
                                diagReportDataList.forEach(item -> {
                                    JSONObject itemData = new JSONObject();
                                    itemData.put("userPin", diagInfoTransferDTO.getUserPin());
                                    itemData.put("orderId", diagInfoTransferDTO.getOrderId());
                                    itemData.put("diagId", diagInfoTransferDTO.getPlatformDiagId());
                                    itemData.put("reportUrl", "");
                                    itemData.put("checkItemName", StringUtil.isBlank(checkItemNames.getString(item.getString("diagReportType"))) ? "" : checkItemNames.getString(item.getString("diagReportType")));
                                    itemData.put("patientId", diagInfoTransferDTO.getPatientId());
                                    itemData.put("reportId", item.getString("diagReportId"));
                                    itemData.put("diagReportType", item.getString("diagReportType"));
                                    checkReportUrlDTOList.add(itemData);
                                });
                                customerJsonDataMap.put("checkReportUrlDTOList", checkReportUrlDTOList);
                            }
                        }
                    }
                }
            }
        }

        // reportId
        if (Objects.nonNull(businessData) && businessData.containsKey("reportId") && StringUtil.isNotBlank(businessData.getString("reportId"))) {
            customerJsonDataMap.put("reportId", businessData.getString("reportId"));
            if (businessData.containsKey("reportType") && StringUtil.isNotBlank(businessData.getString("reportType"))) {
                customerJsonDataMap.put("reportType", businessData.getString("reportType"));
            } else {
                customerJsonDataMap.put("reportType", 1);
            }
            if (businessData.containsKey("reportSourceId")) {
                customerJsonDataMap.put("reportSourceId", businessData.getInteger("reportSourceId"));
            }
            customerJsonDataMap.put("businessScene", businessScene);
        }

        // 设置医院图标
        customerJsonDataUtil.setCardHospitalIconByTenantType(customerJsonDataMap, diagInfoTransferDTO.getTenantType(), businessScene);

        // 小鸟快验
        try {
            if (Integer.valueOf(1).equals(businessScene) || Integer.valueOf(47).equals(businessScene)) {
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
                customerJsonDataMap.put("businessScene", businessScene);
                customerJsonDataMap.put("checkReportUrlDTOList", checkReportUrlDTOList);
                isXNKY = true;
            }
        } catch (Exception e) {
            logger.error("DiagInfoInit#setCustomerJsonData -> has error", e);
        }

        // 私域云影像
        try {
            if (Integer.valueOf(202).equals(businessScene)) {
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
                    customerJsonDataMap.put("businessScene", businessScene);
                    customerJsonDataMap.put("checkReportUrlDTOList", checkReportUrlDTOList);
                }
                isXNKY = true;
            }
        } catch (Exception e) {
            logger.error("DiagInfoInit#setCustomerJsonData -> has error", e);
        }

        // 先医后药场景203、204、215，卡片00010001 00010010 患者端屏蔽 diagTypeDesc，后端在customerJsonData中给出标识
        if (duccUtil.hasUccConfigByValue(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.NOT_SHOW_DIAG_TYPE_DESC_SCENE_LIST, businessScene + "")) {
            customerJsonDataMap.put("diagTypeDescFlag", false);
        }

        // 开药门诊病情描述和药品信息拆分
        if (Objects.nonNull(businessData) && Objects.nonNull(businessData.get("diagCardInfo"))) {
            customerJsonDataMap.put("diagCardInfo", businessData.get("diagCardInfo"));
        }

        // 通用主诉拆分[{"text":"2023-02-22于北京医院线下确诊为精神分裂症","title":"病情描述"},{"text":"缩泉丸*3","title":"续方药品"}]
        try {
            List<JSONObject> showContentConfByBusinessScene = listDuccConfigManager.getShowContentConfByBusinessScene(ShowContentKeyEnum.DIAG_CARD_INFO.getPageSource(), Objects.nonNull(businessScene) ? businessScene + "" : null);
            if (CollectionUtil.isNotEmpty(showContentConfByBusinessScene)) {
                JSONObject paramJsonObj = new JSONObject();
                paramJsonObj.put("diagInfo", diagInfoTransferDTO);
                paramJsonObj.put("businessData", JsonUtil.parseObject(diagInfoTransferDTO.getBusinessData()));
                paramJsonObj.put("innerBusinessData", JsonUtil.parseObject(diagInfoTransferDTO.getInnerBusinessData()));
                List<JSONObject> diagCardInfoList = new ArrayList<>();
                for (JSONObject config : showContentConfByBusinessScene) {
                    JSONObject item = new JSONObject();
                    String key = ContentReplaceUtil.getReplaceCompletedContent(config.getString("key"), paramJsonObj.toJSONString());
                    if (StringUtil.isBlank(key)) {
                        continue;
                    }
                    item.put("title", key);
                    String value = ContentReplaceUtil.getReplaceCompletedContent(config.getString("value"), paramJsonObj.toJSONString());
                    if (StringUtil.isBlank(value)) {
                        continue;
                    }
                    item.put("text", value);
                    diagCardInfoList.add(item);
                }
                if (CollectionUtil.isNotEmpty(diagCardInfoList)) {
                    customerJsonDataMap.put("diagCardInfo", diagCardInfoList);
                }
            }
        } catch (Exception e) {
            logger.error("DiagInfoInit#setCustomerJsonData -> has error", e);
            Profiler.businessAlarm("setCustomerJsonData_diagCardInfo_error", "主诉卡设置diagCardInfo异常，logId=" + MDC.get(SystemConstant.RX_LOGID));
        }

        // 主诉卡片 视频信息构建
        if (StringUtil.isNotEmpty(innerBusinessDataStr) ) {
            JSONObject jsonObject = JsonUtil.parseObject(innerBusinessDataStr);
            if (jsonObject.containsKey("videoFileKey")) {
                customerJsonDataMap.put("videoFileKey", jsonObject.get("videoFileKey"));
            }
        }

        // 设置私人医生标记
        try {
            boolean newPrivateDoc = Arrays.asList(
                            com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NEW_PRIVATE_DOCTOR_DIAG.getType(),
                            com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NEW_PRIVATE_DOCTOR_TEXT_IMAGE_DIAG.getType(),
                            com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NEW_PRIVATE_DOCTOR_PHONE_DIAG.getType(),
                            com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NEW_PRIVATE_DOCTOR_VEDIO_DIAG.getType()
                    )
                    .contains(businessScene);
            boolean isDoc = Objects.equals(1, diagInfoTransferDTO.getProfessionType());
            customerJsonDataMap.put("newPrivateDoc", newPrivateDoc);
            customerJsonDataMap.put("isDoc", isDoc);
            diagInfoTransferDTO.setCustomerJsonData(JsonUtil.toJSONString(customerJsonDataMap));
        } catch (Exception e) {
            logger.error("DiagInfoInit#setDoctorInfo -> 问诊单数据没有inner", e);
        }

        // 扩展数据增加faas
        try {
            Map<String, Object> scriptParam = new HashMap<>();
            scriptParam.put("diagInfoTransferDTO", diagInfoTransferDTO);
            scriptParam.put("customerJsonDataMap", customerJsonDataMap);
            vegaService.executeScript("CustomerJsonDataBuild", scriptParam);
        } catch (Throwable e) {
            logger.error("DiagInfoInit#initData -> has error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR,String.format("execute fass DiagInfoInit error, logId=%s, error info=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        logger.info("DiagInfoInit->setCustomerJsonData->customerJsonDataMap={}", JsonUtil.toJSONString(customerJsonDataMap));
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

    private void setBaseCardHintContent(DiagInfoTransferDTO diagInfoTransferDTO) {
        // 区分非医文案
        if (Objects.equals(1, diagInfoTransferDTO.getProfessionType())) {
            diagInfoTransferDTO.setBaseCardHintContent(LocaleResource.getI18nMsg("互联网医院将保证您的隐私安全，请放心与医生问诊。", diagInfoTransferDTO.getLocale()));
        } else {
            diagInfoTransferDTO.setBaseCardHintContent(LocaleResource.getI18nMsg("互联网医院将保证您的隐私安全，请放心咨询。", diagInfoTransferDTO.getLocale()));
        }
    }

    //todo diagTypeShowName zhangna12
    private void setBaseDiagTypeDesc(DiagInfoTransferDTO diagInfoTransferDTO, boolean isXNKY) {
        // 复诊续方 - 新冠药新流程
        if (diagInfoTransferDTO.getInnerBusinessDataObj() != null &&
                com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.FZXF_NEW_CON.getType().
                        equals(diagInfoTransferDTO.getInnerBusinessDataObj().getBusinessScene())) {
            diagInfoTransferDTO.setBaseDiagTypeDesc("图文问诊");
            return;
        }
        // 新私人医生判断基于scene
        if (diagInfoTransferDTO.getInnerBusinessDataObj() != null
                && Arrays.asList(
                    com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NEW_PRIVATE_DOCTOR_DIAG.getType(),
                    com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NEW_PRIVATE_DOCTOR_TEXT_IMAGE_DIAG.getType(),
                    com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NEW_PRIVATE_DOCTOR_PHONE_DIAG.getType(),
                    com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NEW_PRIVATE_DOCTOR_VEDIO_DIAG.getType()
                )
                .contains(diagInfoTransferDTO.getInnerBusinessDataObj().getBusinessScene())
        ) {
            Integer businessScene = diagInfoTransferDTO.getInnerBusinessDataObj().getBusinessScene();
            boolean isDoc = Objects.equals(1, diagInfoTransferDTO.getProfessionType());
            if (Objects.equals(com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NEW_PRIVATE_DOCTOR_DIAG.getType(), businessScene)) {
                diagInfoTransferDTO.setBaseDiagTypeDesc(isDoc ? "私人医生" : "会员服务");
                return;
            }
            if (Objects.equals(com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NEW_PRIVATE_DOCTOR_TEXT_IMAGE_DIAG.getType(), businessScene)) {
                diagInfoTransferDTO.setBaseDiagTypeDesc(isDoc ? "私人医生-图文" : "会员服务-图文");
                return;
            }
            if (Objects.equals(com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NEW_PRIVATE_DOCTOR_PHONE_DIAG.getType(), businessScene)) {
                diagInfoTransferDTO.setBaseDiagTypeDesc(isDoc ? "私人医生-电话" : "会员服务-电话");
                return;
            }
            if (Objects.equals(com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NEW_PRIVATE_DOCTOR_VEDIO_DIAG.getType(), businessScene)) {
                diagInfoTransferDTO.setBaseDiagTypeDesc(isDoc ? "私人医生-视频" : "会员服务-视频");
                return;
            }
        }
        // 门诊大厅判断基于scene
        if (diagInfoTransferDTO.getInnerBusinessDataObj() != null && Arrays.asList(FrontConstant.PATIENT_HALL_VIDEO_SCENE, FrontConstant.PATIENT_HALL_PHONE_SCENE, FrontConstant.PATIENT_HALL_TEXT_SCENE).contains(diagInfoTransferDTO.getInnerBusinessDataObj().getBusinessScene())) {
            diagInfoTransferDTO.setBaseDiagTypeDesc("专家在线");
            return;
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
                    if (Objects.nonNull(innerBusinessData)
                            && Objects.nonNull(innerBusinessData.getBusinessScene())
                            && com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum.NIGHT_FAST_DIAG_IMAGE.getType().equals(innerBusinessData.getBusinessScene())) {
                        baseDiagTypeDesc = "夜间图文";
                    } else if (DiagTypeCheckUtil.whetherFamilyDoctorOrder(diagInfoTransferDTO)) {

                        baseDiagTypeDesc = "问诊信息";
                    }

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
                    baseDiagTypeDesc = Objects.equals(1, diagInfoTransferDTO.getProfessionType()) ? "团队问诊" : "团队咨询";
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

    private void setMqOriginSource(DiagInfoTransferDTO diagInfoTransferDTO, NethpDiagEventParam nethpDiagEventParam) {
        if (nethpDiagEventParam != null) {
            diagInfoTransferDTO.setEventType(nethpDiagEventParam.getEventType());
            diagInfoTransferDTO.setEventTime(nethpDiagEventParam.getEventTime());
            diagInfoTransferDTO.setOperateSource(nethpDiagEventParam.getOperateSource());
            diagInfoTransferDTO.setOperateMan(nethpDiagEventParam.getOperateMan());
            diagInfoTransferDTO.setTopic(nethpDiagEventParam.getTopic());
        }
    }

    private void setCancelReasonForCANCALED_HAVE_IN_HAND(DiagInfoTransferDTO diagInfoTransferDTO) {
        if ("CANCALED_HAVE_IN_HAND".equals(diagInfoTransferDTO.getEventType())) {
            if (OperateSourceEnum.USER.getCode().equals(diagInfoTransferDTO.getOperateSource()) && StringUtil.isBlank(diagInfoTransferDTO.getCancelReason())) {
                diagInfoTransferDTO.setCancelReason("用户申请退诊");
            }
        }
    }

    private void setDoctorInfo(DiagInfoTransferDTO diagInfoTransferDTO) {
        if (StringUtil.isEmpty(diagInfoTransferDTO.getTenantType()) || diagInfoTransferDTO.getDoctorId() == null) {
            return;
        }
        DoctorDetailClientParam param = new DoctorDetailClientParam();
        param.setDoctorId(diagInfoTransferDTO.getDoctorId());
        param.setTenantId(diagInfoTransferDTO.getTenantType());
        DoctorInfoDetailClientDTO doctorInfo = doctorSearchRpc.queryDoctorInfoByDocId(param);
        logger.info("DiagInfoInit.doctorSearchRpc.queryDoctorInfoByDocId.param:{},result:{}", JsonUtil.toJSONString(param), JsonUtil.toJSONString(doctorInfo));
        if (doctorInfo == null || CollectionUtils.isEmpty(doctorInfo.getProfessionInfoList())) {
            return;
        }
        ProfessionInfoClientDTO professionInfoClientDTO = doctorInfo.getProfessionInfoList().get(0);
        Integer professionType = professionInfoClientDTO.getProfessionType();
        String professionName = professionInfoClientDTO.getProfessionName();
        diagInfoTransferDTO.setDiagTitle(Objects.equals(1, professionType) ? "问诊" : "咨询");
        diagInfoTransferDTO.setProfessionType(professionType);
        diagInfoTransferDTO.setProfessionTypeDesc(professionName);
        diagInfoTransferDTO.setActionDesc(Objects.equals(1, professionType) ? "接诊" : "接单");
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey();
    }

}
