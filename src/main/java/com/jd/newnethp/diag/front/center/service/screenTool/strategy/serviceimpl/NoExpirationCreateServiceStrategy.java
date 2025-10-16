package com.jd.newnethp.diag.front.center.service.screenTool.strategy.serviceimpl;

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
import com.jd.newnethp.diag.front.center.service.screenTool.RobotScreenRecordInfoService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateServiceStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.sessionimpl.NoExpirationCreateSessionStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.util.CreateServiceUtil;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author gaoyanguo3
 * @description: 不过期的创建策略
 * @date 2024/5/22 10:51
 */
@Slf4j
@Component("noExpirationCreateServiceStrategy")
public class NoExpirationCreateServiceStrategy implements RobotCreateServiceStrategy {

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Autowired
    private RobotScreenRecordInfoService robotScreenRecordInfoService;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private NoExpirationCreateSessionStrategy noExpirationCreateSessionStrategy;


    @Override
    public void createService(ScreenItemInfo screenItemInfo) {
        createServiceStrategy3(screenItemInfo);
    }


    private void createServiceStrategy3(ScreenItemInfo screenItemInfo) {
        int duration = 0;
        // duration=持续时长，计算记录结束时间，interval=间隔，用于指定时段内存在未结束的记录时是否新建记录
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();
        Map<String, Object> objectMap = screenDetailsExt.get("getScreen_strategy9");
        Object durationObj = objectMap.get("duration");
        if (Objects.nonNull(durationObj)) {
            duration = (int) durationObj;
        }
        //检查关系是否存在，存在直接返回sid及screenRecordId
        ScreenRecordPageParam param = new ScreenRecordPageParam();
        param.setUserPin(screenItemInfo.getPin());
        param.setScreenItemIds(Lists.newArrayList(screenItemInfo.getScreenItemId()));
        param.setIndex(1);
        param.setPageSize(1);

        Pagination<ScreenRecordDTO> pagination = screenToolExportRpc.pageListScreenRecord(param);
        if(CollectionUtil.isNotEmpty(pagination.getData())){
            ScreenRecordDTO screenRecord = pagination.getData().get(0);
            screenItemInfo.setScreenRecordId(screenRecord.getScreenRecordId());
            screenItemInfo.setSid(screenRecord.getSid());
            screenItemInfo.setRecordExtInfo(screenRecord.getExtInfo());
            // 做续期逻辑
            screenItemInfo.getExtInfo().put("isNewRecord", false);
            return;
        }
        //1 创建sid及chatCode
        JSONObject sidMap = noExpirationCreateSessionStrategy.create(screenItemInfo);

        //2 创建检测id
        ScreenRecordParam createParam = new ScreenRecordParam();
        createParam.setScreenItemId(screenItemInfo.getScreenItemId());
        createParam.setUserPin(screenItemInfo.getPin());
        createParam.setPid(screenItemInfo.getPid());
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
        String url = screenItemInfo.getUrl();
        if (StringUtil.isNotBlank(url) && url.contains("page_sourceid")) {
            jsonObject.put("page_sourceid", CreateServiceUtil.getValueFromUrl(screenItemInfo.getUrl(), "page_sourceid"));
        }
        jsonObject.putAll(sidMap);
        createParam.setExtInfo(JsonUtil.toJSONString(jsonObject));
        log.info("NoExpirationCreateServiceStrategy.createServiceStrategy3 duration={}", duration);
        if (duration > 0) {
            createParam.setExpireTime(DateUtil.addMinutes(new Date(), duration));
        }
        //创建新检测记录
        ScreenRecordDTO dto = screenToolExportRpc.saveScreenRecord(createParam);
        if (dto == null || dto.getScreenRecordId() == null) {
            log.error("NoExpirationCreateServiceStrategy.createServiceStrategy3 is error,dto1={}", JsonUtil.toJSONString(dto));
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        log.info("NoExpirationCreateServiceStrategy.createServiceStrategy3 创建新检测记录，screenRecordId={}", dto.getScreenRecordId());
        screenItemInfo.getExtInfo().put("isNewRecord", true);
        screenItemInfo.setScreenRecordId(dto.getScreenRecordId());
        screenItemInfo.setSid(dto.getSid());
        screenItemInfo.setStartTime(dto.getStartTime());
        screenItemInfo.setRecordExtInfo(dto.getExtInfo());
        robotScreenRecordInfoService.addScreenRecordCountToCache(screenItemInfo.getScreenItemId());

    }




}

