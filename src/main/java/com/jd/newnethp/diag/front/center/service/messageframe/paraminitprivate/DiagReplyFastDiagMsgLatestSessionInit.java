package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import cn.hutool.core.map.MapUtil;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.export.triage.dto.TransferApplyDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessTypeEnum;
import com.jd.newnethp.in.diag.export.im.dto.MessageQueryParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.base.ChatMessageBody;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.base.ChatMessageBodyChatInfo;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * diagReplyFastDiagMsgLatestSession初始化
 *
 * @author chenweixu3
 * @date 2021-04-23 18:27
 */
@Service
public class DiagReplyFastDiagMsgLatestSessionInit implements MessageDataInit {

    private static final Logger logger = LogUtil.getLogger(DiagReplyFastDiagMsgLatestSessionInit.class);

    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        List<Object> diagReplyFastDiagMsgLatestSession = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.debug("DiagReplyFastDiagMsgLatestSessionInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            InnerBusinessData innerBusinessDataObj = diagInfo.getInnerBusinessDataObj();
            TransferApplyDTO transferApply = (TransferApplyDTO) messageDataMap.get(MessageDataInitEnum.COMMON_TRANSFERAPPLY_OF_MESSAGE_DATA_INIT.getKey());
            if (null == transferApply) {
                logger.debug("DiagReplyFastDiagMsgLatestSessionInit#initData -> 上下文中不存在transferApply");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "上下文中不存在transferApply");
            }
            boolean sceneFlag = false;
            if(innerBusinessDataObj != null && innerBusinessDataObj.getBusinessScene() != null){
                sceneFlag = duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.LATEST_SESSION_SCENE_CONFIG,String.valueOf(innerBusinessDataObj.getBusinessScene()));
            }
            if (
                    (BusinessTypeEnum.FAST_DIAG.getType().equals(diagInfo.getBusinessType()) || BusinessTypeEnum.IMAGE_TEXT_FULL_TIME.getType().equals(diagInfo.getBusinessType()) || sceneFlag) &&
                    (StringUtil.isNotBlank(transferApply.getApplicantPin()))
            ) {
                diagReplyFastDiagMsgLatestSession = prepareLatestSessionForReferral(diagInfo, transferApply.getApplicantPin());
            }
        } catch (DataInitException de) {
            logger.error("DiagReplyFastDiagMsgLatestSessionInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.debug("DiagReplyFastDiagMsgLatestSessionInit#initData -> has error", e);
        }
        logger.info("DiagReplyFastDiagMsgLatestSessionInit#initData -> diagReplyFastDiagMsgLatestSession={}", diagReplyFastDiagMsgLatestSession);
        return diagReplyFastDiagMsgLatestSession;
    }

    public List<Object> prepareLatestSessionForReferral(DiagInfoTransferDTO diagInfo, String latestDoctorPin) {
        List<Object> latestMsg = new ArrayList<>();
        if (StringUtil.isNotBlank(diagInfo.getInnerBusinessDataObj().getReferralSid())) {
            CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.DiagReplyFastDiagMsgLatestSessionInit.prepareLatestSessionForReferral");
            try {
                MessageQueryParam param = new MessageQueryParam();
                param.setDiagId(diagInfo.getPlatformDiagId());
                param.setSid(diagInfo.getInnerBusinessDataObj().getReferralSid());
                param.setPage(1);
                param.setPageSize(1000);
                List<com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgByParams(param);
                // 判断符合条件的消息：非服务端发送的消息 || 半托管消息
                if (CollectionUtil.isNotEmpty(chatMessages)) {
                    for (com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage chatMessage : chatMessages) {
                        try {
                            ChatMessageBody body = chatMessage.getBody();
                            if (Objects.isNull(body)) {
                                continue;
                            }
                            ChatMessageBodyChatInfo chatinfo = body.getChatinfo();
                            if (Objects.isNull(chatinfo)) {
                                continue;
                            }
                            boolean isBanTuoGuan = false;
                            Map<String, Integer> msgLabelExt = chatinfo.getMsgLabelExt();
                            if (MapUtil.isNotEmpty(msgLabelExt)) {
                                if (msgLabelExt.containsKey("25") && msgLabelExt.get("25") == 1) {
                                    isBanTuoGuan = true;
                                }
                            }
                            boolean isFromServer = Objects.equals(chatinfo.getSendFrom(), "server");
                            if (isFromServer && !isBanTuoGuan) {
                                continue;
                            }
                            chatMessage.getBody().setAction(null);
                            latestMsg.add(chatMessage);
                        } catch (Exception e) {
                            logger.debug("DiagReplyFastDiagMsgLatestSessionInit#prepareLatestSessionForReferral -> for has error:",e);
                        }
                    }
                }
            } catch (Exception e) {
                UmpUtil.getInstance().error(callerInfo);
                logger.debug("DiagReplyFastDiagMsgLatestSessionInit#prepareLatestSessionForReferral -> has error",e);
            } finally {
                UmpUtil.getInstance().end(callerInfo);
            }
        }
        logger.info("DiagReplyFastDiagMsgLatestSessionInit#prepareLatestSessionForReferral -> latestMsg:{}", JsonUtil.toJSONString(latestMsg));
        return latestMsg;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_DIAGREPLYFASTDIAGMSGLATESTSESSION_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_DIAGREPLYFASTDIAGMSGLATESTSESSION_OF_MESSAGE_DATA_INIT.getKey();
    }

}