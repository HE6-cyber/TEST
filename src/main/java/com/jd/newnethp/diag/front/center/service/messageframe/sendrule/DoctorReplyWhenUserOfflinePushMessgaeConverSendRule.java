package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.alibaba.fastjson.JSONObject;
import com.jd.jsf.gd.util.StringUtils;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.OrderSourceEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.ShieldingMessages;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.util.Preconditions;
import com.jd.newnethp.diag.front.center.service.messageframe.util.VenderEmum;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageBodyChatInfo;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagChannelEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagStatusEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
 * @Description:
 * @Author:liuliangliang1
 * @date:2022/9/6 17:01
 */
@Component("doctorReplyWhenUserOfflinePushMessgaeConverSendRule")
public class DoctorReplyWhenUserOfflinePushMessgaeConverSendRule extends AbstractSendMsgRule {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    /**
     * tips
     */
    private final String DONGDONG_MSG_render_tips = "tips";

    /**
     * sys
     */
    private final String DONGDONG_MSG_RENDER_SYS = "sys";
    /**
     * 消息发送标识
     */
    public static final String SEND_FROM_SERVER = "server";

    //消息迁移  ducc屏蔽类外层开关
    private static final String MSG_TRANSFER_SWITCH = "msg_transfer_switch";
    //消息迁移  正在验证走切量屏蔽类
    private static final String MSG_TRANSFER_SHIELDINGMESSAGES_CLASS = "msg_transfer_shieldingmessages_class";
    //消息迁移  已经验证过，不走切量，仍需屏蔽类
    private static final String MSG_TRANSFER_HAVE_CHECKED_WHITE_LIST = "msg_transfer_have_checked_white_list";
    //是否推送所有离线消息
    private final String IS_ALL_OFFLINE_MESSAGE_SEND_PUSH = "is_all_offline_message_send_push";
    //ducc消息屏蔽业务key值
    private static final String SHIELDINGMESSAGES_BUSINESS = "shieldingMessages_business";
    //ducc消息屏蔽类key值
    private static final String SHIELDINGMESSAGES_CLASS = "shieldingMessages_class";

