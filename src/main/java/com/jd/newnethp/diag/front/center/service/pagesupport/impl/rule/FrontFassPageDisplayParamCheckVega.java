package com.jd.newnethp.diag.front.center.service.pagesupport.impl.rule;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * pageDisplay接口的参数校验规则
 * @author lijingyi30
 * @date 2024-06-06 11:10
 */
public class FrontFassPageDisplayParamCheckVega extends SingletonScript {
    private static String pageFromList = "SXDrugInsRx,SXDrugInsOTC,AfterBuy,SXDrugInsRxRadical,SxMedGeneralIns,MedQnA,PharmacistBot,ReviewInDiag,InstantDelivery,SmsInstantArrive";

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassPageDisplayParamCheckVega,run,binding={}", JsonUtil.toJSONString(binding));
        Map executeResult = new HashMap<>();
        Boolean result = Boolean.FALSE;
        String pageFrom = "";
        if(binding.hasVariable("pageFrom")){
            pageFrom = (String) binding.getVariable("pageFrom");
        }
        logger.info("FrontFassPageDisplayParamCheckVega,run,pageFrom={}", JsonUtil.toJSONString(pageFrom));
        if(((binding.hasVariable("drugskuId") && (Long) binding.getVariable("drugskuId")>0)
                || binding.hasVariable("configType") || binding.hasVariable("queryWord")) && binding.hasVariable("channel") && (Integer) binding.getVariable("channel")>0) {
            if (StringUtil.isNotBlank(pageFrom) && pageFromList.contains(pageFrom)) {
                result = Boolean.TRUE;
            }
        }// 如果pageFrom不为空，且参数中由yjsVenderId（商家id）或者（storeId）店铺id 需要走二合一，即result 返回默认值false （返回true：代表不走二合一逻辑）
        else if(StringUtil.isNotEmpty(pageFrom) && (binding.hasVariable("yjsVenderId") || binding.hasVariable("storeId"))){
            //如果链接中有inquiryGuideScene 且 inquiryGuideScene = 5 就不走二合一
            if (binding.hasVariable("inquiryGuideScene")
                    && Objects.equals(binding.getVariable("inquiryGuideScene"),"5")){
                result = Boolean.TRUE;
            }
        }
        else {
            result = Boolean.TRUE;
        }
        executeResult.put("result",result);
        logger.info("FrontFassPageDisplayParamCheckVega,run,executeResult={}", JsonUtil.toJSONString(executeResult));
        return executeResult;
    }
}
