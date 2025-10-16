package com.jd.newnethp.diag.front.center.service.screenTool.strategy.sessionimpl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateSessionStrategy;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.in.diag.export.im.dto.SessionTenantItem;
import com.jd.newnethp.in.diag.export.im.dto.SessionTenantParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author lijinzhao6
 * @description: 创建咚咚会话和算法团队会话
 * @date 2024/5/22 15:52
 */
@Slf4j
@Component("dongJDHCreateSessionStrategy")
public class DongJDHCreateSessionStrategy implements RobotCreateSessionStrategy {

    @Autowired
    private ImQueryExportRpc imQueryExportRpc;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private FassExecuteService fassExecuteService;

    private static String CREATE_JDH_CHAT_FASS = "createJDHChatFass";

    @Override
    public JSONObject create(ScreenItemInfo screenItemInfo) {
        return createSid2(screenItemInfo);
    }


    private JSONObject createSid2(ScreenItemInfo screenItemInfo) {
        JSONObject map = new JSONObject();
        String sid = null;
        Date sidCreateTime = null;
        String chatCode = null;
        String chatBotPin = null;
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();
        //多次检测合并会话
        if (screenDetailsExt.containsKey("getSid_strategy")) {
            Map<String, Object> objectMap = screenDetailsExt.get("getSid_strategy");
            ScreenRecordPageParam param = new ScreenRecordPageParam();
            param.setUserPin(screenItemInfo.getPin());
            param.setPid(screenItemInfo.getPid());
            param.setScreenItemIds(Lists.newArrayList(screenItemInfo.getScreenItemId()));
            param.setIndex(1);
            param.setPageSize(1);

            Pagination<ScreenRecordDTO> pagination = screenToolExportRpc.pageListScreenRecord(param);
            if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
                Object duration = objectMap.get("duration");
                int duration1 = (int) duration;
                ScreenRecordDTO dto = pagination.getData().stream().findFirst().orElse(new ScreenRecordDTO());
                String extInfo = dto.getExtInfo();
                JSONObject jsonObject = JsonUtil.parseObject(extInfo);
                if (StringUtil.isNotBlank(extInfo)) {
                    sidCreateTime = jsonObject.getDate("sidCreateTime");
                    chatCode = jsonObject.getString("chatCode");
                    chatBotPin = jsonObject.getString("chatbotPin");

                }

                sidCreateTime = sidCreateTime != null ? sidCreateTime : dto.getStartTime();
                if (DateUtil.compareDate(DateUtil.addMinutes(sidCreateTime, duration1), new Date()) > 0) {
                    sid = dto.getSid();
                }
                //置空
                if(jsonObject.containsKey("noShowInPersonalCenter") &&  jsonObject.getBoolean("noShowInPersonalCenter")) {
                    log.info("DongJDHCreateSessionStrategy -> createSid2 | noShowInPersonalCenter,用户清空个人中心历史会话,新建sid");
                    sid = "";
                }
            }
        }

        if (StringUtil.isNotBlank(sid)) {
            map.put("sid", sid);
            map.put("sidCreateTime", sidCreateTime);
//            map.put("chatCode", chatCode);
            Map chatCodeMap = createAiChatCode(screenItemInfo, sid, false);
            log.info("DongJDHCreateSessionStrategy -> createSid2 | chatCodeMap:{}", JSON.toJSONString(chatCodeMap));
            if (MapUtils.isNotEmpty(chatCodeMap) && chatCodeMap.containsKey("chatCode")) {
                map.put("chatCode", chatCodeMap.get("chatCode"));
                map.putAll(chatCodeMap);
            } else {
                throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
            }
            screenItemInfo.setChatBotPin(chatBotPin);
            screenItemInfo.getExtInfo().put("isNewChat", false);
            return map;
        } else {
            //创建咚咚会话
            if (screenDetailsExt.containsKey("createGroupParam") && screenDetailsExt.containsKey("createGroupChatBotListParam")) {

                final Object o = screenDetailsExt.get("createGroupChatBotListParam").get("robotRoleList");

                final List<SessionTenantItem> chatBotListParam = JSON.parseArray(JSON.toJSONString(o), SessionTenantItem.class);
//            List<SessionTenantItem> chatBotListParam = (List<SessionTenantItem>) screenDetailsExt.get("createGroupChatBotListParam").get("robotRoleList");
                log.info("ScreenToolServiceImpl -> createSid2 | chatBotListParam:{}", JSON.toJSONString(chatBotListParam));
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
                sid = imQueryExportRpc.createGroup(param);
                sidCreateTime = new Date();
                map.put("sid", sid);
                map.put("sidCreateTime", sidCreateTime);
                screenItemInfo.getExtInfo().put("isNewChat", true);
            } else {
                throw BusinessException.asBusinessException(AppBusinessErrorCode.HAVE_NO_DATA);
            }
        }

        if (StringUtil.isBlank(sid)) {
            log.error("ScreenToolServiceImpl.createSid2 is error,sid={}", sid);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }

        //创建算法会话
        Map chatCodeMap = createAiChatCode(screenItemInfo, sid, false);
        if (MapUtils.isNotEmpty(chatCodeMap) && chatCodeMap.containsKey("chatCode")) {
            map.putAll(chatCodeMap);
        } else {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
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
