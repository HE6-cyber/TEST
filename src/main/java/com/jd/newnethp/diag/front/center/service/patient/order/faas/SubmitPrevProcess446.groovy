package com.jd.newnethp.diag.front.center.service.patient.order.faas

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingParam
import com.jd.newnethp.diag.front.center.service.patient.pennant.PennantService
import com.jd.newnethp.diag.man.center.export.errorcode.CustomErrorCode
import com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.lang3.StringUtils
import org.apache.commons.lang3.math.NumberUtils
import org.springframework.beans.factory.annotation.Autowired

class SubmitPrevProcess446 extends SingletonScript {


    @Autowired
    private PennantService pennantService;

    @Override
    Object run(Binding binding) {
        DiagOrderParam param = binding.getVariable("param");

        String userPin = param.getUserPin();
        Long patientId = param.getPatientId();
        Long skuId = param.getProductId();
        Long doctorId = param.getDoctorId();

        String paramExtendData = param.getParamExtendData();
        String businessExtendData = param.getBusinessExtendData();

        JSONObject paramExtendDataJson = JsonUtil.parseObject(paramExtendData);
        JSONObject businessExtendDataJson = JsonUtil.parseObject(businessExtendData);


        FloatingParam floatingParam = new FloatingParam();
        floatingParam.setUserPin(userPin)
        floatingParam.setTenantId("JD8888")
        floatingParam.setDoctorId(doctorId)
        floatingParam.setPage(businessExtendDataJson.getString("page"))
        JSONObject pennantConfig = pennantService.getPennantPriceLimit(skuId, floatingParam);
        if (pennantConfig == null) {
            logger.info("SubmitPrevProcess446->run,skuId 查询锦旗配置异常,skuId:{}", skuId);
            throw new BusinessException(AppBusinessErrorCode.GET_SKU_PRICE_ERROR);
        }
        logger.info("SubmitPrevProcess446->run,pennantConfig:{}",pennantConfig.toJSONString());
        /**
         *
         {
         "customPrice": true, //是否自定义价格
         "toastContent": "请输入0.01-500之间的金额新春33",
         "darkCopyContent": "请输入0.01-500元之间的整数新春22",
         "minPrice": 1.01, //极小值
         "maxPrice": 500 //极大值
         }
         */

        Boolean customPrice = pennantConfig.getBoolean("customPrice");
        Double minPrice = pennantConfig.getDouble("minPrice");
        Double maxPrice = pennantConfig.getDouble("maxPrice");
        String toastContent = pennantConfig.getString("toastContent");

        String submitSkuAmount = paramExtendDataJson.getString("submitSkuAmount");

        if (Objects.nonNull(customPrice) && customPrice) {
            if (StringUtils.isBlank(submitSkuAmount)) {
                logger.info("SubmitPrevProcess446->run,submitSkuAmount参数缺失");
                throw BusinessException.asBusinessException(new CustomErrorCode(AppBusinessErrorCode.GET_SKU_PRICE_ERROR.getCode(), toastContent))
            }

            if (NumberUtils.toDouble(submitSkuAmount) < minPrice || NumberUtils.toDouble(submitSkuAmount) > maxPrice) {
                logger.info("SubmitPrevProcess446->run,自定义金额不符要求,submitSkuAmount:{}, minPrice:{}, maxPrice:{}", submitSkuAmount, minPrice, maxPrice);
                throw BusinessException.asBusinessException(new CustomErrorCode(AppBusinessErrorCode.GET_SKU_PRICE_ERROR.getCode(), toastContent))
            }
            logger.info("SubmitPrevProcess446->run,动态金额校验通过");
        }

        return null
    }
}
