package com.jd.newnethp.diag.front.center.script;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.JmiBusinessOrderStatusEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.PayStatusEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum;
import groovy.lang.Binding;
import groovy.lang.Script;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Objects;

/**
 * 状态转化接fass
 * author zhangshaodi
 * FamilyCardGetDiagnoseStatus
 * @date 2023/3/16 11:23
 */
public class FamilyCardGetDiagnoseStatus extends Script {
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Override
    public Object run() {
        Binding binding = this.getBinding();
        logger.info("OrderDetailGetDiagnoseStatus param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            logger.error("FamilyCardGetDiagnoseStatus paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Map<String, Object> param = (Map<String, Object>)paramObj;
        Object diagInfo = param.get("diagInfo");
        if(Objects.isNull(diagInfo)){
            logger.error("FamilyCardGetDiagnoseStatus diagInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        DiagInfoDTO diagInfoDTO = (DiagInfoDTO)diagInfo;
        Integer cancelStatus = diagInfoDTO.getCancelStatus();
        Integer diagnoseStatus = diagInfoDTO.getDiagnoseStatus();
        Integer payStatus = diagInfoDTO.getPayStatus();
        Integer diagType = diagInfoDTO.getDiagType();
        //问诊中
        if (com.jd.newnethp.diag.patient.center.export.core.enums.PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus )
                && JmiBusinessOrderStatusEnum.DOCTOR_REPLIED.getStatus().equals(diagnoseStatus)
        ) {
            return JmiBusinessOrderStatusEnum.DOCTOR_REPLIED.getStatus();
        }
        //已完成
        if (com.jd.newnethp.diag.patient.center.export.core.enums.PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)
                &&JmiBusinessOrderStatusEnum.DIAG_FINISH_ALL.getStatus().equals(diagnoseStatus)
        ) {
            return JmiBusinessOrderStatusEnum.DIAG_FINISH_ALL.getStatus();
        }
        //已取消
        boolean isCanceled =   com.jd.newnethp.diag.patient.center.export.core.enums.PayStatusEnum.WAIT_PAY.getPayStatus().equals(payStatus) && (com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus) ||  com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus));
        if (isCanceled) {
            return JmiBusinessOrderStatusEnum.CANCELED.getStatus();
        }

        if (com.jd.newnethp.diag.patient.center.export.core.enums.PayStatusEnum.REFUND.getPayStatus().equals(payStatus)
                && (com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus))) {
            return JmiBusinessOrderStatusEnum.CANCELED.getStatus();
        }
        //退款中
        boolean isRefunding = com.jd.newnethp.diag.patient.center.export.core.enums.PayStatusEnum.PAID.getPayStatus().equals(payStatus)
                && (com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum.CANCELED.getCancelStatus().equals(cancelStatus) || com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(cancelStatus));
        if (isRefunding) {
            return JmiBusinessOrderStatusEnum.AFTER_SALE_AND_CANCELED.getStatus();
        }
        //待付款
        if (PayStatusEnum.WAIT_PAY.getPayStatus().equals(payStatus) && CancelStatusEnum.DEFAULT.getCancelStatus().equals(cancelStatus)) {
            return JmiBusinessOrderStatusEnum.WAIT_PAY.getStatus();
        }

        //40000的服务包订单，需要接订单中台状态。未使用时显示为“待服务”
        if(DiagTypeEnum.FAMILY_CARD.getId().equals(diagType) && DiagStatusEnum.WAIT_DOCTOR_REPLY.getDiagnoseStatus().equals(diagnoseStatus)){
            return JmiBusinessOrderStatusEnum.WAIT_SERVICE.getStatus();
        }
        return diagInfoDTO.getDiagnoseStatus();
    }
}
