package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.JSON;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorAverageResponseTimeDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.impl.DoctorAverageResponseTimeServiceImpl;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * 平均响应时长测试类
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
public class DoctorAverageResponseTimeServiceTest {
    @InjectMocks
    private DoctorAverageResponseTimeServiceImpl doctorAverageResponseTimeService;

    @Mock
    private GrayscaleService grayscaleService;

    @Test
    public void test() {
        String userPin = "";
        Double responseTime = 1.0;
        extracted(userPin, responseTime);

        System.out.println("-----------0分钟");
        responseTime = Double.valueOf("0");
        extracted(userPin, responseTime);

        System.out.println("-----------999999分钟");
        responseTime = Double.valueOf("999999");
        extracted(userPin, responseTime);

        System.out.println("-----------15分钟");
        responseTime = Double.valueOf("15");
        extracted(userPin, responseTime);

        System.out.println("-----------30分钟");
        responseTime = Double.valueOf("21");
        extracted(userPin, responseTime);
        responseTime = Double.valueOf("30");
        extracted(userPin, responseTime);

        System.out.println("-----------120分钟");
        responseTime = Double.valueOf("120");
        extracted(userPin, responseTime);

        System.out.println("-----------1440分钟");
        responseTime = Double.valueOf("1380");
        extracted(userPin, responseTime);
        responseTime = Double.valueOf("1380.1");
        extracted(userPin, responseTime);
        System.out.println("-----------秒");
        DoctorAverageResponseTimeDTO result1 = doctorAverageResponseTimeService.getResponseTimeBySeconds(responseTime * 60);
        System.out.println(JSON.toJSONString(result1));
        responseTime = Double.valueOf("1381");
        extracted(userPin, responseTime);
        responseTime = Double.valueOf("1440");
        extracted(userPin, responseTime);

        System.out.println("----------->1440分钟");
        responseTime = Double.valueOf("1441");
        extracted(userPin, responseTime);

        System.out.println("----------->3001分钟");
        responseTime = Double.valueOf("3001");
        extracted(userPin, responseTime);


        System.out.println("-----------null");
        responseTime = null;
        extracted(userPin, responseTime);

        System.out.println("-----------ab不通过");
        responseTime = Double.valueOf("1441");
        PowerMockito.when(grayscaleService.pageTouchstone(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(this.getAbResult(false));
        DoctorAverageResponseTimeDTO result = doctorAverageResponseTimeService.getResponseTime(responseTime);
        System.out.println(JSON.toJSONString(result));


    }

    /**
     * 执行
     * @param userPin
     * @param responseTime
     */
    private void extracted(String userPin, Double responseTime) {
        PowerMockito.when(grayscaleService.pageTouchstone(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(this.getAbResult(true));
        DoctorAverageResponseTimeDTO result = doctorAverageResponseTimeService.getResponseTime(responseTime);
        System.out.println(JSON.toJSONString(result));
    }

    /**
     * 获取ab结果
     * @param abResult
     * @return
     */
    private PageTouchstoneResult getAbResult(boolean abResult) {
        PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setGrayscaleResultBool(abResult);
        return pageTouchstoneResult;
    }
}
