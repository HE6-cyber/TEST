package com.jd.newnethp.diag.front.center.service.patient.coupon.service.impl;

import com.alibaba.fastjson.TypeReference;
import com.jd.fastjson.JSON;
import com.jd.medicine.b2c.delayqueue.client.util.JsonUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.*;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponTemplateVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SelectCouponResult;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.rights.RightsService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.OrderRightsExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.jingbean.JingBeanJsfFacadeRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.FirstOrderRightsRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.FirstOrderRightsDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardDTO;
import net.minidev.json.JSONUtil;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;

import java.math.BigDecimal;
import java.util.*;

import static org.mockito.Mockito.*;

public class CouponInfoServiceImplTest {
    @Mock
    Logger logger;
    @Mock
    JimRedisService jimRedisService;
    @Mock
    CouponRpc couponRpc;
    @Mock
    OrderServiceRpc orderServiceRpc;
    @Mock
    ProductInfoRpc productInfoRpc;
    @Mock
    DeductionInfoRpc deductionInfoRpc;
    @Mock
    DuccUtil duccUtil;
    @Mock
    OrderRightsExportRpc orderRightsExportRpc;
    @Mock
    UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Mock
    RightsService rightsService;
    @Mock
    GrayscaleService grayscaleService;
    @Mock
    CouponGeneralServiceRpc couponGeneralServiceRpc;
    @Mock
    TypeReference<LinkedHashMap<String, SimpleCouponInfoDTO>> SIMPLERX_COUPON_TYPE;
    @Mock
    FirstOrderRightsRpc firstOrderRightsRpc;
    @Mock
    RightsPackageExportRpc rightsPackageExportRpc;
    @Mock
    DiagDetailInfoRpc diagDetailInfoRpc;
    @Mock
    JingBeanJsfFacadeRpc jingBeanJsfFacadeRpc;
    @InjectMocks
    CouponInfoServiceImpl couponInfoServiceImpl;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testQueryDoctorRoundNum() throws Exception {
        String str = "[{\n" +
                "\t\"areaType\": 1,\n" +
                "\t\"batchId\": 837045346,\n" +
                "\t\"beanNumForPerson\": 0,\n" +
                "\t\"beanNumForPlat\": 0,\n" +
                "\t\"beginTime\": 1643630400000,\n" +
                "\t\"canBeSell\": false,\n" +
                "\t\"canBeShare\": false,\n" +
                "\t\"couponId\": \"277310580977\",\n" +
                "\t\"couponKind\": 1,\n" +
                "\t\"couponLinkUrl\": \"//search.jd.com/Search?coupon_batch=837045346\",\n" +
                "\t\"couponLinkUrlm\": \"//so.m.jd.com/list/couponSearch.action?couponbatch=837045346\",\n" +
                "\t\"couponStyle\": 0,\n" +
                "\t\"couponTitle\": \"x项目-击鼓+中国移动号卡+79元-3-16429242701-164\",\n" +
                "\t\"couponType\": 0,\n" +
                "\t\"createTime\": 1643634586000,\n" +
                "\t\"discount\": 19.0000,\n" +
                "\t\"endTime\": 1675169999000,\n" +
                "\t\"expireType\": 5,\n" +
                "\t\"extInfo\": {\n" +
                "\t\t\"12\": \"-1\",\n" +
                "\t\t\"limit_organization\": \"[1]\",\n" +
                "\t\t\"79\": \"\",\n" +
                "\t\t\"68\": \"\",\n" +
                "\t\t\"16\": \"[{\\\"name\\\":\\\"全部\\\",\\\"id\\\":\\\"ALL\\\"}]\",\n" +
                "\t\t\"user_label\": \"0\",\n" +
                "\t\t\"business_label\": \"0\",\n" +
                "\t\t\"5\": \"1\",\n" +
                "\t\t\"90\": \"\",\n" +
                "\t\t\"82\": \"\",\n" +
                "\t\t\"94\": \"\",\n" +
                "\t\t\"74\": \"\",\n" +
                "\t\t\"21\": \"\",\n" +
                "\t\t\"54\": \"\"\n" +
                "\t},\n" +
                "\t\"hourCoupon\": 2,\n" +
                "\t\"isOverlay\": 1,\n" +
                "\t\"limitStr\": \"仅可购买移动480G大流量卡商品\",\n" +
                "\t\"linkStr\": \"//search.jd.com/Search?coupon_batch=837045346&coupon_id=277310580977\",\n" +
                "\t\"orderId\": 0,\n" +
                "\t\"orgType\": 0,\n" +
                "\t\"passKey\": \"jd_4b240db51459a277310580977\",\n" +
                "\t\"pin\": \"jd_4b240db51459a\",\n" +
                "\t\"platFormInfo\": \"全平台\",\n" +
                "\t\"platform\": 0,\n" +
                "\t\"platformDetails\": [],\n" +
                "\t\"pwdKey\": \"0000-2773-1058-0977\",\n" +
                "\t\"quota\": 0.0000,\n" +
                "\t\"sellId\": 0,\n" +
                "\t\"shopId\": 0,\n" +
                "\t\"state\": 2,\n" +
                "\t\"venderId\": 0,\n" +
                "\t\"visible\": 1\n" +
                "}, {\n" +
                "\t\"areaType\": 1,\n" +
                "\t\"batchId\": 837170126,\n" +
                "\t\"beanNumForPerson\": 0,\n" +
                "\t\"beanNumForPlat\": 0,\n" +
                "\t\"beginTime\": 1643558400000,\n" +
                "\t\"canBeSell\": false,\n" +
                "\t\"canBeShare\": false,\n" +
                "\t\"couponId\": \"272577101605\",\n" +
                "\t\"couponKind\": 1,\n" +
                "\t\"couponLinkUrl\": \"//search.jd.com/Search?coupon_batch=837170126\",\n" +
                "\t\"couponLinkUrlm\": \"//so.m.jd.com/list/couponSearch.action?couponbatch=837170126\",\n" +
                "\t\"couponStyle\": 0,\n" +
                "\t\"couponTitle\": \"x项目海景房+发放时间+中国移动+78.99元-5\",\n" +
                "\t\"couponType\": 1,\n" +
                "\t\"createTime\": 1643632974000,\n" +
                "\t\"discount\": 78.9900,\n" +
                "\t\"endTime\": 1675180799000,\n" +
                "\t\"expireType\": 5,\n" +
                "\t\"extInfo\": {\n" +
                "\t\t\"12\": \"-1\",\n" +
                "\t\t\"limit_organization\": \"[1]\",\n" +
                "\t\t\"79\": \"\",\n" +
                "\t\t\"68\": \"\",\n" +
                "\t\t\"16\": \"[{\\\"name\\\":\\\"全部\\\",\\\"id\\\":\\\"ALL\\\"}]\",\n" +
                "\t\t\"user_label\": \"0\",\n" +
                "\t\t\"business_label\": \"0\",\n" +
                "\t\t\"5\": \"1\",\n" +
                "\t\t\"90\": \"\",\n" +
                "\t\t\"82\": \"\",\n" +
                "\t\t\"94\": \"\",\n" +
                "\t\t\"74\": \"\",\n" +
                "\t\t\"21\": \"\",\n" +
                "\t\t\"54\": \"\"\n" +
                "\t},\n" +
                "\t\"hourCoupon\": 2,\n" +
                "\t\"isOverlay\": 1,\n" +
                "\t\"limitStr\": \"仅可购买移动50元话费礼包卡商品\",\n" +
                "\t\"linkStr\": \"//search.jd.com/Search?coupon_batch=837170126&coupon_id=272577101605\",\n" +
                "\t\"orderId\": 0,\n" +
                "\t\"orgType\": 0,\n" +
                "\t\"passKey\": \"jd_4b240db51459a272577101605\",\n" +
                "\t\"pin\": \"jd_4b240db51459a\",\n" +
                "\t\"platFormInfo\": \"全平台\",\n" +
                "\t\"platform\": 0,\n" +
                "\t\"platformDetails\": [],\n" +
                "\t\"pwdKey\": \"0000-2725-7710-1605\",\n" +
                "\t\"quota\": 79.0000,\n" +
                "\t\"sellId\": 0,\n" +
                "\t\"shopId\": 0,\n" +
                "\t\"state\": 2,\n" +
                "\t\"venderId\": 0,\n" +
                "\t\"visible\": 1\n" +
                "}]";
        List<FirstOrderRightsDTO> firstOrderRightsDTOS = JsonUtil.parseArray(str, FirstOrderRightsDTO.class);
        when(firstOrderRightsRpc.getFirstOrderRights(anyString(), anyInt())).thenReturn(firstOrderRightsDTOS);
        when(rightsPackageExportRpc.getFollowUpPackageBatch(any(), anyString())).thenReturn(null);
        when(diagDetailInfoRpc.queryDiagInfoListByDiagIds(any())).thenReturn(Arrays.<Map<String, Object>>asList(new HashMap<String, Object>() {{
            put("String", "Map");
        }}));

        DoctorRoundDTO result = couponInfoServiceImpl.queryDoctorRoundNum("userPin");
        DoctorRoundDTO doctorRoundDTO = new DoctorRoundDTO("0", "0");
        Assert.assertEquals(JSON.toJSON(doctorRoundDTO), JSON.toJSON(result));
    }

