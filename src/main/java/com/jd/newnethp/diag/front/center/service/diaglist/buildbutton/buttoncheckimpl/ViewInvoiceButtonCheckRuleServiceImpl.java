package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListButtonCheckRuleService;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表查看发票按钮校验逻辑
 * author zhangshaodi
 *
 * @date 2023/7/27 15:57
 */
@Slf4j
@Service("viewInvoiceButtonCheckRule")
public class ViewInvoiceButtonCheckRuleServiceImpl implements DiagListButtonCheckRuleService {
    @Override
    public Boolean checkRule(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        log.info("ViewInvoiceButtonCheckRuleServiceImpl#checkRule -> diagId={}", queryDiagListDTO.getPlatformDiagId());
        return true;
    }
}
