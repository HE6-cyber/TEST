package com.jd.newnethp.diag.front.center.service.messageframe.filter;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.message.frame.filter.AbstractMessageSendFilter;
import com.jdh.nethp.message.frame.filter.MsgRequest;
import com.jdh.nethp.message.frame.filter.MsgResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 监控信息上报，因为 消息框架 ，排序越考前，最终 调用越靠后
 * 监控信息上报
 * @author buminghui
 */
@Slf4j
@Order(value= -1)
@Component
public class MonitorLogFilter extends AbstractMessageSendFilter {

    private static final BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private VegaService vegaService;

    @Override
    public MsgResponse invoke(MsgRequest msgRequest) throws Exception {
        if (!msgRequest.isSend() || !duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.MESSAGE_FILTER_MONITOR_OPEN, true)) {
            return getNext().invoke(msgRequest);
        }
        // 患者前台-消息数据上报
        try {
            Map<String, Object> scriptParam = new HashMap<>();
            scriptParam.put("msgRequest", msgRequest);
            vegaService.executeScript("FrontFassMonitorLog", scriptParam);
        } catch (Throwable e) {
            log.error("MonitorLogFilter#invoke -> has error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("execute fass MonitorLogFilter error, logId=%s, error info=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return getNext().invoke(msgRequest);
    }

}