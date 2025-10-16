package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.medicine.inventory.export.dto.SkuInfoDTO;
import com.jd.medicine.inventory.export.param.ActivityBatchQueryParam;
import com.jd.newnethp.diag.common.exchange.rpc.DeductionInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.script.plusexchange.DoctorDetailPlusExchangeCouponShow;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.tp.common.utils.Objects;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DoctorDetailPlusExchangeCouponShowTest {

    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private DoctorSearchRpc mockDoctorSearchRpc;
    @Mock
    private ActivityService mockActivityService;
    @Mock
    private DeductionInfoExportServiceRpc mockDeductionInfoExportServiceRpc;

    @InjectMocks
    private DoctorDetailPlusExchangeCouponShow doctorDetailPlusExchangeCouponShowUnderTest;

    /**
     * 测试服务筛选情况
     */
    @Test
    public void testBigdecimal() {
        List<Long> skuIds = new ArrayList<>();
        skuIds.add(9764173L);
        List<DoctorServiceInfoClientDTO> doctorServiceInfoClients = JsonUtil.parseArray(this.getOriginData(), DoctorServiceInfoClientDTO.class);
        doctorServiceInfoClients = doctorServiceInfoClients.stream().filter(serviceInfo -> (skuIds.contains(serviceInfo.getSkuId())
                && com.jd.tp.common.utils.Objects.equals(serviceInfo.getOnSellStatus(), 8)
                && Objects.nonNull(serviceInfo.getServiceGroupId())
                && serviceInfo.getJdPrice().compareTo(BigDecimal.valueOf(60L)) >= 0)).collect(Collectors.toList());

        if (CollectionUtil.isEmpty(doctorServiceInfoClients)) {
            System.out.println("falsefalsefalse");
        } else {
            System.out.println(JsonUtil.toJSONString(doctorServiceInfoClients));
        }
    }

    /**
     * 正常请求情况
     * @throws Exception
     */
    @Test
    public void testRun() throws Exception {
        Map<String, Object> param = new HashMap<>();
        param.put("pin", "zhangsan");
        param.put("doctorId", 1234L);
        final Binding binding = new Binding(param);
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM,
                "DoctorDetailPlusExchangeCouponShow_degraded_switch", false)).thenReturn(false);

        final DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = new DoctorInfoDetailClientDTO();
        doctorInfoDetailClientDTO.setDoctorId(0L);
        doctorInfoDetailClientDTO.setDoctorPin("doctorPin");
        doctorInfoDetailClientDTO.setDoctorName("doctorName");
        doctorInfoDetailClientDTO.setOriginDocId("originDocId");
        doctorInfoDetailClientDTO.setDocIdCode("docIdCode");
        doctorInfoDetailClientDTO.setDoctorSex("doctorSex");
        doctorInfoDetailClientDTO.setDoctorSexId(0);
        doctorInfoDetailClientDTO.setHospitalName("hospitalName");
        doctorInfoDetailClientDTO.setDepartmentName("departmentName");
        doctorInfoDetailClientDTO.setDoctorGoodAt("doctorGoodAt");
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setServiceGroupId(0);
        doctorServiceInfoClientDTO.setSkuId(0L);
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setOnSellStatus(0);
        doctorInfoDetailClientDTO.setDoctorServiceInfoClientDTO(Arrays.asList(doctorServiceInfoClientDTO));
        when(mockDoctorSearchRpc.queryDoctorInfoByDocId(new DoctorDetailClientParam()))
                .thenReturn(doctorInfoDetailClientDTO);

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "plus_exchange_coupon_sku_activity_mapping",
                "")).thenReturn("result");
        when(mockActivityService.getDoctorActivityInfo(Arrays.asList(0L))).thenReturn(new HashMap<>());

        final ActivityInfoDTO activityInfoDTO = new ActivityInfoDTO();
        activityInfoDTO.setActivityId(0L);
        activityInfoDTO.setActivityType(0);
        activityInfoDTO.setEffectiveTime(0L);
        activityInfoDTO.setDeadTime(0L);
        final SkuInfoDTO skuInfoDTO = new SkuInfoDTO();
        skuInfoDTO.setSkuId(0L);
        skuInfoDTO.setOriginalPrice(new BigDecimal("0.00"));
        skuInfoDTO.setActivityPrice(new BigDecimal("0.00"));
        skuInfoDTO.setRemainingNum(0);
        skuInfoDTO.setDoctorActivityScope("doctorActivityScope");
        activityInfoDTO.setSkuInfos(Arrays.asList(skuInfoDTO));
        activityInfoDTO.setImageUrl("imageUrl");
        activityInfoDTO.setLinkUrl("linkUrl");
        activityInfoDTO.setShowContent("showContent");
        final CouponTemplateDTO couponTemplateDTO = new CouponTemplateDTO();
        couponTemplateDTO.setQuota(0.0);
        activityInfoDTO.setCouponTemplates(Arrays.asList(couponTemplateDTO));
        final List<ActivityInfoDTO> activityInfoDTOList = Arrays.asList(activityInfoDTO);
        when(mockDeductionInfoExportServiceRpc.getActivityByTypes(new ActivityBatchQueryParam()))
                .thenReturn(activityInfoDTOList);

        final Object result = doctorDetailPlusExchangeCouponShowUnderTest.run(binding);
        System.out.println(JsonUtil.toJSONString(result));
        Assert.assertNotNull(result);
    }

    /**
     * RPC未返回数据情况
     */
    @Test
    public void testRun_DeductionInfoExportServiceRpcReturnsNoItems() {
        Map<String, Object> param = new HashMap<>();
        param.put("pin", "zhangsan");
        param.put("doctorId", 1234L);
        final Binding binding = new Binding(param);
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM,
                "DoctorDetailPlusExchangeCouponShow_degraded_switch", false)).thenReturn(false);

        final DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = new DoctorInfoDetailClientDTO();
        doctorInfoDetailClientDTO.setDoctorId(0L);
        doctorInfoDetailClientDTO.setDoctorPin("doctorPin");
        doctorInfoDetailClientDTO.setDoctorName("doctorName");
        doctorInfoDetailClientDTO.setOriginDocId("originDocId");
        doctorInfoDetailClientDTO.setDocIdCode("docIdCode");
        doctorInfoDetailClientDTO.setDoctorSex("doctorSex");
        doctorInfoDetailClientDTO.setDoctorSexId(0);
        doctorInfoDetailClientDTO.setHospitalName("hospitalName");
        doctorInfoDetailClientDTO.setDepartmentName("departmentName");
        doctorInfoDetailClientDTO.setDoctorGoodAt("doctorGoodAt");
        final DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setServiceGroupId(0);
        doctorServiceInfoClientDTO.setSkuId(0L);
        doctorServiceInfoClientDTO.setJdPrice(new BigDecimal("0.00"));
        doctorServiceInfoClientDTO.setOnSellStatus(0);
        doctorInfoDetailClientDTO.setDoctorServiceInfoClientDTO(Arrays.asList(doctorServiceInfoClientDTO));
        when(mockDoctorSearchRpc.queryDoctorInfoByDocId(new DoctorDetailClientParam()))
                .thenReturn(doctorInfoDetailClientDTO);

        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "plus_exchange_coupon_sku_activity_mapping",
                "")).thenReturn("result");
        when(mockActivityService.getDoctorActivityInfo(Arrays.asList(0L))).thenReturn(new HashMap<>());
        when(mockDeductionInfoExportServiceRpc.getActivityByTypes(new ActivityBatchQueryParam()))
                .thenReturn(Collections.emptyList());

        final Object result = doctorDetailPlusExchangeCouponShowUnderTest.run(binding);
        System.out.println(JsonUtil.toJSONString(result));
        Assert.assertNotNull(result);
    }

    @Test
    public void testJsonToString () {
        String ss = "{\"code\":\"0000\",\"data\":{\"affiliationBelong\":3,\"affiliationBelongName\":\"京东互医\",\"affiliationList\":[{\"affiliation\":3,\"affiliationName\":\"京东互医\",\"id\":937725},{\"affiliation\":64,\"affiliationName\":\"袋鼠健康\",\"id\":1054801},{\"affiliation\":405,\"affiliationName\":\"播种网\",\"id\":1138746},{\"affiliation\":28,\"affiliationName\":\"名医汇\",\"id\":1239581},{\"affiliation\":40,\"affiliationName\":\"搜狗项目\",\"id\":1252869},{\"affiliation\":70,\"affiliationName\":\"360健康\",\"id\":1269164},{\"affiliation\":4,\"affiliationName\":\"百度\",\"id\":1292925},{\"affiliation\":434,\"affiliationName\":\"武汉积缕科技有限公司（问大夫）\",\"id\":1313736},{\"affiliation\":436,\"affiliationName\":\"南昌妙正信息技术有限公司（大众养生网）\",\"id\":1351095}],\"affiliationSource\":3,\"averageResponseTime\":784.3646,\"canOpenRx\":1,\"canOpenTcmRx\":0,\"city\":\"静安区\",\"cityId\":2817,\"createdTime\":1509935003000,\"departmentId\":34,\"departmentName\":\"男科\",\"docIdCode\":\"110310000054449\",\"doctorGoodAt\":\"男性勃起功能障碍、早泄（硬度不够，勃起不坚，勃起困难，中途疲软，性欲低下，时间短，射精快）等性功能障碍疾病；前列腺炎、弱精症、男性备孕，不孕不育、前列腺增生、前列腺癌、膀胱肿瘤、肾肿瘤、精索静脉曲张等微创治疗；对尿路感染、肾输尿管结石等有独到诊治经验；补肾，补肾壮阳，遗精，肾虚，阴囊潮湿，附睾炎，尿道炎，尿频，尿急尿等待，尿不尽，尿灼热，慢性前列腺炎，细菌性非细菌性前列腺炎，无精子症，男性生殖健康，男科疾病，男性不孕不育症等。\",\"doctorHeadPic\":\"jfs/t1/87124/40/13657/390148/5e5cfdd9Ee0edff99/8680d8ab569488ad.png\",\"doctorId\":167510052061,\"doctorIntro\":\"医学博士，从事泌尿外科专业20余年。擅长泌尿系肿瘤的微创治疗和分子靶向治疗；对血尿诊治、尿路感染、男科等疾病也有独到治疗经验。在著名杂志“American Journal of Kidney Disease”和“Journal of Urology”上发表论文，本人作为第一/通讯作者在SCI收录期刊发表论文20余篇。参与编写学术专著3部；主持或参加国家自然科学基金等项目4项。\",\"doctorName\":\"陈善闻\",\"doctorPin\":\"jd_730aeecc688ea\",\"doctorServiceInfoClientDTO\":[{\"businessTypeId\":0,\"canOpenRx\":true,\"created\":1509935003000,\"currentPrice\":50.00,\"doctorId\":167510052061,\"jdPrice\":50.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":50.000000,\"originProductId\":\"167510099709\",\"sceneCode\":\"basic\",\"sceneCodeName\":\"基本场景\",\"serviceGroupDescClientDTO\":{\"descDetailList\":[\"医生接诊后48小时内可不限次交流\",\"医生未回复退款\"],\"serviceGroupId\":1,\"title\":\"通过文字、图片与医生线上进行沟通\"},\"serviceGroupId\":1,\"serviceLength\":172800,\"serviceType\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9043613,\"skuImg\":\"jfs/t1/171164/19/9545/116477/6041f4e2Eecc21bd3/ce1ec37a78202a24.png\",\"skuName\":\"陈善闻 男科 副主任医师 复旦大学附属华山医院\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":8,\"canOpenRx\":true,\"created\":1579405149000,\"currentPrice\":500.00,\"doctorId\":167510052061,\"jdPrice\":500.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":500.000000,\"originProductId\":\"247912323645\",\"sceneCode\":\"family30\",\"sceneCodeName\":\"30天\",\"serviceGroupDescClientDTO\":{\"descDetailList\":[\"专属私人医生咨询，图文不限次交流\",\"因服务特殊性，服务开始后不能退款\"],\"serviceGroupId\":1001,\"title\":\"专属私人医生服务\"},\"serviceGroupId\":1001,\"serviceLength\":43200,\"serviceType\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9077028,\"skuImg\":\"jfs/t1/171164/19/9545/116477/6041f4e2Eecc21bd3/ce1ec37a78202a24.png\",\"skuName\":\"陈善闻 男科 副主任医师 复旦大学附属华山医院\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":8,\"canOpenRx\":true,\"created\":1579405170000,\"currentPrice\":2000.00,\"doctorId\":167510052061,\"jdPrice\":2000.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":2000.000000,\"originProductId\":\"247912334439\",\"sceneCode\":\"family90\",\"sceneCodeName\":\"90天\",\"serviceGroupDescClientDTO\":{\"descDetailList\":[\"专属私人医生咨询，图文不限次交流\",\"因服务特殊性，服务开始后不能退款\"],\"serviceGroupId\":1002,\"title\":\"专属私人医生服务\"},\"serviceGroupId\":1002,\"serviceLength\":129600,\"serviceType\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9077205,\"skuImg\":\"jfs/t1/171164/19/9545/116477/6041f4e2Eecc21bd3/ce1ec37a78202a24.png\",\"skuName\":\"陈善闻 男科 副主任医师 复旦大学附属华山医院\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":13,\"canOpenRx\":true,\"created\":1590930627000,\"currentPrice\":299.00,\"doctorId\":167510052061,\"jdPrice\":299.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":299.000000,\"originProductId\":\"261212433230\",\"sceneCode\":\"basic\",\"sceneCodeName\":\"基本场景\",\"serviceGroupDescClientDTO\":{\"descDetailList\":[\"团队成员丰富的医疗临床经验\",\"您可在48小时内与医生充分沟通\"],\"serviceGroupId\":1003,\"title\":\"与专家团成员充分沟通\"},\"serviceGroupId\":1003,\"serviceType\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9144898,\"skuImg\":\"jfs/t1/171164/19/9545/116477/6041f4e2Eecc21bd3/ce1ec37a78202a24.png\",\"skuName\":\"陈善闻 男科 副主任医师 复旦大学附属华山医院\",\"sourceId\":1,\"sourceName\":\"京东\",\"teamId\":105311016823,\"teamMemberAmount\":2,\"teamName\":\"男性科相关疾病的功能康复与治疗团队\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":0,\"canOpenRx\":true,\"created\":1628575776000,\"currentPrice\":0.00,\"doctorId\":167510052061,\"jdPrice\":0.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":0.000000,\"sceneCode\":\"physicalReportBasic\",\"sceneCodeName\":\"报告解读\",\"serviceGroupId\":1013,\"serviceType\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9461863,\"skuImg\":\"jfs/t1/178675/20/18819/116477/61121820Edfb66f4c/148328afb78ae966.png\",\"skuName\":\"陈善闻 男科 副主任医师 复旦大学附属华山医院\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":0,\"canOpenRx\":true,\"created\":1637753950000,\"currentPrice\":15.00,\"doctorId\":167510052061,\"jdPrice\":15.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":15.000000,\"originProductId\":\"315413085250\",\"sceneCode\":\"examineMinutely\",\"sceneCodeName\":\"图文追问\",\"serviceGroupId\":1010,\"serviceLength\":0,\"serviceType\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9850516,\"skuImg\":\"jfs/t1/138718/26/21227/116477/619e245eE512b2808/8b2564e60c48f632.png\",\"skuName\":\"陈善闻 男科 副主任医师 复旦大学附属华山医院\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":0,\"canOpenRx\":true,\"created\":1653573915000,\"currentPrice\":5.00,\"doctorId\":167510052061,\"jdPrice\":5.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":5.000000,\"originProductId\":\"333713310018\",\"sceneCode\":\"applyPrescribe\",\"sceneCodeName\":\"\",\"serviceGroupId\":1034,\"serviceType\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9652591,\"skuImg\":\"jfs/t1/222316/24/17695/116477/628f890eE0821cdfd/ebab93beadfbca98.png\",\"skuName\":\"陈善闻 男科 副主任医师 复旦大学附属华山医院\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":0,\"canOpenRx\":true,\"created\":1663140709000,\"currentPrice\":15.00,\"doctorId\":167510052061,\"jdPrice\":15.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":15.000000,\"sceneCode\":\"diagFurtherConsult\",\"sceneCodeName\":\"\",\"serviceGroupId\":1043,\"serviceType\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":100038805841,\"skuImg\":\"jfs/t1/87999/28/31791/14671/6321833bEd5721915/996727070e206989.png\",\"skuName\":\"陈善闻 男科 副主任医师 复旦大学附属华山医院\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":8,\"canOpenRx\":true,\"created\":1666017682000,\"currentPrice\":120.00,\"doctorId\":167510052061,\"jdPrice\":120.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":120.000000,\"originProductId\":\"348113457775\",\"sceneCode\":\"privateDoctor\",\"sceneCodeName\":\"私人医生服务\",\"serviceGroupId\":1008,\"serviceLength\":21600,\"serviceType\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":100043828519,\"skuImg\":\"jfs/t1/193366/9/29947/14671/634d6991Eab196641/21311d59225f158b.png\",\"skuName\":\"陈善闻 男科 副主任医师 复旦大学附属华山医院\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":0,\"canOpenRx\":true,\"created\":1577184227000,\"currentPrice\":288.00,\"doctorId\":167510052061,\"jdPrice\":288.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":288.000000,\"originProductId\":\"245312318821\",\"sceneCode\":\"basic\",\"sceneCodeName\":\"基本场景\",\"serviceGroupDescClientDTO\":{\"descDetailList\":[\"到达预约时间后，系统将发起视频交流\",\"视频如未接通，可联系客服退款\"],\"serviceGroupId\":2,\"title\":\"预约时间与医生进行视频沟通\"},\"serviceGroupId\":2,\"serviceLength\":15,\"serviceType\":2,\"serviceTypeId\":2,\"serviceTypeName\":\"视频问诊\",\"skuId\":9071506,\"skuImg\":\"jfs/t1/171164/19/9545/116477/6041f4e2Eecc21bd3/ce1ec37a78202a24.png\",\"skuName\":\"陈善闻 男科 副主任医师 复旦大学附属华山医院\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":0,\"canOpenRx\":true,\"created\":1526696997000,\"currentPrice\":199.00,\"doctorId\":167510052061,\"jdPrice\":199.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":199.000000,\"originProductId\":\"186910243793\",\"sceneCode\":\"basic\",\"sceneCodeName\":\"基本场景\",\"serviceGroupDescClientDTO\":{\"descDetailList\":[\"以电话的形式和医生沟通\",\"下单后24小时内接通电话，未接通可申请退款\"],\"serviceGroupId\":3,\"title\":\"与医生进行电话咨询\"},\"serviceGroupId\":3,\"serviceLength\":15,\"serviceType\":3,\"serviceTypeId\":3,\"serviceTypeName\":\"电话问诊\",\"skuId\":9030002,\"skuImg\":\"jfs/t1/171164/19/9545/116477/6041f4e2Eecc21bd3/ce1ec37a78202a24.png\",\"skuName\":\"陈善闻 男科 副主任医师 复旦大学附属华山医院\",\"sourceId\":1,\"sourceName\":\"京东\",\"telephoneServiceLength\":900,\"tenantId\":\"JD8888\"},{\"businessTypeId\":19,\"canOpenRx\":true,\"created\":1597505381000,\"currentPrice\":0.00,\"doctorId\":167510052061,\"jdPrice\":0.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":0.000000,\"originProductId\":\"268812562969\",\"sceneCode\":\"basic\",\"sceneCodeName\":\"基本场景\",\"schedule\":2,\"serviceGroupDescClientDTO\":{\"descDetailList\":[\"门诊加号是医生在正常门诊之后加班接诊的号源\",\"仅免预约费，挂号费以医院收费为准\"],\"serviceGroupId\":1005,\"title\":\"医生线下门诊加号\"},\"serviceGroupId\":1005,\"serviceType\":4,\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":9208399,\"skuImg\":\"jfs/t1/171164/19/9545/116477/6041f4e2Eecc21bd3/ce1ec37a78202a24.png\",\"skuName\":\"陈善闻 男科 副主任医师 复旦大学附属华山医院\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":23,\"canOpenRx\":true,\"created\":1661232546000,\"currentPrice\":0.00,\"doctorId\":167510052061,\"extAttr\":\"{}\",\"jdPrice\":0.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":0.000000,\"sceneCode\":\"commonZero\",\"sceneCodeName\":\"通用0元服务\",\"serviceGroupId\":4000,\"serviceLength\":0,\"serviceType\":4,\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":9871597,\"skuImg\":\"jfs/t1/128873/13/30244/14671/630465a1E7cbc045f/194291a4ce4100d6.png\",\"skuName\":\"康复指导·体验版\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":23,\"canOpenRx\":true,\"created\":1681112238000,\"currentPrice\":9.00,\"doctorId\":167510052061,\"extAttr\":\"{}\",\"jdPrice\":9.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":9.000000,\"sceneCode\":\"surveyPlan01\",\"sceneCodeName\":\"\",\"serviceGroupId\":4001,\"serviceLength\":0,\"serviceType\":4,\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":100049239934,\"skuImg\":\"jfs/t1/91765/32/36600/14671/6433bcadFf729e3ce/9ab6300165594e36.png\",\"skuName\":\"【慢性前列腺炎合并早泄用药28天随访】\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":23,\"canOpenRx\":true,\"created\":1681112386000,\"currentPrice\":9.00,\"doctorId\":167510052061,\"extAttr\":\"{}\",\"jdPrice\":9.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":9.000000,\"sceneCode\":\"surveyPlan02\",\"sceneCodeName\":\"\",\"serviceGroupId\":4002,\"serviceLength\":0,\"serviceType\":4,\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":100049240058,\"skuImg\":\"jfs/t1/75406/30/26429/14671/6433bd41F4d67524f/b76e14404e5684e9.png\",\"skuName\":\"【慢性前列腺炎合并ED用药28天随访】\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":23,\"canOpenRx\":true,\"created\":1681112476000,\"currentPrice\":9.00,\"doctorId\":167510052061,\"extAttr\":\"{}\",\"jdPrice\":9.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":9.000000,\"sceneCode\":\"surveyPlan03\",\"sceneCodeName\":\"\",\"serviceGroupId\":4003,\"serviceLength\":0,\"serviceType\":4,\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":100056642731,\"skuImg\":\"jfs/t1/65922/39/26093/14671/6433bd9bF506b091e/6785ad1ec4a4dacb.png\",\"skuName\":\"【弱精症用药调养30天随访】\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":23,\"canOpenRx\":true,\"created\":1681112522000,\"currentPrice\":9.00,\"doctorId\":167510052061,\"extAttr\":\"{}\",\"jdPrice\":9.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":9.000000,\"sceneCode\":\"surveyPlan04\",\"sceneCodeName\":\"\",\"serviceGroupId\":4004,\"serviceLength\":0,\"serviceType\":4,\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":100049240140,\"skuImg\":\"jfs/t1/100150/2/33042/14671/6433bdcaFd3f3cb58/0c38627bc4fa5254.png\",\"skuName\":\"性功能障碍随访计划\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":23,\"canOpenRx\":true,\"created\":1681145017000,\"currentPrice\":9.00,\"doctorId\":167510052061,\"extAttr\":\"{}\",\"jdPrice\":9.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":9.000000,\"sceneCode\":\"surveyPlan05\",\"sceneCodeName\":\"\",\"serviceGroupId\":4005,\"serviceLength\":0,\"serviceType\":4,\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":100056694747,\"skuImg\":\"jfs/t1/111039/38/34186/14671/64343cb9F8d943a31/490b5fc3f28c706c.png\",\"skuName\":\"【早泄用药28天随访】\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":23,\"canOpenRx\":true,\"created\":1681536281000,\"currentPrice\":9.00,\"doctorId\":167510052061,\"extAttr\":\"{}\",\"jdPrice\":9.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":9.000000,\"sceneCode\":\"surveyPlan06\",\"sceneCodeName\":\"\",\"serviceGroupId\":4006,\"serviceLength\":0,\"serviceType\":4,\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":100049832018,\"skuImg\":\"jfs/t1/87812/39/37826/14671/643a3519F34ba8dc7/941c639da8d10d24.png\",\"skuName\":\"【下尿路症状14天调理随访】\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":23,\"canOpenRx\":true,\"created\":1681536305000,\"currentPrice\":9.00,\"doctorId\":167510052061,\"extAttr\":\"{}\",\"jdPrice\":9.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":9.000000,\"sceneCode\":\"surveyPlan07\",\"sceneCodeName\":\"\",\"serviceGroupId\":4007,\"serviceLength\":0,\"serviceType\":4,\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":100049832020,\"skuImg\":\"jfs/t1/194972/21/34110/14671/643a3530F11a5558d/d7ef554f261de621.png\",\"skuName\":\"【ED合并基础疾病用药28天随访】\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":23,\"canOpenRx\":true,\"created\":1681536321000,\"currentPrice\":9.00,\"doctorId\":167510052061,\"extAttr\":\"{}\",\"jdPrice\":9.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":9.000000,\"sceneCode\":\"surveyPlan08\",\"sceneCodeName\":\"\",\"serviceGroupId\":4008,\"serviceLength\":0,\"serviceType\":4,\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":100049832036,\"skuImg\":\"jfs/t1/182314/19/34936/14671/643a3540F074fdc9e/30db6aa9d47c655d.png\",\"skuName\":\"【勃起功能障碍改善14天随访】\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":23,\"canOpenRx\":true,\"created\":1681536357000,\"currentPrice\":9.00,\"doctorId\":167510052061,\"extAttr\":\"{}\",\"jdPrice\":9.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":9.000000,\"sceneCode\":\"surveyPlan09\",\"sceneCodeName\":\"\",\"serviceGroupId\":4009,\"serviceLength\":0,\"serviceType\":4,\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":100049832064,\"skuImg\":\"jfs/t1/184955/4/34801/14671/643a3564Fe927a4f4/b541b244c36eceff.png\",\"skuName\":\"【早泄合并ED用药随访】\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":23,\"canOpenRx\":true,\"created\":1681536394000,\"currentPrice\":9.00,\"doctorId\":167510052061,\"extAttr\":\"{}\",\"jdPrice\":9.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":9.000000,\"sceneCode\":\"surveyPlan10\",\"sceneCodeName\":\"\",\"serviceGroupId\":4010,\"serviceLength\":0,\"serviceType\":4,\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":100057036133,\"skuImg\":\"jfs/t1/174454/2/36198/14671/643a3589Fae45d35b/23b48c816c6d3c41.png\",\"skuName\":\"【原发性早泄28天调理随访】\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":23,\"canOpenRx\":true,\"created\":1681536426000,\"currentPrice\":15.00,\"doctorId\":167510052061,\"extAttr\":\"{}\",\"jdPrice\":15.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":15.000000,\"sceneCode\":\"surveyPlan11\",\"sceneCodeName\":\"\",\"serviceGroupId\":4011,\"serviceLength\":0,\"serviceType\":4,\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":100057036151,\"skuImg\":\"jfs/t1/168253/15/36415/14671/643a35a9F84fa7dd8/9eb0c5f2924ad78d.png\",\"skuName\":\"【勃起功能障碍诊后30天随访】\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"},{\"businessTypeId\":23,\"canOpenRx\":true,\"created\":1681536456000,\"currentPrice\":9.00,\"doctorId\":167510052061,\"extAttr\":\"{}\",\"jdPrice\":9.000000,\"onSellStatus\":8,\"originDocId\":\"167410031707\",\"originPrice\":9.000000,\"sceneCode\":\"surveyPlan12\",\"sceneCodeName\":\"\",\"serviceGroupId\":4012,\"serviceLength\":0,\"serviceType\":4,\"serviceTypeId\":4,\"serviceTypeName\":\"挂号\",\"skuId\":100049832044,\"skuImg\":\"jfs/t1/222020/39/26060/14671/643a35c7Fd3fb3e3c/c41632143a3774ad.png\",\"skuName\":\"专科疾病康复指导\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD8888\"}],\"doctorSexId\":1,\"doctorTagDTOMap\":{1:[{\"dictionaryDesc\":\"专科问诊\",\"dictionaryId\":10004,\"dictionaryType\":1},{\"dictionaryDesc\":\"专家团队\",\"dictionaryId\":10018,\"dictionaryType\":1},{\"dictionaryDesc\":\"名医问诊\",\"dictionaryId\":10005,\"dictionaryType\":1},{\"dictionaryDesc\":\"名医转诊付费版\",\"dictionaryId\":10029,\"dictionaryType\":1},{\"dictionaryDesc\":\"人脸识别通过\",\"dictionaryId\":10073,\"dictionaryType\":1},{\"dictionaryDesc\":\"排班标签\",\"dictionaryId\":10472,\"dictionaryType\":1}],2:[{\"dictionaryDesc\":\"医术精湛\",\"dictionaryId\":10017,\"dictionaryType\":2}],4:[{\"dictionaryDesc\":\"男科中心\",\"dictionaryId\":10032,\"dictionaryType\":4}],6:[{\"dictionaryDesc\":\"名医\",\"dictionaryId\":10060,\"dictionaryType\":6},{\"dictionaryDesc\":\"力荐\",\"dictionaryId\":10061,\"dictionaryType\":6}]},\"doctorTitleId\":2,\"doctorTitleName\":\"副主任医师\",\"doctorType\":1,\"famous\":true,\"fastRx\":true,\"firstPracticeInstitution\":\"复旦大学附属华山医院\",\"fullRecommend\":1,\"handWrittenSignature\":\"jfs/t1/97440/25/8358/77152/5e09f966E7673092e/b88d79e71a0448db.png\",\"hospitalGradeId\":3,\"hospitalGradeName\":\"三级甲等\",\"hospitalId\":15010075373,\"hospitalName\":\"复旦大学附属华山医院\",\"isFreeClinic\":0,\"isFullRecommend\":1,\"isOverload\":0,\"jobType\":1,\"operationalOpenRxStatus\":1,\"orgUnit\":\"750\",\"patientEvaluationRate\":0.9964,\"practiceCode\":\"1103********449\",\"practiceTime\":1188835200000,\"practiceUrl\":\"jfs/t7546/169/4209066408/94728/52276364/59fe6018N0efb76d4.jpg,jfs/t11812/222/1145494760/98123/a7af11c3/59fe6018N4560181e.jpg\",\"professionInfoList\":[{\"professionName\":\"医生\",\"professionType\":1}],\"province\":\"上海\",\"provinceId\":2,\"qualificationsCode\":\"19******************1711\",\"qualificationsTime\":925488000000,\"receivePatientNum\":15147,\"riskDoctor\":0,\"secondDepartId\":7300070,\"secondDepartName\":\"男科\",\"sortFastDiag\":0,\"sortScoreDepart\":0,\"sortScoreFamous\":0,\"status\":1,\"tenantId\":\"JD8888\",\"testFlag\":0,\"visibleStatus\":1},\"msg\":\"OK\",\"success\":true}";
        DoctorInfoDetailClientDTO result = JsonUtil.parseObject(ss, DoctorInfoDetailClientDTO.class);
    }


    private String getOriginData() {
        String originData = "[\n" +
                "            {\n" +
                "                \"businessTypeId\":0,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1655171620000,\n" +
                "                \"currentPrice\":0,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"jdPrice\":0,\n" +
                "                \"onSellStatus\":8,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":0,\n" +
                "                \"sceneCode\":\"physicalReportBasic\",\n" +
                "                \"sceneCodeName\":\"报告解读\",\n" +
                "                \"serviceGroupId\":1013,\n" +
                "                \"serviceType\":1,\n" +
                "                \"serviceTypeId\":1,\n" +
                "                \"serviceTypeName\":\"图文问诊\",\n" +
                "                \"skuId\":9688217,\n" +
                "                \"skuImg\":\"jfs/t1/101880/35/40839/23837/6474043aFd951e7df/a1404a805612605e.png\",\n" +
                "                \"skuName\":\"测试老王 皮肤科 主任医师 中国医学科学院北京协和医院西院\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":0,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1655171775000,\n" +
                "                \"currentPrice\":0,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"jdPrice\":0,\n" +
                "                \"onSellStatus\":2,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":0,\n" +
                "                \"originProductId\":\"335613329773\",\n" +
                "                \"sceneCode\":\"sessionRound\",\n" +
                "                \"sceneCodeName\":\"限次图文\",\n" +
                "                \"serviceGroupId\":1009,\n" +
                "                \"serviceType\":1,\n" +
                "                \"serviceTypeId\":1,\n" +
                "                \"serviceTypeName\":\"图文问诊\",\n" +
                "                \"skuId\":9688221,\n" +
                "                \"skuImg\":\"jfs/t1/103210/38/40923/23837/6474043bFf8909563/89b7402b2f486229.png\",\n" +
                "                \"skuName\":\"测试老王 皮肤科 主任医师 中国医学科学院北京协和医院西院\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":0,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1655171775000,\n" +
                "                \"currentPrice\":1,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"jdPrice\":1,\n" +
                "                \"onSellStatus\":8,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":1,\n" +
                "                \"originProductId\":\"335613329009\",\n" +
                "                \"sceneCode\":\"basic\",\n" +
                "                \"sceneCodeName\":\"基本场景\",\n" +
                "                \"serviceGroupDescClientDTO\":{\n" +
                "                    \"descDetailList\":[\n" +
                "                        \"医生接诊后48小时内可不限次交流\",\n" +
                "                        \"医生未回复退款\"\n" +
                "                    ],\n" +
                "                    \"serviceGroupId\":1,\n" +
                "                    \"title\":\"通过文字、图片与医生线上进行沟通\"\n" +
                "                },\n" +
                "                \"serviceGroupId\":1,\n" +
                "                \"serviceLength\":172800,\n" +
                "                \"serviceType\":1,\n" +
                "                \"serviceTypeId\":1,\n" +
                "                \"serviceTypeName\":\"图文问诊\",\n" +
                "                \"skuId\":9688231,\n" +
                "                \"skuImg\":\"jfs/t1/141046/34/36742/23837/6474043eFb6779a52/31e2584fa624d12c.png\",\n" +
                "                \"skuName\":\"测试老王 皮肤科 主任医师 中国医学科学院北京协和医院西院\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":0,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1655171775000,\n" +
                "                \"currentPrice\":0,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"jdPrice\":0,\n" +
                "                \"onSellStatus\":8,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":0,\n" +
                "                \"sceneCode\":\"overseas\",\n" +
                "                \"sceneCodeName\":\"海外问诊\",\n" +
                "                \"serviceGroupId\":1018,\n" +
                "                \"serviceType\":1,\n" +
                "                \"serviceTypeId\":1,\n" +
                "                \"serviceTypeName\":\"图文问诊\",\n" +
                "                \"skuId\":9688233,\n" +
                "                \"skuImg\":\"jfs/t1/219494/38/27828/23837/6474043eF82c03c10/8c6d719430ab2537.png\",\n" +
                "                \"skuName\":\"测试老王 皮肤科 主任医师 中国医学科学院北京协和医院西院\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":0,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1655171776000,\n" +
                "                \"currentPrice\":0.01,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"jdPrice\":0.01,\n" +
                "                \"onSellStatus\":8,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":0.01,\n" +
                "                \"originProductId\":\"335613329445\",\n" +
                "                \"sceneCode\":\"applyPrescribe\",\n" +
                "                \"sceneCodeName\":\"\",\n" +
                "                \"serviceGroupId\":1034,\n" +
                "                \"serviceType\":1,\n" +
                "                \"serviceTypeId\":1,\n" +
                "                \"serviceTypeName\":\"图文问诊\",\n" +
                "                \"skuId\":9688253,\n" +
                "                \"skuImg\":\"jfs/t1/201695/20/35373/23837/64740440F43518e2b/5fde6430b34ce14f.png\",\n" +
                "                \"skuName\":\"测试老王 皮肤科 主任医师 中国医学科学院北京协和医院西院\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":0,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1655279091000,\n" +
                "                \"currentPrice\":0.04,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"jdPrice\":0.04,\n" +
                "                \"onSellStatus\":8,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":0.04,\n" +
                "                \"sceneCode\":\"clinic\",\n" +
                "                \"sceneCodeName\":\"\",\n" +
                "                \"serviceGroupId\":1039,\n" +
                "                \"serviceType\":1,\n" +
                "                \"serviceTypeId\":1,\n" +
                "                \"serviceTypeName\":\"图文问诊\",\n" +
                "                \"skuId\":9690061,\n" +
                "                \"skuImg\":\"jfs/t1/155625/39/37396/23837/64740443F0b38f026/575e0854d8f6ed90.png\",\n" +
                "                \"skuName\":\"测试老王 皮肤科 主任医师 中国医学科学院北京协和医院西院\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":0,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1656646937000,\n" +
                "                \"currentPrice\":9,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"jdPrice\":9,\n" +
                "                \"onSellStatus\":8,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":9,\n" +
                "                \"originProductId\":\"337313360403\",\n" +
                "                \"sceneCode\":\"examineMinutely\",\n" +
                "                \"sceneCodeName\":\"图文追问\",\n" +
                "                \"serviceGroupId\":1010,\n" +
                "                \"serviceLength\":0,\n" +
                "                \"serviceType\":1,\n" +
                "                \"serviceTypeId\":1,\n" +
                "                \"serviceTypeName\":\"图文问诊\",\n" +
                "                \"skuId\":9720621,\n" +
                "                \"skuImg\":\"jfs/t1/212362/31/30448/23837/64740443F038e73f1/8df7cbe68182c936.png\",\n" +
                "                \"skuName\":\"测试老王 皮肤科 主任医师 中国医学科学院北京协和医院西院\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":0,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1669902709000,\n" +
                "                \"currentPrice\":9,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"jdPrice\":9,\n" +
                "                \"onSellStatus\":8,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":9,\n" +
                "                \"sceneCode\":\"diagFurtherConsult\",\n" +
                "                \"sceneCodeName\":\"\",\n" +
                "                \"serviceGroupId\":1043,\n" +
                "                \"serviceType\":1,\n" +
                "                \"serviceTypeId\":1,\n" +
                "                \"serviceTypeName\":\"图文问诊\",\n" +
                "                \"skuId\":100050065303,\n" +
                "                \"skuImg\":\"jfs/t1/109473/36/40874/23837/64740444Feffe9a55/e8e60416de3b6301.png\",\n" +
                "                \"skuName\":\"测试老王 皮肤科 主任医师 中国医学科学院北京协和医院西院\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":13,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1678180016000,\n" +
                "                \"currentPrice\":0,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"jdPrice\":100,\n" +
                "                \"onSellStatus\":1,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":100,\n" +
                "                \"originProductId\":\"362213682703\",\n" +
                "                \"sceneCode\":\"basic\",\n" +
                "                \"sceneCodeName\":\"基本场景\",\n" +
                "                \"serviceGroupDescClientDTO\":{\n" +
                "                    \"descDetailList\":[\n" +
                "                        \"团队成员丰富的医疗临床经验\",\n" +
                "                        \"您可在48小时内与医生充分沟通\"\n" +
                "                    ],\n" +
                "                    \"serviceGroupId\":1003,\n" +
                "                    \"title\":\"与专家团成员充分沟通\"\n" +
                "                },\n" +
                "                \"serviceGroupId\":1003,\n" +
                "                \"serviceType\":1,\n" +
                "                \"serviceTypeId\":1,\n" +
                "                \"serviceTypeName\":\"图文问诊\",\n" +
                "                \"skuId\":100054505389,\n" +
                "                \"skuImg\":\"jfs/t1/80982/28/25771/23837/64740445F65ecf3fe/e862eda4c655602f.png\",\n" +
                "                \"skuName\":\"测试老王 皮肤科 主任医师 中国医学科学院北京协和医院西院\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"teamId\":206313332353,\n" +
                "                \"teamMemberAmount\":1,\n" +
                "                \"teamName\":\"给搞个\",\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":8,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1682389368000,\n" +
                "                \"currentPrice\":119,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"jdPrice\":119,\n" +
                "                \"onSellStatus\":8,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":119,\n" +
                "                \"originProductId\":\"367113725804\",\n" +
                "                \"sceneCode\":\"privateDoctor\",\n" +
                "                \"sceneCodeName\":\"私人医生服务\",\n" +
                "                \"serviceGroupId\":1008,\n" +
                "                \"serviceLength\":14400,\n" +
                "                \"serviceType\":1,\n" +
                "                \"serviceTypeId\":1,\n" +
                "                \"serviceTypeName\":\"图文问诊\",\n" +
                "                \"skuId\":100057683711,\n" +
                "                \"skuImg\":\"jfs/t1/55696/27/20781/23837/64740445Fac4fe544/72348c483dc7b24d.png\",\n" +
                "                \"skuName\":\"测试老王 皮肤科 主任医师 中国医学科学院北京协和医院西院\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":0,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1655279091000,\n" +
                "                \"currentPrice\":0.04,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"jdPrice\":0.04,\n" +
                "                \"onSellStatus\":2,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":0.04,\n" +
                "                \"sceneCode\":\"clinic\",\n" +
                "                \"sceneCodeName\":\"\",\n" +
                "                \"serviceGroupId\":2004,\n" +
                "                \"serviceLength\":900,\n" +
                "                \"serviceType\":2,\n" +
                "                \"serviceTypeId\":2,\n" +
                "                \"serviceTypeName\":\"视频问诊\",\n" +
                "                \"skuId\":9690059,\n" +
                "                \"skuImg\":\"jfs/t1/78858/23/23512/23837/64740448F6de0a4f1/a6257b4e3c6f65ec.png\",\n" +
                "                \"skuName\":\"测试老王 皮肤科 主任医师 中国医学科学院北京协和医院西院\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"telephoneServiceLength\":900,\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":0,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1661950129000,\n" +
                "                \"currentPrice\":0,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"extAttr\":\"{}\",\n" +
                "                \"jdPrice\":0,\n" +
                "                \"onSellStatus\":8,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":0,\n" +
                "                \"originProductId\":\"343413390529\",\n" +
                "                \"sceneCode\":\"basic\",\n" +
                "                \"sceneCodeName\":\"基本场景\",\n" +
                "                \"serviceGroupDescClientDTO\":{\n" +
                "                    \"descDetailList\":[\n" +
                "                        \"到达预约时间后，系统将发起视频交流\",\n" +
                "                        \"视频如未接通，可联系客服退款\"\n" +
                "                    ],\n" +
                "                    \"serviceGroupId\":2,\n" +
                "                    \"title\":\"预约时间与医生进行视频沟通\"\n" +
                "                },\n" +
                "                \"serviceGroupId\":2,\n" +
                "                \"serviceLength\":0,\n" +
                "                \"serviceType\":2,\n" +
                "                \"serviceTypeId\":2,\n" +
                "                \"serviceTypeName\":\"视频问诊\",\n" +
                "                \"skuId\":9909755,\n" +
                "                \"skuImg\":\"jfs/t1/108599/32/36176/23837/64740449F43ed12b5/3e8ef00b541b0991.png\",\n" +
                "                \"skuName\":\"测试老王 皮肤科 主任医师 中国医学科学院北京协和医院西院\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"telephoneServiceLength\":1200,\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":0,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1655279091000,\n" +
                "                \"currentPrice\":0.04,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"jdPrice\":0.04,\n" +
                "                \"onSellStatus\":8,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":0.04,\n" +
                "                \"sceneCode\":\"clinic\",\n" +
                "                \"sceneCodeName\":\"\",\n" +
                "                \"serviceGroupId\":3005,\n" +
                "                \"serviceLength\":900,\n" +
                "                \"serviceType\":3,\n" +
                "                \"serviceTypeId\":3,\n" +
                "                \"serviceTypeName\":\"电话问诊\",\n" +
                "                \"skuId\":9690057,\n" +
                "                \"skuImg\":\"jfs/t1/216878/31/30245/23837/6474044aF069e36f4/794b796d97e3d6e2.png\",\n" +
                "                \"skuName\":\"测试老王 皮肤科 主任医师 中国医学科学院北京协和医院西院\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"telephoneServiceLength\":900,\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":0,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1660040940000,\n" +
                "                \"currentPrice\":119,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"extAttr\":\"{}\",\n" +
                "                \"jdPrice\":119,\n" +
                "                \"onSellStatus\":8,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":119,\n" +
                "                \"originProductId\":\"341213374263\",\n" +
                "                \"sceneCode\":\"basic\",\n" +
                "                \"sceneCodeName\":\"基本场景\",\n" +
                "                \"serviceGroupDescClientDTO\":{\n" +
                "                    \"descDetailList\":[\n" +
                "                        \"以电话的形式和医生沟通\",\n" +
                "                        \"下单后24小时内接通电话，未接通可申请退款\"\n" +
                "                    ],\n" +
                "                    \"serviceGroupId\":3,\n" +
                "                    \"title\":\"与医生进行电话咨询\"\n" +
                "                },\n" +
                "                \"serviceGroupId\":3,\n" +
                "                \"serviceLength\":900,\n" +
                "                \"serviceType\":3,\n" +
                "                \"serviceTypeId\":3,\n" +
                "                \"serviceTypeName\":\"电话问诊\",\n" +
                "                \"skuId\":9764173,\n" +
                "                \"skuImg\":\"jfs/t1/63957/14/25215/23837/6474044aFf78f6b06/95a850407c4331f4.png\",\n" +
                "                \"skuName\":\"测试老王 皮肤科 主任医师 中国医学科学院北京协和医院西院\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"telephoneServiceLength\":900,\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":19,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1655171775000,\n" +
                "                \"currentPrice\":0,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"jdPrice\":0,\n" +
                "                \"onSellStatus\":2,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":0,\n" +
                "                \"originProductId\":\"335613331369\",\n" +
                "                \"sceneCode\":\"basic\",\n" +
                "                \"sceneCodeName\":\"基本场景\",\n" +
                "                \"serviceGroupDescClientDTO\":{\n" +
                "                    \"descDetailList\":[\n" +
                "                        \"门诊加号是医生在正常门诊之后加班接诊的号源\",\n" +
                "                        \"仅免预约费，挂号费以医院收费为准\"\n" +
                "                    ],\n" +
                "                    \"serviceGroupId\":1005,\n" +
                "                    \"title\":\"医生线下门诊加号\"\n" +
                "                },\n" +
                "                \"serviceGroupId\":1005,\n" +
                "                \"serviceType\":4,\n" +
                "                \"serviceTypeId\":4,\n" +
                "                \"serviceTypeName\":\"挂号\",\n" +
                "                \"skuId\":9688229,\n" +
                "                \"skuImg\":\"jfs/t1/96157/9/33546/23837/6474044bF0b2ca024/09c8de8b4f776639.png\",\n" +
                "                \"skuName\":\"测试老王 皮肤科 主任医师 中国医学科学院北京协和医院西院\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":23,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1661144438000,\n" +
                "                \"currentPrice\":0,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"extAttr\":\"{}\",\n" +
                "                \"jdPrice\":0,\n" +
                "                \"onSellStatus\":8,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":0,\n" +
                "                \"sceneCode\":\"commonZero\",\n" +
                "                \"sceneCodeName\":\"通用0元服务\",\n" +
                "                \"serviceGroupId\":4000,\n" +
                "                \"serviceLength\":0,\n" +
                "                \"serviceType\":4,\n" +
                "                \"serviceTypeId\":4,\n" +
                "                \"serviceTypeName\":\"挂号\",\n" +
                "                \"skuId\":9781019,\n" +
                "                \"skuImg\":\"jfs/t1/90970/40/29614/23837/6474044bF472631aa/45331e53f40cca77.png\",\n" +
                "                \"skuName\":\"康复指导·体验版\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            },\n" +
                "            {\n" +
                "                \"businessTypeId\":23,\n" +
                "                \"canOpenRx\":false,\n" +
                "                \"created\":1682389347000,\n" +
                "                \"currentPrice\":9,\n" +
                "                \"doctorId\":335612515613,\n" +
                "                \"extAttr\":\"{}\",\n" +
                "                \"jdPrice\":9,\n" +
                "                \"onSellStatus\":8,\n" +
                "                \"originDocId\":\"335613334013\",\n" +
                "                \"originPrice\":9,\n" +
                "                \"sceneCode\":\"surveyPlan01\",\n" +
                "                \"sceneCodeName\":\"\",\n" +
                "                \"serviceGroupId\":4001,\n" +
                "                \"serviceLength\":0,\n" +
                "                \"serviceType\":4,\n" +
                "                \"serviceTypeId\":4,\n" +
                "                \"serviceTypeName\":\"挂号\",\n" +
                "                \"skuId\":100057683707,\n" +
                "                \"skuImg\":\"jfs/t1/35081/35/17755/23837/6474044cFcc5bc299/97165603a51447a7.png\",\n" +
                "                \"skuName\":\"毛囊炎10天康复服务\",\n" +
                "                \"sourceId\":1,\n" +
                "                \"sourceName\":\"京东\",\n" +
                "                \"tenantId\":\"JD8888\"\n" +
                "            }\n" +
                "        ]";
        return originData;
    }
}
