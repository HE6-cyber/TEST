package com.jd.newnethp.diag.front.center.service.messageframe.checkfunction;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MessageConstants;
import com.jd.newnethp.diag.review.autoump.util.AutoUmpUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.MessageCheckService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;

/**
 * 预约加号消息前置规则过滤器
 * @author chenweixu3
 * @date 2023/2/15 8:52 PM
 **/
@Slf4j
@Service("inDiagCallCheckFunctionImpl")
public class InDiagCallCheckFunctionImpl implements MessageCheckService {

    @Autowired
    private AutoUmpUtil autoUmpUtil;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    @JProfiler(jKey = "FM.MessageCheckService.inDiagCallCheckFunctionImpl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean exeCuteRule(SendMessageData sendMessageData, MessageConfig messageConfig) {
        Boolean result = false;
        if (Objects.isNull(sendMessageData) || CollectionUtils.isEmpty(sendMessageData.getParam())) {
            log.info("inDiagCallCheckFunctionImpl#exeCuteRule -> sendMessageData is null");
            return result;
        }
        Long diagId = null;
        try {
            NethpDiagEventParam nethpDiagEventParam = JsonUtil.parseObject(JsonUtil.toJSONString(sendMessageData.getParam().get(MessageConstants.MSG_PARAM_DIAG_EVENT)), NethpDiagEventParam.class);
            diagId = nethpDiagEventParam.getDiagId();
            List<Long> diagTypeList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.IN_DIAG_CALL_CHECK_FUNCTION_DIAG_TYPE_LIST, Long.class);
            if (diagTypeList.contains(nethpDiagEventParam.getDiagType())) {
                result = true;
            }
        } catch (Exception e) {
            log.error("inDiagCallCheckFunctionImpl#exeCuteRule -> has error", e);
            autoUmpUtil.businessAlarm(UmpKeyConstant.FRONT_MESSAGE_FRAME_PROCESS_ERROR, "diagId=" + diagId + ",inDiagCallCheckFunctionImpl执行异常");
        }
        return result;
    }

}