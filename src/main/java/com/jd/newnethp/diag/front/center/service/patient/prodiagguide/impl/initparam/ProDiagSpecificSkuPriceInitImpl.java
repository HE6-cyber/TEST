package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.domain.SkuConfig;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponRequestDTO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * 预问诊页, 非医及商详页
 * 查询问医生服务价格.
 * 如plus及优惠券, 提示优惠价或者0元
 *
 * @author fanxinxin
 * @date 2022-10-19 14:52
 */
@Slf4j
@Component("proDiagSpecificSkuPriceInit")
public class ProDiagSpecificSkuPriceInitImpl implements ProDiagInitParam {


    @Autowired
    private CouponInfoService couponInfoService;


    @Resource
    private ProductInfoRpc productInfoRpc;

    @Resource
    private DuccUtil duccUtil;

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        Object channel = proDiagGuideContext.getParamMap().get("channel");
        UserBeneficialDTO userBeneficialDTO = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL, UserBeneficialDTO.class);
        BigDecimal orderSum = BigDecimal.ZERO;
        String userPin = proDiagGuideContext.getUserPin();
        List<SkuConfig> skus = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.PRO_DIAG_SPECIFIC_SKU, SkuConfig.class);

        if(userBeneficialDTO != null){
            //提示0元问医生
            proDiagGuideContext.put(ProDiagGuideConstant.FAST_ORDER_PRICE, orderSum + "元问医生");
            return;
        }
        //仅配置一个,展示当前服务的sku价格
        if (CollectionUtil.isNotEmpty(skus) && skus.size() == 1) {
            SkuInfoVO skuInfoVO = productInfoRpc.getSkuInfoVO(skus.get(0).getSpecificSkuId());
            if(skuInfoVO == null) {
                log.info("proDiagSpecificSkuPriceInit--> find skuInfo is null");
                return;
            }
            CouponRequestDTO couponRequestDTO = new CouponRequestDTO();
            couponRequestDTO.setUserPin(userPin);
            couponRequestDTO.setSkuId(Long.parseLong(skuInfoVO.getSkuId()));
            couponRequestDTO.setChannel(channel == null ? 1 : Integer.parseInt(channel+""));
            CouponResultVO couponResultVO = couponInfoService.recommendUsableCoupons(couponRequestDTO);
            orderSum = Objects.isNull(couponResultVO) ? skuInfoVO.getJdPrice() : couponResultVO.getOrderSum();
            log.info("ProDiagGuidePriceInit -> orderSum={}, currentPrice={}", orderSum, skuInfoVO.getJdPrice());
            proDiagGuideContext.put(ProDiagGuideConstant.FAST_ORDER_PRICE, orderSum + "元问医生");
        }



    }


}
