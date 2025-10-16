package com.jd.newnethp.diag.front.center.script.doctordetail;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PrivateDoctorServiceDTO;
import com.jd.newnethp.diag.front.center.service.patient.order.impl.CommonOrderListServiceImpl;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.junit.Assert.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({DoctorDetailVegaNewPrivateDoctorService.class})
public class DoctorDetailVegaNewPrivateDoctorServiceTest {

    @InjectMocks
    private DoctorDetailVegaNewPrivateDoctorService doctorDetailVegaNewPrivateDoctorService;
    @Test
    public void testRemoveLinePrice_WithNonBlankLinePrice() throws InvocationTargetException, IllegalAccessException {
        List<PrivateDoctorServiceDTO> privateDoctorServiceList = new ArrayList<>();
        PrivateDoctorServiceDTO item1 = new PrivateDoctorServiceDTO();
        item1.setSkuPrice("10.00");
        item1.setLinePrice("10.00");
        privateDoctorServiceList.add(item1);

        PrivateDoctorServiceDTO item2 = new PrivateDoctorServiceDTO();
        item2.setSkuPrice("20.00");
        item2.setLinePrice("15.00");
        privateDoctorServiceList.add(item2);

        PrivateDoctorServiceDTO item3 = new PrivateDoctorServiceDTO();
        item3.setSkuPrice("30.00");
        item3.setLinePrice("30.00");
        privateDoctorServiceList.add(item3);

        Method buttonShieldHandle = PowerMockito.method(DoctorDetailVegaNewPrivateDoctorService.class, "removeLinePrice", List.class);
        buttonShieldHandle.invoke(doctorDetailVegaNewPrivateDoctorService,privateDoctorServiceList);

        // Assert the expected results
        assertNull(privateDoctorServiceList.get(0).getLinePrice());
        assertEquals("15.00", privateDoctorServiceList.get(1).getLinePrice());
        assertNull(privateDoctorServiceList.get(2).getLinePrice());
    }
}
