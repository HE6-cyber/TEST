package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.doctor.side.front.export.gdiag.dto.ConsultationInfoDTO;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListButtonCheckRuleService;
import com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.NethpGdiagInfoRPC;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表查看报告按钮校验逻辑
 * author zhangshaodi
 *
 * @date 2023/7/27 15:57
 */
@Slf4j
@Service("showConsultationButtonCheckRule")
public class ShowConsultationButtonCheckRuleServiceImpl implements DiagListButtonCheckRuleService {
    @Autowired
    private NethpGdiagInfoRPC nethpGdiagInfoRPC;
    @Override
    public Boolean checkRule(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        Boolean returnResult = false;
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 预约加号、随访 没有查看报告按按钮
        if (!DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType) && !DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagType)) {
            //查看会诊报告按钮
            // 完成状态，且订单类型是专家会诊
            if (DiagStatusEnum.DIAG_FINISH_ALL.getDiagnoseStatus().equals(queryDiagListDTO.getDiagnoseStatus())) {
                if (DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagType)) {
                    JSONObject jsonObject = JsonUtil.parseObject(queryDiagListDTO.getBusinessData());
                    Long gdiagId = jsonObject.getLong("gdiagId");
                    ConsultationInfoDTO consultationDetail = null;
                    try {
                        consultationDetail = nethpGdiagInfoRPC.getConsultationDetail(queryDiagListDTO.getDoctorPin(), gdiagId);
                    } catch (Exception e) {
                        // 异常时不影响主流业务
                        log.error("ShowConsultationButtonCheckRuleServiceImpl#checkRule#nethpGdiagInfoRPC.getConsultationDetail -> has error", e);
                    }
                    if (consultationDetail != null && consultationDetail.getConclusionDiagnosis() != null) {
                        returnResult = true;
                    }
                }
            }
        }
        log.info("ShowConsultationButtonCheckRuleServiceImpl#checkRule -> diagId={}, returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
        return returnResult;
    }
}
