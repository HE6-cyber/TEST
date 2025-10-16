package com.jd.newnethp.diag.front.center.service.screenTool.cache;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenItemConfigClientRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotJsonUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.review.center.export.dto.ScreenItemQueryParam;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenItemDTO;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @ClassName ScreenItemConfigInfoCacheService
 * @Author gaoyanguo3
 * @Description
 * @Date 10:45 2025/6/6
 **/
@Component
@Slf4j
public class ScreenItemConfigInfoCacheService {

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private ScreenItemConfigClientRpc screenItemConfigClientRpc;

    @Autowired
    private DuccUtil duccUtil;

    public ScreenItemInfo getScreenItemConfig(Long screenItemId) {
        log.info("ScreenItemConfigInfoCacheService.getScreenItemConfig screenItemId={}",screenItemId);
        if (Objects.isNull(screenItemId)){
            return null;
        }
        String duccConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemId, "");
        if (StringUtil.isNotBlank(duccConfig)){
            return  JsonUtil.parseObject(duccConfig,ScreenItemInfo.class);
        }
        ScreenItemDTO screenItemDTO = getScreenItemDTO(screenItemId);
        if (screenItemDTO == null){
            log.info("ScreenItemConfigInfoCacheService.getScreenItemConfig 查询screenItemDTO为空 itemId={}",screenItemId);
            return null;
        }
        String itemConfig = screenItemDTO.getItemConfig();
        String itemExtInfo = screenItemDTO.getItemExtConfig();
        ScreenItemInfo screenItemInfo  = JsonUtil.parseObject(itemConfig,ScreenItemInfo.class);
        screenItemInfo.setScreenItemId(screenItemId);
        if (StringUtil.isNotBlank(itemExtInfo)){
            Map<String,Object> extMap =JsonUtil.parseObject(itemExtInfo,Map.class);
            screenItemInfo.setExtInfo(extMap);
        }
        return screenItemInfo;
    }

    @Nullable
    private ScreenItemDTO getScreenItemDTO(Long screenItemId) {
        // 下面的是数据库存储的
        String chatBotItemConfigCacheKey = RobotRedisKeyUtil.getChatBotItemConfigCacheKey(screenItemId);
        String config = jimRedisService.get(chatBotItemConfigCacheKey);
        ScreenItemDTO screenItemDTO = null;
        if (StringUtil.isBlank(config)) {
            ScreenItemQueryParam param = new ScreenItemQueryParam();
            param.setItemId(screenItemId);
            screenItemDTO = screenItemConfigClientRpc.queryScreenItemByItemId(param);
            if (screenItemDTO == null) {
                log.error("ScreenItemConfigInfoCacheService.getScreenItemConfig itemId={}没有查询到配置信息", screenItemId);
                return null;
            }
            jimRedisService.setEx(chatBotItemConfigCacheKey, ChatbotJsonUtils.toJSONString(screenItemDTO), 30, TimeUnit.DAYS);
        } else {
            screenItemDTO = JsonUtil.parseObject(config, ScreenItemDTO.class);
        }
        return screenItemDTO;
    }


    /**
     * 获取基础信息
     * @param screenItemId
     * @return
     */
    public  String  getScreenConfig(Long screenItemId){
        if (Objects.isNull(screenItemId)){
            return null;
        }
        String duccConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemId, "");
        if (StringUtil.isNotBlank(duccConfig)){
            return  duccConfig;
        }

        ScreenItemDTO screenItemDTO = getScreenItemDTO(screenItemId);
        if (screenItemDTO==null){
            log.error("ScreenItemConfigInfoCacheService.getScreenConfig itemId={}没有查询到配置信息", screenItemId);
            return null;
        }
        String itemConfig = screenItemDTO.getItemConfig();
        return itemConfig;
    }



    public Map  getScreenItemExtInfo(Long screenItemId,ScreenItemInfo screenItemInfo){
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_extInfo_itemId_" + screenItemId, "");
        if (StringUtil.isBlank(config)){
            config = JsonUtil.toJSONString(screenItemInfo.getExtInfo());
            if (StringUtil.isBlank(config)){
                return new HashMap();
            }
        }
        Map<String,Object> extInfoMap =JsonUtil.parseObject(config,Map.class);
        log.info("ScreenItemConfigInfoCacheService.getScreenItemExtInfo,getScreenItemExtInfo:{}", JsonUtil.toJSONString(extInfoMap));
        return extInfoMap;

    }

}
