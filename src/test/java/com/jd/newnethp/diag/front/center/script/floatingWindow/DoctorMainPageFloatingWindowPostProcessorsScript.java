package com.jd.newnethp.diag.front.center.script.floatingWindow;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.FloatingWindowTypeEnum;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;

import java.util.List;

/**
 * @Author liliting1
 * @Date 2024/11/19
 * @Description:  医生主页底部浮层后置处理
 * @Version 1.0
 */
public class DoctorMainPageFloatingWindowPostProcessorsScript extends SingletonScript {
    /**
     * 展示逻辑：便捷入口>送锦旗>皮肤医院>写评价，最多展示三个，如四个均满足展示条件，展示优先级高的三个
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("DoctorMainPageFloatingWindowPostProcessorsScript-->inter binding={}", JsonUtil.toJSONString(binding));
        if (!binding.hasVariable("floatingParam") || !binding.hasVariable("floatings")) {
            logger.error("DoctorMainPageFloatingWindowPostProcessorsScript param or floatings is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            FloatingParam floatingParam = (FloatingParam) binding.getVariable("floatingParam");
            List<FloatingDTO> floatings = (List<FloatingDTO>) binding.getVariable("floatings");
            if (floatings.size() <= 3){
                return null;
            }
            //便捷入口>送锦旗>写评价>皮肤医院(专科医院)，最多展示三个，如四个均满足展示条件，展示优先级高的三个
            for (FloatingDTO floating : floatings) {
                if (FloatingWindowTypeEnum.SPECIALIZED_HOSPITAL.getTypeKey().equals(floating.getWindowType())){
                    //移除专科医院入口
                    floatings.remove(floating);
                }
            }

            logger.info("DoctorMainPageFloatingWindowPostProcessorsScript->run floatings={}",JsonUtil.toJSONString(floatings));

        } catch (Exception e) {
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("DoctorMainPageFloatingWindowPostProcessorsScript error,logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
            logger.error("DoctorMainPageFloatingWindowPostProcessorsScript->run error,logId={}", MDC.get(SystemConstant.RX_LOGID), e);
        }
        return null;
    }
}
