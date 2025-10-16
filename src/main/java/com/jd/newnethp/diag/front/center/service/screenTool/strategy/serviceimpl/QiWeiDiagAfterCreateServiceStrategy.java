package com.jd.newnethp.diag.front.center.service.screenTool.strategy.serviceimpl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotScreenRecordInfoService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateServiceStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.sessionimpl.QiWeiCreateSessionStrategy;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author zhangkai317
 * @description: 基于企业微信诊后医生智能体的创建策略
 * @date 2025年07月22日
 */
@Slf4j
@Component("qiWeiDiagAfterCreateServiceStrategy")
public class QiWeiDiagAfterCreateServiceStrategy implements RobotCreateServiceStrategy {

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private QiWeiCreateSessionStrategy qiWeiCreateSessionStrategy;

    @Autowired
    private RobotScreenRecordInfoService robotScreenRecordInfoService;

    @Autowired
    private JimRedisService jimRedisService;


    @Override
    public void createService(ScreenItemInfo screenItemInfo) {
        createServiceStrategy11(screenItemInfo);
    }


    private void createServiceStrategy11(ScreenItemInfo screenItemInfo) {
        // 检测ID的时长
        // duration=持续时长，计算记录结束时间，interval=间隔，用于指定时段内存在未结束的记录时是否新建记录
        int duration  = getFirstValidStrategyDuration(screenItemInfo);

        log.info("QiWeiCreateServiceStrategy.createServiceStrategy11 duration={}", duration);
        String userPin = screenItemInfo.getPin();
        String groupId = screenItemInfo.getGroupId();
        String screenItemInfoGroupIdCacheKey = ScreenItemInfo.getScreenItemInfoGroupIdCacheKey(userPin, groupId);

        boolean  createNewRecord = checkNeedCreateNewScreenRecord(screenItemInfo,duration,screenItemInfoGroupIdCacheKey);
        log.info("QiWeiCreateServiceStrategy.createServiceStrategy11 createNewRecord={}", createNewRecord);
        if (!createNewRecord){
            return;
        }

        // 不存在未结束记录时或者上一条检测记录强制创建新record，立即新建记录
        //创建服务逻辑
        ScreenRecordParam createParam = new ScreenRecordParam();
        createParam.setScreenItemId(screenItemInfo.getScreenItemId());
        createParam.setUserPin(screenItemInfo.getPin());
        createParam.setGroupId(screenItemInfo.getGroupId());
        createParam.setUnionId(screenItemInfo.getUnionId());

        //创建算法会话
        JSONObject sidMap = qiWeiCreateSessionStrategy.create(screenItemInfo);

        createParam.setSid(sidMap.getString("sid"));
        createParam.setScreenDesc(screenItemInfo.getScreenDesc());
        createParam.setScreenDepartmentId(screenItemInfo.getScreenDepartmentId());
        createParam.setStartTime(new Date());
        createParam.setScreenStatus(1);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("parentId", screenItemInfo.getParentId());
        jsonObject.put("tenantType", screenItemInfo.getTenantType());
        jsonObject.put("chatbotPin", screenItemInfo.getChatBotPin());
        jsonObject.put("url", screenItemInfo.getUrl());
        jsonObject.putAll(sidMap);
        createParam.setExtInfo(JsonUtil.toJSONString(jsonObject));
        if (duration > 0) {
            createParam.setExpireTime(DateUtil.addMinutes(new Date(), duration));
        }
        //创建新检测记录
        ScreenRecordDTO dto = screenToolExportRpc.saveScreenRecord(createParam);
        if (dto == null || dto.getScreenRecordId() == null) {
            log.error("QiWeiCreateServiceStrategy.createServiceStrategy11 is error,dto1={}", JsonUtil.toJSONString(dto));
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        log.info("QiWeiCreateServiceStrategy.createServiceStrategy11 创建新检测记录，screenRecordId={}", dto.getScreenRecordId());
        screenItemInfo.getExtInfo().put("isNewRecord", true);
        screenItemInfo.setScreenRecordId(dto.getScreenRecordId());
        screenItemInfo.setSid(dto.getSid());
        screenItemInfo.setStartTime(dto.getStartTime());
        screenItemInfo.setRecordExtInfo(dto.getExtInfo());
        jimRedisService.setEx(screenItemInfoGroupIdCacheKey, JsonUtil.toJSONString(screenItemInfo), 7, TimeUnit.DAYS);
        robotScreenRecordInfoService.addScreenRecordCountToCache(screenItemInfo.getScreenItemId());
    }


    /**
     * 获取第一个以"getScreen_strategy"开头的策略中非空的duration值
     * @return 找到的duration值，若未找到则返回null
     */
    public Integer getFirstValidStrategyDuration(ScreenItemInfo screenItemInfo) {
        if (screenItemInfo == null || screenItemInfo.getScreenDetailsExt() == null) {
            return 0;
        }
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();

        // 遍历所有以"getScreen_strategy"开头的key
        for (Map.Entry<String, Map<String, Object>> entry : screenDetailsExt.entrySet()) {
            if (entry.getKey().startsWith("getScreen_strategy")) {
                Map<String, Object> strategyMap = entry.getValue();
                if (strategyMap != null) {
                    Object durationObj = strategyMap.get("duration");
                    if (Objects.nonNull(durationObj)) {
                        return (Integer) durationObj;
                    }
                }
            }
        }
        return 0;
    }

    private boolean checkNeedCreateNewScreenRecord(ScreenItemInfo screenItemInfo, Integer duration,String screenItemInfoGroupIdCacheKey ){

        if (screenItemInfo.isCreateNewRecord()) {
            return true;
        }
        // 这里增加缓存逻辑

        String cacheStr = jimRedisService.get(screenItemInfoGroupIdCacheKey);
        if (StringUtil.isBlank(cacheStr)) {
            // 根据 itemId+ userPin+ groupId查询最近的检测记录
            ScreenRecordPageParam param = new ScreenRecordPageParam();
            param.setUserPin(screenItemInfo.getPin());
            param.setGroupId(screenItemInfo.getGroupId());
            param.setUnionId(screenItemInfo.getUnionId());
            param.setScreenItemIds(Lists.newArrayList(screenItemInfo.getScreenItemId()));
            param.setIndex(1);
            param.setPageSize(1);
            param.setScreenStatus(1);
            Pagination<ScreenRecordDTO> pagination = screenToolExportRpc.pageListScreenRecord(param);
            if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
                int finalDuration = duration;
                //兼容旧流程
                ScreenRecordDTO dto = pagination.getData().stream().filter(v -> DateUtil.compareDate(DateUtil.addMinutes(v.getStartTime(), finalDuration), new Date()) > 0).findFirst().orElse(null);
                if (Objects.isNull(dto)) {
                    log.info("QiWeiCreateServiceStrategy.createServiceStrategy11 dto为空");
                    return true;
                } else {
                    //最近一条record记录是进行中并且未过期并且上一条检测记录非强制创建新record，则直接返回当前record
                    screenItemInfo.setScreenRecordId(dto.getScreenRecordId());
                    screenItemInfo.setSid(dto.getSid());
                    screenItemInfo.setPid(dto.getPid());
                    screenItemInfo.setStartTime(dto.getStartTime());
                    screenItemInfo.setRecordExtInfo(dto.getExtInfo());
                    //使用进行中的检测记录
                    log.info("QiWeiCreateServiceStrategy.createServiceStrategy11 使用进行中的检测记录，screenRecordId={}", dto.getScreenRecordId());
                    screenItemInfo.getExtInfo().put("isNewChat", false);
                    jimRedisService.setEx(screenItemInfoGroupIdCacheKey, JsonUtil.toJSONString(screenItemInfo), 7, TimeUnit.DAYS);
                    return false;
                }
            }else {
                log.info("QiWeiCreateServiceStrategy.createServiceStrategy11 没有查询到数据,需要新建");
                return true;
            }
        }else {
            log.info("QiWeiCreateServiceStrategy.createServiceStrategy11 查询到缓存，直接使用缓存数据");
            ScreenItemInfo screenItemInfoCache = JsonUtil.parseObject(cacheStr,ScreenItemInfo.class);
            screenItemInfo.setScreenRecordId(screenItemInfoCache.getScreenRecordId());
            screenItemInfo.setStartTime(screenItemInfoCache.getStartTime());
            screenItemInfo.setSid(screenItemInfoCache.getSid());
            screenItemInfo.setPid(screenItemInfoCache.getPid());
            return false;
        }
    }
}

