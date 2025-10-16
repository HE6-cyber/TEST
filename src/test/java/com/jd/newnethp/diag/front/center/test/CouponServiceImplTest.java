package com.jd.newnethp.diag.front.center.test;

import com.jd.coupon.soa.business.client.result.component.ComponentMatchCouponResult;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.common.exchange.dto.product.SkuInfoDTO;
import com.jd.newnethp.diag.common.exchange.rpc.GuideMatchServiceRpc;
import com.jd.newnethp.diag.common.exchange.rpc.ProductQueryRpc;
import com.jd.newnethp.diag.common.exchange.service.coupon.impl.CouponServiceImpl;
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
import static org.junit.Assert.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class CouponServiceImplTest {

    @InjectMocks
    private CouponServiceImpl couponService;

    @Mock
    private GuideMatchServiceRpc guideMatchServiceRpc;

    @Mock
    private ProductQueryRpc productQueryRpc;

    @Test
    public void testQueryMatchCouponInfo() {

        Long skuId = 123L;
        String batchId = "batch123";
        String userPin = "user123";
        SkuInfoDTO skuInfoDto = new SkuInfoDTO();
        skuInfoDto.setCid(456);
        skuInfoDto.setVenderId(789);
        skuInfoDto.setCanUseDQ(1);
        skuInfoDto.setCanUseJQ(1);
        skuInfoDto.setSpuId("spu123");
        skuInfoDto.setIsGlobalPurchase(1);

        PowerMockito.when(productQueryRpc.querySkuInfo(Mockito.anyString())).thenReturn(skuInfoDto);

        PowerMockito.when(guideMatchServiceRpc.matchCoupon(Mockito.any())).thenReturn(new ComponentMatchCouponResult());

        ComponentMatchCouponResult result = couponService.queryMatchCouponInfo(skuId, batchId, userPin);

        System.out.println(JsonUtil.toJSONString(result));

        assertNotNull(result);

    }

}