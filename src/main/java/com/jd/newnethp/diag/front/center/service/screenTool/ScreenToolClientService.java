package com.jd.newnethp.diag.front.center.service.screenTool;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.*;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.UserTagNewsDTO;

import java.util.List;
import java.util.Map;

public interface ScreenToolClientService {

    /**
     * 查询开屏内容
     *
     * @param param
     * @return
     */
    HealthAssistantOpenScreenDTO getOpenScreenInfo(HealthAssistantOpenScreenParam param);

    List<String> getUserTagCode(String pin);

    UserTagNewsDTO getPopupCardObj(String pin, Long screenItemId, String popupId);

    JSONObject getPopupCardJson(String pin, Long screenItemId, String popupId);

    /**
     * 查询实时的消息
     *
     * @param param
     * @return
     */
    List<Map<String, Object>> getRealTimeMsgContent(RobotRealTimeMsgQueryParam param);

    SkuRecommendInChatDto skuRecommendInChat(SkuRecommendInChatParam chatParam);

    /**
     * 器械导购
     *
     * @param chatParam
     * @return
     */
    SkuRecommendInChatDto skuRecommendInChatQX(SkuRecommendInChatParam chatParam);
}
