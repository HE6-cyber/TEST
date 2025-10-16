package com.jd.newnethp.diag.front.center.service.screenTool.strategy.serviceimpl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateServiceStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.sessionimpl.BaseCreateSessionStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.util.CreateServiceUtil;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author lijinzhao6
 * @description: 基础创建服务策略
 * @date 2024/5/22 10:44
 */
@Slf4j
@Component("baseCreateServiceStrategy")
public class BaseCreateServiceStrategy implements RobotCreateServiceStrategy {

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private BaseCreateSessionStrategy baseCreateSessionStrategy;

    @Override
    public void createService(ScreenItemInfo screenItemInfo) {
        createServiceStrategy1(screenItemInfo);
    }


    private void createServiceStrategy1(ScreenItemInfo screenItemInfo) {

        int duration = 0;
        // 不存在未结束记录时，立即新建记录
        // duration=持续时长，计算记录结束时间，interval=间隔，用于指定时段内存在未结束的记录时是否新建记录
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();
        if (screenDetailsExt.containsKey("getScreen_strategy")) {
            Map<String, Object> objectMap = screenDetailsExt.get("getScreen_strategy");
            Object durationObj = objectMap.get("duration");
            if (Objects.nonNull(durationObj)) {
                duration = (int) durationObj;
            }
            ScreenRecordPageParam param = new ScreenRecordPageParam();
            param.setUserPin(screenItemInfo.getPin());
            param.setPid(screenItemInfo.getPid());
            param.setScreenItemIds(Lists.newArrayList(screenItemInfo.getScreenItemId()));
            param.setIndex(1);
            param.setPageSize(1);
            param.setScreenStatus(1);
            //查询当前流程中按照starTime时间最近的一条
            Pagination<ScreenRecordDTO> pagination = screenToolExportRpc.pageListScreenRecord(param);
            //如果存在判断过期时间，如果未过期，则返回该对象
            if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
                int finalDuration = duration;
                Object intervalObj = objectMap.get("interval");
                //如果配置了interval，则以interval为准，判断超时时间
                if (Objects.nonNull(intervalObj)) {
                    finalDuration = (int) intervalObj;
                }
                //兼容旧流程
                int finalDuration1 = finalDuration;
                ScreenRecordDTO dto = pagination.getData().stream().filter(v -> DateUtil.compareDate(DateUtil.addMinutes(v.getStartTime(), finalDuration1), new Date()) > 0).findFirst().orElse(null);
                if (dto != null) {
                    screenItemInfo.setScreenRecordId(dto.getScreenRecordId());
                    screenItemInfo.setSid(dto.getSid());
                    screenItemInfo.setPid(dto.getPid());
                    screenItemInfo.setStartTime(dto.getStartTime());
                    screenItemInfo.setRecordExtInfo(dto.getExtInfo());
                    //使用进行中的检测记录
                    log.info("ScreenToolServiceImpl.createScreenRecord 使用进行中的检测记录，screenRecordId={}", dto.getScreenRecordId());
                    return;
                }
            }
        }
        //如果都已超时或者结束，构建新的record落库
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenItemId(screenItemInfo.getScreenItemId());
        param.setUserPin(screenItemInfo.getPin());
        param.setPid(screenItemInfo.getPid());
        JSONObject sidMap = baseCreateSessionStrategy.create(screenItemInfo);
        param.setSid(sidMap.getString("sid"));
        param.setScreenDesc(screenItemInfo.getScreenDesc());
        param.setScreenDepartmentId(screenItemInfo.getScreenDepartmentId());
        param.setStartTime(new Date());
        List<JSONObject> chatList = CreateServiceUtil.getChatList(screenItemInfo);
        param.setScreenStatus(1);
        if (CollectionUtil.isEmpty(chatList)) {
            param.setScreenStatus(2);
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("parentId", screenItemInfo.getParentId());
        jsonObject.put("tenantType", screenItemInfo.getTenantType());
        jsonObject.put("chatbotPin", screenItemInfo.getChatBotPin());
        jsonObject.put("url", screenItemInfo.getUrl());
        jsonObject.putAll(sidMap);
        param.setExtInfo(JsonUtil.toJSONString(jsonObject));
        if (duration > 0) {
            param.setExpireTime(DateUtil.addMinutes(new Date(), duration));
        }
        //创建新检测记录
        ScreenRecordDTO dto1 = screenToolExportRpc.saveScreenRecord(param);
        if (dto1 == null || dto1.getScreenRecordId() == null) {
            log.error("ScreenToolServiceImpl.createScreenRecord is error,dto1={}", JsonUtil.toJSONString(dto1));
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }

        log.info("ScreenToolServiceImpl.createScreenRecord 创建新检测记录，screenRecordId={}", dto1.getScreenRecordId());
        screenItemInfo.setScreenRecordId(dto1.getScreenRecordId());
        screenItemInfo.setSid(dto1.getSid());
        screenItemInfo.setStartTime(dto1.getStartTime());
        screenItemInfo.setRecordExtInfo(dto1.getExtInfo());
        //如果配置了删除策略
        if (screenDetailsExt.containsKey("delScreen_strategy")) {
            //同检测项、同pin下创建新的检测记录后，之前检测记录自动结束
            Map<String, Object> objectMap = screenDetailsExt.get("delScreen_strategy");
            if (MapUtils.isEmpty(objectMap)) {
                return;
            }
            Set<String> strings = objectMap.keySet();
            if (strings.contains("itemIdAndPin")) {
                Long pid = param.getPid();
                if (pid == null) {
                    return;
                }
                ScreenRecordPageParam param2 = new ScreenRecordPageParam();
                param2.setUserPin(screenItemInfo.getPin());
                param2.setScreenItemIds(Lists.newArrayList(screenItemInfo.getScreenItemId()));
                param2.setIndex(1);
                param2.setPageSize(1);
                param.setScreenStatus(1);
                Pagination<ScreenRecordDTO> pagination = screenToolExportRpc.pageListScreenRecord(param2);
                if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
                    ScreenRecordDTO dto = pagination.getData().stream().findFirst().orElse(null);
                    if (dto != null && Objects.equals(dto1.getPid(), dto.getPid())) {
                        ScreenRecordParam param3 = new ScreenRecordParam();
                        param3.setScreenRecordId(dto.getScreenRecordId());
                        param3.setUserPin(dto.getUserPin());
                        param3.setScreenItemId(dto.getScreenItemId());
                        param3.setScreenStatus(2);
                        String extInfo = dto.getExtInfo();
                        JSONObject jsonObject1 = new JSONObject();
                        if (StringUtil.isNotBlank(extInfo)) {
                            jsonObject1 = JsonUtil.parseObject(extInfo);
                        }
                        jsonObject1.put("nextRecordId", dto1.getScreenRecordId());
                        jsonObject1.put("finishReason", "结束同pin、同检测项的其他检测记录");
                        param3.setExtInfo(JsonUtil.toJSONString(jsonObject1));
                        param3.setEndTime(new Date());
                        log.info("ScreenToolServiceImpl.createScreenRecord 同检测项、同pin下创建新的检测记录后，之前检测记录自动结束，screenRecordId={}", dto.getScreenRecordId());
                        screenToolExportRpc.saveScreenRecord(param3);
                    }
                }
            }
        }
    }


}
