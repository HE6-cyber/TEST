package com.jd.newnethp.diag.front.center.personalcenteserviceimpl;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.dto.SurveyTaskDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.personalcente.impl.PersonalCenteServiceImpl;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskGroupPageQueryParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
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

import java.util.List;

/**
 * 方法
 * com.jd.newnethp.diag.front.center.service.patient.personalcente.impl.PersonalCenteServiceImpl#getSurveyPlanList(com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskGroupPageQueryParam)
 * 单测
 * @author chenweixu3
 * @date 2022/7/21 11:01 AM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class GetSurveyPlanList {

    @InjectMocks
    private PersonalCenteServiceImpl personalCenteServiceImpl;

    @Mock
    private SurveyPlanRpcService surveyPlanRpcService;

    @Mock
    private UserPrivacyExportRpc userPrivacyExportRpc;

    @Mock
    private DoctorSearchRpc doctorSearchRpc;

    @Test
    public void getSurveyPlanList(){
        // mock
        PowerMockito.when(surveyPlanRpcService.queryTaskGroupByPage(Mockito.any())).thenReturn(this.queryTaskGroupByPage());
        PowerMockito.when(userPrivacyExportRpc.getUserPrivacy(Mockito.any())).thenReturn(this.getUserPrivacy());
        PowerMockito.when(doctorSearchRpc.queryDoctorBaseInfoByDocId(Mockito.any(), Mockito.any())).thenReturn(this.queryDoctorBaseInfoByDocId());
        // param
        SurveyTaskGroupPageQueryParam param = new SurveyTaskGroupPageQueryParam();
        param.setUserPin("hahaha");
        // invoke
        List<SurveyTaskDTO> surveyPlanList = personalCenteServiceImpl.getSurveyPlanList(param);
        // assert
        Assert.assertNotNull(surveyPlanList);
        // print
        System.out.println("getSurveyPlanList -> " + JsonUtil.toJSONString(surveyPlanList));

        // 免费进行中：
        System.out.println("getSurveyPlanList.get(0) 免费进行中 -> " + JsonUtil.toJSONString(surveyPlanList.get(0)));
        // 按钮=[enterService]
        System.out.println("getSurveyPlanList.get(0) 免费进行中 -> 按钮 " + JsonUtil.toJSONString(surveyPlanList.get(0).getButtonList()));
        // 链接=enterServiceUrl=String.format("https://m.healthjd.com/s/followup/taskDetail?&taskGroupId=%s&channel=", .getTaskGroupId())
        System.out.println("getSurveyPlanList.get(0) 免费进行中 -> 链接 " + surveyPlanList.get(0).getExtendInfo().get("enterServiceUrl"));
        // 展示状态=1（进行中）
        System.out.println("getSurveyPlanList.get(0) 免费进行中 -> 状态 " + JsonUtil.toJSONString(surveyPlanList.get(0).getTaskStatus()));

        // 免费手动终止：
        System.out.println("getSurveyPlanList.get(1) 免费手动终止 -> " + JsonUtil.toJSONString(surveyPlanList.get(1)));
        // 按钮=[enterService]
        System.out.println("getSurveyPlanList.get(1) 免费手动终止 -> 按钮 " + JsonUtil.toJSONString(surveyPlanList.get(1).getButtonList()));
        // 链接=enterServiceUrl=String.format("https://m.healthjd.com/s/followup/taskDetail?&taskGroupId=%s&channel=", .getTaskGroupId())
        System.out.println("getSurveyPlanList.get(1) 免费手动终止 -> 链接 " + surveyPlanList.get(1).getExtendInfo().get("enterServiceUrl"));
        // 展示状态=3（已结束-手动终止）
        System.out.println("getSurveyPlanList.get(1) 免费手动终止 -> 状态 " + JsonUtil.toJSONString(surveyPlanList.get(1).getTaskStatus()));

        // 免费到期终止：
        System.out.println("getSurveyPlanList.get(2) 免费到期终止 -> " + JsonUtil.toJSONString(surveyPlanList.get(2)));
        // 按钮=[enterService]
        System.out.println("getSurveyPlanList.get(2) 免费到期终止 -> 按钮 " + JsonUtil.toJSONString(surveyPlanList.get(2).getButtonList()));
        // 链接=enterServiceUrl=String.format("https://m.healthjd.com/s/followup/taskDetail?&taskGroupId=%s&channel=", .getTaskGroupId())
        System.out.println("getSurveyPlanList.get(2) 免费到期终止 -> 链接 " + surveyPlanList.get(2).getExtendInfo().get("enterServiceUrl"));
        // 展示状态=2（已结束-服务到期）
        System.out.println("getSurveyPlanList.get(2) 免费到期终止 -> 状态 " + JsonUtil.toJSONString(surveyPlanList.get(2).getTaskStatus()));

        // 付费进行中：
        System.out.println("getSurveyPlanList.get(3) 付费进行中 -> " + JsonUtil.toJSONString(surveyPlanList.get(3)));
        // 按钮=[enterService]
        System.out.println("getSurveyPlanList.get(3) 付费进行中 -> 按钮 " + JsonUtil.toJSONString(surveyPlanList.get(3).getButtonList()));
        // 链接=enterServiceUrl=String.format("https://m.healthjd.com/s/followup/taskDetail?&taskGroupId=%s&channel=", .getTaskGroupId())
        System.out.println("getSurveyPlanList.get(3) 付费进行中 -> 链接 " + surveyPlanList.get(3).getExtendInfo().get("enterServiceUrl"));
        // 展示状态=1（进行中）
        System.out.println("getSurveyPlanList.get(3) 付费进行中 -> 状态 " + JsonUtil.toJSONString(surveyPlanList.get(3).getTaskStatus()));

        // 付费手动终止：
        System.out.println("getSurveyPlanList.get(4) 付费手动终止 -> " + JsonUtil.toJSONString(surveyPlanList.get(4)));
        // 按钮=[addAgain]
        System.out.println("getSurveyPlanList.get(4) 付费手动终止 -> 按钮 " + JsonUtil.toJSONString(surveyPlanList.get(4).getButtonList()));
        // 链接=addServiceAgainUrl=String.format("https://m.healthjd.com/s/followup/mainpage?doctorId=%d&templateId=%d&skuId=%d", originData.getDoctorId(), originData.getTemplatePlanId(), originData.getSkuId())
        System.out.println("getSurveyPlanList.get(4) 付费手动终止 -> 链接 " + surveyPlanList.get(4).getExtendInfo().get("addServiceAgainUrl"));
        // 展示状态=3（已结束-手动终止）
        System.out.println("getSurveyPlanList.get(4) 付费手动终止 -> 状态 " + JsonUtil.toJSONString(surveyPlanList.get(4).getTaskStatus()));

        // 付费到期终止：
        System.out.println("getSurveyPlanList.get(5) 付费到期终止 -> " + JsonUtil.toJSONString(surveyPlanList.get(5)));
        // 按钮=[feedback、addAgain]
        System.out.println("getSurveyPlanList.get(5) 付费到期终止 -> 按钮 " + JsonUtil.toJSONString(surveyPlanList.get(5).getButtonList()));
        // 链接=feedBackServiceUrl=https://pro.m.jd.com/mall/active/3PowYUJwLkBhLhg6WvNpyXWh6iTQ/index.html?babelChannel=ttt1&showhead=no
        System.out.println("getSurveyPlanList.get(5) 付费到期终止 -> 链接 " + surveyPlanList.get(5).getExtendInfo().get("feedBackServiceUrl"));
        // 链接=addServiceAgainUrl=String.format("https://m.healthjd.com/s/followup/mainpage?doctorId=%d&templateId=%d&skuId=%d", originData.getDoctorId(), originData.getTemplatePlanId(), originData.getSkuId())
        System.out.println("getSurveyPlanList.get(5) 付费到期终止 -> 链接 " + surveyPlanList.get(5).getExtendInfo().get("addServiceAgainUrl"));
        // 展示状态=2（已结束-服务到期）
        System.out.println("getSurveyPlanList.get(5) 付费到期终止 -> 状态 " + JsonUtil.toJSONString(surveyPlanList.get(5).getTaskStatus()));

    }

    private Pagination<SurveyTaskGroupDTO> queryTaskGroupByPage() {
        // mock主数据返回的随访列表需要以下类型数据
        // list.get(0) 免费进行中
        // list.get(1) 免费手动终止
        // list.get(2) 免费到期终止
        // list.get(3) 付费进行中
        // list.get(4) 付费手动终止
        // list.get(5) 付费到期终止
        String data = "[\n" +
                "    {\n" +
                "        \"freeType\":1,\n" +
                "        \"taskPhaseStatusForPatient\":1,\n" +
                "        \"surveySummaryStatus\":1,\n" +
                "        \"taskGroupStatus\":2,\n" +
                "        \"buyExpireDate\":1658764799000,\n" +
                "        \"completeItemCount\":1,\n" +
                "        \"containDoctorTask\":0,\n" +
                "        \"created\":1658397943000,\n" +
                "        \"doctorId\":302111980023,\n" +
                "        \"doctorLeaveMsg\":\"你好，根据你的情况，我为你制定了一份诊后健康管理计划，有相关问题都可以随时在线联系我，祝早日康复！\",\n" +
                "        \"doctorPin\":\"18001107812_p\",\n" +
                "        \"itemCount\":5,\n" +
                "        \"itemPhaseTotalCount\":1,\n" +
                "        \"patientAge\":31,\n" +
                "        \"patientBirthday\":662659200000,\n" +
                "        \"patientId\":12391121822073,\n" +
                "        \"patientName\":\"测试女\",\n" +
                "        \"patientSex\":2,\n" +
                "        \"rewardCounts\":[\n" +
                "            {\n" +
                "                \"maxRewardDesc\":\"3\",\n" +
                "                \"rewardCount\":3,\n" +
                "                \"rewardName\":\"沟通轮次\",\n" +
                "                \"rewardType\":3\n" +
                "            }\n" +
                "        ],\n" +
                "        \"taskDays\":1,\n" +
                "        \"taskExpectedEndTime\":1658419199000,\n" +
                "        \"taskGroupId\":956989617247106,\n" +
                "        \"taskGroupName\":\"部分可见0721-1\",\n" +
                "        \"taskStartPoint\":1,\n" +
                "        \"taskStartTime\":1658397943000,\n" +
                "        \"templatePlanId\":956766654063368\n" +
                "    },\n" +
                "    {\n" +
                "        \"freeType\":1,\n" +
                "        \"taskPhaseStatusForPatient\":2,\n" +
                "        \"surveyStopStatus\":2,\n" +
                "        \"surveySummaryStatus\":1,\n" +
                "        \"taskGroupStatus\":4,\n" +
                "        \"buyExpireDate\":1658764799000,\n" +
                "        \"completeItemCount\":1,\n" +
                "        \"containDoctorTask\":0,\n" +
                "        \"created\":1658397943000,\n" +
                "        \"doctorId\":302111980023,\n" +
                "        \"doctorLeaveMsg\":\"你好，根据你的情况，我为你制定了一份诊后健康管理计划，有相关问题都可以随时在线联系我，祝早日康复！\",\n" +
                "        \"doctorPin\":\"18001107812_p\",\n" +
                "        \"itemCount\":5,\n" +
                "        \"itemPhaseTotalCount\":1,\n" +
                "        \"patientAge\":31,\n" +
                "        \"patientBirthday\":662659200000,\n" +
                "        \"patientId\":12391121822073,\n" +
                "        \"patientName\":\"测试女\",\n" +
                "        \"patientSex\":2,\n" +
                "        \"rewardCounts\":[\n" +
                "            {\n" +
                "                \"maxRewardDesc\":\"3\",\n" +
                "                \"rewardCount\":3,\n" +
                "                \"rewardName\":\"沟通轮次\",\n" +
                "                \"rewardType\":3\n" +
                "            }\n" +
                "        ],\n" +
                "        \"taskDays\":1,\n" +
                "        \"taskExpectedEndTime\":1658419199000,\n" +
                "        \"taskGroupId\":956989617247106,\n" +
                "        \"taskGroupName\":\"部分可见0721-1\",\n" +
                "        \"taskStartPoint\":1,\n" +
                "        \"taskStartTime\":1658397943000,\n" +
                "        \"templatePlanId\":956766654063368\n" +
                "    },\n" +
                "    {\n" +
                "        \"freeType\":1,\n" +
                "        \"taskPhaseStatusForPatient\":2,\n" +
                "        \"surveyStopStatus\":3,\n" +
                "        \"surveySummaryStatus\":1,\n" +
                "        \"taskGroupStatus\":4,\n" +
                "        \"buyExpireDate\":1658764799000,\n" +
                "        \"completeItemCount\":1,\n" +
                "        \"containDoctorTask\":0,\n" +
                "        \"created\":1658397943000,\n" +
                "        \"doctorId\":302111980023,\n" +
                "        \"doctorLeaveMsg\":\"你好，根据你的情况，我为你制定了一份诊后健康管理计划，有相关问题都可以随时在线联系我，祝早日康复！\",\n" +
                "        \"doctorPin\":\"18001107812_p\",\n" +
                "        \"itemCount\":5,\n" +
                "        \"itemPhaseTotalCount\":1,\n" +
                "        \"patientAge\":31,\n" +
                "        \"patientBirthday\":662659200000,\n" +
                "        \"patientId\":12391121822073,\n" +
                "        \"patientName\":\"测试女\",\n" +
                "        \"patientSex\":2,\n" +
                "        \"rewardCounts\":[\n" +
                "            {\n" +
                "                \"maxRewardDesc\":\"3\",\n" +
                "                \"rewardCount\":3,\n" +
                "                \"rewardName\":\"沟通轮次\",\n" +
                "                \"rewardType\":3\n" +
                "            }\n" +
                "        ],\n" +
                "        \"taskDays\":1,\n" +
                "        \"taskExpectedEndTime\":1658419199000,\n" +
                "        \"taskGroupId\":956989617247106,\n" +
                "        \"taskGroupName\":\"部分可见0721-1\",\n" +
                "        \"taskStartPoint\":1,\n" +
                "        \"taskStartTime\":1658397943000,\n" +
                "        \"templatePlanId\":956766654063368\n" +
                "    },\n" +
                "    {\n" +
                "        \"freeType\":2,\n" +
                "        \"taskPhaseStatusForPatient\":1,\n" +
                "        \"skuId\":9627839,\n" +
                "        \"skuPrice\":0.1,\n" +
                "        \"surveySummaryStatus\":1,\n" +
                "        \"taskGroupStatus\":2,\n" +
                "        \"buyExpireDate\":1658764799000,\n" +
                "        \"completeItemCount\":1,\n" +
                "        \"containDoctorTask\":0,\n" +
                "        \"created\":1658397943000,\n" +
                "        \"doctorId\":302111980023,\n" +
                "        \"doctorLeaveMsg\":\"你好，根据你的情况，我为你制定了一份诊后健康管理计划，有相关问题都可以随时在线联系我，祝早日康复！\",\n" +
                "        \"doctorPin\":\"18001107812_p\",\n" +
                "        \"itemCount\":5,\n" +
                "        \"itemPhaseTotalCount\":1,\n" +
                "        \"patientAge\":31,\n" +
                "        \"patientBirthday\":662659200000,\n" +
                "        \"patientId\":12391121822073,\n" +
                "        \"patientName\":\"测试女\",\n" +
                "        \"patientSex\":2,\n" +
                "        \"rewardCounts\":[\n" +
                "            {\n" +
                "                \"maxRewardDesc\":\"3\",\n" +
                "                \"rewardCount\":3,\n" +
                "                \"rewardName\":\"沟通轮次\",\n" +
                "                \"rewardType\":3\n" +
                "            }\n" +
                "        ],\n" +
                "        \"taskDays\":1,\n" +
                "        \"taskExpectedEndTime\":1658419199000,\n" +
                "        \"taskGroupId\":956989617247106,\n" +
                "        \"taskGroupName\":\"部分可见0721-1\",\n" +
                "        \"taskStartPoint\":1,\n" +
                "        \"taskStartTime\":1658397943000,\n" +
                "        \"templatePlanId\":956766654063368\n" +
                "    },\n" +
                "    {\n" +
                "        \"freeType\":2,\n" +
                "        \"taskPhaseStatusForPatient\":2,\n" +
                "        \"skuId\":9627839,\n" +
                "        \"skuPrice\":0.1,\n" +
                "        \"surveyStopStatus\":2,\n" +
                "        \"surveySummaryStatus\":1,\n" +
                "        \"taskGroupStatus\":4,\n" +
                "        \"buyExpireDate\":1658764799000,\n" +
                "        \"completeItemCount\":1,\n" +
                "        \"containDoctorTask\":0,\n" +
                "        \"created\":1658397943000,\n" +
                "        \"doctorId\":302111980023,\n" +
                "        \"doctorLeaveMsg\":\"你好，根据你的情况，我为你制定了一份诊后健康管理计划，有相关问题都可以随时在线联系我，祝早日康复！\",\n" +
                "        \"doctorPin\":\"18001107812_p\",\n" +
                "        \"itemCount\":5,\n" +
                "        \"itemPhaseTotalCount\":1,\n" +
                "        \"patientAge\":31,\n" +
                "        \"patientBirthday\":662659200000,\n" +
                "        \"patientId\":12391121822073,\n" +
                "        \"patientName\":\"测试女\",\n" +
                "        \"patientSex\":2,\n" +
                "        \"rewardCounts\":[\n" +
                "            {\n" +
                "                \"maxRewardDesc\":\"3\",\n" +
                "                \"rewardCount\":3,\n" +
                "                \"rewardName\":\"沟通轮次\",\n" +
                "                \"rewardType\":3\n" +
                "            }\n" +
                "        ],\n" +
                "        \"taskDays\":1,\n" +
                "        \"taskExpectedEndTime\":1658419199000,\n" +
                "        \"taskGroupId\":956989617247106,\n" +
                "        \"taskGroupName\":\"部分可见0721-1\",\n" +
                "        \"taskStartPoint\":1,\n" +
                "        \"taskStartTime\":1658397943000,\n" +
                "        \"templatePlanId\":956766654063368\n" +
                "    },\n" +
                "    {\n" +
                "        \"freeType\":2,\n" +
                "        \"taskPhaseStatusForPatient\":2,\n" +
                "        \"skuId\":9627839,\n" +
                "        \"skuPrice\":0.1,\n" +
                "        \"surveyStopStatus\":3,\n" +
                "        \"surveySummaryStatus\":1,\n" +
                "        \"taskGroupStatus\":4,\n" +
                "        \"buyExpireDate\":1658764799000,\n" +
                "        \"completeItemCount\":1,\n" +
                "        \"containDoctorTask\":0,\n" +
                "        \"created\":1658397943000,\n" +
                "        \"doctorId\":302111980023,\n" +
                "        \"doctorLeaveMsg\":\"你好，根据你的情况，我为你制定了一份诊后健康管理计划，有相关问题都可以随时在线联系我，祝早日康复！\",\n" +
                "        \"doctorPin\":\"18001107812_p\",\n" +
                "        \"itemCount\":5,\n" +
                "        \"itemPhaseTotalCount\":1,\n" +
                "        \"patientAge\":31,\n" +
                "        \"patientBirthday\":662659200000,\n" +
                "        \"patientId\":12391121822073,\n" +
                "        \"patientName\":\"测试女\",\n" +
                "        \"patientSex\":2,\n" +
                "        \"rewardCounts\":[\n" +
                "            {\n" +
                "                \"maxRewardDesc\":\"3\",\n" +
                "                \"rewardCount\":3,\n" +
                "                \"rewardName\":\"沟通轮次\",\n" +
                "                \"rewardType\":3\n" +
                "            }\n" +
                "        ],\n" +
                "        \"taskDays\":1,\n" +
                "        \"taskExpectedEndTime\":1658419199000,\n" +
                "        \"taskGroupId\":956989617247106,\n" +
                "        \"taskGroupName\":\"部分可见0721-1\",\n" +
                "        \"taskStartPoint\":1,\n" +
                "        \"taskStartTime\":1658397943000,\n" +
                "        \"templatePlanId\":956766654063368\n" +
                "    }\n" +
                "]";
        Pagination pagination = new Pagination();
        pagination.setPageNo(1);
        pagination.setPageSize(10);
        pagination.setTotalCount(100);
        pagination.setData(JsonUtil.parseObject(data, new TypeReference<List<SurveyTaskGroupDTO>>(){}));
        return pagination;
    }

    private Boolean getUserPrivacy() {
        return true;
    }

    private DoctorBaseInfoClientDTO queryDoctorBaseInfoByDocId() {
        DoctorBaseInfoClientDTO dto = new DoctorBaseInfoClientDTO();
        dto.setDocName("ceshi");
        dto.setDoctorTitleName("ceshi");
        dto.setSecondDepartName("ceshi");
        return dto;
    }

}