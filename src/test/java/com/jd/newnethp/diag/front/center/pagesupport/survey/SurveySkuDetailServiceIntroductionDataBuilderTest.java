package com.jd.newnethp.diag.front.center.pagesupport.survey;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.builder.SurveySkuDetailServiceIntroductionDataBuilder;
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
 * 随访spu页-服务介绍测试类
 * @author chenweixu3
 * @date 2022/10/31 10:41 AM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class SurveySkuDetailServiceIntroductionDataBuilderTest {

    @InjectMocks
    private SurveySkuDetailServiceIntroductionDataBuilder surveySkuDetailServiceIntroductionDataBuilder;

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
        System.out.println(JsonUtil.toJSONString(surveySkuDetailServiceIntroductionDataBuilder.buildModeData(map, config)));
    }

    private JSONObject getConfig(int type) {
        String newConf = "{\n" +
                "    \"title\": \"服务介绍\",\n" +
                "    \"serviceContentItems\": [\n" +
                "      {\n" +
                "        \"img\": \"\",\n" +
                "        \"sort\": 1,\n" +
                "        \"type\": \"img_s1\",\n" +
                "        \"children\": []\n" +
                "      },\n" +
                "      {\n" +
                "        \"img\": \"\",\n" +
                "        \"sort\": 2,\n" +
                "        \"type\": \"img_s2\",\n" +
                "        \"item\": \"为您定制的%s天康复指导\",\n" +
                "        \"itemArr\": [\n" +
                "          {\n" +
                "            \"index\": 0,\n" +
                "            \"content\": \"为您定制的\",\n" +
                "            \"style\": \"commonText\"\n" +
                "          },\n" +
                "          {\n" +
                "            \"index\": 1,\n" +
                "            \"content\": \"${taskDays}\",\n" +
                "            \"style\": \"numberText\"\n" +
                "          },\n" +
                "          {\n" +
                "            \"index\": 2,\n" +
                "            \"content\": \"天康复方案\",\n" +
                "            \"style\": \"commonText\"\n" +
                "          }\n" +
                "        ],\n" +
                "        \"desc\": \"%s天%s次指导 共%s项任务 每天领取专属奖励\",\n" +
                "        \"children\": [\n" +
                "          {\n" +
                "            \"item\": \"%s轮次问诊\",\n" +
                "            \"itemArr\": [\n" +
                "              {\n" +
                "                \"index\": 0,\n" +
                "                \"content\": \"${communicateProject}\",\n" +
                "                \"style\": \"numberText\"\n" +
                "              },\n" +
                "              {\n" +
                "                \"index\": 1,\n" +
                "                \"content\": \"轮次问诊\",\n" +
                "                \"style\": \"commonText\"\n" +
                "              }\n" +
                "            ],\n" +
                "            \"desc\": \"康复指导期间与医生随时沟通\",\n" +
                "            \"type\": \"basicRewards\",\n" +
                "            \"sort\": 2\n" +
                "          },\n" +
                "          {\n" +
                "            \"img\": \"\",\n" +
                "            \"item\": \"医生主动康复指导%s次\",\n" +
                "            \"itemArr\": [\n" +
                "              {\n" +
                "                \"index\": 0,\n" +
                "                \"content\": \"医生主动康复指导\",\n" +
                "                \"style\": \"commonText\"\n" +
                "              },\n" +
                "              {\n" +
                "                \"index\": 1,\n" +
                "                \"content\": \"${guideCount}\",\n" +
                "                \"style\": \"numberText\"\n" +
                "              },\n" +
                "              {\n" +
                "                \"index\": 2,\n" +
                "                \"content\": \"次\",\n" +
                "                \"style\": \"commonText\"\n" +
                "              }\n" +
                "            ],\n" +
                "            \"sort\": 3,\n" +
                "            \"type\": \"taskPool\",\n" +
                "            \"maxSize\": 4,\n" +
                "            \"children\": {\n" +
                "              \"task_789\": {\n" +
                "                \"sort\": 1,\n" +
                "                \"img\": \"https://img13.360buyimg.com/imagetools/jfs/t1/33414/18/16856/3961/63325cffE5ca4bb80/0f0cb56562a268d1.png\",\n" +
                "                \"item\": \"健康数据上传\",\n" +
                "                \"count\": 0,\n" +
                "                \"unit\": \"次\",\n" +
                "                \"desc\": \"设备数据上传，定期监测健康情况\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {},\n" +
                "                \"remark\": \"包含硬件任务、数据上传、运动计步\"\n" +
                "              },\n" +
                "              \"task_7891011\": {\n" +
                "                \"sort\": 1,\n" +
                "                \"img\": \"https://img13.360buyimg.com/imagetools/jfs/t1/33414/18/16856/3961/63325cffE5ca4bb80/0f0cb56562a268d1.png\",\n" +
                "                \"item\": \"健康数据上传\",\n" +
                "                \"count\": 0,\n" +
                "                \"unit\": \"次\",\n" +
                "                \"desc\": \"设备数据上传，定期监测健康情况\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {},\n" +
                "                \"remark\": \"包含硬件任务、数据上传、运动计步、临床辅助检查、实验室检查\"\n" +
                "              },\n" +
                "              \"task_888\": {\n" +
                "                \"sort\": 2,\n" +
                "                \"img\": \"https://img13.360buyimg.com/imagetools/jfs/t1/33414/18/16856/3961/63325cffE5ca4bb80/0f0cb56562a268d1.png\",\n" +
                "                \"item\": \"健康反馈\",\n" +
                "                \"count\": 0,\n" +
                "                \"unit\": \"次\",\n" +
                "                \"desc\": \"定期记录症状变化，方便医生评估康复进展\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {},\n" +
                "                \"remark\": \"包含问诊表、量表、CRF表\"\n" +
                "              },\n" +
                "              \"task_3\": {\n" +
                "                \"sort\": 3,\n" +
                "                \"img\": \"https://img10.360buyimg.com/imagetools/jfs/t1/65288/17/22098/3679/63325d26Ec6a4cfab/1e5a779e90146475.png\",\n" +
                "                \"item\": \"疾病科普\",\n" +
                "                \"count\": 0,\n" +
                "                \"unit\": \"篇\",\n" +
                "                \"desc\": \"掌握疾病知识，走出误区，科学康复不焦虑\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {},\n" +
                "                \"remark\": \"患教文章\"\n" +
                "              },\n" +
                "              \"task_4\": {\n" +
                "                \"sort\": 4,\n" +
                "                \"img\": \"https://img13.360buyimg.com/imagetools/jfs/t1/170360/3/30222/7083/63325cffE8d7ee457/7f794bd5c877d661.png\",\n" +
                "                \"item\": \"医嘱提醒\",\n" +
                "                \"count\": 0,\n" +
                "                \"unit\": \"次\",\n" +
                "                \"desc\": \"了解疾病注意事项，遵医嘱更快更好康复\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {},\n" +
                "                \"remark\": \"提醒\"\n" +
                "              },\n" +
                "              \"task_5\": {\n" +
                "                \"sort\": 5,\n" +
                "                \"img\": \"https://img11.360buyimg.com/imagetools/jfs/t1/171509/37/30466/3389/63325cffEa4729642/672793bf59e88d78.png\",\n" +
                "                \"item\": \"病情回访\",\n" +
                "                \"count\": 0,\n" +
                "                \"unit\": \"次\",\n" +
                "                \"desc\": \"医生电话回访，密切跟踪康复状况\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {},\n" +
                "                \"remark\": \"doctorTypeCount  医生任务数量大于0\"\n" +
                "              },\n" +
                "              \"task_0\": {\n" +
                "                \"sort\": 6,\n" +
                "                \"img\": \"https://img11.360buyimg.com/imagetools/jfs/t1/171509/37/30466/3389/63325cffEa4729642/672793bf59e88d78.png\",\n" +
                "                \"item\": \"康复总结\",\n" +
                "                \"unit\": \"次\",\n" +
                "                \"count\": 1,\n" +
                "                \"desc\": \"康复指导结束后，医生会进行总结或干预建议\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {},\n" +
                "                \"remark\": \"并不是一个真的任务类型\"\n" +
                "              }\n" +
                "            }\n" +
                "          }\n" +
                "        ]\n" +
                "      }\n" +
                "    ]\n" +
                "  }";
        String oldConf = "{\n" +
                "    \"title\": \"服务介绍\",\n" +
                "    \"serviceContentItems\": [\n" +
                "      {\n" +
                "        \"img\": \"\",\n" +
                "        \"sort\": 1,\n" +
                "        \"type\": \"img_s1\",\n" +
                "        \"children\": []\n" +
                "      },\n" +
                "      {\n" +
                "        \"img\": \"\",\n" +
                "        \"sort\": 2,\n" +
                "        \"type\": \"img_s2\",\n" +
                "        \"item\": \"为您定制的随访计划\",\n" +
                "        \"desc\": \"%s天%s次指导 共%s项任务 每天领取专属奖励\",\n" +
                "        \"children\": [\n" +
                "          {\n" +
                "            \"img\": \"\",\n" +
                "            \"item\": \"完成任务 领取您的专属奖励\",\n" +
                "            \"sort\": 2,\n" +
                "            \"type\": \"taskPool\",\n" +
                "            \"maxSize\": 4,\n" +
                "            \"children\": {\n" +
                "              \"task_789\": {\n" +
                "                \"sort\": 1,\n" +
                "                \"img\": \"https://img13.360buyimg.com/imagetools/jfs/t1/33414/18/16856/3961/63325cffE5ca4bb80/0f0cb56562a268d1.png\",\n" +
                "                \"item\": \"健康数据上传\",\n" +
                "                \"count\": 0,\n" +
                "                \"unit\": \"次\",\n" +
                "                \"desc\": \"设备数据上传，定期监测健康情况\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {},\n" +
                "                \"remark\": \"包含硬件任务、数据上传、运动计步\"\n" +
                "              },\n" +
                "              \"task_7891011\": {\n" +
                "                \"sort\": 1,\n" +
                "                \"img\": \"https://img13.360buyimg.com/imagetools/jfs/t1/33414/18/16856/3961/63325cffE5ca4bb80/0f0cb56562a268d1.png\",\n" +
                "                \"item\": \"健康数据上传\",\n" +
                "                \"count\": 0,\n" +
                "                \"unit\": \"次\",\n" +
                "                \"desc\": \"设备数据上传，定期监测健康情况\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {},\n" +
                "                \"remark\": \"包含硬件任务、数据上传、运动计步、临床辅助检查、实验室检查\"\n" +
                "              },\n" +
                "              \"task_888\": {\n" +
                "                \"sort\": 2,\n" +
                "                \"img\": \"https://img13.360buyimg.com/imagetools/jfs/t1/33414/18/16856/3961/63325cffE5ca4bb80/0f0cb56562a268d1.png\",\n" +
                "                \"item\": \"健康信息反馈\",\n" +
                "                \"count\": 0,\n" +
                "                \"unit\": \"次\",\n" +
                "                \"desc\": \"定期打卡，记录症状变化，及时反馈病情\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {},\n" +
                "                \"remark\": \"包含问诊表、量表、CRF表\"\n" +
                "              },\n" +
                "              \"task_3\": {\n" +
                "                \"sort\": 3,\n" +
                "                \"img\": \"https://img10.360buyimg.com/imagetools/jfs/t1/65288/17/22098/3679/63325d26Ec6a4cfab/1e5a779e90146475.png\",\n" +
                "                \"item\": \"疾病必备知识\",\n" +
                "                \"count\": 0,\n" +
                "                \"unit\": \"篇\",\n" +
                "                \"desc\": \"掌握疾病知识，走出误区，科学康复不焦虑\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {},\n" +
                "                \"remark\": \"患教文章\"\n" +
                "              },\n" +
                "              \"task_4\": {\n" +
                "                \"sort\": 4,\n" +
                "                \"img\": \"https://img13.360buyimg.com/imagetools/jfs/t1/170360/3/30222/7083/63325cffE8d7ee457/7f794bd5c877d661.png\",\n" +
                "                \"item\": \"医生留言提醒\",\n" +
                "                \"count\": 0,\n" +
                "                \"unit\": \"次\",\n" +
                "                \"desc\": \"与主治医生保持联系，了解疾病注意事项\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {},\n" +
                "                \"remark\": \"提醒\"\n" +
                "              },\n" +
                "              \"task_5\": {\n" +
                "                \"sort\": 5,\n" +
                "                \"img\": \"https://img11.360buyimg.com/imagetools/jfs/t1/171509/37/30466/3389/63325cffEa4729642/672793bf59e88d78.png\",\n" +
                "                \"item\": \"医生病情回访\",\n" +
                "                \"count\": 0,\n" +
                "                \"unit\": \"次\",\n" +
                "                \"desc\": \"医生电话回访，密切跟踪康复状况\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {},\n" +
                "                \"remark\": \"doctorTypeCount  医生任务数量大于0\"\n" +
                "              },\n" +
                "              \"task_0\": {\n" +
                "                \"sort\": 6,\n" +
                "                \"img\": \"https://img11.360buyimg.com/imagetools/jfs/t1/171509/37/30466/3389/63325cffEa4729642/672793bf59e88d78.png\",\n" +
                "                \"item\": \"随访小结\",\n" +
                "                \"unit\": \"次\",\n" +
                "                \"count\": 1,\n" +
                "                \"desc\": \"随访结束，医生给予随访总结或干预建议\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {},\n" +
                "                \"remark\": \"并不是一个真的任务类型\"\n" +
                "              }\n" +
                "            }\n" +
                "          },\n" +
                "          {\n" +
                "            \"item\": \"专属健康奖励\",\n" +
                "            \"type\": \"rewardPool\",\n" +
                "            \"sort\": 3,\n" +
                "            \"children\": {\n" +
                "              \"reward_3\": {\n" +
                "                \"sort\": 3,\n" +
                "                \"img\": \"https://img10.360buyimg.com/imagetools/jfs/t1/2309/22/19857/3155/632ebee0E6a0edd95/26456e7c5ba89813.png\",\n" +
                "                \"item\": \"问诊轮次x%s\",\n" +
                "                \"desc\": \"复诊专享免费问诊\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {\n" +
                "                  \"title\": \"问诊沟通轮次\",\n" +
                "                  \"content\": \"问诊沟通为图文问诊，且为复诊专享，需在问诊结束后开始使用，医生回复一次，即为一轮次。\",\n" +
                "                  \"buttonContent\": \"我知道了\"\n" +
                "                }\n" +
                "              },\n" +
                "              \"reward_2\": {\n" +
                "                \"sort\": 2,\n" +
                "                \"img\": \"https://img11.360buyimg.com/imagetools/jfs/t1/10546/32/19964/3166/632ebee1E92324ab4/df293bec62b90458.png\",\n" +
                "                \"item\": \"优惠券x%s\",\n" +
                "                \"desc\": \"最高可享%s优惠\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {}\n" +
                "              },\n" +
                "              \"reward_1\": {\n" +
                "                \"sort\": 1,\n" +
                "                \"img\": \"https://img14.360buyimg.com/imagetools/jfs/t1/99456/36/25800/3344/632ebee1Ec03a00d1/e02d7aa5b62898a2.png\",\n" +
                "                \"item\": \"京豆x%s\",\n" +
                "                \"desc\": \"购物可抵扣现金\",\n" +
                "                \"children\": [],\n" +
                "                \"ext\": {\n" +
                "                  \"title\": \"京豆\",\n" +
                "                  \"content\": \"可用于支付京东网站订单（投资性金银、收藏品和部分虚拟产品等不支持京豆支付的产品除外），在消费时100京豆可抵1元现金使用，京豆支付不得超过每笔订单结算金额的50%。可在京东app-我的-京豆 查看京豆收支明细，使用范围依据京豆使用规则。\",\n" +
                "                  \"buttonContent\": \"我知道了\"\n" +
                "                }\n" +
                "              }\n" +
                "            }\n" +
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