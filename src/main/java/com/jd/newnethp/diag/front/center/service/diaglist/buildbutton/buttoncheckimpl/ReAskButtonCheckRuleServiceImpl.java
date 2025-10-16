package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl;

import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DiagCheckUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.constants.ListDuccConstants;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListButtonCheckRuleService;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 问诊单列表重新提问按钮校验逻辑
 * author zhangshaodi
 *
 * @date 2023/7/27 15:57
 */
@Slf4j
@Service("reAskButtonCheckRule")
public class ReAskButtonCheckRuleServiceImpl implements DiagListButtonCheckRuleService {
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Boolean checkRule(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {
        Boolean returnResult = false;

        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 预约加号、随访 没有重新提问按钮
        if (!DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType) && !DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagType)) {
            // 订单状态（取其他组件重新计算的订单状态）
            String orderStatus = diagOrderListItemResult.getOrderStatus();
            // innerBusinessDataInfo
            InnerBusinessData innerBusinessDataInfo = queryDiagListDTO.getInnerBusinessDataInfo();
            if ((DiagOrderStatusEnum.FINISH_DIAG.getCode().equals(orderStatus)
                    || DiagOrderStatusEnum.CANCELED.getCode().equals(orderStatus)
                    || DiagOrderStatusEnum.FINISH_REFUND.getCode().equals(orderStatus))
            ) {
                if (!VenderIdEnum.ANDING.getId().equals(queryDiagListDTO.getVenderId())
                        && !VenderIdEnum.HNZYY.getId().equals(queryDiagListDTO.getVenderId())
                        && !VenderIdEnum.NANKAI.getId().equals(queryDiagListDTO.getVenderId())
                        && !VenderIdEnum.WEICAI.getTenantType().equals(queryDiagListDTO.getTenantType())
                ) {
                    if (!DiagTypeEnum.IMAGE_TEXT_FDOCTOR_GROUP_SERVICE.getId().equals(diagType)
                            && !DiagTypeEnum.IMAGE_TEXT_FDOCTOR_FAST_GROUP_SERVICE.getId().equals(diagType)
                            && !DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagType)
                            && !DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType)
                    ) {
                        // 非定向单
                        if (DiagCheckUtil.checkExtremeSpeedDiag(diagType)) {
                            // 一病多问（40025）完成显示重新提问
                            if (DiagTypeEnum.DOCTOR_PATIENT_DIAG_YHWD.getId().equals(diagType)) {
//                            buttonList.add(DiagOrderListButtonEnum.RE_ASK.getCode());
                                returnResult = true;
                                log.info("ReAskButtonCheckRuleServiceImpl#checkRule -> diagId={}, 1 returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);

                            }
                            // 非一病多问（40025）
                            else {
                                // 如果没有接诊，且业务场景值非家医，显示重新提问
                                if (queryDiagListDTO.getReceptionDoctorId() == null) {
                                    if (innerBusinessDataInfo != null && innerBusinessDataInfo.getBusinessScene() != null) {
                                        if (!duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, ListDuccConstants.DIAG_LIST_FAMILY_DOCTOR_BUSINESS_SCENE, innerBusinessDataInfo.getBusinessScene() + "")) {
//                                    buttonList.add(DiagOrderListButtonEnum.RE_ASK.getCode());
                                            returnResult = true;
                                            log.info("ReAskButtonCheckRuleServiceImpl#checkRule -> diagId={}, 2 returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
                                        }
                                    } else {
//                                buttonList.add(DiagOrderListButtonEnum.RE_ASK.getCode());
                                        returnResult = true;
                                        log.info("ReAskButtonCheckRuleServiceImpl#checkRule -> diagId={}, 3 returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        log.info("ReAskButtonCheckRuleServiceImpl#checkRule -> diagId={}, returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
        return returnResult;
    }
}
