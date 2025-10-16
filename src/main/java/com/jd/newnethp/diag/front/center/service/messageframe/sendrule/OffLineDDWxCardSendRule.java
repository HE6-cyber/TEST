package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.alibaba.fastjson.JSONObject;
import com.jd.hub.export.dto.WechatTemplateSubscribeDTO;
import com.jd.hub.export.param.SearchTemplateSubParam;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.OrderSourceEnum;
import com.jd.newnethp.diag.front.center.common.enums.WechatForNoticeEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.util.VenderEmum;
import com.jd.newnethp.diag.front.center.service.patient.ant.WxServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessSceneEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.DiagChannelEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * OffLineDDWxCardSendRule
 *
 * @author niutieliang
 * @date 2022-07-06 21:07
 */
@Component("offLineDDWxCardSendRule")
public class OffLineDDWxCardSendRule extends AbstractSendMsgRule {

    private final Logger logger = LoggerFactory.getLogger(getClass());
    /**
     * 微信公众号订阅提醒卡片免打扰缓存key前缀
     */
    private final static String WECHAT_CARD_DISTURB_CACHE_KEY = "wechat_card_disturb_cache_key_";
    /**
     * 微信公众号订阅提醒卡片免打扰时长
     */
    private final static Long WECHAT_CARD_DISTURB_CACHE_TIME_HOUR = 4L;

    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Autowired
    private WxServiceRpc wxServiceRpc;
    @Autowired
    private JimRedisService jimRedisService;

    @Override
    protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        if (sendMessageData == null || sendMessageData.getParam() == null) {
            logger.info("OffLineDDWxCardSendRule#executing -> param is illegal sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            return false;
        }
        ChatMessage chatMessage = (ChatMessage) sendMessageData.getParam().get("chatMessage");
        if (!checkChatMessage(chatMessage)) {
            logger.info("OffLineDDWxCardSendRule#executing -> ChatMessage信息校验不通过，不发送此规则");
            return false;
        }
        DiagInfoDTO diagInfoDTO = null;
        //获取问诊单ID
        Object diagId = sendMessageData.getParam().get("diagId");
        if (diagId != null) {
            //获取问诊单信息
            diagInfoDTO = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(Long.valueOf((String) diagId), null);
            //校验
            if (diagInfoDTO == null) {
                logger.info("OffLineDDWxCardSendRule#executing -> 上下文中不存在问诊单信息，OffLineDongDongMessageSendRule校验不通过，不发送此规则");
                return false;
            }
            logger.info("OffLineDDWxCardSendRule-->executing,diagInfoDTO,type:{},source:{},channel:{},venderId:{},tenantType:{}",
                    diagInfoDTO.getDiagType(), diagInfoDTO.getSubsystemDiagSource(), diagInfoDTO.getChannel(), diagInfoDTO.getVenderId(), diagInfoDTO.getTenantType());
            //校验问诊单类型
            boolean diagTypeCheckPass = diagTypeCheckPass(diagInfoDTO);
            //校验问诊单来源
            boolean orderSourceCheckPass = orderSourceCheckPass(diagInfoDTO);
            //校验venderId类型
            boolean venderIdCheckPass = venderIdCheckPass(diagInfoDTO);
            //校验诊断通道
            boolean channelCheckPass = channelCheckPass(diagInfoDTO);
            //校验TenantType
            boolean tenantCheckPass = tenantCheckPass(diagInfoDTO);
            //校验
            boolean allow = diagTypeCheckPass && orderSourceCheckPass && venderIdCheckPass && channelCheckPass && tenantCheckPass;
            if (!allow) {
                logger.info("OffLineDDWxCardSendRule-->executing,问诊单类型或来源被配置不发送此类型消息或未配置发送此类型消息");
                return false;
            }
        }
        if (diagId != null && DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(diagInfoDTO.getDiagType()) && whetherHuBeiOrder(diagInfoDTO)) {
            return false;
        }
        String sid = chatMessage.getBody().getChatinfo().getSid();
        if (StringUtil.hasBlank(sid)) {
            return false;
        }
        return !isSubs(chatMessage, sendMsgConfig) && !isDisturb(chatMessage, sendMsgConfig);
    }

