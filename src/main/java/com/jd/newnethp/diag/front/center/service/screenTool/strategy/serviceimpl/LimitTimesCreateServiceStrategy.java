package com.jd.newnethp.diag.front.center.service.screenTool.strategy.serviceimpl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateServiceStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.sessionimpl.BaseCreateSessionStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.util.CreateServiceUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author lijinzhao6
 * @description: 限次创建服务策略实现，目前心里机器人在使用
 * @date 2024/5/22 10:48
 */
@Slf4j
@Component("limitTimesCreateServiceStrategy")
public class LimitTimesCreateServiceStrategy implements RobotCreateServiceStrategy {

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private BaseCreateSessionStrategy baseCreateSessionStrategy;

    @Override
    public void createService(ScreenItemInfo screenItemInfo) {
        createServiceStrategy2(screenItemInfo);
    }

    @Autowired
    private VegaService vegaService;

    @Autowired
    private JimRedisService jimRedisService;


    /**
     * 心理机器人创建多轮服务
     * 创建服务策略2，适用与创建多轮服务的流程
     *
     * @param screenItemInfo
     */
    private void createServiceStrategy2(ScreenItemInfo screenItemInfo) {
        log.info("LimitTimesCreateServiceStrategy.createServiceStrategy2  start userPin={}",screenItemInfo.getPin());
        int duration = 0;
        // 不存在未结束记录时，立即新建记录
        // duration=持续时长，计算记录结束时间，interval=间隔，用于指定时段内存在未结束的记录时是否新建记录
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();
        Map<String, Object> objectMap = screenDetailsExt.get("getScreen_strategy2");
        Object durationObj = objectMap.get("duration");
        if (Objects.nonNull(durationObj)) {
            duration = (int) durationObj;
        }
        ScreenRecordPageParam param = new ScreenRecordPageParam();
        param.setUserPin(screenItemInfo.getPin());
        param.setPid(screenItemInfo.getPid());
        param.setScreenItemIds(Lists.newArrayList(screenItemInfo.getScreenItemId()));
        param.setIndex(1);
        param.setPageSize(1);
        param.setScreenStatus(1);

        Pagination<ScreenRecordDTO> pagination = screenToolExportRpc.pageListScreenRecord(param);
        if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
            int finalDuration = duration;
            Object intervalObj = objectMap.get("interval");
            if (Objects.nonNull(intervalObj)) {
                finalDuration = (int) intervalObj;
            }
            //兼容旧流程
            int finalDuration1 = finalDuration;
            ScreenRecordDTO dto = pagination.getData().stream().filter(v -> DateUtil.compareDate(DateUtil.addMinutes(v.getStartTime(), finalDuration1), new Date()) > 0).findFirst().orElse(null);
            if (dto != null) {
                screenItemInfo.setScreenRecordId(dto.getScreenRecordId());
                screenItemInfo.setSid(dto.getSid());
                screenItemInfo.setPid(dto.getPid());
                screenItemInfo.setStartTime(dto.getStartTime());
                screenItemInfo.setRecordExtInfo(dto.getExtInfo());
                final JSONObject jsonObject = JSON.parseObject(dto.getExtInfo());
                if (jsonObject.containsKey("role")) {
                    screenItemInfo.setRole((Integer) jsonObject.get("role"));
                }
                //使用进行中的检测记录
                log.info("ScreenToolServiceImpl.createScreenRecord 使用进行中的检测记录，screenRecordId={}", dto.getScreenRecordId());
                return;
            }
        }


        //先校验用户记录是否已经超过额定配置serviceTotalNum，如超过，则不进行创建，用户服务结束，反子创建
        int serviceTotalNum = 1;
        if (objectMap.containsKey("isMultiService") && (Boolean) objectMap.get("isMultiService")) {
            Map<String,Object> limitTimesParam =new HashMap<>();
            limitTimesParam.put("screenItemId",screenItemInfo.getScreenItemId());
            limitTimesParam.put("userPin",screenItemInfo.getPin());
            Object serviceTotalNumObj = objectMap.get("serviceTotalNum");
            if (Objects.nonNull(serviceTotalNumObj)) {
                serviceTotalNum = (Integer) serviceTotalNumObj;
            }
            try {
                Object object = vegaService.executeScript("ScreenPsychologyGetTotalLimitTimesVega", limitTimesParam);
                if (Objects.nonNull(object)){
                    serviceTotalNum = (int) object;
                }
            }catch (Throwable ex){
                log.error("limitTimesCreateServiceStrategy.ScreenPsychologyGetTotalLimitTimesVega ex",ex);
            }

        }

        //构建服务记录查询参数
        ScreenRecordPageParam param1 = new ScreenRecordPageParam();
        param1.setUserPin(screenItemInfo.getPin());
        param1.setPid(screenItemInfo.getPid());
        param1.setScreenItemIds(Lists.newArrayList(screenItemInfo.getScreenItemId()));
        param1.setIndex(1);
        param1.setPageSize(serviceTotalNum);

        Pagination<ScreenRecordDTO> pagination1 = screenToolExportRpc.pageListScreenRecord(param1);

