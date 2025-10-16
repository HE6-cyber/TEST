package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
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

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

/**
 * @author songyuntong1
 * @date 2022-11-17 19:49
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class CommonOrderListServiceImplTest {
    @InjectMocks
    private CommonOrderListServiceImpl commonOrderListService;
    @Mock
    private DuccUtil duccUtil;

    @Test
    public void generateButtonShieldConfig(){
        DiagInfoDTO diagInfoDTO = JsonUtil.parseObject("{\"businessData\":\"{\\\"businessScene\\\":120,\\\"rightPackageId\\\":\\\"130037103198225\\\",\\\"graySign\\\":3,\\\"customerPin\\\":\\\"in_right\\\",\\\"rightId\\\":\\\"130037103723233\\\",\\\"servicePackageId\\\":130037103198225}\",\"businessIdentification\":\"0000000000\",\"cancelStatus\":0,\"diagType\":10015,\"diagnoseStatus\":11,\"diseaseDesc\":\"测试转诊语音通话\",\"doctorId\":263511062412,\"doctorName\":\"测试huqingpeng-2\",\"doctorPin\":\"hqpM8010\",\"firstDepartmentCode\":35,\"firstDepartmentName\":\"其他科\",\"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000000\\\",\\\"businessScene\\\":120,\\\"customerTags\\\":[],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":749061}],\\\"doctorPartnerData\\\":{},\\\"endOrgId\\\":\\\"750\\\",\\\"familyServiceCardInnerData\\\":{\\\"beneficialId\\\":130037103723233,\\\"beneficialName\\\":\\\"个人版京东健康专家会诊预发\\\",\\\"beneficialProvider\\\":136,\\\"packageId\\\":130037103198225,\\\"relationDoctorId\\\":263511062412,\\\"relationDoctorName\\\":\\\"测试huqingpeng-2\\\",\\\"relationDoctorPin\\\":\\\"hqpM8010\\\"},\\\"gid\\\":\\\"1060001268690\\\",\\\"initialLimitTimes\\\":1440,\\\"isTrade\\\":12,\\\"patientInitials\\\":\\\"C\\\",\\\"patientPinyin\\\":\\\"CLYH\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"1\\\",\\\"productId\\\":9166816,\\\"realDoctorName\\\":\\\"测试huqingpeng-2\\\",\\\"receptionPin\\\":\\\"hqpM8010\\\",\\\"sceneCode\\\":\\\"basic\\\",\\\"sidStyle\\\":19,\\\"submitOrgId\\\":\\\"0\\\"}\",\"orderId\":256674068288,\"orderTime\":1668069391000,\"patientBirthday\":1664899200000,\"patientId\":12505129928835,\"patientName\":\"畅聊一号\",\"patientSex\":1,\"payStatus\":82,\"platformDiagId\":219885330874841,\"receptionDoctorId\":263511062412,\"receptionDoctorName\":\"测试huqingpeng-2\",\"receptionFirstDepartmentName\":\"其他科\",\"receptionHospitalName\":\"天津市中西医结合医院\",\"receptionSecondDepartmentName\":\"护理咨询\",\"secondDepartmentCode\":7300115,\"secondDepartmentName\":\"护理咨询\",\"serviceType\":1,\"tenantType\":\"JD8888\",\"userPin\":\"jdhapp3045\"}", DiagInfoDTO.class);
        NethpDiagInfo nethpDiagInfo = new NethpDiagInfo();
        nethpDiagInfo.setBusinessData(diagInfoDTO.getBusinessData());
        nethpDiagInfo.setInnerBusinessDataInfo(diagInfoDTO.getInnerBusinessDataInfo());
        nethpDiagInfo.setOrderId(diagInfoDTO.getOrderId());
        System.out.println("nethpDiagInfo:");
        System.out.println(JsonUtil.toJSONString(nethpDiagInfo));
        CommonOrderListServiceImpl.ButtonShieldConfig buttonShieldConfig = new CommonOrderListServiceImpl.ButtonShieldConfig();
        buttonShieldConfig.setShieldKeyPath("businessData.graySign");
        HashSet<String> shieldIndicators = new HashSet<>();
        shieldIndicators.add("3");
        HashSet<String> shieldButtons = new HashSet<>();
        shieldButtons.add("evaluate");
        shieldButtons.add("review");
        buttonShieldConfig.setShieldIndicators(shieldIndicators);
        buttonShieldConfig.setShieldButtons(shieldButtons);
        ArrayList<CommonOrderListServiceImpl.ButtonShieldConfig> buttonShieldConfigs = new ArrayList<>();
        buttonShieldConfigs.add(buttonShieldConfig);
        System.out.println(JsonUtil.toJSONString(buttonShieldConfigs));

    }

    @Test
    public void testButtonShield() throws Exception {
        //构造数据
        NethpDiagInfo nethpDiagInfo = JsonUtil.parseObject("{\"businessData\":\"{\\\"businessScene\\\":120,\\\"rightPackageId\\\":\\\"130037103198225\\\",\\\"graySign\\\":3,\\\"customerPin\\\":\\\"in_right\\\",\\\"rightId\\\":\\\"130037103723233\\\",\\\"servicePackageId\\\":130037103198225}\",\"orderId\":256674068288,\"version\":0}", NethpDiagInfo.class);
        Mockito.when(duccUtil.getStringConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn("[{\"shieldButtons\":[\"review\",\"evaluate\"],\"shieldIndicators\":[\"3\"],\"shieldKeyPath\":\"businessData.graySign\"}]");
        ArrayList<String> buttonList = new ArrayList<>();
        buttonList.addAll(Arrays.asList("delete","evaluate","review","visiable","viewInvoice"));

        //拿出私有方法
        Method buttonShieldHandle = PowerMockito.method(CommonOrderListServiceImpl.class, "buttonShieldHandle",NethpDiagInfo.class, List.class);
        buttonShieldHandle.invoke(commonOrderListService,nethpDiagInfo,buttonList);
        System.out.println(JsonUtil.toJSONString(buttonList));
        Assert.assertTrue(!buttonList.contains("review"));
        Assert.assertTrue(!buttonList.contains("evaluate"));


    }
}
