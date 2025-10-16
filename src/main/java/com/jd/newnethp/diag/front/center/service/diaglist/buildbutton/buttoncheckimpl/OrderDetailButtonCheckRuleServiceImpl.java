package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.AddNumDiagStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListButtonCheckRuleService;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表查看订单详情按钮校验逻辑
 * author zhangshaodi
 *
 * @date 2023/7/27 15:57
 */
@Slf4j
@Service("orderDetailButtonCheckRule")
public class OrderDetailButtonCheckRuleServiceImpl implements DiagListButtonCheckRuleService {

    @Override
    public Boolean checkRule(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        log.info("OrderDetailButtonCheckRuleServiceImpl diagId={},diagOrderListItemResult={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(diagOrderListItemResult));
        log.info("OrderDetailButtonCheckRuleServiceImpl diagId={},queryDiagListDTO={}",diagOrderListItemResult.getDiagId(),JsonUtil.toJSONString(queryDiagListDTO));

        Boolean returnResult = false;
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 预约加号、随访 没有复诊按钮
        if (DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)) {
            returnResult = buildButtonList(diagOrderListItemResult, queryDiagListDTO);
        }
        log.info("OrderDetailButtonCheckRuleServiceImpl#checkRule -> diagId={}, returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
        return returnResult;
    }

    private Boolean buildButtonList(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        Boolean returnResult = false;
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 订单状态（取其他组件重新计算的订单状态）
        String orderStatus = diagOrderListItemResult.getOrderStatus();

        //加号
        boolean addNumOrderFlag = String.valueOf(AddNumDiagStatusEnum.WAIT_DOCTOR_REPLY.getCode()).equals(orderStatus) ||
                String.valueOf(AddNumDiagStatusEnum.APPOINTMENT_SUCCESS.getCode()).equals(orderStatus)
                ;
        if (DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType) && addNumOrderFlag){
            returnResult = true;
        }
        log.info("OrderDetailButtonCheckRuleServiceImpl#buildButtonList -> diagId={}, returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
        return returnResult;
    }


}
