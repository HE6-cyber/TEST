package com.jd.newnethp.diag.front.center.service.messageframe.service.impl;

import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.WechatForNoticeConfig;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.WechatForNoticeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.service.WechatNoticeSelectService;
import com.jd.newnethp.diag.front.center.service.rpc.wechat.WechatExportRpc;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author songyuntong1
 * @date 2022-09-15 15:22
 */
@Slf4j
@Service
public class WechatNoticeSelectServiceImpl implements WechatNoticeSelectService {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private WechatExportRpc wechatExportRpc;
    @Autowired
    private JimRedisService jimRedisService;

    /**
     * 根据userPin查询需要通知的公众号(带缓存)(5分钟内用户关注公众号发生变化不会及时更新)
     * @param userPin
     * @param groupId
     * @return
     */
    @Override
    public List<String> getNoticeAppIds(String userPin, String groupId) {
        log.info("WechatNoticeSelectServiceImpl.getNoticeAppIds|userPin:{}",userPin);
        if (StringUtil.isBlank(userPin)) {
            return new ArrayList<>();
        }
        List<String> appIds = getAppIds(userPin, groupId);
        log.info("WechatNoticeSelectServiceImpl.getNoticeAppIds|userPin:{},appIds:{}",userPin,JsonUtil.toJSONString(appIds));
        return appIds;
//        String cacheKey = buildAppIdCacheKey(userPin);
//        String cacheValue = jimRedisService.get(cacheKey);
//        if (StringUtil.isNotBlank(cacheValue)) {
//            List<String> cachedAppIds = JsonUtil.parseObject(cacheValue, new TypeReference<List<String>>() {});
//            log.info("WechatNoticeSelectServiceImpl.getNoticeAppIds|userPin:{},cachedAppIds:{}",userPin,JsonUtil.toJSONString(cachedAppIds));
//            return cachedAppIds;
//        } else {
//            List<String> appIds = getAppIds(userPin, groupId);
//            log.info("WechatNoticeSelectServiceImpl.getNoticeAppIds|userPin:{},appIds:{}",userPin,JsonUtil.toJSONString(appIds));
//            //缓存5分钟
//            jimRedisService.setEx(cacheKey,JsonUtil.toJSONString(appIds),5, TimeUnit.MINUTES);
//            return appIds;
//        }
    }

    private List<String> getAppIds(String userPin, String groupId) {
        ArrayList<String> resultList = new ArrayList<>();
        if (StringUtil.isBlank(userPin)) {
            return resultList;
        }
        List<String> followedAppIds = null;
        try {
            followedAppIds = wechatExportRpc.getWXUserInfoListByPin(userPin);
        } catch (Exception e) {
            log.error("WechatNoticeSelectServiceImpl.getAppIds|查询用户关注的appId出错", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        if (CollectionUtil.isEmpty(followedAppIds)) {
            log.info("WechatNoticeSelectServiceImpl.getNoticeAppId|查询到userPin:{}关注的appId为空",userPin);
            return resultList;
        }
        //如果是关注多个公众号,则涉及哪些能发哪些不能发的问题
        String config = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, DuccConstant.WECHAT_NOTICE_CONFIG, "");
        Map<String, List<WechatForNoticeConfig>> wechatConfigs = JsonUtil.parseObject(config, new TypeReference<Map<String, List<WechatForNoticeConfig>>>() {});
        if (Objects.isNull(wechatConfigs) || 0 == wechatConfigs.size()) {
            log.error("WechatNoticeSelectServiceImpl.getNoticeAppId|公众号发送优先级配置为空");
            Profiler.businessAlarm(UmpCustomKeyConstant.UMP_WECHAT_NOTICE_CONFIG_IS_EMPTY, "公众号发送优先级配置为空");
            //配置为空时，降级返回老公众号
            resultList = Lists.newArrayList(WechatForNoticeEnum.JD_HEALTH.getAppId());
            return resultList;
        }
        //我们关心的公众号,即涉及到发送通知的公众号
        HashSet<String> caredAppIds = new HashSet<>();
        for (List<WechatForNoticeConfig> configs : wechatConfigs.values()) {
            configs.stream().map(WechatForNoticeConfig::getAppId).forEach(caredAppIds::add);
        }
        //关注的且是我们关心的公众号
        List<String> appIds = new ArrayList<>(Sets.intersection(Sets.newHashSet(followedAppIds), caredAppIds));
        if (CollectionUtil.isEmpty(appIds)) {
            log.info("WechatNoticeSelectServiceImpl.getNoticeAppId|用户userPin:{}没有关注涉及本次通知的公众号",userPin);
            return resultList;
        }
        //===公众号选择===
        //单个公众号不涉及发送优先级直接返回
        if (CollectionUtil.size(appIds) == 1) {
            log.info("WechatNoticeSelectServiceImpl.getNoticeAppId|查询到userPin:{}关注的appId只有一个",userPin);
            resultList.addAll(appIds);
            return resultList;
        }
        //多个公众号根据配置选择可以发送的公众号
        List<WechatForNoticeConfig> configs;
        if (StringUtil.isNotBlank(groupId) && CollectionUtil.isNotEmpty(wechatConfigs.get(groupId))) {
            configs = wechatConfigs.get(groupId);
        } else {
            configs = wechatConfigs.get("default");
        }
        if (CollectionUtil.isEmpty(configs)) {
            return resultList;
        }
        //要获取到用户关注的最高的优先级，然后取用户关注列表和最高优先级下的交集
        HashMap<String, Integer> configPriorityMap = new HashMap<>();
        configs.stream()
                .filter(Objects::nonNull)
                .filter(item -> Objects.nonNull(item.getAppId()))
                .filter(item -> Objects.nonNull(item.getPriority()))
                .forEach(item -> configPriorityMap.put(item.getAppId(), item.getPriority()));
        int tempPriority = -1;
        for (String appId : appIds) {
            if (configPriorityMap.containsKey(appId)){
                tempPriority = configPriorityMap.get(appId) > tempPriority ? configPriorityMap.get(appId) : tempPriority;
            }
        }
        //如果配置中没有匹配的appId则直接返回空集
        if (tempPriority < 0) {
            return resultList;
        }
        //配置中该优先级对应的appIds
        int finalPriority = tempPriority;
        List<String> configAppIds = configPriorityMap
                .entrySet()
                .stream()
                .filter(item -> Objects.equals(item.getValue(), finalPriority))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        //取两个集合的交集(传入的appIds以及对应配置最高优先级的appIds)
        Sets.SetView<String> intersection = Sets.intersection(Sets.newHashSet(appIds), Sets.newHashSet(configAppIds));
        List<String> allowedAppIds = new ArrayList<>(intersection);
        log.info("WechatNoticeSelectServiceImpl.getNoticeAppId|allowedAppIds:{}",JsonUtil.toJSONString(allowedAppIds));
        return allowedAppIds;
    }

    /**
     * 缓存key
     * @param userPin
     * @return
     */
    private String buildAppIdCacheKey(String userPin) {
        return String.format("%s%s",RedisConstant.USER_NOTICE_WECHAT,userPin);
    }

}