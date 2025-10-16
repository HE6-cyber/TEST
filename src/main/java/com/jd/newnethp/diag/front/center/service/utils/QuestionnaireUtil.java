package com.jd.newnethp.diag.front.center.service.utils;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;

import java.util.HashMap;
import java.util.Map;

/**
 * 问卷工具类
 * author zhangshaodi
 *
 * @date 2023/3/6 10:49
 */
public class QuestionnaireUtil {
    private static final Logger logger = LogUtil.getLogger(QuestionnaireUtil.class);
    /**
     * sdk日志收集上报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    /**
     * 添加nps问卷弹出统计监控
     * @param userPin
     * @param method
     * @param pageCoordinate
     * @param questionnaireDTO
     */
    public static void addQuestionnaireMonitor(String userPin,String method, String pageCoordinate, QuestionnaireDTO questionnaireDTO){

        try {
            //配置中的扩展参数
            Map<String, String> extParam = questionnaireDTO.getExtParam();
            if(extParam == null || StringUtil.isBlank(extParam.get(pageCoordinate))){
                return;
            }

            String pageCoordinateValue = extParam.get(pageCoordinate);
            if(StringUtil.isBlank(pageCoordinateValue)){
                return;
            }
            String[] pageCoordinateValueSplit = pageCoordinateValue.split("=");
            if(pageCoordinateValueSplit.length < 2){
                return;
            }

            Map<String, Object> businessMap = new HashMap<>();
            businessMap.put("diagId", questionnaireDTO.getDiagId());
            businessMap.put("pin", userPin);
            businessMap.put("pageCoordinate", pageCoordinate);
            businessMap.put("logId", MDC.get(SystemConstant.RX_LOGID));
            //ext1 是问卷侧的参数  目前有3个值  1：代表微信公众号 2：问诊单列表 3：IM页评价
            businessMap.put("ext1", pageCoordinateValueSplit[1]);

            monitor.infoBusiness(BusiTagMonitor.builder()
                    .classMethods(method)
                    .businessData(businessMap)
                    .traceId(MDC.get(SystemConstant.NHP_TRACE_LOGID))
                    .diagId(questionnaireDTO.getDiagId()+"")
                    .level("2")
                    .userPin(userPin)
                    .businessQuota(FrontConstant.QUOTA_NPS_QUESTIONNAIRE)
                    .businessTime(System.currentTimeMillis()).build());
        }catch (Exception e){
            logger.error("QuestionnaireUtil addQuestionnaireMonitor error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMP_CUSTOM_ADD_QUESTIONNAIRE_MONITOR_ERROR, String.format("QuestionnaireUtil addQuestionnaireMonitor error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
    }
}
