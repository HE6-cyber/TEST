package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.fastjson.JSONObject;
import com.jd.health.disease.dto.DiseaseSymptomKeywordDTO;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.cps.center.export.dto.jingang.floor.MainSearchFloorDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.WordTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.cachejob.FloorCacheJob;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.BaseDataFloor;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.BaseDataFloorConfig;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorElementRpc;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorManageRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

/**
 * 主数据楼层实现接口
 *
 * @author dupenglun
 * @date 2021-06-30 14:37
 */
@Service("baseData")
public class BaseDataFloorServiceImpl implements FloorService {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private FloorManageRpc floorManageRpc;

    @Resource
    private DuccUtil duccUtil;

    /**
     * Redis服务
     */
    @Autowired
    private JimRedisService jimRedisService;

    @Resource
    private FloorElementRpc floorElementRpc;
    /**
     * 灰度
     */
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 获取楼层信息
     * @param map 接口入参
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.BaseDataFloorServiceImpl.getFloor", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getFloor(Map map) {
        String pageName = map.get("page").toString();
        String channel = map.get("channel").toString();
        String word = map.get("word").toString();
        Integer wordType =  map.get("wordType") != null && StringUtil.isNotBlank(map.get("wordType").toString())?Integer.parseInt(map.get("wordType").toString()):null;
        Integer wordSubType = map.get("wordSubType") != null && StringUtil.isNotBlank(map.get("wordSubType").toString())?Integer.parseInt(map.get("wordSubType").toString()):null;
        // wordType子类型转换
        WordTypeEnum  wordTypeEnum = null;
        if(wordType != null) {
            wordTypeEnum= WordTypeEnum.valueOfByWordTypeAndWordSubType(wordType,wordSubType);
            if(wordTypeEnum!=null){
                wordType = wordTypeEnum.getMappingWordType();
            }
        }

        String pin = map.get("pin") == null ? null : map.get("pin").toString();
        String dataSourceKey = String.format("%s-%s", map.get("channel").toString(), map.get("page").toString());
        logger.info("BaseDataFloorServiceImpl-->getFloor dataSourceKey:{}",dataSourceKey);
        String pageFloorConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.FLOOR_NAME_AND_WORD_CONFIG2, "");
        boolean useCacheSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.BASE_DATA_FLOOR_USE_CACHE, true);
        Map<String, JSONObject> pageFloorConfigMap = JSONObject.parseObject(pageFloorConfig, Map.class);
        if (!pageFloorConfigMap.containsKey(dataSourceKey)) {
            logger.info("BaseDataFloorServiceImpl-->getFloor pageConfig is null, pageName:{},channle:{}", pageName, channel);
            return null;
        }
        BaseDataFloorConfig baseDataFloorConfig = JSONObject.toJavaObject(pageFloorConfigMap.get(dataSourceKey), BaseDataFloorConfig.class);
        if (baseDataFloorConfig == null) {
            logger.info("BaseDataFloorServiceImpl-->getFloor baseDataFloorConfig is null, pageName:{},channle:{}", pageName, channel);
            return null;
        }
        logger.info("BaseDataFloorServiceImpl-->getFloor baseDataFloorConfig:{}", baseDataFloorConfig.toString());
        Map<String, String> floorMap = baseDataFloorConfig.getFloorElementService();
        List<MainSearchFloorDTO> mainSearchFloorDTOList;
        if (!useCacheSwitch) {
            mainSearchFloorDTOList = floorManageRpc.getFloorsByWord(pin, wordType);
        } else {
            mainSearchFloorDTOList = getFloorsByType(baseDataFloorConfig, pin, wordType);
        }
