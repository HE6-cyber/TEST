package com.jd.newnethp.diag.front.center.service.script.diagList.button;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.BusinessSceneEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagOrderListButtonEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagOrderStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DiagCheckUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.DiagListButtonTypeEnum;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.ListBaseContext;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author xuheng
 * @Classname CancelButtonFass
 * @Description 问诊单列表-待支付取消按钮
 * @Date 2025/9/10 21:31
 */
public class CancelButtonFass extends SingletonScript {
    private final String simpleName = this.getClass().getSimpleName();
    /**
     * 在诊断订单列表中添加取消订单按钮。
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
                    button.setButtonName("取消订单");
                    button.setType(DiagListButtonTypeEnum.FRONT_LOGIC.getType());
                    button.setDesc("取消订单");
                    button.setCode(DiagOrderListButtonEnum.CANCEL.getCode());
                    diagOrderListItemResult.getDiagListButton().add(button);
                    diagOrderListItemResult.getButtonList().add(DiagOrderListButtonEnum.CANCEL.getCode());
                }
            }
        } catch (Exception e) {
            logger.error(simpleName+" buildButton error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.CANCEL_BUTTON_SERVICE_IMPL_BUILD_BUTTON, String.format(simpleName+" buildButton error，logId:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    /**
     * 检查诊断订单是否等待支付
     * @param diagOrderListItemResult 诊断订单列表项结果对象
     * @param queryDiagListDTO 查询诊断订单列表DTO对象
     * @return true 如果订单状态为等待支付，否则返回 false
     */
    private boolean checkDiag(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        if (DiagOrderStatusEnum.WAIT_PAY.getCode().equals(diagOrderListItemResult.getOrderStatus())){
            return true;
        }
        if (DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(diagOrderListItemResult.getOrderStatus())){
            //医患问答 支付后超过15分钟如果还未接诊则[可以取消]
            if (DiagTypeEnum.DOCTOR_PATIENT_DIAG_YHWD.getId().equals(queryDiagListDTO.getDiagType())) {
                Date payTime = DateUtil.parseDateWithPatterns(queryDiagListDTO.getPayTime(), "yyyy-MM-dd HH:mm:ss");
                long now = System.currentTimeMillis();
                if ((now - payTime.getTime()) > 15 * 60 * 1000L) {
                    return true;
                }
            }
        }
        if (DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(diagOrderListItemResult.getOrderStatus())){
            Date payTime = DateUtil.parseDateWithPatterns(queryDiagListDTO.getPayTime(), "yyyy-MM-dd HH:mm:ss");
            long now = System.currentTimeMillis();
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(queryDiagListDTO.getInnerBusinessData(), InnerBusinessData.class);
            //极速电话问诊用户五分钟后显示取消按钮
            if (BusinessSceneEnum.FAST_MOBIL_PHONE.getType().equals(innerBusinessData.getBusinessScene()) && payTime != null) {
                if ((now - payTime.getTime()) > 5 * 60 * 1000L) {
                    return true;
                }
            }
            //图文非定向支付后超过15分钟如果还未分出医生则[可以取消]
            if (DiagCheckUtil.checkExtremeSpeedDiag(queryDiagListDTO.getDiagType())) {
                if (payTime != null && (now - payTime.getTime()) > 15 * 60 * 1000L) {
                    return true;
                }
            }
        }
        return false;
    }
}
