package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.export.dto.ScreenBaseInfoDTO;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.util.Objects;

/**
 * @author lijinzhao6
 * @description: 心理机器人初始化
 * @date 2024/11/15 09:53
 */
public class PsychologyRobotDetailTitleVega extends SingletonScript {
    @Autowired
    private JimRedisService jimRedisService;

    @Value('${ducc-env}')
    private String env;

    @Override
    public Object run(Binding binding) {
        logger.info("PsychologyRobotDetailTitleVega-->inter");
        try {
            Object paramObj = binding.getVariable("param");
            Object userPin = binding.getVariable("userPin");
            Object screenBaseInfoDTO = binding.getVariable("screenBaseInfoDTO");
            if (Objects.isNull(paramObj)) {
                logger.error("PsychologyRobotDetailTitleVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            ScreenItemInfo info = (ScreenItemInfo) paramObj;
            String pin = (String) userPin;
            ScreenBaseInfoDTO dto = (ScreenBaseInfoDTO) screenBaseInfoDTO;


            if (jimRedisService.exsits("psychology_robot_current_time_run_out_" + dto.getScreenItemId() + "_" + DateUtil.getShortDate())) {
                dto.getExtInfo().put("hideInput", true);
            } else {
                dto.getExtInfo().put("hideInput", false);
            }

        } catch (Exception e) {
            logger.error("PsychologyRobotDetailTitleVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENDETAILTITLEVEGA_ERROR, String.format("PsychologyRobotDetailTitleVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }


}
