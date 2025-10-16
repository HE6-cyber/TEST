package com.jd.newnethp.diag.front.center.pagesupport.survey;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.BusinessConfig;
import com.jd.newnethp.diag.front.center.common.domain.JsonObjectConfig;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayHandle;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.PageDisplaySurveyTaskGroupInit;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.diag.review.center.export.dto.FollowUpPackageDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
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
import java.util.Map;

/**
 * 随访spu页-服务预览测试类
 * @author chenweixu3
 * @date 2022/10/31 10:41 AM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class PageDisplaySurveyTaskGroupInitTest {

    @InjectMocks
    private PageDisplaySurveyTaskGroupInit pageDisplaySurveyTaskGroupInit;
    @Mock
    private SurveyPlanRpcService surveyPlanRpcService;
    @Mock
    private RightsPackageExportRpc rightsPackageExportRpc;
    @Mock
    private PageDisplayHandle pageDisplayHandle;
    @Mock
    private JimRedisService jimRedisService;

    @Test
    public void initData() throws ParseException {
        PowerMockito.when(surveyPlanRpcService.queryTaskGroupBySourceOrderId(Mockito.any())).thenReturn(this.queryTaskGroupBySourceOrderId());
        PowerMockito.when(surveyPlanRpcService.queryTaskGroup(Mockito.any())).thenReturn(this.queryTaskGroup());
        PowerMockito.when(rightsPackageExportRpc.getFollowUpPackageRestInfo(Mockito.any())).thenReturn(this.getFollowUpPackageRestInfo());
        PowerMockito.when(pageDisplayHandle.getSupplementConfig(Mockito.any())).thenReturn(this.getSupplementConfig());
        PowerMockito.when(jimRedisService.get(Mockito.any())).thenReturn("true");
        PageDisplayContext pageDisplayContext = new PageDisplayContext();
        Map<String,Object> contextParam = new HashMap<>();
        pageDisplayContext.setContextParam(contextParam);
        pageDisplayContext.put("taskGroupId", 1L);
        // TODO 使用大于0的diagId模拟新的带有基础奖励的数据；小于0的diagId是不包含基础奖励的数据，用于回归兼容性；
        pageDisplayContext.put("diagId", -1L);
        pageDisplayContext.put("tenantType", "JD8888");
        pageDisplaySurveyTaskGroupInit.initData(pageDisplayContext);
        // TODO 关注结果中的 rewardCount 和 receiveCount 是否兼容新业务逻辑（基础奖励+任务奖励）
        System.out.println(JsonUtil.toJSONString(JsonUtil.parseObject(JsonUtil.toJSONString(pageDisplayContext.getContextParam().get("surveyTaskGroup"))).get("rewardCounts")));
    }

    private SurveyTaskGroupDTO queryTaskGroupBySourceOrderId() {
        String s = "{\"buyExpireDate\":1685375999000,\"completeItemCount\":0,\"containDoctorTask\":0,\"contentSlotImages\":[{\"imgUrl\":\"\",\"tag\":\"s1\"},{\"imgUrl\":\"\",\"tag\":\"s2\"}],\"created\":1685015937000,\"doctorId\":321012321203,\"doctorLeaveMsg\":\"你好，根据你的情况，我为你制定了一份诊后健康管理计划，有相关问题都可以随时在线联系我，祝早日康复！\",\"doctorPin\":\"1ord\",\"freeType\":2,\"hasReward\":1,\"headerImgUrl\":\"\",\"itemCount\":13,\"itemCounts\":[{\"doctorTypeCount\":0,\"itemType\":4,\"typeCount\":13,\"userTypeCount\":13}],\"itemPhaseTotalCount\":9,\"patientAge\":0,\"patientBirthday\":1681056000000,\"patientId\":12686161897562,\"patientName\":\"测试\",\"patientSex\":2,\"rewardCounts\":[{\"maxRewardDesc\":\"65\",\"rewardCount\":65,\"rewardName\":\"京豆\",\"rewardType\":1},{\"maxRewardDesc\":\"12\",\"rewardCount\":12,\"rewardName\":\"沟通轮次\",\"rewardType\":3}],\"sid\":\"dyf2-7d3db8e8c28656cf720e6c682ea19b09\",\"skuId\":100041196109,\"skuPrice\":1.00,\"skuType\":1,\"taskDays\":360,\"taskExpectedEndTime\":1716134399000,\"taskGroupId\":1175044233005442,\"taskGroupName\":\"【近视管理1年随访服务】\",\"taskGroupStatus\":0,\"taskPhaseStatus\":0,\"taskPhaseStatusForDoctor\":0,\"taskPhaseStatusForPatient\":1,\"taskRewards\":[{\"id\":1175044233406866,\"rewardBelongType\":2,\"rewardCount\":5,\"rewardParam\":\"{\\\"expiredTime\\\":30}\",\"rewardType\":3}],\"taskStartPoint\":3,\"taskStartTime\":1685015938000,\"templatePlanId\":1136054373455621}";
        return JsonUtil.parseObject(s, new TypeReference<SurveyTaskGroupDTO>(){});
    }

    private SurveyTaskGroupDTO queryTaskGroup() {
        String s = "{\"buyExpireDate\":1685462399000,\"completeItemCount\":0,\"containDoctorTask\":0,\"contentSlotImages\":[{\"imgUrl\":\"\",\"tag\":\"s1\"},{\"imgUrl\":\"\",\"tag\":\"s2\"}],\"created\":1685082074000,\"doctorId\":321012321203,\"doctorLeaveMsg\":\"测试123\",\"doctorPin\":\"1ord\",\"doctorVoiceMsgSeconds\":3,\"doctorVoiceMsgUrl\":\"https://storage.yiyaojd.com/jdstorage/com.jd.nethp.chat.voice/surey.voice/227639959c940d704486233371d75130.amr?Expires=3832565719&AccessKey=oIKsdkWCwjjB7QVk&Signature=Pev%2Bgwl4v2lsYg0foGcvbuMgbl4%3D\",\"freeType\":2,\"hasReward\":1,\"headerImgUrl\":\"\",\"itemCount\":13,\"itemCounts\":[{\"doctorTypeCount\":0,\"itemType\":4,\"typeCount\":13,\"userTypeCount\":13}],\"itemPhaseTotalCount\":9,\"patientAge\":0,\"patientBirthday\":1681056000000,\"patientId\":12686161897562,\"patientName\":\"测试\",\"patientSex\":2,\"pcDoctorVoiceMsgUrl\":\"https://storage.jd.com/com.jd.nethp.chat.voice/surey.voice/227639959c940d704486233371d75130.amr?Expires=3832565719&AccessKey=oIKsdkWCwjjB7QVk&Signature=Pev%2Bgwl4v2lsYg0foGcvbuMgbl4%3D\",\"rewardCounts\":[{\"maxRewardDesc\":\"65\",\"rewardCount\":65,\"rewardName\":\"京豆\",\"rewardType\":1},{\"maxRewardDesc\":\"12\",\"rewardCount\":12,\"rewardName\":\"沟通轮次\",\"rewardType\":3}],\"sid\":\"dyf2-7d3db8e8c28656cf720e6c682ea19b09\",\"skuId\":100041196109,\"skuPrice\":1.00,\"skuType\":1,\"surveySummaryStatus\":1,\"taskDays\":360,\"taskExpectedEndTime\":1716220799000,\"taskGroupId\":1175586018273543,\"taskGroupName\":\"【近视管理1年随访服务】\",\"taskGroupStatus\":0,\"taskPhaseStatus\":0,\"taskPhaseStatusForDoctor\":0,\"taskPhaseStatusForPatient\":1,\"taskRewards\":[],\"taskStartPoint\":3,\"taskStartTime\":1685082074000,\"templatePlanId\":1136054373455621}";
        return JsonUtil.parseObject(s, new TypeReference<SurveyTaskGroupDTO>(){});
    }

    private FollowUpPackageDTO getFollowUpPackageRestInfo() {
        String s = "{\"followUpPackageLastMid\":296339321,\"followUpPackageLastReplyRole\":\"p\",\"followUpPackageNum\":1,\"followUpPackageType\":2}";
        return JsonUtil.parseObject(s, new TypeReference<FollowUpPackageDTO>(){});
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

}