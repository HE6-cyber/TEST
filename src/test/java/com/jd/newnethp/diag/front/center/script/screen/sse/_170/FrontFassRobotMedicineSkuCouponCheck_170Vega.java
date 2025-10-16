package com.jd.newnethp.diag.front.center.script.screen.sse._170;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;


/**
 * 根据提供的skuIdList遍历获取有优惠券的skuid集合
 */
public class FrontFassRobotMedicineSkuCouponCheck_170Vega extends SingletonScript {

    @Autowired
    private FassExecuteService fassExecuteService;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotMedicineSkuCouponCheck_170Vega-->inter={}", JsonUtil.toJSONString(binding));
        String skuIdListStr = binding.getVariable("skuIdList").toString();
        String pin = binding.getVariable("pin").toString();
        if (StringUtil.isBlank(skuIdListStr)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> result = new HashMap<>();
        List<Long> skuIdList = JsonUtil.parseArray(skuIdListStr, Long.class);
        List<Long> conponSkuIdList = new ArrayList<>();
        try{
            ScreenItemInfo screenItemInfo = new ScreenItemInfo();
            screenItemInfo.setPin(pin);
            for (Long skuId : skuIdList) {
                List<String> skuList = new ArrayList<>();
                skuList.add(skuId.toString());
                Map coupon = buildAndSendCoupon(skuList, "", screenItemInfo);
                if (MapUtils.isNotEmpty(coupon)) {
                    conponSkuIdList.add(skuId);
                }
            }
        }catch (Exception e){
            logger.error("FrontFassRobotMedicineSkuCouponCheck_170Vega-->run exception:", e);
        }
        logger.info("FrontFassRobotMedicineSkuCouponCheck_170Vega-->run end, conponSkuIdList={}", JsonUtil.toJSONString(conponSkuIdList));
        result.put("data", conponSkuIdList);
        return result;
    }

    /**
     * 构建发送优惠券逻辑
     *
     * @param bizCode
     * @param screenItemInfo
     * @return
     */
    private Map buildAndSendCoupon(List<String> skuList, String bizCode, ScreenItemInfo screenItemInfo) {
        try {
            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put("bizCode", bizCode);
            checkParam.put("screenItemInfo", screenItemInfo);
            checkParam.put("skuList", skuList);
            logger.info("FrontFassRobotMedicineSkuCouponCheck_170Vega-->buildAndSendCoupon,checkParam:{}", JsonUtil.toJSONString(checkParam));
            Map buildCouponAttachment = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("BuildSkuConsultCouponAttachment"));
            logger.info("FrontFassRobotMedicineSkuCouponCheck_170Vega-->buildAndSendCoupon,buildCouponAttachment:{}", JsonUtil.toJSONString(buildCouponAttachment));
            return buildCouponAttachment;
        } catch (Exception e) {
            logger.error("FrontFassRobotMedicineSkuCouponCheck_170Vega -> buildAndSendCoupon | buildCoupon构建优惠券信息异常", e);
        }
        return null;
    }

}
