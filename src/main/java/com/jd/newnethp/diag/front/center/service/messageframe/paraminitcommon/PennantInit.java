package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.pennant.PennantService;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagDetailDTO;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 锦旗数据初始化
 *
 * @author wangtaijiang
 * @date 2024-07-31 15:10
 */
@Service
public class PennantInit implements MessageDataInit {

    private final static Logger logger = LogUtil.getLogger(PennantInit.class);

    @Autowired
    private OrderServiceRpc orderServiceRpc;

    @Autowired
    private PennantService pennantService;
    @Override
    public JSONObject initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {

        try {
            Long diagId = Long.valueOf(sendMessageData.getParam().get("diagId") + "");
            Object userPinObj = sendMessageData.getParam().get("userPin");
            String userPin = userPinObj == null ? null : userPinObj.toString();

            logger.info("PennantInit#initData -> before query diagId={}, userPin={}", diagId, userPin);
            DiagDetailDTO diagDetailDTO = orderServiceRpc.getNethpDiagDetailByDiagId(diagId, userPin);
            if (Objects.isNull(diagDetailDTO) || Objects.isNull(diagDetailDTO.getDiagInfoDTO())) {
                logger.error("PennantInit.error#initData -> orderServiceRpc.getNethpDiagDetailByDiagId is null, diagId={}, userPin={}", diagId, userPin);
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            Long skuId = diagDetailDTO.getDiagInfoDTO().getSkuId();

            JSONObject  giftInfoBySku = pennantService.getGiftInfoBySku(skuId);
            return giftInfoBySku;
        } catch (Exception e) {
            logger.error("PennantInit.error#initData -> has error", e);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        }
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.PENNANT_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.PENNANT_INIT.getKey();
    }
}
