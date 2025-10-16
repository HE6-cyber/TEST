package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.domain.ExceptionCodeCastParam;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.exceptionhandle.impl.ExceptionCodeCastServiceImpl;
import com.jd.newnethp.diag.front.center.service.exceptionhandle.impl.ExceptionCodeIgnoreServiceImpl;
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

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/7/26 21:59
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ExceptionCodeServiceTest {
    @Mock
    private DuccUtil duccUtil;
    @InjectMocks
    private ExceptionCodeCastServiceImpl exceptionCodeCastServiceImpl;
    @InjectMocks
    private ExceptionCodeIgnoreServiceImpl exceptionCodeIgnoreServiceImpl;
    @Test
    public void exceptionCodeCast(){
        PowerMockito.when(duccUtil.getStringConfig(Mockito.any(DuccResource.class),Mockito.anyString(),Mockito.anyString())).thenReturn(this.getExceptionCodeCastConfig());

        ExceptionCodeCastParam exceptionCodeCastParam = new ExceptionCodeCastParam();
        exceptionCodeCastParam.setErrorCode(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        exceptionCodeCastParam.setMethod("com.jd.newnethp.diag.front.center.facade.patient.gw.SubmitOrderExportImpl.defaultSubmitOrderGW");
        JsfResult defaultSubmitOrderGW1 = exceptionCodeCastServiceImpl.exceptionCodeCastByErrorCode(exceptionCodeCastParam);

        String msg = defaultSubmitOrderGW1.getMsg();
        Assert.assertTrue("替换的异常".equals(msg));
    }


    public String getExceptionCodeCastConfig(){
        String exceptionCodeCastConfig = "{\n" +
                "    \"com.jd.newnethp.diag.front.center.facade.patient.gw.SubmitOrderExportImpl.defaultSubmitOrderGW\":{\n" +
                "        \"201093\":\"gfgfn\",\n" +
                "        \"0001\":\"替换的异常\"\n" +
                "    }\n" +
                "}";
        return exceptionCodeCastConfig;
    }


    @Test
    public void exceptionCodeIgnore(){
        PowerMockito.when(duccUtil.getStringConfig(Mockito.any(DuccResource.class),Mockito.anyString(),Mockito.anyString())).thenReturn(this.getExceptionCodeIgnoreConfig());

        Boolean aa = exceptionCodeIgnoreServiceImpl.exceptionCodeIgnoreByErrorCode("com.jd.newnethp.diag.front.center.facade.patient.color.DiagnosisAtNightExportImpl.getDiagnosisAtNightPop", BusinessErrorCode.ILLEGAL_ARG_ERROR);
        Assert.assertTrue(aa);
    }

    public String getExceptionCodeIgnoreConfig(){
        String exceptionCodeCastConfig = "{\n" +
                "    \"com.jd.newnethp.diag.front.center.facade.patient.color.DiagnosisAtNightExportImpl.getDiagnosisAtNightPop\":[\n" +
                "        \"0001\",\n" +
                "        \"23\"\n" +
                "    ]\n" +
                "}";
        return exceptionCodeCastConfig;
    }


}
