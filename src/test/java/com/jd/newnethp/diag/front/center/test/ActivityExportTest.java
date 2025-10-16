package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.ActivityDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.ActivityItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.impl.SpringActivityServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.ActivityCheckRuleService;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.activitycheckruleserviceimpl.HaveDoctorImpl;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.activitycheckruleserviceimpl.IsInActivityTimeImpl;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.activitycheckruleserviceimpl.WhetherParticipatesImpl;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiseaseDescDTO;
import com.jd.newnethp.trade.center.export.core.dto.PicInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.PictureDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/8/15 11:12
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ActivityExportTest {
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private Map<String, ActivityCheckRuleService> activityRoute;

    @Mock
    private HaveDoctorImpl haveDoctorImpl;
    @Mock
    private WhetherParticipatesImpl whetherParticipatesImpl;
    @Mock
    private IsInActivityTimeImpl isInActivityTimeImpl;
    @Mock
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Mock
    private JimRedisService jimRedisService;
    @Mock
    private DoctorSearchRpc doctorSearchRpc;

    @InjectMocks
    private IsInActivityTimeImpl isInActivityTimeImpl1;
    @InjectMocks
    private WhetherParticipatesImpl whetherParticipatesImpl1;
    @InjectMocks
    private HaveDoctorImpl haveDoctorImpl1;
    @InjectMocks
    private SpringActivityServiceImpl springActivityServiceImpl;

    public static void main(String[] args) {
        Map param = new HashMap();
        param.put("pin", "彭德满");
        Map bodyParam = new HashMap();
        bodyParam.put("scriptScene", "AddDiseaseDesc");
        bodyParam.put("diagId", 2213812038539352L);
        DiseaseDescDTO diseaseDescDTO = new DiseaseDescDTO();
        diseaseDescDTO.setDiseaseDesc("测试疾病描述");
        diseaseDescDTO.setCreateTime(1682322023810L);
        List<PicInfoDTO> picInfoDTOList = new ArrayList<>();
        PicInfoDTO picInfoDTO = new PicInfoDTO();
        picInfoDTO.setPicKey("123456");
        PictureDTO originalPicInfoDTO = new PictureDTO();
        originalPicInfoDTO.setOriginalUrl("http://img1");
        originalPicInfoDTO.setCompressUrl("http://img2");
        originalPicInfoDTO.setPicHigh(10);
        originalPicInfoDTO.setPicWide(5);
        picInfoDTO.setOriginalPicInfoDTO(originalPicInfoDTO);
        PictureDTO smallPicInfoDTO = new PictureDTO();
        smallPicInfoDTO.setOriginalUrl("http://img3");
        smallPicInfoDTO.setCompressUrl("http://img4");
        smallPicInfoDTO.setPicHigh(10);
        smallPicInfoDTO.setPicWide(5);
        picInfoDTO.setSmallPicInfoDTO(smallPicInfoDTO);
        picInfoDTOList.add(picInfoDTO);
        diseaseDescDTO.setPicInfoDTOList(picInfoDTOList);
        bodyParam.put("diseaseDescDTO", diseaseDescDTO);
        param.put("body", bodyParam);

        System.out.println(JsonUtil.toJSONString(param));
    }

    @Test
    public void getActivity(){

        PowerMockito.when(duccUtil.getStringConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(this.getDuccConfig());
        PowerMockito.when(activityRoute.get("isHaveDoctor")).thenReturn(haveDoctorImpl);
        PowerMockito.when(activityRoute.get("whetherParticipates")).thenReturn(whetherParticipatesImpl);
        PowerMockito.when(activityRoute.get("isInActivityTime")).thenReturn(isInActivityTimeImpl);
        PowerMockito.when(haveDoctorImpl.checkRule(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(false);
        PowerMockito.when(whetherParticipatesImpl.checkRule(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        PowerMockito.when(isInActivityTimeImpl.checkRule(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(false);

        ActivityItemDTO activity = springActivityServiceImpl.getActivity("24234");
        System.out.println(activity.getActiveStateDTO().getActiveStatus());
        Assert.assertTrue(activity.getActiveStateDTO().getActiveStatus()==1);
    }

    @Test
    public void IsInActivityTimeImpl(){
        //活动总配置
        ActivityDTO activityDTO = JsonUtil.parseObject(getDuccConfig(), ActivityDTO.class);
        //活动项配置
        Map<String, ActivityItemDTO> activityItem = activityDTO.getActivityItem();
        Boolean isInActivityTime = isInActivityTimeImpl1.checkRule("", activityDTO, activityItem.get("isInActivityTime"));
        Assert.assertTrue(isInActivityTime);
    }

    @Test
    public void whetherParticipatesImpl(){
        PowerMockito.when(userOperateMarkExportRpc.isRead(Mockito.any())).thenReturn(true);
        //活动总配置
        ActivityDTO activityDTO = JsonUtil.parseObject(getDuccConfig(), ActivityDTO.class);
        //活动项配置
        Map<String, ActivityItemDTO> activityItem = activityDTO.getActivityItem();
        Boolean isInActivityTime = whetherParticipatesImpl1.checkRule("", activityDTO, activityItem.get("whetherParticipates"));
        Assert.assertTrue(!isInActivityTime);
    }

    @Test
    public void isHaveDoctorImpl(){
        //模拟大数据没有推送数据  返回 false
//        PowerMockito.when(jimRedisService.get(Mockito.any())).thenReturn("");
        //模拟大数据推送le数据
        PowerMockito.when(jimRedisService.get(Mockito.any())).thenReturn("295811834465&217931482875499");

        //模拟没医生  返回 false
//        PowerMockito.when(doctorSearchRpc.queryDoctorInfoByDoctorIdListEs(Mockito.any())).thenReturn(null);
        //模拟有医生  返回 true
        PowerMockito.when(doctorSearchRpc.queryDoctorInfoByDoctorIdListEs(Mockito.any())).thenReturn(getDoctorInfoClientDTOS());

        //活动总配置
        ActivityDTO activityDTO = JsonUtil.parseObject(getDuccConfig(), ActivityDTO.class);
        //活动项配置
        Map<String, ActivityItemDTO> activityItem = activityDTO.getActivityItem();
        Boolean isInActivityTime = haveDoctorImpl1.checkRule("", activityDTO, activityItem.get("whetherParticipates"));
        Assert.assertTrue(isInActivityTime);
    }

    public List<DoctorInfoClientDTO> getDoctorInfoClientDTOS(){
        List<DoctorInfoClientDTO> doctorInfoClientDTOS = new ArrayList<>();
        DoctorInfoClientDTO aa = new DoctorInfoClientDTO();
        aa.setCity("123");
        doctorInfoClientDTOS.add(aa);
        return doctorInfoClientDTOS;
    }

    public String getDuccConfig(){
        String duccConfig = "{\n" +
                "    \"activityStartTime\":\"2022-8-12 12:00:00\",\n" +
                "    \"activityEndTime\":\"2022-8-23 12:30:00\",\n" +
                "    \"event\":\"nhp_front_medicalWorkersDay_wish\",\n" +
                "    \"eventType\":\"send_medicalWorkersDay_wish\",\n" +
                "    \"activityCoupon\":{\n" +
                "        \"activityType\":34,\n" +
                "        \"tenantType\":\"JD8888\"\n" +
                "    },\n" +
                "    \"rules\":[\n" +
                "        \"isInActivityTime\",\n" +
                "        \"whetherParticipates\",\n" +
                "        \"isHaveDoctor\"\n" +
                "    ],\n" +
                "    \"blessings\":{\n" +
                "        \"blessings\":[\n" +
                "            {\n" +
                "                \"blessingId\":1,\n" +
                "                \"blessingKey\":\"祝福语一\",\n" +
                "                \"blessingValue\":\"一一\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"blessingId\":2,\n" +
                "                \"blessingKey\":\"祝福语二\",\n" +
                "                \"blessingValue\":\"二二\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"blessingId\":3,\n" +
                "                \"blessingKey\":\"祝福语三\",\n" +
                "                \"blessingValue\":\"三三\"\n" +
                "            }\n" +
                "        ],\n" +
                "        \"title\":\"选择一条祝福语，送上对医生的感谢\"\n" +
                "    },\n" +
                "    \"activityItem\":{\n" +
                "        \"isInActivityTime\":{\n" +
                "            \"title\":\"我为医生送祝福\",\n" +
                "            \"activityDescription\":\"https://img10.360buyimg.com/imagetools/jfs/t1/2650/30/20082/72304/62f6423aEc8fc0669/5e3fb5bb21c0905e.png\",\n" +
                "            \"activeStateDTO\":{\n" +
                "                \"activeStatus\":1,\n" +
                "                \"buttonDes\":\"看看其他医生\",\n" +
                "                \"description\":\"活动已结束，下次早点来哦\"\n" +
                "            },\n" +
                "            \"activityRules\":{\n" +
                "                \"item\":[\n" +
                "                    \"1 活动结束时间为 2022年8月17日-2022年8月20日\",\n" +
                "                    \"2 每个人仅可发送一次祝福\",\n" +
                "                    \"3 活动对想为今年来的问诊\"\n" +
                "                ],\n" +
                "                \"title\":\"活动规则\"\n" +
                "            }\n" +
                "        },\n" +
                "        \"whetherParticipates\":{\n" +
                "            \"title\":\"我为医生送祝福\",\n" +
                "            \"activityDescription\":\"https://img10.360buyimg.com/imagetools/jfs/t1/2650/30/20082/72304/62f6423aEc8fc0669/5e3fb5bb21c0905e.png\",\n" +
                "            \"activeStateDTO\":{\n" +
                "                \"activeStatus\":2,\n" +
                "                \"buttonDes\":\"查看问诊优惠券\",\n" +
                "                \"description\":\"医生已收到您的祝福\"\n" +
                "            },\n" +
                "            \"activityRules\":{\n" +
                "                \"item\":[\n" +
                "                    \"1 活动结束时间为 2022年8月17日-2022年8月20日\",\n" +
                "                    \"2 每个人仅可发送一次祝福\",\n" +
                "                    \"3 活动对想为今年来的问诊\"\n" +
                "                ],\n" +
                "                \"title\":\"活动规则\"\n" +
                "            }\n" +
                "        },\n" +
                "        \"isHaveDoctor\":{\n" +
                "            \"title\":\"我为医生送祝福\",\n" +
                "            \"activityDescription\":\"https://img10.360buyimg.com/imagetools/jfs/t1/2650/30/20082/72304/62f6423aEc8fc0669/5e3fb5bb21c0905e.png\",\n" +
                "            \"activeStateDTO\":{\n" +
                "                \"activeStatus\":4,\n" +
                "                \"buttonDes\":\"查看其他医生\",\n" +
                "                \"description\":\"抱歉，您当前没有可祝福的医生\"\n" +
                "            },\n" +
                "            \"activityRules\":{\n" +
                "                \"item\":[\n" +
                "                    \"1 活动结束时间为 2022年8月17日-2022年8月20日\",\n" +
                "                    \"2 每个人仅可发送一次祝福\",\n" +
                "                    \"3 活动对想为今年来的问诊\"\n" +
                "                ],\n" +
                "                \"title\":\"活动规则\"\n" +
                "            }\n" +
                "        }\n" +
                "    }\n" +
                "}";
        return duccConfig;
    }
}
