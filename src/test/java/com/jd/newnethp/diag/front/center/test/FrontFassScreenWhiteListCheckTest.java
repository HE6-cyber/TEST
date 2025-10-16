package com.jd.newnethp.diag.front.center.test;

import com.jd.fastjson.JSON;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.script.screen.ScreenPreActionAgreementVega;
import com.jd.newnethp.diag.front.center.script.screen.ScreenPreActionWhiteListVega;
import com.jd.newnethp.diag.front.center.script.screen.ScreenWhiteListCheckVega;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenPreActionConfig;
import com.jd.newnethp.diag.front.center.service.screenTool.impl.ScreenToolServiceImpl;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

/**
 * @author kuankuan
 * @date 2023/10/201:53 下午
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
public class FrontFassScreenWhiteListCheckTest {

    @InjectMocks
    private ScreenWhiteListCheckVega screenWhiteListCheckVega;

    @InjectMocks
    private ScreenPreActionAgreementVega screenPreActionAgreementVega;

    @InjectMocks
    private ScreenPreActionWhiteListVega screenPreActionWhiteListVega;

    private static final String json = "{\n" +
            "  \"parentId\": 30000,\n" +
            "  \"chatType\": 1,\n" +
            "  \"screenDesc\": \"皮肤有不适症状，请医生看看是怎么回事\",\n" +
            "  \"screenDepartmentId\": 7300035,\n" +
            "  \"extInfo\": {\n" +
            "    \"hideAvatar\": false,\n" +
            "    \"hasTime\": false\n" +
            "  },\n" +
            "  \"screenDetailsExt\": {\n" +
            "\n" +
            "    \"checkScreenFass\":{\n" +
            "      \"ScreenWhiteListCheckVega\":{\"sceneCode\":\"05000\"}\n" +
            "    },\n" +
            "    \"screenFinishFlow\": {\n" +
            "      \"GetScreenDescAndDepartVega\": \"\"\n" +
            "    },\n" +
            "    \"createGroupParam\": {\n" +
            "      \"addressBookType\": \"7\",\n" +
            "      \"groupAvatar\": \"https://m.360buyimg.com/babel/jfs/t1/173928/3/32983/8641/640ad3e6F15270c84/8c772031ba2e5928.png\",\n" +
            "      \"labelName\": \"智能健康助手\"\n" +
            "    },\n" +
            "    \"createGroupUserParam\": {\n" +
            "      \"nickName\": \"患者昵称\",\n" +
            "      \"avatar\": \"https://m.360buyimg.com/babel/jfs/t1/173928/3/32983/8641/640ad3e6F15270c84/8c772031ba2e5928.png\"\n" +
            "    },\n" +
            "    \"createGroupChatbotParam\": {\n" +
            "      \"nickName\": \"机器人昵称\",\n" +
            "      \"avatar\": \"https://m.360buyimg.com/babel/jfs/t1/173928/3/32983/8641/640ad3e6F15270c84/8c772031ba2e5928.png\"\n" +
            "    },\n" +
            "    \"screenInfoFass\": {\n" +
            "      \"ScreenDetailTitleVega\": \"\"\n" +
            "    },\n" +
            "    \"screenTitle\": {\n" +
            "      \"historyRecord\": true,\n" +
            "      \"introduceCardUrl\": \"https://jkimg10.360buyimg.com/pop/jfs/t1/184015/32/39977/60770/65264fedFe4d5f52c/333a532843b4d3e5.png\",\n" +
            "      \"introduceFloatCardUrl\": \"https://img11.360buyimg.com/imagetools/jfs/t1/176823/28/37532/297/64f986c9Ff2092da7/7fd02450a5f2f7dd.png\"\n" +
            "    },\n" +
            "    \"chatConfig\": {\n" +
            "      \"chatList\": [\n" +
            "        {\n" +
            "          \"text\": \"您好，我是AI智能皮肤检测助手\",\n" +
            "          \"msgType\": \"text\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"text\": \"使用检测服务，默认同意《服务协议》\",\n" +
            "          \"textList\": [\n" +
            "            {\n" +
            "              \"text\": \"使用检测服务，默认同意\"\n" +
            "            },\n" +
            "            {\n" +
            "              \"text\": \"《服务协议》\",\n" +
            "              \"linkUrl\": \"https://cont.healthjd.com/content/content/proxy/11642646?source=proxy\",\n" +
            "              \"clickType\": \"link\"\n" +
            "            }\n" +
            "          ],\n" +
            "          \"msgType\": \"text\",\n" +
            "          \"render\": \"sys\",\n" +
            "          \"msgBackSource\": \"ScreenChatJumpVega\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"text\": \"请您上传出现症状部位的照片，以便帮您分析皮肤问题\",\n" +
            "          \"msgType\": \"text\",\n" +
            "          \"actionType\": \"uploadImage\",\n" +
            "          \"backImage\": \"https://jkimg10.360buyimg.com/pop/jfs/t1/110613/14/44320/205705/64f99ee0F9136f132/d2fbdc603631c07e.png\",\n" +
            "          \"msgBackSource\": \"ScreenChatStatusVega\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"text\": \"请选择健康档案\",\n" +
            "          \"msgType\": \"text\",\n" +
            "          \"answerStyle\": \"${patientName}${age}${patientName}\",\n" +
            "          \"actionType\": \"selectPatient\",\n" +
            "          \"msgBackSource\": \"ScreenChatStatusVega\"\n" +
            "        },\n" +
            "        {\n" +
            "          \"msgBackSource\": \"ScreenAIChatVega\"\n" +
            "        }\n" +
            "      ]\n" +
            "    }\n" +
            "  },\n" +
            "  \"screenItemId\": 125,\n" +
            "  \"tenantType\": \"JD8888\",\n" +
            "  \"screenItemName\": \"导购\"\n" +
            "}";

    private String PRE_ACTION_CONFIG= "{\n" +
            "  check_queue:[\n" +
            "    {\n" +
            "        \"script\":\"ScreenPreActionWhiteListVega\",\n" +
            "        \"scriptInputMap\":{\n" +
            "            \"sceneCode\":\"05000\"\n" +
            "        },\n" +
            "        \"scriptOutputMap\":{\n" +
            "            \"NotPass\":{\n" +
            "                \"text\":\"非白名单用户\",\n" +
            "                \"show\": true\n" +
            "            },\n" +
            "        }\n" +
            "    },\n" +
            "    {\n" +
            "        \"script\":\"ScreenPreActionAgreementVega\",\n" +
            "         \"scriptInputMap\":{\n" +
            "            \"diagId\":12500001,\n" +
            "            \"operateType\":65\n" +
            "         },\n" +
            "         \"scriptOutputMap\":{\n" +
            "             \"NotPass\":{\n" +
            "                \"url\":\"\",\n" +
            "                \"diagId\":12500001,\n" +
            "                \"operateType\":65,\n" +
            "                \"show\":true\n" +
            "             },\n" +
            "         }\n" +
            "    }\n" +
            "  ]\n" +
            "}";

    @InjectMocks
    private ScreenToolServiceImpl screenToolService;

    @Mock
    private DuccUtil duccUtil;

    @Mock
    private FassExecuteService fassExecuteService;

    @Test
    public void testScreenWhiteList() {

        Map<String, Object> param = new HashMap<>();
        param.put("pin", "112121212");
        ScreenItemInfo dto = JsonUtil.parseObject(json, ScreenItemInfo.class);
        param.put("param", dto);
        final Binding binding = new Binding(param);
        final Map<String,Object> result = (Map<String, Object>) screenWhiteListCheckVega.run(binding);
        System.out.println(JSON.toJSONString(result));
        Assert.assertTrue((Boolean) result.get("result"));
    }

    @Test
    public void testPreAction(){
        Long itemId = 123L;
        when(duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_preAction_itemId_" + itemId, "")).thenReturn(PRE_ACTION_CONFIG);
        Map<String,Object> inWhiteList = new HashMap<>();
        inWhiteList.put("ScreenPreActionWhiteListVega","Pass");
        inWhiteList.put("ScreenPreActionAgreementVega","NotPass");
        when(fassExecuteService.executeFaasScriptList(Mockito.anyMap(),Mockito.anyList())).thenReturn(inWhiteList);
        Object o = screenToolService.executePreAction("111", 123L);
        System.out.println(o);
    }

    @Test
    public void testWhiteListPreAction(){
        Binding binding = new Binding();
        binding.setProperty("pin","11111");
        binding.setProperty("param",JSON.parseObject(PRE_ACTION_CONFIG, ScreenPreActionConfig.class));
        Object result = screenPreActionWhiteListVega.run(binding);
        System.out.println("result:"+result);
    }
    @Test
    public void testAgreementPreAction(){
        Binding binding = new Binding();
        binding.setProperty("pin","11111");
        binding.setProperty("param",JSON.parseObject(PRE_ACTION_CONFIG, ScreenPreActionConfig.class));
        Object result = screenPreActionAgreementVega.run(binding);
        System.out.println("result:"+result);
    }
}
