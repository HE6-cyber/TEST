package com.jd.newnethp.diag.front.center.service.messageframe.checkfunction;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 心理评估流程用户召回消息前置规则过滤器
 * @author anyongcong
 * @date 2023/7/21 8:52 PM
 **/
@Slf4j
@Service("psychologicalDiagFinishFunction")
public class PsychologicalDiagFinishFunctionImpl implements MessageCheckService {

    @Autowired
    private AutoUmpUtil autoUmpUtil;

    @Override
    public Boolean exeCuteRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        Boolean result = false;
        if (Objects.isNull(sendMessageData) || CollectionUtils.isEmpty(sendMessageData.getParam())) {
            log.info("PsychologicalDiagFinishFunctionImpl#exeCuteRule -> sendMessageData is null");
            return result;
        }
        Long diagId = null;
        try {
            NethpDiagEventParam nethpDiagEventParam = JsonUtil.parseObject(JsonUtil.toJSONString(sendMessageData.getParam().get(MessageConstants.MSG_PARAM_DIAG_EVENT)), NethpDiagEventParam.class);
            diagId = nethpDiagEventParam.getDiagId();
            List<Integer> businessSceneList = new ArrayList<>();
            // 心理评估流程场景值
            businessSceneList.add(483);
            businessSceneList.add(504);
            if (businessSceneList.contains(nethpDiagEventParam.getBusinessScene().intValue())) {
                result = true;
            }
        } catch (Exception e) {
            log.error("PsychologicalDiagFinishFunctionImpl#exeCuteRule -> has error", e);
            autoUmpUtil.businessAlarm(UmpKeyConstant.FRONT_MESSAGE_FRAME_PROCESS_ERROR, "diagId=" + diagId + ",PsychologicalDiagFinishFunctionImpl执行异常");
        }
        return result;
    }

}