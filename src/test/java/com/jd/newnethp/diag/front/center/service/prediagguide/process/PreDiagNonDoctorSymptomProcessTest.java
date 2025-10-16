package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Map;
import java.util.concurrent.ConcurrentMap;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class PreDiagNonDoctorSymptomProcessTest{

    @InjectMocks
    private PreDiagNonDoctorSymptomProcess preDiagNonDoctorSymptomProcess;

    @Test
    public void getPreDiagExecuteProcessData(){

        Map<String,Object> paramParam = Maps.newHashMap();
        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam diagGuideBaseParam = PreDiagGuideBaseParam.builder()
                .paramMap(paramParam)
                .contextParam(contextMap)
                .build();
        JSONObject config = getConfig();

        // case1: 无配置
//        ProcessComponentModel preDiagExecuteProcessDataCase1 = preDiagNonDoctorSymptomProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
//        Assert.assertNull(preDiagExecuteProcessDataCase1);
//
//        // case2 : 有配置
//        AdviceAssociateDTO adviceAssociateDTO = new AdviceAssociateDTO();
//        adviceAssociateDTO.setIntroduceCardUrl("xxxxxxx");
//        adviceAssociateDTO.setExperimentalScheme(2);
//        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE,adviceAssociateDTO);
//        ProcessComponentModel preDiagExecuteProcessDataCase2 = preDiagNonDoctorSymptomProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
//        Assert.assertNotNull(preDiagExecuteProcessDataCase2);
//        Assert.assertNotNull(preDiagExecuteProcessDataCase2.getExtendData());


        String s = "{\"cardList\":[{\"buttonText\":\"直接引导按钮文案\",\"cardType\":8,\"sort\":8,\"subTitle\":\"直接引导sub\",\"title\":\"直接引卡title\"},{\"buttonText\":\"按钮文案1111\",\"cardType\":9,\"sort\":9,\"subTitle\":\"ai识别后收集患者信息卡\",\"subTitle2\":\"ai识别后收集患者信息卡\",\"title\":\"ai识别后收集患者信息卡\"},{\"cardType\":10,\"sort\":10,\"subTitle\":\"ai识别后提示升级\",\"subTitle2\":\"ai识别后提示升级\",\"title\":\"ai识别后提示升级\"},{\"buttonText\":\"\",\"cardPictureUrl\":\"\",\"cardType\":2,\"sort\":2,\"subTitle\":\"555非医卡\",\"subTitle2\":\"666非医卡\",\"title\":\"444非医卡\"}],\"channel\":1,\"configId\":1114087301950213,\"configLocation\":2,\"configName\":\"测试导购赋能2期--3\",\"configType\":1,\"endTime\":1681920000000,\"experimentalScheme\":2,\"guessAskDataSource\":1,\"imGuideFastDiagTag\":\"0\",\"introduceCardUrl\":\"jfs/t1/138588/6/33879/186954/640094f4F7e6e36f6/1ca75057cde784ea.png\",\"material\":\"6377949\",\"materialList\":[],\"payType\":1,\"preGuideFastDiagTag\":\"0\",\"preGuideFastDiagText\":\"\",\"preGuideTitleBarColor\":\"\",\"serviceSku\":9708677,\"startTime\":1677142140000,\"useStatus\":1}";

        AdviceAssociateDTO adviceAssociateDTO = JsonUtil.parseObject(s,AdviceAssociateDTO.class);
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE,adviceAssociateDTO);
        ProcessComponentModel preDiagExecuteProcessDataCase23= preDiagNonDoctorSymptomProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        System.out.println(JsonUtil.toJSONString(preDiagExecuteProcessDataCase23));



    }


    private JSONObject getConfig(){
        return JsonUtil.parseObject("{\n" +
                "      \"name\": \"preDiagNonDoctorSymptomProcess\",\n" +
                "      \"action\": \"symptom\",\n" +
                "      \"text\": \"如继续咨询药师，请在下方输入想咨询的问题，如商品功效、用法用量等\",\n" +
                "      \"extendData\": {\n" +
                "        \"professionId\": 0,\n" +
                "        \"askRole\": 1,\n" +
                "        \"example\": \"这个药适合80岁以上的老人服用吗？用量多少呢？\",\n" +
                "        \"leading\": {\n" +
                "          \"icon\": \"https://img14.360buyimg.com/imagetools/jfs/t1/193455/7/32561/12332/63f4b899Fa32e4226/7588aa5eba8032df.png\",\n" +
                "          \"title\": \"如有症状问题或开方诉求，可咨询医生\",\n" +
                "          \"descList\": [\n" +
                "            {\n" +
                "              \"icon\": \"https://img14.360buyimg.com/imagetools/jfs/t1/149753/10/34393/1554/63f4b89fF3076fa7f/02a165cbdfeb8694.png\"\n" +
                "            }\n" +
                "          ],\n" +
                "          \"btnList\": [\n" +
                "            {\n" +
                "              \"btnTag\": \"https://img13.360buyimg.com/imagetools/jfs/t1/49635/33/23214/4955/63f647b3Ff8bbffa7/2dbeae3fc9f25acb.png\"\n" +
                "            }\n" +
                "          ]\n" +
                "        }\n" +
                "      }\n" +
                "    }");
    }
}