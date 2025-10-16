package com.jd.newnethp.diag.front.center.service.vega.script


import com.jd.medicine.base.common.logging.LogUtil
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger

/**
 * 千人千价标记
 * @author zhangyafeng1
 * @date 2023-09-19 17:55
 */
class SubmitCardPriceFlagScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(SubmitCardPriceFlagScript.class);


    @Override
    Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isQianRenQianJia",true)
        return resultMap;
    }
}
