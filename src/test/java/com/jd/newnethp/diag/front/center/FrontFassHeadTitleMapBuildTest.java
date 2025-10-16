package com.jd.newnethp.diag.front.center;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO;
import com.jd.newnethp.diag.front.center.script.FrontFassHeadTitleMapBuild;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author lijingyi30
 * @date 2023-07-10 14:41
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class, DuccUtil.class})
@PowerMockIgnore("javax.management.*")
public class FrontFassHeadTitleMapBuildTest {
    @InjectMocks
    private FrontFassHeadTitleMapBuild fass;
    OrderDetailContextDTO dto = new OrderDetailContextDTO();
    @Test
    public void runNormal(){
        System.out.println(fass.run(binding1()));
        System.out.println(JsonUtil.toJSONString(dto.getResult()));
    }
    private Binding binding1(){
        Binding binding = new Binding();
        NethpDiagInfo nethpDiagInfo = new NethpDiagInfo();
        nethpDiagInfo.setTenantType("JD1000");
        nethpDiagInfo.setDiagType(40019);
        nethpDiagInfo.setOrderId(123L);
        nethpDiagInfo.setOrderTime(new Date(2023,07,10));
        nethpDiagInfo.setOrderSum(new BigDecimal(10));
        dto.setNethpDiagInfo(nethpDiagInfo);
        MainOrderDetailDTO result = new MainOrderDetailDTO();
        Map<String, Object> extendMap = new HashMap<>();
        result.setExtendMap(extendMap);
        binding.setVariable("orderDetailContextDTO",dto);
        return binding;
    }
}
