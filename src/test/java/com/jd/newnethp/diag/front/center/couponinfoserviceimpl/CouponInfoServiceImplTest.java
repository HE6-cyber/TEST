package com.jd.newnethp.diag.front.center.couponinfoserviceimpl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.commoncenter.export.CouponExport;
import com.jd.medicine.b2c.commoncenter.export.domain.coupon.CouponRequestDto;
import com.jd.medicine.b2c.commoncenter.export.domain.coupon.RxCouponDto;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.impl.CouponRpcImpl;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class CouponInfoServiceImplTest {

    @InjectMocks
    private CouponRpcImpl couponRpcImpl;
    @Mock
    private CouponExport couponExport;
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private DeductionInfoRpc deductionInfoRpc;

    /**
     * 测试多线程结果继续操作逻辑
     */
    @Test
    public void testHandleAsync(){
        PowerMockito.when(deductionInfoRpc.getActivityByType(Mockito.any())).thenReturn(new ArrayList<>());
        CompletableFuture<Integer> activityTypeFutrue = CompletableFuture.supplyAsync(() -> this.queryPlusBeneficialRemain());
        CompletableFuture<List<ActivityInfoDTO>> activityInfoDTOListFutrue = activityTypeFutrue.handleAsync((activityType, error) -> {
            error.printStackTrace();
            System.out.println(activityType);
            ActivityQueryParam activityQueryParam = new ActivityQueryParam();
            activityQueryParam.setActivityType(activityType);
            return deductionInfoRpc.getActivityByType(activityQueryParam);
        });
        try{
            Integer z = activityTypeFutrue.get();
            System.out.println("zzzz="+z);
            List<ActivityInfoDTO> b = activityInfoDTOListFutrue.get();
            System.out.println("bbbb="+b);
        }catch (Exception e) {
            System.out.println("error="+e.getMessage());
        }
    }

    /**
     * 测试推荐可用优惠券
     */
    @Test
    public void testRecommendUsableCoupons(){
        PowerMockito.when(couponExport.recommendUsableCoupons(Mockito.any(), Mockito.any())).thenReturn(this.buildRecommendUsbleCoupons());
        CouponRequestDto couponRequestDto = JsonUtil.parseObject("{\"addressId\":0,\"couponStyle\":0,\"couponType\":0,\"locationId\":\"1-72-2819\",\"newAddressId\":0,\"orderKey\":\"diag\",\"withCache\":false}", CouponRequestDto.class);
        RxCouponDto rxCouponDto = couponRpcImpl.recommendUsableCoupons(couponRequestDto, "jd_7e777c2b3624c", 3);
        Assert.assertNotNull(rxCouponDto);
    }

    /**
     * 测试通过skuId查询活动类型
     */
    @Test
    public void testQueryActivityTypeBySku(){
        PowerMockito.when(duccUtil.getStringConfig(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn("{\n" +
                "    \"mapping\":{\n" +
                "        \"9072211\":83,\n" +
                "        \"9366673\":84,\n" +
                "        \"9965556\":85\n" +
                "    },\n" +
                "    \"patientHallServiceGroupId\":[\n" +
                "        1039,\n" +
                "        2004,\n" +
                "        2005,\n" +
                "        2006,\n" +
                "        3005,\n" +
                "        3007,\n" +
                "        3008\n" +
                "    ],\n" +
                "    \"patientHallMapping\":86\n" +
                "}");
        /*Integer activityTypeBySkuType = couponInfoService.queryActivityTypeBySku(9072211L, "JD8888");
        Assert.assertNotNull(activityTypeBySkuType);*/
    }

    private JsfResult<RxCouponDto> buildRecommendUsbleCoupons() {
        String sss = "{\"code\":\"0000\",\"data\":{\"availableCoupons\":[],\"cacheCoupons\":[],\"couponDiscount\":0,\"couponIds\":\"\",\"couponUseNum\":0,\"dongCouponDiscount\":0,\"dongCouponUseNum\":0,\"freightCouponDiscount\":0,\"freightCouponUseNum\":0,\"jingCouponUseNum\":0,\"unavailableCoupons\":[{\"allowOverlap\":0,\"batchId\":906198309,\"beginTimeString\":\"2022-08-28\",\"businessLabel\":\"0\",\"couponAreaType\":0,\"couponLimitInfo\":\"仅可购买夜间急诊电话服务商品\",\"couponLimitType\":1,\"couponPlatform\":0,\"couponStyle\":3,\"couponType\":1,\"deductType\":0,\"department\":0,\"desc\":\"所结算商品中没有符合条件的商品\",\"discount\":7.98,\"discountInfos\":[{\"discount\":\"0.8\",\"quota\":\"39.9\"}],\"endTimeString\":\"2022-09-12\",\"highDiscount\":\"10\",\"id\":\"207712155835\",\"key\":\"0000-2077-1215-5835\",\"orderId\":0,\"quota\":39.90,\"readOnly\":false,\"selected\":false,\"state\":2,\"userLable\":\"0\",\"venderId\":0},{\"allowOverlap\":0,\"batchId\":902290665,\"beginTimeString\":\"2022-08-28\",\"businessLabel\":\"0\",\"couponAreaType\":0,\"couponLimitInfo\":\"仅可购买部分医生健康咨询服务商品\",\"couponLimitType\":1,\"couponPlatform\":0,\"couponStyle\":0,\"couponType\":1,\"deductType\":0,\"department\":0,\"desc\":\"所结算商品中没有符合条件的商品\",\"discount\":2.00,\"discountInfos\":[],\"endTimeString\":\"2022-09-12\",\"id\":\"207712453119\",\"key\":\"0000-2077-1245-3119\",\"orderId\":0,\"quota\":5.00,\"readOnly\":false,\"selected\":false,\"state\":2,\"userLable\":\"0\",\"venderId\":0},{\"allowOverlap\":0,\"batchId\":902290673,\"beginTimeString\":\"2022-08-28\",\"businessLabel\":\"0\",\"couponAreaType\":0,\"couponLimitInfo\":\"仅可购买极速图文问诊服务商品\",\"couponLimitType\":1,\"couponPlatform\":0,\"couponStyle\":0,\"couponType\":1,\"deductType\":0,\"department\":0,\"desc\":\"所结算商品中没有符合条件的商品\",\"discount\":4.00,\"discountInfos\":[],\"endTimeString\":\"2022-09-12\",\"id\":\"207712557435\",\"key\":\"0000-2077-1255-7435\",\"orderId\":0,\"quota\":9.90,\"readOnly\":false,\"selected\":false,\"state\":2,\"userLable\":\"0\",\"venderId\":0},{\"allowOverlap\":0,\"batchId\":902100109,\"beginTimeString\":\"2022-08-28\",\"businessLabel\":\"0\",\"couponAreaType\":0,\"couponLimitInfo\":\"仅可购买定向图文问诊服务商品\",\"couponLimitType\":1,\"couponPlatform\":0,\"couponStyle\":0,\"couponType\":1,\"deductType\":0,\"department\":0,\"desc\":\"所结算商品中没有符合条件的商品\",\"discount\":5.00,\"discountInfos\":[],\"endTimeString\":\"2022-09-12\",\"id\":\"207712578215\",\"key\":\"0000-2077-1257-8215\",\"orderId\":0,\"quota\":9.00,\"readOnly\":false,\"selected\":false,\"state\":2,\"userLable\":\"0\",\"venderId\":0}]},\"msg\":\"OK\",\"success\":true}";
        JsfResult result = JsonUtil.parseObject(sss, JsfResult.class);
        System.out.println(JsonUtil.toJSONString(result));
        return result;
    }

    private Integer queryPlusBeneficialRemain() {
        return 35;
    }
}
