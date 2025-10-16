package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.script.pagesupport.PageSupportLatestSessionFass;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.impl.PatientHealthFileServiceImpl;
import com.jd.newnethp.in.diag.export.im.dto.PidDpinNewDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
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
import java.util.HashMap;
import java.util.Map;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/7/10 18:18
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class, DuccUtil.class})
@PowerMockIgnore("javax.management.*")
public class PageSupportLatestSessionFassTest {
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private PatientHealthFileServiceImpl patientHealthFileServiceImpl;
    @InjectMocks
    private PageSupportLatestSessionFass pageSupportLatestSessionFass;

    @Test
    public void pageSupportLatestSessionFassTest() throws IllegalAccessException {
        MemberModifier.field(PageSupportLatestSessionFass.class,"duccUtil").set(pageSupportLatestSessionFass,duccUtil);
        MemberModifier.field(PageSupportLatestSessionFass.class,"patientHealthFileService").set(pageSupportLatestSessionFass,patientHealthFileServiceImpl);
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);

        //模拟有会话，返回true
        PowerMockito.when(patientHealthFileServiceImpl.queryLatestSession(Mockito.any(),Mockito.any())).thenReturn(queryLatestSession());
        Map<String, Object> result = (Map<String, Object>)pageSupportLatestSessionFass.run(createBinding());
        System.out.println("result="+result);
        Assert.assertTrue((Boolean) result.get("haveLatestSession"));

