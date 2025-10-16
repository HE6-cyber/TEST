package com.jd.newnethp.diag.front.center.service.patient.homepage.cachejob;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.jd.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.logging.rxlog.RxLogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.EncodeUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.cps.center.export.dto.jingang.floor.MainSearchFloorDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.BaseDataFloorConfig;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorManageRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.PagePitDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.PitDetailDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 楼层缓存job
 *
 * @author dupenglun
 * @date 2021-08-11 10:19
 */
public class FloorCacheJob {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * Redis服务
     */
    @Autowired
    private JimRedisService jimRedisService;

    @Resource
    private DuccUtil duccUtil;

    /**
     * 首页信息缓存，最多存50个，5分钟后过期
     */
    public static Cache<String, Object> pageFloorCache = CacheBuilder
            .newBuilder()
            .maximumSize(50)
            .build();

    /**
     * 版本号1的缓存后缀（最新版本）
     */
    public final static String VERSSION_1 = "_version_1";

    /**
     * 版本号2的缓存后缀（最新版本的上一个版本）
     */
    public final static String VERSSION_2 = "_version_2";

    /**
     * 版本号3的缓存后缀（最新版本的上上个版本）
     */
    public final static String VERSSION_3 = "_version_3";

    /**
     * scheduledExecutorService
     */
    private ScheduledExecutorService scheduledExecutorService = new ScheduledThreadPoolExecutor(1);

    @Resource
    private FloorManageRpc floorManageRpc;

    /**
     * 定时任务
     */
    @PostConstruct
    public void run(){
        try {
            RxLogUtil.generatorLogid();
            logger.info("FloorCacheJob-->run,start");
            scheduledExecutorService.scheduleAtFixedRate(new Runnable() {
                @Override
                public void run() {
                    runJob();
                }
            }, 0, 5, TimeUnit.MINUTES);

        } catch (Exception e) {
            logger.error("FloorCacheJob-->run,error", e);
        } finally {
            RxLogUtil.removeLogid();
        }
    }

    /**
     * 执行任务
     */
    private void runJob(){
        try {
            RxLogUtil.generatorLogid();
            logger.info("FloorCacheJob-->runJob,start");
            //同步楼层数据缓存
            setJGWFloorRedis();
            logger.info("FloorCacheJob-->runJob,end");
        } catch (Exception e) {
            logger.error("FloorCacheJob-->runJob,error", e);
        } finally {
            RxLogUtil.removeLogid();
        }
    }

    /**
     * 同步缓存
     */
    private void setJGWFloorRedis(){
        logger.info("FloorCacheJob-->setJGWFloorRedis");

        String pageFloorConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.FLOOR_NAME_AND_WORD_CONFIG2, "");
        Map<String, com.jd.fastjson.JSONObject> pageFloorConfigMap = JSONObject.parseObject(pageFloorConfig, Map.class);
        if (pageFloorConfigMap.isEmpty()) {
            logger.info("FloorCacheJob-->pageFloorConfigMap isEmpty");
            return;
        }
        Set<Map.Entry<String, com.jd.fastjson.JSONObject>> entries = pageFloorConfigMap.entrySet();
        for(Map.Entry<String,com.jd.fastjson.JSONObject> entry : entries){
            try {
                BaseDataFloorConfig baseDataFloorConfig = JSONObject.toJavaObject(entry.getValue(), BaseDataFloorConfig.class);
                List<MainSearchFloorDTO> mainSearchFloorDTOList = floorManageRpc.getFloorsByWord(null, baseDataFloorConfig.getWordType());
                String value = JsonUtil.toJSONString(mainSearchFloorDTOList);
                if (StringUtil.hasBlank(value)) {
                    continue;
                }
                //更新版本数据
                updateRedisVession(baseDataFloorConfig.getCacheKey(), value);
            } catch (Throwable e) {
                logger.error("FloorCacheJob-->setFloorRedis,error, config={}", JsonUtil.toJSONString(entry.getValue()));
            }
        }
    }

    /**
     * 更新redis中的版本号
     * @param value
     */
    private void updateRedisVession(String cachePrefix, String value){
        //查看最新版本和RPC调用后的返回值是否一样，来判断是否需要更新历史版本
        String encodeMD5Hex = EncodeUtil.encodeMD5Hex(value);
        String redisValue = jimRedisService.get(cachePrefix + VERSSION_1);
        logger.info("HomePageCacheJob-->updateRedisVession,redisValue={}", redisValue);
        if(null == redisValue){
            jimRedisService.set(cachePrefix + VERSSION_1, value);
            return;
        }
        String encodeMD5HexRedisKey = EncodeUtil.encodeMD5Hex(redisValue);
        logger.info("HomePageCacheJob-->updateRedisVession,encodeMD5Hex={},encodeMD5HexRedisKey={}", encodeMD5Hex, encodeMD5HexRedisKey);
        if(encodeMD5Hex.equals(encodeMD5HexRedisKey)){
            //如果RPC查询到的和缓存中的最新版一致，只需要更新最新版里的数据
            jimRedisService.set(cachePrefix + VERSSION_1, value);
            pageFloorCache.put(cachePrefix + VERSSION_1, value);
        } else {
            //如果RPC获取到的和缓存中不一致时,依次更新历史版本
            //把版本号为2的数据更新到版本为3   2-->3
            updateHistoricalCache(cachePrefix, VERSSION_2, VERSSION_3, value);
            //1-->2
            updateHistoricalCache(cachePrefix, VERSSION_1, VERSSION_2, value);
            //new-->1
            updateHistoricalCache(cachePrefix, null, VERSSION_1, value);
        }

    }

    /**
     * 设置历史版本数据
     * @param beforeVersion
     * @param afterVersion
     * @param newValue
     */
    private void updateHistoricalCache(String cachePrefix, String beforeVersion, String afterVersion, String newValue){
        logger.info("HomePageCacheJob-->updateHistoricalCache,cachePrefix={},beforeVersion={},afterVersion={},newValue={}", cachePrefix, beforeVersion, afterVersion, newValue);
        if(afterVersion != VERSSION_1) {
            String value = jimRedisService.get(cachePrefix + beforeVersion);
            //如果redis获取失败时，利用本地缓存的数据更新到redis和指定版本
            if(null != value){
                jimRedisService.set(cachePrefix + afterVersion, value);
                pageFloorCache.put(cachePrefix + afterVersion, value);
            } else {
                try {
                    Object homeCacheValue = pageFloorCache.getIfPresent(cachePrefix + afterVersion);
                    logger.info("HomePageCacheJob-->updateHistoricalCache,homeCacheValue={}", homeCacheValue);
                    //因为这里只更新历史版本的数据-所以如果redis和本地缓存都获取不到，就无法更新数据了。
                    if(null != homeCacheValue) {
                        jimRedisService.set(cachePrefix + afterVersion, JsonUtil.toJSONString(homeCacheValue));
                        pageFloorCache.put(cachePrefix + afterVersion, JsonUtil.toJSONString(homeCacheValue));
                    }
                } catch (Throwable e) {
                    logger.info("HomePageCacheJob-->updateHistoricalCache,error", e);
                }
            }
        } else {
            jimRedisService.set(cachePrefix + VERSSION_1, newValue);
            pageFloorCache.put(cachePrefix + VERSSION_1, newValue);
        }
    }
}
