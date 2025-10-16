package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.vega.actuator.jsf.InvokeMeta;
import com.jd.newnethp.vega.actuator.jsf.JsfActuator;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import groovy.lang.Script;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 检查专家在线的直播中，当前是否有进行中的直播
 *
 * @author zhangyafeng1
 * @date 2023-03-23 10:49
 */
public class PageSupportOnlineCheckCurrentLiveInit extends Script {
    private Logger logger = LoggerFactory.getLogger(getClass());

    // 直播列表在广告组配置个广告组id
    private static String LIVE_ADVERT_GROUP_ID = "01270534";
    // 直播中角标图片
    private static String IMAGE_URL = "https://jkimg10.360buyimg.com/imagetools/jfs/t1/151427/11/24661/2601/62a8c111Eacb73706/ccbd242fcca05979.png";
    static InvokeMeta advertInfoService = new InvokeMeta();
    static InvokeMeta liveSoaExportService = new InvokeMeta();
    static {

        advertInfoService.setAlias("material_yf");
        advertInfoService.setInterfaceId("com.jd.material.jsf.service.AdvertInfoService");
        advertInfoService.setTimeout(5000);

        liveSoaExportService.setAlias("live-soa-export-production");
        liveSoaExportService.setInterfaceId("com.jd.live.soa.export.LiveSoaExportService");
        liveSoaExportService.setTimeout(500);
    }


    @Override
    public Object run() {
        Binding binding = this.getBinding();
        logger.info("BNHFExpertOnlineCheckCurrentLive_script->run|body:{}", binding.getVariable("param"));
        JsfActuator actuator = (JsfActuator) binding.getVariable("vega-actuator-jsf");
        // 获取直播列表的直播id和对应的医生id
        List<String> liveIdList = getLiveIdList(actuator);
        if (liveIdList.size() == 0) {
            // 如果没拿到直播id，不可能有进行中的指标，就直接返回false
            return false;
        }
        Boolean checked = checkCurrentLive(liveIdList, actuator);
        Map map = new HashMap();
        map.put("checkCurrentLive", checked);
        return map;
    }

