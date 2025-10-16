package com.jd.newnethp.diag.front.center.service.docotrlist;

import com.google.common.collect.Lists;
import com.jd.fastjson.JSON;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.algorithm.engineering.search.export.param.NumberRangeParam;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.DoctorListConfigConstants;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.domain.NumberRangeParamDTO;
import com.jd.newnethp.diag.front.center.common.domain.QueryDoctorListParam;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.HospitalListParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl.HospitalBaseSearchGWExportRpcImpl;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataSearchQueryListClientDTO;
import com.jdh.nethp.doctor.base.client.service.hospital.HospitalInfoSearchExportClient;
import com.jdh.nethp.doctor.base.client.service.mapdata.NethpMapDataInfoSearchQueryClient;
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

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class DoctorListServiceTest {

    @Mock
    private DoctorListService doctorListService;
    @Mock
    private HospitalInfoSearchExportClient hospitalInfoSearchExportClient;
    @Mock
    private NethpMapDataInfoSearchQueryClient nethpMapDataInfoSearchQueryClient;

    @InjectMocks
    private HospitalBaseSearchGWExportRpcImpl hospitalBaseSearchGwExportRpc;

    /**
     * 人医搜索接口入参构建测试
     */
    @Test
    public void humanDoctorSearchParamBuildTest () {
        //原构建
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("tenantIds", "JD1000");
        paramMap.put("pin", "pdm");
        List<Integer> affiliationList = new ArrayList<>();
        affiliationList.add(1);
        affiliationList.add(2);
        affiliationList.add(3);
        paramMap.put("affiliationList", affiliationList);
        Set<NumberRangeParam> numberRangeParamSet = new HashSet<>();
        Set<NumberRangeParamDTO> getNumberRangeParams = new HashSet<>();
        NumberRangeParamDTO n1 = new NumberRangeParamDTO();
        n1.setMin(BigDecimal.valueOf(1));
        n1.setMax(BigDecimal.valueOf(100));
        getNumberRangeParams.add(n1);
        for (NumberRangeParamDTO numberRangeParam : getNumberRangeParams) {
            NumberRangeParam rangeParam = new NumberRangeParam();
            rangeParam.setMin(numberRangeParam.getMin());
            rangeParam.setMax(numberRangeParam.getMax());
            numberRangeParamSet.add(rangeParam);
        }
        paramMap.put("numberRangeParams", numberRangeParamSet);
        System.out.println("before="+paramMap);

        // 新构建
        QueryDoctorListParam queryDoctorListParam = new QueryDoctorListParam();
        queryDoctorListParam.setTenantId("JD1000");
        List<Integer> affiliationList2 = new ArrayList<>();
        affiliationList2.add(1);
        affiliationList2.add(2);
        affiliationList2.add(3);
        queryDoctorListParam.setAffiliationList(affiliationList2);
        Set<NumberRangeParamDTO> numberRangeParamSet2 = new HashSet<>();
        Set<NumberRangeParamDTO> getNumberRangeParams2 = new HashSet<>();
        NumberRangeParamDTO n2 = new NumberRangeParamDTO();
        n2.setMin(BigDecimal.valueOf(1));
        n2.setMax(BigDecimal.valueOf(100));
        getNumberRangeParams2.add(n2);
        for (NumberRangeParamDTO numberRangeParam : getNumberRangeParams2) {
            NumberRangeParamDTO rangeParam = new NumberRangeParamDTO();
            rangeParam.setMin(numberRangeParam.getMin());
            rangeParam.setMax(numberRangeParam.getMax());
            numberRangeParamSet2.add(rangeParam);
        }
        queryDoctorListParam.setNumberRangeParams(numberRangeParamSet2);
        System.out.println("after="+JsonUtil.toJSONString(JsonUtil.parseObject(JsonUtil.toJSONString(queryDoctorListParam), Map.class)));
    }

    @Test
    public void parseCommonLabelConfigTest () {
        String commonLabelConfigString = "{\n" +
                "  \"topThreeHospitals\": {\n" +
                "    \"tagField\": \"topThreeHospitals\",\n" +
                "    \"tagType\": 999,\n" +
                "    \"tagContent\": \"三甲\",\n" +
                "    \"tagUrl\": \"\",\n" +
                "    \"tagBackgroundUrl\": \"\",\n" +
                "    \"tagSort\": 99\n" +
                "  },\n" +
                "  \"localDoctor\": {\n" +
                "    \"tagField\": \"localDoctor\",\n" +
                "    \"tagType\": 999,\n" +
                "    \"tagContent\": \"本地\",\n" +
                "    \"tagUrl\": \"\",\n" +
                "    \"tagBackgroundUrl\": \"\",\n" +
                "    \"tagSort\": 99\n" +
                "  },\n" +
                "  \"famousDoctor\": {\n" +
                "    \"tagField\": \"famousDoctor\",\n" +
                "    \"tagType\": 999,\n" +
                "    \"tagContent\": \"名医\",\n" +
                "    \"tagUrl\": \"\",\n" +
                "    \"tagBackgroundUrl\": \"https://img12.360buyimg.com/imagetools/jfs/t1/166162/36/31692/622/63c4c3c8Fdeb8e5e5/993d3b97b9d95ad4.png\",\n" +
                "    \"tagSort\": 1\n" +
                "  },\n" +
                "  \"fullRecommendDoctor\": {\n" +
                "    \"tagField\": \"fullRecommendDoctor\",\n" +
                "    \"tagType\": 1,\n" +
                "    \"tagContent\": \"力荐\",\n" +
                "    \"tagUrl\": \"\",\n" +
                "    \"tagBackgroundUrl\": \"https://img13.360buyimg.com/imagetools/jfs/t1/97838/1/29254/638/63c4c460Fb66bdc3c/0135ac87a971656c.png\",\n" +
                "    \"tagSort\": 2\n" +
                "  },\n" +
                "  \"openRx\": {\n" +
                "    \"tagField\": \"openRx\",\n" +
                "    \"tagType\": 1,\n" +
                "    \"tagContent\": \"可开方\",\n" +
                "    \"tagUrl\": \"\",\n" +
                "    \"tagBackgroundUrl\": \"https://img14.360buyimg.com/imagetools/jfs/t1/34037/16/19101/750/63c4c401Fa4cf7a03/39edc45c3f576d75.png\",\n" +
                "    \"tagSort\": 99\n" +
                "  },\n" +
                "  \"notOpenRx\": {\n" +
                "    \"tagField\": \"notOpenRx\",\n" +
                "    \"tagType\": 1,\n" +
                "    \"tagContent\": \"不可处方\",\n" +
                "    \"tagUrl\": \"\",\n" +
                "    \"tagBackgroundUrl\": \"https://img11.360buyimg.com/imagetools/jfs/t1/172211/16/33117/844/63c4c4dcFee7c1622/f29e53bf37b48de9.png\",\n" +
                "    \"tagSort\": 99\n" +
                "  }\n" +
                "}";
        Map<String, Object> commonLabelConfig = JSON.parseObject(commonLabelConfigString, Map.class);

        List<DoctorTagDTO> marketingLabel = new LinkedList<>();
        marketingLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorListConfigConstants.FAMOUS_DOCTOR).toString(), DoctorTagDTO.class));
        marketingLabel.add(JsonUtil.parseObject(commonLabelConfig.get(DoctorListConfigConstants.FULL_RECOMMEND_DOCTOR).toString(),  DoctorTagDTO.class));

        marketingLabel = marketingLabel.stream().sorted(Comparator.comparing(DoctorTagDTO::getTagSort).reversed()).collect(Collectors.toList());

        System.out.println(JsonUtil.toJSONString(marketingLabel));
    }


    @Test
    public void buildParam () {
        String request = "{\"referer\":\"https://m.healthjd.com/\",\"agent\":\"Mozilla/5.0 (iPhone; CPU iPhone OS 13_2_3 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/13.0.3 Mobile/15E148 Safari/604.1\",\"X-WAAP\":\"level=0;\",\"cookie\":\"mba_muid=16558926430371852111574; 3AB9D23F7A4B3C9B=F6WY6E3LHKL5OQR3LX5ZFRBXB6D3G2G3CXECV6772JR5WYFKLJ7R7MEJXDOJOTOMV3A3Z5JQYJJ26ZQOXNA4YZS2GI; _gia_s_local_fingerprint=e840a77bf736607bd9146e04ea2b7265; _gia_s_e_joint={\\\"eid\\\":\\\"F6WY6E3LHKL5OQR3LX5ZFRBXB6D3G2G3CXECV6772JR5WYFKLJ7R7MEJXDOJOTOMV3A3Z5JQYJJ26ZQOXNA4YZS2GI\\\",\\\"ma\\\":\\\"\\\",\\\"im\\\":\\\"\\\",\\\"os\\\":\\\"Mac OS X (iPhone)\\\",\\\"ip\\\":\\\"111.199.57.202\\\",\\\"ia\\\":\\\"\\\",\\\"uu\\\":\\\"\\\",\\\"at\\\":\\\"6\\\"}; __jdv=98075014%7Cdirect%7C-%7Cnone%7C-%7C1675045768465; __jdc=98075014; loginWQBiz=nethp-diag; pt_key=AAJj1yu-ADBNS2J0Uk9ZdFQexWHJjkbTCBeh3rDTlFDdwBI-DVTiymSvSkxE51-q8BWUAGFCIB4; pt_pin=%E5%BD%AD%E5%BE%B7%E6%BB%A1; pt_token=mbemlqjn; pwdt_id=%E5%BD%AD%E5%BE%B7%E6%BB%A1; sfstoken=tk01mbe331c5ba8sMSsxUGpERENkJX8pHJLu3qwPdXxyPWHC2RhNoBYBZBCOY9hFxPr3fvgly88xcH3hJSGV3u4MlUAr; __jda=98075014.16558926430371852111574.1655892643.1675235591.1675324428.360; mba_sid=16753287023512593623067673480.0; __jd_ref_cls=InternetHospital_List_Department2\",\"ip\":\"111.202.148.140\",\"gfid\":\"NHPFCoreDoctorList_queryDoctorList\",\"urg\":\"-99999999\",\"clientVersion\":\"6.0.0\",\"body\":\"{\\\"channel\\\":3,\\\"pageIndex\\\":1,\\\"pageSize\\\":16,\\\"keyWords\\\":{\\\"querySentence\\\":\\\"林东晓\\\",\\\"sortItem\\\":1,\\\"openRx\\\":false,\\\"isSettled\\\":0,\\\"uuid\\\":\\\"98075014.16558926430371852111574.1655892643.1675235591.1675324428.360\\\"},\\\"sceneCode\\\":\\\"masterStation\\\",\\\"pvId\\\":\\\"f0b492f5-95c3-43b3-b745-7727af1dc1c9\\\",\\\"lat\\\":\\\"\\\",\\\"lon\\\":\\\"\\\"}\",\"uuid\":\"wwi6v2lqcs\",\"upg\":\"000\",\"umg\":\"105\",\"wsm\":\"0\",\"functionId\":\"NHPFCoreDoctorList_queryDoctorList\",\"pin\":\"彭德满\",\"t\":\"1675328705373\",\"port\":\"24646\",\"appid\":\"jd_nethp_patient_h5\",\"clusterName\":\"api.m.jd.com\",\"alias\":\"yanfa03_online\",\"client\":\"jd_nethp_patient_h5\",\"X-API-Request-Id\":\"185665240-10284-1675328705538\",\"location\":\"中国_北京_北京_联通\"}";
        Map map = JsonUtil.parseObject(request, Map.class);
        System.out.println("map="+JsonUtil.toJSONString(map));
        String body = (String) map.get("body");
        System.out.println("body="+body);
        DoctorListParam doctorListParam = JsonUtil.parseObject(body, DoctorListParam.class);
        System.out.println("doctorListParam="+JsonUtil.toJSONString(doctorListParam));
    }

    @Test
    public void judgeLocalLabelTest () {
        PowerMockito.when(hospitalInfoSearchExportClient.queryHospitalInfoListFromEs(Mockito.any(), Mockito.any())).thenReturn(this.queryHospitalInfoListFromEs());
        // 查询医院信息，判断是否是本地医生
        Map<Long, HospitalDetailInfoClientDTO> hospiatalMap = hospitalBaseSearchGwExportRpc.queryHospitalInfoMapById(Lists.newArrayList(16011365639L));
        System.out.println(JsonUtil.toJSONString("hospiatalMap"+hospiatalMap));
        Assert.assertNull(hospiatalMap.get(16011365639L));
    }

    @Test
    public void queryMapDataRelationInfoListTest () {
        PowerMockito.when(nethpMapDataInfoSearchQueryClient.queryMapDataRelationInfoList(Mockito.any(), Mockito.any())).thenReturn(this.queryMapDataRelationInfoList());
        // 查询医院信息，判断是否是本地医生
        HospitalListParam hospitalListParam = new HospitalListParam();
        hospitalListParam.setMapId("123456789");
        hospitalListParam.setTenantId("Jd1231");
        hospitalListParam.setLogId("q2e12313121");
        HospitalListResultDTO resultDTO = hospitalBaseSearchGwExportRpc.queryMapDataRelationInfoList(hospitalListParam);
        System.out.println("resultDTO="+JsonUtil.toJSONString(resultDTO));
        Assert.assertNotNull(resultDTO.getHospitalDTOList());
    }

    private JsfResult<Pagination<MapDataSearchQueryListClientDTO>> queryMapDataRelationInfoList() {
        Pagination<MapDataSearchQueryListClientDTO> res = new Pagination<>();
        MapDataSearchQueryListClientDTO dto = new MapDataSearchQueryListClientDTO();
        dto.setAddress("hafasfah");
        dto.setCoordinate("123.324,1231.2312");
        dto.setPhone("010-12345678(总机)");
        res.setData(Arrays.asList(dto));
        return JsfResultUtil.buildSuccessJsfResult(res);
    }

    private JsfResult<Pagination<HospitalDetailInfoClientDTO>> queryHospitalInfoListFromEs() {
        String s = "{\n" +
                "    \"code\":\"0000\",\n" +
                "    \"data\":{\n" +
                "        \"data\":[\n" +
                "            {\n" +
                "                \"address\":\"吉林省长春市二道区长吉南线三道段2699号长春市传染病医院内\",\n" +
                "                \"busRoute\":\"\",\n" +
                "                \"city\":\"长春市\",\n" +
                "                \"cityId\":639,\n" +
                "                \"commonName\":\"吉林省传染病诊疗中心\",\n" +
                "                \"coordinate\":\"43.872101,125.48822\",\n" +
                "                \"created\":1500705433000,\n" +
                "                \"envFlag\":2,\n" +
                "                \"flagClientDTOList\":[\n" +
                "\n" +
                "                ],\n" +
                "                \"hospitalBlurb\":\"\",\n" +
                "                \"hospitalEmail\":\"\",\n" +
                "                \"hospitalGrade\":4,\n" +
                "                \"hospitalGradeName\":\"三级其他\",\n" +
                "                \"hospitalId\":15010082897,\n" +
                "                \"hospitalImage\":\"\",\n" +
                "                \"hospitalLogo\":\"\",\n" +
                "                \"hospitalName\":\"长春市传染病医院\",\n" +
                "                \"id\":47061,\n" +
                "                \"introduction\":\"长春市传染病医院是在长春市结核病医院基础上于2004年组建，位于长吉南线公路与长石公路交汇处，距市中心16公里，占地面积26公顷，建筑面积40957平方米。以防治各类传染病、结核病、应对突发公共卫生事件医疗救治任务为主要功能、集医疗、预防、科研为一体的非营利性三级甲等传染病医疗机构，为省、市医保、新农合定点医院，省级传染病质量控制中心，省级计划免疫接种异常反应处理定点单位，省内唯一一家功能最全、设备最先进、规模最大的传染病医院。医院现有在岗职工437人，专业技术人员346人，享受国务院特殊津贴5人，市政府特殊津贴2人，市级专家2人，正高职称28人，副高职称70人，中级职称158人。医院编制床位450张，开放床位412张，目前最大收容能力可达600张床位。医院科室建制：三个门诊（传染、结核、性病）、八个疗区（传染科疗区、耐多药结核科、中西医结合科、结核病综合疗区、胸外科疗区、胸膜炎疗区、糖尿病合并结核疗区、结核性脑膜炎疗区）、六个医技科室（一个PCR实验室）、一个国家级重点实验室（国家中医中药管理局传染病重点研究室）、一个国家级临床基地（国家中医药管理局防治传染病临床基地）、一个省级重点研究室（吉林省结核病重点研究室）、五个省级中心（吉林省传染病质量控制中心、吉林省艾滋病医疗救治中心、吉林省艾滋病临床检验中心、吉林省艾滋病感染控制中心、吉林省结核性脑膜炎研究治疗中心）、三个市级重点专科（结核性脑膜炎研究治疗中心为一类市级重点专科，胸膜炎专科、结核病合并糖尿病科为二类市级重点专科）。医院拥有多排螺旋CT、彩超、数字胃肠机、7180型全自动生化分析仪、结核菌快速检测仪、PCR、流式细胞仪等主要设备50余台件。医院在艾滋病、手足口病、麻疹、流行性出血热等疾病积累了丰富的临床治疗经验，成功地应对了甲型流感、手足口病、麻疹等多种传染病疫情的突发公共卫生事件。医院传染科共收治传染病24种，对麻疹、手足口、艾滋病、流行性出血热、肺炭疽等传染性疾病诊治水平得到省、市高度认可；中西医结合科充分发挥中西医结合防治传染性疾病的特色和优势，在结核病、甲流、手足口病、艾滋病等防控过程中发挥了重要作用；耐多药结核科是省内唯一一家定点收治耐多药结核病患者的专科，承担全球基金耐多药结核病防治项目；结核性脑膜炎研究治疗中心是全国首家结核性脑膜炎研究治疗机构，长春市重点扶持的专科之一，在治疗方法和治疗效果方面居国际先进、国内领先水平；胸膜炎科在多浆膜腔积液的治疗方面达到国内先进水平；　糖尿病科在治疗结核病合并糖尿病方面有独到的治疗经验，技术水平省内领先；长春市结核病防治所工作成绩斐然，在全省结核病预防控制工作中居上游水平。医院现有国家级在研课题六项（国家十一五科研重大专项4项、国家中医药管理局行业专项2项）；省级新立项科研课题四项（吉林省中医药管理局科技计划）。\\r\\n　　医院开展国际间学术交流。主办了与日本公益财团法人结核预防会、日本结核预防会宫城县支部召开“第二十回结核预防及胸部疾病中日友好学术交流”年会；邀请美国阿尔伯特•爱因斯坦医学院卡罗尔•哈里斯教授、美国亚利桑那大学医学院张玉清教授多次来我院开展学术交流及技术合作洽谈事宜，同时我院并通过FAW美国国家联邦认证。近年来，医院荣获全国医药卫生系统先进集体、省、市精神文明单位，省、市先进基层党组织，“白求恩杯”竞赛最佳单位，“花园式”医院，省卫生厅价格诚信单位、医德建设“标兵单位”，市城乡结对、“三帮扶”工作先进单位等荣誉称号。\",\n" +
                "                \"isFamous\":0,\n" +
                "                \"isMilitaryHospital\":0,\n" +
                "                \"isState\":1,\n" +
                "                \"modified\":1629263563000,\n" +
                "                \"phone\":\"0431-7688310\",\n" +
                "                \"province\":\"吉林\",\n" +
                "                \"provinceId\":9,\n" +
                "                \"status\":1,\n" +
                "                \"subwayRoute\":\"\",\n" +
                "                \"turnOutwardUrl\":\"\",\n" +
                "                \"type\":0\n" +
                "            }\n" +
                "        ],\n" +
                "        \"nextPage\":1,\n" +
                "        \"offset\":0,\n" +
                "        \"pageNo\":1,\n" +
                "        \"pageSize\":50,\n" +
                "        \"previousPage\":1,\n" +
                "        \"totalCount\":15,\n" +
                "        \"totalPage\":1\n" +
                "    },\n" +
                "    \"msg\":\"OK\",\n" +
                "    \"success\":true\n" +
                "}";
        return JsonUtil.parseObject(s, JsfResult.class);
    }

    @Test
    public void pagingTest() {
        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(1L);
        doctorIds.add(2L);
        doctorIds.add(3L);
        doctorIds.add(4L);
        doctorIds.add(5L);
        doctorIds.add(11L);
        doctorIds.add(22L);
        System.out.println(JsonUtil.toJSONString("before="+doctorIds));

        CommonQueryDoctorListParam param = new CommonQueryDoctorListParam();
        param.setPageIndex(3);
        param.setPageSize(3);

        int totalCount = CollectionUtil.isEmpty(doctorIds) ? 0 : doctorIds.size();
        int pageIndex = Objects.isNull(param.getPageIndex()) ? 1 : param.getPageIndex();
        int pageSize = Objects.isNull(param.getPageSize()) ? 10 : param.getPageSize();
        pageIndex = pageIndex - 1;
        pageIndex = Math.min(pageIndex,totalCount / pageSize);
        Boolean hasNextPage = (pageIndex < totalCount / pageSize);
        int min = Math.min(totalCount,(pageIndex+1) * pageSize);
        if (CollectionUtil.isNotEmpty(doctorIds)) {
            doctorIds = doctorIds.subList(pageIndex * pageSize, min);
        }

        System.out.println("hasNextPage="+hasNextPage);
        System.out.println(JsonUtil.toJSONString("after="+doctorIds));
    }

    @Test
    public void commonQueryDoctorListTest() {
        //PowerMockito.when(duccUtil.getStringConfig(Mockito.any(), Mockito.any())).thenReturn(this.getDuccConfig());
        CommonQueryDoctorListParam param = new CommonQueryDoctorListParam();
        param.setUseScene("treeHole");
        param.setPin("张三");
        DoctorListResultDTO doctorListResultDTO = doctorListService.commonQueryDoctorList(param);
        System.out.println("result:"+ JsonUtil.toJSONString(doctorListResultDTO));
    }

    @Test
    public void doctorServiceSortTest () {
        List<DoctorServiceInfoClientDTO> filterDoctorService = new ArrayList<>();
        DoctorServiceInfoClientDTO d1 = new DoctorServiceInfoClientDTO();
        d1.setTelephoneServiceLength(30);
        d1.setOnSellStatus(8);
        d1.setServiceGroupId(3);
        d1.setServiceTypeId(3);
        d1.setBusinessTypeId(0);
        d1.setServiceTypeName("30分钟时效问诊");
        filterDoctorService.add(d1);
        DoctorServiceInfoClientDTO d2 = new DoctorServiceInfoClientDTO();
        d2.setTelephoneServiceLength(15);
        d2.setOnSellStatus(8);
        d2.setServiceGroupId(3);
        d2.setServiceTypeId(3);
        d2.setBusinessTypeId(0);
        d2.setServiceTypeName("15分钟时效问诊");
        filterDoctorService.add(d2);
        DoctorServiceInfoClientDTO d3 = new DoctorServiceInfoClientDTO();
        d3.setTelephoneServiceLength(50);
        d3.setOnSellStatus(8);
        d3.setServiceGroupId(3);
        d3.setServiceTypeId(3);
        d3.setBusinessTypeId(0);
        d3.setServiceTypeName("50分钟时效问诊");
        filterDoctorService.add(d3);
        System.out.println("before="+JsonUtil.toJSONString(filterDoctorService));
        List<DoctorServiceInfoClientDTO>  filterDoctorService2 = filterDoctorService.stream()
                .filter(doctorService -> (DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(doctorService.getOnSellStatus()) && doctorService.getServiceTypeId() == 3 && doctorService.getBusinessTypeId() == 0))
                .sorted(Comparator.comparing(DoctorServiceInfoClientDTO::getTelephoneServiceLength))
                .collect(Collectors.toList());
        System.out.println("after="+JsonUtil.toJSONString(filterDoctorService2));
    }

    /**
     * mock数据：ducc医生列表配置
     * @return 医生列表配置
     */
    private String getDuccConfig() {
        return "{\n" +
                "  \"floorShow\": [\n" +
                "    \"floor1\",\n" +
                "    \"floor4\",\n" +
                "    \"treeHoleButton\"\n" +
                "  ],\n" +
                "  \"floor1\": {\n" +
                "    \"marketingTags\": {\n" +
                "      \"10069\": {\n" +
                "        \"tagType\": 2,\n" +
                "        \"tagContent\": \"专科中心带头人\",\n" +
                "        \"tagSort\": 0\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"floor4\": {\n" +
                "    \"doctorGoodAtDesc\": \"擅长\"\n" +
                "  }\n" +
                "}";
    }

    /**
     * mock数据:查询医生框架信息
     */
    private List<DoctorListItemDTO> queryDoctorListByFrame() {
        List<DoctorListItemDTO> doctorListItemDTOList = new ArrayList<>();
        DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(1L);
        //医生基础信息
        DoctorBaseInfoDTO doctorBaseInfoDTO = new DoctorBaseInfoDTO();
        doctorBaseInfoDTO.setOpenRx(Boolean.TRUE);
        doctorListItemDTO.setDoctorInfo(doctorBaseInfoDTO);
        //职业信息
        List<ProfessionInfoDTO> professionInfoDTOList = new ArrayList<>();
        ProfessionInfoDTO professionInfoDTO = new ProfessionInfoDTO();
        professionInfoDTO.setProfessionType(1);
        professionInfoDTO.setProfessionName("医生");
        professionInfoDTOList.add(professionInfoDTO);
        doctorListItemDTO.setProfessionInfoList(professionInfoDTOList);
        //组装集合
        doctorListItemDTOList.add(doctorListItemDTO);
        return doctorListItemDTOList;
    }

}