    /**
     * mq发送前的规则校验
     * @param messageDataMap
     * @param sendMessageData
     * @param sendMsgConfig
     * @return 返回false 表示不符合规则 不发送该消息
     */
    @Override
    protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        logger.info("进入迁移规则");
        if (sendMessageData == null || sendMessageData.getParam() == null) {
            logger.error("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule#executing -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            return false;
        }
        if (messageDataMap == null) {
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule#executing -> 订单信息为空，不发送此规则消息");
            return false;
        }

        ChatMessage chatMessage = (ChatMessage) sendMessageData.getParam().get("chatMessage");
        logger.info("进入迁移规则2  chatMessage={}",JsonUtil.toJSONString(chatMessage));

        //checkFromApp
        if (!checkFromApp(chatMessage)) {
            return false;
        }

        if (!getValidChatMessage(chatMessage) || chatMessage.getMid() == null){
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule--executing校验失败--chatMessage={}",JsonUtil.toJSONString(chatMessage));
            return false;
        }

        Long diagId = Long.valueOf(chatMessage.getBody().getChatinfo().getDiagId());
        logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule--executing--diagId={}",JsonUtil.toJSONString(diagId));
        //获取问诊单信息
        DiagInfoDTO diagInfoDTO = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(diagId, null);
        logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule#executing -> 上下文获取 diagInfoDTO={}", JsonUtil.toJSONString(diagInfoDTO));
        //问诊单信息 校验规则
        if (!getValidDiagInfoDto(diagInfoDTO)){
            return false;
        }


        Preconditions.checkNotNullWithParamInvalidException(diagInfoDTO.getDoctorName(), diagInfoDTO.getUserPin());
        ShieldingMessages shieldingMessages = new ShieldingMessages();
        shieldingMessages.setClassName(this.getClass().getName());
        shieldingMessages.setTenantType(diagInfoDTO.getTenantType());
        shieldingMessages.setTenantTypeKey("tenantType");
        shieldingMessages.setUserPin(diagInfoDTO.getUserPin());
        if(checkIsNeedShieldingMessages(shieldingMessages)){
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule#executing|此条消息在ducc配置为屏蔽不发");
            return false;
        }
        if(checkIsShieldingMessages(shieldingMessages)){
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule#executing|此条消息在ducc配置为屏蔽不发");
            return false;
        }
        if (!DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagInfoDTO.getDiagnoseStatus())) {
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule#executing,非问诊中，不处理");
            return false;
        }
        logger.info("规则迁移3  --》 校验通过");
        return true;
    }

    private boolean checkIsShieldingMessages(ShieldingMessages shieldingMessages) {
        Boolean msTransferSwitch = duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, MSG_TRANSFER_SWITCH,false);
        if(msTransferSwitch){
            //已验证完成的，直接屏蔽，不走切量逻辑
            String msgHaveCheckedWhitList = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM,MSG_TRANSFER_HAVE_CHECKED_WHITE_LIST,"");
            if(StringUtils.isNotEmpty(msgHaveCheckedWhitList) && StringUtils.isNotEmpty(shieldingMessages.getClassName())){
                if(msgHaveCheckedWhitList.contains(shieldingMessages.getClassName())){
                    logger.info("checkIsShieldingMessages---blacklist---className:{}",shieldingMessages.getClassName());
                    return true;
                }
            }
            //消息迁移根据类屏蔽、切量
            String msgTransferShieldClassNameValues = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM,MSG_TRANSFER_SHIELDINGMESSAGES_CLASS);
            JSONObject msgTransferJsonObject = JsonUtil.parseObject(msgTransferShieldClassNameValues).getJSONObject(shieldingMessages.getClassName());
            if(msgTransferJsonObject == null){
                return false;
            }
            HashSet<String> msgTransferClassNameSet = new HashSet<>(Arrays.asList(msgTransferJsonObject.getString(shieldingMessages.getTenantTypeKey()).split(",")));
            if(msgTransferClassNameSet!=null &&!msgTransferClassNameSet.isEmpty() && msgTransferClassNameSet.contains(shieldingMessages.getTenantType())){

                if(StringUtils.isNotEmpty(shieldingMessages.getUserPin())){
                    return tangent(shieldingMessages.getUserPin());
                }else{
                    return false;
                }
            }
            return false;
        }
        return false;

    }

    /**
     * @description: 是否走切量及切量百分比
     * @param userPin: userPin
     * @return: boolean
     */
    private boolean tangent(String userPin) {
        try {
            String userPinInWhiteList = querySendFlag("message_transfer_to_front_white_list_switch");
            if(userPinInWhiteList.contains(userPin) || "ALL".equals(userPinInWhiteList)){
                logger.info("MsgConfigServiceImpl---tangent---whiteList:{},userPin:{}",userPinInWhiteList,userPin);
                return true;
            }
            String grayscaleStr = querySendFlag("message_transfer_to_front_grayscale_switch");
            Integer grayscaleInt = Integer.valueOf(grayscaleStr);
            int hash = userPin.hashCode();
            String hashStr = String.valueOf(hash);
            String subString;
            if(hashStr.length() >= 2){
                subString = hashStr.substring(hashStr.length() - 2);
            }else{
                subString = hashStr;
            }
            int subInt = Integer.parseInt(subString);
            if(subInt < grayscaleInt){
                //logger.info("MsgConfigServiceImpl---tangent---subInt:{},grayscaleInt:{}",subInt,grayscaleInt);
                return  true;
            }
        }catch (Exception e){
            logger.error("MsgConfigServiceImpl->tangent,error",e);
        }
        return  false;
    }


    private String querySendFlag(String key){
        // 忽略发送的ducc key
        String ignore_send_ducc_key = "ignore_send_ducc_key";
        String stringConfig = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, ignore_send_ducc_key);
        JSONObject parseObject = JsonUtil.parseObject(stringConfig);
        String string = parseObject.getString(key);
        return string;
    }




    private boolean checkIsNeedShieldingMessages(ShieldingMessages shieldingMessages) {
        String shieldBusinessValues = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM,SHIELDINGMESSAGES_BUSINESS);
        HashSet<String> businessSet = new HashSet<>(Arrays.asList(shieldBusinessValues.split(",")));
        if(businessSet!= null &&!businessSet.isEmpty() && businessSet.contains(shieldingMessages.getTenantType())){
            return true;
        }
        String shieldClassNameValues = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM,SHIELDINGMESSAGES_CLASS);
        JSONObject jsonObject = JsonUtil.parseObject(shieldClassNameValues).getJSONObject(shieldingMessages.getClassName());
        if(jsonObject == null){
            return false;
        }
        HashSet<String> classNameSet = new HashSet<>(Arrays.asList(jsonObject.getString(shieldingMessages.getTenantTypeKey()).split(",")));
        if(classNameSet!=null &&!classNameSet.isEmpty() && classNameSet.contains(shieldingMessages.getTenantType())){
            return true;
        }
        return false;
    }

    private boolean getValidDiagInfoDto(DiagInfoDTO diagInfoDTO) {
        if (null == diagInfoDTO) {
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule#executing -> 上下文中不存在问诊单信息，校验不通过，不发送此规则消息");
            return false;
        }

        //排除不发送的问诊单类型
        List<Integer> allowDiagTypes = getAllowDiagTypes();
        if (!allowDiagTypes.contains(diagInfoDTO.getDiagType())) {
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule#executing -> 问诊单类型不在此次允许范围中，校验不通过，不发送此规则消息");
            return false;
        }
//        //排除不发送的问诊单场景值 包含就不发送
//        List<String> allowDiagBusinessScene = getAllowDiagBusinessScenes();
//        if (allowDiagBusinessScene.contains(JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData()).getString("businessScene"))) {
//            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule#executing -> 问诊单场景值不在此次允许范围中，校验不通过，不发送此规则消息");
//            return false;
//        }
        //排除不发送的问诊单channel 不包含就不发送
        List<String> allowDiagChannels = getAllowDiagChannels();
        if (!allowDiagChannels.contains(diagInfoDTO.getChannel().toString())) {
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule#executing -> 问诊单channel不在此次允许范围中，校验不通过，不发送此规则消息");
            return false;
        }
        //排除不发送的问诊单tenantType 不包含就不发送
        List<String> allowDiagTenantTypes = getAllowDiagTenantTypes();
        if (!allowDiagTenantTypes.contains(diagInfoDTO.getTenantType())) {
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule#executing -> 问诊单tenantType不在此次允许范围中，校验不通过，不发送此规则消息");
            return false;
        }
        //排除不发送的问诊单venderId 不包含就不发送
        List<Long> allowDiagVenderIds = getAllowDiagVenderIds();
        if (!allowDiagVenderIds.contains(diagInfoDTO.getVenderId())) {
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule#executing -> 问诊单venderId不在此次允许范围中，校验不通过，不发送此规则消息");
            return false;
        }
        //排除不发送的问诊单 OrderSource 不包含就不发送
        List<Integer> allowDiagOrderSource = getAllowDiagOrderSource();
        if (!allowDiagOrderSource.contains(diagInfoDTO.getSubsystemDiagSource())) {
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule#executing -> 问诊单OrderSource不在此次允许范围中，校验不通过，不发送此规则消息");
            return false;
        }
        return true;
    }


    private boolean checkFromApp(ChatMessage message) {
        String fromApp = message.getFrom().getApp();
        // 非医生发给患者的消息,不进行处理
        if (StringUtil.isBlank(fromApp)) {
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule-->fromApp is null");
            return false;
        }else {
            DongDongAppEnum[] dongDongAppEnums = DongDongAppEnum.values();
            for (DongDongAppEnum dongDongAppEnum : dongDongAppEnums) {
                if (dongDongAppEnum.getDoctorApp().equals(fromApp)) {
                    return true;
                }
            }
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule-->checkFromApp 校验通过");
        }
        logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule-->getValidChatMessage,非医生发来的消息,不进行处理");
        return false;
    }


    private boolean getValidChatMessage(ChatMessage message) {

        ChatMessageBodyChatInfo chatinfo = message.getBody().getChatinfo();
        if (chatinfo == null || chatinfo.getSid() == null || "1".equals(chatinfo.getAddressBook())) {
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule-->getValidChatMessage,chatinfo or sid is empty,不处理");
            return false;
        }

        // tips 和 sys 消息不处理
        String render = message.getBody().getRender();
        if (DONGDONG_MSG_render_tips.equals(render) || DONGDONG_MSG_RENDER_SYS.equals(render)) {
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule-->getValidChatMessage,tips和sys消息,不进行处理");
            return false;
        }

        //是否所有离线消息都需要发送，而不需判断是否真实消息
        Boolean isNeedSend = duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, IS_ALL_OFFLINE_MESSAGE_SEND_PUSH);
        String sendFrom = chatinfo.getSendFrom();
        if (!isNeedSend && SEND_FROM_SERVER.equals(sendFrom)) {
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule-->getValidChatMessage,服务端发送的消息,不进行处理");
            return false;
        }

        // 非 text、image、voice、卡片消息,不进行处理
        String messageType = message.getBody().getType();
        boolean typeAllowed = "text".equals(messageType) || "image".equals(messageType) || "voice".equals(messageType) ||"template2".equals(messageType);
        if (!typeAllowed) {
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule-->getValidChatMessage,非 text、image、voice、template2消息,不进行处理");
            return false;
        }

        String diagId = chatinfo.getDiagId();
        if(StringUtil.isEmpty(diagId)) {
            logger.info("DoctorReplyWhenUserOfflinePushMessgaeConverSendRule-->getValidChatMessage,diagId is null");
            return false;
        }
        return true;

    }

    //获取允许发消息的问诊单类型集合
    private List<Integer> getAllowDiagTypes(){
        List<Integer> diagTypeEnums = new ArrayList<>();
        // 图文问诊-普通问诊
        diagTypeEnums.add(DiagTypeEnum.IMAGE_TEXT_COMMON.getId());
        // 图文问诊-诊后管理
        diagTypeEnums.add(DiagTypeEnum.AFTER_IMAGE_TEXT.getId());
        // 图文问诊-云DTP
        diagTypeEnums.add(DiagTypeEnum.IMAGE_TEXT_YUN_DTP.getId());
        // 图文问诊-快速提问
        diagTypeEnums.add(DiagTypeEnum.IMAGE_TEXT_FAST_DIAG.getId());
        // 图文问诊-购药开方
        diagTypeEnums.add(DiagTypeEnum.IMAGE_TEXT_MEDICINE_RX_DIAG.getId());
        // "图文问诊-购药店送
        diagTypeEnums.add(DiagTypeEnum.IMAGE_TEXT_SHOP_RX_DIAG.getId());
        // 图文问诊-员工体检
        diagTypeEnums.add(DiagTypeEnum.IMAGE_TEXT_PHYSICAL_EXAMINATION.getId());
        // 图文问诊-家庭服务包
        diagTypeEnums.add(DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK.getId());
        //图文问诊-全职医生
        diagTypeEnums.add(DiagTypeEnum.IMAGE_TEXT_FULL_TIME.getId());
        // 家庭医 单聊
        diagTypeEnums.add(DiagTypeEnum.IMAGE_TEXT_FDOCTOR_SINGLE_SERVICE.getId());
        // 家庭医 群聊
        diagTypeEnums.add(DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId());
        //专家团队
        diagTypeEnums.add(DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId());
        return diagTypeEnums;
    }

    private List<Integer> getAllowDiagOrderSource(){
        List<Integer> orderSourceEnums = new ArrayList<>();
        orderSourceEnums.add(OrderSourceEnum.JINGDONG.getId());
        orderSourceEnums.add(OrderSourceEnum.HEALTH_CITY.getId());
        orderSourceEnums.add(OrderSourceEnum.HAODAIFU.getId());
        orderSourceEnums.add(OrderSourceEnum.WEIYI.getId());
        orderSourceEnums.add(OrderSourceEnum.POP_RX.getId());
        orderSourceEnums.add(OrderSourceEnum.DRUG_RX_DEPART.getId());
        orderSourceEnums.add(OrderSourceEnum.PRE_DIAGNOSE.getId());
        orderSourceEnums.add(OrderSourceEnum.SHOP_RX_DEPART.getId());
        orderSourceEnums.add(OrderSourceEnum.MAYI_DIAG.getId());
        return orderSourceEnums;
    }

    //获取不允许发送的问诊单场景值集合
    private List<String> getAllowDiagBusinessScenes(){
        List<String> allowScenes = new ArrayList<>();
        allowScenes.add("297");
        allowScenes.add("347");
        allowScenes.add("348");
        return allowScenes;
    }

    //获取允许发送的问诊单channel集合
    private List<String> getAllowDiagChannels(){
        List<String> allowChannels = new ArrayList<>();
        allowChannels.add(DiagChannelEnum.MC.getChannel().toString());
        allowChannels.add(DiagChannelEnum.MP.getChannel().toString());
        allowChannels.add(DiagChannelEnum.SQ.getChannel().toString());
        allowChannels.add(DiagChannelEnum.WX.getChannel().toString());
        allowChannels.add(DiagChannelEnum.JD_HEALTH_APP.getChannel().toString());
        return allowChannels;
    }

    //获取允许发送的问诊单tenantType集合
    private List<String> getAllowDiagTenantTypes(){
        List<String> allowTenantTypes = new ArrayList<>();
        allowTenantTypes.add(TenantTypeEnum.JD_JD.getCode());
        allowTenantTypes.add(TenantTypeEnum.JD_RMRB.getCode());
        return allowTenantTypes;
    }

    //获取允许发送的问诊单venderId集合
    private List<Long> getAllowDiagVenderIds(){
        List<Long> allowVenderIds = new ArrayList<>();
        allowVenderIds.add(VenderEmum.JD_NETHP.getVenderId());
        return allowVenderIds;
    }


}
