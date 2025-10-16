package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @ClassName ChatbotModelParameterBuildUtils
 * @Author gaoyanguo3
 * @Description
 * @Date 22:03 2025/6/23
 **/
@Component
@Slf4j
public class ChatbotModelParameterBuild2Utils {

    @Autowired
    private DuccUtil duccUtil;

    public Map<String, Object> buildModelParameterByListener(StreamEventSourceListener listener) {

        String sceneCode = null;
        String appKey = null;
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
        if (StringUtil.isNotBlank(config)) {
            Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(listener.getScreenItemInfo().getScreenItemId().toString());
            sceneCode = sceneMap.get(listener.getScreenItemInfo().getChatBotPin());
            appKey = sceneMap.get("appKey");
        }
        if (StringUtil.isBlank(sceneCode)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String pin = listener.getScreenItemInfo().getPin();
        String requestId = listener.getStreamChatId();
        String model = RobotConstants.DEFAULT_MODEL;
        ChatMessageDTO messageDTO = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
        final Map<String, Object> modelParameter = ChatbotModelParameterBuildUtils.buildModelParameter(appKey, sceneCode, pin, requestId, Collections.singletonList(messageDTO), null, model);
        modelParameter.put("method", "jdh.component.intent.robot");

        return modelParameter;
    }

}
