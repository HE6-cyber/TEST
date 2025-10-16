package com.jd.newnethp.diag.front.center.service.messageframe.checkfunction;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MessageConstants;
import com.jd.newnethp.diag.review.autoump.util.AutoUmpUtil;
import com.jdh.nethp.message.frame.MessageCheckService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Objects;

/**
 * 复诊续方催医生开方系统延时消息前置过滤器
 * @author chenweixu3
 * @date 2023/2/23 5:17 PM
 **/
@Slf4j
@Service("urgeDocRxDelayCheckFunction")
public class UrgeDocRxDelayCheckFunctionImpl implements MessageCheckService {

    @Autowired
    private AutoUmpUtil autoUmpUtil;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Boolean exeCuteRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        Boolean result = false;
        if (Objects.isNull(sendMessageData) || CollectionUtils.isEmpty(sendMessageData.getParam())) {
            log.info("UrgeDocRxDelayCheckFunctionImpl#exeCuteRule -> sendMessageData is null");
            return result;
        }
        Long diagId = null;
        try {
            NethpDiagEventParam nethpDiagEventParam = JsonUtil.parseObject(JsonUtil.toJSONString(sendMessageData.getParam().get(MessageConstants.MSG_PARAM_DIAG_EVENT)), NethpDiagEventParam.class);
            diagId = nethpDiagEventParam.getDiagId();
            result = duccUtil.hasUccConfigByValue(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.URGE_DOC_RX_DELAY_MSG_SCENT_LIST, nethpDiagEventParam.getBusinessScene() + "");
        } catch (Exception e) {
            log.error("UrgeDocRxDelayCheckFunctionImpl#exeCuteRule -> has error", e);
            autoUmpUtil.businessAlarm(UmpKeyConstant.FRONT_MESSAGE_FRAME_PROCESS_ERROR, "diagId=" + diagId + ",UrgeDocRxDelayCheckFunctionImpl执行异常");
        }
        return result;
    }

}