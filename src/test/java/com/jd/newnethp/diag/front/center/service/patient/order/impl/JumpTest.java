package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.FrontParseParamterUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
public class JumpTest {
    @Mock
    private DuccUtil duccUtil;

    @Mock
    private NethpDiagInfo nethpDiagInfo;

    @InjectMocks
    private JumpLinkReplacementServiceImpl jumpLinkReplacementServiceImpl;

    @InjectMocks
    private DiagButtonDTO diagButtonDTO;

    @InjectMocks
    private MainOrderDetailServiceImpl mainOrderDetailServiceImpl;

    @InjectMocks
    private DiagDetailDTO diagDetailDTO;

    @InjectMocks
    private MainOrderDetailDTO /**/result;

    @Mock
    private DiagDetailExportRpc diagDetailExportRpc;

    @InjectMocks
    private FrontParseParamterUtil frontParseParamterUtil;


    @Mock
    private JumpLinkReplacementServiceImpl jumpLinkReplacementService;

    @Test
    public void testReplace() throws ParseException {
        PowerMockito.when(duccUtil.getStringConfig(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(this.getStringConfig());
        diagDetailDTO = this.getNethpDiagInfoByDiagId();
        nethpDiagInfo = new NethpDiagInfo();
        result = new MainOrderDetailDTO();
        BeanUtil.copyProperties(diagDetailDTO.getDiagInfoDTO(), nethpDiagInfo);
        //mainOrderDetailServiceImpl.convertDiagButton(result, nethpDiagInfo);
        String sceneValue = "JD8888____";
        int[] arr = new int[]{390, 391, 392, 393, 394, 395, 396};
        if (nethpDiagInfo.getServiceType() == 4) {
            //查看随访服务详情
            String url = "__23__${serviceType}";
            sceneValue = FrontParseParamterUtil.findParamAndReplace(url, JsonUtil.toJSONString(result));
        }
        String jsonString = this.replaceT();
        String stringConfig = this.getStringConfig();
        if (!StringUtil.isBlank(stringConfig)) {
            JSONObject sceneValueObject = JSONObject.parseObject(stringConfig);
            if (sceneValueObject != null) {
                JSONObject ValueObject = sceneValueObject.getJSONObject("JD8888__23__4");
                String button = ValueObject.getString("button");
                String url = ValueObject.getString("url");
                String ruleName = ValueObject.getString("ruleName");
                String drumpurl = FrontParseParamterUtil.findParamAndReplace(url, jsonString);
                diagButtonDTO.setUrl(drumpurl);
                diagButtonDTO .setButtonString(button);
                result.setDiagButtonDTO(diagButtonDTO);
                System.out.println(result.getDiagbuttonDTO().getButtonString());
                System.out.println(result.getDiagbuttonDTO().getUrl());
            }
        }
        System.out.println(autoJson());

    }
    public JSONObject DUCCSet() {
        String jsont = "{\n";
        int[] arr = new int[]{2,11,61,83};//diagnoseStatus arr[j]
        Long receptionDoctorId = 12345L;
        String key = "\"${tenantType}____\"";
        for(int i = 3; i< 10;i++){//bussinessType
            //keyform="\"${tenantType}_${diagType}_${businessScene}_${showType}_${serviceType}_${bussinessType}\"";
            String bussinessType = Integer.toString(i);;
            key = "JD8888_____"+bussinessType+"_";
            jsont += jsonText(key)+",\n";
        }
        for(int i = 0;i<4;i++){//diagnoseStatus
            if(arr[i]==83){
                String diagnoseStatus = Integer.toString(arr[i]);
                key = "JD8888______"+diagnoseStatus;
                jsont += jsonText(key);
            }else {
            String diagnoseStatus = Integer.toString(arr[i]);
            key = "JD8888______"+diagnoseStatus;
            jsont += jsonText(key)+",\n";
            //keyform="\"${tenantType}_${diagType}_${businessScene}_${showType}_${serviceType}_${bussinessType}_${diagnoseStatus}\"";
            }
        }
        jsont += "\n}";
        JSONObject configJson = JSONObject.parseObject(jsont);
        return configJson;
    }

    private String jsonText(String key){
        String button="\"查看随访服务详情\"";
        String url = "\"https://im.healthjd.com/im/?diagId=${orderId}\"";
        String ruleName = "\"sondrumpparent\"";
        String a = "  \""+key+"\": {\n" +
                "    \"button\": "+button+",\n" +
                "    \"url\": "+url +",\n" +
                "    \"ruleName\": "+ruleName+"\n" +
                "  }" ;
        //JSONObject configJson = JSONObject.parseObject(a);
        return a;
    }


    @Test
    public void test() throws ParseException {
        PowerMockito.when(duccUtil.getStringConfig(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(this.getStringConfig());
        diagDetailDTO = this.getNethpDiagInfoByDiagId();
        nethpDiagInfo = new NethpDiagInfo();
        result = new MainOrderDetailDTO();
        BeanUtil.copyProperties(diagDetailDTO.getDiagInfoDTO(), nethpDiagInfo);
        BeanUtil.copyProperties(nethpDiagInfo, result);
        //mainOrderDetailServiceImpl.convertDiagButton(result, nethpDiagInfo);
        String sceneValue = "JD8888____";
        int[] arr = new int[]{390, 391, 392, 393, 394, 395, 396};
        if (nethpDiagInfo.getServiceType() == 4) {
            //查看随访服务详情
            String url = "JD8888__23__${serviceType}";
            sceneValue = FrontParseParamterUtil.findParamAndReplace(url, JsonUtil.toJSONString(result));
        }
        String jsonString = this.replaceT();//得到替换map的字符串
        String stringConfig = this.getStringConfig();//获取json字符串
        if (!StringUtil.isBlank(stringConfig)) {
            //将获取的json字符串转化为json
            JSONObject sceneValueObject = JSONObject.parseObject(stringConfig);
            if (sceneValueObject != null) {
                //得到对应场景的json文件
                JSONObject ValueObject = sceneValueObject.getJSONObject(sceneValue);
                String button = ValueObject.getString("button");
                String url = ValueObject.getString("url");
                String ruleName = ValueObject.getString("ruleName");
                String drumpurl = FrontParseParamterUtil.findParamAndReplace(url, jsonString);
                diagButtonDTO.setUrl(drumpurl);
                diagButtonDTO .setButtonString(button);
                result.setDiagButtonDTO(diagButtonDTO);
                System.out.println(result.getDiagbuttonDTO().getButtonString());
                System.out.println(result.getDiagbuttonDTO().getUrl());
            }
        }
        System.out.println(autoJson());
        System.out.println(DUCCSet());
    }
        private String replaceT () {
            String idstring;  //orderid字符串
            Map<String, Object> map = new HashMap<>();//替换字典
            idstring = Long.toString(diagDetailDTO.getDiagInfoDTO().getOrderId());
            map.put("orderId", idstring);
            String jsonString = JsonUtil.toJSONString(map);
            return jsonString;
        }
    private JSONObject autoJson(){
        //租户_类型_场景_展示类型_服务类型
        result.setTenantType("JD8888");
        result.setDiagType(1);
        result.setBusinessScene(2);
        result.setShowType(2);
        result.setServiceType(2);
        String keyform="\"${tenantType}_${diagType}_${businessScene}_${showType}_${serviceType}\"";
        String map = JsonUtil.toJSONString(result);
        String key = FrontParseParamterUtil.findParamAndReplace(keyform, map);
        String button="\"查看随访服务详情\"";
        String url = "\"https://im.healthjd.com/im/?diagId=${orderId}\"";
        String ruleName = "\"sondrumpparent\"";
        String a = "{\n" +
                "  "+key+": {\n" +
                "    \"button\": "+button+",\n" +
                "    \"url\": "+url +",\n" +
                "    \"ruleName\": "+ruleName+"\n" +
                "  }\n" +
                "}";
        JSONObject configJson = JSONObject.parseObject(a);
        return configJson;
    }

    private String getStringConfig() {
        return "{\n" +
                "  \"JD8888__23__4\": {\n" +
                "    \"button\": \"查看随访服务详情\",\n" +
                "    \"url\": \"aaaa.com?orderId=${orderId}\",\n" +
                "    \"ruleName\": \"\"\n" +
                "  },\n" +
                "  \"JD8888___2_\": {\n" +
                "    \"button\": \"查看聊天记录\",\n" +
                "    \"url\": \"aaaa.com?orderId=${orderId}\",\n" +
                "    \"ruleName\": \"\"\n" +
                "  },\n" +
                "  \"JD8888____\": {\n" +
                "    \"button\": \"查看问诊记录\",\n" +
                "    \"url\": \"aaaa.com?orderId=${orderId}\",\n" +
                "    \"ruleName\": \"\"\n" +
                "  },\n" +
                "  \"JD8888_390___\": {\n" +
                "    \"button\": \"查看问答\",\n" +
                "    \"url\": \"aaaa.com?orderId=${orderId}\",\n" +
                "    \"ruleName\": \"sondrumpparent\"\n" +
                "  },\n" +
                "  \"JD8888_391___\": {\n" +
                "    \"button\": \"查看问答\",\n" +
                "    \"url\": \"aaaa.com?orderId=${orderId}\",\n" +
                "    \"ruleName\": \"sondrumpparent\"\n" +
                "  },\n" +
                "  \"JD8888_392___\": {\n" +
                "    \"button\": \"查看问答\",\n" +
                "    \"url\": \"aaaa.com?orderId=${orderId}\",\n" +
                "    \"ruleName\": \"sondrumpparent\"\n" +
                "  },\n" +
                "  \"JD8888_393___\": {\n" +
                "    \"button\": \"查看问答\",\n" +
                "    \"url\": \"aaaa.com?orderId=${orderId}\",\n" +
                "    \"ruleName\": \"sondrumpparent\"\n" +
                "  },\n" +
                "  \"JD8888_394___\": {\n" +
                "    \"button\": \"查看问答\",\n" +
                "    \"url\": \"aaaa.com?orderId=${orderId}\",\n" +
                "    \"ruleName\": \"sondrumpparent\"\n" +
                "  },\n" +
                "  \"JD8888_395___\": {\n" +
                "    \"button\": \"查看问答\",\n" +
                "    \"url\": \"aaaa.com?orderId=${orderId}\",\n" +
                "    \"ruleName\": \"sondrumpparent\"\n" +
                "  }\n" +
                "}";

    }

    private DiagDetailDTO getNethpDiagInfoByDiagId() throws ParseException {
        DiagDetailDTO diagDetailDTO1 = new DiagDetailDTO();
        com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setServiceType(2);
        InnerBusinessData innerBusinessData = new InnerBusinessData();
        innerBusinessData.setBusinessScene(392);
        diagInfoDTO.setInnerBusinessData(JsonUtil.toJSONString(innerBusinessData));
        diagInfoDTO.setInnerBusinessDataInfo(innerBusinessData);
        diagInfoDTO.setVersion(123L);
        diagInfoDTO.setServiceType(4);
        diagInfoDTO.setOrderId(12345L);
        diagDetailDTO1.setDiagInfoDTO(diagInfoDTO);
        return diagDetailDTO1;
    }

}



