package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.mq.impl.ReceiveMqServiceImpl;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.ChatMessage;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * 测试咨询提醒医生离线消息文本截取
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class GetShowMsgContentTest {

    @InjectMocks
    private ReceiveMqServiceImpl receiveMqService;

    @Test
    public void getShowMsgContent() {
        String showMsgContent = receiveMqService.getShowMsgContent(getTestParam());
        System.out.println(showMsgContent);
    }

    private ChatMessage getTestParam() {
        // 文本
//        String s = "{\"aid\":\"TODO\",\"body\":{\"action\":{\"code\":\"001001\"},\"chatinfo\":{\"ageString\":\"35岁\",\"businessType\":4,\"canBeIdentifiedWhetherHaveOrder\":true,\"cardHintContent\":\"互联网医院将保证您的隐私安全，请放心与医生问诊。\",\"customJsonData\":\"{\\\"isDoc\\\":true,\\\"complaintCardDetails\\\":false,\\\"newPrivateDoc\\\":false,\\\"cardHospitalIcon\\\":\\\"https://jkimg10.360buyimg.com/imagetools/jfs/t1/141702/15/19526/3078/5fe1b3baE169478c4/5f8fa5754f42b720.png\\\",\\\"diagTypeDescFlag\\\":false,\\\"diagCardInfo\\\":[{\\\"text\\\":\\\"枸橼酸西地那非片25mg*24片X1\\\",\\\"title\\\":\\\"药品需求\\\"},{\\\"text\\\":\\\"勃起功能障碍;我确认线下已确诊此疾病并使用过该药，且无过敏史、无相关禁忌症和不良反应。\\\",\\\"title\\\":\\\"病情描述\\\"}]}\",\"diagId\":\"80500973552425\",\"diagStu\":2,\"diagType\":10004,\"diagTypeDesc\":\"复诊续方\",\"diseasePic\":\"\",\"doctorPin\":\"jd_xYSOdzpwyUew\",\"messageSign\":\"startDiagReplyDD\",\"msgLabelExt\":{\"18\":2},\"orderId\":\"277789904486\",\"patientId\":12751166888261,\"patientName\":\"任雨雷\",\"patientSex\":1,\"sendFrom\":\"server\",\"serviceType\":1,\"showPins\":[\"jd_IDqOTzBPZtNi\"],\"sid\":\"dyf2-c0525944e52436d203e9300eef6131c1\",\"tenantType\":\"JD8888\",\"treatmentMessage\":\"\",\"venderId\":8888,\"visiblePins\":[\"jd_IDqOTzBPZtNi\"]},\"content\":\"服务已开始，请您详细描述问题，以便医生为您提供更优质的服务\",\"render\":\"sys\",\"type\":\"text\"},\"from\":{\"app\":\"jd.doctor\",\"clientType\":\"gw\",\"pin\":\"jd_xYSOdzpwyUew\"},\"id\":\"bc42611189a34940aefa64ae9e485238\",\"mid\":300806979,\"timestamp\":1689312577298,\"to\":{\"app\":\"jd.dyf\",\"pin\":\"jd_IDqOTzBPZtNi\"},\"type\":\"chat_message\",\"ver\":\"4.3\"}";
        // 图片
//        String s = "{\"aid\":\"TODO\",\"body\":{\"action\":{\"code\":\"001001\"},\"chatinfo\":{\"ageString\":\"35岁\",\"businessType\":4,\"canBeIdentifiedWhetherHaveOrder\":true,\"cardHintContent\":\"互联网医院将保证您的隐私安全，请放心与医生问诊。\",\"customJsonData\":\"{\\\"isDoc\\\":true,\\\"complaintCardDetails\\\":false,\\\"newPrivateDoc\\\":false,\\\"cardHospitalIcon\\\":\\\"https://jkimg10.360buyimg.com/imagetools/jfs/t1/141702/15/19526/3078/5fe1b3baE169478c4/5f8fa5754f42b720.png\\\",\\\"diagTypeDescFlag\\\":false,\\\"diagCardInfo\\\":[{\\\"text\\\":\\\"枸橼酸西地那非片25mg*24片X1\\\",\\\"title\\\":\\\"药品需求\\\"},{\\\"text\\\":\\\"勃起功能障碍;我确认线下已确诊此疾病并使用过该药，且无过敏史、无相关禁忌症和不良反应。\\\",\\\"title\\\":\\\"病情描述\\\"}]}\",\"diagId\":\"80500973552425\",\"diagStu\":2,\"diagType\":10004,\"diagTypeDesc\":\"复诊续方\",\"diseasePic\":\"\",\"doctorPin\":\"jd_xYSOdzpwyUew\",\"messageSign\":\"startDiagReplyDD\",\"msgLabelExt\":{\"18\":2},\"orderId\":\"277789904486\",\"patientId\":12751166888261,\"patientName\":\"任雨雷\",\"patientSex\":1,\"sendFrom\":\"server\",\"serviceType\":1,\"showPins\":[\"jd_IDqOTzBPZtNi\"],\"sid\":\"dyf2-c0525944e52436d203e9300eef6131c1\",\"tenantType\":\"JD8888\",\"treatmentMessage\":\"\",\"venderId\":8888,\"visiblePins\":[\"jd_IDqOTzBPZtNi\"]},\"content\":\"服务已开始，请您详细描述问题，以便医生为您提供更优质的服务\",\"render\":\"sys\",\"type\":\"image\"},\"from\":{\"app\":\"jd.doctor\",\"clientType\":\"gw\",\"pin\":\"jd_xYSOdzpwyUew\"},\"id\":\"bc42611189a34940aefa64ae9e485238\",\"mid\":300806979,\"timestamp\":1689312577298,\"to\":{\"app\":\"jd.dyf\",\"pin\":\"jd_IDqOTzBPZtNi\"},\"type\":\"chat_message\",\"ver\":\"4.3\"}";
        // 卡片
        String s = "{\"aid\":\"TODO\",\"body\":{\"action\":{\"code\":\"001001\"},\"chatinfo\":{\"ageString\":\"35岁\",\"businessType\":4,\"canBeIdentifiedWhetherHaveOrder\":true,\"cardHintContent\":\"互联网医院将保证您的隐私安全，请放心与医生问诊。\",\"customJsonData\":\"{\\\"isDoc\\\":true,\\\"complaintCardDetails\\\":false,\\\"newPrivateDoc\\\":false,\\\"cardHospitalIcon\\\":\\\"https://jkimg10.360buyimg.com/imagetools/jfs/t1/141702/15/19526/3078/5fe1b3baE169478c4/5f8fa5754f42b720.png\\\",\\\"diagTypeDescFlag\\\":false,\\\"diagCardInfo\\\":[{\\\"text\\\":\\\"枸橼酸西地那非片25mg*24片X1\\\",\\\"title\\\":\\\"药品需求\\\"},{\\\"text\\\":\\\"勃起功能障碍;我确认线下已确诊此疾病并使用过该药，且无过敏史、无相关禁忌症和不良反应。\\\",\\\"title\\\":\\\"病情描述\\\"}]}\",\"diagId\":\"80500973552425\",\"diagStu\":2,\"diagType\":10004,\"diagTypeDesc\":\"复诊续方\",\"diseasePic\":\"\",\"doctorPin\":\"jd_xYSOdzpwyUew\",\"messageSign\":\"startDiagReplyDD\",\"msgLabelExt\":{\"18\":2},\"orderId\":\"277789904486\",\"patientId\":12751166888261,\"patientName\":\"任雨雷\",\"patientSex\":1,\"sendFrom\":\"server\",\"serviceType\":1,\"showPins\":[\"jd_IDqOTzBPZtNi\"],\"sid\":\"dyf2-c0525944e52436d203e9300eef6131c1\",\"tenantType\":\"JD8888\",\"treatmentMessage\":\"\",\"venderId\":8888,\"visiblePins\":[\"jd_IDqOTzBPZtNi\"]},\"content\":\"服务已开始，请您详细描述问题，以便医生为您提供更优质的服务\",\"render\":\"sys\",\"type\":\"template2\"},\"from\":{\"app\":\"jd.doctor\",\"clientType\":\"gw\",\"pin\":\"jd_xYSOdzpwyUew\"},\"id\":\"bc42611189a34940aefa64ae9e485238\",\"mid\":300806979,\"timestamp\":1689312577298,\"to\":{\"app\":\"jd.dyf\",\"pin\":\"jd_IDqOTzBPZtNi\"},\"type\":\"chat_message\",\"ver\":\"4.3\"}";
        return JsonUtil.parseObject(s, new TypeReference<ChatMessage>(){});
    }

}