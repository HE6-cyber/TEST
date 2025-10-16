package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.TradeDiagStatusChangeExportRpc
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO
import com.jd.newnethp.trade.center.export.core.enums.DiagnoseEndCodeEnum
import com.jd.newnethp.trade.center.export.core.enums.NethpDiagEventSourceEnum
import com.jd.newnethp.trade.center.export.core.param.diagprocess.TradeDiagEndParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 用户完成问诊单
 * 用户完成问诊单，内部有默认取消原因
 * @author yangqijie
 * @date 2024-11-27 16:39
 */
class FrontFassUserDiagEndOrderScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassUserDiagEndOrderScript.class);

    @Autowired
    private TradeDiagStatusChangeExportRpc tradeDiagStatusChangeExportRpc;
    @Autowired
    private DiagDetailExportRpc detailExportRpc;

    @Override
    Object run(Binding binding) {
        Map result = new HashMap();
        String userPin = binding.getVariable("pin") as String;
        Long orderId = binding.getVariable("orderId") as Long;

        logger.info("FrontFassUserDiagEndOrderScript->run,userPin:{}, orderId:{}", userPin, orderId);
        // rpc查询问诊单信息，确保完成问诊的是用户自己
        DiagDetailDTO diagDetailDTO = detailExportRpc.getNethpDiagDetailByOrderId(orderId, userPin)
        if (Objects.isNull(diagDetailDTO)) {
            // 不是自己的单，不能取消
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_ILLEGALITY);
        }

        TradeDiagEndParam tradeDiagEndParam = new TradeDiagEndParam();
        tradeDiagEndParam.setDiagId(diagDetailDTO.getDiagInfoDTO().getPlatformDiagId());
        tradeDiagEndParam.setDiagEventSourceCode(NethpDiagEventSourceEnum.USER.getCode());
        tradeDiagEndParam.setDiagEndCode(DiagnoseEndCodeEnum.PATIENT_END.getCode())
        tradeDiagEndParam.setDiagEndDesc(DiagnoseEndCodeEnum.PATIENT_END.getDec())

        try {
            Boolean res = tradeDiagStatusChangeExportRpc.diagEnd(tradeDiagEndParam);
            result.put("result", res);
        } catch (BusinessException e) {
            logger.error("FrontFassUserDiagEndOrderScript->run,userPin:{}, orderId:{}, errorCode:{}, {}", userPin, orderId, e.getErrorCode().getCode(), e.getErrorCode().getDescription());
            throw e;
        }
        return result
    }
}
