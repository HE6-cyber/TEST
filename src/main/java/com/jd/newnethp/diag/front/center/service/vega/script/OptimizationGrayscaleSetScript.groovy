package com.jd.newnethp.diag.front.center.service.vega.script


import com.jd.medicine.base.common.logging.LogUtil
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.diag.front.center.service.vega.VegaService
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 优选医生设置灰度
 * @author zhangyafeng1
 * @date 2023-09-19 17:55
 */
class OptimizationGrayscaleSetScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(OptimizationGrayscaleSetScript.class);
    @Autowired
    private VegaService vegaService;

    @Override
    Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        PageTouchstoneResult abResult = context.findContextVal("fastDiagCardOptimizationDoctor_ABResult", PageTouchstoneResult.class)
        if(Objects.nonNull(abResult)){
            resultMap.put("abTestResult",abResult)
        }
        return resultMap;
    }
}
