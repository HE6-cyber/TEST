package com.jd.newnethp.diag.front.center.service.vega.script

import com.google.common.collect.Sets
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo
import com.jd.newnethp.diag.front.center.common.utils.DiagCheckUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagButtonDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO
import com.jd.newnethp.trade.center.export.core.enums.PayStatusEnum
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Value;

/**
 * 主站订单详情页按钮集合， 按钮集合放在扩展字段的buttonList中
 * 以后所有按钮都放在这个脚本中，目前FrontFassDiagRecordButton中也有按钮，以后应当迁过来但需前端配合
 * @author zhangyafeng1
 * @date 2023-11-22 11:49
 */
class FrontFassMainOrderDetailButtonScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(FrontFassMainOrderDetailButtonScript.class);
    // 允许露出取消按钮的问诊类型  prd:https://cf.jd.com/pages/viewpage.action?pageId=1380337885 第5条
    private static Set<Integer> allowDiagTypeSet = Sets.newHashSet(10013,30000,20000,10000,10008,10030);

    @Value('${ducc-env}')
    private String env;

    @Override
    Object run(Binding binding) {
        HashMap<String, Object> mapOrderDetailContextDTO = binding.getVariable("param") as HashMap<String, Object>;
        if (Objects.isNull(mapOrderDetailContextDTO)) {
            logger.error("FrontFassMainOrderDetailCancelButtonScript->run, mapOrderDetailContextDTO is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO) mapOrderDetailContextDTO.get("orderDetailContextDTO")
        logger.info("FrontFassMainOrderDetailCancelButtonScript->run, orderDetailContextDTO:{}", JsonUtil.toJSONString(orderDetailContextDTO));
        NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
        MainOrderDetailDTO result = orderDetailContextDTO.getResult();
        Map<String, Object> extendMap = result.getExtendMap();

        List<DiagButtonDTO> buttonList = new ArrayList<>();
        extendMap.put("buttonList", buttonList);

        // 构造取消按钮对象
        buildCancelButton(nethpDiagInfo, buttonList);
        // 无需返回，给null即可
        return null;
    }

    /**
     * 取消按钮
     */
    private void buildCancelButton(NethpDiagInfo nethpDiagInfo, List<DiagButtonDTO> buttonList) {
        // 检查问诊类型是否在允许露出取消按钮的烦我内
        if (!allowDiagTypeSet.contains(nethpDiagInfo.getDiagType())) {
            logger.info("FrontFassMainOrderDetailCancelButtonScript->buildCancelButton,该diagType不露出取消按钮，orderId:{}, diagId:{}, userPin:{}, diagType:{}",
                    nethpDiagInfo.getOrderId(), nethpDiagInfo.getPlatformDiagId(), nethpDiagInfo.getUserPin(), nethpDiagInfo.getDiagType());
            return ;
        }
        // 检查问诊单状态是否是待接诊状态
        boolean waitReply = DiagCheckUtil.checkDiagStatusIsWaitReply(nethpDiagInfo.getDiagnoseStatus(), nethpDiagInfo.getCancelStatus())
                && Objects.equals(PayStatusEnum.PAID.payStatus, nethpDiagInfo.getPayStatus());
        if (!waitReply) {
            logger.info("FrontFassMainOrderDetailCancelButtonScript->buildCancelButton,该diagType不露出取消按钮，orderId:{}, diagId:{}, userPin:{}, diagnoseStatus:{}, cancelStatus:{}",
                    nethpDiagInfo.getOrderId(), nethpDiagInfo.getPlatformDiagId(), nethpDiagInfo.getUserPin(), nethpDiagInfo.getDiagnoseStatus(), nethpDiagInfo.getCancelStatus());
            return ;
        }

        DiagButtonDTO cancelButton = new DiagButtonDTO();
        cancelButton.setButtonId("cancelButton");
        cancelButton.setButtonString("取消");
        cancelButton.setButtonType(2);
        if (Objects.equals(FrontConstant.PRODUCTION_ENV, env)) {
            cancelButton.setUrl("https://laputa.healthjd.com/nethpOrderCancel/orderFlow/cancelPage?orderId=" + nethpDiagInfo.getOrderId());
        } else {
            cancelButton.setUrl("https://laputa-yf.healthjd.com/nethpOrderCancel/orderFlow/cancelPage?orderId=" + nethpDiagInfo.getOrderId());
        }
        buttonList.add(cancelButton);
    }
}
