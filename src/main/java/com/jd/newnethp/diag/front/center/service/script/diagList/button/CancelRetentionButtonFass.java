package com.jd.newnethp.diag.front.center.service.script.diagList.button;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.enums.CancelCodeEnum;
import com.jd.newnethp.trade.center.export.core.enums.CancelReasonCodeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author xuheng
 * @Classname CancelButtonFass
 * @Description 问诊单列表-取消挽留按钮
 * @Date 2025/9/10 21:31
 */
public class CancelRetentionButtonFass extends SingletonScript {
    private final String simpleName = this.getClass().getSimpleName();
    /**
     * 在诊断订单列表中添加取消订单按钮。
     * @param binding 绑定对象，包含查询Bean和上下文信息。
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
                    button.setButtonName("取消订单");
                    button.setType(DiagListButtonTypeEnum.JUMP_URL.getType());
                    button.setDesc("取消订单");
                    button.setCode(DiagOrderListButtonEnum.CANCEL.getCode());
                    diagOrderListItemResult.getDiagListButton().add(button);
                    diagOrderListItemResult.getButtonList().add(DiagOrderListButtonEnum.CANCEL_RETENTION.getCode());
                    diagOrderListItemResult.getExtendInfo().put("cancelRetentionUrl","https://laputa-yf.healthjd.com/nethpOrderCancel/orderFlow/cancelPage?orderId=" + diagOrderListItemResult.getOrderId());
                }
            }
        } catch (Exception e) {
            logger.error(simpleName+" buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.CANCEL_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format(simpleName+" buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    /**
     * 判断诊断订单是否满足特定条件。
     * @param diagOrderListItemResult 诊断订单列表项结果对象。
     * @param queryDiagListDTO 查询诊断列表DTO对象。
     * @return 如果诊断订单状态为等待诊断并且诊断类型或增加号诊断状态满足特定条件，则返回true，否则返回false。
     */
    private boolean checkDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        if (DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(diagOrderListItemResult.getOrderStatus())){
            Integer convertAddNumDiagnoseStatus = convertAddNumDiagnoseStatus(queryDiagListDTO);
            if (Arrays.asList(10013,30000,20000,10000,10008,10030,10035,10037).contains(queryDiagListDTO.getDiagType())
                    || AddNumDiagStatusEnum.WAIT_DOCTOR_REPLY.getCode().equals(convertAddNumDiagnoseStatus)
                    || AddNumDiagStatusEnum.APPOINTMENT_SUCCESS.getCode().equals(convertAddNumDiagnoseStatus)){
                return true;
            }
        }
        return false;
    }

    /**
     * 根据诊断列表查询DTO中的状态信息，转换为添加诊断状态的代码。
     * @param queryDiagListDTO 包含取消状态、诊断状态、取消代码和取消原因代码的查询诊断列表DTO
     * @return 转换后的添加诊断状态代码
     */
    private Integer convertAddNumDiagnoseStatus(QueryDiagListDTO queryDiagListDTO) {
        Integer cancelStatus = queryDiagListDTO.getCancelStatus();
        Integer diagnoseStatus = queryDiagListDTO.getDiagnoseStatus();
        Integer cancelCode = queryDiagListDTO.getCancelCode();
        Integer cancelReasonCode = queryDiagListDTO.getCancelReasonCode();
        // 非取消
        if (CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)) {
            if (DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus)) {
                return AddNumDiagStatusEnum.WAIT_DOCTOR_REPLY.getCode();
            } else if (DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus().equals(diagnoseStatus)) {
                return AddNumDiagStatusEnum.APPOINTMENT_SUCCESS.getCode();
            } else if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(diagnoseStatus)) {
                return AddNumDiagStatusEnum.SUCCESS_END.getCode();
            }
        }
        // 取消
        else {
            if (CancelCodeEnum.USER_DIAG.getCancelCode().equals(cancelCode)) {
                return AddNumDiagStatusEnum.PATIENT_CANCEL.getCode();
            } else if (CancelCodeEnum.REJECT_DIAG.getCancelCode().equals(cancelCode)) {
                if (CancelReasonCodeEnum.NO_REPLY.getCode().equals(cancelReasonCode)) {
                    return AddNumDiagStatusEnum.DOCTOR_TIME_OUT.getCode();
                } else {
                    return AddNumDiagStatusEnum.DOCTOR_REJECT.getCode();
                }
            } else if (CancelCodeEnum.BACK_DIAG.getCancelCode().equals(cancelCode)) {
                return AddNumDiagStatusEnum.DOCTOR_CANCEL.getCode();
            }
        }
        return  0;
    }
}
