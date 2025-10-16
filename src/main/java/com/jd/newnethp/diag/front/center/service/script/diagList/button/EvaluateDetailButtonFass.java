package com.jd.newnethp.diag.front.center.service.script.diagList.button;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagOrderListButtonEnum;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.common.param.AnalysisBusinessIdentification;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.diag.front.center.service.diaglist.constants.DiagListJumpUrlEnum;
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
 * @Classname EvaluateDetailButtonFass
 * @Description 问诊单列表-评价详情按钮
 * @Date 2025/9/11 18:33
 */
public class EvaluateDetailButtonFass extends SingletonScript {
    private final String simpleName = this.getClass().getSimpleName();
    /**
     * 在诊断订单列表中添加查看评价按钮。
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
                    String jumpUrl = "https://m.healthjd.com/s/EvaluationManage/MyEvaluation?orderId="+diagOrderListItemResult.getOrderId();
                    if (VenderIdEnum.WEICAI.getTenantType().equals(diagOrderListItemResult.getTenantType())) {
                        jumpUrl = "https://hospital-yf.healthjd.com/smk/consult/assessdetail?diagOrderId="+diagOrderListItemResult.getOrderId();
                    }

                    DiagListButtonDTO button = new DiagListButtonDTO();
                    button.setSort(2);
                    button.setButtonName("查看评价");
                    button.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
                    button.setDesc("查看评价");
                    button.setJumpUrl(jumpUrl);
                    button.setCode(DiagOrderListButtonEnum.EVALUATE_DETAIL.getCode());
                    diagOrderListItemResult.getDiagListButton().add(button);
                    diagOrderListItemResult.getButtonList().add(DiagOrderListButtonEnum.EVALUATE_DETAIL.getCode());
                    diagOrderListItemResult.getExtendInfo().put(DiagListJumpUrlEnum.EVALUATE_DETAIL_URL.getCode(), jumpUrl);
                }
            }
        } catch (Exception e) {
            logger.error(simpleName+" buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.CANCEL_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format(simpleName+" buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    /**
     * 检查诊断订单列表项是否已经被评价。
     * @param diagOrderListItemResult 诊断订单列表项结果对象。
     * @param queryDiagListDTO 查询诊断列表DTO对象。
     * @return 如果业务标识已经被评价，返回true；否则返回false。
     */
    private boolean checkDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        if (AnalysisBusinessIdentification.getIsEvaluatedIndex(queryDiagListDTO.getBusinessIdentification())) {
            return true;
        }
        return false;
    }
}
