package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.QuestionnaireCheckBlackService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * @Classname ScreenBlackListCheckVega
 * @Description 检测工具-黑名单
 * @Date 2023/9/13 2:25 下午
 * @Created by xuheng
 */
public class ScreenBlackListCheckVega extends SingletonScript {
    @Autowired
    private QuestionnaireCheckBlackService isInnerStaff;
    @Override
    public Object run(Binding binding) {
        logger.info("ScreenBlackListCheckVega-->inter");
        Boolean aBoolean = false;
        try {
            String pin = null;
            if (binding.hasVariable("pin")){
                Object pin1 = binding.getVariable("pin");
                pin = (String) pin1;
            }
            if (Objects.isNull(pin)) {
                logger.error("ScreenBlackListCheckVega paramObj is null");
                throw new BusinessException(AppBusinessErrorCode.STOPSERVICE_BLACKLIST);
            }
            aBoolean = isInnerStaff.runCheckBlack(pin);
            if (!aBoolean){
                throw new BusinessException(AppBusinessErrorCode.STOPSERVICE_BLACKLIST);
            }
        } catch (BusinessException e) {
            logger.error("ScreenBlackListCheckVega#run BusinessException", e);
            throw e;
        } catch (Exception e) {
            logger.error("ScreenBlackListCheckVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENAICHATVEGA_ERROR, String.format("ScreenBlackListCheckVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return aBoolean;
    }

}
