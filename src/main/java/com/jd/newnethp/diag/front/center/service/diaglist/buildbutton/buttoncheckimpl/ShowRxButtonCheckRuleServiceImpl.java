package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl;

import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.param.AnalysisBusinessIdentification;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListButtonCheckRuleService;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表查看用药(含标准处方)按钮校验逻辑
 * author zhangshaodi
 *
 * @date 2023/7/27 15:57
 */
@Slf4j
@Service("showRxButtonCheckRule")
public class ShowRxButtonCheckRuleServiceImpl implements DiagListButtonCheckRuleService {
    @Override
    public Boolean checkRule(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        Boolean returnResult = false;
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 预约加号、随访 没有查看用药按按钮
        if (!DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType) && !DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagType)) {

            //卫材的判断是否查看用药逻辑和公域不是很一样。卫材的逻辑比较宽松  不会判断是否审核通过
            if (VenderIdEnum.WEICAI.getTenantType().equals(diagOrderListItemResult.getTenantType())) {
                Boolean hasRx = queryDiagListDTO.getHasRx();
                log.info("ShowRxButtonCheckRuleServiceImpl#hasRx -> diagId={}, hasRx={}", queryDiagListDTO.getPlatformDiagId(), hasRx);
                if(hasRx){
                    returnResult = true;
                }
            }else {
                if (RxStatusEnum.CHECKED.getValue().equals(AnalysisBusinessIdentification.getRxFinalStatus(queryDiagListDTO.getBusinessIdentification()))) {
                    Integer hasRx = AnalysisBusinessIdentification.getHasRxIndexNum(queryDiagListDTO.getBusinessIdentification());
                    if (HasRxEnum.YES.getStatus().equals(hasRx)) {
                        returnResult = true;
                    }
                }
            }
        }
        log.info("ShowRxButtonCheckRuleServiceImpl#checkRule -> diagId={}, returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
        return returnResult;
    }
}
