package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryChatParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @Classname ScreenChatStatusVega
 * @Description 检测工具-聊天状态
 * @Date 2023/9/20 2:25 下午
 * @Created by xuheng
 */
public class ScreenChatStatusVega extends SingletonScript {
    private static String finish = "finish";
    private static String ing = "ing";
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private JimRedisService jimRedisService;
    @Override
    public Object run(Binding binding) {
        logger.info("ScreenChatStatusVega-->inter");
        Map map = new HashMap();
        try {
            logger.info("ScreenChatStatusVega#run binding={}", JsonUtil.toJSONString(binding));
            map.put("chatStatus",ing);

            CommonChatMessage chatMessage = null;
            ScreenItemInfo screenItemInfo = null;
            if (binding.hasVariable("chatMessage")){
                Object chatMessage1 = binding.getVariable("chatMessage");
                chatMessage = (CommonChatMessage) chatMessage1;
            }
            if (binding.hasVariable("param")){
                Object param = binding.getVariable("param");
                screenItemInfo = (ScreenItemInfo) param;
            }
            if (screenItemInfo == null){
                return map;
            }
            if (Objects.nonNull(chatMessage)){
                CommonChatMessage chatMsgByMid = getChatMsgByMid(chatMessage);
                logger.info("ScreenChatStatusVega#run binding={},chatMsgByMid={}", JsonUtil.toJSONString(binding),JsonUtil.toJSONString(chatMsgByMid));
                if (chatMsgByMid != null){
                    String customJsonData = chatMsgByMid.getBody().getChatinfo().getCustomJsonData();
                    if (StringUtil.isNotBlank(customJsonData)){
                        JSONObject jsonObject1 = JsonUtil.parseObject(customJsonData);
                        String actionType = jsonObject1.getString("actionType");
                        //皮肤上传消息处理，图片暂时缓存，后续使用的地方直接取缓存
                        if ("uploadImage".equals(actionType)){
                            String type = chatMessage.getBody().getType();
                            String url = chatMessage.getBody().getUrl();
                            if ("image".equals(type) && StringUtil.isNotBlank(url)){
                                jimRedisService.setEx("chat_image_"+screenItemInfo.getScreenRecordId(),url,1, TimeUnit.DAYS);
                                map.put("chatStatus",finish);
                                map.put("resultAddChat", MapUtils.EMPTY_MAP);
                            }
                        }
                        //选择就诊人消息处理
                        if ("selectPatient".equals(actionType)){
                            String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
                            if (StringUtil.isNotBlank(customJsonData1)){
                                Long patientId = JsonUtil.parseObject(customJsonData1).getLong("patientId");
                                if (patientId != null){
                                    map.put("chatStatus",finish);
                                    map.put("resultAddChat", MapUtils.EMPTY_MAP);
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("ScreenChatStatusVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENCHATSTATUSVEGA_ERROR, String.format("ScreenChatStatusVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

    private CommonChatMessage getChatMsgByMid(CommonChatMessage chatMessage) {
        String customJsonData = chatMessage.getBody().getChatinfo().getCustomJsonData();
        Long questionMid = JsonUtil.parseObject(customJsonData).getLong("mid");
        String sid = chatMessage.getGid() != null ? chatMessage.getGid() : chatMessage.getBody().getChatinfo().getSid();
        QueryChatParam param = new QueryChatParam();
        param.setAppId(chatMessage.getFrom().getApp());
        param.setSid(sid);
        param.setMid(questionMid);
        param.setPin(chatMessage.getFrom().getPin());
        CommonChatMessage commonChatMessage = dongDongMessageExportRpc.queryMsgBymid(param);

        return commonChatMessage;
    }
}
