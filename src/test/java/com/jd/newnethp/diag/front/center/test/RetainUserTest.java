package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.nethp.model.center.export.param.DoctorInfo;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata.PageSupportNewUserCouponInitServiceImpl;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata.PageSupportPlusBeneficialInitServiceImpl;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata.PageSupportPopMarkInitServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import jdk.nashorn.internal.ir.debug.ObjectSizeCalculator;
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

import java.lang.instrument.Instrumentation;
import java.util.*;

/**
 * 用户挽留测试用例
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class RetainUserTest {

    @Mock
    private DeductionInfoRpc deductionInfoRpc;

    @InjectMocks
    private PageSupportNewUserCouponInitServiceImpl pageSupportNewUserCouponInitService;

    @Mock
    private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc;

    @InjectMocks
    private PageSupportPlusBeneficialInitServiceImpl pageSupportPlusBeneficialInitService;

    @Mock
    private UserOperateMarkExportRpc userOperateMarkExportRpc;

    @InjectMocks
    private PageSupportPopMarkInitServiceImpl pageSupportPopMarkInitService;

    /**
     * 没有用户pin的查询新人优惠券信息基础组件
     */
    @Test
    public void pageSupportNewUserCouponInitNotUserPinTest () {
        PowerMockito.when(deductionInfoRpc.getActivityAttendDetail(Mockito.any())).thenReturn(this.buildActivityAttendDetail());
        PageSupportContext pageSupportContext = new PageSupportContext();
        Map<String,Object> contextParam = new HashMap<>();
        pageSupportContext.setContextParam(contextParam);
        pageSupportNewUserCouponInitService.initData(pageSupportContext);
        System.out.println("haveNewUserCoupon=>"+pageSupportContext.getContextParam().get("haveNewUserCoupon"));
        Assert.assertNotNull(pageSupportContext.getContextParam().get("haveNewUserCoupon"));
    }

    /**
     * 正常的查询新人优惠券信息基础组件
     */
    @Test
    public void pageSupportNewUserCouponInitTest () {
        PowerMockito.when(deductionInfoRpc.getActivityAttendDetail(Mockito.any())).thenReturn(this.buildActivityAttendDetail());
        PageSupportContext pageSupportContext = new PageSupportContext();
        pageSupportContext.setUserPin("pengdeman");
        Map<String,Object> contextParam = new HashMap<>();
        pageSupportContext.setContextParam(contextParam);
        pageSupportNewUserCouponInitService.initData(pageSupportContext);
        System.out.println("haveNewUserCoupon=>"+pageSupportContext.getContextParam().get("haveNewUserCoupon"));
        Assert.assertNotNull(pageSupportContext.getContextParam().get("haveNewUserCoupon"));
    }

    /**
     * 没有用户pin的查询plus权益信息基础组件
     */
    @Test
    public void pageSupportPlusBeneficialInitNotUserPinTest () {
        PowerMockito.when(beneficialJdPlusExportServiceRpc.queryPlusBeneficialRemain(Mockito.any())).thenReturn(this.buildPlusBeneficialRemain());
        PageSupportContext pageSupportContext = new PageSupportContext();
        Map<String,Object> contextParam = new HashMap<>();
        pageSupportContext.setContextParam(contextParam);
        pageSupportPlusBeneficialInitService.initData(pageSupportContext);
        System.out.println("plusBeneficialTimes=>"+pageSupportContext.getContextParam().get("plusBeneficialTimes"));
        Assert.assertNotNull(pageSupportContext.getContextParam().get("plusBeneficialTimes"));
    }

    /**
     * 查询plus权益信息基础组件
     */
    @Test
    public void pageSupportPlusBeneficialInitTest () {
        PowerMockito.when(beneficialJdPlusExportServiceRpc.queryPlusBeneficialRemain(Mockito.any())).thenReturn(this.buildPlusBeneficialRemain());
        PageSupportContext pageSupportContext = new PageSupportContext();
        pageSupportContext.setUserPin("pengdeman");
        Map<String,Object> contextParam = new HashMap<>();
        pageSupportContext.setContextParam(contextParam);
        pageSupportPlusBeneficialInitService.initData(pageSupportContext);
        System.out.println("plusBeneficialTimes=>"+pageSupportContext.getContextParam().get("plusBeneficialTimes"));
        Assert.assertNotNull(pageSupportContext.getContextParam().get("plusBeneficialTimes"));
    }

    /**
     * 没有用户pin的查询是否弹窗
     */
    @Test
    public void pageSupportPopMarkInitNotUserPinTest () {
        PowerMockito.when(userOperateMarkExportRpc.isRead(Mockito.any())).thenReturn(true);
        PageSupportContext pageSupportContext = new PageSupportContext();
        pageSupportContext.setPageId("homepageleave");
        Map<String,Object> contextParam = new HashMap<>();
        pageSupportContext.setContextParam(contextParam);
        pageSupportPopMarkInitService.initData(pageSupportContext);
        System.out.println("homeAndImPopMark=>"+pageSupportContext.getContextParam().get("homeAndImPopMark"));
        Assert.assertNotNull(pageSupportContext.getContextParam().get("homeAndImPopMark"));
    }

    /**
     * 查询是否弹窗-返回已经标记
     */
    @Test
    public void pageSupportPopMarkInitIsMarkTest () {
        PowerMockito.when(userOperateMarkExportRpc.isRead(Mockito.any())).thenReturn(true);
        PageSupportContext pageSupportContext = new PageSupportContext();
        pageSupportContext.setUserPin("pengdeman");
        pageSupportContext.setPageId("homepageleave");
        Map<String,Object> contextParam = new HashMap<>();
        pageSupportContext.setContextParam(contextParam);
        pageSupportPopMarkInitService.initData(pageSupportContext);
        System.out.println("homeAndImPopMark=>"+pageSupportContext.getContextParam().get("homeAndImPopMark"));
        Assert.assertNotNull(pageSupportContext.getContextParam().get("homeAndImPopMark"));
    }

    /**
     * 查询是否弹窗-返回没有标记
     */
    @Test
    public void pageSupportPopMarkInitNotMarkTest () {
        PowerMockito.when(userOperateMarkExportRpc.isRead(Mockito.any())).thenReturn(false);
        PageSupportContext pageSupportContext = new PageSupportContext();
        pageSupportContext.setUserPin("pengdeman");
        pageSupportContext.setPageId("homepageleave");
        Map<String,Object> contextParam = new HashMap<>();
        pageSupportContext.setContextParam(contextParam);
        pageSupportPopMarkInitService.initData(pageSupportContext);
        System.out.println("homeAndImPopMark=>"+pageSupportContext.getContextParam().get("homeAndImPopMark"));
        Assert.assertNotNull(pageSupportContext.getContextParam().get("homeAndImPopMark"));
    }

    /**
     * 构建查询plus权益信息
     *
     * @return plus权益
     */
    private PlusBeneficialRemainDTO buildPlusBeneficialRemain() {
        String jsonString = "{\"count\":12}";
        return JsonUtil.parseObject(jsonString, PlusBeneficialRemainDTO.class);
    }


    /**
     * 构建查询发放新人优惠券信息
     *
     * @return 新人优惠券发放
     */
    private List<ActivityAttendDetailDTO> buildActivityAttendDetail() {
        String jsonString = "[{\"activityAttendId\":1212355,\"activityContentType\":2,\"activityId\":906112112401925,\"activityResultType\":200,\"created\":1652349861000,\"id\":1067658,\"originId\":\"75049853\",\"resultCode\":\"999\",\"resultData\":[{\"couponKind\":1,\"discount\":9.1,\"batchId\":854650026,\"couponId\":\"304936927085\",\"type\":1,\"pin\":\"jd_4b240db51459a\",\"createTime\":1652349861464,\"couponTittle\":\"4.27-6.30京医线上问诊服务新人满19减9.1（7天）\",\"quota\":19.0,\"style\":0,\"beginTime\":1652349861464,\"endTime\":1652975999464,\"state\":2,\"limitStr\":\"仅可购买京东医生线上图文问诊服务商品\"}],\"resultMsg\":\"领取成功！感谢您的参与，祝您购物愉快~\"}]";
        return JsonUtil.parseObject(jsonString, List.class);
    }


    public static void main(String[] args) {
        // 对象头8，实际数据int类型4，没有引用，填充4字节，一共16字节
        System.out.println(ObjectSizeCalculator.getObjectSize(1));

        System.out.println(ObjectSizeCalculator.getObjectSize(new DoctorInfo()));

        String s = "{\"diseases\":[\"疯牛并\"]}";
        Map<String, Object> ss = JsonUtil.parseObject(s, Map.class);
        if (Objects.nonNull(ss.get("diseases"))) {
            Set<String> diseaseSet = new HashSet<>((List<String>) ss.get("diseases"));
            System.out.println(JsonUtil.toJSONString(diseaseSet));
        }
    }
    
    
}
