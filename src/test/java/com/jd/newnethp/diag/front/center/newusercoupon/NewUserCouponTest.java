package com.jd.newnethp.diag.front.center.newusercoupon;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.impl.DoctorBaseInfoServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponTemplateVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.impl.CouponInfoServiceImpl;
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

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class NewUserCouponTest {

    @Mock
    private CouponInfoService couponInfoService;
    @Mock
    private NethpCouponExport nethpCouponExport;
    @InjectMocks
    private DoctorBaseInfoServiceImpl doctorBaseInfoService;



    @Mock
    private DeductionInfoRpc deductionInfoRpc;
    @Mock
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    @Mock
    private GrayscaleService grayscaleService;
    @InjectMocks
    private CouponInfoServiceImpl couponInfoServiceImpl;



    @Test
    public void queryCouponsBySkus() {
        PowerMockito.when(nethpCouponExport.queryCouponsBySkus(Mockito.any())).thenReturn(this.buildCoupons());
        PowerMockito.when(couponInfoService.getNewUserCouponAbResult(Mockito.any())).thenReturn(true);
        PowerMockito.when(couponInfoService.queryNewUserCouponList(Mockito.any(), Mockito.any())).thenReturn(this.buildNewUserCoupon());

        Result<List<CouponDoctorPinVO>> result = nethpCouponExport.queryCouponsBySkus(null);
        List<CouponDoctorPinVO> couponDoctors = result.getData();
        String userPin = "ppp";
        if (couponInfoService.getNewUserCouponAbResult(userPin)) {
            System.out.println("before:"+JsonUtil.toJSONString(couponDoctors));
            String labelText = "新人专享";
            couponDoctors.stream().filter(couponDoctor -> CollectionUtil.isNotEmpty(couponDoctor.getCoupons())).forEach(cd -> {
                List<Long> batchIds = cd.getCoupons().stream().map(CouponVO::getBatchId).collect(Collectors.toList());
                System.out.println("batchIds:"+JsonUtil.toJSONString(batchIds));
                cd.setNewUserLabel(doctorBaseInfoService.judgeNewUserCoupon(batchIds, userPin, null));
                cd.setNewUserLabelText(labelText);
            });
            System.out.println("after:"+JsonUtil.toJSONString(couponDoctors));
        }
    }

    @Test
    public void queryNewUserCouponCountDown() {

        PowerMockito.when(deductionInfoRpc.getActivityAttendDetail(Mockito.any())).thenReturn(this.activityDetail());
        PowerMockito.when(couponGeneralServiceRpc.getGeneralCouponByCouponId(Mockito.any())).thenReturn(this.buildGeneralCoupon());

        PowerMockito.when(grayscaleService.pageTouchstone(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(this.buildPageTouchstone());

        String newUserCouponCountDown = couponInfoServiceImpl.queryNewUserCouponCountDown("ppp", null);
        System.out.println(newUserCouponCountDown);
    }

    @Test
    public void queryNewUserActivityCoupon() {
        PowerMockito.when(deductionInfoRpc.getActivityByType(Mockito.any())).thenReturn(this.buildActivityCoupon());

        PowerMockito.when(deductionInfoRpc.getActivityAttendDetail(Mockito.any())).thenReturn(this.activityDetail());
        PowerMockito.when(couponGeneralServiceRpc.getGeneralCouponByCouponId(Mockito.any())).thenReturn(this.buildGeneralCoupon());

        PowerMockito.when(grayscaleService.pageTouchstone(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(this.buildPageTouchstone());

        // 查询新人活动优惠券信息
        List<ActivityInfoDTO> result = couponInfoServiceImpl.queryNewUserActivityCoupon(null);
        System.out.println(result);

        // 获取新人优惠券最大过期时间
        Long maxUsableTime = couponInfoServiceImpl.getNewUserCouponMaxUsableTime("ppp");
        System.out.println("maxUsableTime:"+maxUsableTime);

        // 判断新人活动优惠券过期
        Boolean judgeResult = couponInfoServiceImpl.judgeNewUserCouponValidity("ppp", null);
        System.out.println("judgeResult:"+judgeResult);

    }

    private PageTouchstoneResult buildPageTouchstone() {
        PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setGrayscaleResultBool(true);
        return pageTouchstoneResult;
    }

    /**
     * mock新人活动详情
     * @return
     */
    private List<ActivityAttendDetailDTO> activityDetail() {
        String activityDetail = "[{\"activityAttendId\":4756507,\"activityContentType\":2,\"activityId\":961040362135302,\"activityResultType\":500,\"created\":1658906983000,\"id\":7472679,\"originId\":\"80448567\",\"resultCode\":\"15\",\"resultMsg\":\"您今天已经参加过此活动，别太贪心哟，明天再来~\"},{\"activityAttendId\":4756507,\"activityContentType\":2,\"activityId\":961040362135302,\"activityResultType\":500,\"created\":1658906983000,\"id\":7472680,\"originId\":\"80448564\",\"resultCode\":\"15\",\"resultMsg\":\"您今天已经参加过此活动，别太贪心哟，明天再来~\"},{\"activityAttendId\":4756507,\"activityContentType\":2,\"activityId\":961040362135302,\"activityResultType\":200,\"created\":1658906983000,\"id\":7472681,\"originId\":\"76996334\",\"resultCode\":\"999\",\"resultData\":[{\"couponKind\":1,\"discount\":10.0,\"batchId\":860692890,\"couponId\":\"332980456457\",\"type\":1,\"pin\":\"camelhm\",\"createTime\":1658906983825,\"couponTittle\":\"5.24-7.31秒问京医19.9减10元\",\"quota\":19.9,\"style\":0,\"beginTime\":1658906983825,\"endTime\":1660233599825,\"state\":2}],\"resultMsg\":\"领取成功！感谢您的参与，祝您购物愉快~\"},{\"activityAttendId\":4756507,\"activityContentType\":2,\"activityId\":961040362135302,\"activityResultType\":500,\"created\":1658906983000,\"id\":7472682,\"originId\":\"78438015\",\"resultCode\":\"8\",\"resultMsg\":\"您来太晚了，活动已经结束了哟~\"}]";
        return JsonUtil.parseArray(activityDetail, ActivityAttendDetailDTO.class);
    }

    /**
     * mock主战券信息
     * @return
     */
    private List<CouponGeneral> buildGeneralCoupon() {
        String generalCoupoin = "[{\"areaType\":1,\"batchId\":860692890,\"beanNumForPerson\":0,\"beanNumForPlat\":0,\"beginTime\":1658906983000,\"canBeSell\":false,\"canBeShare\":false,\"couponId\":\"332980456457\",\"couponKind\":1,\"couponStyle\":0,\"couponTitle\":\"5.24-7.31秒问京医19.9减10元\",\"couponType\":1,\"createTime\":1658906983000,\"discount\":10.0000,\"endTime\":1660233599000,\"expireType\":1,\"extInfo\":{\"12\":\"-1\",\"limit_organization\":\"[1]\",\"79\":\"\",\"business_label\":\"0\",\"5\":\"1\",\"16\":\"[{\\\"name\\\":\\\"全部\\\",\\\"id\\\":\\\"ALL\\\"}]\",\"user_label\":\"0\",\"82\":\"\",\"74\":\"\",\"21\":\"\",\"54\":\"\"},\"hourCoupon\":1,\"isOverlay\":1,\"limitStr\":\"仅可购买秒问京医图文服务商品\",\"linkStr\":\"//search.jd.com/Search?coupon_batch=860692890&coupon_id=332980456457\",\"orderId\":0,\"orgType\":0,\"passKey\":\"camelhm332980456457\",\"pin\":\"camelhm\",\"platFormInfo\":\"全平台\",\"platform\":0,\"platformDetails\":[],\"pwdKey\":\"0000-3329-8045-6457\",\"quota\":19.9000,\"sellId\":0,\"shopId\":0,\"state\":2,\"venderId\":0,\"visible\":1}]";
        return JsonUtil.parseArray(generalCoupoin, CouponGeneral.class);
    }

    /**
     * mock通过活动类型查询活动信息
     * @return
     */
    private List<ActivityInfoDTO> buildActivityCoupon() {
        String activityCoupon = "[{\"activityId\":961040362135302,\"couponTemplates\":[{\"absValidityEndTime\":1660579199000,\"absValidityStartTime\":1653321600000,\"activityKey\":\"FP_v3zyu9h\",\"batchId\":860692890,\"couponKind\":1,\"couponStyle\":0,\"couponTitle\":\"5.24-7.31秒问京医19.9减10元\",\"couponType\":1,\"discount\":10.0,\"effectiveDays\":15,\"limitStr\":\"仅可购买秒问京医图文服务商品\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoeUuc8VbermSMEBc4HezfIuODT-3g\",\"quota\":19.9,\"sendCouponType\":1,\"validityType\":1},{\"absValidityEndTime\":1657900799000,\"absValidityStartTime\":1654790400000,\"activityKey\":\"FP_vozifv8\",\"batchId\":881216533,\"couponKind\":1,\"couponStyle\":0,\"couponTitle\":\"6.10-6.30 6月品类新秒问京医6.18元\",\"couponType\":1,\"discount\":13.72,\"effectiveDays\":15,\"limitStr\":\"仅可购买秒问京医图文服务商品\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoe1Dc5kq2JKd-WtunRGQwrMoI0_vE\",\"quota\":19.0,\"sendCouponType\":1,\"validityType\":1},{\"absValidityEndTime\":1660579199000,\"absValidityStartTime\":1656604800000,\"activityKey\":\"FP_vt737za\",\"batchId\":889462557,\"couponKind\":1,\"couponStyle\":0,\"couponTitle\":\"7.1-7.31秒问京医新人9.9元\",\"couponType\":1,\"discount\":10.0,\"effectiveDays\":15,\"limitStr\":\"仅可购买秒问京医图文问诊服务商品\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoePfp97cdq4kNqzrshkSenYBzXGIg\",\"quota\":19.9,\"sendCouponType\":1,\"validityType\":1},{\"absValidityEndTime\":1660579199000,\"absValidityStartTime\":1656604800000,\"activityKey\":\"FP_vt6cszu\",\"batchId\":889273933,\"couponKind\":1,\"couponStyle\":0,\"couponTitle\":\"7.1-7.311极速图文问诊新人5.9元\",\"couponType\":1,\"discount\":4.0,\"effectiveDays\":15,\"limitStr\":\"仅可购买极速图文问诊服务商品\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoeUh6Twmt3hJedRmzBKwqZl0AxSBI\",\"quota\":9.9,\"sendCouponType\":1,\"validityType\":1}],\"popWindowImages\":[{\"h5Url\":\"http://www.baidu.com\",\"imageUrl\":\"https://img30.360buyimg.com/yiyaoapp/jfs/t1/118803/19/27256/38115/62e7a385E477c9a65/a34256759eda1739.jpg\",\"pageCode\":\"\",\"wxAppUrl\":\"\"}]}]";
        return JsonUtil.parseArray(activityCoupon, ActivityInfoDTO.class);
    }

    /**
     * mock新人优惠券列表
     * @return
     */
    private List<CouponTemplateDTO> buildNewUserCoupon() {
        String newUserCoupons = "[{\"batchId\":891161257,\"couponKind\":0,\"couponStyle\":0,\"discount\":1.0,\"quota\":59.0}]";
        System.out.println(JsonUtil.parseArray(newUserCoupons, CouponTemplateDTO.class));
        return JsonUtil.parseArray(newUserCoupons, CouponTemplateDTO.class);
    }

    /**
     * mock通过sku查询优惠券信息
     * @return
     */
    private Result<List<CouponDoctorPinVO>> buildCoupons() {
        String coupons = "[{\"coupons\":[{\"batchId\":891161257,\"beginTime\":1659311332000,\"couponKind\":0,\"couponStyle\":0,\"discount\":1.0,\"endTime\":1659455999000,\"name\":\"\",\"overlap\":1,\"parValue\":1.0,\"quota\":59.0,\"sku\":\"9700688\",\"taked\":false,\"type\":1,\"userOrFind\":2}],\"doctorId\":181510137681}]";
        List<CouponDoctorPinVO> couponDoctorPinVOS = JsonUtil.parseArray(coupons, CouponDoctorPinVO.class);
        return JsfResultUtil.buildSuccessJsfResult(couponDoctorPinVOS);
    }

    @Test
    public void queryNewUserCouponCountDownmain() {
        Long maxUsableTime = 1659072285000L;
        Long currentTime = System.currentTimeMillis();
        if (maxUsableTime < currentTime) {
            System.out.println("过期了");
        }
        Long differenceTime = maxUsableTime - currentTime;
        System.out.println(differenceTime);
        double days = Math.floor(differenceTime / (24 * 3600 * 1000));
        System.out.println(days);
        double leavel = differenceTime % (24 * 3600 * 1000);
        System.out.println(leavel);
        double hours = Math.floor(leavel / (3600 * 1000));
        System.out.println(days+"天"+hours+"小时");
    }

    @Test
    public void couponSort() {
        List<CouponTemplateVO> result = new ArrayList<>();
        CouponTemplateVO couponTemplateVO1 = new CouponTemplateVO();
        couponTemplateVO1.setCouponStatus(4);
        couponTemplateVO1.setCouponTitle("测试券4");
        couponTemplateVO1.setEndTime(1660319994444L);
        result.add(couponTemplateVO1);
        CouponTemplateVO couponTemplateVO = new CouponTemplateVO();
        couponTemplateVO.setCouponStatus(2);
        couponTemplateVO.setCouponTitle("测试券2");
        couponTemplateVO.setEndTime(1660319999495L);
        result.add(couponTemplateVO);
        CouponTemplateVO couponTemplateVO3 = new CouponTemplateVO();
        couponTemplateVO3.setCouponStatus(2);
        couponTemplateVO3.setCouponTitle("测试券2-1");
        couponTemplateVO3.setEndTime(1660319991111L);
        result.add(couponTemplateVO3);

        System.out.println(JsonUtil.toJSONString(result));
        result.sort((o1, o2) -> {
            int i = o1.getCouponStatus() - o2.getCouponStatus();
            if (i == 0) {
                return (int) (o1.getEndTime() - o2.getEndTime());
            }
            return i;
        });
        System.out.println(JsonUtil.toJSONString(result));
    }


}
