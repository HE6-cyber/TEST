package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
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


/**
 *
 * @see PreDiagAIGuideShowCardProcess
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class PreDiagAIGuideShowCardProcessTest{

    @InjectMocks
    private PreDiagAIGuideShowCardProcess preDiagAIGuideShowCardProcess;

    @Test
    public void getPreDiagExecuteProcessData(){

        Map<String,Object> paramParam = Maps.newHashMap();
        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam diagGuideBaseParam = PreDiagGuideBaseParam.builder()
                .paramMap(paramParam)
                .contextParam(contextMap)
                .build();
        JSONObject config = getConfig();

        // case1: 咚咚不执行
        paramParam.put("pageFrom","dongDongCustomer");
        ProcessComponentModel preDiagExecuteProcessDataCase1 = preDiagAIGuideShowCardProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        Assert.assertNull(preDiagExecuteProcessDataCase1);
        // case2 : 无运营配置数据不执行
        paramParam.remove("pageFrom");
        ProcessComponentModel preDiagExecuteProcessDataCase2 = preDiagAIGuideShowCardProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        Assert.assertNull(preDiagExecuteProcessDataCase2);

        // case3 : 不是实验4
        AdviceAssociateDTO adviceAssociateDTO = new AdviceAssociateDTO();
        adviceAssociateDTO.setExperimentalScheme(3);
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE,adviceAssociateDTO);
        ProcessComponentModel preDiagExecuteProcessDataCase3 = preDiagAIGuideShowCardProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        Assert.assertNull(preDiagExecuteProcessDataCase3);

        // case3 : 是实验4
        adviceAssociateDTO.setExperimentalScheme(4);
        AdviceCardDTO cardDTO = new AdviceCardDTO();
        cardDTO.setCardType(AdviceConfigEnumCollection.CardTypeEnum.GUIDE_AI_PRE_CARD.getType());
        cardDTO.setTitle("您的问题建议升级专业医生问诊");
        cardDTO.setSubTitle("国家正规职业医师，99%好评");
        cardDTO.setSubTitle2("30秒内响应，30分钟解决问题");
        cardDTO.setButtonText("升级问诊");
        adviceAssociateDTO.setCardList(Lists.newArrayList(cardDTO));
        ProcessComponentModel preDiagExecuteProcessDataCase4 = preDiagAIGuideShowCardProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        System.out.println(JsonUtil.toJSONString(preDiagExecuteProcessDataCase4));
        Assert.assertNotNull(preDiagExecuteProcessDataCase4);
    }

    private JSONObject getConfig(){
        return JsonUtil.parseObject("{\n" +
                "      \"name\": \"preDiagAIGuideShowCardProcess\",\n" +
                "      \"action\": \"aiGuideShowCard\",\n" +
                "      \"attr\": {\n" +
                "        \"addPrice\": true\n" +
                "      },\n" +
                "      \"extendData\": {\n" +
                "        \"icon\": \"https://img14.360buyimg.com/imagetools/jfs/t1/193455/7/32561/12332/63f4b899Fa32e4226/7588aa5eba8032df.png\",\n" +
                "        \"btnList\": [\n" +
                "          {\n" +
                "            \"text\": \"继续咨询药师\",\n" +
                "            \"operationType\": \"continue\"\n" +
                "          },\n" +
                "          {\n" +
                "            \"operationType\": \"upgrade\",\n" +
                "            \"cardBusinessScene\": 130,\n" +
                "            \"process\": [\n" +
                "              \"greeting\",\n" +
                "              \"symptom\",\n" +
                "              \"aiGuideShowCard\",\n" +
                "              \"selectPatient\",\n" +
                "              \"protocolZhiqingSysMsg\",\n" +
                "              \"selectDepartment\",\n" +
                "              \"recommendService\"\n" +
                "            ],\n" +
                "            \"btnTag\": \"PLUS专享\"\n" +
                "          }\n" +
                "        ]\n" +
                "      }\n" +
                "    }");
    }

}