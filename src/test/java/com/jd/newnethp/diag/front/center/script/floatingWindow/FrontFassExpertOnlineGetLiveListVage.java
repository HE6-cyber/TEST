package com.jd.newnethp.diag.front.center.script.floatingWindow;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.jd.live.soa.export.LiveSoaExportService;
import com.jd.material.jsf.data.advert.AdvertInfoResult;
import com.jd.material.jsf.data.advert.AdvertParam;
import com.jd.material.jsf.data.common.SysParam;
import com.jd.material.jsf.service.AdvertInfoService;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jd.newnethp.vega.actuator.jsf.JsfActuator;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import com.jd.pop.nethp.base.export.service.DoctorInfoForSearchExportService;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 获取直播列表
 * https://cf.jd.com/pages/viewpage.action?pageId=387650213
 * @Author liliting1
 * @Date 2023/9/5
 * @Description:
 * @Version 1.0
 */
public class FrontFassExpertOnlineGetLiveListVage extends SingletonScript {
        private Logger logger = LoggerFactory.getLogger(getClass());

        // 直播列表在广告组配置个广告组id
        // 生产
        private static String LIVE_ADVERT_GROUP_ID_PRO = "06931103";
        // 预发
        private static String LIVE_ADVERT_GROUP_ID_YFB = "01270534";
        // 更多直播文案
        private static String MORE = "更多直播";
        // 更多直播的跳转地址
        private static String MORE_URL = "https://pro.m.jd.com/mall/active/UUZJotzM6dMU4X55GxUbfm8zjgC/index.html?showhead=no";
        // 直播跳转地址
        private static String LIVE_JUMP_URL_TEMPLATE = "https://lives.jd.com/#/直播id?origin=3&appid=jdzb&id=直播id";
        private static SimpleDateFormat sdf = new SimpleDateFormat("M月d日HH:mm");
        @Resource
        private DoctorInfoForSearchExportService doctorInfoForSearchExportService;

        @Resource
        private LiveSoaExportService liveSoaExportService;

        @Resource
        private AdvertInfoService advertInfoService;

        @Resource
        private HospitalBaseInfoService hospitalBaseInfoService;
        @Autowired
        private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;
        @Value('${spring.profiles.active}')
        private String env;


