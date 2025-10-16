package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.health.management.platform.employee.export.service.UserServicePackageExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.review.center.export.dto.NewnethpFamilyDoctorFirstOrderDTO;
import com.jd.newnethp.diag.review.center.export.service.FamilyDoctorFirstOrderExport;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * familyDoctorFirstOrderDTO初始化
 *
 * @author chenweixu3
 * @date 2021-06-10 19:27
 */
@Service
public class FamilyDoctorFirstOrderDTOInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(FamilyDoctorFirstOrderDTOInit.class);

    @Autowired
    private FamilyDoctorFirstOrderExport familyDoctorFirstOrderExport;
    @Autowired
    private UserServicePackageExportService userServicePackageExportService;
    @Autowired
    private DuccUtil duccUtil;


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        NewnethpFamilyDoctorFirstOrderDTO familyDoctorFirstOrderDTO = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("FamilyDoctorFirstOrderDTOInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            String userPin = diagInfo.getUserPin();
            Long packageId = diagInfo.getBeneficialPackageId();
            if (StringUtil.isBlank(userPin) || packageId == null) {
                logger.debug("FamilyDoctorFirstOrderDTOInit#initData -> 上下文diagInfo信息缺少userPin或beneficialPackageId, diagId={}", diagInfo.getPlatformDiagId());
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            familyDoctorFirstOrderDTO = queryFamilyDoctorFirstOrderDTO(userPin, packageId);
            // 由于健管侧BUG，导致此处问诊单packageId在复诊系统不一定能查询得到首单
            // 2021-09-30，临时方案为健管侧提供新接口，使用问诊单上packageId查询旧的packageId，然后再去查询复诊系统
            if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.FDOCTOR_MESSAGE_HM_SWITCH, false)) {
                if (familyDoctorFirstOrderDTO == null) {
                    Long packageIdOld = queryRevertId(packageId);
                    if (packageIdOld != null) {
                        familyDoctorFirstOrderDTO = queryFamilyDoctorFirstOrderDTO(userPin, packageIdOld);
                    }
                }
            }
        } catch (DataInitException de) {
            logger.error("FamilyDoctorFirstOrderDTOInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("FamilyDoctorFirstOrderDTOInit#initData -> has error", e);
        }
        logger.info("FamilyDoctorFirstOrderDTOInit#initData -> familyDoctorFirstOrderDTO={}", JsonUtil.toJSONString(familyDoctorFirstOrderDTO));
        return familyDoctorFirstOrderDTO;
    }

//    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate.FamilyDoctorFirstOrderDTOInit.queryFamilyDoctorFirstOrderDTO", mState = {JProEnum.TP, JProEnum.FunctionError})
    public NewnethpFamilyDoctorFirstOrderDTO queryFamilyDoctorFirstOrderDTO(String userPin, Long packageId) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.FamilyDoctorFirstOrderDTOInit.queryFamilyDoctorFirstOrderDTO");
        logger.debug("FamilyDoctorFirstOrderDTOInit#queryFamilyDoctorFirstOrderDTO -> userPin={}, packageId={}", userPin, packageId);
        Result<NewnethpFamilyDoctorFirstOrderDTO> jsfResult = null;
        try {
            jsfResult = familyDoctorFirstOrderExport.queryFamilyDoctorFirstOrderByUserPinAndBeneficialPackageId(userPin, packageId);
            logger.debug("FamilyDoctorFirstOrderDTOInit#queryFamilyDoctorFirstOrderDTO -> rpc call result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && DefaultErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            } else {
                return null;
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("FamilyDoctorFirstOrderDTOInit#queryFamilyDoctorFirstOrderDTO -> cause error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.newnethp.diag.review.center.export.service.FamilyDoctorFirstOrderExport.queryFamilyDoctorFirstOrderByUserPinAndBeneficialPackageId error");
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

//    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate.FamilyDoctorFirstOrderDTOInit.queryRevertId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long queryRevertId(Long packageId) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.FamilyDoctorFirstOrderDTOInit.queryRevertId");
        logger.debug("FamilyDoctorFirstOrderDTOInit#queryRevertId -> packageId={}", packageId);
        JsfResult<Long> jsfResult = null;
        try {
            jsfResult = userServicePackageExportService.queryRevertId(packageId);
            logger.debug("FamilyDoctorFirstOrderDTOInit#queryRevertId -> rpc call result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && DefaultErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("FamilyDoctorFirstOrderDTOInit#queryRevertId -> cause error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.health.management.platform.employee.export.service.UserServicePackageExportService.queryRevertId error, success return, not expect result.");
    }
    
    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_FAMILYDOCTORFIRSTORDERDTO_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_FAMILYDOCTORFIRSTORDERDTO_OF_MESSAGE_DATA_INIT.getKey();
    }

}