package com.jd.newnethp.diag.front.center.pagesupport.survey;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.JsonObjectConfig;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayHandle;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.PageDisplaySurveyTaskItemInit;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.PageDisplaySurveyTopTaskInit;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.SurveyTaskItem;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemDTO;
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

import java.text.ParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 随访履约页-置顶任务详情测试
 * @author chenweixu3
 * @date 2022/10/31 10:44 AM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class PageDisplaySurveyTopTaskInitTest {

    @InjectMocks
    private PageDisplaySurveyTopTaskInit pageDisplaySurveyTopTaskInit;

    @Mock
    private PageDisplayHandle pageDisplayHandle;
    @Mock
    private SurveyPlanRpcService surveyPlanRpcService;

    @Test
    public void surveySkuDetailServiceHeaderDataBuilderMode1() throws ParseException {
        // mock
        PowerMockito.when(pageDisplayHandle.getSupplementConfig(Mockito.any())).thenReturn(this.getSupplementConfig());
        PowerMockito.when(surveyPlanRpcService.queryTaskItem(Mockito.any())).thenReturn(this.queryTaskItem());
        // param
        String surveyTaskGroupDTOStr = "{\"buyExpireDate\":1667577599000,\"completeItemCount\":3,\"containDoctorTask\":0,\"doctorId\":205410375770,\"doctorLeaveMsg\":\"你好，根据你的情况，我为你制定了一份诊后健康管理计划，有相关问题都可以随时在线联系我，祝早日康复！\",\"doctorPin\":\"海浪7896\",\"freeType\":2,\"itemCount\":26,\"itemCounts\":[{\"doctorTypeCount\":0,\"itemType\":1,\"typeCount\":8,\"userTypeCount\":8},{\"doctorTypeCount\":0,\"itemType\":3,\"typeCount\":6,\"userTypeCount\":6},{\"doctorTypeCount\":0,\"itemType\":4,\"typeCount\":12,\"userTypeCount\":12}],\"itemPhaseTotalCount\":12,\"patientId\":12405123118867,\"patientName\":\"毛利\",\"patientSex\":1,\"rewardCounts\":[{\"maxRewardDesc\":\"500\",\"receiveCount\":10,\"rewardCount\":500,\"rewardName\":\"京豆\",\"rewardType\":1},{\"maxRewardDesc\":\"3\",\"receiveCount\":3,\"rewardCount\":3,\"rewardName\":\"沟通轮次\",\"rewardType\":3}],\"sid\":\"dyf2-4b0f4ed7a05ba77f2d96753ac6df6314\",\"skuId\":100037865021,\"skuPrice\":1.00,\"skuType\":1,\"sourceOrderId\":\"219784979023857\",\"sourceOrderPayTime\":1667197902000,\"surveySummaryStatus\":1,\"taskDays\":16,\"taskExpectedEndTime\":1668614399000,\"taskGroupId\":1029078883526148,\"taskGroupName\":\"【诊后跟踪随访】\",\"taskGroupStatus\":2,\"taskPhaseStatus\":2,\"taskStartPoint\":3,\"templatePlanId\":937991051322498}";
        SurveyTaskGroupDTO surveyTaskGroupDTO = JsonUtil.parseObject(surveyTaskGroupDTOStr, SurveyTaskGroupDTO.class);
        PageDisplayContext pageDisplayContext = new PageDisplayContext();
        Map<String,Object> contextParam = new HashMap<>();
        pageDisplayContext.setContextParam(contextParam);
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SURVEY_TASK_GROUP, surveyTaskGroupDTO);
        pageDisplayContext.put("taskGroupId", 1029078883526148L);
        pageDisplayContext.put("tenantType", "JD8888");
        pageDisplayContext.put("groupLevel", 1);
        pageDisplayContext.setUserPin("userPin");
        // invoke
        List<SurveyTaskItem> surveyTaskItemList = pageDisplaySurveyTopTaskInit.initData(pageDisplayContext, "test");
        // assert
        Assert.assertNotNull(surveyTaskItemList);
        // print
        System.out.println("surveyTaskItemList -> " + JsonUtil.toJSONString(surveyTaskItemList));
    }

    private BusinessConfig getSupplementConfig() {
        String s = "{\n" +
                "  \"weekMapping\": {\n" +
                "    \"1\": \"周一\",\n" +
                "    \"2\": \"周二\",\n" +
                "    \"3\": \"周三\",\n" +
                "    \"4\": \"周四\",\n" +
                "    \"5\": \"周五\",\n" +
                "    \"6\": \"周六\",\n" +
                "    \"7\": \"周日\"\n" +
                "  },\n" +
                "  \"taskRewardTypeSort\": [\n" +
                "    1,\n" +
                "    2,\n" +
                "    3\n" +
                "  ],\n" +
                "  \"itemRewardTypeSort\": [\n" +
                "    1,\n" +
                "    2,\n" +
                "    3\n" +
                "  ],\n" +
                "  \"rewardOperateMapping\": {\n" +
                "    \"2\": \"addItem\"\n" +
                "  },\n" +
                "  \"taskItemIconMapping\": {\n" +
                "    \"1\": \"https://img10.360buyimg.com/imagetools/jfs/t1/92271/19/29629/1745/6350cca7Eecc44c30/564fc9eea77b387c.png\",\n" +
                "    \"2\": \"https://img10.360buyimg.com/imagetools/jfs/t1/92271/19/29629/1745/6350cca7Eecc44c30/564fc9eea77b387c.png\",\n" +
                "    \"3\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"4\": \"https://img12.360buyimg.com/imagetools/jfs/t1/195229/3/29536/1796/6350cc7eE90b43471/719400a536651f50.png\",\n" +
                "    \"6\": \"https://img10.360buyimg.com/imagetools/jfs/t1/220279/27/16889/4305/6273f206Ecb2c4162/0b2410b39b773a9b.png\",\n" +
                "    \"4_401\": \"https://img12.360buyimg.com/imagetools/jfs/t1/195229/3/29536/1796/6350cc7eE90b43471/719400a536651f50.png\",\n" +
                "    \"4_402\": \"https://img12.360buyimg.com/imagetools/jfs/t1/195229/3/29536/1796/6350cc7eE90b43471/719400a536651f50.png\",\n" +
                "    \"7_701\": \"https://img11.360buyimg.com/imagetools/jfs/t1/184920/18/30133/1591/636b4c2cE98d63f69/69bb4b849dbc817f.png\",\n" +
                "    \"8_801\": \"https://img12.360buyimg.com/imagetools/jfs/t1/148623/19/32195/1644/636b4c2cEb7c3b829/7763815f3fe1742c.png\",\n" +
                "    \"8_802\": \"https://img12.360buyimg.com/imagetools/jfs/t1/148623/19/32195/1644/636b4c2cEb7c3b829/7763815f3fe1742c.png\",\n" +
                "    \"8_803\": \"https://img12.360buyimg.com/imagetools/jfs/t1/148623/19/32195/1644/636b4c2cEb7c3b829/7763815f3fe1742c.png\",\n" +
                "    \"8_804\": \"https://img12.360buyimg.com/imagetools/jfs/t1/148623/19/32195/1644/636b4c2cEb7c3b829/7763815f3fe1742c.png\",\n" +
                "    \"8_805\": \"https://img12.360buyimg.com/imagetools/jfs/t1/148623/19/32195/1644/636b4c2cEb7c3b829/7763815f3fe1742c.png\",\n" +
                "    \"8_806\": \"https://img12.360buyimg.com/imagetools/jfs/t1/148623/19/32195/1644/636b4c2cEb7c3b829/7763815f3fe1742c.png\",\n" +
                "    \"9_901\": \"https://img12.360buyimg.com/imagetools/jfs/t1/68945/35/23310/1877/636b6200E4aa3c905/d9ab4f194033102b.png\",\n" +
                "    \"10_1001\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"10_1002\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"10_1003\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"10_1004\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"10_1005\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"10_1006\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1101\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1102\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1103\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1104\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1105\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1106\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1107\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1108\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1109\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1110\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1111\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1112\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1113\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1114\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1115\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1116\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1117\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\",\n" +
                "    \"11_1118\": \"https://img14.360buyimg.com/imagetools/jfs/t1/203659/20/25310/1605/6350cc95E8bdfef6d/66f35b826791d4cb.png\"\n" +
                "  },\n" +
                "  \"taskItemTitleMapping\": {\n" +
                "    \"1\": \"健康信息反馈\",\n" +
                "    \"2\": \"健康信息反馈\",\n" +
                "    \"3\": \"科普讲堂\",\n" +
                "    \"4\": \"医生留言\",\n" +
                "    \"6\": \"CRF表\",\n" +
                "    \"4_401\": \"医生留言\",\n" +
                "    \"4_402\": \"医生留言\",\n" +
                "    \"7_701\": \"设备绑定\",\n" +
                "    \"8_801\": \"健康数据反馈\",\n" +
                "    \"8_802\": \"健康数据反馈\",\n" +
                "    \"8_803\": \"健康数据反馈\",\n" +
                "    \"8_804\": \"健康信息反馈\",\n" +
                "    \"8_805\": \"健康打卡\",\n" +
                "    \"8_806\": \"健康打卡\",\n" +
                "    \"9_901\": \"健康数据反馈\",\n" +
                "    \"10_1001\": \"健康数据反馈\",\n" +
                "    \"10_1002\": \"健康数据反馈\",\n" +
                "    \"10_1003\": \"健康数据反馈\",\n" +
                "    \"10_1004\": \"健康数据反馈\",\n" +
                "    \"10_1005\": \"健康数据反馈\",\n" +
                "    \"10_1006\": \"健康数据反馈\",\n" +
                "    \"11_1101\": \"健康数据反馈\",\n" +
                "    \"11_1102\": \"健康数据反馈\",\n" +
                "    \"11_1103\": \"健康数据反馈\",\n" +
                "    \"11_1104\": \"健康数据反馈\",\n" +
                "    \"11_1105\": \"健康数据反馈\",\n" +
                "    \"11_1106\": \"健康数据反馈\",\n" +
                "    \"11_1107\": \"健康数据反馈\",\n" +
                "    \"11_1108\": \"健康数据反馈\",\n" +
                "    \"11_1109\": \"健康数据反馈\",\n" +
                "    \"11_1110\": \"健康数据反馈\",\n" +
                "    \"11_1111\": \"健康数据反馈\",\n" +
                "    \"11_1112\": \"健康数据反馈\",\n" +
                "    \"11_1113\": \"健康数据反馈\",\n" +
                "    \"11_1114\": \"健康数据反馈\",\n" +
                "    \"11_1115\": \"健康数据反馈\",\n" +
                "    \"11_1116\": \"健康数据反馈\",\n" +
                "    \"11_1117\": \"健康数据反馈\",\n" +
                "    \"11_1118\": \"健康数据反馈\"\n" +
                "  },\n" +
                "  \"taskItemButtonNameMapping\": {\n" +
                "    \"FillInNow\": \"立即填写\",\n" +
                "    \"ViewNow\": \"立即查看\",\n" +
                "    \"IGotIt\": \"我知道了\",\n" +
                "    \"ReceiveReward\": \"领取奖励\",\n" +
                "    \"Done\": \"已完成\",\n" +
                "    \"Stop\": \"已结束\",\n" +
                "    \"GoView\": \"去查看\",\n" +
                "    \"Upload\": \"去上传\",\n" +
                "    \"ClockIn\": \"去打卡\",\n" +
                "    \"Binding\": \"去绑定\"\n" +
                "  },\n" +
                "  \"taskItemRewardDescMapping\": {\n" +
                "    \"1\": \"填写并提交完成，可获得\",\n" +
                "    \"2\": \"填写并提交完成，可获得\",\n" +
                "    \"3\": \"阅读文章，可获得\",\n" +
                "    \"4\": \"查看后，可获得\",\n" +
                "    \"6\": \"填写并提交完成，可获得\",\n" +
                "    \"4_401\": \"查看后，可获得\",\n" +
                "    \"4_402\": \"查看后，可获得\",\n" +
                "    \"7_701\": \"绑定成功，可获得\",\n" +
                "    \"8_801\": \"完成数据上报，可获得\",\n" +
                "    \"8_802\": \"完成数据上报，可获得\",\n" +
                "    \"8_803\": \"完成数据上报，可获得\",\n" +
                "    \"8_804\": \"完成上传，可获得\",\n" +
                "    \"8_805\": \"完成打卡，可获得\",\n" +
                "    \"8_806\": \"完成打卡，可获得\",\n" +
                "    \"9_901\": \"完成数据上报，可获得\",\n" +
                "    \"10_1001\": \"完成数据上报，可获得\",\n" +
                "    \"10_1002\": \"完成数据上报，可获得\",\n" +
                "    \"10_1003\": \"完成数据上报，可获得\",\n" +
                "    \"10_1004\": \"完成数据上报，可获得\",\n" +
                "    \"10_1005\": \"完成数据上报，可获得\",\n" +
                "    \"10_1006\": \"完成数据上报，可获得\",\n" +
                "    \"11_1101\": \"完成数据上报，可获得\",\n" +
                "    \"11_1102\": \"完成数据上报，可获得\",\n" +
                "    \"11_1103\": \"完成数据上报，可获得\",\n" +
                "    \"11_1104\": \"完成数据上报，可获得\",\n" +
                "    \"11_1105\": \"完成数据上报，可获得\",\n" +
                "    \"11_1106\": \"完成数据上报，可获得\",\n" +
                "    \"11_1107\": \"完成数据上报，可获得\",\n" +
                "    \"11_1108\": \"完成数据上报，可获得\",\n" +
                "    \"11_1109\": \"完成数据上报，可获得\",\n" +
                "    \"11_1110\": \"完成数据上报，可获得\",\n" +
                "    \"11_1111\": \"完成数据上报，可获得\",\n" +
                "    \"11_1112\": \"完成数据上报，可获得\",\n" +
                "    \"11_1113\": \"完成数据上报，可获得\",\n" +
                "    \"11_1114\": \"完成数据上报，可获得\",\n" +
                "    \"11_1115\": \"完成数据上报，可获得\",\n" +
                "    \"11_1116\": \"完成数据上报，可获得\",\n" +
                "    \"11_1117\": \"完成数据上报，可获得\",\n" +
                "    \"11_1118\": \"完成数据上报，可获得\"\n" +
                "  },\n" +
                "  \"reviewRewardFailWord\": \"以下奖励领取失败，请关闭弹窗重试\",\n" +
                "  \"reviewRewardBackgroundImage\": \"xxxxxx\",\n" +
                "  \"reviewRewardFailStamp\": \"https://img14.360buyimg.com/imagetools/jfs/t1/84371/39/17634/14700/627526aeE36fde0e2/cbd41e60735c0ee0.png\",\n" +
                "  \"rewardDescJslt\": \"if(.couponType==0) \\\"直减\\\" + nethp-decimal-subtraction(.discount,0) + \\\"元\\\" else if(.couponType==1 and .couponStyle==0) \\\"满\\\" + nethp-decimal-subtraction(.quota,0) + \\\"元 \\\" + \\\"减\\\" + nethp-decimal-subtraction(.discount,0) + \\\"元\\\" else if(.couponType==1 and .couponStyle==3) \\\"满\\\" + nethp-decimal-subtraction(.quota,0) + \\\"元 \\\" + \\\"打\\\" + nethp-decimal-subtraction(nethp-decimal-division(nethp-decimal-subtraction(.quota,.discount),.quota) * 10,0) +\\\"折\\\"\",\n" +
                "  \"rewardIconMapping\": {\n" +
                "    \"1\": \"https://img10.360buyimg.com/imagetools/jfs/t1/117092/22/25659/15211/625ea78fEa007d465/13047878d44b2cf7.png\",\n" +
                "    \"2\": \"https://img13.360buyimg.com/imagetools/jfs/t1/90110/29/17128/16215/625ea78fE0d1e549e/e48d3d9121049d80.png\",\n" +
                "    \"3\": \"https://img14.360buyimg.com/imagetools/jfs/t1/126014/11/25076/10138/625ea78fE9343eaf6/e45f3f753e069828.png\"\n" +
                "  }\n" +
                "}";
        return new JsonObjectConfig(s);
    }

    private List<SurveyTaskItemDTO> queryTaskItem() {
        String s = "[\n" +
                "\t\t{\n" +
                "\t\t\t\"answerUrl\":\"\",\n" +
                "\t\t\t\"toolSecondType\":401,\n" +
                "\t\t\t\"itemSourceId\":0,\n" +
                "\t\t\t\"itemContent\":\"症状缓解和疾病康复需要经历一个周期，这是第1天的陪伴打卡，请反馈治疗情况并领取京豆激励。\\n同时，良好的饮食习惯是休养的最佳助力，在用药依从性养成的前3天，医生也为您准备了《中国居民膳食指南》上、中、下，请认真阅读并保持健康饮食习惯，期待您早日回归健康生活！\",\n" +
                "\t\t\t\"itemType\":4,\n" +
                "\t\t\t\"previewUrl\":\"\",\n" +
                "\t\t\t\"pcPreviewUrl\":\"\",\n" +
                "\t\t\t\"pcAnswerUrl\":\"\",\n" +
                "\t\t\t\"taskItemStatus\":3,\n" +
                "\t\t\t\"taskItemId\":1029078883526152,\n" +
                "\t\t\t\"viewAnswerUrl\":\"\",\n" +
                "\t\t\t\"itemName\":\"首诊【康复第一天】\",\n" +
                "\t\t\t\"taskGroupId\":1029078883526148,\n" +
                "\t\t\t\"sendToKindPeople\":1,\n" +
                "\t\t\t\"receiveRewardStatus\":1,\n" +
                "\t\t\t\"itemTypeNameForPatient\":\"医生留言\",\n" +
                "\t\t\t\"patientAnswerUrl\":\"\",\n" +
                "\t\t\t\"itemTypeName\":\"提醒事项\",\n" +
                "\t\t\t\"groupLevel\":2,\n" +
                "\t\t\t\"pcViewAnswerUrl\":\"\",\n" +
                "\t\t\t\"taskRewards\":[\n" +
                "\t\t\t\t{\n" +
                "\t\t\t\t\t\"rewardName\":\"京豆\",\n" +
                "\t\t\t\t\t\"rewardCount\":5,\n" +
                "\t\t\t\t\t\"rewardType\":1,\n" +
                "\t\t\t\t\t\"taskItemId\":1029078883526152,\n" +
                "\t\t\t\t\t\"receiveStatus\":1,\n" +
                "\t\t\t\t\t\"id\":1029078883534345,\n" +
                "\t\t\t\t\t\"rewardParam\":\"{\\\"jingDouBusinessId\\\":\\\"861601\\\",\\\"jingDouFirstGradeId\\\":\\\"10000\\\",\\\"jingDouKey\\\":\\\"3ca03835a3474b98ad146c4c0810a564\\\",\\\"jingDouSecondGradeId\\\":\\\"10013\\\",\\\"jingDouUserId\\\":\\\"671\\\"}\",\n" +
                "\t\t\t\t\t\"rewardProperty\":{\n" +
                "\t\t\t\t\t\t\"jingDouBusinessId\":\"861601\",\n" +
                "\t\t\t\t\t\t\"jingDouSecondGradeId\":\"10013\",\n" +
                "\t\t\t\t\t\t\"jingDouKey\":\"3ca03835a3474b98ad146c4c0810a564\",\n" +
                "\t\t\t\t\t\t\"jingDouFirstGradeId\":\"10000\",\n" +
                "\t\t\t\t\t\t\"jingDouUserId\":\"671\"\n" +
                "\t\t\t\t\t},\n" +
                "\t\t\t\t\t\"class\":\"com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardDTO\"\n" +
                "\t\t\t\t}\n" +
                "\t\t\t],\n" +
                "\t\t\t\"class\":\"com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemDTO\",\n" +
                "\t\t\t\"patientViewAnswerUrl\":\"\"\n" +
                "\t\t},\n" +
                "\t\t{\n" +
                "\t\t\t\"answerUrl\":\"https://hlc.m.jd.com/doctorArticle/?showHead=false&editable=false&id=1564593\",\n" +
                "\t\t\t\"itemSourceId\":1564593,\n" +
                "\t\t\t\"itemType\":3,\n" +
                "\t\t\t\"previewUrl\":\"https://hlc.m.jd.com/doctorArticle/?showHead=false&editable=false&id=1564593\",\n" +
                "\t\t\t\"pcPreviewUrl\":\"https://hlc.m.jd.com/doctorArticle/?showHead=false&editable=false&id=1564593\",\n" +
                "\t\t\t\"pcAnswerUrl\":\"https://hlc.m.jd.com/doctorArticle/?showHead=false&editable=false&id=1564593\",\n" +
                "\t\t\t\"taskItemStatus\":3,\n" +
                "\t\t\t\"taskItemId\":1029078883526153,\n" +
                "\t\t\t\"viewAnswerUrl\":\"https://hlc.m.jd.com/doctorArticle/?showHead=false&editable=false&id=1564593\",\n" +
                "\t\t\t\"itemName\":\"中国居民膳食指南2022（上）\",\n" +
                "\t\t\t\"taskGroupId\":1029078883526148,\n" +
                "\t\t\t\"sendToKindPeople\":1,\n" +
                "\t\t\t\"receiveRewardStatus\":1,\n" +
                "\t\t\t\"itemTypeNameForPatient\":\"科普讲堂\",\n" +
                "\t\t\t\"patientAnswerUrl\":\"https://hlc.m.jd.com/doctorArticle/?showHead=false&editable=false&id=1564593\",\n" +
                "\t\t\t\"itemTypeName\":\"患教文章\",\n" +
                "\t\t\t\"groupLevel\":2,\n" +
                "\t\t\t\"pcViewAnswerUrl\":\"https://hlc.m.jd.com/doctorArticle/?showHead=false&editable=false&id=1564593\",\n" +
                "\t\t\t\"taskRewards\":[\n" +
                "\t\t\t\t{\n" +
                "\t\t\t\t\t\"rewardName\":\"京豆\",\n" +
                "\t\t\t\t\t\"rewardCount\":20,\n" +
                "\t\t\t\t\t\"rewardType\":1,\n" +
                "\t\t\t\t\t\"taskItemId\":1029078883526153,\n" +
                "\t\t\t\t\t\"receiveStatus\":1,\n" +
                "\t\t\t\t\t\"id\":1029078883534346,\n" +
                "\t\t\t\t\t\"rewardParam\":\"{\\\"jingDouBusinessId\\\":\\\"861601\\\",\\\"jingDouFirstGradeId\\\":\\\"10000\\\",\\\"jingDouKey\\\":\\\"3ca03835a3474b98ad146c4c0810a564\\\",\\\"jingDouSecondGradeId\\\":\\\"10013\\\",\\\"jingDouUserId\\\":\\\"671\\\"}\",\n" +
                "\t\t\t\t\t\"rewardProperty\":{\n" +
                "\t\t\t\t\t\t\"jingDouBusinessId\":\"861601\",\n" +
                "\t\t\t\t\t\t\"jingDouSecondGradeId\":\"10013\",\n" +
                "\t\t\t\t\t\t\"jingDouKey\":\"3ca03835a3474b98ad146c4c0810a564\",\n" +
                "\t\t\t\t\t\t\"jingDouFirstGradeId\":\"10000\",\n" +
                "\t\t\t\t\t\t\"jingDouUserId\":\"671\"\n" +
                "\t\t\t\t\t},\n" +
                "\t\t\t\t\t\"class\":\"com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardDTO\"\n" +
                "\t\t\t\t}\n" +
                "\t\t\t],\n" +
                "\t\t\t\"class\":\"com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemDTO\",\n" +
                "\t\t\t\"patientViewAnswerUrl\":\"https://hlc.m.jd.com/doctorArticle/?showHead=false&editable=false&id=1564593\"\n" +
                "\t\t},\n" +
                "\t\t{\n" +
                "\t\t\t\"answerUrl\":\"https://scale.yiyaojd.com/Details?scaleId=57370463969280&appUnid=jd-health-scale&tenantUnid=500af9343f0148c6a9ac3dd03334c60b&userSourceId=jd_413b009136246&answerSheetId=63417961956354\",\n" +
                "\t\t\t\"itemSourceId\":57370463969280,\n" +
                "\t\t\t\"itemType\":1,\n" +
                "\t\t\t\"previewUrl\":\"https://scale.yiyaojd.com/ScalePreview?scaleId=57370463969280&appUnid=jd-health-scale&tenantUnid=500af9343f0148c6a9ac3dd03334c60b\",\n" +
                "\t\t\t\"pcPreviewUrl\":\"https://scale.jd.com/ScalePreview?scaleId=57370463969280&appUnid=jd-health-scale&tenantUnid=500af9343f0148c6a9ac3dd03334c60b\",\n" +
                "\t\t\t\"pcAnswerUrl\":\"https://scale.jd.com/Details?scaleId=57370463969280&appUnid=jd-health-scale&tenantUnid=500af9343f0148c6a9ac3dd03334c60b&userSourceId=jd_413b009136246&answerSheetId=63417961956354\",\n" +
                "\t\t\t\"taskItemStatus\":3,\n" +
                "\t\t\t\"taskItemId\":1029078883526154,\n" +
                "\t\t\t\"viewAnswerUrl\":\"https://scale.yiyaojd.com/ScaleResult?sheetId=63417961956354&appUnid=jd-health-scale&tenantUnid=500af9343f0148c6a9ac3dd03334c60b&userSourceId=jd_413b009136246\",\n" +
                "\t\t\t\"itemName\":\"用药效果评估\",\n" +
                "\t\t\t\"taskGroupId\":1029078883526148,\n" +
                "\t\t\t\"sendToKindPeople\":1,\n" +
                "\t\t\t\"receiveRewardStatus\":1,\n" +
                "\t\t\t\"itemTypeNameForPatient\":\"健康信息反馈\",\n" +
                "\t\t\t\"patientAnswerUrl\":\"https://scale.healthjd.com/Details?scaleId=57370463969280&appUnid=jd-health-scale&tenantUnid=500af9343f0148c6a9ac3dd03334c60b&userSourceId=jd_413b009136246&answerSheetId=63417961956354\",\n" +
                "\t\t\t\"itemTypeName\":\"量表\",\n" +
                "\t\t\t\"groupLevel\":2,\n" +
                "\t\t\t\"pcViewAnswerUrl\":\"https://scale.jd.com/ScaleResult?sheetId=63417961956354&appUnid=jd-health-scale&tenantUnid=500af9343f0148c6a9ac3dd03334c60b&userSourceId=jd_413b009136246\",\n" +
                "\t\t\t\"taskRewards\":[\n" +
                "\t\t\t\t{\n" +
                "\t\t\t\t\t\"rewardName\":\"京豆\",\n" +
                "\t\t\t\t\t\"rewardCount\":40,\n" +
                "\t\t\t\t\t\"rewardType\":1,\n" +
                "\t\t\t\t\t\"taskItemId\":1029078883526154,\n" +
                "\t\t\t\t\t\"receiveStatus\":1,\n" +
                "\t\t\t\t\t\"id\":1029078883534347,\n" +
                "\t\t\t\t\t\"rewardParam\":\"{\\\"jingDouBusinessId\\\":\\\"861601\\\",\\\"jingDouFirstGradeId\\\":\\\"10000\\\",\\\"jingDouKey\\\":\\\"3ca03835a3474b98ad146c4c0810a564\\\",\\\"jingDouSecondGradeId\\\":\\\"10013\\\",\\\"jingDouUserId\\\":\\\"671\\\"}\",\n" +
                "\t\t\t\t\t\"rewardProperty\":{\n" +
                "\t\t\t\t\t\t\"jingDouBusinessId\":\"861601\",\n" +
                "\t\t\t\t\t\t\"jingDouSecondGradeId\":\"10013\",\n" +
                "\t\t\t\t\t\t\"jingDouKey\":\"3ca03835a3474b98ad146c4c0810a564\",\n" +
                "\t\t\t\t\t\t\"jingDouFirstGradeId\":\"10000\",\n" +
                "\t\t\t\t\t\t\"jingDouUserId\":\"671\"\n" +
                "\t\t\t\t\t},\n" +
                "\t\t\t\t\t\"class\":\"com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardDTO\"\n" +
                "\t\t\t\t}\n" +
                "\t\t\t],\n" +
                "\t\t\t\"class\":\"com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemDTO\",\n" +
                "\t\t\t\"patientViewAnswerUrl\":\"https://scale.healthjd.com/ScaleResult?sheetId=63417961956354&appUnid=jd-health-scale&tenantUnid=500af9343f0148c6a9ac3dd03334c60b&userSourceId=jd_413b009136246\"\n" +
                "\t\t}\n" +
                "\t]";
        return JsonUtil.parseArray(s, SurveyTaskItemDTO.class);
    }

}