package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.medicine.b2c.base.export.error.ErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.TradeDiagStatusChangeExportRpc
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO
import com.jd.newnethp.trade.center.export.core.enums.CancelCodeEnum
import com.jd.newnethp.trade.center.export.core.enums.CancelOperatorEnum
import com.jd.newnethp.trade.center.export.core.enums.NethpDiagEventSourceEnum
import com.jd.newnethp.trade.center.export.core.param.diagprocess.TradeCancelDiagParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired
/**
 * 用户取消问诊单
 * 用户取消专用，内部有默认取消原因
 * @author zhangyafeng1
 * @date 2023-11-27 16:39
 */
class FrontFassUserCancelOrderScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassUserCancelOrderScript.class);

    @Autowired
    private TradeDiagStatusChangeExportRpc tradeDiagStatusChangeExportRpc;
    @Autowired
    private DiagDetailExportRpc detailExportRpc;

    @Override
    Object run(Binding binding) {
        Map result = new HashMap();
        String userPin = (String) binding.getVariable("pin");
        Object orderIdObj = binding.getVariable("orderId");
        Long orderId = null;
        if (Objects.nonNull(orderIdObj)) {
            if (orderIdObj instanceof Long) {
                orderId = (Long) orderIdObj;
            } else if (orderIdObj instanceof String) {
                orderId = Long.valueOf(orderIdObj);
            }
        }

        if (StringUtil.isEmpty(userPin)){
            // 不是自己的单，不能取消
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_ILLEGALITY);
        }
        Long diagId = null;
        Object diagIdObj = binding.getVariable("diagId");
        if (Objects.nonNull(diagIdObj)) {
            if (diagIdObj instanceof Long) {
                diagId = (Long) diagIdObj;
            } else if (diagIdObj instanceof String) {
                diagId = Long.valueOf(diagIdObj);
            }
        }
        logger.info("FrontFassUserCancelOrderScript->run,userPin:{}, orderId:{}, diagId:{}", userPin, orderId,diagId);
        // rpc查询问诊单信息，确保取消问诊的是用户自己
        DiagDetailDTO diagDetailDTO = null;
        if (Objects.nonNull(orderId)){
             diagDetailDTO = detailExportRpc.getNethpDiagDetailByOrderId(orderId, userPin)
        } else if (Objects.nonNull(diagId)) {
             diagDetailDTO = detailExportRpc.getNethpDiagDetailByDiagId(diagId, userPin)
        }
        if (Objects.isNull(diagDetailDTO)) {
            // 不是自己的单，不能取消
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_ILLEGALITY);
        }
        // 构造取消参数
        TradeCancelDiagParam tradeCancelDiagParam = new TradeCancelDiagParam()
                .setDiagId(diagDetailDTO.getDiagInfoDTO().getPlatformDiagId())
        // 11 用户取消
                .setCancelCode(CancelCodeEnum.USER_DIAG.getCancelCode())
        // "USER" 用户取消
                .setCancelOperatorCode(CancelOperatorEnum.USER.getCode())
//                .setCancelOperatorDetail(cancelOperatorDetail)
        // 122 患者/用户主动取消
                .setCancelReasonCode(122)
//                .setOtherReason("患者/用户主动取消")
                .setSync(true)
                .setDiagEventSourceCode(NethpDiagEventSourceEnum.USER.getCode());

        try {
            Boolean res = tradeDiagStatusChangeExportRpc.cancelDiag(tradeCancelDiagParam);
            result.put("result", res);
        } catch (BusinessException e) {
            logger.info("FrontFassUserCancelOrderScript->run,userPin:{}, orderId:{}, errorCode:{}, {}", userPin, orderId, e.getErrorCode().getCode(), e.getErrorCode().getDescription());
            // code=2014289已取消导致取消失败；code=2014288已接诊导致取消失败；code=2014290已完成导致取消失败
            if (!Objects.equals(e.getErrorCode().getCode(), "2014289")
                    && !Objects.equals(e.getErrorCode().getCode(), "2014288")
                    && !Objects.equals(e.getErrorCode().getCode(), "2014290")
                    && !Objects.equals(e.getErrorCode().getCode(), "2014300")
            ) {
                // 这俩code前端会刷新页面，不是这俩code，前端出toast，这里重置一下mes文案用于前端toast
                throw new BusinessException(new ErrorCode() {
                    @Override
                    String getCode() {
                        return e.getErrorCode().getCode()
                    }

                    @Override
                    String getDescription() {
                        return "取消失败，请重试";
                    }
                })
            } else {
                // 其他的直接抛
                throw e;
            }
        }
        return result
    }
}