    /**
     * 是否订阅了公众号的模板消息
     */
    public boolean isSubs(ChatMessage chatMessage, SendMsgConfig sendMsgConfig) {
        boolean result = false;
        try {
            SearchTemplateSubParam subParam = new SearchTemplateSubParam();
            subParam.setUserPin(chatMessage.getTo().getPin());
            String appId = (String) sendMsgConfig.getMsgDynamicConfig().get("appId");
            String templateId = "";
            if (StringUtil.equals(appId, WechatForNoticeEnum.JD_HEALTH.getAppId())) {
                // 京东健康互联网医院
                templateId = WechatForNoticeEnum.JD_HEALTH.getDoctorNoticeTemplateId();
            } else if (StringUtil.equals(appId, WechatForNoticeEnum.JD_AFTER_DIAG.getAppId())) {
                // 京东健康诊后服务
                templateId = WechatForNoticeEnum.JD_AFTER_DIAG.getDoctorNoticeTemplateId();
            } else {
                appId = WechatForNoticeEnum.JD_HEALTH.getAppId();
                templateId = WechatForNoticeEnum.JD_HEALTH.getDoctorNoticeTemplateId();
            }
            subParam.setAppId(appId);
            subParam.setTemplateId(templateId);
            List<WechatTemplateSubscribeDTO> wechatTemplateSubscribeDTOS = wxServiceRpc.findWechatTemplateSub(subParam);
            logger.info("OffLineDDWxCardSendRule-->isSubs, 返回的订阅列表：wechatTemplateSubscribeDTOS={}", JSONObject.toJSONString(wechatTemplateSubscribeDTOS));
            // 由于微信服务返回时没有过滤逻辑删除的数据，加了这段过滤
            if (CollectionUtil.isNotEmpty(wechatTemplateSubscribeDTOS)) {
                for (WechatTemplateSubscribeDTO wechatTemplateSubscribeDTO : wechatTemplateSubscribeDTOS) {
                    if (Objects.equals(1, wechatTemplateSubscribeDTO.getStatus())) {
                        result = true;
                        break;
                    }
                }
            }
        } catch (Exception de) {
            logger.error("OffLineDDWxCardSendRule#initData -> has error", de);
        }
        return result;
    }

    /**
     * 是否触发用户打扰
     * 该消息以userPin为维度4小时
     */
    public boolean isDisturb(ChatMessage chatMessage, SendMsgConfig sendMsgConfig) {
        String appId = (String) sendMsgConfig.getMsgDynamicConfig().get("appId");
        String templateId = "";
        if (StringUtil.equals(appId, WechatForNoticeEnum.JD_HEALTH.getAppId())) {
            templateId = WechatForNoticeEnum.JD_HEALTH.getDoctorNoticeTemplateId();
        } else if (StringUtil.equals(appId, WechatForNoticeEnum.JD_AFTER_DIAG.getAppId())) {
            templateId = WechatForNoticeEnum.JD_AFTER_DIAG.getDoctorNoticeTemplateId();
        } else {
            appId = WechatForNoticeEnum.JD_HEALTH.getAppId();
            templateId = WechatForNoticeEnum.JD_HEALTH.getDoctorNoticeTemplateId();
        }
        String pin = chatMessage.getTo().getPin();
        String cacheKey = WECHAT_CARD_DISTURB_CACHE_KEY + appId + templateId + pin;
        if (jimRedisService.exsits(cacheKey)) {
            return true;
        } else {
            jimRedisService.setEx(cacheKey, "1", WECHAT_CARD_DISTURB_CACHE_TIME_HOUR, TimeUnit.HOURS);
            return false;
        }
    }

    /**
     * chatMessage校验
     *
     * @param chatMessage
     * @return
     */
    private boolean checkChatMessage(ChatMessage chatMessage) {
        if(chatMessage == null ||
                chatMessage.getBody() == null ||
                chatMessage.getFrom() == null ||
                chatMessage.getTo() == null ||
                chatMessage.getBody().getChatinfo() == null ||
                (chatMessage.getBody().getChatinfo().getSid() == null && chatMessage.getGid() == null)
                || !isDoctor2PatientNew(chatMessage)
        ) {
            return false;
        }
        return true;
    }

