package com.jd.newnethp.diag.front.center.service.vega.script


import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.TradeDiagInfoChangeExportRpc
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO
import com.jd.newnethp.trade.center.export.core.param.diagprocess.DiagSupplyInfoParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

/**
 * 提交问诊单取消原因
 * @author zhangyafeng1
 * @date 2023-11-09 10:55
 */
class FrontFassOrderCancelSubmitReasonScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassOrderCancelSubmitReasonScript.class);

    @Autowired
    private TradeDiagInfoChangeExportRpc tradeDiagInfoChangeExportRpc;
    @Autowired
    private DiagDetailExportRpc detailExportRpc;

    @Override
    Object run(Binding binding) {
        Map result = new HashMap();

        String userPin = binding.getVariable("pin") as String;
        Long orderId = binding.getVariable("orderId") as Long;
        String updateType = binding.getVariable("updateType") as String;
        Map diagParam = binding.getVariable("diagParam") as Map;
        // 取消人身份
        logger.info("FrontFassOrderCancelSubmitReasonScript->run|userPin:{}, orderId:{}, updateType:{}, diagParam:{}", userPin, orderId, updateType, JsonUtil.toJSONString(diagParam));
        if (StringUtil.isBlank(updateType) || Objects.isNull(orderId) || StringUtil.isBlank(updateType) || Objects.isNull(diagParam)) {
            result.put("result", false);
            return result;
        }

        // rpc查询问诊单信息，如果查不到，就不必继续了
        DiagDetailDTO dto = detailExportRpc.getNethpDiagDetailByOrderId(orderId, userPin);
        if (Objects.isNull(dto) || Objects.isNull(dto.getDiagInfoDTO())) {
            logger.error("FrontFassOrderCancelSubmitReasonScript->run|获取不到问诊单,userPin:{}, orderId:{}", userPin, orderId);
            result.put("result", false);
            return result;
        }


        // 调用rpc 提交取消原因
        DiagSupplyInfoParam param = new DiagSupplyInfoParam();
        param.setDiagId(dto.getDiagInfoDTO().getPlatformDiagId());
        param.setUserPin(userPin);
        param.setUpdateType(updateType);
        Map<String,Object> diagParamMap = new HashMap<>();
        diagParamMap.put("cancelReasonCode", diagParam.get("cancelReasonCode"));
        diagParamMap.put("cancelReason", diagParam.get("cancelReason"));
        param.setDiagParam(diagParamMap);
        try {
            Boolean res = tradeDiagInfoChangeExportRpc.updateDiagSupplyInfo(param);
        } catch (Exception e) {
            // 异常忽略，20231212 与玮祎、苗珣、王飞共同沟通，不论取消原因提交成功与否，后端都返回跳转链接，前端都跳链
        }
        result.put("jumpUrl", "https://m.healthjd.com/s/normalOrderDetail?orderId=" + dto.getDiagInfoDTO().getOrderId());
        return result;
    }
}
