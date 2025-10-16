package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.FirstOrderRightsRpc;
import com.jd.newnethp.diag.review.center.export.dto.WhetherHaveOrderRightsDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * 医生推荐医生拒诊或退诊自定义SendRule
 *
 * @author chenweixu3
 * @date 2022-03-03 10:57
 */
@Component("recommendDoctorCancelSmsSendRule")
public class RecommendDoctorCancelSmsSendRule extends AbstractSendMsgRule {

    /**
     * 打印日志
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private OrderServiceRpc orderServiceRpc;
    @Autowired
    private FirstOrderRightsRpc firstOrderRightsRpc;

    @Override
    protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        if (sendMessageData == null) {
            logger.warn("RecommendDoctorCancelSmsSendRule#executing -> sendMessageData为空，RecommendDoctorDeLaySmsSendRule校验不通过，不发送此规则消息");
            return false;
        }
        try {
            // 获取问诊单数据
            String diagIdStr = sendMessageData.getParam().get("diagId") + "";
            if (StringUtil.isNotBlank(diagIdStr)) {
                Long diagId = Long.parseLong(diagIdStr);
                DiagQueryParam param = new DiagQueryParam();
                param.setDiagId(diagId);
                DiagInfoDTO nethpDiagInfoByDiagId = orderServiceRpc.getNethpDiagInfoByDiagId(ClientUtil.buildNhpClientInfo(null), param);
                if (nethpDiagInfoByDiagId != null) {
                    // 判断医患之间是否存在诊后管理类订单
                    String doctorPin = StringUtils.isNotBlank(nethpDiagInfoByDiagId.getReceptionDoctorPin()) ? nethpDiagInfoByDiagId.getReceptionDoctorPin() : nethpDiagInfoByDiagId.getDoctorPin();
                    if (StringUtils.isNotBlank(doctorPin)) {
                        Boolean aBoolean = true;
                        try {
                            WhetherHaveOrderRightsDTO whetherHaveOrderRightsDTO = new WhetherHaveOrderRightsDTO();
                            whetherHaveOrderRightsDTO.setDiagType(DiagTypeEnum.AFTER_IMAGE_TEXT.getId());
                            whetherHaveOrderRightsDTO.setUserPin(nethpDiagInfoByDiagId.getUserPin());
                            whetherHaveOrderRightsDTO.setDoctorPin(doctorPin);
                            aBoolean = firstOrderRightsRpc.whetherHaveOrderRightsWithoutResourceLock(whetherHaveOrderRightsDTO);
                        } catch (Exception e) {
                            logger.error("RecommendDoctorCancelSmsSendRule#executing -> has error firstOrderRightsRpc.whetherHaveOrderRightsWithoutResourceLock");
                        }
                        return aBoolean;
                    } else {
                        return true;
                    }
                }
            } else {
                logger.error("RecommendDoctorCancelSmsSendRule#executing -> sendMessageData get diagId is null, sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
            }
        } catch (Exception e) {
            logger.error("RecommendDoctorCancelSmsSendRule#executing -> has error!", e);
        }
        return false;
    }

}