    /**
     * chatMessage校验
     *
     * @param chatMessage
     * @return
     */
    private boolean isDoctor2PatientNew(ChatMessage chatMessage) {
        if(isFromServerNew(chatMessage) || !isAllowedPersonMsgType(chatMessage)) {
            return false;
        }
        boolean doctor2Patient = false;
        try {
            if(messageDoctor2Patient(chatMessage.getFrom().getApp(), chatMessage.getTo().getApp())) {
                doctor2Patient = true;
            }
        } catch (Exception e) {
        }
        return doctor2Patient;
    }

    private boolean isFromServerNew(ChatMessage chatMessage){
        if ("server".equals(chatMessage.getBody().getChatinfo().getSendFrom())&&!Integer.valueOf(1).equals(chatMessage.getBody().getChatinfo().getMsgLabel())) {
            return true;
        }
        return false;
    }

    public static boolean isAllowedPersonMsgType(ChatMessage chatMessage) {
        return "text".equals(chatMessage.getBody().getType()) ||
                "image".equals(chatMessage.getBody().getType()) ||
                "template2".equals(chatMessage.getBody().getType()) ||
                "voice".equals(chatMessage.getBody().getType());
    }

    public static boolean messageDoctor2Patient(String fromApp, String toApp) {
        if (StringUtil.hasBlank(fromApp, toApp)) {
            return false;
        }
        if ("jd.dyf".equals(toApp) && "jd.doctor".equals(fromApp)){
            return true;
        }
        return false;
    }

    /**
     * 判断是否是湖北
     *
     * @param diagInfoDTO
     * @return
     */
    private boolean whetherHuBeiOrder(DiagInfoDTO diagInfoDTO) {

        if (diagInfoDTO == null || StringUtil.isEmpty(diagInfoDTO.getInnerBusinessData())) {
            return false;
        }
        InnerBusinessData innerBusinessData = null;
        try {
            innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
        } catch (Exception e) {
        }
        if (innerBusinessData != null && BusinessSceneEnum.GROUP_HUBEI.getType().equals(innerBusinessData.getBusinessScene())) {
            return true;
        }
        return false;
    }

    /**
     * 校验TenantType
     *
     * @param diagInfoDTO
     * @return
     */
    private boolean tenantCheckPass(DiagInfoDTO diagInfoDTO) {
        List<String> tenantTypeRelationList = new ArrayList<>();
        tenantTypeRelationList.add("JD8888");// 京东自营
        tenantTypeRelationList.add("POP10316342");// 安定
        tenantTypeRelationList.add("POP10340148");// 广医脑科
        for (String tenantTypeRelation : tenantTypeRelationList) {
            if (tenantTypeRelation.equals(diagInfoDTO.getTenantType())) {
                return true;
            }
        }
        logger.info("OffLineDDWxCardSendRule#executing -> TenantType不存在，OffLineDongDongMessageSendRule校验不通过，不发送此规则");
        return false;
    }

    /**
     * 校验诊断通道
     *
     * @param diagInfoDTO
     * @return
     */
    private boolean channelCheckPass(DiagInfoDTO diagInfoDTO) {
        List<DiagChannelEnum> diagChannelEnumList = new ArrayList<>();
        diagChannelEnumList.add(DiagChannelEnum.MC);// M端
        diagChannelEnumList.add(DiagChannelEnum.MP);// 手机端
        diagChannelEnumList.add(DiagChannelEnum.SQ);// 手Q
        diagChannelEnumList.add(DiagChannelEnum.WX);// 微信
        diagChannelEnumList.add(DiagChannelEnum.LRJ);// 智能一体机
        diagChannelEnumList.add(DiagChannelEnum.PC);// PC端
        diagChannelEnumList.add(DiagChannelEnum.HETHP_SCX);// 京东互联网医院小程序
        diagChannelEnumList.add(DiagChannelEnum.WHALE_SMART_SOUNDBOX);// 小鲸鱼智能音箱
        for (DiagChannelEnum diagChannelEnum : diagChannelEnumList) {
            if (diagChannelEnum.getChannel().equals(diagInfoDTO.getChannel())) {
                return true;
            }
        }
        logger.info("OffLineDDWxCardSendRule#executing -> Channel类型不存在，OffLineDongDongMessageSendRule校验不通过，不发送此规则");
        return false;
    }

