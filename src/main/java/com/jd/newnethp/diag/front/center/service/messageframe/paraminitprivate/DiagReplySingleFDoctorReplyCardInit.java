package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.health.management.platform.employee.export.service.UserServicePackageExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagReplySingleFDReplyCard;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.PatientRelationBaseDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagInfoExportService;
import com.jd.newnethp.diag.patient.center.export.core.service.relation.DoctorPatientRelationExport;
import com.jd.newnethp.diag.review.center.export.dto.NewnethpFamilyDoctorFirstOrderDTO;
import com.jd.newnethp.diag.review.center.export.service.FamilyDoctorFirstOrderExport;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * diagReplySingleFDoctorReplyCard初始化
 *
 * @author chenweixu3
 * @date 2021-04-26 20:27
 */
@Service
public class DiagReplySingleFDoctorReplyCardInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DiagReplySingleFDoctorReplyCardInit.class);

    @Autowired
    private FamilyDoctorFirstOrderExport familyDoctorFirstOrderExport;
    @Autowired
    private DoctorPatientRelationExport doctorPatientRelationExport;
    @Autowired
    private NethpDiagInfoExportService diagInfoServiceJsf;
    @Autowired
    private UserServicePackageExportService userServicePackageExportService;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        DiagReplySingleFDReplyCard diagReplySingleFDoctorReplyCard = null;
        try {
            DiagInfoTransferDTO diagInfoOrigin = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfoOrigin) {
                logger.debug("DiagReplySingleFDoctorReplyCardInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            DiagInfoTransferDTO diagInfo = new DiagInfoTransferDTO();
            BeanUtil.copyProperties(diagInfoOrigin, diagInfo);
            InnerBusinessData innerBusinessData = (InnerBusinessData) messageDataMap.get(MessageDataInitEnum.COMMON_INNERBUSINESSDATA_OF_MESSAGE_DATA_INIT.getKey());
            if (null == innerBusinessData) {
                logger.debug("DiagReplySingleFDoctorReplyCardInit#initData -> 上下文中不存在innerBusinessData");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "上下文中不存在innerBusinessData");
            }
            diagInfo.setGid(null);
            Long packageId = diagInfo.getBeneficialPackageId();
            if (packageId == null) {
                logger.info("DiagReplySingleFDoctorReplyCardInit#initData -> packageId is null");
                return diagReplySingleFDoctorReplyCard;
            }
            NewnethpFamilyDoctorFirstOrderDTO familyDoctorFirstOrderDTO = queryFamilyDoctorFirstOrderByUserPinAndPackageId(diagInfo.getUserPin(), packageId);
            // 由于健管侧BUG，导致此处问诊单packageId在复诊系统不一定能查询得到首单
            // 2021-09-30，临时方案为健管侧提供新接口，使用问诊单上packageId查询旧的packageId，然后再去查询复诊系统
            if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.FDOCTOR_MESSAGE_HM_SWITCH, false)) {
                if (familyDoctorFirstOrderDTO == null) {
                    Long packageIdOld = queryRevertId(packageId);
                    if (packageIdOld != null) {
                        familyDoctorFirstOrderDTO = queryFamilyDoctorFirstOrderByUserPinAndPackageId(diagInfo.getUserPin(), packageIdOld);
                    }
                }
            }
            if (familyDoctorFirstOrderDTO == null) {
                logger.info("DiagReplySingleFDoctorReplyCardInit#initData -> familyDoctorFirstOrderDTO is null");
                return diagReplySingleFDoctorReplyCard;
            }
            // 查单聊最新单
            PatientRelationBaseDTO patientRelationBaseDTO = getPatientRelationBySid(familyDoctorFirstOrderDTO.getSid());
            if (patientRelationBaseDTO == null || patientRelationBaseDTO.getDiagId() == null) {
                logger.info("DiagReplySingleFDoctorReplyCardInit#initData -> patientRelationBaseDTO or patientRelationBaseDTO.getDiagId() is null");
                return diagReplySingleFDoctorReplyCard;
            }
            DiagDetailDTO singleDiagInfoDTO = getNethpDiagDetailByDiagId(patientRelationBaseDTO.getDiagId(), patientRelationBaseDTO.getUserPin());
            if (singleDiagInfoDTO == null) {
                logger.info("DiagReplySingleFDoctorReplyCardInit#initData -> singleDiagInfoDTO is null");
                return diagReplySingleFDoctorReplyCard;
            }
            diagReplySingleFDoctorReplyCard = new DiagReplySingleFDReplyCard();
            diagReplySingleFDoctorReplyCard.setChatInfoSid(familyDoctorFirstOrderDTO.getSid());
            diagReplySingleFDoctorReplyCard.setChatInfoDiagId(singleDiagInfoDTO.getDiagInfoDTO().getPlatformDiagId());
            if (25 == innerBusinessData.getBusinessScene()) {
                diagReplySingleFDoctorReplyCard.setChatInfoBeneficialAttribute(490);
            } else {
                diagReplySingleFDoctorReplyCard.setChatInfoBeneficialAttribute(diagInfo.getBeneficialAttribute());
            }
        } catch (DataInitException de) {
            logger.error("DiagReplySingleFDoctorReplyCardInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.warn("DiagReplySingleFDoctorReplyCardInit#initData -> has error", e);
        }
        logger.info("DiagReplySingleFDoctorReplyCardInit#initData -> diagReplySingleFDoctorReplyCard={}", JsonUtil.toJSONString(diagReplySingleFDoctorReplyCard));
        return diagReplySingleFDoctorReplyCard;
    }

