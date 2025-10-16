package com.jd.newnethp.diag.front.center.service.screenTool.strategy.serviceimpl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotScreenRecordInfoService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateServiceStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.sessionimpl.DongJDHCreateSessionStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.util.CreateServiceUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @author lijinzhao6
 * @description: 每次调用都创建服务策略
 * @date 2024/6/12 15:49
 */
@Slf4j
@Component("mustCreateServiceStrategy")
public class MustCreateServiceStrategy implements RobotCreateServiceStrategy {


    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private DongJDHCreateSessionStrategy dongJDHCreateSessionStrategy;

    @Autowired
    private RobotScreenRecordInfoService robotScreenRecordInfoService;

    @Autowired
    private VegaService vegaService;

    @Override
    public void createService(ScreenItemInfo screenItemInfo) {
        //获取上一条记录
        final ScreenRecordDTO forwardRecord = getForwardRecord(screenItemInfo);
        log.info("MustCreateServiceStrategy -> createService | forwardRecord:{}", JSON.toJSONString(forwardRecord));
        //创建新的服务记录
        updateForwardRecord(forwardRecord);
        createServiceStrategy3(screenItemInfo,forwardRecord);

    }

    /**
     * 更新上一条记录的状态
     *
     * @param screenItemInfo
     */
    private ScreenRecordDTO getForwardRecord(ScreenItemInfo screenItemInfo) {
        ScreenRecordPageParam param = new ScreenRecordPageParam();
        param.setUserPin(screenItemInfo.getPin());
        param.setPid(screenItemInfo.getPid());
        param.setScreenItemIds(Lists.newArrayList(screenItemInfo.getScreenItemId()));
        param.setIndex(1);
        param.setPageSize(1);

        Pagination<ScreenRecordDTO> pagination = screenToolExportRpc.pageListScreenRecord(param);
        if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
            return pagination.getData().get(0);
        }
        return null;
    }

    /**
     * 结束上一个
     * @param forwardRecord
     */
    private void updateForwardRecord(ScreenRecordDTO forwardRecord) {
        if (Objects.isNull(forwardRecord)) {
            return;
        }
        if (Objects.equals(forwardRecord.getScreenStatus(), 2)) {
            return;
        }
        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(forwardRecord.getScreenRecordId());
        screenRecordParam.setUserPin(forwardRecord.getUserPin());
        screenRecordParam.setScreenItemId(forwardRecord.getScreenItemId());
        screenRecordParam.setEndTime(new Date());
        screenRecordParam.setScreenStatus(2);
        screenToolExportRpc.saveScreenRecord(screenRecordParam);
    }

    private void createServiceStrategy3(ScreenItemInfo screenItemInfo,ScreenRecordDTO forwardRecord) {
        // duration=持续时长
        int duration = 0;
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();
        Map<String, Object> objectMap = screenDetailsExt.get("getScreen_strategy3");
        Object durationObj = objectMap.get("duration");
        if (Objects.nonNull(durationObj)) {
            duration = (int) durationObj;
        }

        //创建算法会话
        //创建咚咚群聊会话
        JSONObject sidMap = dongJDHCreateSessionStrategy.create(screenItemInfo);

        //立即新建记录
        //创建服务逻辑
        ScreenRecordParam createParam = getScreenRecordParam(screenItemInfo, duration, sidMap);
        //创建新检测记录
        ScreenRecordDTO dto = screenToolExportRpc.saveScreenRecord(createParam);
        if (dto == null || dto.getScreenRecordId() == null) {
            log.error("MustCreateServiceStrategy.createServiceStrategy3 is error,dto1={}", JsonUtil.toJSONString(dto));
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        log.info("MustCreateServiceStrategy.createServiceStrategy3 创建新检测记录，screenRecordId={}", dto.getScreenRecordId());
        screenItemInfo.getExtInfo().put("isNewRecord", true);
        screenItemInfo.setScreenRecordId(dto.getScreenRecordId());
        screenItemInfo.setSid(dto.getSid());
        screenItemInfo.setStartTime(dto.getStartTime());
        screenItemInfo.setRecordExtInfo(dto.getExtInfo());
        // 写缓存
        robotScreenRecordInfoService.addScreenRecordCountToCache(screenItemInfo.getScreenItemId());
        // 插入后置脚本
        try {
            Map<String, Map<String, Object>> screenDetailsExt1 = screenItemInfo.getScreenDetailsExt();
            Map<String, Object> map = screenDetailsExt1.get("createScreenRecordServiceCallBackVega");
            if (CollectionUtils.isEmpty(map)){
                return;
            }
            String executeVega = map.keySet().iterator().next();
            Map<String,Object> fassParam =new HashMap<>();
            fassParam.put("forwardScreenRecordDTO",forwardRecord);
            fassParam.put("userPin",screenItemInfo.getPin());
            fassParam.put("screenItemId",screenItemInfo.getScreenItemId());
            fassParam.put("screenItemInfo",screenItemInfo);
            Object object = vegaService.executeScript(executeVega, fassParam);
            log.info("MustCreateServiceStrategy.createServiceStrategy3 创建新检测记录 executeVega={},result={}",executeVega,JsonUtil.toJSONString(object));
        }catch (Throwable ex){
            log.error("MustCreateServiceStrategy.createServiceStrategy3 创建新检测记录 后置处理 ex",ex);
        }



    }

    @NotNull
    private ScreenRecordParam getScreenRecordParam(ScreenItemInfo screenItemInfo, int duration, JSONObject sidMap) {
        ScreenRecordParam createParam = new ScreenRecordParam();
        createParam.setScreenItemId(screenItemInfo.getScreenItemId());
        createParam.setUserPin(screenItemInfo.getPin());
        createParam.setPid(screenItemInfo.getPid());
        createParam.setSid(sidMap.getString("sid"));
        createParam.setScreenDesc(screenItemInfo.getScreenDesc());
        createParam.setScreenDepartmentId(screenItemInfo.getScreenDepartmentId());
        createParam.setStartTime(new Date());
        createParam.setScreenStatus(1);
        JSONObject jsonObject = new JSONObject();
        log.info("MustCreateServiceStrategy.isSummary:{}",screenItemInfo.isSummary());
        if(screenItemInfo.isSummary()){
            jsonObject.put("summary", "新咨询");
        }
        jsonObject.put("parentId", screenItemInfo.getParentId());
        jsonObject.put("tenantType", screenItemInfo.getTenantType());
        jsonObject.put("chatbotPin", screenItemInfo.getChatBotPin());
        jsonObject.put("url", screenItemInfo.getUrl());
        boolean aiFlow = aiFlowShuntle(screenItemInfo);
        if(aiFlow){
            //写入aiFlow标记
            jsonObject.put("aiFlow",true);
        }
        if (screenItemInfo.getUrl().contains("page_sourceid")) {
            jsonObject.put("page_sourceid", CreateServiceUtil.getValueFromUrl(screenItemInfo.getUrl(), "page_sourceid"));
        }
        if (screenItemInfo.getUrl().contains("locationId")) {
            jsonObject.put("locationId", CreateServiceUtil.getValueFromUrl(screenItemInfo.getUrl(), "locationId"));
        }
        if (screenItemInfo.getUrl().contains("drugskuId")) {
            jsonObject.put("drugskuId", CreateServiceUtil.getValueFromUrl(screenItemInfo.getUrl(), "drugskuId"));
        }
        jsonObject.putAll(sidMap);
        createParam.setExtInfo(JsonUtil.toJSONString(jsonObject));
        log.info("MustCreateServiceStrategy.createServiceStrategy3 duration={}", duration);
        if (duration > 0) {
            createParam.setExpireTime(DateUtil.addMinutes(new Date(), duration));
        }
        return createParam;
    }

}
