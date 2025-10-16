package com.jd.newnethp.diag.front.center.pagesupport.survey;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.ServiceDetailResDTO;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.builder.SurveySkuDetailServicePreviewDataBuilder;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskDateGroupDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDateGroupDTO;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 随访spu页-服务预览测试类
 * @author chenweixu3
 * @date 2022/10/31 10:41 AM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class SurveySkuDetailServicePreviewDataBuilderTest {

    @InjectMocks
    private SurveySkuDetailServicePreviewDataBuilder surveySkuDetailServicePreviewDataBuilder;

    @Test
    public void surveySkuDetailServiceHeaderDataBuilderMode1() throws ParseException {
        // param
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE, 1);
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_SURVEY_TEMPLATE_DATA_GROUP, queryTemplateItem());
        JSONObject config = getConfig();
        // invoke
        ServiceDetailResDTO serviceDetailResDTO = surveySkuDetailServicePreviewDataBuilder.buildModeData(paramMap, config);
        // assert
        Assert.assertNotNull(serviceDetailResDTO);
        // print
        System.out.println("serviceDetailResDTO -> " + JsonUtil.toJSONString(serviceDetailResDTO));
    }

    @Test
    public void surveySkuDetailServiceHeaderDataBuilderMode2() throws ParseException {
        // param
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE, 2);
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_SURVEY_TASK_DATA_GROUP, queryTaskDateGroupByPage());
        JSONObject config = getConfig();
        // invoke
        ServiceDetailResDTO serviceDetailResDTO = surveySkuDetailServicePreviewDataBuilder.buildModeData(paramMap, config);
        // assert
        Assert.assertNotNull(serviceDetailResDTO);
        // print
        System.out.println("serviceDetailResDTO -> " + JsonUtil.toJSONString(serviceDetailResDTO));
    }

    private JSONObject getConfig() {
        String s = "{\n" +
                "    \"title\": \"计划目录\",\n" +
                "    \"task_1\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/128687/6/30998/1136/632c2e74E1265b264/3f19eba5bc4c048f.png\",\n" +
                "      \"itemTitle\": \"健康信息反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"填写并提交完成，可获得\"\n" +
                "    },\n" +
                "    \"task_2\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/7066/14/20152/1020/632c2e73E5c780a2f/102ed4f6d32b8e6c.png\",\n" +
                "      \"itemTitle\": \"健康信息反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"填写并提交完成，可获得\"\n" +
                "    },\n" +
                "    \"task_3\": {\n" +
                "      \"itemImg\": \"https://img11.360buyimg.com/imagetools/jfs/t1/195224/25/28420/760/632c2e73Eec5842c6/4bfec302baa9542a.png\",\n" +
                "      \"itemTitle\": \"科普讲堂：\\\"%s\\\"\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"学习完成，可获得\"\n" +
                "    },\n" +
                "    \"task_4\": {\n" +
                "      \"itemImg\": \"https://img13.360buyimg.com/imagetools/jfs/t1/209791/4/26451/926/632c2e73Ee491e4b4/1d99a1eefbebfdd1.png\",\n" +
                "      \"itemTitle\": \"医生留言\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"查看后，可获得\"\n" +
                "    },\n" +
                "    \"task_4_401\": {\n" +
                "      \"itemImg\": \"https://img13.360buyimg.com/imagetools/jfs/t1/209791/4/26451/926/632c2e73Ee491e4b4/1d99a1eefbebfdd1.png\",\n" +
                "      \"itemTitle\": \"医生留言\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"查看后，可获得\"\n" +
                "    },\n" +
                "    \"task_4_402\": {\n" +
                "      \"itemImg\": \"https://img13.360buyimg.com/imagetools/jfs/t1/209791/4/26451/926/632c2e73Ee491e4b4/1d99a1eefbebfdd1.png\",\n" +
                "      \"itemTitle\": \"医生留言\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"查看后，可获得\"\n" +
                "    },\n" +
                "    \"task_666\": {\n" +
                "      \"itemImg\": \"https://img13.360buyimg.com/imagetools/jfs/t1/209791/4/26451/926/632c2e73Ee491e4b4/1d99a1eefbebfdd1.png\",\n" +
                "      \"itemTitle\": \"电话回访\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"\"\n" +
                "    },\n" +
                "    \"task_6\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/7066/14/20152/1020/632c2e73E5c780a2f/102ed4f6d32b8e6c.png\",\n" +
                "      \"itemTitle\": \"CRF表\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"填写并提交完成，可获得\"\n" +
                "    },\n" +
                "    \"task_7_701\": {\n" +
                "      \"itemImg\": \"https://img13.360buyimg.com/imagetools/jfs/t1/87740/9/32992/558/636b4b0eE17865c3d/6ce0a67db359389a.png\",\n" +
                "      \"itemTitle\": \"设备绑定：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"绑定成功，可获得\"\n" +
                "    },\n" +
                "    \"task_8_801\": {\n" +
                "      \"itemImg\": \"https://img11.360buyimg.com/imagetools/jfs/t1/51896/35/22274/773/636b4b0eE70d35686/4c691b228f238ae5.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_8_802\": {\n" +
                "      \"itemImg\": \"https://img11.360buyimg.com/imagetools/jfs/t1/51896/35/22274/773/636b4b0eE70d35686/4c691b228f238ae5.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_8_803\": {\n" +
                "      \"itemImg\": \"https://img11.360buyimg.com/imagetools/jfs/t1/51896/35/22274/773/636b4b0eE70d35686/4c691b228f238ae5.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_8_804\": {\n" +
                "      \"itemImg\": \"https://img11.360buyimg.com/imagetools/jfs/t1/51896/35/22274/773/636b4b0eE70d35686/4c691b228f238ae5.png\",\n" +
                "      \"itemTitle\": \"健康信息反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成上传，可获得\"\n" +
                "    },\n" +
                "    \"task_8_805\": {\n" +
                "      \"itemImg\": \"https://img11.360buyimg.com/imagetools/jfs/t1/51896/35/22274/773/636b4b0eE70d35686/4c691b228f238ae5.png\",\n" +
                "      \"itemTitle\": \"健康打卡：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成打卡，可获得\"\n" +
                "    },\n" +
                "    \"task_8_806\": {\n" +
                "      \"itemImg\": \"https://img11.360buyimg.com/imagetools/jfs/t1/51896/35/22274/773/636b4b0eE70d35686/4c691b228f238ae5.png\",\n" +
                "      \"itemTitle\": \"健康打卡：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成打卡，可获得\"\n" +
                "    },\n" +
                "    \"task_9_901\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_10_1001\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_10_1002\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_10_1003\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_10_1004\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_10_1005\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_10_1006\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1101\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1102\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1103\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1104\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1105\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1106\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1107\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1108\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1109\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1110\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1111\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1112\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1113\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1114\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1115\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1116\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1117\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"task_11_1118\": {\n" +
                "      \"itemImg\": \"https://img10.360buyimg.com/imagetools/jfs/t1/77196/18/23655/1266/636b4b0eE2cf06229/c660e862700e6d3d.png\",\n" +
                "      \"itemTitle\": \"健康数据反馈：%s\",\n" +
                "      \"itemDesc\": \"\",\n" +
                "      \"itemAward\": \"\",\n" +
                "      \"itemAwardDesc\": \"完成数据上报，可获得\"\n" +
                "    },\n" +
                "    \"rewardConf\": {\n" +
                "      \"reward_1\": \"京豆x%s\",\n" +
                "      \"reward_2\": \"优惠券x%s\",\n" +
                "      \"reward_3\": \"免费沟通轮次x%s\"\n" +
                "    }\n" +
                "  }";
        return JsonUtil.parseObject(s);
    }

    private Pagination<SurveyTemplateDateGroupDTO> queryTemplateItem() {
        String s = "";
        SurveyTemplateDateGroupDTO surveyTemplateDateGroupDTO = JsonUtil.parseObject(s, SurveyTemplateDateGroupDTO.class);
        List<SurveyTemplateDateGroupDTO> list = new ArrayList<>();
        list.add(surveyTemplateDateGroupDTO);
        Pagination pagination = new Pagination();
        pagination.setData(list);
        pagination.setPageNo(1);
        pagination.setPageSize(3);
        return pagination;
    }

    private Pagination<SurveyTaskDateGroupDTO> queryTaskDateGroupByPage() {
        String s1 = "{\"dateGroupName\":\"0天\",\"dateGroupTime\":1667145600000,\"groupLevel\":1,\"itemCount\":1,\"sendToKindPeople\":1,\"taskGroupId\":1029108272506248,\"taskItems\":[{\"answerUrl\":\"\",\"groupLevel\":1,\"itemContent\":\"您好，您已经购买了全职医生的随访服务包，本次服务包包含5回合追问包一个，您点击阅读后即可领取，推荐您在服用药物7天后收到复诊提醒时使用（也可在发生不适时随时使用），即可与医生沟通，沟通时请一次性清晰的描述您的服药情况，病情进展，节约沟通轮次。当对话框下方出现‘去问诊’的卡片时，代表医生为在班状态，此时沟通更快捷\",\"itemName\":\"权益领取\",\"itemSourceId\":0,\"itemType\":4,\"itemTypeName\":\"提醒事项\",\"itemTypeNameForPatient\":\"医生留言\",\"patientAnswerUrl\":\"\",\"patientViewAnswerUrl\":\"\",\"pcAnswerUrl\":\"\",\"pcPreviewUrl\":\"\",\"pcViewAnswerUrl\":\"\",\"previewUrl\":\"\",\"receiveRewardStatus\":2,\"sendToKindPeople\":1,\"taskGroupId\":1029108272506248,\"taskItemId\":1029108272506250,\"taskItemStatus\":0,\"taskRewards\":[{\"id\":1029108272506253,\"rewardCount\":5,\"rewardName\":\"沟通轮次\",\"rewardType\":3,\"taskItemId\":1029108272506250}],\"toolSecondType\":401,\"viewAnswerUrl\":\"\"}],\"taskStartPoint\":1,\"taskStatus\":0,\"timeDays\":0,\"timeUnit\":4,\"timeValue\":0}";
        String s2 = "{\"dateGroupName\":\"7天\",\"dateGroupTime\":1667750400000,\"groupLevel\":2,\"itemCount\":1,\"sendToKindPeople\":1,\"taskGroupId\":1029108272506248,\"taskItems\":[{\"answerUrl\":\"\",\"groupLevel\":2,\"itemContent\":\"您好，我是您的随访医生。您本次用药已经一段时间了，用药是否有效果，病情是否有好转？还有哪些疑问。领取追问服务，我会为您评估当前病情，并调整后续针对措施方案。\",\"itemName\":\"常规用药随访\",\"itemSourceId\":0,\"itemType\":4,\"itemTypeName\":\"提醒事项\",\"itemTypeNameForPatient\":\"医生留言\",\"patientAnswerUrl\":\"\",\"patientViewAnswerUrl\":\"\",\"pcAnswerUrl\":\"\",\"pcPreviewUrl\":\"\",\"pcViewAnswerUrl\":\"\",\"previewUrl\":\"\",\"receiveRewardStatus\":2,\"sendToKindPeople\":1,\"taskGroupId\":1029108272506248,\"taskItemId\":1029108272506252,\"taskItemStatus\":0,\"taskRewards\":[],\"toolSecondType\":401,\"viewAnswerUrl\":\"\"}],\"taskStartPoint\":1,\"taskStatus\":0,\"timeDays\":7,\"timeUnit\":4,\"timeValue\":7}";
        SurveyTaskDateGroupDTO surveyTaskDateGroupDTO1 = JsonUtil.parseObject(s1, SurveyTaskDateGroupDTO.class);
        SurveyTaskDateGroupDTO surveyTaskDateGroupDTO2 = JsonUtil.parseObject(s2, SurveyTaskDateGroupDTO.class);
        List<SurveyTaskDateGroupDTO> list = new ArrayList<>();
        list.add(surveyTaskDateGroupDTO1);
        list.add(surveyTaskDateGroupDTO2);
        Pagination pagination = new Pagination();
        pagination.setData(list);
        pagination.setPageNo(1);
        pagination.setPageSize(3);
        return pagination;
    }

}