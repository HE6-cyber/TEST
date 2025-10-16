package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.rx.doctor.export.service.RxCenterDoctorExportService;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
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

import javax.annotation.Resource;

/**
 * diagReplyCheckApplyOpenRxEnable初始化
 *
 * @author chenweixu3
 * @date 2021-04-28 18:27
 */
@Service
public class DiagReplyCheckApplyOpenRxEnableInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DiagReplyCheckApplyOpenRxEnableInit.class);

    @Autowired
    private RxCenterDoctorExportService rxCenterDoctorExportService;

    @Resource
    private DuccUtil duccUtil;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        Boolean diagReplyCheckApplyOpenRxEnable = true;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("DiagReplyCheckApplyOpenRxEnableInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            Boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.MSG_SWITCH_OPENRX,true);
            if(flag){
                if (diagInfo.getPatientId() != null && StringUtils.isNotBlank(diagInfo.getDoctorPin())) {
                    diagReplyCheckApplyOpenRxEnable = checkApplyOpenRxEnable(diagInfo.getPatientId(), diagInfo.getDoctorPin());
                }
            }
        } catch (DataInitException de) {
            logger.error("DiagReplyCheckApplyOpenRxEnableInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("DiagReplyCheckApplyOpenRxEnableInit#initData -> has error", e);
        }
        logger.info("DiagReplyCheckApplyOpenRxEnableInit#initData -> diagReplyCheckApplyOpenRxEnable={}", diagReplyCheckApplyOpenRxEnable);
        return diagReplyCheckApplyOpenRxEnable;
    }

//    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.initparamimpl.DiagReplyCheckApplyOpenRxEnableInit.checkApplyOpenRxEnable", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean checkApplyOpenRxEnable(Long patientId, String doctorPin) {
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.DiagReplyCheckApplyOpenRxEnableInit.checkApplyOpenRxEnable");
        JsfResult<Boolean> jsfResult;
        try {
            jsfResult = rxCenterDoctorExportService.applyOpenRxEnable(doctorPin, patientId);
            if(jsfResult == null || !jsfResult.isSuccess() || jsfResult.getData() == null) {
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc rpc call com.jd.nethp.rx.doctor.export.service.RxCenterDoctorExportService.applyOpenRxEnable 返回错误");
            }
            logger.debug("DiagReplyCheckApplyOpenRxEnableInit#checkApplyOpenRxEnable -> rpc result:{}", JsonUtil.toJSONString(jsfResult));
            return jsfResult.getData();
        } catch (Throwable e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("DiagReplyCheckApplyOpenRxEnableInit#checkApplyOpenRxEnable -> has error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "rpc call com.jd.nethp.rx.doctor.export.service.RxCenterDoctorExportService.applyOpenRxEnable 调用错误");
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_DIAGREPLYCHECKAPPLYOPENRXENABLE_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_DIAGREPLYCHECKAPPLYOPENRXENABLE_OF_MESSAGE_DATA_INIT.getKey();
    }

}