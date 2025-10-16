package com.jd.newnethp.diag.front.center.service.mq.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.mq.ConvenientFollowUpMsgService;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.message.center.export.MsgChannelExport;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jdh.nethp.message.frame.domain.BuildMsgResult;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.apache.poi.ss.formula.functions.T;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/**
 * 便捷复诊消息发送
 * @author chenweixu3
 * @date 2022/8/3 9:53 AM
 **/
@Service
public class ConvenientFollowUpMsgServiceImpl implements ConvenientFollowUpMsgService {

    private final static Logger logger = LogUtil.getLogger(ConvenientFollowUpMsgServiceImpl.class);
    // 处方事件标识
    private final static String RX_EVENT_LISTENER = "NethpRxEventListener";
    // 电子病例事件标识
    private final static String ELECTRIC_MEDICAL_RECORD_LISTENER = "GenerateElectricMedicalRecordEventListener";
    // 处方创建事件
    private final static String RX_EVENT_TYPE_CREATE = "RX_CREATE";
    // 分布式锁前缀
    private final static String LOCK_PREFIX = "convenientfollowupmsg_lock_";

    @Autowired
    private MessageFrameUtil messageFrameUtil;
    @Autowired
    private RedisLock redisLock;
    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Autowired
    private MsgChannelExport msgChannelExport;


