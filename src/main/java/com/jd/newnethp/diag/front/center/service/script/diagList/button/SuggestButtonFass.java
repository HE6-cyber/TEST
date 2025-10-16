package com.jd.newnethp.diag.front.center.service.script.diagList.button;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagOrderListButtonEnum;
import com.jd.newnethp.diag.front.center.common.enums.HasRxEnum;
import com.jd.newnethp.diag.front.center.common.enums.RxStatusEnum;
import com.jd.newnethp.diag.front.center.common.param.AnalysisBusinessIdentification;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;

import java.util.List;
import java.util.Map;

/**
 * @author xuheng
 * @Classname SuggestButtonFass
 * @Description 问诊单列表-查看用药建议按钮
 * @Date 2025/9/10 21:31
 */
public class SuggestButtonFass extends SingletonScript {
    private final String simpleName = this.getClass().getSimpleName();
    /**
     * 在诊断列表中添加查看用药按钮。
     * @param binding 绑定对象，包含查询bean和上下文信息。
     */
    @Override
    public Object run(Binding binding) {
        try {
            String queryBean = (String) binding.getVariable("queryBean");
            ListBaseContext context = (ListBaseContext) binding.getVariable("context");
            Map<String, QueryDiagListDTO> queryDataMap = (Map<String, QueryDiagListDTO>) context.getQueryResultData().get(queryBean);
            List<DiagOrderListItemResult> processDataList = (List<DiagOrderListItemResult>) context.getProcessResultData().get(queryBean);
            if (MapUtils.isEmpty(queryDataMap) || CollectionUtil.isEmpty(processDataList)) {
                return null;
            }
            for (DiagOrderListItemResult diagOrderListItemResult : processDataList) {
                if (checkDiag(diagOrderListItemResult,queryDataMap.get(diagOrderListItemResult.getDiagId()+""))){
                    DiagListButtonDTO button = new DiagListButtonDTO();
                    button.setSort(2);
                    button.setButtonName("查看用药");
                    button.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
                    button.setDesc("查看用药");
                    button.setCode(DiagOrderListButtonEnum.SHOW_SUGGESTED.getCode());
                    diagOrderListItemResult.getDiagListButton().add(button);
                    diagOrderListItemResult.getButtonList().add(DiagOrderListButtonEnum.SHOW_SUGGESTED.getCode());
//                    diagOrderListItemResult.getExtendInfo().put("cancelRetentionUrl","https://laputa-yf.healthjd.com/nethpOrderCancel/orderFlow/cancelPage?orderId=" + diagOrderListItemResult.getOrderId());
                }
            }
        } catch (Exception e) {
            logger.error(simpleName+" buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.CANCEL_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format(simpleName+" buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    /**
     * 检查诊断订单列表项是否有用药建议。
     * @param diagOrderListItemResult 诊断订单列表项结果对象。
     * @param queryDiagListDTO 查询诊断订单列表DTO对象。
     * @return 如果有用药建议则返回true，否则返回false。
     */
    private boolean checkDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        if (RxStatusEnum.CHECKED.getValue().equals(AnalysisBusinessIdentification.getRxFinalStatus(queryDiagListDTO.getBusinessIdentification()))) {
            Integer hasRx = AnalysisBusinessIdentification.getHasRxIndexNum(queryDiagListDTO.getBusinessIdentification());
            //用药建议
            if (HasRxEnum.YES_MEDICINE_SUGGESTED.getStatus().equals(hasRx)) {
                return true;
            }
        }
        return false;
    }
}
