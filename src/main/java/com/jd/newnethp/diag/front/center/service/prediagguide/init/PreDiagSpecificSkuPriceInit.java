package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.SkuConfig;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponRequestDTO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.CouponResultVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author zhangqi1011
 * @Date 2023/2/1 21:04
 * @PackageName: com.jd.newnethp.diag.front.center.service.prediagguide.init
 * @ClassName: PreDiagSpecificSkuPriceInit
 * @Description: 预问诊页, 非医及商详页
 *               查询问医生服务价格.
 *               如plus及优惠券, 提示优惠价或者0元
 * @Version 1.0
 */
@Component
public class PreDiagSpecificSkuPriceInit extends AbstractPreDiagGuideCodeInitComponent {

    /**
     * logger 日志
     */
    private static final Logger log = LoggerFactory.getLogger(PreDiagSpecificSkuPriceInit.class);
    
    @Resource
    private CouponInfoService couponInfoService;


    @Resource
    private ProductInfoRpc productInfoRpc;

    @Resource
    private DuccUtil duccUtil;
    
    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        UserBeneficialDTO userBeneficialDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL, UserBeneficialDTO.class);
        BigDecimal orderSum = BigDecimal.ZERO;
        String userPin = preDiagGuideBaseParam.getUserPin();
        List<SkuConfig> skus = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.PRO_DIAG_SPECIFIC_SKU, SkuConfig.class);

        if(userBeneficialDTO != null){
            //提示0元问医生
            context.put(PreDiagGuideConstant.FAST_ORDER_PRICE, orderSum + "元");
            return context;
        }
        Object channel = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.CHANNEL, Object.class);
        //仅配置一个,展示当前服务的sku价格
        if (CollectionUtil.isNotEmpty(skus) && skus.size() == 1) {
            SkuInfoVO skuInfoVO = productInfoRpc.getSkuInfoVO(skus.get(0).getSpecificSkuId());
            if(skuInfoVO == null) {
                log.info("PreDiagSpecificSkuPriceInit--> find skuInfo is null");
                return null;
            }
            CouponRequestDTO couponRequestDTO = new CouponRequestDTO();
            couponRequestDTO.setUserPin(userPin);
            couponRequestDTO.setSkuId(Long.parseLong(skuInfoVO.getSkuId()));
            couponRequestDTO.setChannel(channel == null ? 1 : Integer.parseInt(channel+""));
            CouponResultVO couponResultVO = couponInfoService.recommendUsableCoupons(couponRequestDTO);
            orderSum = Objects.isNull(couponResultVO) ? skuInfoVO.getJdPrice() : couponResultVO.getOrderSum();
            log.info("ProDiagGuidePriceInit -> orderSum={}, currentPrice={}", orderSum, skuInfoVO.getJdPrice());
            context.put(PreDiagGuideConstant.FAST_ORDER_PRICE, orderSum + "元");
        }
        return context;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_SPECIFIC_SKU_PRICE;
    }
}
