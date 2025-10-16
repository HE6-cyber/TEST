package com.jd.newnethp.diag.front.center.pagesupport.survey;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.builder.SurveySkuDetailServiceHeaderDataBuilder;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;

/**
 * 随访spu页-头部信息测试类
 * @author chenweixu3
 * @date 2022/10/31 10:40 AM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class SurveySkuDetailServiceHeaderDataBuilderTest {

    @InjectMocks
    private SurveySkuDetailServiceHeaderDataBuilder surveySkuDetailServiceHeaderDataBuilder;

    @Test
    public void surveySkuDetailServiceHeaderDataBuilderMode1() throws ParseException {
        // TODO 传入1代表使用新配置；传入2代表使用老配置，用于回归兼容性；
        JSONObject config = getConfig(2);
        Map<String, Object> map = new HashMap<>();
        // TODO 传入1代表使用sku默认进入；传入2代表使用task模式进入；两种模式均需测试。
        map.put(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE, 2);
        String template = "{\"businessLine\":1,\"containDoctorTask\":0,\"contentSlotImages\":[{\"imgUrl\":\"\",\"tag\":\"s1\"},{\"imgUrl\":\"\",\"tag\":\"s2\"}],\"doctorLeaveMsg\":\"你好，根据你的情况，我为你制定了一份诊后健康管理计划，有相关问题都可以随时在线联系我，祝早日康复！\",\"endDelayDays\":0,\"firstDepartmentId\":2,\"firstDepartmentName\":\"眼科\",\"hasReward\":1,\"headerImgUrl\":\"\",\"id\":17923,\"itemCounts\":[{\"doctorTypeCount\":0,\"itemType\":4,\"typeCount\":13,\"userTypeCount\":13}],\"itemPhaseTotalCount\":9,\"parentTemplateId\":0,\"planStandard\":3,\"rewardCounts\":[{\"maxRewardDesc\":\"65\",\"rewardCount\":65,\"rewardName\":\"京豆\",\"rewardType\":1},{\"maxRewardDesc\":\"12\",\"rewardCount\":12,\"rewardName\":\"沟通轮次\",\"rewardType\":3}],\"rewardExpireType\":1,\"rewardSendType\":1,\"secondDepartmentId\":7300216,\"secondDepartmentName\":\"眼科\",\"skuId\":100041196109,\"skuPrice\":1.00,\"surveySummaryStatus\":1,\"taskDays\":360,\"templateId\":1136054373455621,\"templateName\":\"【近视管理1年随访服务】\",\"templateRewards\":[{\"rewardBelongType\":2,\"rewardCount\":5,\"rewardParam\":\"{\\\"expiredTime\\\":30}\",\"rewardType\":3,\"templateId\":1136054373455621}],\"tenantType\":\"JD8888\",\"totalUseCount\":12,\"visibleType\":3}";
        SurveyTemplateDTO surveyTemplateDTO = JsonUtil.parseObject(template, new TypeReference<SurveyTemplateDTO>() {});
        map.put(SurveyPlanSkuConstants.KEYWORD_SURVEY_TEMPLATE, surveyTemplateDTO);
        String group = "{\"buyExpireDate\":1685375999000,\"completeItemCount\":0,\"containDoctorTask\":0,\"contentSlotImages\":[{\"imgUrl\":\"\",\"tag\":\"s1\"},{\"imgUrl\":\"\",\"tag\":\"s2\"}],\"created\":1685015937000,\"doctorId\":321012321203,\"doctorLeaveMsg\":\"你好，根据你的情况，我为你制定了一份诊后健康管理计划，有相关问题都可以随时在线联系我，祝早日康复！\",\"doctorPin\":\"1ord\",\"freeType\":2,\"hasReward\":1,\"headerImgUrl\":\"\",\"itemCount\":13,\"itemCounts\":[{\"doctorTypeCount\":0,\"itemType\":4,\"typeCount\":13,\"userTypeCount\":13}],\"itemPhaseTotalCount\":9,\"patientAge\":0,\"patientBirthday\":1681056000000,\"patientId\":12686161897562,\"patientName\":\"测试\",\"patientSex\":2,\"rewardCounts\":[{\"maxRewardDesc\":\"65\",\"rewardCount\":65,\"rewardName\":\"京豆\",\"rewardType\":1},{\"maxRewardDesc\":\"12\",\"rewardCount\":12,\"rewardName\":\"沟通轮次\",\"rewardType\":3}],\"sid\":\"dyf2-7d3db8e8c28656cf720e6c682ea19b09\",\"skuId\":100041196109,\"skuPrice\":1.00,\"skuType\":1,\"taskDays\":360,\"taskExpectedEndTime\":1716134399000,\"taskGroupId\":1175044233005442,\"taskGroupName\":\"【近视管理1年随访服务】\",\"taskGroupStatus\":0,\"taskPhaseStatus\":0,\"taskPhaseStatusForDoctor\":0,\"taskPhaseStatusForPatient\":1,\"taskRewards\":[{\"id\":1175044233406866,\"rewardBelongType\":2,\"rewardCount\":5,\"rewardParam\":\"{\\\"expiredTime\\\":30}\",\"rewardType\":3}],\"taskStartPoint\":3,\"taskStartTime\":1685015938000,\"templatePlanId\":1136054373455621}";
        SurveyTaskGroupDTO surveyTaskGroupDTO = JsonUtil.parseObject(group, new TypeReference<SurveyTaskGroupDTO>() {});
        map.put(SurveyPlanSkuConstants.KEYWORD_SURVEY_TASK_GROUP, surveyTaskGroupDTO);
        System.out.println(JsonUtil.toJSONString(surveySkuDetailServiceHeaderDataBuilder.buildModeData(map, config)));
    }

    private JSONObject getConfig(int type) {
        String newConf = "{\n" +
                "    \"title\": \"\",\n" +
                "    \"children\": [\n" +
                "      {\n" +
                "        \"item\": \"%s天康复方案\",\n" +
                "        \"type\": \"guidePlan\",\n" +
                "        \"img\": \"\",\n" +
                "        \"sort\": 1,\n" +
                "        \"children\": [\n" +
                "          {\n" +
                "            \"item\": \"与医生随时沟通\",\n" +
                "            \"count\": 0,\n" +
                "            \"unit\": \"轮次\",\n" +
                "            \"desc\": \"沟通轮次\",\n" +
                "            \"img\": \"\",\n" +
                "            \"type\": \"communicateProject\",\n" +
                "            \"sort\": 1\n" +
                "          },\n" +
                "          {\n" +
                "            \"item\": \"医生主动康复指导\",\n" +
                "            \"count\": 0,\n" +
                "            \"unit\": \"次\",\n" +
                "            \"desc\": \"指导次数\",\n" +
                "            \"img\": \"\",\n" +
                "            \"type\": \"guideCount\",\n" +
                "            \"sort\": 2\n" +
                "          }\n" +
                "        ]\n" +
                "      },\n" +
                "      {\n" +
                "        \"item\": \"完成所有康复方案可得以下额外奖励\",\n" +
                "        \"type\": \"finishReward\",\n" +
                "        \"sort\": 2,\n" +
                "        \"children\": [\n" +
                "          {\n" +
                "            \"item\": \"京豆x%s\",\n" +
                "            \"img\": \"https://img12.360buyimg.com/imagetools/jfs/t1/112688/25/31465/2152/632c2e73E598a3526/6a5210402da85464.png\",\n" +
                "            \"type\": \"reward_1\",\n" +
                "            \"sort\": 1\n" +
                "          },\n" +
                "          {\n" +
                "            \"item\": \"问诊轮次x%s\",\n" +
                "            \"img\": \"https://img10.360buyimg.com/imagetools/jfs/t1/59914/32/21532/1943/632c2e73Ec514aa27/bd8210ae77c855db.png\",\n" +
                "            \"type\": \"reward_3\",\n" +
                "            \"sort\": 2\n" +
                "          },\n" +
                "          {\n" +
                "            \"item\": \"优惠券x%s\",\n" +
                "            \"img\": \"https://img13.360buyimg.com/imagetools/jfs/t1/104774/19/33090/1935/632c2e73Eebe001df/717c3fb52d73c738.png\",\n" +
                "            \"type\": \"reward_2\",\n" +
                "            \"sort\": 3\n" +
                "          }\n" +
                "        ]\n" +
                "      }\n" +
                "    ]\n" +
                "  }";
        String oldConf = "{\n" +
                "    \"title\": \"\",\n" +
                "    \"children\": [\n" +
                "      {\n" +
                "        \"item\": \"指导计划安排\",\n" +
                "        \"type\": \"guidePlan\",\n" +
                "        \"img\": \"\",\n" +
                "        \"sort\": 1,\n" +
                "        \"children\": [\n" +
                "          {\n" +
                "            \"item\": \"康复计划\",\n" +
                "            \"count\": 0,\n" +
                "            \"unit\": \"天\",\n" +
                "            \"desc\": \"专属定制计划\",\n" +
                "            \"img\": \"\",\n" +
                "            \"type\": \"recurePlan\",\n" +
                "            \"sort\": 1\n" +
                "          },\n" +
                "          {\n" +
                "            \"item\": \"计划项目\",\n" +
                "            \"count\": 0,\n" +
                "            \"unit\": \"项\",\n" +
                "            \"desc\": \"多种任务计划\",\n" +
                "            \"img\": \"\",\n" +
                "            \"type\": \"planProject\",\n" +
                "            \"sort\": 2\n" +
                "          }\n" +
                "        ]\n" +
                "      },\n" +
                "      {\n" +
                "        \"item\": \"完成计划可得以下奖励\",\n" +
                "        \"type\": \"finishReward\",\n" +
                "        \"sort\": 2,\n" +
                "        \"children\": [\n" +
                "          {\n" +
                "            \"item\": \"京豆x%s\",\n" +
                "            \"img\": \"https://img12.360buyimg.com/imagetools/jfs/t1/112688/25/31465/2152/632c2e73E598a3526/6a5210402da85464.png\",\n" +
                "            \"type\": \"reward_1\",\n" +
                "            \"sort\": 1\n" +
                "          },\n" +
                "          {\n" +
                "            \"item\": \"问诊轮次x%s\",\n" +
                "            \"img\": \"https://img10.360buyimg.com/imagetools/jfs/t1/59914/32/21532/1943/632c2e73Ec514aa27/bd8210ae77c855db.png\",\n" +
                "            \"type\": \"reward_3\",\n" +
                "            \"sort\": 2\n" +
                "          },\n" +
                "          {\n" +
                "            \"item\": \"优惠券x%s\",\n" +
                "            \"img\": \"https://img13.360buyimg.com/imagetools/jfs/t1/104774/19/33090/1935/632c2e73Eebe001df/717c3fb52d73c738.png\",\n" +
                "            \"type\": \"reward_2\",\n" +
                "            \"sort\": 3\n" +
                "          }\n" +
                "        ]\n" +
                "      }\n" +
                "    ]\n" +
                "  }";
        if (type == 1) {
            return JsonUtil.parseObject(newConf);
        } else {
            return JsonUtil.parseObject(oldConf);
        }
    }

}