    /**
     * 校验venderId类型
     *
     * @param diagInfoDTO
     * @return
     */
    private boolean venderIdCheckPass(DiagInfoDTO diagInfoDTO) {
        if (VenderEmum.JD_NETHP.getVenderId().equals(diagInfoDTO.getVenderId())){
            return true;
        }
        logger.info("OffLineDDWxCardSendRule#executing -> venderId类型不存在，OffLineDongDongMessageSendRule校验不通过，不发送此规则");
        return false;
    }

    /**
     * 校验问诊单来源
     *
     * @param diagInfoDTO
     * @return
     */
    private boolean orderSourceCheckPass(DiagInfoDTO diagInfoDTO) {
        List<OrderSourceEnum> orderSourceEnumList = new ArrayList<>();
        orderSourceEnumList.add(OrderSourceEnum.JINGDONG);// 京东
        orderSourceEnumList.add(OrderSourceEnum.HEALTH_CITY);// 健康城市
        orderSourceEnumList.add(OrderSourceEnum.HAODAIFU);// 好大夫
        orderSourceEnumList.add(OrderSourceEnum.WEIYI);// 微医
        orderSourceEnumList.add(OrderSourceEnum.POP_RX);// pop购药开方
        orderSourceEnumList.add(OrderSourceEnum.DRUG_RX_DEPART); // 购药开方订单-分科室
        orderSourceEnumList.add(OrderSourceEnum.PRE_DIAGNOSE);// 急速问诊-预问诊
        orderSourceEnumList.add(OrderSourceEnum.SHOP_RX_DEPART);// 购药店送订单分科室
        orderSourceEnumList.add(OrderSourceEnum.HUBEI_PSYCHOLOGICAL);// 湖北心理疏导
        orderSourceEnumList.add(OrderSourceEnum.AFTER_DIAG);//诊后管理新类型
        for (OrderSourceEnum orderSourceEnum : orderSourceEnumList) {
            if (orderSourceEnum.getId().equals(diagInfoDTO.getSubsystemDiagSource())) {
                return true;
            }
        }
        logger.info("OffLineDDWxCardSendRule#executing -> 问诊单来源不存在，OffLineDongDongMessageSendRule校验不通过，不发送此规则");
        return false;
    }

    /**
     * 校验问诊单类型
     *
     * @param diagInfoDTO
     * @return
     */
    private boolean diagTypeCheckPass(DiagInfoDTO diagInfoDTO) {
        List<DiagTypeEnum> diagTypeEnumList = new ArrayList<>();
        diagTypeEnumList.add(DiagTypeEnum.IMAGE_TEXT_COMMON);// 图文问诊-普通问诊
        diagTypeEnumList.add(DiagTypeEnum.AFTER_IMAGE_TEXT);// 图文问诊-诊后管理
        diagTypeEnumList.add(DiagTypeEnum.IMAGE_TEXT_YUN_DTP);// 图文问诊-云DTP
        diagTypeEnumList.add(DiagTypeEnum.IMAGE_TEXT_FAST_DIAG);// 图文问诊-快速提问
        diagTypeEnumList.add(DiagTypeEnum.IMAGE_TEXT_MEDICINE_RX_DIAG);// 图文问诊-购药开方
        diagTypeEnumList.add(DiagTypeEnum.IMAGE_TEXT_SHOP_RX_DIAG); // "图文问诊-购药店送
        diagTypeEnumList.add(DiagTypeEnum.IMAGE_TEXT_PHYSICAL_EXAMINATION);// 图文问诊-员工体检
        diagTypeEnumList.add(DiagTypeEnum.IMAGE_TEXT_FAMILY_SERVICE_PACK);// 图文问诊-家庭服务包
        diagTypeEnumList.add(DiagTypeEnum.PHONE);// 电话问诊
        diagTypeEnumList.add(DiagTypeEnum.IMAGE_TEXT_FULL_TIME);//图文问诊-全职医生
        diagTypeEnumList.add(DiagTypeEnum.IMAGE_TEXT_HEALTH_INQUIRY);// 健康咨询
        diagTypeEnumList.add(DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM);//专家团队群聊单
        for (DiagTypeEnum diagTypeEnum : diagTypeEnumList) {
            if (diagTypeEnum.getId().equals(diagInfoDTO.getDiagType())) {
                return true;
            }
        }
        logger.info("OffLineDDWxCardSendRule#executing -> 问诊单类型不存在，OffLineDongDongMessageSendRule校验不通过，不发送此规则");
        return false;
    }

}