        //模拟有会话，返回false
        PowerMockito.when(patientHealthFileServiceImpl.queryLatestSession(Mockito.any(),Mockito.any())).thenReturn(queryLatestSessionNull());
        Map<String, Object> result2 = (Map<String, Object>)pageSupportLatestSessionFass.run(createBinding());
        System.out.println("result2="+result2);
        Assert.assertFalse((Boolean) result2.get("haveLatestSession"));
    }
    private Binding createBinding() {
        Binding binding = new Binding();
        Map param = new HashMap();
        JSONObject contextParam= new JSONObject();

        DiagInfoDTO diagInfo = getDiagInfoDTO();
        contextParam.put("diagInfo",diagInfo);

        param.put("contextParam",contextParam);

        binding.setVariable("param", param);
        return binding;
    }

    /**
     * 模拟有会话
     * @return
     */
    public PidDpinNewDTO queryLatestSession(){
        PidDpinNewDTO pidDpinNewDTO = new PidDpinNewDTO();
        pidDpinNewDTO.setPid(0L);
        return pidDpinNewDTO;
    }

    /**
     * 模拟无会话
     * @return
     */
    public PidDpinNewDTO queryLatestSessionNull(){
        return null;
    }

    public DiagInfoDTO getDiagInfoDTO(){
        String diagInfoDTO ="{\"businessData\":\"{\\\"phoneCountryCode\\\":\\\"86\\\"}\",\"businessIdentification\":\"0000000000\",\"businessStatus\":0,\"businessType\":0,\"cancelStatus\":0,\"channel\":3,\"created\":1688969725000,\"diagLimitTimes\":2880,\"diagType\":10000,\"diagnoseEndCode\":21,\"diagnoseEndReason\":\"完成诊断\",\"diagnoseEndTime\":1688971377000,\"diagnoseStartTime\":1688971333000,\"diagnoseStatus\":11,\"diseaseDesc\":\"支气管扩张\",\"doctorId\":295811834465,\"doctorName\":\"测试xubin23-1\",\"doctorPin\":\"1234567890ace\",\"evaluated\":false,\"evaluatedInteger\":0,\"firstDepartmentCode\":33,\"firstDepartmentName\":\"内科\",\"hasRx\":false,\"hasRxInteger\":0,\"hospitalCode\":15010074590,\"hospitalName\":\"首都医科大学附属北京中医医院\",\"id\":364584491,\"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000000\\\",\\\"businessScene\\\":67,\\\"customerTags\\\":[24],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1078876},{\\\"affiliationName\\\":\\\"慧坤和\\\",\\\"affiliation\\\":63,\\\"id\\\":1119715},{\\\"affiliationName\\\":\\\"袋鼠健康\\\",\\\"affiliation\\\":64,\\\"id\\\":1228891},{\\\"affiliationName\\\":\\\"360健康\\\",\\\"affiliation\\\":70,\\\"id\\\":1228892},{\\\"affiliationName\\\":\\\"搜狗项目\\\",\\\"affiliation\\\":40,\\\"id\\\":1228894},{\\\"affiliationName\\\":\\\"名医汇\\\",\\\"affiliation\\\":28,\\\"id\\\":1228895},{\\\"affiliationName\\\":\\\"成都快购科技有限公司\\\",\\\"affiliation\\\":428,\\\"id\\\":1229003},{\\\"affiliationName\\\":\\\"不老一族网络科技有限公司\\\",\\\"affiliation\\\":417,\\\"id\\\":1229004},{\\\"affiliationName\\\":\\\"上海助医信息网络有限公司\\\",\\\"affiliation\\\":416,\\\"id\\\":1229005},{\\\"affiliationName\\\":\\\"灵锡互联网（无锡）有限公司\\\",\\\"affiliation\\\":415,\\\"id\\\":1229006},{\\\"affiliationName\\\":\\\"播种网\\\",\\\"affiliation\\\":405,\\\"id\\\":1229007},{\\\"affiliationName\\\":\\\"泰康\\\",\\\"affiliation\\\":249,\\\"id\\\":1229008},{\\\"affiliationName\\\":\\\"浙江健康导航\\\",\\\"affiliation\\\":248,\\\"id\\\":1229009},{\\\"affiliationName\\\":\\\"轻松健康\\\",\\\"affiliation\\\":58,\\\"id\\\":1229010},{\\\"affiliationName\\\":\\\"百度\\\",\\\"affiliation\\\":4,\\\"id\\\":1229011},{\\\"affiliationName\\\":\\\"人民日报\\\",\\\"affiliation\\\":2,\\\"id\\\":1229012},{\\\"affiliationName\\\":\\\"华为软件技术有限公司\\\",\\\"affiliation\\\":438,\\\"id\\\":1389713},{\\\"affiliationName\\\":\\\"南昌妙正信息技术有限公司（大众养生网）\\\",\\\"affiliation\\\":436,\\\"id\\\":1389714},{\\\"affiliationName\\\":\\\"武汉积缕科技有限公司（问大夫）\\\",\\\"affiliation\\\":434,\\\"id\\\":1389715},{\\\"affiliationName\\\":\\\"腾讯医疗健康(深圳)有限公司\\\",\\\"affiliation\\\":722,\\\"id\\\":1468269},{\\\"affiliationName\\\":\\\"北京如易行科技有限公司（亿通行）\\\",\\\"affiliation\\\":460,\\\"id\\\":1468524},{\\\"affiliationName\\\":\\\"深圳三代人科技有限公司（小豆苗）\\\",\\\"affiliation\\\":459,\\\"id\\\":1468525},{\\\"affiliationName\\\":\\\"四川名医\\\",\\\"affiliation\\\":450,\\\"id\\\":1468526}],\\\"doctorPartnerData\\\":{},\\\"graySign\\\":\\\"1\\\",\\\"initialLimitTimes\\\":2880,\\\"isTrade\\\":2,\\\"mediaFlag\\\":{},\\\"patientInitials\\\":\\\"F\\\",\\\"patientPinyin\\\":\\\"FD\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"1\\\",\\\"productId\\\":9623156,\\\"realDoctorName\\\":\\\"测试xubin23-1\\\",\\\"receptionPin\\\":\\\"1234567890ace\\\",\\\"sceneCode\\\":\\\"basic\\\",\\\"sid\\\":\\\"dyf2-d10c5c882624d38445b47ead7a980d2b\\\",\\\"sidStyle\\\":2,\\\"submitOrgId\\\":\\\"0\\\"}\",\"innerBusinessDataInfo\":{\"autoReferral\":1,\"businessGraySign\":\"00000000\",\"businessScene\":67,\"customerTags\":[24],\"doctorAffiliationList\":[{\"affiliationName\":\"京东互医\",\"affiliation\":3,\"id\":1078876},{\"affiliationName\":\"慧坤和\",\"affiliation\":63,\"id\":1119715},{\"affiliationName\":\"袋鼠健康\",\"affiliation\":64,\"id\":1228891},{\"affiliationName\":\"360健康\",\"affiliation\":70,\"id\":1228892},{\"affiliationName\":\"搜狗项目\",\"affiliation\":40,\"id\":1228894},{\"affiliationName\":\"名医汇\",\"affiliation\":28,\"id\":1228895},{\"affiliationName\":\"成都快购科技有限公司\",\"affiliation\":428,\"id\":1229003},{\"affiliationName\":\"不老一族网络科技有限公司\",\"affiliation\":417,\"id\":1229004},{\"affiliationName\":\"上海助医信息网络有限公司\",\"affiliation\":416,\"id\":1229005},{\"affiliationName\":\"灵锡互联网（无锡）有限公司\",\"affiliation\":415,\"id\":1229006},{\"affiliationName\":\"播种网\",\"affiliation\":405,\"id\":1229007},{\"affiliationName\":\"泰康\",\"affiliation\":249,\"id\":1229008},{\"affiliationName\":\"浙江健康导航\",\"affiliation\":248,\"id\":1229009},{\"affiliationName\":\"轻松健康\",\"affiliation\":58,\"id\":1229010},{\"affiliationName\":\"百度\",\"affiliation\":4,\"id\":1229011},{\"affiliationName\":\"人民日报\",\"affiliation\":2,\"id\":1229012},{\"affiliationName\":\"华为软件技术有限公司\",\"affiliation\":438,\"id\":1389713},{\"affiliationName\":\"南昌妙正信息技术有限公司（大众养生网）\",\"affiliation\":436,\"id\":1389714},{\"affiliationName\":\"武汉积缕科技有限公司（问大夫）\",\"affiliation\":434,\"id\":1389715},{\"affiliationName\":\"腾讯医疗健康(深圳)有限公司\",\"affiliation\":722,\"id\":1468269},{\"affiliationName\":\"北京如易行科技有限公司（亿通行）\",\"affiliation\":460,\"id\":1468524},{\"affiliationName\":\"深圳三代人科技有限公司（小豆苗）\",\"affiliation\":459,\"id\":1468525},{\"affiliationName\":\"四川名医\",\"affiliation\":450,\"id\":1468526}],\"doctorPartnerData\":{},\"graySign\":\"1\",\"initialLimitTimes\":2880,\"isTrade\":2,\"mediaFlag\":{},\"patientInitials\":\"F\",\"patientPinyin\":\"FD\",\"payTimeOut\":900,\"persistenceType\":\"1\",\"productId\":9623156,\"realDoctorName\":\"测试xubin23-1\",\"receptionPin\":\"1234567890ace\",\"sceneCode\":\"basic\",\"sid\":\"dyf2-d10c5c882624d38445b47ead7a980d2b\",\"sidStyle\":2,\"submitOrgId\":\"0\"},\"modified\":1688971377000,\"needRx\":false,\"needRxInteger\":0,\"operator\":false,\"orderDueSum\":0.000000,\"orderId\":274695646846,\"orderSum\":0.000000,\"orderTime\":1688969726000,\"orderType\":135,\"patientAgeString\":\"32岁\",\"patientBirthday\":662659200000,\"patientId\":12747166617127,\"patientName\":\"发的\",\"patientPhone\":\"15901035573\",\"patientSex\":1,\"payStatus\":82,\"payTime\":1688969725000,\"payType\":4,\"paymentTimeoutCountdown\":0,\"platformDiagId\":2223015310261175,\"receptionDoctorId\":295811834465,\"receptionDoctorName\":\"测试xubin23-1\",\"receptionDoctorPin\":\"1234567890ace\",\"receptionFirstDepartmentCode\":33,\"receptionFirstDepartmentName\":\"内科\",\"receptionHospitalCode\":15010074590,\"receptionHospitalName\":\"首都医科大学附属北京中医医院\",\"receptionSecondDepartmentCode\":7300072,\"receptionSecondDepartmentName\":\"呼吸内科\",\"receptionSkuId\":9623156,\"rxStatus\":0,\"secondDepartmentCode\":7300072,\"secondDepartmentName\":\"呼吸内科\",\"serviceType\":1,\"sid\":\"dyf2-d10c5c882624d38445b47ead7a980d2b\",\"skuId\":9623156,\"status\":1,\"subsystemDiagSource\":1,\"tenantType\":\"JD8888\",\"topicType\":1,\"userPhone\":\"15901035573\",\"userPin\":\"ZSDLC\",\"venderId\":8888,\"version\":6}";
        DiagInfoDTO doctorServiceInfoConfig = JsonUtil.parseObject(diagInfoDTO, new TypeReference<DiagInfoDTO>() {});
        return doctorServiceInfoConfig;
    }

}