//        List<MainSearchFloorDTO> mainSearchFloorDTOList = getFloorsByType(baseDataFloorConfig, pageName, wordTpye);
        List<BaseDataFloor> baseDataFloorList = new ArrayList<>();
        //rpc层返回数据集合为空时，直接返回
        if (CollectionUtils.isEmpty(mainSearchFloorDTOList)) {
            logger.info("BaseDataFloorServiceImpl-->getFloor mainSearchFloorDTOList isEmpty, pageName:{},channle:{}", pageName, channel);
            return baseDataFloorList;
        }
        for (MainSearchFloorDTO mainSearchFloorDTO : mainSearchFloorDTOList) {
            BaseDataFloor baseDataFloor = new BaseDataFloor();
            BeanUtil.copyProperties(mainSearchFloorDTO, baseDataFloor);
            //若当前楼层ID在配置key中不存在，则跳过
            if (!floorMap.containsKey(mainSearchFloorDTO.getFloorId().toString())) {
                continue;
            }
            baseDataFloor.setFloorName(floorMap.get(mainSearchFloorDTO.getFloorId().toString()));
            baseDataFloorList.add(baseDataFloor);
        }
        logger.info("BaseDataFloorServiceImpl-->getFloor baseDataFloorList:{}", JsonUtil.toJSONString(baseDataFloorList));
        /*
        * 非医及医生楼层的逻辑处理 开始
        * 如果是非医页面 那么要根据主数据的配置来决定返回医生楼层还是非医楼层
        * 如果没有配置 或查询错误 默认返回医生楼层
        */

        boolean flag = grayscaleService.simpleGrayscale(GrayscaleConstants.NON_DOCTOR_DOCTOR_FLOOR_HANDLE_SWITCH,pin,true);
        // 如果是百科类 且不是疾病子类 那么需要处理非医楼层
        if(flag && wordTypeEnum != null && wordTypeEnum.getWordType()==1 && wordTypeEnum.getWordSubType() != null &&  wordTypeEnum.getWordSubType().intValue()!=1) {
            logger.info("开始执行 非医及医生楼层处理");
            DiseaseSymptomKeywordDTO diseaseSymptomInfoByKeyword = null;
            try {
                diseaseSymptomInfoByKeyword = floorElementRpc.getDiseaseSymptomInfoByKeyword(word);
            }catch(Exception e){
                // 如果rpc出现问题 默认显示医生楼层
                logger.error("BaseDataFloorServiceImpl-->getFloor getDiseaseSymptomInfoByKeyword",e);
            }
            if(diseaseSymptomInfoByKeyword == null || diseaseSymptomInfoByKeyword.getIsDoctor() == null) {
                diseaseSymptomInfoByKeyword = new DiseaseSymptomKeywordDTO();
                diseaseSymptomInfoByKeyword.setIsDoctor(DuccConstant.IS_DOCTOR_DOCTOR);
            }
            boolean isDoctor = DuccConstant.IS_DOCTOR_DOCTOR.equals(diseaseSymptomInfoByKeyword.getIsDoctor());
            baseDataFloorList = baseDataFloorList.stream().filter(item->{
                if(isDoctor&&DuccConstant.FLOOR_NAME_NON_DOCTOR_DIAG.equals(item.getFloorName())) {
                    // 如果是医生  不返回非医楼层
                    return false;
                } else if(!isDoctor && DuccConstant.FLOOR_NAME_QUICKDIAG_VERSIONNEW.equals(item.getFloorName())) {
                    // 如果不是医生 不返回医生楼层
                    return false;
                }
                return true;
            }).collect(Collectors.toList());

        }

        /* 非医及医生楼层的逻辑处理 结束*/

        return baseDataFloorList;
    }


    private List<MainSearchFloorDTO> getFloorsByType(BaseDataFloorConfig baseDataFloorConfig, String pageName, Integer wordTpye) {
        try {
            //版本号
            String version = "_version_" + baseDataFloorConfig.getVersion();
            logger.info("BaseDataFloorServiceImpl-->getFloorsByType,wordTpye={}", wordTpye);
            List<MainSearchFloorDTO> mainSearchFloorDTOList = getFloorsByCache(baseDataFloorConfig, version);
            logger.info("BaseDataFloorServiceImpl-->getFloorsByType,end,picturesByPitIdCache={}", JsonUtil.toJSONStringWithDateFormat(mainSearchFloorDTOList));
            if(CollectionUtil.isNotEmpty(mainSearchFloorDTOList)) {
                return mainSearchFloorDTOList;
            }

            if(!FloorCacheJob.VERSSION_1.equals(version)) {
                //如果其他版本获取不到数据时就默认获取最新版本数据，因为该版本号控制很多坑位，有一部分坑位从未修改过时只有一个版本
                List<MainSearchFloorDTO> picturesByPitIdCacheVersion1 = getFloorsByCache(baseDataFloorConfig, FloorCacheJob.VERSSION_1);
                if (CollectionUtil.isNotEmpty(picturesByPitIdCacheVersion1)) {
                    return picturesByPitIdCacheVersion1;
                }
            }
            //需要把RPC放在homePageCache.get之外执行，因为当输入其他版本号时，就会拉去到RPC数据直接覆盖其他版本号数据，影响历史版本含义
            List<MainSearchFloorDTO> rpcResult = floorManageRpc.getFloorsByWord(pageName, wordTpye);
            logger.info("BaseDataFloorServiceImpl-->getFloorsByType,end,rpcResult={}", JsonUtil.toJSONStringWithDateFormat(rpcResult));
            if(CollectionUtil.isNotEmpty(rpcResult)){
                jimRedisService.set(baseDataFloorConfig.getCacheKey() + "_version_1", JsonUtil.toJSONString(rpcResult));
            }
            return rpcResult;
        } catch (Throwable e) {
            logger.error("BaseDataFloorServiceImpl-->getFloorsByType,Throwable", e);
        }
        return null;
    }

    private List<MainSearchFloorDTO> getFloorsByCache(BaseDataFloorConfig baseDataFloorConfig, final String version) {
        try {
            logger.info("BaseDataFloorServiceImpl-->getFloorsByCache,wordTpye={}", baseDataFloorConfig.getWordType());
            Object object = null;
            try {
                //注意homePageCache 最大缓存数量，防止超出
                object = FloorCacheJob.pageFloorCache.get(baseDataFloorConfig.getCacheKey() + version, new Callable<Object>() {
                    @Override
                    public Object call() {
                        try {
                            logger.info("BaseDataFloorServiceImpl-->getFloorsByCache,start");
                            String redisResult = jimRedisService.get(baseDataFloorConfig.getCacheKey() + version);
                            logger.info("BaseDataFloorServiceImpl-->getFloorsByCache,end,redisResult={}", JsonUtil.toJSONStringWithDateFormat(redisResult));
                            //因为job处放缓存中为String类型，索引这里和job处保持一致
                            if(StringUtil.isNotBlank(redisResult)){
                                return redisResult;
                            }
                        } catch (Throwable e) {
                            logger.error("BaseDataFloorServiceImpl-->getFloorsByCache unknown error!!", e);
                        }
                        return null;
                    }
                });
            } catch (Exception e) {
                logger.info("BaseDataFloorServiceImpl-->getFloorsByCache,本地缓存和redis缓存都未获取到数据", e);
            }
            logger.info("BaseDataFloorServiceImpl-->getFloorsByCache,end,object={}", JsonUtil.toJSONStringWithDateFormat(object));
            if(null != object) {
                return JsonUtil.parseArray(object.toString(), MainSearchFloorDTO.class);
            }
        } catch (Throwable e) {
            logger.error("BaseDataFloorServiceImpl-->getFloorsByCache,Throwable", e);
        }
        return null;
    }

}
