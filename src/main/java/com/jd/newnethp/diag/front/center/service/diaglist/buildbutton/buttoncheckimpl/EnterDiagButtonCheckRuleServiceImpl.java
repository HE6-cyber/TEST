package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl;

import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.DiagListButtonCheckRuleService;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 问诊单列表进入问诊按钮校验逻辑
 * author zhangshaodi
 *
 * @date 2023/7/27 15:57
 */
@Slf4j
@Service("enterDiagButtonCheckRule")
public class EnterDiagButtonCheckRuleServiceImpl implements DiagListButtonCheckRuleService {
    @Override
    public Boolean checkRule(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO) {

        Boolean returnResult = false;
        // 问诊单类型
        Integer diagType = queryDiagListDTO.getDiagType();
        // 预约加号、随访 没有进入问诊按钮
        if (!DiagTypeEnum.PLUS_SIGN_DIAG.getId().equals(diagType) && !DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId().equals(diagType)) {
            // 服务类型
            Integer serviceType = queryDiagListDTO.getServiceType();
            // 订单状态（取其他组件重新计算的订单状态）
            String orderStatus = diagOrderListItemResult.getOrderStatus();
//            if(Objects.equals(queryDiagListDTO.getInnerBusinessDataInfo().getBusinessScene(),649) || Objects.equals(queryDiagListDTO.getInnerBusinessDataInfo().getBusinessScene(),648)){
//                if(DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(orderStatus)){
//                    return true;
//                }
//            }
            // 待接诊、接诊、医生分配中
            if (DiagOrderStatusEnum.WAIT_DIAG.getCode().equals(orderStatus)
                    || DiagOrderStatusEnum.IN_DIAG.getCode().equals(orderStatus)
                    || DiagOrderStatusEnum.IN_TRIAGE_DOCTOR.getCode().equals(orderStatus)
            ) {
                // 图文类的可以进入问诊 会诊单不可进入IM页
                if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceType)
                        && !DiagTypeEnum.IMAGE_TEXT_EXPERT_CONSULTATION.getId().equals(diagType)
                ) {
                    returnResult = true;
                }
            }

        }
        log.info("EnterDiagButtonCheckRuleServiceImpl#checkRule -> diagId={}, returnResult={}", queryDiagListDTO.getPlatformDiagId(), returnResult);
        return returnResult;
    }
}
