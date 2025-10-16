package com.jd.newnethp.diag.front.center.service.screenTool.util;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @ClassName RobotDetailedQaCacheUtils
 * @Author gaoyanguo3
 * @Description
 * @Date 18:09 2025/4/21
 **/
@Component
@Slf4j
public class RobotDetailedQaCacheUtils {

    @Autowired
    private JimRedisService jimRedisService;

    /**
     * 查询整个进度信息
     * @param userPin
     * @param screenRecord
     * @return
     */
    public ChatBotDetailQaInfo getDetailedQaInfoCache(String userPin, Long screenRecord) {
        String detailedQaInfoCacheKey = RobotRedisKeyUtil.getDetailedQaInfoCacheKey(userPin, screenRecord);
        String cacheValue = jimRedisService.get(detailedQaInfoCacheKey);
        if (StringUtil.isBlank(cacheValue)){
            return null;
        }
        ChatBotDetailQaInfo chatBotDetailQaInfo = JsonUtil.parseObject(cacheValue, ChatBotDetailQaInfo.class);
        return chatBotDetailQaInfo;
    }

    /**
     * 更新进度信息
     * @param userPin
     * @param screenRecord
     * @param chatBotDetailQaInfo
     */
    public void updateDetailedQaInfoCache(String userPin, Long screenRecord,ChatBotDetailQaInfo chatBotDetailQaInfo) {
        if (Objects.isNull(chatBotDetailQaInfo)){
            return;
        }
        String detailedQaInfoCacheKey = RobotRedisKeyUtil.getDetailedQaInfoCacheKey(userPin, screenRecord);
        jimRedisService.setEx(detailedQaInfoCacheKey,JsonUtil.toJSONString(chatBotDetailQaInfo),7, TimeUnit.DAYS);
    }


    /**
     * 获取当前的进度
     * @param pin
     * @param screenRecordId
     * @return
     */
    public  String    getDetailedQaProcessInfo(String pin,Long screenRecordId){
        ChatBotDetailQaInfo detailedQaInfoCache = getDetailedQaInfoCache(pin, screenRecordId);
        log.info("RobotDetailedQaCacheUtils.getDetailedQaProcessInfo=>detailedQaInfoCache={}",JsonUtil.toJSONString(detailedQaInfoCache));
        if (detailedQaInfoCache==null){
            return null;
        }
        if (Objects.equals(detailedQaInfoCache.getDetailedAaStatus(),"-1")){
            return null;
        }
        return detailedQaInfoCache.getDetailedAaStatus();
    }



}
