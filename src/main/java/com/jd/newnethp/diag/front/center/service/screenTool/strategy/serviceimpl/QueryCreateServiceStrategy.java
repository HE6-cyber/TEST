package com.jd.newnethp.diag.front.center.service.screenTool.strategy.serviceimpl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotScreenRecordInfoService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateServiceStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.sessionimpl.DongJDHCreateSessionStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.util.CreateServiceUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * @author lijinzhao6
 * @description: 商详进入营养师创建服务策略
 * @date 2024/6/12 15:49
 */
@Slf4j
@Component("queryCreateServiceStrategy")
public class QueryCreateServiceStrategy implements RobotCreateServiceStrategy {


    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private DongJDHCreateSessionStrategy dongJDHCreateSessionStrategy;

    @Autowired
    private RobotScreenRecordInfoService robotScreenRecordInfoService;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public void createService(ScreenItemInfo screenItemInfo) {
        //获取上一条记录
        final ScreenRecordDTO forwardRecord = getForwardRecord(screenItemInfo);
        log.info("QueryCreateServiceStrategy -> createService | forwardRecord:{}", JSON.toJSONString(forwardRecord));
        //判断是否创建记录
        final boolean isCreateRecord = judgeIsCreateRecord(forwardRecord, screenItemInfo);
        if (isCreateRecord) {
            //更新用户上一条记录为结束状态
            updateForwardRecord(forwardRecord);
            //创建新的服务记录
            createServiceStrategy3(screenItemInfo);
        } else {
            //使用上一条记录
            setRecordToScreenItemInfo(forwardRecord, screenItemInfo);
        }
    }

    private void setRecordToScreenItemInfo(ScreenRecordDTO forwardRecord, ScreenItemInfo screenItemInfo) {
        if (forwardRecord == null || forwardRecord.getScreenRecordId() == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        log.info("QueryCreateServiceStrategy.setRecordToScreenItemInfo 使用上一条记录，screenRecordId={}", forwardRecord.getScreenRecordId());
        screenItemInfo.setScreenRecordId(forwardRecord.getScreenRecordId());
        screenItemInfo.setSid(forwardRecord.getSid());
        screenItemInfo.setStartTime(forwardRecord.getStartTime());
        screenItemInfo.setRecordExtInfo(forwardRecord.getExtInfo());

    }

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

    private boolean judgeIsCreateRecord(ScreenRecordDTO forwardRecord, ScreenItemInfo screenItemInfo) {
        //上一条记录为空，创建
        if (Objects.isNull(forwardRecord)) {
            return true;
        }
        //记录已过期
        if (Objects.equals(forwardRecord.getScreenStatus(), 2)) {
            return true;
        }
        String extInfo = forwardRecord.getExtInfo();
        //为空直接创建
        if (StringUtil.isBlank(extInfo)) {
            return true;
        }

        JSONObject jsonObject = JsonUtil.parseObject(extInfo);
        int duration = 0;
        if (screenItemInfo.getScreenDetailsExt().containsKey("getSid_strategy")) {
            Map<String, Object> objectMap = screenItemInfo.getScreenDetailsExt().get("getSid_strategy");
            Object durationObj = objectMap.get("duration");
            duration = (int) durationObj;
        }

        Date sidCreateTime = jsonObject.getDate("sidCreateTime");
        if (Objects.isNull(sidCreateTime)) {
            return true;
        }
        boolean noShow = jsonObject.containsKey("noShowInPersonalCenter") && jsonObject.getBoolean("noShowInPersonalCenter");
        if(noShow){
            log.info("QueryCreateServiceStrategy judgeIsCreateRecord -> noShowInPersonalCenter,设置不可见");
            return true;
        }
        //会话已过期
        if (DateUtil.compareDate(DateUtil.addMinutes(sidCreateTime, duration), new Date()) < 0) {
            return true;
        }
        String forwardRecordUrl = ScreenRecordUtil.getStringValueFromExtInfo(extInfo, "url");

        String currentQuery = CreateServiceUtil.getValueFromUrl(screenItemInfo.getUrl(), "query");
        String forwardQuery = CreateServiceUtil.getValueFromUrl(forwardRecordUrl, "query");
        log.info("QueryCreateServiceStrategy -> judgeIsCreateRecord | currentQuery1:{},forwardQuery:{}", currentQuery, forwardQuery);
        try {
            if (StringUtil.isNoneBlank(currentQuery)) {
                currentQuery = URLDecoder.decode(currentQuery, "UTF-8");
            }
            if (StringUtil.isNoneBlank(forwardQuery)) {
                forwardQuery = URLDecoder.decode(forwardQuery, "UTF-8");
            }
            log.info("QueryCreateServiceStrategy -> judgeIsCreateRecord | currentQuery2:{},forwardQuery:{}", currentQuery, forwardQuery);

        } catch (UnsupportedEncodingException e) {
            log.error("QueryCreateServiceStrategy -> judgeIsCreateRecord | error", e);
        }
        if (StringUtil.isNotEmpty(currentQuery) && currentQuery.equals(forwardQuery)) {
            log.info("QueryCreateServiceStrategy -> judgeIsCreateRecord | 两条记录query词相同，不创建");
            return false;
        }

        return true;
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


    private void createServiceStrategy3(ScreenItemInfo screenItemInfo) {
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
            log.error("QueryCreateServiceStrategy.createServiceStrategy3 is error,dto1={}", JsonUtil.toJSONString(dto));
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        log.info("QueryCreateServiceStrategy.createServiceStrategy3 创建新检测记录，screenRecordId={}", dto.getScreenRecordId());
        screenItemInfo.getExtInfo().put("isNewRecord", true);
        screenItemInfo.setScreenRecordId(dto.getScreenRecordId());
        screenItemInfo.setSid(dto.getSid());
        screenItemInfo.setStartTime(dto.getStartTime());
        screenItemInfo.setRecordExtInfo(dto.getExtInfo());
        // 写缓存
        robotScreenRecordInfoService.addScreenRecordCountToCache(screenItemInfo.getScreenItemId());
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
        log.info("QueryCreateServiceStrategy.isSummary:{}",screenItemInfo.isSummary());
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
        log.info("QueryCreateServiceStrategy.createServiceStrategy3 duration={}", duration);
        if (duration > 0) {
            createParam.setExpireTime(DateUtil.addMinutes(new Date(), duration));
        }
        return createParam;
    }

}
