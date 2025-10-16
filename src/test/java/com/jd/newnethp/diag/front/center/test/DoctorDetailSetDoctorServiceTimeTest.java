package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.script.doctordetail.DoctorDetailSetDoctorServiceTime;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl.DoctorSearchRpcImpl;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.impl.SurveyPlanRpcServiceImpl;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberModifier;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/6/25 10:38
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class DoctorDetailSetDoctorServiceTimeTest {
    @Mock
    private SurveyPlanRpcServiceImpl surveyPlanRpcServiceImpl;
    @Mock
    private DoctorSearchRpcImpl doctorSearchRpcImpl;
    @InjectMocks
    private DoctorDetailSetDoctorServiceTime doctorDetailSetDoctorServiceTime;
    @Test
    public void doctorDetailSetDoctorServiceTimeTest() throws Throwable{
        MemberModifier.field(DoctorDetailSetDoctorServiceTime.class,"surveyPlanRpcService").set(doctorDetailSetDoctorServiceTime,surveyPlanRpcServiceImpl);
        MemberModifier.field(DoctorDetailSetDoctorServiceTime.class,"doctorSearchRpc").set(doctorDetailSetDoctorServiceTime,doctorSearchRpcImpl);
        //mock 取随访活动时间
        PowerMockito.when(surveyPlanRpcServiceImpl.queryTemplateBySkuId(Mockito.any())).thenReturn(this.queryTemplateBySkuId());
        //mock 与咨询服务取主数据时间
        PowerMockito.when(doctorSearchRpcImpl.queryDoctorServiceBySkuId(Mockito.any())).thenReturn(this.queryDoctorServiceBySkuId());

        DoctorDetailConfigDTO response = (DoctorDetailConfigDTO)doctorDetailSetDoctorServiceTime.run(createBinding());
        List<Services> serviceList = response.getServiceList();
        for(Services services : serviceList){

            if(ServiceTypeEnum.SUPPLEMENT.getId() == services.getServiceTypeId() && BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType() == services.getBusinessTypeId()){
                String serviceSceneTime = services.getServiceSceneTime();
                Assert.assertEquals(serviceSceneTime,"31天");
            }
            if("mainSceneCode".equals(services.getMainSceneCode())){
                String serviceSceneTime = services.getServiceSceneTime();
                Assert.assertEquals(serviceSceneTime,"10分钟");
            }

            if(services.getVolunteerActiveDiagTime() != null) {
                String serviceSceneTime = services.getServiceSceneTime();
                Assert.assertEquals(serviceSceneTime,"36小时");
            }


        }

    }
    private Binding createBinding() {
        Binding binding = new Binding();
        binding.setVariable("doctorDetailConfigDTO", getDoctorDetailConfigDTO());
        binding.setVariable("doctorDetailModuleDTO", getDoctorDetailModuleDTO());
        return binding;
    }

    /**
     * mock响应数据
     * @return
     */
    private DoctorDetailConfigDTO getDoctorDetailConfigDTO(){
        String doctorDetailConfigDTOConfig = "{\"departmentId\":33,\"doctorAuthenticationList\":[{\"authenticationName\":\"执业证\",\"content\":\"执业证书编号：3773******88\",\"icon\":\"https://img13.360buyimg.com/imagetools/jfs/t1/174278/38/30696/6576/63539c7fE885f69c0/81cf212aa703b196.png\",\"type\":\"2\"}],\"doctorDescList\":[{\"content\":\"测试\",\"title\":\"专业擅长\",\"type\":\"goodAt\"},{\"content\":\"冲冲冲\",\"title\":\"个人简介\",\"type\":\"doctorResume\"}],\"doctorId\":370513662004,\"doctorPin\":\"娜丽莎勒\",\"doctorProfession\":true,\"doctorServiceDataList\":[{\"content\":\"100%\",\"title\":\"好评率\"},{\"content\":\"1\",\"title\":\"接诊量\"}],\"doctorTagList\":[{\"tagBackgroundUrl\":\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACMAAAAhCAMAAABkz+JgAAAAtFBMVEUAAAAgifkfivofivkji/4fiPggifkii/sgiPkgifkgifkfifofiPkfifkeifkhivogifogivkwr/8giPkfifkfiPgfifofifkgifkgifkgiPkhifspj/8rlf8kkv8giPkgi/sgiv8fiPj1+PsukPjx9/vV6Put0vqCvPpQovnu9fve7PvF3/q21/qHvvp6uPpssflgqvlbqPg1lfjj7/vh7vu82vufy/qQxPllrflLn/kpjfhGXmxNAAAAInRSTlMAgL+JIeeyNfnwevje18xmXk0F0MW/taSGdlhFGQwHn0AYagQ+EwAAATNJREFUOMvN0tlSwkAQheEegwmJ7DuIqKcjmwoI7r7/e9lNMmZxSm79Ciah+GvSlYQSHe8cJdVeQAUeHMJpoTmHS5MSoyr+VquQJCdEhJOMNkTHcsfMLzHEcs0LPZ4RmWLzxGIvJ3s5zt0N4jXzEjg8M999uhr1wLw4rrxFqenY5k2v8S7JI2wzAiK9e4FttvL3h3zv45/GB5q6eLZZsUwinxUSfboNdYuJnN+kzRcLnTs1mA2AOhE15Id9pHPOhhGNuixtaSq557mww2RkEI0asDZ2GOtiTKmJL3ult3qTC7pehXJaUAd+zZJ6h0p8qF2c7RJQ2VUXRS2i35GfL8I2ObVqsIYyrNusfa1BbWwLt+TlpP/QTJvGGG36xkSXziQIkTd0NT0UuXaqlprIOW2mOPk368VaThNW3n4AAAAASUVORK5CYII=\",\"tagContent\":\"可开方\",\"tagSort\":0,\"tagType\":1}],\"extendInfo\":{\"doctorVideoPic\":\"https://img11.360buyimg.com/imagetools/jfs/t1/91221/2/37652/309067/646de772Fefa69de5/e173dfe9024e9ad7.png\"},\"famous\":false,\"fastRx\":true,\"floatingWindowInfos\":[{\"floatingWindowName\":\"义诊\",\"floatingWindowType\":\"charityClinics\",\"imgUrl\":\"\",\"tagUrl\":\"\"}],\"followed\":false,\"hospitalId\":16510001203,\"hospitalName\":\"测试医院0616\",\"imageUrl\":\"jfs/t1/219227/8/28227/60973/6474403eF7f3ca996/effb90be865a2685.jpg\",\"isStar\":false,\"lowestSku\":100062345573,\"name\":\"测试阿娜\",\"patientDiaryUrl\":\"\",\"professionName\":\"医生\",\"professionType\":1,\"riskDoctor\":0,\"secondDepartId\":7300074,\"secondDepartName\":\"神经内科\",\"sectionName\":\"神经内科\",\"serviceInviteStatus\":false,\"serviceList\":[{\"activityEndTime\":1689436799000,\"activityId\":1208855115500416,\"activityRemainingNum\":15,\"activityStartTime\":1689091200000,\"activityType\":1,\"businessTypeId\":0,\"comerMarkType\":1,\"currentPrice\":\"9.90\",\"desc\":\"{time}多轮沟通\",\"doctorId\":370513662004,\"doctorServiceType\":1,\"isJdVolunteer\":false,\"jdPrice\":\"10\",\"jdVolunteer\":false,\"mainSceneCode\":\"basic\",\"onSellStatus\":8,\"priceDesc\":\"\",\"sceneCode\":\"basic\",\"serviceGroupId\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文义诊\",\"skuId\":100059819851,\"skuImg\":\"https://img12.360buyimg.com/imagetools/jfs/t1/77984/7/22391/3689/63105bffE5d8f1e8a/9964afafedfe8ece.png\",\"skuLinkUrl\":\"https://hospital-yf.healthjd.com/smk/inquiry/im?doctorId=370513662004&businessType=&serviceType=1&doctorPin=&skuId=100059819851&secondDepartmentId=&name=\",\"skuName\":\"测试阿娜 神经内科 主任医师 测试医院0616\",\"sourceId\":1,\"sourceName\":\"京东\",\"splitChar\":\"/\",\"volunteerActiveDiagTime\":2160},{\"businessTypeId\":0,\"comerMarkType\":2,\"currentPrice\":\"0\",\"desc\":\"电话沟通更高效\",\"doctorId\":370513662004,\"doctorServiceType\":1,\"isJdVolunteer\":false,\"jdPrice\":\"0\",\"jdVolunteer\":false,\"mainSceneCode\":\"basic\",\"onSellStatus\":8,\"sceneCode\":\"basic\",\"serviceGroupId\":3,\"serviceTypeId\":3,\"serviceTypeName\":\"电话问诊\",\"skuId\":100060343759,\"skuImg\":\"https://img10.360buyimg.com/imagetools/jfs/t1/161082/33/29988/3522/63105cdaE5288379d/aef38a73f1eba755.png\",\"skuLinkUrl\":\"https://hospital-yf.healthjd.com/smk/referral/phoneinquiry?doctorId=370513662004&skuId=100060343759\",\"skuName\":\"测试阿娜 神经内科 主任医师 测试医院0616\",\"sourceId\":1,\"sourceName\":\"京东\",\"splitChar\":\"\"},{\"businessTypeId\":0,\"comerMarkType\":2,\"currentPrice\":\"0\",\"desc\":\"面对面沟通更直观\",\"doctorId\":370513662004,\"doctorServiceType\":1,\"isJdVolunteer\":false,\"jdPrice\":\"0\",\"jdVolunteer\":false,\"mainSceneCode\":\"basic\",\"onSellStatus\":8,\"priceDesc\":\"\",\"sceneCode\":\"basic\",\"serviceGroupId\":2,\"serviceTypeId\":2,\"serviceTypeName\":\"视频问诊\",\"skuId\":100062345573,\"skuImg\":\"https://img11.360buyimg.com/imagetools/jfs/t1/66106/29/22178/3633/63105d86E371547db/42bb3a7a4786436b.png\",\"skuLinkUrl\":\"https://hospital-yf.healthjd.com/smk/referral/videoinquiry?doctorId=370513662004&skuId=100062345573\",\"skuName\":\"测试阿娜 神经内科 主任医师 测试医院0616\",\"sourceId\":1,\"sourceName\":\"京东\",\"splitChar\":\"/\"}],\"star\":false,\"status\":1,\"teacherId\":1,\"teacherTitle\":\"主任医师\",\"tenantId\":\"JD1000\"}";
        DoctorDetailConfigDTO doctorDetailConfigDTO = JsonUtil.parseObject(doctorDetailConfigDTOConfig, new TypeReference<DoctorDetailConfigDTO>() {});
        return doctorDetailConfigDTO;
    }

    /**
     * mock主数据数据
     * @return
     */
    private DoctorServiceInfoClientDTO queryDoctorServiceBySkuId(){
        String doctorServiceInfoClientDTOString = "{\"businessTypeId\":0,\"canOpenRx\":false,\"created\":1684743146000,\"currentPrice\":30.00,\"doctorId\":361113350126,\"jdPrice\":30.000000,\"onSellStatus\":8,\"originDocId\":\"361113685642\",\"originPrice\":30.000000,\"sceneCode\":\"prePsyCounsel\",\"sceneCodeName\":\"\",\"serviceGroupId\":1100,\"serviceLength\":600,\"serviceType\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":100053307602,\"skuImg\":\"jfs/t1/93841/37/38633/21751/646b23e9Fb8b48c9d/be7a034d18091af9.png\",\"skuName\":\"余婷婷 临床心理科 三级心理咨询师 京东健康心理咨询团队\",\"sourceId\":1,\"sourceName\":\"京东\",\"telephoneServiceLength\":172800,\"tenantId\":\"JD8888\"}";
        DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = JsonUtil.parseObject(doctorServiceInfoClientDTOString, new TypeReference<DoctorServiceInfoClientDTO>() {});
        return doctorServiceInfoClientDTO;
    }


    /**
     * 随访mock数据
     * @return
     */
    private SurveyTemplateDTO queryTemplateBySkuId(){
        String surveyTemplateDTOString = "{\"businessLine\":1,\"containDoctorTask\":0,\"contentSlotImages\":[{\"imgUrl\":\"\",\"tag\":\"s1\"},{\"imgUrl\":\"\",\"tag\":\"s2\"}],\"doctorLeaveMsg\":\"减重是一个长期的过程，需要结合每个人的情况制定合适的运动、饮食方案，必要时也可以配合药物治疗。请根据收到的康复指导，定期找我复诊（康复指导中含问诊轮次）。我将为您进行效果评估和进一步治疗建议，祝您成功减重！\",\"endDelayDays\":0,\"firstDepartmentId\":33,\"firstDepartmentName\":\"内科\",\"hasReward\":1,\"headerImgUrl\":\"\",\"id\":19194,\"itemCounts\":[{\"doctorTypeCount\":0,\"itemType\":2,\"typeCount\":5,\"userTypeCount\":5},{\"doctorTypeCount\":0,\"itemType\":3,\"typeCount\":5,\"userTypeCount\":5},{\"doctorTypeCount\":0,\"itemType\":4,\"typeCount\":8,\"userTypeCount\":8}],\"itemPhaseTotalCount\":5,\"parentTemplateId\":0,\"planStandard\":3,\"rewardCounts\":[{\"maxRewardDesc\":\"100\",\"rewardCount\":100,\"rewardName\":\"京豆\",\"rewardType\":1}],\"rewardExpireType\":1,\"rewardSendType\":3,\"secondDepartmentId\":7300078,\"secondDepartmentName\":\"内分泌科\",\"skuId\":100060035151,\"skuPrice\":5.00,\"surveySummaryStatus\":1,\"taskDays\":31,\"templateId\":1177735444698373,\"templateName\":\"减重管理30天服务\",\"templateRewards\":[{\"rewardBelongType\":2,\"rewardCount\":10,\"rewardName\":\"追问包\",\"rewardParam\":\"{}\",\"rewardType\":3,\"templateId\":1177735444698373}],\"tenantType\":\"JD8888\",\"totalUseCount\":66,\"visibleType\":3}";
        SurveyTemplateDTO surveyTemplateDTO = JsonUtil.parseObject(surveyTemplateDTOString, new TypeReference<SurveyTemplateDTO>() {});
        return surveyTemplateDTO;
    }


    /**
     * mock配置信息
     * @return
     */
    private DoctorDetailModuleDTO getDoctorDetailModuleDTO(){
        String doctorDetailModuleDTOConfig = "{\"channel\":3,\"doctorAfterComponentList\":[\"serviceFilterList\",\"serviceFilter\",\"reSetServiceTitle\",\"doctorDetailSetDoctorServiceTime\"],\"doctorDetailConfig\":{\"doctorDesc\":[{\"title\":\"专业擅长\",\"type\":\"goodAt\",\"content\":\"${pefer}\"},{\"title\":\"个人简介\",\"type\":\"doctorResume\",\"content\":\"${description}\"}],\"afterBuild\":[\"serviceFilterList\",\"serviceFilter\",\"reSetServiceTitle\",\"doctorDetailSetDoctorServiceTime\"],\"floatingWindow\":{\"charityClinics\":{\"imgUrl\":\"\",\"floatingWindowName\":\"义诊\",\"targetUrl\":\"\"}},\"doctorHead\":{\"doctorServiceDataConfig\":{\"showFlag\":\"true\"},\"famousTag\":[{\"tagContent\":\"首席名医天团\",\"tagId\":10068,\"tagType\":2,\"showFlag\":false,\"tagBackgroundUrl\":\"https://img10.360buyimg.com/imagetools/jfs/t1/161110/18/20565/19430/6082314eE780199c5/403bb4ce255d0e74.png\"},{\"tagContent\":\"专科中心带头人\",\"tagId\":10069,\"tagType\":2,\"showFlag\":true,\"tagBackgroundUrl\":\"https://img13.360buyimg.com/imagetools/jfs/t1/162458/38/20369/20659/6082314eE10528f78/fca39dfb7ef47769.png\"}],\"doctorWorkStatusConfig\":{\"showFlag\":\"true\",\"offlinePrompt\":\"医生为全职医生，当前时段为医生休息时间，医生上班后会回复您哦\"},\"hospitalTags\":{\"0\":{\"tagContent\":\"百强医院\",\"tagType\":2,\"showFlag\":true,\"tagBackgroundUrl\":\"\"},\"2\":{\"tagContent\":\"中医院排名TOP10\",\"tagType\":2,\"showFlag\":true,\"tagBackgroundUrl\":\"\"}},\"doctorFollowStatusConfig\":{\"showFlag\":\"true\"},\"tag\":[{\"tagContent\":\"三甲\",\"showRule\":\"compareString('${doctor.hospitalGradeId}','3')\",\"showRuleNew\":\"strEq(doctor.hospitalGradeId,'3')\",\"tagType\":1,\"tagBackgroundUrl\":\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAB4AAAAkCAMAAACpD3pbAAAAeFBMVEUAAAAfifkfiPkgifkgiPkgiPkfiPkfifgfifkiivgji/8lj/8ykf8fiPggifkgifkgifkhjPogifggifkfiPgfifgfifkhiPggivofifkhi/gjiPskjPkgj/8gifggiPghivsfiPj1+PuKwPlrsPnw9vuOw/nr8/uztbwJAAAAIXRSTlMA+/WG+PHu6rElHRQK5dfSrDHh2MOcj3RgWU06KhDCuT2EXN+NAAAAy0lEQVQ4y6XTyQ6DIBSF4aPYOg8dnLUtOL3/G7YhGsUCLvw3hHwhdwFgW00eD1JDVlClNuXZaRWI5heOSTeZTuEv5uZPKumZuz8kEVUWEVBtejZgCPu+13HPWK/hjrFuu7dgnWDziM0TfJl5HJjQMM584evEdk0L605fOctnc76eYPuIIx3HIDom8Cz1fVseQNSvhQAIYqoo5r/BC+UaeuA1d5neG8z5zr86PtZKW8SwhFCbGSsaWYt9brJo4kLW7c2H3qDq80oEPOoLqaFpFzHlFfoAAAAASUVORK5CYII=\"},{\"tagContent\":\"可开方\",\"showRule\":\"compareString('${doctor.fastRx}','true')\",\"showRuleNew\":\"strEq(doctor.fastRx,'true')\",\"tagType\":1,\"tagBackgroundUrl\":\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACMAAAAhCAMAAABkz+JgAAAAtFBMVEUAAAAgifkfivofivkji/4fiPggifkii/sgiPkgifkgifkfifofiPkfifkeifkhivogifogivkwr/8giPkfifkfiPgfifofifkgifkgifkgiPkhifspj/8rlf8kkv8giPkgi/sgiv8fiPj1+PsukPjx9/vV6Put0vqCvPpQovnu9fve7PvF3/q21/qHvvp6uPpssflgqvlbqPg1lfjj7/vh7vu82vufy/qQxPllrflLn/kpjfhGXmxNAAAAInRSTlMAgL+JIeeyNfnwevje18xmXk0F0MW/taSGdlhFGQwHn0AYagQ+EwAAATNJREFUOMvN0tlSwkAQheEegwmJ7DuIqKcjmwoI7r7/e9lNMmZxSm79Ciah+GvSlYQSHe8cJdVeQAUeHMJpoTmHS5MSoyr+VquQJCdEhJOMNkTHcsfMLzHEcs0LPZ4RmWLzxGIvJ3s5zt0N4jXzEjg8M999uhr1wLw4rrxFqenY5k2v8S7JI2wzAiK9e4FttvL3h3zv45/GB5q6eLZZsUwinxUSfboNdYuJnN+kzRcLnTs1mA2AOhE15Id9pHPOhhGNuixtaSq557mww2RkEI0asDZ2GOtiTKmJL3ult3qTC7pehXJaUAd+zZJ6h0p8qF2c7RJQ2VUXRS2i35GfL8I2ObVqsIYyrNusfa1BbWwLt+TlpP/QTJvGGG36xkSXziQIkTd0NT0UuXaqlprIOW2mOPk368VaThNW3n4AAAAASUVORK5CYII=\"},{\"tagContent\":\"不可开方\",\"showRule\":\"compareString('${doctor.fastRx}','false')\",\"showRuleNew\":\"strEq(doctor.fastRx,'false')\",\"tagType\":5,\"tagBackgroundUrl\":\"\"},{\"tagContent\":\"名医\",\"showRule\":\"compareString('${doctor.famous}','true')\",\"showRuleNew\":\"strEq(doctor.famous,'true')\",\"tagType\":3,\"tagBackgroundUrl\":\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACMAAAAhCAMAAABkz+JgAAAAtFBMVEUAAAAgifkfivofivkji/4fiPggifkii/sgiPkgifkgifkfifofiPkfifkeifkhivogifogivkwr/8giPkfifkfiPgfifofifkgifkgifkgiPkhifspj/8rlf8kkv8giPkgi/sgiv8fiPj1+PsukPjx9/vV6Put0vqCvPpQovnu9fve7PvF3/q21/qHvvp6uPpssflgqvlbqPg1lfjj7/vh7vu82vufy/qQxPllrflLn/kpjfhGXmxNAAAAInRSTlMAgL+JIeeyNfnwevje18xmXk0F0MW/taSGdlhFGQwHn0AYagQ+EwAAATNJREFUOMvN0tlSwkAQheEegwmJ7DuIqKcjmwoI7r7/e9lNMmZxSm79Ciah+GvSlYQSHe8cJdVeQAUeHMJpoTmHS5MSoyr+VquQJCdEhJOMNkTHcsfMLzHEcs0LPZ4RmWLzxGIvJ3s5zt0N4jXzEjg8M999uhr1wLw4rrxFqenY5k2v8S7JI2wzAiK9e4FttvL3h3zv45/GB5q6eLZZsUwinxUSfboNdYuJnN+kzRcLnTs1mA2AOhE15Id9pHPOhhGNuixtaSq557mww2RkEI0asDZ2GOtiTKmJL3ult3qTC7pehXJaUAd+zZJ6h0p8qF2c7RJQ2VUXRS2i35GfL8I2ObVqsIYyrNusfa1BbWwLt+TlpP/QTJvGGG36xkSXziQIkTd0NT0UuXaqlprIOW2mOPk368VaThNW3n4AAAAASUVORK5CYII=\"}],\"authentications\":[{\"showRule\":\"compareString('${authentication.qualifications}','true')\",\"authenticationName\":\"资格证\",\"showRuleNew\":\"strEq(authentication.qualifications,'true')\",\"icon\":\"https://img14.360buyimg.com/imagetools/jfs/t1/172281/26/30402/6558/63539c7aE73490098/6c599dd0a45866c1.png\",\"type\":\"1\",\"content\":\"\"},{\"showRule\":\"compareString('${authentication.practice}','true')\",\"authenticationName\":\"执业证\",\"showRuleNew\":\"strEq(authentication.practice,'true')\",\"icon\":\"https://img13.360buyimg.com/imagetools/jfs/t1/174278/38/30696/6576/63539c7fE885f69c0/81cf212aa703b196.png\",\"type\":\"2\",\"content\":\"执业证书编号：${practiceCode}\"}]},\"doctorService\":{\"afterSortService\":{\"4-23\":4,\"1-0-applyPrescribe\":3,\"1-0-examineMinutely\":2,\"1-13\":13,\"1-0-prePsyCounsel\":1,\"1-0-sessionRound\":6,\"1-30\":9,\"servicePackage\":11,\"1-0\":5,\"2-0\":10,\"3-0\":7,\"4-19\":12,\"1-8\":8},\"excludeScene\":[\"overseas\",\"physicalReportBasic\",\"clinic\",\"tcmCustomer\",\"diagFurtherConsult\",\"familyDoctorTeam\"],\"excludeMarkScene\":[\"clinic\",\"tcmCustomer\"],\"tenantExcludeScene\":{\"JD8888\":\"tcmCustomer\"},\"showServiceList\":[{\"1-0\":{\"ext\":{\"num\":\"剩${avtivity.num}个\",\"activityName\":\"${activity.name}\"},\"splitChar\":\"/\",\"volunteerActiveDesc\":\"{time}多轮沟通\",\"subListInfo\":{\"1-0-basic\":2880},\"icon\":\"https://img12.360buyimg.com/imagetools/jfs/t1/77984/7/22391/3689/63105bffE5d8f1e8a/9964afafedfe8ece.png\",\"skuLinkUrl\":\"https://hospital-yf.healthjd.com/smk/inquiry/im?doctorId=${doctorId}&businessType=${businessType}&serviceType=${serviceTypeId}&doctorPin=${doctorPin}&skuId=${skuId}&secondDepartmentId=${secondDepartId}&name=${doctorName}\",\"excludeSubList\":[],\"useVolunteerActiveDiagTime\":true,\"name\":\"图文问诊\",\"name2\":\"图文咨询\",\"volunteerActiveName\":\"图文义诊\",\"getMainDataServiceTime\":true,\"priceDesc\":\"\",\"desc\":\"{time}多轮沟通\"}},{\"2-0\":{\"skuLinkUrl\":\"https://hospital-yf.healthjd.com/smk/referral/videoinquiry?doctorId=${doctorId}&skuId=${skuId}\",\"splitChar\":\"/\",\"subListInfo\":{\"2-0-basic\":15},\"excludeSubList\":[],\"icon\":\"https://img11.360buyimg.com/imagetools/jfs/t1/66106/29/22178/3633/63105d86E371547db/42bb3a7a4786436b.png\",\"name\":\"视频问诊\",\"name2\":\"视频咨询\",\"priceDesc\":\"\",\"desc\":\"面对面沟通更直观\"}},{\"3-0\":{\"skuLinkUrl\":\"https://hospital-yf.healthjd.com/smk/referral/phoneinquiry?doctorId=${doctorId}&skuId=${skuId}\",\"splitChar\":\"\",\"subListInfo\":{\"3-0-basic\":0},\"excludeSubList\":[],\"icon\":\"https://img10.360buyimg.com/imagetools/jfs/t1/161082/33/29988/3522/63105cdaE5288379d/aef38a73f1eba755.png\",\"name\":\"电话问诊\",\"name2\":\"电话咨询\",\"desc\":\"电话沟通更高效\"}}],\"markSceneConfig\":{\"1-0-examineMinutely\":\"14天有效\"},\"tenantSource\":{},\"beforeSortService\":{\"4-23\":13,\"1-0-applyPrescribe\":12,\"1-0-examineMinutely\":11,\"1-13\":10,\"1-0-prePsyCounsel\":1,\"1-0-sessionRound\":3,\"1-30\":6,\"servicePackage\":8,\"1-0\":2,\"2-0\":7,\"3-0\":4,\"4-19\":9,\"1-8\":5}},\"floor\":[\"doctorHeadNew\",\"doctorDetailServiceInfo\",\"doctorDesc\",\"floatingWindow\",\"doctorStatus\",\"doctorPatientDiary\",\"doctorServiceData\",\"doctorTags\",\"doctorDetailVegaGoodAtTag\",\"doctorDetailVegaConsultationMode\",\"DoctorDetailVegaVideoImg\"],\"serviceFilterRule\":[{\"coexistB\":[\"1-8\"],\"coexistA\":[\"1-30\"]}]},\"doctorModuleList\":[\"doctorHeadNew\",\"doctorDetailServiceInfo\",\"doctorDesc\",\"floatingWindow\",\"doctorStatus\",\"doctorPatientDiary\",\"doctorServiceData\",\"doctorTags\",\"doctorDetailVegaGoodAtTag\",\"doctorDetailVegaConsultationMode\",\"DoctorDetailVegaVideoImg\"],\"logId\":\"0b874a52ljz370xv-6442\",\"pin\":\"1012651198_m\"}";
        DoctorDetailModuleDTO doctorDetailModuleDTO = JsonUtil.parseObject(doctorDetailModuleDTOConfig, new TypeReference<DoctorDetailModuleDTO>() {});
        return doctorDetailModuleDTO;
    }

}
