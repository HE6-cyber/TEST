package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.patient.center.export.core.service.cache.DiagCacheExportService;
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
 * hasYunDTPNum初始化
 *
 * @author chenweixu3
 * @date 2021-06-28 11:27
 */
@Service
public class HasYunDTPNumInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(HasYunDTPNumInit.class);

    @Autowired
    private DiagCacheExportService diagCacheExportServiceJsf;
    @Autowired
    private DuccUtil duccUtil;


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        Boolean hasYunDTPNum = false;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("HasYunDTPNumInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            String userPin = diagInfo.getUserPin();
            String doctorPin = diagInfo.getDoctorPin();
            // 双十一优化前置判断，减少调用量，为保险增加开关
            if (duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.MESSAGE_INIT_PRE_CHECK_SWITCH, false)) {
                if (DiagTypeEnum.IMAGE_TEXT_YUN_DTP.getId().equals(diagInfo.getDiagType()) && StringUtil.isNotBlank(userPin) && StringUtil.isNotBlank(doctorPin)) {
                    hasYunDTPNum = getYunDTPNumByDocPinAndPatPin(userPin, doctorPin);
                } else {
                    logger.debug("HasYunDTPNumInit#initData -> userPin or doctorPin is null, diagId={}, HasYunDTPNumInit return false", diagInfo.getPlatformDiagId());
                }
            } else {
                if (StringUtil.isNotBlank(userPin) && StringUtil.isNotBlank(doctorPin)) {
                    hasYunDTPNum = getYunDTPNumByDocPinAndPatPin(userPin, doctorPin);
                } else {
                    logger.debug("HasYunDTPNumInit#initData -> userPin or doctorPin is null, diagId={}, HasYunDTPNumInit return false", diagInfo.getPlatformDiagId());
                }
            }
        } catch (DataInitException de) {
            logger.error("HasYunDTPNumInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("HasYunDTPNumInit#initData -> has error", e);
        }
        logger.info("HasYunDTPNumInit#initData -> hasYunDTPNum={}", hasYunDTPNum.toString());
        return hasYunDTPNum;
    }

//    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.HasYunDTPNumInit.getYunDTPNumByDocPinAndPatPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean getYunDTPNumByDocPinAndPatPin(String userPin, String doctorPin) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.HasYunDTPNumInit.getYunDTPNumByDocPinAndPatPin");
        logger.debug("HasYunDTPNumInit#getYunDTPNumByDocPinAndPatPin -> userPin={}, doctorPin={}", userPin, doctorPin);
        Result<Boolean> jsfResult = null;
        try {
            jsfResult = diagCacheExportServiceJsf.getYunDTPNumByDocPinAndPatPin(userPin, doctorPin);
            logger.debug("HasYunDTPNumInit#getYunDTPNumByDocPinAndPatPin -> result={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && DefaultErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                Boolean jsfData = jsfResult.getData();
                logger.debug("HasYunDTPNumInit#getYunDTPNumByDocPinAndPatPin -> return={}", jsfData);
                return jsfData;
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("HasYunDTPNumInit#getYunDTPNumByDocPinAndPatPin -> has error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.newnethp.diag.patient.center.export.core.service.cache.DiagCacheExportService.getYunDTPNumByDocPinAndPatPin error, success return, not expect result.");
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_HASYUNDTPNUM_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_HASYUNDTPNUM_DATA_INIT.getKey();
    }

}