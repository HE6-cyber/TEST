package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO;
import com.jd.newnethp.diag.common.exchange.rpc.BeneficialJdPlusRpc;
import com.jd.newnethp.diag.common.exchange.service.activity.ActivityInfoService;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.script.plusexchange.ZeroYuanGeneralInquiry;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.slf4j.Logger;

import java.util.*;

import static org.mockito.Mockito.*;

public class ZeroYuanGeneralInquiryTest {
    @Mock
    BeneficialJdPlusRpc beneficialJdPlusRpc;
    @Mock
    CouponInfoService couponInfoService;
    @Mock
    ActivityInfoService activityInfoService;
    @Mock
    DeductionInfoRpc deductionInfoRpc;
    @Mock
    DuccUtil duccUtil;
    @Mock
    Logger logger;
    @InjectMocks
    ZeroYuanGeneralInquiry zeroYuanGeneralInquiry;

    @Test
    public void test() {
        Long skuId = 90743473L;
        if (!Objects.equals(skuId, 9071344L) && !Objects.equals(skuId, 9074347L)) {
            System.out.println("1");
        } else {
            System.out.println("2");
        }
    }


    @Test
    public void testRun() throws Exception {

        Map<String, Object> param = new HashMap<>();
        param.put("pin", "yhw");
        param.put("doctorId", 233L);
        final Binding binding = new Binding(param);
        PlusBeneficialRemainDTO plusBeneficialRemainDTO = new PlusBeneficialRemainDTO();
        plusBeneficialRemainDTO.setCount(1);
        plusBeneficialRemainDTO.setPackageId(1L);
        when(beneficialJdPlusRpc.queryPlusBeneficialRemain(new PlusBeneficialRemainParamDTO())).thenReturn(plusBeneficialRemainDTO);

        when(couponInfoService.getCouponsList(any())).thenReturn(new CouponResultVO());

        when(activityInfoService.queryActivityTypeBySku(anyLong(), anyString())).thenReturn(Integer.valueOf(1));

        List<ActivityInfoDTO> activityInfoDTOList = new ArrayList<>();
        ActivityInfoDTO activityInfoDTO = new ActivityInfoDTO();
        activityInfoDTO.setActivityId(1L);
        activityInfoDTO.setActivityType(1);
        activityInfoDTOList.add(activityInfoDTO);
        when(deductionInfoRpc.getActivityByType(any())).thenReturn(activityInfoDTOList);

        when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "equityConvertPlusCoupon", "")).thenReturn("result");

        Object result = zeroYuanGeneralInquiry.run(binding);
        Assert.assertNotNull(result);
    }
}

