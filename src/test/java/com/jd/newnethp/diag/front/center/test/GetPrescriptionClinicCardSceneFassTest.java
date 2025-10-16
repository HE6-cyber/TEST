package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.context.ApplicationContext;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/5/8 15:03
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class GetPrescriptionClinicCardSceneFassTest {
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private ApplicationContext applicationContext;
    @Test
    public void exceptionCodeCast(){

        PowerMockito.when(applicationContext.getBean("duccUtil")).thenReturn(duccUtil);
        SpringContextHolder springContextHolder = new SpringContextHolder();
        springContextHolder.setApplicationContext(this.applicationContext);
        PowerMockito.when(duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM,"zeroLogicSwitch",true)).thenReturn(true);
        PowerMockito.when(duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM,"zeroLogicShieldDoctorIdList","111")).thenReturn(false);

//        GetPrescriptionClinicCardSceneFass aa = new GetPrescriptionClinicCardSceneFass();
//        Long doctorId =0L;
//        Boolean closePrescriptionClinicScene = aa.closePrescriptionClinicScene(doctorId);
//
//        System.out.println("prescriptionClinicSceneDTO："+ JsonUtil.toString(closePrescriptionClinicScene));
//
//        Assert.assertTrue(closePrescriptionClinicScene);
    }
}
