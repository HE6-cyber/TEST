package com.jd.newnethp.diag.front.center.service.screenTool.strategy.sessionimpl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateSessionStrategy;
import com.jd.newnethp.in.diag.export.im.dto.SessionTenantItem;
import com.jd.newnethp.in.diag.export.im.dto.SessionTenantParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author lijinzhao6
 * @description: 创建算法团队会话
 * @date 2024/5/22 15:52
 */
@Slf4j
@Component("noExpirationCreateSessionStrategy")
public class NoExpirationCreateSessionStrategy implements RobotCreateSessionStrategy {

    @Resource
    private ImQueryExportRpc imQueryExportRpc;


    @Autowired
    private FassExecuteService fassExecuteService;

    private static String CREATE_JDH_CHAT_FASS = "createJDHChatFass";

    @Override
    public JSONObject create(ScreenItemInfo screenItemInfo) {
        return createSid2(screenItemInfo);
    }


    private JSONObject createSid2(ScreenItemInfo screenItemInfo) {
        JSONObject map = new JSONObject();
        screenItemInfo.setChatBotPin(screenItemInfo.getChatBotPin());
        screenItemInfo.getExtInfo().put("isNewChat", false);
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();
        //创建咚咚会话
        if (screenDetailsExt.containsKey("createGroupParam") && screenDetailsExt.containsKey("createGroupChatBotListParam")) {
            final Object o = screenDetailsExt.get("createGroupChatBotListParam").get("robotRoleList");
            final List<SessionTenantItem> chatBotListParam = JSON.parseArray(JSON.toJSONString(o), SessionTenantItem.class);
            log.info("noExpirationCreateSessionStrategy -> createSid2 | chatBotListParam:{}", JSON.toJSONString(chatBotListParam));
            if (CollectionUtil.isEmpty(chatBotListParam)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            for (SessionTenantItem item : chatBotListParam) {
                if (Objects.equals(item.getType(), 2)) {
                    item.setPin(screenItemInfo.getPin());
                }
            }

            List<SessionTenantItem> items = new ArrayList<>(chatBotListParam);

            //创建新会话
            Map<String, Object> objectMap = screenDetailsExt.get("createGroupParam");
            SessionTenantParam param = JsonUtil.parseObject(JsonUtil.toJSONString(objectMap), SessionTenantParam.class);
            param.setOperatePin(screenItemInfo.getPin());
            param.setTenantType(screenItemInfo.getTenantType());
            param.setSessionTenantItemList(items);
            param.setBusinessId(screenItemInfo.getScreenItemId() + "_" + screenItemInfo.getPin() + "_" + System.currentTimeMillis());
            param.setSessionName(screenItemInfo.getScreenItemName());
            String sid = imQueryExportRpc.createGroup(param);
            if (StringUtil.isBlank(sid)) {
                log.error("noExpirationCreateSessionStrategy.createSid2 is error,sid={}", sid);
                throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
            }
            map.put("sid", sid);
            map.put("sidCreateTime", new Date());
            screenItemInfo.getExtInfo().put("isNewChat", true);


            //创建算法会话
            Map chatCodeMap = createAiChatCode(screenItemInfo, sid, false);
            if (MapUtils.isNotEmpty(chatCodeMap) && chatCodeMap.containsKey("chatCode")) {
                map.putAll(chatCodeMap);
            } else {
                throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
            }

        } else {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.HAVE_NO_DATA);
        }
        return map;
    }


    private Map createAiChatCode(ScreenItemInfo screenItemInfo, String sid, boolean isNewTopic) {
        Map<String, Object> objectMap = screenItemInfo.getScreenDetailsExt().get(CREATE_JDH_CHAT_FASS);
        if (MapUtils.isNotEmpty(objectMap)) {
            Map<String, Object> faasParam = Maps.newHashMap();
            faasParam.put("param", screenItemInfo);
            faasParam.put("userPin", screenItemInfo.getPin());
            faasParam.put("sid", sid);
            faasParam.put("isNewTopic", isNewTopic);
            return fassExecuteService.executeFaasScriptList(faasParam, new ArrayList<>(objectMap.keySet()));
        }
        return null;
    }


}