//    @JProfiler(jKey = "DiagReplySingleFDoctorReplyCardInit.queryFamilyDoctorFirstOrderByUserPinAndPackageId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public NewnethpFamilyDoctorFirstOrderDTO queryFamilyDoctorFirstOrderByUserPinAndPackageId(String userPin, Long packageId) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.DiagReplySingleFDoctorReplyCardInit.queryFamilyDoctorFirstOrderByUserPinAndPackageId");
        logger.debug("DiagReplySingleFDoctorReplyCardInit#queryFamilyDoctorFirstOrderByUserPinAndPackageId -> userPin:{}, packageId:{}", userPin, packageId);
        try {
            Result<NewnethpFamilyDoctorFirstOrderDTO> result = familyDoctorFirstOrderExport.queryFamilyDoctorFirstOrderByUserPinAndBeneficialPackageId(userPin,packageId);
            logger.info("DiagReplySingleFDoctorReplyCardInit#queryFamilyDoctorFirstOrderByUserPinAndPackageId -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
                return result.getData();
            }
        } catch (Exception e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("DiagReplySingleFDoctorReplyCardInit#queryFamilyDoctorFirstOrderByUserPinAndPackageId -> has error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

//    @JProfiler(jKey = "DiagReplySingleFDoctorReplyCardInit.queryRevertId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long queryRevertId(Long packageId) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.DiagReplySingleFDoctorReplyCardInit.queryRevertId");
        logger.debug("DiagReplySingleFDoctorReplyCardInit#queryRevertId -> packageId={}", packageId);
        JsfResult<Long> jsfResult = null;
        try {
            jsfResult = userServicePackageExportService.queryRevertId(packageId);
            logger.debug("DiagReplySingleFDoctorReplyCardInit#queryRevertId -> rpc call result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && DefaultErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("DiagReplySingleFDoctorReplyCardInit#queryRevertId -> cause error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.health.management.platform.employee.export.service.UserServicePackageExportService.queryRevertId error, success return, not expect result.");
    }

//    @JProfiler(jKey = "DiagReplySingleFDoctorReplyCardInit.getPatientRelationBySid", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PatientRelationBaseDTO getPatientRelationBySid(String sid) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.DiagReplySingleFDoctorReplyCardInit.getPatientRelationBySid");
        Result<PatientRelationBaseDTO> result = null;
        try {
            logger.debug("DiagReplySingleFDoctorReplyCardInit#getPatientRelationBySid -> sid:{}", sid);
            result = doctorPatientRelationExport.getPatientRelationBysid(sid);
            logger.debug("DiagReplySingleFDoctorReplyCardInit#getPatientRelationBySid -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("DiagReplySingleFDoctorReplyCardInit#getPatientRelationBySid -> has error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.newnethp.diag.patient.center.export.core.service.relation.DoctorPatientRelationExport.getPatientRelationBysid error");
    }

//    @JProfiler(jKey = "DiagReplySingleFDoctorReplyCardInit.getNethpDiagDetailByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagDetailDTO getNethpDiagDetailByDiagId(Long diagId, String userPin) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.DiagReplySingleFDoctorReplyCardInit.getNethpDiagDetailByDiagId");
        if (StringUtils.isBlank(userPin) || "null".equals(userPin)) {
            userPin = null;
        }
        logger.debug("DiagReplySingleFDoctorReplyCardInit#getNethpDiagDetailByDiagId -> diagId:{}, userPin:{}", diagId, userPin);
        try {
            Result<DiagDetailDTO> result = diagInfoServiceJsf.getNethpDiagDetailByDiagId(diagId, userPin);
            logger.debug("DiagReplySingleFDoctorReplyCardInit#getNethpDiagDetailByDiagId -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
                return result.getData();
            }
        } catch (Exception e) {
            logger.debug("DiagReplySingleFDoctorReplyCardInit#getNethpDiagDetailByDiagId -> has error", e);
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return null;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_DIAGREPLYSINGLEFDOCTORREPLYCARD_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_DIAGREPLYSINGLEFDOCTORREPLYCARD_OF_MESSAGE_DATA_INIT.getKey();
    }

}