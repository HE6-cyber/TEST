package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.TypeReference;
import com.jd.hub.export.dto.WechatTemplateSubscribeDTO;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.sendrule.OffLineDDWxCardSendRule;
import com.jd.newnethp.diag.front.center.service.patient.ant.WxServiceRpc;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageUser;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 测试咨询提醒医生离线消息文本截取
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class OffLineDDWxCardSendRuleTest {

    @InjectMocks
    private OffLineDDWxCardSendRule offLineDDWxCardSendRule;

    @Mock
    private WxServiceRpc wxServiceRpc;
    @Mock
    private JimRedisService jimRedisService;

    @Test
    public void isSubs() {
        PowerMockito.when(wxServiceRpc.findWechatTemplateSub(Mockito.any())).thenReturn(this.findWechatTemplateSub());
        ChatMessage chatMessage = new ChatMessage();
        ChatMessageUser chatMessageUser = new ChatMessageUser();
        chatMessageUser.setPin("随便啦");
        chatMessage.setTo(chatMessageUser);
        SendMsgConfig sendMsgConfig = new SendMsgConfig();
        Map<String, Object> msgDynamicConfig = new HashMap<>();
        msgDynamicConfig.put("appId", "随便啦");
        sendMsgConfig.setMsgDynamicConfig(msgDynamicConfig);
        boolean result = offLineDDWxCardSendRule.isSubs(chatMessage, sendMsgConfig);
        System.out.println(result);
    }

    private List<WechatTemplateSubscribeDTO> findWechatTemplateSub() {
        String s = "[\n" +
                "\t\t{\n" +
                "\t\t\t\"openId\":\"o5ppI1IgBsTyvzFChozzNaQC3-HE\",\n" +
                "\t\t\t\"created\":\"2023-07-14 11:00:13\",\n" +
                "\t\t\t\"appId\":\"wx405077c71110dad9\",\n" +
                "\t\t\t\"modified\":\"2023-07-14 11:00:13\",\n" +
                "\t\t\t\"popupScene\":1,\n" +
                "\t\t\t\"templateId\":\"B0eVXi6d24Lc4jbFsf0di4Sp-sbmg77EAzcD68lPvG8\",\n" +
                "\t\t\t\"class\":\"com.jd.newnethp.diag.front.center.export.patient.gw.dto.wx.WechatTemplateDTO\",\n" +
                "\t\t\t\"status\":0\n" +
                "\t\t}\n" +
                "\t]";
        return JsonUtil.parseObject(s, new TypeReference<List<WechatTemplateSubscribeDTO>>(){});
    }

    @Test
    public void isDisturb() {
        PowerMockito.when(jimRedisService.exsits(Mockito.anyString())).thenReturn(false);
        PowerMockito.when(jimRedisService.setEx(Mockito.anyString(), Mockito.anyString(), Mockito.anyLong(), Mockito.any())).thenReturn(true);
        ChatMessage chatMessage = new ChatMessage();
        ChatMessageUser chatMessageUser = new ChatMessageUser();
        chatMessageUser.setPin("随便啦");
        chatMessage.setTo(chatMessageUser);
        SendMsgConfig sendMsgConfig = new SendMsgConfig();
        Map<String, Object> msgDynamicConfig = new HashMap<>();
        msgDynamicConfig.put("appId", "wx405077c71110dad9");
//        msgDynamicConfig.put("appId", "wx13ea7f0bc6505ca1");
        sendMsgConfig.setMsgDynamicConfig(msgDynamicConfig);
        boolean result = offLineDDWxCardSendRule.isDisturb(chatMessage, sendMsgConfig);
        System.out.println(result);
    }

}