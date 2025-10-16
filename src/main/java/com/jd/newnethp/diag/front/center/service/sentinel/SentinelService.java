package com.jd.newnethp.diag.front.center.service.sentinel;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.ump.profiler.proxy.Profiler;

import java.util.Map;

/**
 * 通用的限流熔断处理类
 *
 * @author zhangyafeng1
 * @date 2022-10-26 22:56
 */
public class SentinelService {

    public static JsfResult<Boolean> sendKefuDongDongMessageFallback(Map map) {
        Profiler.businessAlarm(UmpKeyConstant.CUSTOMIZE_ALARM_SEND_KEFU_DONG_DONG_MESSAGE_FALLBACK, "向主站im发消息fallback");
        return JsfResultUtil.buildSuccessJsfResult(true);
    }

    public static JsfResult<Map<String, Object>> queryDdKeFuTransferPluginFallback(Map map) {
        Profiler.businessAlarm(UmpKeyConstant.CUSTOMIZE_ALARM_QUERY_DD_KE_FU_TRANSFER_PLUGIN_FALLBACK, "查询咚咚客服插件信息fallback");
        return JsfResultUtil.buildSuccessJsfResult(null);
    }

    public static JsfResult<Boolean> sendUrgeDocRxMessageFallback(Map map) {
        Profiler.businessAlarm(UmpKeyConstant.SEND_URGE_DOC_RX_MESSAGE_FALLBACK, "催医生开方相关消息发送fallback");
        return JsfResultUtil.buildSuccessJsfResult(true);
    }
}
