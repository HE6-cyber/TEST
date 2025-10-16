package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl;

import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListButtonCheckRuleService;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表服务反馈按钮校验逻辑
 * author zhangshaodi
 *
 * @date 2023/7/27 15:57
 */
@Slf4j
@Service("feedbackButtonCheckRule")
public class FeedbackButtonCheckRuleServiceImpl implements DiagListButtonCheckRuleService {
    @Override
    public Boolean checkRule(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        Boolean returnResult = false;
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 如果是随访SKU化一期
        if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagType)) {
            // 订单状态（取组件计算后的订单状态）
            String orderStatus = diagOrderListItemResult.getOrderStatus();
            // 订单取消状态
            Integer orderCancelStatus = queryDiagListDTO.getCancelStatus();
            // 没有取消 已完成 且不是手动终止的
            if (!CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(orderCancelStatus)
                    && !CancelStatusEnum.CANCELED.getCancelStatus().equals(orderCancelStatus)
                    && DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                    && !DiagnoseEndCodeEnum.PATIENT_IN_ADVANCE_END.getCode().equals(queryDiagListDTO.getDiagnoseEndCode())
            ) {
                returnResult = true;
            }
        }
        log.info("FeedbackButtonCheckRuleServiceImpl#checkRule -> diagId={}, returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
        return returnResult;
    }
}
