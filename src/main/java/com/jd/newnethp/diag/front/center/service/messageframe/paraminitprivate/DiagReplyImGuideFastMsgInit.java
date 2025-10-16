package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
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
 * im页聊天时, 患者被引导转诊极速问诊
 * 新接诊页面发送聊天记录给医患两端
 * 转诊卡代替主诉卡
 *
 * @author fanxinxin
 * @date 2022-10-28 10:49
 */
@Service
public class DiagReplyImGuideFastMsgInit implements MessageDataInit {

    private static Logger logger = LogUtil.getLogger(DiagReplyImGuideFastMsgInit.class);

    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        Object beforeImMsg = null;
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (null == diagInfo) {
                logger.info("DiagReplyImGuideFastMsgInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            String businessData = diagInfo.getBusinessData();
            JSONObject jsonObject = JsonUtil.parseObject(businessData);
            String relateSid = jsonObject.getString("relateSid");
            String relateDiagId = jsonObject.getString("relateDiagId");
            String onlyChatRecord = jsonObject.getString("onlyChatRecord");
            if (StringUtil.isBlank(relateSid) || StringUtil.isBlank(relateDiagId) || StringUtil.isBlank(onlyChatRecord)) {
                return beforeImMsg;
            }
            beforeImMsg = prepareBeforeImMsgForDiagReply(diagInfo, relateSid, relateDiagId);
        } catch (DataInitException de) {
            logger.error("DiagReplyImGuideFastMsgInit#initData -> has DataInitException", de);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        } catch (Exception e) {
            logger.error("DiagReplyImGuideFastMsgInit#initData -> has error", e);
        }
        logger.info("DiagReplyImGuideFastMsgInit#initData -> beforeImMsg={}", beforeImMsg);
        return beforeImMsg;
    }

    private List<Object> prepareBeforeImMsgForDiagReply(DiagInfoTransferDTO diagInfo, String relateSid, String relateDiagId) {
        List<Object> latestMsg = new ArrayList<>();
        CallerInfo callerInfo = UmpUtil.getInstance().start("front.center.msg.init.DiagReplyImGuideFastMsgInit.prepareBeforeImMsgForDiagReply");
        try {
            MessageQueryParam param = new MessageQueryParam();
            param.setDiagId(Long.parseLong(relateDiagId));
            param.setSid(relateSid);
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
                        logger.debug("DiagReplyImGuideFastMsgInit#prepareBeforeImMsgForDiagReply -> for has error:", e);
                    }
                }
            }
        } catch (Exception e) {
            UmpUtil.getInstance().error(callerInfo);
            logger.debug("DiagReplyImGuideFastMsgInit#prepareBeforeImMsgForDiagReply -> has error", e);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }

        logger.info("DiagReplyImGuideFastMsgInit#prepareBeforeImMsgForDiagReply -> latestMsg:{}", JsonUtil.toJSONString(latestMsg));
        return latestMsg;
    }


    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PRI_DIAGREPLYIMGUIDE_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PRI_DIAGREPLYIMGUIDE_OF_MESSAGE_DATA_INIT.getKey();
    }

}