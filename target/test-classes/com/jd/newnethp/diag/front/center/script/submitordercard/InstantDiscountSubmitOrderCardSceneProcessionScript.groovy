package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Lists
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.inventory.export.dto.CouponRightDTO
import com.jd.medicine.inventory.export.param.CouponRightQueryParam
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardParamProcessorConstant
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardParamProcessorContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import javax.annotation.Resource

/**
 * 立减金
 */
class InstantDiscountSubmitOrderCardSceneProcessionScript extends SingletonScript{

    private Logger logger = LoggerFactory.getLogger(getClass())

    @Resource
    private DeductionInfoRpc deductionInfoRpc;


    @Override
    Object run(Binding binding) {
        SubmitOrderCardParamProcessorContext context = (SubmitOrderCardParamProcessorContext) binding.getVariable(SubmitOrderCardParamProcessorConstant.CONTEXT_PARAM_KEY)
        logger.info("InstantDiscountSubmitOrderCardSceneProcessionScript param={}",JsonUtil.toJSONString(context))
//        if(Objects.isNull(context)){
//            return null
//        }
//        String cardScene = context.getCardProcessorResult().getCardScene()
//
//        CouponRightQueryParam couponRightQueryParam = new CouponRightQueryParam();
//        couponRightQueryParam.setUserPin(context.getUserPin())
//        couponRightQueryParam.setActivityTypeIdList(Lists.newArrayList(95,96))
//        List<CouponRightDTO> couponRightDTOList = deductionInfoRpc.queryCouponRights(couponRightQueryParam)
//        if(CollectionUtil.isNotEmpty(couponRightDTOList)){
//            context.getCardProcessorResult().setCardScene(cardScene+"_discount")
//        }
        return null
    }
}
