package com.jd.newnethp.diag.front.center.service.grayscale.impl;

import com.alibaba.fastjson.TypeReference;
import com.jd.abtest.sdk.entity.UserInfo;
import com.jd.abtest.v2.api.domain.ExpLabel;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.BusinessTouchstoneParam;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.BusinessTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService;
import com.jd.newnethp.diag.front.center.service.messageframe.sendrule.ConvenientFollowUpMsgSendRule;
import junit.framework.TestCase;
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
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Method;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class GrayscaleServiceImplTest{

    @InjectMocks
    private GrayscaleServiceImpl grayscaleServiceImpl;
    @Mock
    private DuccUtil duccUtil;

    @Mock
    private ABTestService abTestService;

    @Test
    public void simpleGrayscale(){

        // case 无配置
        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SIMPLE_GRAYSCALE_CONFIG,"")).thenReturn("");
        Boolean f = grayscaleServiceImpl.simpleGrayscale("timeLimit","123",false);
        Assert.assertEquals(f,Boolean.FALSE);
        // case 有配置混合模式
        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SIMPLE_GRAYSCALE_CONFIG,"")).thenReturn(getConfig());
        Boolean f1 = grayscaleServiceImpl.simpleGrayscale("timeLimit","123",false);
        Assert.assertEquals(f1,Boolean.TRUE);
    }



    @Test
    public void pageTouchstone(){
        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PAGE_SIMPLE_GRAYSCALE_CONFIG,"")).thenReturn(getTouchstoneConfig());

        // case 没有配置
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName("test1");
        pageABTestDTO.setPin("zhang");
        pageABTestDTO.setBoolDefaultValue(true);
        PageTouchstoneResult pageTouchstoneResult = grayscaleServiceImpl.pageTouchstone(pageABTestDTO);
        Assert.assertEquals(pageTouchstoneResult.getGrayscaleResultBool(),Boolean.TRUE);

        //case 有配置
        PageABTestDTO pageABTestDTO1 = new PageABTestDTO();
        pageABTestDTO1.setPageName("test");
        pageABTestDTO1.setPin("zhang");
        pageABTestDTO1.setBoolDefaultValue(true);
        UserInfo userInfo = new UserInfo();
        userInfo.setUserPin(StringUtil.isBlank(pageABTestDTO.getPin()) ? "abTest-null" : pageABTestDTO.getPin());
        PowerMockito.when(abTestService.getExpLabelInfo(Mockito.any(UserInfo.class), Mockito.anyString(),Mockito.anyString())).thenReturn(getExpLabel());

        PageTouchstoneResult pageTouchstoneResul1 = grayscaleServiceImpl.pageTouchstone(pageABTestDTO1);
        Assert.assertEquals(pageTouchstoneResul1.getGrayscaleResultBool(),Boolean.TRUE);


        //case 有配置
        PageABTestDTO pageABTestDTO2 = new PageABTestDTO();
        pageABTestDTO2.setPageName("test");
        pageABTestDTO2.setPin("zhang");
        pageABTestDTO2.setBoolDefaultValue(false);
        UserInfo userInf1 = new UserInfo();
        userInf1.setUserPin(StringUtil.isBlank(pageABTestDTO2.getPin()) ? "abTest-null" : pageABTestDTO2.getPin());
        PowerMockito.when(abTestService.getExpLabelInfo(Mockito.any(UserInfo.class), Mockito.anyString(),Mockito.anyString())).thenReturn(getExpLabel());

        PageTouchstoneResult pageTouchstoneResul2 = grayscaleServiceImpl.pageTouchstone(pageABTestDTO1);
        Assert.assertEquals(pageTouchstoneResul2.getGrayscaleResultBool(),Boolean.TRUE);
    }

    @Test
    public void getBusinessTouchstoneResult() {
//        MemberModifier.field(GrayscaleServiceImpl.class,"grayscaleConfigMap").set(grayscaleServiceImpl,getGrayscaleConfigMap());

        PowerMockito.when(abTestService.getExpLabelInfo(Mockito.any(UserInfo.class), Mockito.anyString(),Mockito.anyString())).thenReturn(getExpLabel());

        PowerMockito.when(abTestService.getStringValue(Mockito.anyString(), Mockito.anyString(),Mockito.anyString(),Mockito.anyString())).thenReturn("new");

        BusinessTouchstoneParam param = new BusinessTouchstoneParam();
        param.setDefaultVal("hahah");
        BusinessTouchstoneResult businessTouchstoneResult = grayscaleServiceImpl.getBusinessTouchstoneResult(param);

        Assert.assertNotNull(businessTouchstoneResult);
        Assert.assertEquals(businessTouchstoneResult.getGrayscaleResult(),param.getDefaultVal());

    }


    private ExpLabel getExpLabel(){
        ExpLabel expLabel = new ExpLabel();
        expLabel.setLabel("new");
        return expLabel;
    }

    private String getTouchstoneConfig(){
        return "{\n" +
                "\t \"test\":{\n" +
                "        \"ab\":[\n" +
                "\n" +
                "        ],\n" +
                "        \"defaultResult\":true,\n" +
                "        \"touchstoneExpIdMapping\":{\n" +
                "            \"test\":\"JDHNethpPatient_974\"\n" +
                "        },\n" +
                "        \"touchstoneParamMapping\":{\n" +
                "            \"test\":\"doctorDetailResult\"\n" +
                "        }\n" +
                "    }\n" +
                "}";
    }

    private String getConfig(){
        return "{\n" +
                "    \"timeLimit\":{\n" +
                "        \"baseNum\":100,\n" +
                "        \"type\":3,\n" +
                "        \"whiteList\":[\n" +
                "            \"文苑四舍的未然\"\n" +
                "        ],\n" +
                "        \"rate\":100\n" +
                "    }\n" +
                "}";
    }
}