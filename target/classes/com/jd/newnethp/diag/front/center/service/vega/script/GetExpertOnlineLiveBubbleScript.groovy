package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONArray
import com.alibaba.fastjson.JSONObject
import com.alibaba.fastjson.TypeReference
import com.google.common.collect.Lists
import com.google.common.primitives.Booleans
import com.jd.material.jsf.data.advert.AdvertGroupResult
import com.jd.material.jsf.data.advert.AdvertResult
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.spring.service.JimRedisService
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.service.rpc.Advert.AdvertInfoServiceRpc
import com.jd.newnethp.vega.core.annotation.JsfActuator
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import org.apache.commons.lang3.BooleanUtils
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

import java.util.concurrent.TimeUnit

/**
 * 获取专家在线直播气泡信息
 * @author zhangyafeng1
 * @date 2023-09-20 20:35
 */
class GetExpertOnlineLiveBubbleScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(GetExpertOnlineLiveBubbleScript.class);
    // 直播列表在广告组配置个广告组id
    private static String LIVE_ADVERT_GROUP_ID = "06931103";

    @JsfActuator(export = "com.jd.live.soa.export.LiveSoaExportService", alias = 'live-soa-export-production')
    private JsfActuatorProxy jsfDiseaseService;

    @Autowired
    private AdvertInfoServiceRpc advertInfoServiceRpc;
    @Autowired
    private JimRedisService jimRedisService;

    @Override
    Object run(Binding binding) {
        logger.info("GetExpertOnlineLiveBubbleScript->run,start");
        Map<String, Object> resultMap = new HashMap<>();
        // 获取直播列表的直播id和对应的医生id
        List<String> liveIdList = getLiveIdList();
        logger.info("GetExpertOnlineLiveBubbleScript->run,liveIdList:{}", JsonUtil.toJSONString(liveIdList));
        if (liveIdList.size() == 0) {
            // 如果没拿到直播id，不可能有进行中的指标，就直接返回false
            return false;
        }
        Boolean checked = false;
//        Boolean checked = checkCurrentLive(liveIdList);
        if (BooleanUtils.toBoolean(checked)) {
            // 有直播，返回气泡
            resultMap.put("styleType", "1");
            resultMap.put("bubble", "三甲专家团");
            resultMap.put("iconUrl", "https://jkimg10.360buyimg.com/imagetools/jfs/t1/199836/9/31735/6322/642410f4F0b374b3e/893ad0388a032463.gif");
        }
        return resultMap;
    }

    /**
     * 获取直播id和对应的医生id，返回结果采用TreeMap，顺序就是广告组配置的顺序不能乱
     * @param actuator
     * @return
     */
    private List<String> getLiveIdList() {
        List<String> liveIdList = new ArrayList<>();
        // 先查缓存
        String cacheKey = new StringBuilder().append("GetExpertOnlineLiveBubbleScript:advertGroupId:").append(LIVE_ADVERT_GROUP_ID).toString();
        String cacheValue = jimRedisService.get(cacheKey);
        if (StringUtil.isNotBlank(cacheValue)) {
            liveIdList = JsonUtil.parseObject(cacheValue, new TypeReference<List<String>>() {});
            logger.info("GetExpertOnlineLiveBubbleScript->getLiveIdList,liveIdList={}", JsonUtil.toJSONString(liveIdList));
            return liveIdList;
        }
        try {
            StringBuilder errBuilder = new StringBuilder();
            // jsf返回调用
            AdvertGroupResult advertGroupResult =  advertInfoServiceRpc.queryMaterialAdvertById(LIVE_ADVERT_GROUP_ID);
            List<AdvertResult> advertResultList = new ArrayList<>();
            if(null != advertGroupResult && CollectionUtil.isNotEmpty(advertGroupResult.getList())){
                advertResultList = advertGroupResult.getList();
            }
            if (CollectionUtil.isNotEmpty(advertResultList)) {
                for (AdvertResult advertResult : advertResultList) {
                    List<String> commentList = advertResult.getComment();
                    if (CollectionUtil.isNotEmpty(commentList)) {
                        // 一个直播只允许配置一个医生，备注有两条，commentList格式是["liveId#12289564","doctorId#266611111252"]，但是顺便不知道是否保证，最好判断一下
                        String liveId = null;
                        String doctorId = null;
                        for (Object common : commentList) {
                            if (Objects.nonNull(common)) {
                                String commonStr = (String) common;
                                String[] split = commonStr.split("#");
                                if (Objects.equals("liveId", split[0])) {
                                    liveId = split[1];
                                } else if (Objects.equals("doctorId", split[0])) {
                                    doctorId = split[1];
                                }
                            }
                        }
                        // 直播id和医生id都存在才继续向后处理，保证给前端的数据是完整的
                        if (StringUtil.isNotBlank(liveId) && StringUtil.isNotBlank(doctorId)) {
                            liveIdList.add(liveId);
                        } else {
                            // 临时记录一下，一会报警
                            errBuilder.append("广告id:").append(advertResult.getAdvertId()).append("，");
                        }
                    }
                }
            }  else {
                errBuilder.append("广告组下未配置广告");
            }

            if (errBuilder.length() > 0) {
                errBuilder = new StringBuilder().append("广告组：").append(LIVE_ADVERT_GROUP_ID).append("，下存在未配置广告或广告下直播id或医生id的情况，").append(errBuilder);
                Profiler.businessAlarm("GetExpertOnlineLiveBubbleScript", errBuilder.toString());
            }
            if (CollectionUtil.isNotEmpty(liveIdList)) {
                // 放入缓存
                jimRedisService.setEx(cacheKey, JsonUtil.toJSONString(liveIdList), 1, TimeUnit.MINUTES);
            }
        } catch (Exception e) {
            logger.error("GetExpertOnlineLiveBubbleScript->getLiveIdList|业务异常|从广告组获取直播信息失败|liveAdvertGroupId:{}", LIVE_ADVERT_GROUP_ID, e);
            throw new BusinessException(BusinessErrorCode.JSF_CALL_ERROR);
        }
        return liveIdList;
    }

    /**
     * 检查是否有进行中的直播
     * @param liveIdList
     * @param actuator
     * @return
     */
    private Boolean checkCurrentLive(List<String> liveIdList) {
        if (CollectionUtil.isEmpty(liveIdList)) {
            return false;
        }
        String[] paramTypeArr = new String[] {"java.util.List"};
        Object[] paramArr = new Object[1];
        paramArr[0] = liveIdList;

        //泛化调用
        Object jsfResultObj = jsfDiseaseService.generalizationInvoke("simpleDetailV930", paramTypeArr, paramArr);
        logger.info("GetExpertOnlineLiveBubbleScript->checkCurrentLive,jsfResultObj={}", JsonUtil.toJSONString(jsfResultObj));
        if (Objects.isNull(jsfResultObj)) {
            return null;
        }
        JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(jsfResultObj));
        if (Objects.equals("0", jsonObject.get("code")) && Objects.nonNull(jsonObject.get("data"))) {
            JSONArray liveInfoList = jsonObject.getJSONArray("data");
            for (int i = 0; i < liveInfoList.size(); i++) {
                JSONObject liveInfo = liveInfoList.getJSONObject(i);
                if(Objects.equals(1, liveInfo.getInteger("status"))){
                    return true;
                }
            }
        }
        return false;
    }
}