    // 2. 消息发送
    // TODO @张凯 {
    //      【注】以下消息均需使用新增灰度功能！
    //      A单 {
    //          1. 咚咚系统消息：医生已为你开具处方，请遵医嘱用药，并可提前预约医生复诊。温馨提示：便捷复诊只能在问诊中购买，并在当前问诊结束后生效 {
    //              event=convenient_follow_up
    //              eventType=NethpRxEventListener
    //              条件：无
    //          }
    //          2. 咚咚系统消息：医生已为你总结诊疗情况，如有需要，可提前预约医生复诊。温馨提示：便捷复诊只能在问诊中购买，并在当前问诊结束后生效 {
    //              event=convenient_follow_up
    //              eventType=GenerateElectricMedicalRecordEventListener
    //              条件：无
    //          }
    //          3. 便捷复诊卡片：标题，文案，按钮（去预约下单需提供接口） {
    //              event=convenient_follow_up
    //              eventType=NethpRxEventListener/GenerateElectricMedicalRecordEventListener【注】两个地方需要相同的配置
    //              条件：
    //                  问诊中状态
    //                  & 上架了诊中sku
    //                  & 距离问诊结束超过10分钟
    //                  & 公域
    //                  & 极速问诊10003、京医速诊10010、图文问诊10000（需要排除本次新增的场景值）、电话问诊30000、视频问诊20000
    //                  & 复诊系统 mark/read
    //          }
    //      }
    //      B单 {
    //          1. 屏蔽新增场景值原有可能发送的咚咚消息、push、短信 {
    //              MessageSupportSystem 中所有send_rule需屏蔽该场景值
    //              测试过程中发现不需要的消息，需要单独屏蔽
    //          }
    //          2. 咚咚系统消息：便捷复诊已生效，您可与医生交流3轮次 {
    //              event=diag
    //              eventType=DIAG_REPLY
    //              条件：场景值匹配B单
    //          }
    //          3. 短信 12831 {
    //              event=diag
    //              eventType=DIAG_REPLY
    //              条件：场景值匹配B单
    //          }
    //          4. 短信 12832 {
    //              event=diag
    //              eventType=DIAG_REPLY
    //              条件：场景值匹配B单 & 问诊单进行中 & 未消耗完次数
    //              延时：便捷复诊生效t+10天的17点
    //          }
    //      }
    //  }
    @Override
    public Boolean sendConvenientFollowUpMsg(String message, String listener) {
        // 1. 参数提取
        // 【处方事件】仅消费eventType=RX_CREATE，且diagId不为空的事件
        // 【电子病例事件】收到事件即代表向用户推送了电子病例，消费diagId不为空的事件
        Long diagId = null;
        String userPin = null;
        JSONObject jsonObject = JsonUtil.parseObject(message);
        if (RX_EVENT_LISTENER.equals(listener)) {
            if (RX_EVENT_TYPE_CREATE.equals(jsonObject.getString("eventType"))) {
                diagId = jsonObject.getLong("diagId");
                userPin = jsonObject.getString("userPin");
            }
        } else if (ELECTRIC_MEDICAL_RECORD_LISTENER.equals(listener)) {
            diagId = jsonObject.getLong("diagId");
            userPin = jsonObject.getString("patientPin");
        }
        if (diagId == null || StringUtil.isBlank(userPin)) {
            logger.info("ConvenientFollowUpMsgServiceImpl#sendConvenientFollowUpMsg -> diagId 或 userPin 为空，返回true，message={}", message);
            return true;
        }
        // 防止事件并发，增加分布式锁
        boolean result = true;
        String lockKey = LOCK_PREFIX + diagId;
        boolean lockResult = redisLock.tryLock(lockKey, listener, 3L, TimeUnit.MINUTES);
        try {
            if (lockResult) {
                // 判断是否发送过
                UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
                userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
                userOperateMarkDTO.setOperateType(35L);
                userOperateMarkDTO.setSpare(0L);
                userOperateMarkDTO.setPin(String.format("%s_%s", userPin, diagId));
                Boolean send = userOperateMarkExportRpc.isRead(userOperateMarkDTO);
                // 未发送过则发送消息
                if (!Objects.equals(send, Boolean.TRUE)) {
                    logger.info("ConvenientFollowUpMsgServiceImpl#sendConvenientFollowUpMsg -> 准备发送消息, diagId={}, listener={}", diagId, listener);
                    Map<String, Object> param = new HashMap<>();
                    param.put("diagId", diagId);
                    param.put("userPin", userPin);
                    SendMessageData sendMessageData = new SendMessageData();
                    sendMessageData.setEvent("convenient_follow_up");
                    sendMessageData.setEventType(listener);
                    sendMessageData.setParam(param);
                    logger.info("ConvenientFollowUpMsgServiceImpl#sendConvenientFollowUpMsg -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
                    Map<String, MessageSendResultData> stringMessageSendResultDataMap = messageFrameUtil.sendMessageByEvent(sendMessageData);
                    logger.info("ConvenientFollowUpMsgServiceImpl#sendConvenientFollowUpMsg -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(stringMessageSendResultDataMap));
                    userOperateMarkExportRpc.markRead(userOperateMarkDTO);
//                    logger.info("ConvenientFollowUpMsgServiceImpl#sendConvenientFollowUpMsg -> messageFrameUtil.buildMsgBodyByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
//                    BuildMsgResult buildMsgResult = messageFrameUtil.buildMsgBodyByEvent(sendMessageData);
//                    logger.info("ConvenientFollowUpMsgServiceImpl#sendConvenientFollowUpMsg -> messageFrameUtil.buildMsgBodyByEvent 返回 result={}", JsonUtil.toJSONString(buildMsgResult));
//                    List<String> successList = buildMsgResult.getSuccessList();
//                    List<DongDongMsgChannelDTO> successListDTO = new ArrayList<>(successList.size());
//                    List<String> sendResult = new ArrayList<>(successList.size());
//                    if (!CollectionUtils.isEmpty(successList)) {
//                        for (String item : successList) {
//                            successListDTO.add(convertMsgData(item, diagId));
//                        }
//                        if (!CollectionUtils.isEmpty(successListDTO)) {
//                            Stream<DongDongMsgChannelDTO> sorted = successListDTO.stream().sorted(new Comparator<DongDongMsgChannelDTO>() {
//                                @Override
//                                public int compare(DongDongMsgChannelDTO o1, DongDongMsgChannelDTO o2) {
//                                    return o1.getMsgId().compareTo(o2.getMsgId());
//                                }
//                            });
//                            sorted.forEach(o -> {
//                                Result<Boolean> booleanResult = msgChannelExport.sendDongDongMsg(ClientUtil.getRxClientDTO(null), o);
//                                if (booleanResult != null && BusinessErrorCode.SUCCESS.getCode().equals(booleanResult.getCode()) && Objects.equals(booleanResult.getData(), Boolean.TRUE)) {
//                                    sendResult.add(o.getMsgId());
//                                }
//                            });
//                            logger.info("ConvenientFollowUpMsgServiceImpl#sendConvenientFollowUpMsg -> 消息发送结果 result={}", JsonUtil.toJSONString(sendResult));
//                            userOperateMarkExportRpc.markRead(userOperateMarkDTO);
//                        }
//                    }
                }
            }
        } catch (Exception e) {
            logger.error("ConvenientFollowUpMsgServiceImpl#sendConvenientFollowUpMsg -> has error", e);
            result = false;
        } finally {
            if (lockResult) {
                redisLock.unLock(lockKey);
            }
        }
        return result;
    }

    private DongDongMsgChannelDTO convertMsgData(String origin, Long diagId) {
        if (StringUtil.isBlank(origin)) {
            logger.info("ConvenientFollowUpMsgServiceImpl#convertMsgData -> origin is blank");
            return null;
        }
        JSONObject originJson = JsonUtil.parseObject(origin);
        if (Objects.isNull(originJson)) {
            logger.info("ConvenientFollowUpMsgServiceImpl#convertMsgData -> originJson is blank");
            return null;
        }
        DongDongMsgChannelDTO dongDongMsgChannelDTO = new DongDongMsgChannelDTO();
        dongDongMsgChannelDTO.setMsgId(originJson.getString("msgId"));
        dongDongMsgChannelDTO.setDiagId(diagId.toString());
        dongDongMsgChannelDTO.setSid(originJson.getString("sid"));
        dongDongMsgChannelDTO.setType(originJson.getString("type"));
        dongDongMsgChannelDTO.setFromApp(parseData(originJson.getString("from"), "app"));
        dongDongMsgChannelDTO.setFromPin(parseData(originJson.getString("from"), "pin"));
        dongDongMsgChannelDTO.setToApp(parseData(originJson.getString("to"), "app"));
        dongDongMsgChannelDTO.setToPin(parseData(originJson.getString("to"), "pin"));
        dongDongMsgChannelDTO.setRender(originJson.getString("render"));
        dongDongMsgChannelDTO.setCustomerJsonData(parseData(originJson.getString("chatinfo"), "customJsonData"));
        dongDongMsgChannelDTO.setChatinfo(originJson.getString("chatinfo"));
        dongDongMsgChannelDTO.setNativeId(parseData(originJson.getString("template"), "nativeId"));
        dongDongMsgChannelDTO.setContent(originJson.getString("content"));
        dongDongMsgChannelDTO.setExeParam(null);
        dongDongMsgChannelDTO.setActionCode(originJson.getString("actionCode"));
        dongDongMsgChannelDTO.setVisiblePins(parseListData(originJson.getString("chatinfo"), "visiblePins"));
        dongDongMsgChannelDTO.setAtAll(null);
        dongDongMsgChannelDTO.setUrl(originJson.getString("url"));
        dongDongMsgChannelDTO.setWidth(originJson.getString("width"));
        dongDongMsgChannelDTO.setHeight(originJson.getString("height"));
        dongDongMsgChannelDTO.setMsgHidePins(parseListData(originJson.getString("chatinfo"), "msgHidePins"));
        dongDongMsgChannelDTO.setDuration(null);
        dongDongMsgChannelDTO.setNoServer(null);
        dongDongMsgChannelDTO.setData(null);
        return dongDongMsgChannelDTO;
    }

    private String parseData(String data, String key) {
        if (StringUtil.isNotBlank(data)) {
            JSONObject json = JsonUtil.parseObject(data);
            if (Objects.nonNull(json)) {
                return json.getString(key);
            }
        }
        return null;
    }

    private List<String> parseListData(String data, String key) {
        if (StringUtil.isNotBlank(data)) {
            JSONObject json = JsonUtil.parseObject(data);
            if (Objects.nonNull(json)) {
                JSONArray key1 = json.getJSONArray(key);
                if (Objects.nonNull(key1)) {
                    return key1.toJavaList(String.class);
                }
            }
        }
        return null;
    }

}