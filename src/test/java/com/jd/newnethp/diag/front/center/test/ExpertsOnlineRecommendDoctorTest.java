package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.impl.DoctorBaseInfoServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponDoctorPinVO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponVO;
import com.jd.newnethp.diag.patient.center.export.core.service.gw.NethpCouponExport;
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

import java.util.List;
import java.util.stream.Collectors;

/**
 * 专家在线
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ExpertsOnlineRecommendDoctorTest {

    @Mock
    private CouponInfoService couponInfoService;
    @Mock
    private NethpCouponExport nethpCouponExport;
    @InjectMocks
    private DoctorBaseInfoServiceImpl doctorBaseInfoService;

    /**
     * 推荐医生列表
     */
    @Test
    public void queryExpertsOnlineRecommendDoctor() {
        PowerMockito.when(nethpCouponExport.queryCouponsBySkus(Mockito.any())).thenReturn(this.buildCoupons());
        PowerMockito.when(couponInfoService.getNewUserCouponAbResult(Mockito.any())).thenReturn(true);
        PowerMockito.when(couponInfoService.queryNewUserCouponList(Mockito.any(), Mockito.any())).thenReturn(this.buildNewUserCoupon());

        Result<List<CouponDoctorPinVO>> result = nethpCouponExport.queryCouponsBySkus(null);
        List<CouponDoctorPinVO> couponDoctors = result.getData();
        String userPin = "ppp";
        if (couponInfoService.getNewUserCouponAbResult(userPin)) {
            System.out.println("before:"+ JsonUtil.toJSONString(couponDoctors));
            String labelText = "标签";
            couponDoctors.stream().filter(couponDoctor -> CollectionUtil.isNotEmpty(couponDoctor.getCoupons())).forEach(cd -> {
                List<Long> batchIds = cd.getCoupons().stream().map(CouponVO::getBatchId).collect(Collectors.toList());
                System.out.println("batchIds:"+JsonUtil.toJSONString(batchIds));
                cd.setNewUserLabel(doctorBaseInfoService.judgeNewUserCoupon(batchIds, userPin, null));
                cd.setNewUserLabelText(labelText);
            });
            System.out.println("after:"+JsonUtil.toJSONString(couponDoctors));
        }
    }

    /**
     * 返回标签
     * @return
     */
    private Result<List<CouponDoctorPinVO>> buildCoupons() {
        String coupons = "[{\"coupons\":[{\"batchId\":891161257,\"beginTime\":1659311332000,\"couponKind\":0,\"couponStyle\":0,\"discount\":1.0,\"endTime\":1659455999000,\"name\":\"\",\"overlap\":1,\"parValue\":1.0,\"quota\":59.0,\"sku\":\"9700688\",\"taked\":false,\"type\":1,\"userOrFind\":2}],\"doctorId\":181510137681}]";
        List<CouponDoctorPinVO> couponDoctorPinVOS = JsonUtil.parseArray(coupons, CouponDoctorPinVO.class);
        return JsfResultUtil.buildSuccessJsfResult(couponDoctorPinVOS);
    }

    /**
     * 划线价格
     * @return
     */
    private List<CouponTemplateDTO> buildNewUserCoupon() {
        String newUserCoupons = "[{\"batchId\":891161257,\"couponKind\":0,\"couponStyle\":0,\"discount\":1.0,\"quota\":59.0}]";
        System.out.println(JsonUtil.parseArray(newUserCoupons, CouponTemplateDTO.class));
        return JsonUtil.parseArray(newUserCoupons, CouponTemplateDTO.class);
    }
}