        final int totalNum = judgeCanCreateService(pagination1);
        log.info("LimitTimesCreateServiceStrategy.createServiceStrategy2  start totalNum={}, serviceTotalNum={}",totalNum,serviceTotalNum);
        //如果查询服务大于配置数量，则不可创建
        if (totalNum >= serviceTotalNum) {
            log.warn("ScreenToolServiceImpl.createServiceStrategy2 | pin:{},创建服务数量已达上限：{}", screenItemInfo.getPin(), serviceTotalNum);

            // 使用 Collections.sort 方法进行排序
            pagination1.getData().sort((o1, o2) -> {
                return o2.getStartTime().compareTo(o1.getStartTime()); // 降序排序
            });

            // 获取排序后的最大 startTime
            ScreenRecordDTO dto = pagination1.getData().get(0);
            log.info("ScreenToolServiceImpl.createServiceStrategy2 | 使用最新的服务记录:{}", com.alibaba.fastjson.JSON.toJSONString(dto));
            //超过服务次数的逻辑,返回最新一条记录
            screenItemInfo.setScreenRecordId(dto.getScreenRecordId());
            screenItemInfo.setSid(dto.getSid());
            screenItemInfo.setPid(dto.getPid());
            screenItemInfo.setStartTime(dto.getStartTime());
            screenItemInfo.setRecordExtInfo(dto.getExtInfo());
            final JSONObject jsonObject = JSON.parseObject(dto.getExtInfo());
            if (jsonObject.containsKey("role")) {
                screenItemInfo.setRole((Integer) jsonObject.get("role"));
            }

            return;
        }

        Integer role = screenItemInfo.getRole();
        if (CollectionUtil.isNotEmpty(pagination1.getData())) {
            final ScreenRecordDTO dto = pagination1.getData().get(0);
            final JSONObject jsonObject = JSON.parseObject(dto.getExtInfo());
            if (jsonObject.containsKey("role")) {
                role = jsonObject.getInteger("role");
            }
        }

        //创建服务逻辑
        ScreenRecordParam createParam = new ScreenRecordParam();
        createParam.setScreenItemId(screenItemInfo.getScreenItemId());
        createParam.setUserPin(screenItemInfo.getPin());
        createParam.setPid(screenItemInfo.getPid());
        JSONObject sidMap = baseCreateSessionStrategy.create(screenItemInfo);
        createParam.setSid(sidMap.getString("sid"));
        createParam.setScreenDesc(screenItemInfo.getScreenDesc());
        createParam.setScreenDepartmentId(screenItemInfo.getScreenDepartmentId());
        createParam.setStartTime(new Date());
        List<JSONObject> chatList = CreateServiceUtil.getChatList(screenItemInfo);
        createParam.setScreenStatus(1);
        if (CollectionUtil.isEmpty(chatList)) {
            createParam.setScreenStatus(2);
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("parentId", screenItemInfo.getParentId());
        jsonObject.put("tenantType", screenItemInfo.getTenantType());
        jsonObject.put("chatbotPin", screenItemInfo.getChatBotPin());
        jsonObject.put("url", screenItemInfo.getUrl());
        jsonObject.put("role", role);
        jsonObject.put("todayOrder", totalNum);
        if (screenItemInfo.getUrl().contains("page_sourceid")) {
            jsonObject.put("page_sourceid", CreateServiceUtil.getValueFromUrl(screenItemInfo.getUrl(), "page_sourceid"));
        }
        jsonObject.putAll(sidMap);
        createParam.setExtInfo(JsonUtil.toJSONString(jsonObject));
        log.info("ScreenToolServiceImpl.createServiceStrategy2 duration={}", duration);
        createParam.setExpireTime(DateUtil.addMinutes(new Date(), duration));
        //创建新检测记录
        ScreenRecordDTO dto = screenToolExportRpc.saveScreenRecord(createParam);
        if (dto == null || dto.getScreenRecordId() == null) {
            log.error("ScreenToolServiceImpl.createServiceStrategy2 is error,dto1={}", JsonUtil.toJSONString(dto));
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        log.info("ScreenToolServiceImpl.createServiceStrategy2 创建新检测记录，screenRecordId={}", dto.getScreenRecordId());
        screenItemInfo.setScreenRecordId(dto.getScreenRecordId());
        screenItemInfo.setSid(dto.getSid());
        screenItemInfo.setRole(role);
        screenItemInfo.setStartTime(dto.getStartTime());
        screenItemInfo.setRecordExtInfo(dto.getExtInfo());

        // 记录当天已经使用的次数到缓存中
        String  useTimesKeyPrefix = "screen_record_used_times";
        StringJoiner joiner = new StringJoiner("_");
        String  todayTimesStr = DateUtil.formatDate(new Date(),"yyyyMMdd");
        joiner.add(useTimesKeyPrefix).add(screenItemInfo.getPin())
                .add(String.valueOf(screenItemInfo.getScreenItemId())).add(todayTimesStr);
        String usedCacheKey = joiner.toString();
        String s = jimRedisService.get(usedCacheKey);
        log.info("ScreenToolServiceImpl.createServiceStrategy2  cacheKey={},val={}",usedCacheKey,s);
        if (StringUtil.isBlank(s)){
            jimRedisService.setEx(usedCacheKey,"1",24, TimeUnit.HOURS);
        }else {
            jimRedisService.incBy(usedCacheKey,1l);
        }
        String hideInputCacheKey = "psychology_robot_current_time_run_out_" + screenItemInfo.getScreenItemId() + "_" + DateUtil.getShortDate();
        jimRedisService.del(hideInputCacheKey);

    }


    /**
     * 判断当天是否还能创建服务
     *
     * @param pagination
     * @return
     */
    private int judgeCanCreateService(Pagination<ScreenRecordDTO> pagination) {
        int totalNum = 0;
        if (CollectionUtil.isEmpty(pagination.getData())) {
            return totalNum;
        }

        final List<ScreenRecordDTO> data = pagination.getData();

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        Date startOfToday = calendar.getTime(); // 当天开始时间

        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        Date endOfToday = calendar.getTime(); // 当天结束时间


        for (ScreenRecordDTO datum : data) {
            final Date startTime = datum.getStartTime();
            if (startTime.after(startOfToday) && startTime.before(endOfToday)) {
                log.info("judgeCanCreatService:{}", JSON.toJSONString(datum));
                totalNum++;
            }

        }

        return totalNum;
    }


}
