package com.jd.newnethp.diag.front.center.exchange;

import com.jd.medicine.base.common.sequence.RxSequenceUtil;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.ActivityResultDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.plus.PatientPlusService;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.RightItemRecordExportServiceRpc;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class CommonExchangeTest {
    /**
     * mock服务:患者plus权益服务
     */
    @Mock
    private PatientPlusService patientPlusService;

    /**
     * mock服务：健管权益服务
     */
    @Mock
    private RightItemRecordExportServiceRpc rightItemRecordExportServiceRpc;

    /**
     * mock服务:ducc超时时间配置
     */
    @Mock
    private DuccUtil duccUtil;

    /**
     * mock服务:
     */
    @Mock
    private DeductionInfoRpc deductionInfoRpc;

    /**
     * mock服务:优惠券信息服务
     */
    @Mock
    private CouponInfoService couponInfoService;

    /**
     * 分布式ID生成
     */
    @Mock
    private RxSequenceUtil rxSequenceUtil;

    /**
     * 模拟plus权益剩余次数
     */
    private Integer getMockPlusRemian() {

        return null;
    }

    /**
     * 模拟获取用户Plus权益集合
     */
    private List<UserBeneficialDTO> getMockUseableJdPlusBeneficials() {
        List<UserBeneficialDTO> userBeneficialDTOList = new ArrayList<>();
        UserBeneficialDTO userBeneficialDTO = new UserBeneficialDTO();
        userBeneficialDTO.setBeneficialId(1L);
        userBeneficialDTOList.add(userBeneficialDTO);
        return userBeneficialDTOList;
    }

    /**
     * 模拟数据：模拟活动信息
     */
    private List<ActivityInfoDTO> mockActivityType() {
        List<ActivityInfoDTO> activityInfoDTOList = new ArrayList<>();
        ActivityInfoDTO activityInfoDTO = new ActivityInfoDTO();
        activityInfoDTO.setActivityId(1L);
        //activityInfoDTO.setEffectiveTime(1662632652000L);//2022-09-08
        activityInfoDTO.setEffectiveTime(1662027852000L);//2022-09-01
        activityInfoDTO.setDeadTime(1665209750000L);//2022-10-08

        //活动优惠券信息
        List<CouponTemplateDTO> couponTemplateDTOList = new ArrayList<>();
        CouponTemplateDTO couponTemplateDTO = new CouponTemplateDTO();
        couponTemplateDTO.setBatchId(123456L);
        couponTemplateDTO.setPutKey("hhsassdkdodood");
        couponTemplateDTO.setCouponStyle(0);
        couponTemplateDTO.setDiscount(8d);
        couponTemplateDTO.setDiscountFactor(0.85);
        couponTemplateDTOList.add(couponTemplateDTO);
        activityInfoDTO.setCouponTemplates(couponTemplateDTOList);
        activityInfoDTOList.add(activityInfoDTO);
        return activityInfoDTOList;
    }

    /**
     * 模拟权益扣减
     */
    private Boolean mockStandardDeduction() {

        return Boolean.TRUE;
    }

    /**
     * 模拟超时时间
     */
    private Integer mockTimeOut() {
        return 5000;
    }

    /**
     * 模拟执行活动
     */
    private ActivityResultDTO mockExecuteMarketingActivity() {
        ActivityResultDTO activityResultDTO = new ActivityResultDTO();
        activityResultDTO.setActivityId(1L);
        activityResultDTO.setCode("200");
        return activityResultDTO;
    }

}
