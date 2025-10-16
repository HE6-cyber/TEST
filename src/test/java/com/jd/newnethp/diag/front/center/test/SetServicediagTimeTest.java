package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.vega.script.SetServiceDiagTimeFass;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorServiceInfoConfig;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import java.util.HashMap;
import java.util.Map;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/6/9 13:02
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class SetServicediagTimeTest {

    @Test
    public void setServicediagTimeTest() throws Throwable{
        SetServiceDiagTimeFass fass = new SetServiceDiagTimeFass();

        //模拟分钟
        fass.setBinding(createBindingZero());
        Services runZero = (Services)fass.run();
        System.out.println("-----------------------------");
        Assert.assertNull(runZero.getServiceSceneTime());

        //模拟分钟
        fass.setBinding(createBindingMinute());
        Services run = (Services)fass.run();
        System.out.println("-----------------------------");
        Assert.assertEquals(run.getServiceSceneTime(),"15分钟");

        //模拟小时
        fass.setBinding(createBindingHour());
        Services runHour = (Services)fass.run();
        System.out.println("-----------------------------");
        Assert.assertEquals(runHour.getServiceSceneTime(),"2小时");

        //模拟小时+分钟
        fass.setBinding(createBindingHourMinute());
        Services runHourMinute = (Services)fass.run();
        System.out.println("-----------------------------");
        Assert.assertEquals(runHourMinute.getServiceSceneTime(),"2小时5分钟");
    }

    private Binding createBindingZero() {
        Map<String, Object> param = new HashMap<>();
        Binding binding = new Binding();
        binding.setVariable("param", param);

        param.put("doctorServiceInfoConfig", buildDoctorServiceInfoConfigZero());
        param.put("services", buildServices());
        param.put("serviceSceneKey", "2-0-basic");
        return binding;
    }

    private Binding createBindingMinute() {
        Map<String, Object> param = new HashMap<>();
        Binding binding = new Binding();
        binding.setVariable("param", param);

        param.put("doctorServiceInfoConfig", buildDoctorServiceInfoConfigMinute());
        param.put("services", buildServices());
        param.put("serviceSceneKey", "2-0-basic");
        return binding;
    }

    private Binding createBindingHour() {
        Map<String, Object> param = new HashMap<>();
        Binding binding = new Binding();
        binding.setVariable("param", param);

        param.put("doctorServiceInfoConfig", buildDoctorServiceInfoConfigHour());
        param.put("services", buildServices());
        param.put("serviceSceneKey", "2-0-basic");
        return binding;
    }
    private Binding createBindingHourMinute() {
        Map<String, Object> param = new HashMap<>();
        Binding binding = new Binding();
        binding.setVariable("param", param);

        param.put("doctorServiceInfoConfig", buildDoctorServiceInfoConfigMinuteHourMinute());
        param.put("services", buildServices());
        param.put("serviceSceneKey", "2-0-basic");
        return binding;
    }

    public DoctorServiceInfoConfig buildDoctorServiceInfoConfigZero(){
        String doctorServiceInfoConfigString = "{\n" +
                "    \"splitChar\":\"/\",\n" +
                "    \"icon\":\"https://img11.360buyimg.com/imagetools/jfs/t1/66106/29/22178/3633/63105d86E371547db/42bb3a7a4786436b.png\",\n" +
                "    \"name\":\"视频问诊\",\n" +
                "    \"name2\":\"视频咨询\",\n" +
                "    \"excludeSubList\":[\n" +
                "\n" +
                "    ],\n" +
                "    \"desc\":\"面对面沟通更直观\",\n" +
                "    \"priceDesc\":\"\",\n" +
                "    \"subListInfo\":{\n" +
                "        \"2-0-basic\":0\n" +
                "    },\n" +
                "    \"ext\":{\n" +
                "        \"activityName\":\"${activity.name}\",\n" +
                "        \"num\":\"剩${avtivity.num}个\"\n" +
                "    }\n" +
                "}";
        DoctorServiceInfoConfig doctorServiceInfoConfig = JsonUtil.parseObject(doctorServiceInfoConfigString, new TypeReference<DoctorServiceInfoConfig>() {});
        return doctorServiceInfoConfig;
    }
    public DoctorServiceInfoConfig buildDoctorServiceInfoConfigMinute(){
        String doctorServiceInfoConfigString = "{\n" +
                "    \"splitChar\":\"/\",\n" +
                "    \"icon\":\"https://img11.360buyimg.com/imagetools/jfs/t1/66106/29/22178/3633/63105d86E371547db/42bb3a7a4786436b.png\",\n" +
                "    \"name\":\"视频问诊\",\n" +
                "    \"name2\":\"视频咨询\",\n" +
                "    \"excludeSubList\":[\n" +
                "\n" +
                "    ],\n" +
                "    \"desc\":\"面对面沟通更直观\",\n" +
                "    \"priceDesc\":\"\",\n" +
                "    \"subListInfo\":{\n" +
                "        \"2-0-basic\":15\n" +
                "    },\n" +
                "    \"ext\":{\n" +
                "        \"activityName\":\"${activity.name}\",\n" +
                "        \"num\":\"剩${avtivity.num}个\"\n" +
                "    }\n" +
                "}";
        DoctorServiceInfoConfig doctorServiceInfoConfig = JsonUtil.parseObject(doctorServiceInfoConfigString, new TypeReference<DoctorServiceInfoConfig>() {});
        return doctorServiceInfoConfig;
    }


    public DoctorServiceInfoConfig buildDoctorServiceInfoConfigHour(){
        String doctorServiceInfoConfigString = "{\n" +
                "    \"splitChar\":\"/\",\n" +
                "    \"icon\":\"https://img11.360buyimg.com/imagetools/jfs/t1/66106/29/22178/3633/63105d86E371547db/42bb3a7a4786436b.png\",\n" +
                "    \"name\":\"视频问诊\",\n" +
                "    \"name2\":\"视频咨询\",\n" +
                "    \"excludeSubList\":[\n" +
                "\n" +
                "    ],\n" +
                "    \"desc\":\"面对面沟通更直观\",\n" +
                "    \"priceDesc\":\"\",\n" +
                "    \"subListInfo\":{\n" +
                "        \"2-0-basic\":120\n" +
                "    },\n" +
                "    \"ext\":{\n" +
                "        \"activityName\":\"${activity.name}\",\n" +
                "        \"num\":\"剩${avtivity.num}个\"\n" +
                "    }\n" +
                "}";
        DoctorServiceInfoConfig doctorServiceInfoConfig = JsonUtil.parseObject(doctorServiceInfoConfigString, new TypeReference<DoctorServiceInfoConfig>() {});
        return doctorServiceInfoConfig;
    }

    public DoctorServiceInfoConfig buildDoctorServiceInfoConfigMinuteHourMinute(){
        String doctorServiceInfoConfigString = "{\n" +
                "    \"splitChar\":\"/\",\n" +
                "    \"icon\":\"https://img11.360buyimg.com/imagetools/jfs/t1/66106/29/22178/3633/63105d86E371547db/42bb3a7a4786436b.png\",\n" +
                "    \"name\":\"视频问诊\",\n" +
                "    \"name2\":\"视频咨询\",\n" +
                "    \"excludeSubList\":[\n" +
                "\n" +
                "    ],\n" +
                "    \"desc\":\"面对面沟通更直观\",\n" +
                "    \"priceDesc\":\"\",\n" +
                "    \"subListInfo\":{\n" +
                "        \"2-0-basic\":125\n" +
                "    },\n" +
                "    \"ext\":{\n" +
                "        \"activityName\":\"${activity.name}\",\n" +
                "        \"num\":\"剩${avtivity.num}个\"\n" +
                "    }\n" +
                "}";
        DoctorServiceInfoConfig doctorServiceInfoConfig = JsonUtil.parseObject(doctorServiceInfoConfigString, new TypeReference<DoctorServiceInfoConfig>() {});
        return doctorServiceInfoConfig;
    }
    public Services buildServices(){
        String aa = "{\n" +
                "    \"businessTypeId\":0,\n" +
                "    \"currentPrice\":\"199\",\n" +
                "    \"desc\":\"面对面沟通更直观\",\n" +
                "    \"doctorId\":221310557653,\n" +
                "    \"doctorServiceType\":1,\n" +
                "    \"isJdVolunteer\":false,\n" +
                "    \"jdPrice\":\"199\",\n" +
                "    \"jdVolunteer\":false,\n" +
                "    \"mainSceneCode\":\"basic\",\n" +
                "    \"onSellStatus\":8,\n" +
                "    \"sceneCode\":\"basic\",\n" +
                "    \"serviceGroupId\":2,\n" +
                "    \"serviceTypeId\":2,\n" +
                "    \"serviceTypeName\":\"视频问诊\",\n" +
                "    \"skuId\":9572905,\n" +
                "    \"skuImg\":\"https://img11.360buyimg.com/imagetools/jfs/t1/66106/29/22178/3633/63105d86E371547db/42bb3a7a4786436b.png\",\n" +
                "    \"skuName\":\"黄玲娟 皮肤科 副主任医师 广西中医药大学第一附属医院\",\n" +
                "    \"sourceId\":1,\n" +
                "    \"sourceName\":\"京东\"\n" +
                "}";
        Services services = JsonUtil.parseObject(aa, new TypeReference<Services>() {});
        return services;
    }
}