    /**
     * 获取直播id和对应的医生id，返回结果采用TreeMap，顺序就是广告组配置的顺序不能乱
     * @param actuator
     * @return
     */
    private List<String> getLiveIdList(JsfActuator actuator) {
        List<String> liveIdList = new ArrayList<>();
        // 先查缓存
        JimRedisService jimRedisService = SpringContextHolder.getBean(JimRedisService.class);
        String cacheKey = new StringBuilder().append("BNHFExpertOnlineCheckCurrentLive_script:advertGroupId:").append(LIVE_ADVERT_GROUP_ID).toString();
        String cacheValue = jimRedisService.get(cacheKey);
        if (StringUtil.isNotBlank(cacheValue)) {
            liveIdList = JsonUtil.parseObject(cacheValue, new TypeReference<List<String>>() {});
            logger.info("BNHFExpertOnlineCheckCurrentLive_script->getLiveIdList,liveIdList={}", JsonUtil.toJSONString(liveIdList));
            return liveIdList;
        }
        try {
            StringBuilder errBuilder = new StringBuilder();
            // 构造参数
            String[] paramTypeArr = new String[]{"com.jd.material.jsf.data.common.SysParam", "com.jd.material.jsf.data.advert.AdvertParam"};
            Object[] paramArr = new Object[2];
            Map<String, Object> sysParam = new HashMap<>();
            sysParam.put("sourceCode", "ace1021590");
            sysParam.put("mcChannel", 16);
            Map<String, Object> advertParam = new HashMap<>();
            advertParam.put("ids", Lists.newArrayList(LIVE_ADVERT_GROUP_ID));
            advertParam.put("pageId","1021590");
            paramArr[0] = sysParam;
            paramArr[1] = advertParam;
            logger.info("BNHFExpertOnlineCheckCurrentLive_script->getLiveIdList,start");
            // jsf返回调用
            Map<String, Object> jsfRes = (Map<String, Object>) actuator.invoke(advertInfoService, "queryMaterialAdverts", paramTypeArr, paramArr);
            logger.info("BNHFExpertOnlineCheckCurrentLive_script->getLiveIdList|jsfRes={}", JsonUtil.toJSONString(jsfRes));
            if (Objects.nonNull(jsfRes) && Objects.equals(jsfRes.get("subCode"), "0")) {
                JSONObject jsfResJsonObj = JsonUtil.parseObject(JsonUtil.toJSONString(jsfRes));
                if (Objects.equals("0", jsfResJsonObj.getString("subCode")) && CollectionUtil.isNotEmpty(jsfResJsonObj.getJSONArray("advertGroupList"))) {
                    JSONArray advertGroupList = jsfResJsonObj.getJSONArray("advertGroupList");
                    // 接口是批量查询，入参只有一个广告组id，出参最多也只有1个，get(0)即可
                    JSONObject adverGroup = advertGroupList.getJSONObject(0);
                    JSONArray advertResultList = adverGroup.getJSONArray("list");
                    if (CollectionUtil.isNotEmpty(advertResultList)) {
                        for (int i = 0; i < advertResultList.size(); i++) {
                            // 一个广告(也就是一个直播)
                            JSONObject advertResult = advertResultList.getJSONObject(i);
                            // 获取广告下配置的额外信息(也就是直播对应的医生id)，一个直播只允许配置一个医生，所以直接取0即可
                            JSONArray commentList = advertResult.getJSONArray("comment");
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
                                    errBuilder.append("广告id:").append(advertResult.get("advertId")).append("，");
                                }
                            }

                        }
                    } else {
                        errBuilder.append("广告组下未配置广告");
                    }
                }
            }
            if (errBuilder.length() > 0) {
                errBuilder = new StringBuilder().append("广告组：").append(LIVE_ADVERT_GROUP_ID).append("，下存在未配置广告或广告下直播id或医生id的情况，").append(errBuilder);
                Profiler.businessAlarm("BNHFExpertOnlineCheckCurrentLive_script_ump_customized_error", errBuilder.toString());
            }
            if (CollectionUtils.isNotEmpty(liveIdList)) {
                // 放入缓存
                jimRedisService.setEx(cacheKey, JsonUtil.toJSONString(liveIdList), 5, TimeUnit.MINUTES);
            }
        } catch (Exception e) {
            logger.error("BNHFExpertOnlineCheckCurrentLive_script->getLiveIdDoctorIdMap|业务异常|从广告组获取直播信息失败|liveAdvertGroupId:{}", LIVE_ADVERT_GROUP_ID, e);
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
    private Boolean checkCurrentLive(List<String> liveIdList, JsfActuator actuator) {
        if (CollectionUtil.isEmpty(liveIdList)) {
            return false;
        }
        String[] paramTypeArr = new String[] {"java.util.List"};
        Object[] paramArr = new Object[1];
        paramArr[0] = liveIdList;
        Map<String, Object> jsfRes = (Map<String, Object>) actuator.invoke(liveSoaExportService, "simpleDetailV930", paramTypeArr, paramArr);
        logger.info("BNHFExpertOnlineCheckCurrentLive_script->checkCurrentLive|jsfRes={}", JsonUtil.toJSONString(jsfRes));
        if (Objects.nonNull(jsfRes) && Objects.equals("0", jsfRes.get("code")) && Objects.nonNull(jsfRes.get("data"))) {
            List<JSONObject> liveInfoList = JsonUtil.parseArray(JsonUtil.toJSONString(jsfRes.get("data")), JSONObject.class);
            for (JSONObject liveInfo : liveInfoList) {
                if(Objects.equals(1, liveInfo.getInteger("status"))){
                    return true;
                }
            }
        }
        return false;
    }
}