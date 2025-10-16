package com.jd.newnethp.diag.front.center.script.screen.business;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.dto.ScreenBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.ScreenRecordInfoParam;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemConfigInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateServiceStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateStrategyFactory;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @ClassName ChatbotCreateScreenRecordInfoVega
 * @Author gaoyanguo3
 * @Description 创建检测Id流程
 * @Date 16:38 2025/6/5
 **/
public class ChatbotCreateScreenRecordInfoVega extends SingletonScript {

    @Autowired
    private ScreenItemConfigInfoCacheService screenItemConfigInfoCacheService;
    @Resource
    private RedisLock redisLock;

    @Autowired
    private FassExecuteService fassExecuteService;

    @Autowired
    private JimRedisService jimRedisService;


    @Autowired
    private RobotCreateStrategyFactory robotCreateStrategyFactory;

    @Override
    public Object run(Binding binding) {
        logger.info("ChatbotCreateScreenRecordInfoVega.run binding={}", JsonUtil.toJSONString(binding));
        ScreenRecordInfoParam param = (ScreenRecordInfoParam) binding.getVariable("param");
        if (Objects.isNull(param)){
            logger.error("ChatbotCreateScreenRecordInfoVega.run param为空");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Long screenItemId = param.getScreenItemId();
        String  userPin = param.getUserPin();
        if (Objects.isNull(screenItemId) || StringUtil.isBlank(userPin)){
            logger.error("ChatbotCreateScreenRecordInfoVega.run param中参数为空");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String  url = param.getUrl();
        //加并发锁
        final String currentLockKey = RobotRedisKeyUtil.getScreenBaseInfoConCurrentLockKey(screenItemId, userPin);
        final boolean lock = redisLock.tryLockWithRetry(currentLockKey, PfinderContext.getInstance().traceId(), 1, TimeUnit.SECONDS, 3, 100);
        if (!lock) {
            logger.info("ChatbotCreateScreenRecordInfoVega -> getScreenBaseInfo | 当前获取并发锁失败");
            return null;
        }
        ScreenItemInfo screenItemInfo = screenItemConfigInfoCacheService.getScreenItemConfig(screenItemId);
        logger.info("ChatbotCreateScreenRecordInfoVega -> screenItemInfo ={} ",JsonUtil.toJSONString(screenItemInfo));
        Map screenExtInfo = screenItemConfigInfoCacheService.getScreenItemExtInfo(screenItemId,screenItemInfo);

        //1.指定记录ID查看
        if (screenItemInfo == null || screenItemInfo.getScreenItemId() == null) {
            logger.error("ChatbotCreateScreenRecordInfoVega.createScreenRecord is error,screenItemInfo={}", JsonUtil.toJSONString(screenItemInfo));
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        // 创建检测Id信息
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();

        if (StringUtil.isBlank(url)){
            screenItemInfo.setUrl("https://laputa-yf.healthjd.com/AIRobotInquiry/pages/index/index?screenItemId="+screenItemId);
        }


        screenItemInfo.setPin(userPin);

        final String strategyConfigName = getStrategyConfigName(screenDetailsExt, url);
        if (StringUtil.isBlank(strategyConfigName)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        logger.info("ScreenToolServiceImpl -> strategyConfigName={}   ",strategyConfigName);

        final RobotCreateServiceStrategy strategy = robotCreateStrategyFactory.getStrategyByName(strategyConfigName);
        strategy.createService(screenItemInfo);
        strategy.handlerChatCodeRenewal(screenItemInfo);

        //创建完会话后释放锁
        redisLock.unLock(currentLockKey, PfinderContext.getInstance().traceId());
        //3
        Map extInfo = screenItemInfo.getExtInfo();
        if (!CollectionUtils.isEmpty(extInfo)){
            screenExtInfo.putAll(extInfo);
        }
        logger.info("ScreenToolServiceImpl -> getScreenBaseInfo screenExtInfo={}",JsonUtil.toJSONString(screenExtInfo));
        ScreenBaseInfoDTO screenBaseInfoDTO = convertScreenBaseInfoDTO(screenItemInfo);
        screenBaseInfoDTO.setExtInfo(screenExtInfo);

        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("param", screenItemInfo);
        faasParam.put("userPin", screenItemInfo.getPin());
        faasParam.put("screenBaseInfoDTO", screenBaseInfoDTO);
        faasParam.put("url", param.getUrl());
        Map<String, Object> objectMap = screenItemInfo.getScreenDetailsExt().get("screenInfoFass");
        //4
        if (MapUtils.isNotEmpty(objectMap)) {
            //修改screenBaseInfoDTO内的信息并返回
            fassExecuteService.executeFaasScriptList(faasParam, new ArrayList<>(objectMap.keySet()));
        }
        //5 执行会话流程
        String key = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, screenItemInfo.getScreenRecordId().toString());
        boolean isChat = false;
        String value = jimRedisService.get(key);
        //如果是第一次进来，并且itemInfo缓存也不存在：即是新建的record；
        if (StringUtil.isBlank(value)) {
            value = JsonUtil.toJSONString(screenItemInfo);
        }
        jimRedisService.setEx(key, value, 30, TimeUnit.DAYS);
        return screenBaseInfoDTO;
    }


    /**
     * 类型转换
     *
     * @param info
     * @return ScreenBaseInfoDTO
     */
    private ScreenBaseInfoDTO convertScreenBaseInfoDTO(ScreenItemInfo info) {
        ScreenBaseInfoDTO dto = new ScreenBaseInfoDTO();
        if (info != null) {
            BeanUtil.copyProperties(info, dto);
        }
        return dto;
    }


    private String getStrategyConfigName(Map<String, Map<String, Object>> screenDetailsExt, String url) {
        String configName = null;
        final Set<String> stringSet = screenDetailsExt.keySet();
        for (String key : stringSet) {
            if (key.startsWith("getScreen_strategy")) {
                configName = key;
                break;
            }
        }
        return configName;
    }
}
