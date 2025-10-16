package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.ActivityItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.QuestionnaireCheckRuleService;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import org.junit.Assert;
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
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/7/21 15:25
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ScaleZjTest {
    @Autowired
    private Map<String, QuestionnaireCheckRuleService> questionnaireCheckRuleService;
    @Mock
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @InjectMocks
    private TimeUtil timeUtil;

    @Test
    public void getSecondsLeftToSometimeInADay(){
        Long secondsLeftToSometimeInADay = TimeUtil.getSecondsLeftToSometimeInADay(0, 18, 0,0);
        System.out.println(secondsLeftToSometimeInADay);
    }



    public void aa(){
        String showRule = "isClickCross";
        String userQuestionnaire = "{\n" +
                "    \"cycleLength\":43200,\n" +
                "    \"cycleShowStart\":10080,\n" +
                "    \"cycleShowLength\":24480,\n" +
                "    \"cycleLengthTest\":30,\n" +
                "    \"cycleShowStartTest\":1,\n" +
                "    \"cycleShowLengthTest\":28,\n" +
                "    \"checkRule\":true,\n" +
                "    \"front_msg_questionnaire_first_remind_wechat\":{\n" +
                "        \"daysTest\":\"0\",\n" +
                "        \"hourTest\":\"16\",\n" +
                "        \"minuteTest\":\"30\",\n" +
                "        \"days\":\"7\",\n" +
                "        \"hour\":\"10\",\n" +
                "        \"minute\":\"0\"\n" +
                "    },\n" +
                "    \"front_msg_questionnaire_second_remind_wechat\":{\n" +
                "        \"daysTest\":\"0\",\n" +
                "        \"hourTest\":\"16\",\n" +
                "        \"minuteTest\":\"35\",\n" +
                "        \"days\":\"14\",\n" +
                "        \"hour\":\"10\",\n" +
                "        \"minute\":\"0\"\n" +
                "    },\n" +
                "    \"testPinList\":[\n" +
                "       \"jd_SCNTslJJdQkY\",\n" +
                "        \"jd_77409e00eec43\",\n" +
                "        \"jd_6097b21d84749\",\n" +
                "        \"jd_49c15ab71ac55\",\n" +
                "        \"jd_4bc4608547756\",\n" +
                "        \"wangxinran899\",\n" +
                "        \"hefugang\",\n" +
                "        \"shiropetto1987\",\n" +
                "        \"jd_5bcd03feb6553\",\n" +
                "        \"张瀚元\",\n" +
                "        \"jd_45e57f7a62f91\",\n" +
                "        \"jd_nFERevQwZjng\",\n" +
                "        \"349558125_m\"\n" +
                "    ],\n" +
                "    \"whiteList\":[\n" +
                "        \"jd_77409e00eec43\",\n" +
                "        \"jd_6097b21d84749\",\n" +
                "        \"jd_49c15ab71ac55\",\n" +
                "        \"jd_4bc4608547756\",\n" +
                "        \"wangxinran899\",\n" +
                "        \"hefugang\",\n" +
                "        \"shiropetto1987\",\n" +
                "        \"jd_5bcd03feb6553\",\n" +
                "        \"张瀚元\",\n" +
                "        \"349558125_m\"\n" +
                "    ],\n" +
                "    \"showRule\":[\n" +
                "        \"isInCycle\",\n" +
                "        \"isClickCross\",\n" +
                "        \"isCompletedQuestionnaire\"\n" +
                "    ],\n" +
                "    \"inquiryAndResearchUrl\":\"https://img10.360buyimg.com/imagetools/jfs/t1/121011/16/29018/25597/62cd1fd8Ed2b18f5b/c8ce15ac0554a2b8.png\",\n" +
                "    \"surveyType\":\"APP_HY_HZD\",\n" +
                "    \"source\":\"APP_HY_HZD\"\n" +
                "}";

        String userPin = "jd_nFERevQwZjng";
        QuestionnaireDTO questionnaireDTO = JsonUtil.parseObject(userQuestionnaire, QuestionnaireDTO.class);

        PowerMockito.when(userOperateMarkExportRpc.operateDetail(Mockito.any(UserOperateMarkDTO.class))).thenReturn(this.operateDetail());
        QuestionnaireCheckRuleService questionnaireCheckRuleService = this.questionnaireCheckRuleService.get(showRule);
        Boolean checkRule = questionnaireCheckRuleService.runCheckRule(userPin, questionnaireDTO);
        Assert.assertTrue(checkRule);
    }


    private UserOperateMarkDTO operateDetail(){

        String userOperateMarkDTO = "{\"appEnum\":2,\"diagId\":218752583217393,\"modified\":1658288903000,\"operateType\":26,\"pin\":\"jd_nFERevQwZjng\",\"spare\":0}";

        UserOperateMarkDTO userOperateMarkDTOReturn = JsonUtil.parseObject(userOperateMarkDTO, UserOperateMarkDTO.class);

       return userOperateMarkDTOReturn;

    }


    public static void main(String[] args) {
        String  aa = "{\n" +
                "    \"title\":\"我为医生送祝福\",\n" +
                "    \"activityDescription\":\"url\",\n" +
                "    \"activeState\":{\n" +
                "        \"des\":\"我就诊过的医生\",\n" +
                "        \"button\":\"选择祝福\"\n" +
                "    },\n" +
                "    \"activityRules\":{\n" +
                "        \"title\":\"\",\n" +
                "        \"item\":[\n" +
                "            \"123\",\n" +
                "            \"456\"\n" +
                "        ]\n" +
                "    }\n" +
                "}";


        ActivityItemDTO questionnaireDTO = JsonUtil.parseObject(aa, ActivityItemDTO.class);

        System.out.println(JsonUtil.toJSONString(questionnaireDTO));

    }


}
