package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.export.triage.dto.TransferApplyDTO;
import com.jd.newnethp.diag.export.triage.service.TriageInfoExport;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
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
 * transferApply初始化
 *
 * @author chenweixu3
 * @date 2021-04-22 10:27
 */
@Service
public class TransferApplyInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(TransferApplyInit.class);

    private final static String TransferApplyInitSwitch = "TransferApplyInit_Switch";

    @Autowired
    private TriageInfoExport triageInfoExport;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        TransferApplyDTO transferApply = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.error("TransferApplyInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            // 双十一优化前置判断，减少调用量，为保险增加开关
            if (duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, TransferApplyInitSwitch, false)) {
                // 问诊单字段innerBusinessData.interrogationReferralCount不存在表示没有发生过转诊
                InnerBusinessData innerBusinessData = (InnerBusinessData) messageDataMap.get(MessageDataInitEnum.COMMON_INNERBUSINESSDATA_OF_MESSAGE_DATA_INIT.getKey());
                logger.info("TransferApplyInit#initData -> innerBusinessData={}", JsonUtil.toJSONString(innerBusinessData));
                if (innerBusinessData != null) {
                    if (innerBusinessData.getInterrogationReferralCount() != null) {
                        transferApply = getTransferApply(diagInfo.getUserPin(), diagInfo.getOrderId());
                    } else {
                        logger.info("TransferApplyInit#initData -> 没有转诊标识，返回null");
                    }
                } else {
                    transferApply = getTransferApply(diagInfo.getUserPin(), diagInfo.getOrderId());
                }
            } else {
                transferApply = getTransferApply(diagInfo.getUserPin(), diagInfo.getOrderId());
            }
        } catch (DataInitException de) {
            logger.error("TransferApplyInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.info("TransferApplyInit#initData -> has error", e);
        }
        logger.info("TransferApplyInit#initData -> transferApply={}", JsonUtil.toJSONString(transferApply));
        return transferApply;
    }

    public TransferApplyDTO getTransferApply(String userPin, Long orderId) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.TransferApplyInit_getTransferApply");
        logger.info("TransferApplyInit#getTransferApply -> userPin:{}, orderId:{}", userPin, orderId);
        try {
            Result<TransferApplyDTO> result = triageInfoExport.getTransferApplyByOrderIdAndUserPin(RxClientUtil.getRxClientDTO(""), userPin, orderId);
            logger.info("TransferApplyInit#getTransferApply -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.error("TransferApplyInit#getTransferApply -> cause error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "TransferApplyInit#getTransferApply -> RPC查询分诊转诊记录出错");
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_TRANSFERAPPLY_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_TRANSFERAPPLY_OF_MESSAGE_DATA_INIT.getKey();
    }

}