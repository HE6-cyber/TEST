package com.jd.newnethp.diag.front.center.service.script.diagList.button;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagOrderListButtonEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagOrderStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagnoseEndCodeEnum;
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
 * @Classname FeedbackButtonFass
 * @Description 问诊单列表-服务反馈按钮
 * @Date 2025/9/22 16:50
 */
public class FeedbackButtonFass extends SingletonScript {
    private final String simpleName = this.getClass().getSimpleName();
    /**
     * 在诊断列表中添加服务反馈按钮。
     * @param binding 绑定对象，包含查询bean和上下文信息。
     * @return null。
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
                    String jumpUrl = "https://pro.m.jd.com/mall/active/3PowYUJwLkBhLhg6WvNpyXWh6iTQ/index.html?babelChannel=ttt1&showhead=no";

                    DiagListButtonDTO button = new DiagListButtonDTO();
                    button.setSort(2);
                    button.setButtonName("服务反馈");
                    button.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
                    button.setDesc("服务反馈");
                    button.setJumpUrl(jumpUrl);
                    button.setCode(DiagOrderListButtonEnum.SERVICE_FEEDBACK.getCode());
                    diagOrderListItemResult.getDiagListButton().add(button);
                    diagOrderListItemResult.getButtonList().add(DiagOrderListButtonEnum.SERVICE_FEEDBACK.getCode());
                    diagOrderListItemResult.getExtendInfo().put(DiagListJumpUrlEnum.FEED_BACK_URL.getCode(), jumpUrl);
                }
            }
        } catch (Exception e) {
            logger.error(simpleName+" buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.CANCEL_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format(simpleName+" buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    /**
     * 检查诊断单是否符合条件。
     * @param diagOrderListItemResult 诊断单列表项结果。
     * @param queryDiagListDTO 查询诊断单列表DTO。
     * @return 如果诊断单类型为SURVEY_SKU_DIAG_TYPE且状态为FINISH_DIAG，且不是手动终止的，返回true；否则返回false。
     */
    private boolean checkDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagOrderListItemResult.getDiagType())){
            if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(diagOrderListItemResult.getOrderStatus())){
                // 已完成
                if (DiagnoseEndCodeEnum.PATIENT_IN_ADVANCE_END.getCode().equals(queryDiagListDTO.getDiagnoseEndCode())){
                    // 手动终止
                }else {
                    // 到期结束
                    return true;
                }
            }
        }
        return false;
    }
}
