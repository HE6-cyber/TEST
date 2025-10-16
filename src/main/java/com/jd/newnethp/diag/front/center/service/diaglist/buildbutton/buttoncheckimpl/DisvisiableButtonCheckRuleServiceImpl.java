package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl;

import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListButtonCheckRuleService;
import com.jd.newnethp.diag.front.center.service.rpc.mancenter.SensitiveDiagInfoExportRpc;
import com.jd.newnethp.diag.man.center.export.dto.SensitiveEvaLuaDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表设置隐私按钮校验逻辑
 * author zhangshaodi
 *
 * @date 2023/7/27 15:57
 */
@Slf4j
@Service("disvisiableButtonCheckRule")
public class DisvisiableButtonCheckRuleServiceImpl implements DiagListButtonCheckRuleService {
    @Autowired
    private SensitiveDiagInfoExportRpc sensitiveDiagInfoExportRpc;

    @Override
    public Boolean checkRule(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        Boolean returnResult = false;
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 预约加号、随访 没有设置隐私按钮
        if (!DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType) && !DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagType)) {
            // 订单状态（取其他组件重新计算的订单状态）
            String orderStatus = diagOrderListItemResult.getOrderStatus();
            // 11.脱敏按钮
            // 完成状态 普通图文、极速问诊、京医速诊 主动评价5星
            if (DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)) {
                try {
                    // 查询该问诊单是否公开展示 获取评价分不为空 并且评价分是5星的
                    SensitiveEvaLuaDTO sensitiveEvaLuaDTO = sensitiveDiagInfoExportRpc.queryDiagDetailByDiagId(queryDiagListDTO.getPlatformDiagId());
                    if (sensitiveEvaLuaDTO != null) {
                        if (sensitiveEvaLuaDTO.getVisiable()) {
                            returnResult = true;
                        }
                    }
                } catch (Throwable e) {
                    // 异常时不影响主流业务
                    log.error("DisvisiableButtonCheckRuleServiceImpl#checkRule error", e);
                }
            }
        }
        log.info("DisvisiableButtonCheckRuleServiceImpl#checkRule -> diagId={}, returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
        return returnResult;
    }
}
