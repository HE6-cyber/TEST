package com.jd.newnethp.diag.front.center.service.messageframe.frame;

import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * @author songyuntong1
 * @date 2022-09-23 14:04
 */
public class InitKeyTest {

    @Test
    public void testInitKey(){
        MessageConfig config = getConfig();
        System.out.println(JsonUtil.toJSONString(getAllInitKey(config)));
    }

    @Test
    public void testBean(){
        Map<String, MessageDataInit> beansOfType = SpringContextHolder.getBeansOfType(MessageDataInit.class);
        System.out.println(JsonUtil.toJSONString(beansOfType));
    }




    private Set<String> getAllInitKey(MessageConfig messageConfig) {
        Set<String> strings = new HashSet<>();
        String[] subStr = StringUtils.substringsBetween(JsonUtil.toJSONString(messageConfig), "${", "}");
        if(subStr == null || subStr.length == 0){
            System.out.println("MessageConfigManager - getAllInitKey - subStr is empty");
            return strings;
        }

        for(int m =0;m<subStr.length;m++){
            String subString = subStr[m];
            if(subString.contains(".")){
                int i = subString.indexOf(".");
                String strPrefix = subString.substring(0, i);
                if(strPrefix.endsWith("]")){
                    strings.add(strPrefix.substring(0,strPrefix.length()-2));
                }else{
                    strings.add(strPrefix);
                }
            }else{
                if(subString.endsWith("]")){
                    strings.add(subString.substring(0,subString.length()-2));
                }else{
                    strings.add(subString);
                }
            }
        }
        return strings;
    }

    private MessageConfig getConfig(){
        String config = "  {\n" +
                "    \"businessId\": \"front_msg_pay_finish_sms_V2\",\n" +
                "    \"checkFunction\": \"\",\n" +
                "    \"delay\": {\n" +
                "      \"delayTime\": -1,\n" +
                "      \"delayTimeRule\": \"\"\n" +
                "    },\n" +
                "    \"event\": \"diag\",\n" +
                "    \"eventType\": \"DIAG_CREATE\",\n" +
                "    \"sendMsgConfig\": [\n" +
                "      {\n" +
                "        \"sendRule\": \"defaultDongDongMessageSendRule\",\n" +
                "        \"sendRuleEl\": \"!compareString('${afterDiagRelation}','')\",\n" +
                "        \"msgIdRule\": \"\",\n" +
                "        \"msgId\": \"${diagInfo.platformDiagId}--payfinishedtouser\",\n" +
                "        \"msgType\": \"3\",\n" +
                "        \"messageSign\": \"payfinishedtouser\",\n" +
                "        \"msgDynamicConfig\": {\n" +
                "          \"sendLevel\": \"2\",\n" +
                "          \"sendMsgRuleDuccKey\": \"send_rule_pay_finish_sms_msg\",\n" +
                "          \"data\": [\n" +
                "            \"#colon_operation{'${diagInfo.diagType}'=='10003'?'京东':'${diagInfo.doctorName}'}\",\n" +
                "            \"#colon_operation{'${diagInfo.diagType}'=='30000'?'${diagInfo.appointmentTime}的电话':'图文'}\",\n" +
                "            \"3.cn/103qS-lzn\",\n" +
                "            \"#colon_operation{'${afterDiagRelation}'=='true'?'京东健康诊后服务':'JDH京东健康'}\"\n" +
                "          ],\n" +
                "          \"syncSend\": \"1\",\n" +
                "          \"type\": \"2\",\n" +
                "          \"templateId\": \"12241\",\n" +
                "          \"phoneNo\": \"#colon_operation{'${diagInfo.diagType}'=='30000'?'${diagInfo.appointmentPhone}':'${diagInfo.userPhone}'}\"\n" +
                "        }\n" +
                "      }\n" +
                "    ]\n" +
                "  }";
        return JsonUtil.parseObject(config,MessageConfig.class);
    }

}


