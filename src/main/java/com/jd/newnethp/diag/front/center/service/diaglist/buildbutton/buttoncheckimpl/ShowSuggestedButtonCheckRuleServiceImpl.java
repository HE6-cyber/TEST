package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl;

import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.param.AnalysisBusinessIdentification;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListButtonCheckRuleService;
import com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.NethpGdiagInfoRPC;
import com.jd.newnethp.diag.front.center.service.rpc.mancenter.SensitiveDiagInfoExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表查看用药(包含用药建议)按钮校验逻辑
 * author zhangshaodi
 *
 * @date 2023/7/27 15:57
 */
@Slf4j
@Service("showSuggestedButtonCheckRule")
public class ShowSuggestedButtonCheckRuleServiceImpl implements DiagListButtonCheckRuleService {
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private NethpGdiagInfoRPC nethpGdiagInfoRPC;
    @Autowired
    private ListDuccConfigManager listDuccConfigManager;
    @Autowired
    private SensitiveDiagInfoExportRpc sensitiveDiagInfoExportRpc;
    @Override
    public Boolean checkRule(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        Boolean returnResult = false;
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 预约加号、随访 没有查看用药按钮
        if (!DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType) && !DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagType)) {
            if (RxStatusEnum.CHECKED.getValue().equals(AnalysisBusinessIdentification.getRxFinalStatus(queryDiagListDTO.getBusinessIdentification()))) {
                Integer hasRx = AnalysisBusinessIdentification.getHasRxIndexNum(queryDiagListDTO.getBusinessIdentification());
                if (HasRxEnum.YES_MEDICINE_SUGGESTED.getStatus().equals(hasRx)) {
                    returnResult = true;
                }
            }
        }
        log.info("ShowSuggestedButtonCheckRuleServiceImpl#checkRule -> diagId={}, returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
        return returnResult;
    }
}
