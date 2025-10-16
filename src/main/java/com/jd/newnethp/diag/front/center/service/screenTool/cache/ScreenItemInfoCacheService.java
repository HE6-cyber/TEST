package com.jd.newnethp.diag.front.center.service.screenTool.cache;

import com.alibaba.fastjson.JSON;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class ScreenItemInfoCacheService {

    @Autowired
    private JimRedisService jimRedisService;

    /**
     * 更新缓存中的robotSceneFlag
     *
     * @param screenItemInfo
     * @param robotSceneFlag
     */
    public void updateScreenItemInfoCache(ScreenItemInfo screenItemInfo, String robotSceneFlag, String entry) {
        if (Objects.isNull(screenItemInfo)) {
            log.info("ScreenItemInfoCacheService.updateScreenItemInfoCache==>screenItemInfo为空");
            return;
        }
        log.info("ScreenItemInfoCacheService.updateScreenItemInfoCache  entry={}, beforeFlag={},newFlag={},screenRecordId={}", entry, screenItemInfo.getRobotSceneFlag(), robotSceneFlag, screenItemInfo.getScreenRecordId());
        screenItemInfo.setRobotSceneFlag(robotSceneFlag);
        String key = ScreenItemInfo.getScreenItemInfoCacheKey(screenItemInfo.getPin(), screenItemInfo.getScreenRecordId().toString());
        log.info("ScreenItemInfoCacheService.updateScreenItemInfoCache==>cacheKey={}", key);
        jimRedisService.setEx(key, JSON.toJSONString(screenItemInfo), 30, TimeUnit.DAYS);
    }

    public ScreenItemInfo getByRecordIdFromCache(String userPin, Long screenRecordId) {
        String key = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, screenRecordId.toString());
        String cacheStr = jimRedisService.get(key);
        if (StringUtil.isNotEmpty(cacheStr)) {
            return JsonUtil.parseObject(cacheStr, ScreenItemInfo.class);
        }
        return null;
    }

    public void updateScreenItemInfoCache(ScreenItemInfo screenItemInfo, String entry) {
        if (Objects.isNull(screenItemInfo)) {
            log.info("ScreenItemInfoCacheService.updateScreenItemInfoCache==>screenItemInfo为空");
            return;
        }
        String key = ScreenItemInfo.getScreenItemInfoCacheKey(screenItemInfo.getPin(), screenItemInfo.getScreenRecordId().toString());
        String cacheValue = JSON.toJSONString(screenItemInfo);
        jimRedisService.setEx(key, cacheValue, 30, TimeUnit.DAYS);
        log.info("ScreenItemInfoCacheService.updateScreenItemInfoCache entry={}, newScreenItemInfo={},screenRecordId={}", entry, cacheValue, screenItemInfo.getScreenRecordId());
    }
}