    @Override
        public Object run(Binding binding) {
            try {
                try {
                    Object request = binding.getVariable("request");
                    if (Objects.nonNull(request)) {
                        JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(request));
                        String agent = jsonObject.getString("agent");
                        if (StringUtil.isNotBlank(agent) && agent.contains("MicroMessenger")) {
                            // 包含MicroMessenger，说明是微信小程序过来的请求，不展示直播列表，直接返回空集合，前端兜底掉楼
                            return Collections.emptyList();
                        }
                    }
                    logger.info("BNHFExpertOnlineGetLiveList_script->run|binding:{}", JsonUtil.toJSONString(binding));
                } catch (Throwable e) {
                    logger.error("BNHFExpertOnlineGetLiveList_script->run|打印binding异常");
                }
                logger.info("BNHFExpertOnlineGetLiveList_script->run|body:{}", binding.getVariable("body"));
                logger.info("BNHFExpertOnlineGetLiveList_script->run|pin:{}", binding.getVariable("pin"));
                JsfActuator actuator = (JsfActuator) binding.getVariable("vega-actuator-jsf");
                // 获取直播列表的直播id和对应的医生id
                LinkedHashMap<String, String> liveIdDoctorIdMap = getLiveIdDoctorIdMap(actuator);
                logger.info("BNHFExpertOnlineGetLiveList_script->run|liveIdDoctorIdMap:{}", JsonUtil.toJSONString(liveIdDoctorIdMap));
                List<String> liveIdList = new ArrayList<>();
                List<String> doctorIdList = new ArrayList<>();
                Iterator<Map.Entry<String, String>> iterator = liveIdDoctorIdMap.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry<String, String> next = iterator.next();
                    liveIdList.add(next.getKey());
                    doctorIdList.add(next.getValue());
                }
                if (liveIdDoctorIdMap.size() == 0) {
                    // 如果没拿到直播id，就直接返回空集合
                    return Collections.emptyList();
                }
                logger.info("BNHFExpertOnlineGetLiveList_script->run|liveIdList:{}", JsonUtil.toJSONString(liveIdList));
                logger.info("BNHFExpertOnlineGetLiveList_script->run|doctorIdList:{}", JsonUtil.toJSONString(doctorIdList));
                // 获取直播信息
                List<JSONObject> liveList = getLiveList(liveIdList, actuator);
                logger.info("BNHFExpertOnlineGetLiveList_script->run|liveList:{}", JsonUtil.toJSONString(liveList));
                // 获取医生信息
                List<JSONObject> doctorInfoList = getDoctorInfo(doctorIdList, actuator);
                logger.info("BNHFExpertOnlineGetLiveList_script->run|doctorInfo:{}", JsonUtil.toJSONString(doctorInfoList));
                // 构造出参
                Map map = buildRes(liveList, doctorInfoList, liveIdDoctorIdMap);
                logger.info("BNHFExpertOnlineGetLiveList_script->run|map:{}", JsonUtil.toJSONString(map));
                return map;
            } catch (Exception e) {
                logger.error("BNHFExpertOnlineGetLiveList_script->run|业务异常|:{}", e);
            }
            return Collections.emptyList();
        }

        /**
         * 获取直播id和对应的医生id，返回结果采用TreeMap，顺序就是广告组配置的顺序不能乱
         * @param actuator
         * @return
         */
        private LinkedHashMap<String, String> getLiveIdDoctorIdMap(JsfActuator actuator) {
            LinkedHashMap<String, String> liveIdAndDoctorIdMap = new LinkedHashMap<>();

            // 先查缓存
            JimRedisService jimRedisService = SpringContextHolder.getBean(JimRedisService.class);

            String liveAdvertGroupId = LIVE_ADVERT_GROUP_ID_PRO;
            // 默认用生产的缓存
            String cacheKey = new StringBuilder().append("BNHFExpertOnlineGetLiveList_script:advertGroupId:").append(LIVE_ADVERT_GROUP_ID_PRO).toString();
            if(!FrontConstant.PRODUCTION_ENV.equals(env)) {
                liveAdvertGroupId = LIVE_ADVERT_GROUP_ID_YFB;
                // 非生产换成预发的
                cacheKey = new StringBuilder().append("BNHFExpertOnlineGetLiveList_script:advertGroupId:").append(LIVE_ADVERT_GROUP_ID_YFB).toString();
            }
            String cacheValue = jimRedisService.get(cacheKey);
            if (StringUtil.isNotBlank(cacheValue)) {
                return JsonUtil.parseObject(cacheValue, new TypeReference<LinkedHashMap<String, String>>(){});
            }

            try {
                StringBuilder errBuilder = new StringBuilder();
                // 构造参数
                String[] paramTypeArr = new String[]{"com.jd.material.jsf.data.common.SysParam", "com.jd.material.jsf.data.advert.AdvertParam"};
                Object[] paramArr = new Object[2];
                SysParam sysParam = new SysParam();
                sysParam.setSourceCode("ace1163269");
                sysParam.setMcChannel(16);
                AdvertParam advertParam = new AdvertParam();
                advertParam.setIds(Lists.newArrayList(liveAdvertGroupId));
                advertParam.setPageId("1163269");
                logger.info("BNHFExpertOnlineGetLiveList_script->getLiveIdDoctorIdMap|sysParam={},advertParam={}",JsonUtil.toJSONString(sysParam),JsonUtil.toJSONString(advertParam));
                // jsf返回调用
                AdvertInfoResult jsfRes = advertInfoService.queryMaterialAdverts(sysParam,advertParam);
                logger.info("BNHFExpertOnlineGetLiveList_script->getLiveIdList|jsfRes={}", JsonUtil.toJSONString(jsfRes));
                if (Objects.nonNull(jsfRes) && Objects.equals(jsfRes.getSubCode(), "0")) {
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
                                        liveIdAndDoctorIdMap.put(liveId, doctorId);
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
                    errBuilder = new StringBuilder().append("环境：").append(env).append("广告组：").append(liveAdvertGroupId).append("，下存在未配置广告或广告下直播id或医生id的情况，").append(errBuilder);
                    Profiler.businessAlarm("BNHFExpertOnlineGetLiveList_script_ump_customized_error", errBuilder.toString());
                }
                if (liveIdAndDoctorIdMap.size() > 0) {
                    // 放入缓存
                    jimRedisService.setEx(cacheKey, JsonUtil.toJSONString(liveIdAndDoctorIdMap), 5, TimeUnit.MINUTES);
                }
            } catch (Exception e) {
                logger.error("BNHFExpertOnlineGetLiveList_script->getLiveIdDoctorIdMap|业务异常|从广告组获取直播信息失败|liveAdvertGroupId:{}", liveAdvertGroupId, e);
                throw new BusinessException(BusinessErrorCode.JSF_CALL_ERROR);
            }

            return liveIdAndDoctorIdMap;
        }

        /**
         * 获取直播信息
         * @param liveIdList
         * @param actuator
         * @return
         */
        private List<JSONObject> getLiveList(List<String> liveIdList, JsfActuator actuator) {
            if (CollectionUtil.isEmpty(liveIdList)) {
                return Collections.emptyList();
            }
            List<JSONObject> list = new ArrayList<>();

            String[] paramTypeArr = new String[] {"java.util.List"};
            Object[] paramArr = new Object[1];
            paramArr[0] = liveIdList;
            Map<String, Object> jsfRes = liveSoaExportService.simpleDetailV930(liveIdList);
            logger.info("BNHFExpertOnlineGetLiveList_script->getLiveIdDoctorIdMap|jsfRes={}", JsonUtil.toJSONString(jsfRes));
            if (Objects.nonNull(jsfRes) && Objects.equals("0", jsfRes.get("code")) && Objects.nonNull(jsfRes.get("data"))) {
                JSONObject res = JsonUtil.parseObject(JsonUtil.toJSONString(jsfRes));
                JSONArray data = res.getJSONArray("data");
                for (int i = 0; i < data.size(); i++) {
                    list.add(data.getJSONObject(i));
                }
            }
            return list;
        }

        /**
         * 获取医生信息
         * @param doctorIdList
         * @param actuator
         * @return
         */
        private List<JSONObject> getDoctorInfo(List<String> doctorIdList, JsfActuator actuator) {
            if (CollectionUtil.isEmpty(doctorIdList)) {
                return Collections.emptyList();
            }
            List<JSONObject> list = new ArrayList<>();

            String[] paramTypeArr = new String[] {"java.lang.Long"};

            try {
                for (String doctorIdStr : doctorIdList) {
                    logger.info("BNHFExpertOnlineGetLiveList_script->getDoctorInfo|1|doctorIdStr:{}", doctorIdStr);
                    String cacheKey = new StringBuilder().append("BNHFExpertOnlineGetLiveList_script2:").append(doctorIdStr).toString();
                    // 先查缓存
                    JimRedisService jimRedisService = SpringContextHolder.getBean(JimRedisService.class);
                    logger.info("BNHFExpertOnlineGetLiveList_script->getDoctorInfo|2|cacheKey:{}", cacheKey);
                    String doctorInfoStr = jimRedisService.get(cacheKey);
                    logger.info("BNHFExpertOnlineGetLiveList_script->getDoctorInfo|3|cacheKey:{}, doctorInfoStr:{}", cacheKey, doctorInfoStr);
                    // 缓存没有查rpc并且缓存
                    if (StringUtil.isBlank(doctorInfoStr)) {
                        logger.info("BNHFExpertOnlineGetLiveList_script->getDoctorInfo|paramTypeArr:{}", JsonUtil.toJSONString(paramTypeArr));
                        JsfResult<DoctorBaseDTO> jsfRes = doctorInfoForSearchExportService.queryDoctorInfo(Long.valueOf(doctorIdStr));
                        logger.info("BNHFExpertOnlineGetLiveList_script->doctorInfoList|jsfRes={}", JsonUtil.toJSONString(jsfRes));
                        if (Objects.nonNull(jsfRes) && Objects.equals(BusinessErrorCode.SUCCESS.getCode(), jsfRes.getCode()) && Objects.nonNull(jsfRes.getData())) {
                            doctorInfoStr = JsonUtil.toJSONString(jsfRes.getData());
                            // 缓存数据
                            jimRedisService.setEx(cacheKey, JsonUtil.toJSONString(jsfRes.getData()), 10, TimeUnit.SECONDS);
                        }
                    }
                    if (StringUtil.isNotBlank(doctorInfoStr)) {
                        list.add(JsonUtil.parseObject(doctorInfoStr));
                    }
                }
                try {
                    // 查询医院简称
                    if (CollectionUtil.isNotEmpty(list)) {
                        Set<Long> hospitalIdSet = list.stream().map(e -> e.getLong("hospitalId")).filter(Objects::nonNull).collect(Collectors.toSet());
                        Map<Long, String> hospitalDescOneMap = hospitalInfoSearchExportClientRpc.queryHospitalDescOne(hospitalIdSet);
                        if (MapUtils.isNotEmpty(hospitalDescOneMap)) {
                            for (JSONObject jsonObject : list) {
                                jsonObject.put("hospitalDescOne", hospitalDescOneMap.get(jsonObject.getLong("hospitalId")));
                            }
                        }
                    }
                } catch (Exception e) {
                    // 这个rpc其他分支上还没有，会报错，这里先catch一下
                }
            } catch (Exception e) {
                logger.error("BNHFExpertOnlineGetLiveList_script->getDoctorInfo|业务异常|doctorIdList{}, {}", JsonUtil.toJSONString(doctorIdList), e);
            }
            return list;

        }

        /**
         * 构造出参
         * @param liveList
         * @param doctorList
         * @param getLiveIdDoctorIdMap
         * @return
         */
        private Map buildRes(List<JSONObject> liveList, List<JSONObject> doctorList, LinkedHashMap<String, String> getLiveIdDoctorIdMap) {
            Map resultMap = new HashMap();
            resultMap.put("more", MORE);
            resultMap.put("moreUrl", MORE_URL);

            List<Map> list = new ArrayList<>();
            resultMap.put("liveList", list);

            StringBuilder errBuilder = new StringBuilder();

            Map<String, JSONObject> liveIdMap = liveList.stream().collect(Collectors.toMap(e -> {
                return String.valueOf(e.get("id"));
            }, e -> e, (k1, k2) -> k1));
            Map<String, JSONObject> doctorIdMap = doctorList.stream().collect(Collectors.toMap(e -> {
                return String.valueOf(e.get("docId"));
            }, e -> e, (k1, k2) -> k1));
            logger.info("BNHFExpertOnlineGetLiveList_script->buildRes|doctorIdMap:{}", JsonUtil.toJSONString(doctorIdMap));
            Iterator<Map.Entry<String, String>> iterator = getLiveIdDoctorIdMap.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<String, String> next = iterator.next();
                String liveId = next.getKey();
                String doctorId = next.getValue();
                JSONObject liveInfo = liveIdMap.get(liveId);
                JSONObject doctorInfo = doctorIdMap.get(doctorId);
                logger.info("BNHFExpertOnlineGetLiveList_script->buildRes|liveInfo:{}", JsonUtil.toJSONString(liveInfo));
                logger.info("BNHFExpertOnlineGetLiveList_script->buildRes|doctorInfo:{}", JsonUtil.toJSONString(doctorInfo));

                // 直播和医生都非空才继续，保证给前端的数据是完整的
                if (Objects.nonNull(liveInfo) && Objects.nonNull(doctorInfo)) {
                    Map resItem = new HashMap();
                    // 直播id
                    resItem.put("liveId", Integer.valueOf(liveId));
                    // 直播标题
                    resItem.put("liveTitle", liveInfo.getString("title"));
                    Long publishTime = liveInfo.getLong("publishTime");
                    // 直播时间
                    if (Objects.nonNull(publishTime)) {
                        resItem.put("publishTime", sdf.format(publishTime));
                    }
                    // 直播状态值
                    resItem.put("liveStatus", liveInfo.getInteger("status"));
                    // 直播状态文案
                    resItem.put("liveStatusStr", getLiveStatusStr(liveInfo.get("status")));
                    // 直播封面
                    resItem.put("indexImage", liveInfo.getString("indexImage"));
                    // 直播条状地址
                    resItem.put("jumpUrl", LIVE_JUMP_URL_TEMPLATE.replace("直播id", liveId));

                    // 医生id
                    resItem.put("doctorId", Long.valueOf(doctorId));
                    // 医生头像
                    resItem.put("imageUrl", doctorInfo.getString("docHeadPic"));
                    // 医生姓名
                    resItem.put("name", doctorInfo.getString("docName"));
                    // 医生所在医院名称
                    resItem.put("hospitalName", doctorInfo.getString("hospitalName"));
                    resItem.put("hospitalDescOne", doctorInfo.getString("hospitalDescOne"));
                    hospitalBaseInfoService.replaceHospital(Arrays.asList(resItem),Arrays.asList("hospitalName", "hospitalDescOne"),String.valueOf(doctorInfo.get("hospitalId")),Map.class);
                    // 医生职称值
                    resItem.put("dotocrTitle", doctorInfo.getInteger("docTitle"));
                    // 医生职称文案
                    resItem.put("doctorTitleName", doctorInfo.getString("docTitleName"));

                    list.add(resItem);
                } else {
                    if (Objects.nonNull(liveInfo)) {
                        errBuilder.append("liveId:").append(liveId).append("未查询到直播信息，");
                    }
                    if (Objects.nonNull(doctorInfo)) {
                        errBuilder.append("doctorId:").append(doctorId).append("未查询到医生信息，");
                    }
                }
            }
            if (errBuilder.length() > 0) {
                logger.info("BNHFExpertOnlineGetLiveList_script->buildRes|errBuilder:{}", errBuilder.toString());
                Profiler.businessAlarm("BNHFExpertOnlineGetLiveList_script_ump_customized_error", errBuilder.toString());
            }
            return resultMap;
        }

        /**
         * 获取直播状态
         * @param liveStatus
         * @return
         */
        private String getLiveStatusStr(Object liveStatus) {
            if (Objects.isNull(liveStatus)) {
                return "未知状态";
            }
            Integer ls = (Integer) liveStatus;
            switch (ls) {
                case 0:
                    return "预告";
                case 1:
                    return "直播中";
                case 3:
                    return "回放";
                default:
                    return "未知状态";
            }
        }

}