    @Test
    public void testQueryPatientCoupon() throws Exception {
        String str = "[{\n" +
                "\t\"id\": 913719293761537,\n" +
                "\t\"rewardCount\": 1,\n" +
                "\t\"rewardName\": \"优惠券\",\n" +
                "\t\"rewardParam\": \"{\\\"activityKey\\\":\\\"BA_vz1wyu5\\\",\\\"batchId\\\":\\\"857609578\\\",\\\"couponStyle\\\":3,\\\"couponTitle\\\":\\\"5月随访计划服务测试折扣优惠券\\\",\\\"couponType\\\":1,\\\"discount\\\":1.0,\\\"quota\\\":2.0}\",\n" +
                "\t\"rewardProperty\": {\n" +
                "\t\t\"activityKey\": \"BA_vz1wyu5\",\n" +
                "\t\t\"couponType\": 1,\n" +
                "\t\t\"quota\": 2.0,\n" +
                "\t\t\"discount\": 1.0,\n" +
                "\t\t\"batchId\": \"857609578\",\n" +
                "\t\t\"couponStyle\": 3,\n" +
                "\t\t\"couponTitle\": \"5月随访计划服务测试折扣优惠券\"\n" +
                "\t},\n" +
                "\t\"rewardType\": 2,\n" +
                "\t\"taskItemId\": 913719293753351\n" +
                "}, {\n" +
                "\t\"id\": 913719293761539,\n" +
                "\t\"rewardCount\": 1,\n" +
                "\t\"rewardName\": \"优惠券\",\n" +
                "\t\"rewardParam\": \"{\\\"activityKey\\\":\\\"BA_zv15si2\\\",\\\"batchId\\\":\\\"857609562\\\",\\\"couponStyle\\\":0,\\\"couponTitle\\\":\\\"5月随访计划服务测试优惠券\\\",\\\"couponType\\\":1,\\\"discount\\\":1.0,\\\"quota\\\":2.0}\",\n" +
                "\t\"rewardProperty\": {\n" +
                "\t\t\"activityKey\": \"BA_zv15si2\",\n" +
                "\t\t\"couponType\": 1,\n" +
                "\t\t\"quota\": 2.0,\n" +
                "\t\t\"discount\": 1.0,\n" +
                "\t\t\"batchId\": \"857609562\",\n" +
                "\t\t\"couponStyle\": 0,\n" +
                "\t\t\"couponTitle\": \"5月随访计划服务测试优惠券\"\n" +
                "\t},\n" +
                "\t\"rewardType\": 2,\n" +
                "\t\"taskItemId\": 913719293753353\n" +
                "}, {\n" +
                "\t\"id\": 913719293761543,\n" +
                "\t\"rewardCount\": 1,\n" +
                "\t\"rewardName\": \"优惠券\",\n" +
                "\t\"rewardParam\": \"{\\\"activityKey\\\":\\\"BA_vz1wyu5\\\",\\\"batchId\\\":\\\"857609578\\\",\\\"couponStyle\\\":3,\\\"couponTitle\\\":\\\"5月随访计划服务测试折扣优惠券\\\",\\\"couponType\\\":1,\\\"discount\\\":1.0,\\\"quota\\\":2.0}\",\n" +
                "\t\"rewardProperty\": {\n" +
                "\t\t\"activityKey\": \"BA_vz1wyu5\",\n" +
                "\t\t\"couponType\": 1,\n" +
                "\t\t\"quota\": 2.0,\n" +
                "\t\t\"discount\": 1.0,\n" +
                "\t\t\"batchId\": \"857609578\",\n" +
                "\t\t\"couponStyle\": 3,\n" +
                "\t\t\"couponTitle\": \"5月随访计划服务测试折扣优惠券\"\n" +
                "\t},\n" +
                "\t\"rewardType\": 2,\n" +
                "\t\"taskItemId\": 913719293753357\n" +
                "}]";
        List<SurveyTaskRewardDTO> dtos = JsonUtil.parseArray(str, SurveyTaskRewardDTO.class);
        when(couponRpc.queryUserTaskRewards(any())).thenReturn(dtos);
        when(deductionInfoRpc.getActivityByType(any())).thenReturn(null);
        when(couponGeneralServiceRpc.getGeneralUsableCouponListByPage(null, null, null));
        PatientCouponDTO result = couponInfoServiceImpl.queryPatientCoupon("userPin", 1);
        PatientCouponDTO patientCouponDTO = new PatientCouponDTO(0,0,0,null,null,null);
        Assert.assertEquals(JSON.toJSON(patientCouponDTO), JSON.toJSON(result));
    }

    @Test
    public void testGetJingBean() throws Exception {
        when(jingBeanJsfFacadeRpc.balanceBeans(anyString())).thenReturn(Integer.valueOf(520));

        JingBeanDTO result = couponInfoServiceImpl.getJingBean("userPin");
        JingBeanDTO jingBeanDTO = new JingBeanDTO(Integer.valueOf(520), "5.20");
        Assert.assertEquals(JSON.toJSON(jingBeanDTO), JSON.toJSON(result));
    }

}

//Generated with love by TestMe :) Please report issues and submit feature requests at: http://weirddev.com/forum#!/testme