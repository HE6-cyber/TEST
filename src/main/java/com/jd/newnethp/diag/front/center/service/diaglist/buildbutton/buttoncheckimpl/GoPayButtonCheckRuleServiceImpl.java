package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl;

import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListButtonCheckRuleService;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表去支付按钮校验逻辑
 * author zhangshaodi
 *
 * @date 2023/7/27 15:57
 */
@Slf4j
@Service("goPayButtonCheckRule")
public class GoPayButtonCheckRuleServiceImpl implements DiagListButtonCheckRuleService {
    @Override
    public Boolean checkRule(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        Boolean returnResult = false;
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        String orderStatus = diagOrderListItemResult.getOrderStatus();
        // 如果是预约加号
        if (DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)) {
            //预约加号 没有去支付按钮
        }
        // 如果是随访SKU化一期
        else if (DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagType)) {
            // 订单取消状态
            Integer orderCancelStatus = queryDiagListDTO.getCancelStatus();
            // 未取消 且 待支付
            if (!CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(orderCancelStatus)
                    && !CancelStatusEnum.CANCELED.getCancelStatus().equals(orderCancelStatus)
                    && DiagOrderStatusEnum.WAIT_PAY.getCode().equals(orderStatus)
            ) {
                returnResult = true;
            }
        } else {
            // 8.待支付
            if (DiagOrderStatusEnum.WAIT_PAY.getCode().equals(orderStatus)) {
                returnResult = true;
            }
        }
        log.info("GoPayButtonCheckRuleServiceImpl#checkRule -> diagId={}, returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
        return returnResult;
    }
}
