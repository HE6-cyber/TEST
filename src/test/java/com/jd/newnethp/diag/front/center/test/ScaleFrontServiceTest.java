package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.impl.GrayscaleServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.base.impl.NpsQuestionnaireImPageStrategyImpl;
import com.jd.newnethp.diag.front.center.service.patient.base.impl.NpsQuestionnaireMyDiagListStrategyImpl;
import com.jd.newnethp.diag.front.center.service.patient.base.param.NpsQuestionnaireParam;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.QuestionnaireCheckBlackService;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.questionnairecheckruleimpl.*;
import com.jd.newnethp.diag.front.center.service.patient.scale.impl.ScaleRuleServiceImpl;
import com.jd.newnethp.diag.front.center.service.rpc.datacenter.impl.DataCenterRemoteServiceRpcImpl;
import com.jd.newnethp.diag.front.center.service.rpc.jdsurvey.impl.SurveyOpenApiServiceRpcImpl;
import com.jd.newnethp.diag.front.center.service.rpc.review.impl.AccountInfoExportRpcImpl;
import com.jd.newnethp.diag.front.center.service.rpc.review.impl.UserLevelExportRpcImpl;
import com.jd.newnethp.diag.review.center.export.dto.UserLevelDTO;
import com.jd.risk.riskservice.v2.vo.result.StrategyResult;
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
import java.util.Map;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/7/21 10:27
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ScaleFrontServiceTest {

    @Mock
    private DuccUtil duccUtil;
    @Mock
    private IsReviewBlackUserImpl isReviewBlackUserImpl;
    @Mock
    private IsCmsRiskUserImpl isCmsRiskUserImpl;
    @Mock
    private IsRiskUserImpl isRiskUserImpl;
    @Mock
    private IsInnerStaffImpl isInnerStaffImpl;
    @Mock
    private Map<String, QuestionnaireCheckBlackService> questionnaireCheckBlackService;
    @Mock
    private ScaleRuleServiceImpl scaleRuleServiceImpl1;

    @Mock
    private UserLevelExportRpcImpl userLevelExportRpcImpl;
    @Mock
    private DataCenterRemoteServiceRpcImpl dataCenterRemoteServiceRpcImpl;
    @Mock
    private AccountInfoExportRpcImpl accountInfoExportRpcImpl;
    @Mock
    private SurveyOpenApiServiceRpcImpl surveyOpenApiServiceRpcImpl;
    @Mock
    private GrayscaleServiceImpl grayscaleServiceImpl;

    @InjectMocks
    private ScaleRuleServiceImpl scaleRuleServiceImpl;
    @InjectMocks
    private IsReviewBlackUserImpl isReviewBlackUserImpl1;
    @InjectMocks
    private IsRiskUserImpl isRiskUserImpl1;
    @InjectMocks
    private IsInnerStaffImpl IsInnerStaffImpl1;


    @InjectMocks
    private NpsQuestionnaireImPageStrategyImpl npsQuestionnaireImPageStrategyImpl;
    @InjectMocks
    private NpsQuestionnaireMyDiagListStrategyImpl npsQuestionnaireMyDiagListStrategyImpl;

    @Test
    public void npsQuestionnaireImPageStrategy(){
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(false);
        PowerMockito.when(scaleRuleServiceImpl1.checkBlack(Mockito.any(),Mockito.any())).thenReturn(false);
        PowerMockito.when(surveyOpenApiServiceRpcImpl.getAutoSurveyInfo(Mockito.any(),Mockito.any())).thenReturn(this.getUrl());
        Map<String, Object> map = npsQuestionnaireImPageStrategyImpl.runStrategy(buildNpsQuestionnaireParam(), buildNpsQuestionnaireDTO());
        System.out.println(JsonUtil.toJSONString(map));
        Assert.assertTrue((Boolean)map.get("haveQuestionnaire"));
    }

    @Test
    public void npsQuestionnaireMyDiagListStrategy(){
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        PowerMockito.when(scaleRuleServiceImpl1.checkBlack(Mockito.any(),Mockito.any())).thenReturn(false);
        PowerMockito.when(scaleRuleServiceImpl1.checkRule(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        PowerMockito.when(surveyOpenApiServiceRpcImpl.getAutoSurveyInfo(Mockito.any(),Mockito.any())).thenReturn(this.getUrl());
        PowerMockito.when(grayscaleServiceImpl.pageTouchstone(Mockito.any())).thenReturn(this.buildPageTouchstoneResult());

        Map<String, Object> map = npsQuestionnaireMyDiagListStrategyImpl.runStrategy(buildNpsQuestionnaireParam(), buildNpsQuestionnaireDTO());
        System.out.println(JsonUtil.toJSONString(map));
        Assert.assertTrue((Boolean)map.get("haveQuestionnaire"));
    }
    public String getUrl(){
        String url = "https://answer.jd.com/jump/?shortCode=kwGGAuCGfZcY&surveyId=1569563";
        return url;
    }

    public NpsQuestionnaireParam buildNpsQuestionnaireParam(){
        String aa = "{\"pageFrom\":\"imPage\",\"pageCoordinate\":\"imPageAssessmentCard\",\"userPin\":\"ZSDLC\",\"operateType\":3,\"diagId\":\"220357876676408\"}";
        NpsQuestionnaireParam npsQuestionnaireParam = JsonUtil.parseObject(aa, new TypeReference<NpsQuestionnaireParam>() {});
        return npsQuestionnaireParam;
    }

    public PageTouchstoneResult buildPageTouchstoneResult(){
        String aa = "{\"grayscaleResultBool\":true}";
        PageTouchstoneResult pageTouchstoneResult = JsonUtil.parseObject(aa, new TypeReference<PageTouchstoneResult>() {});
        return pageTouchstoneResult;
    }

    public QuestionnaireDTO buildNpsQuestionnaireDTO(){
        String aa = "{\n" +
                "  \"cycleLength\": 43200,\n" +
                "  \"cycleShowStart\": 10080,\n" +
                "  \"cycleShowLength\": 24480,\n" +
                "  \"cycleLengthTest\": 20,\n" +
                "  \"cycleShowStartTest\": 1,\n" +
                "  \"cycleShowLengthTest\": 15,\n" +
                "  \"questionnaireCycleStartTime\": \"09:59:59\",\n" +
                "  \"checkBlack\": false,\n" +
                "  \"blackRule\": [\n" +
                "    \"isInnerStaff\"\n" +
                "  ],\n" +
                "  \"checkRule\": false,\n" +
                "  \"showRule\": [\n" +
                "    \"isInCycle\",\n" +
                "    \"isClickCross\",\n" +
                "    \"isCompletedQuestionnaire\"\n" +
                "  ],\n" +
                "  \"questionnaireSendShowRule\": [\n" +
                "    \"isInCycleQuestionnaire\",\n" +
                "    \"isClickCross\",\n" +
                "    \"isCompletedQuestionnaire\"\n" +
                "  ],\n" +
                "  \"extParam\": {\n" +
                "    \"myDiagList\": \"&ext1=2\",\n" +
                "    \"myDiagListDefault\": \"&ext1=2\",\n" +
                "    \"imPageAssessmentCard\": \"&ext1=3\",\n" +
                "    \"imPageTopRightHand\": \"&ext1=4\"\n" +
                "  },\n" +
                "  \"front_msg_questionnaire_first_remind_wechat\": {\n" +
                "    \"daysTest\": \"0\",\n" +
                "    \"hoursTest\": [\n" +
                "      17\n" +
                "    ],\n" +
                "    \"minutesTest\": [\n" +
                "      5\n" +
                "    ],\n" +
                "    \"secondsTest\": [\n" +
                "      3,\n" +
                "      4,\n" +
                "      5,\n" +
                "      6,\n" +
                "      7\n" +
                "    ],\n" +
                "    \"days\": \"3\",\n" +
                "    \"hours\": [\n" +
                "      10,\n" +
                "      11,\n" +
                "      12,\n" +
                "      13\n" +
                "    ],\n" +
                "    \"minutes\": [\n" +
                "      0,\n" +
                "      1,\n" +
                "      2,\n" +
                "      3,\n" +
                "      4,\n" +
                "      5,\n" +
                "      6,\n" +
                "      7,\n" +
                "      8,\n" +
                "      9,\n" +
                "      10,\n" +
                "      11,\n" +
                "      12,\n" +
                "      13,\n" +
                "      14,\n" +
                "      15,\n" +
                "      16,\n" +
                "      17,\n" +
                "      18,\n" +
                "      19,\n" +
                "      20,\n" +
                "      21,\n" +
                "      22,\n" +
                "      23,\n" +
                "      24,\n" +
                "      25,\n" +
                "      26,\n" +
                "      27,\n" +
                "      28,\n" +
                "      29,\n" +
                "      30,\n" +
                "      31,\n" +
                "      32,\n" +
                "      33,\n" +
                "      34,\n" +
                "      35,\n" +
                "      36,\n" +
                "      37,\n" +
                "      38,\n" +
                "      39,\n" +
                "      40,\n" +
                "      41,\n" +
                "      42,\n" +
                "      43,\n" +
                "      44,\n" +
                "      45,\n" +
                "      46,\n" +
                "      47,\n" +
                "      48,\n" +
                "      49,\n" +
                "      50,\n" +
                "      51,\n" +
                "      52,\n" +
                "      53,\n" +
                "      54,\n" +
                "      55,\n" +
                "      56,\n" +
                "      57,\n" +
                "      58,\n" +
                "      59\n" +
                "    ],\n" +
                "    \"seconds\": [\n" +
                "      0,\n" +
                "      1,\n" +
                "      2,\n" +
                "      3,\n" +
                "      4,\n" +
                "      5,\n" +
                "      6,\n" +
                "      7,\n" +
                "      8,\n" +
                "      9,\n" +
                "      10,\n" +
                "      11,\n" +
                "      12,\n" +
                "      13,\n" +
                "      14,\n" +
                "      15,\n" +
                "      16,\n" +
                "      17,\n" +
                "      18,\n" +
                "      19,\n" +
                "      20,\n" +
                "      21,\n" +
                "      22,\n" +
                "      23,\n" +
                "      24,\n" +
                "      25,\n" +
                "      26,\n" +
                "      27,\n" +
                "      28,\n" +
                "      29,\n" +
                "      30,\n" +
                "      31,\n" +
                "      32,\n" +
                "      33,\n" +
                "      34,\n" +
                "      35,\n" +
                "      36,\n" +
                "      37,\n" +
                "      38,\n" +
                "      39,\n" +
                "      40,\n" +
                "      41,\n" +
                "      42,\n" +
                "      43,\n" +
                "      44,\n" +
                "      45,\n" +
                "      46,\n" +
                "      47,\n" +
                "      48,\n" +
                "      49,\n" +
                "      50,\n" +
                "      51,\n" +
                "      52,\n" +
                "      53,\n" +
                "      54,\n" +
                "      55,\n" +
                "      56,\n" +
                "      57,\n" +
                "      58,\n" +
                "      59\n" +
                "    ]\n" +
                "  },\n" +
                "  \"front_msg_questionnaire_second_remind_wechat\": {\n" +
                "    \"daysTest\": \"0\",\n" +
                "    \"hoursTest\": [\n" +
                "      17\n" +
                "    ],\n" +
                "    \"minutesTest\": [\n" +
                "      9\n" +
                "    ],\n" +
                "    \"secondsTest\": [\n" +
                "      2,\n" +
                "      3,\n" +
                "      4,\n" +
                "      5\n" +
                "    ],\n" +
                "    \"days\": \"7\",\n" +
                "    \"hours\": [\n" +
                "      10,\n" +
                "      11,\n" +
                "      12,\n" +
                "      13\n" +
                "    ],\n" +
                "    \"minutes\": [\n" +
                "      0,\n" +
                "      1,\n" +
                "      2,\n" +
                "      3,\n" +
                "      4,\n" +
                "      5,\n" +
                "      6,\n" +
                "      7,\n" +
                "      8,\n" +
                "      9,\n" +
                "      10,\n" +
                "      11,\n" +
                "      12,\n" +
                "      13,\n" +
                "      14,\n" +
                "      15,\n" +
                "      16,\n" +
                "      17,\n" +
                "      18,\n" +
                "      19,\n" +
                "      20,\n" +
                "      21,\n" +
                "      22,\n" +
                "      23,\n" +
                "      24,\n" +
                "      25,\n" +
                "      26,\n" +
                "      27,\n" +
                "      28,\n" +
                "      29,\n" +
                "      30,\n" +
                "      31,\n" +
                "      32,\n" +
                "      33,\n" +
                "      34,\n" +
                "      35,\n" +
                "      36,\n" +
                "      37,\n" +
                "      38,\n" +
                "      39,\n" +
                "      40,\n" +
                "      41,\n" +
                "      42,\n" +
                "      43,\n" +
                "      44,\n" +
                "      45,\n" +
                "      46,\n" +
                "      47,\n" +
                "      48,\n" +
                "      49,\n" +
                "      50,\n" +
                "      51,\n" +
                "      52,\n" +
                "      53,\n" +
                "      54,\n" +
                "      55,\n" +
                "      56,\n" +
                "      57,\n" +
                "      58,\n" +
                "      59\n" +
                "    ],\n" +
                "    \"seconds\": [\n" +
                "      0,\n" +
                "      1,\n" +
                "      2,\n" +
                "      3,\n" +
                "      4,\n" +
                "      5,\n" +
                "      6,\n" +
                "      7,\n" +
                "      8,\n" +
                "      9,\n" +
                "      10,\n" +
                "      11,\n" +
                "      12,\n" +
                "      13,\n" +
                "      14,\n" +
                "      15,\n" +
                "      16,\n" +
                "      17,\n" +
                "      18,\n" +
                "      19,\n" +
                "      20,\n" +
                "      21,\n" +
                "      22,\n" +
                "      23,\n" +
                "      24,\n" +
                "      25,\n" +
                "      26,\n" +
                "      27,\n" +
                "      28,\n" +
                "      29,\n" +
                "      30,\n" +
                "      31,\n" +
                "      32,\n" +
                "      33,\n" +
                "      34,\n" +
                "      35,\n" +
                "      36,\n" +
                "      37,\n" +
                "      38,\n" +
                "      39,\n" +
                "      40,\n" +
                "      41,\n" +
                "      42,\n" +
                "      43,\n" +
                "      44,\n" +
                "      45,\n" +
                "      46,\n" +
                "      47,\n" +
                "      48,\n" +
                "      49,\n" +
                "      50,\n" +
                "      51,\n" +
                "      52,\n" +
                "      53,\n" +
                "      54,\n" +
                "      55,\n" +
                "      56,\n" +
                "      57,\n" +
                "      58,\n" +
                "      59\n" +
                "    ]\n" +
                "  },\n" +
                "  \"testPinList\": [\n" +
                "    \"13522505057_p\",\n" +
                "    \"jd_UlIOaXXioJAh\",\n" +
                "    \"jd_77409e00eec43\",\n" +
                "    \"jd_4bc4608547756\",\n" +
                "    \"ZSDLC\",\n" +
                "    \"jd_szSfhLxzlpxP\"\n" +
                "  ],\n" +
                "  \"whiteList\": [\n" +
                "    \"jd_77409e00eec43\",\n" +
                "    \"jd_6097b21d84749\",\n" +
                "    \"jd_49c15ab71ac55\",\n" +
                "    \"jd_4bc4608547756\",\n" +
                "    \"wangxinran899\",\n" +
                "    \"hefugang\",\n" +
                "    \"shiropetto1987\",\n" +
                "    \"jd_5bcd03feb6553\",\n" +
                "    \"jd_UlIOaXXioJAh\",\n" +
                "    \"349558125_m\",\n" +
                "    \"ZSDLC\",\n" +
                "    \"jd_szSfhLxzlpxP\"\n" +
                "  ],\n" +
                "  \"inquiryAndResearchUrl\": \"https://img10.360buyimg.com/imagetools/jfs/t1/121011/16/29018/25597/62cd1fd8Ed2b18f5b/c8ce15ac0554a2b8.png\",\n" +
                "  \"surveyType\": \"APP_HY_HZD\",\n" +
                "  \"source\": \"APP_HY_HZD\",\n" +
                "  \"npsDefaultTime\": 2592000\n" +
                "}";
        QuestionnaireDTO questionnaireDTO = JsonUtil.parseObject(aa, new TypeReference<QuestionnaireDTO>() {});
        return questionnaireDTO;
    }

    //校验复诊很名单用户
    @Test
    public void isReviewBlackUser(){
        PowerMockito.when(userLevelExportRpcImpl.getUserLevel(Mockito.any(),Mockito.any())).thenReturn(getRiskResult());
        Boolean aBoolean = isReviewBlackUserImpl1.runCheckBlack("ZSD");
        Assert.assertTrue(aBoolean);
        System.out.println(aBoolean);
    }

    //校验RCS风险识别服务
    @Test
    public void queryStrategy(){
        PowerMockito.when(dataCenterRemoteServiceRpcImpl.queryStrategy(Mockito.any())).thenReturn(getStrategyResult());
        Boolean aBoolean = isRiskUserImpl1.runCheckBlack("ZSD");
        System.out.println(aBoolean);
    }

    @Test
    public void IsInnerStaff(){
        PowerMockito.when(accountInfoExportRpcImpl.queryBindAccountInfo(Mockito.any())).thenReturn(true);
        Boolean aBoolean = IsInnerStaffImpl1.runCheckBlack("ZSD");
        System.out.println(aBoolean);
    }

    //整体校验黑名单组件
    @Test
    public void checkBlack(){
        PowerMockito.when(questionnaireCheckBlackService.get("isRiskUser")).thenReturn(isRiskUserImpl);
        PowerMockito.when(isRiskUserImpl.runCheckBlack(Mockito.any())).thenReturn(false);

        PowerMockito.when(questionnaireCheckBlackService.get("isCmsRiskUser")).thenReturn(isCmsRiskUserImpl);
        PowerMockito.when(isCmsRiskUserImpl.runCheckBlack(Mockito.any())).thenReturn(false);

        PowerMockito.when(questionnaireCheckBlackService.get("isReviewBlackUser")).thenReturn(isReviewBlackUserImpl);
        PowerMockito.when(isReviewBlackUserImpl.runCheckBlack(Mockito.any())).thenReturn(false);


        PowerMockito.when(questionnaireCheckBlackService.get("isInnerStaff")).thenReturn(isInnerStaffImpl);
        PowerMockito.when(isInnerStaffImpl.runCheckBlack(Mockito.any())).thenReturn(true);

        String userPin = "jd_nFERevQwZjng";
        String userQuestionnaire = getDuccConfig();
        QuestionnaireDTO questionnaireDTO = JsonUtil.parseObject(userQuestionnaire, QuestionnaireDTO.class);
        Boolean checkBlack = scaleRuleServiceImpl.checkBlack(userPin, questionnaireDTO);
        System.out.println(checkBlack);
    }

    @Test
    public void checkRule(){
//        PowerMockito.when(questionnaireCheckRuleService.get("isClickCross")).thenReturn(isClickCross);
//        PowerMockito.when(isClickCross.runCheckRule(Mockito.any(),Mockito.any())).thenReturn(false);
//
//        PowerMockito.when(questionnaireCheckRuleService.get("isInCycle")).thenReturn(isInCycle);
//        PowerMockito.when(isInCycle.runCheckRule(Mockito.any(),Mockito.any())).thenReturn(false);
//
//        PowerMockito.when(questionnaireCheckRuleService.get("isCompletedQuestionnaire")).thenReturn(isCompletedQuestionnaire);
//        PowerMockito.when(isCompletedQuestionnaire.runCheckRule(Mockito.any(),Mockito.any())).thenReturn(true);
//
//        String userPin = "jd_nFERevQwZjng";
//        String userQuestionnaire = getDuccConfig();
//        QuestionnaireDTO questionnaireDTO = JsonUtil.parseObject(userQuestionnaire, QuestionnaireDTO.class);
//        Boolean checkBlack = scaleRuleServiceImpl.checkRule(userPin, questionnaireDTO);
//        System.out.println(checkBlack);
    }


    public UserLevelDTO getRiskResult(){
        UserLevelDTO userLevelDTO = new UserLevelDTO();
        userLevelDTO.setLevel("black");
        System.out.println("userLevelDTO="+JsonUtil.toJSONString(userLevelDTO));
        return userLevelDTO;


    }
    public StrategyResult getStrategyResult(){
        String aa = "{\"strategy\":\"risk\"}";
        StrategyResult strategyResultRiskResult = JsonUtil.parseObject(aa, new TypeReference<StrategyResult>() {});

        return strategyResultRiskResult;


    }



    public static String getDuccConfig(){
        String userQuestionnaire = "{\n" +
                "  \"cycleLength\": 43200,\n" +
                "  \"cycleShowStart\": 10080,\n" +
                "  \"cycleShowLength\": 24480,\n" +
                "  \"cycleLengthTest\": 20,\n" +
                "  \"cycleShowStartTest\": 1,\n" +
                "  \"cycleShowLengthTest\": 15,\n" +
                "  \"checkBlack\": true,\n" +
                "  \"blackRule\": [\n" +
                "    \"isRiskUser\",\n" +
                "    \"isCmsRiskUser\",\n" +
                "    \"isReviewBlackUser\",\n" +
                "    \"isInnerStaff\"\n" +
                "  ],\n" +
                "  \"checkRule\": true,\n" +
                "  \"showRule\": [\n" +
                "    \"isInCycle\",\n" +
                "    \"isClickCross\",\n" +
                "    \"isCompletedQuestionnaire\"\n" +
                "  ],\n" +
                "  \"extParam\": {\n" +
                "    \"myDiagList\": \"&ext1=2\"\n" +
                "  },\n" +
                "  \"front_msg_questionnaire_first_remind_wechat\": {\n" +
                "    \"daysTest\": \"0\",\n" +
                "    \"hoursTest\": [\n" +
                "      16\n" +
                "    ],\n" +
                "    \"minutesTest\": [\n" +
                "      25\n" +
                "    ],\n" +
                "    \"secondsTest\": [\n" +
                "      3,\n" +
                "      4,\n" +
                "      5,\n" +
                "      6,\n" +
                "      7\n" +
                "    ],\n" +
                "    \"days\": \"7\",\n" +
                "    \"hours\": [\n" +
                "      10,\n" +
                "      11,\n" +
                "      12,\n" +
                "      13\n" +
                "    ],\n" +
                "    \"minutes\": [\n" +
                "      0,\n" +
                "      1,\n" +
                "      2,\n" +
                "      3,\n" +
                "      4,\n" +
                "      5,\n" +
                "      6,\n" +
                "      7,\n" +
                "      8,\n" +
                "      9,\n" +
                "      10,\n" +
                "      11,\n" +
                "      12,\n" +
                "      13,\n" +
                "      14,\n" +
                "      15,\n" +
                "      16,\n" +
                "      17,\n" +
                "      18,\n" +
                "      19,\n" +
                "      20,\n" +
                "      21,\n" +
                "      22,\n" +
                "      23,\n" +
                "      24,\n" +
                "      25,\n" +
                "      26,\n" +
                "      27,\n" +
                "      28,\n" +
                "      29,\n" +
                "      30,\n" +
                "      31,\n" +
                "      32,\n" +
                "      33,\n" +
                "      34,\n" +
                "      35,\n" +
                "      36,\n" +
                "      37,\n" +
                "      38,\n" +
                "      39,\n" +
                "      40,\n" +
                "      41,\n" +
                "      42,\n" +
                "      43,\n" +
                "      44,\n" +
                "      45,\n" +
                "      46,\n" +
                "      47,\n" +
                "      48,\n" +
                "      49,\n" +
                "      50,\n" +
                "      51,\n" +
                "      52,\n" +
                "      53,\n" +
                "      54,\n" +
                "      55,\n" +
                "      56,\n" +
                "      57,\n" +
                "      58,\n" +
                "      59\n" +
                "    ],\n" +
                "    \"seconds\": [\n" +
                "      0,\n" +
                "      1,\n" +
                "      2,\n" +
                "      3,\n" +
                "      4,\n" +
                "      5,\n" +
                "      6,\n" +
                "      7,\n" +
                "      8,\n" +
                "      9,\n" +
                "      10,\n" +
                "      11,\n" +
                "      12,\n" +
                "      13,\n" +
                "      14,\n" +
                "      15,\n" +
                "      16,\n" +
                "      17,\n" +
                "      18,\n" +
                "      19,\n" +
                "      20,\n" +
                "      21,\n" +
                "      22,\n" +
                "      23,\n" +
                "      24,\n" +
                "      25,\n" +
                "      26,\n" +
                "      27,\n" +
                "      28,\n" +
                "      29,\n" +
                "      30,\n" +
                "      31,\n" +
                "      32,\n" +
                "      33,\n" +
                "      34,\n" +
                "      35,\n" +
                "      36,\n" +
                "      37,\n" +
                "      38,\n" +
                "      39,\n" +
                "      40,\n" +
                "      41,\n" +
                "      42,\n" +
                "      43,\n" +
                "      44,\n" +
                "      45,\n" +
                "      46,\n" +
                "      47,\n" +
                "      48,\n" +
                "      49,\n" +
                "      50,\n" +
                "      51,\n" +
                "      52,\n" +
                "      53,\n" +
                "      54,\n" +
                "      55,\n" +
                "      56,\n" +
                "      57,\n" +
                "      58,\n" +
                "      59\n" +
                "    ]\n" +
                "  },\n" +
                "  \"front_msg_questionnaire_second_remind_wechat\": {\n" +
                "    \"daysTest\": \"0\",\n" +
                "    \"hoursTest\": [\n" +
                "      16\n" +
                "    ],\n" +
                "    \"minutesTest\": [\n" +
                "      28\n" +
                "    ],\n" +
                "    \"secondsTest\": [\n" +
                "      2,\n" +
                "      3,\n" +
                "      4,\n" +
                "      5\n" +
                "    ],\n" +
                "    \"days\": \"14\",\n" +
                "    \"hours\": [\n" +
                "      10,\n" +
                "      11,\n" +
                "      12,\n" +
                "      13\n" +
                "    ],\n" +
                "    \"minutes\": [\n" +
                "      0,\n" +
                "      1,\n" +
                "      2,\n" +
                "      3,\n" +
                "      4,\n" +
                "      5,\n" +
                "      6,\n" +
                "      7,\n" +
                "      8,\n" +
                "      9,\n" +
                "      10,\n" +
                "      11,\n" +
                "      12,\n" +
                "      13,\n" +
                "      14,\n" +
                "      15,\n" +
                "      16,\n" +
                "      17,\n" +
                "      18,\n" +
                "      19,\n" +
                "      20,\n" +
                "      21,\n" +
                "      22,\n" +
                "      23,\n" +
                "      24,\n" +
                "      25,\n" +
                "      26,\n" +
                "      27,\n" +
                "      28,\n" +
                "      29,\n" +
                "      30,\n" +
                "      31,\n" +
                "      32,\n" +
                "      33,\n" +
                "      34,\n" +
                "      35,\n" +
                "      36,\n" +
                "      37,\n" +
                "      38,\n" +
                "      39,\n" +
                "      40,\n" +
                "      41,\n" +
                "      42,\n" +
                "      43,\n" +
                "      44,\n" +
                "      45,\n" +
                "      46,\n" +
                "      47,\n" +
                "      48,\n" +
                "      49,\n" +
                "      50,\n" +
                "      51,\n" +
                "      52,\n" +
                "      53,\n" +
                "      54,\n" +
                "      55,\n" +
                "      56,\n" +
                "      57,\n" +
                "      58,\n" +
                "      59\n" +
                "    ],\n" +
                "    \"seconds\": [\n" +
                "      0,\n" +
                "      1,\n" +
                "      2,\n" +
                "      3,\n" +
                "      4,\n" +
                "      5,\n" +
                "      6,\n" +
                "      7,\n" +
                "      8,\n" +
                "      9,\n" +
                "      10,\n" +
                "      11,\n" +
                "      12,\n" +
                "      13,\n" +
                "      14,\n" +
                "      15,\n" +
                "      16,\n" +
                "      17,\n" +
                "      18,\n" +
                "      19,\n" +
                "      20,\n" +
                "      21,\n" +
                "      22,\n" +
                "      23,\n" +
                "      24,\n" +
                "      25,\n" +
                "      26,\n" +
                "      27,\n" +
                "      28,\n" +
                "      29,\n" +
                "      30,\n" +
                "      31,\n" +
                "      32,\n" +
                "      33,\n" +
                "      34,\n" +
                "      35,\n" +
                "      36,\n" +
                "      37,\n" +
                "      38,\n" +
                "      39,\n" +
                "      40,\n" +
                "      41,\n" +
                "      42,\n" +
                "      43,\n" +
                "      44,\n" +
                "      45,\n" +
                "      46,\n" +
                "      47,\n" +
                "      48,\n" +
                "      49,\n" +
                "      50,\n" +
                "      51,\n" +
                "      52,\n" +
                "      53,\n" +
                "      54,\n" +
                "      55,\n" +
                "      56,\n" +
                "      57,\n" +
                "      58,\n" +
                "      59\n" +
                "    ]\n" +
                "  },\n" +
                "  \"testPinList\": [\n" +
                "    \"13522505057_p\",\n" +
                "    \"ZSDLC\"\n" +
                "  ],\n" +
                "  \"whiteList\": [\n" +
                "    \"jd_77409e00eec43\",\n" +
                "    \"jd_6097b21d84749\",\n" +
                "    \"jd_49c15ab71ac55\",\n" +
                "    \"jd_4bc4608547756\",\n" +
                "    \"wangxinran899\",\n" +
                "    \"hefugang\",\n" +
                "    \"shiropetto1987\",\n" +
                "    \"jd_5bcd03feb6553\",\n" +
                "    \"张瀚元\",\n" +
                "    \"349558125_m\"\n" +
                "  ],\n" +
                "  \"inquiryAndResearchUrl\": \"https://img10.360buyimg.com/imagetools/jfs/t1/121011/16/29018/25597/62cd1fd8Ed2b18f5b/c8ce15ac0554a2b8.png\",\n" +
                "  \"surveyType\": \"APP_HY_HZD\",\n" +
                "  \"source\": \"APP_HY_HZD\"\n" +
                "}";
        return userQuestionnaire;
    }
}
