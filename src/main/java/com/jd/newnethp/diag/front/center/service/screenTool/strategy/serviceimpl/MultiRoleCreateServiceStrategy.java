package com.jd.newnethp.diag.front.center.service.screenTool.strategy.serviceimpl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotScreenRecordInfoService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateServiceStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.sessionimpl.DongJDHCreateSessionStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.util.CreateServiceUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * @author lijinzhao6
 * @description: 多角色创建服务策略, 综合机器人、药师、营养师在用
 * @date 2024/5/22 10:51
 */
@Slf4j
@Component("multiRoleCreateServiceStrategy")
public class MultiRoleCreateServiceStrategy implements RobotCreateServiceStrategy {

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
        createServiceStrategy3(screenItemInfo);
    }


    private void createServiceStrategy3(ScreenItemInfo screenItemInfo) {
        int duration = 0;
        // duration=持续时长，计算记录结束时间，interval=间隔，用于指定时段内存在未结束的记录时是否新建记录
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();
        Map<String, Object> objectMap = screenDetailsExt.get("getScreen_strategy3");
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
//        param.setScreenStatus(1);

        Pagination<ScreenRecordDTO> pagination = screenToolExportRpc.pageListScreenRecord(param);
        if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
            int finalDuration = duration;
            Object intervalObj = objectMap.get("interval");
            if (Objects.nonNull(intervalObj)) {
                finalDuration = (int) intervalObj;
            }
            //兼容旧流程
            int finalDuration1 = finalDuration;
            ScreenRecordDTO dto = pagination.getData().stream().filter(v -> v.getScreenStatus().equals(1) &&
                    DateUtil.compareDate(DateUtil.addMinutes(v.getStartTime(), finalDuration1), new Date()) > 0).findFirst().orElse(null);
            if (dto != null) {
                JSONObject jsonObject = JsonUtil.parseObject(dto.getExtInfo());
                //标识用户清空了历史会话，需要新创建sid，不使用就检测id
                boolean isCreateNewSid = jsonObject.containsKey("noShowInPersonalCenter") && jsonObject.getBoolean("noShowInPersonalCenter");
                if (!isCreateNewSid) {
                    String currentBizCode = CreateServiceUtil.getValueFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
                    ChatbotUrlBizEnum bizEnum = ChatbotUrlBizEnum.fromCode(currentBizCode);
                    if(Objects.isNull(bizEnum) || !bizEnum.getContinueRecord()) {
                        String forwardRecordUrl = ScreenRecordUtil.getStringValueFromExtInfo(dto.getExtInfo(), "url");
                        currentBizCode = CreateServiceUtil.getValueFromUrl(forwardRecordUrl, ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
                        bizEnum = ChatbotUrlBizEnum.fromCode(currentBizCode);
                    }
                    //上一个检测id强制创建检测id，则转换到无biz的泛场，需要建新的检测id
                    if (bizEnum == null || bizEnum.getContinueRecord() || !bizEnum.getCreateRecord()) {
                        //最近一条record记录是进行中并且未过期并且上一条检测记录非强制创建新record，则直接返回当前record
                        screenItemInfo.setScreenRecordId(dto.getScreenRecordId());
                        screenItemInfo.setSid(dto.getSid());
                        screenItemInfo.setPid(dto.getPid());
                        screenItemInfo.setStartTime(dto.getStartTime());
                        screenItemInfo.setRecordExtInfo(dto.getExtInfo());

                        //使用进行中的检测记录
                        log.info("ScreenToolServiceImpl.createServiceStrategy3 使用进行中的检测记录，screenRecordId={}", dto.getScreenRecordId());
                        screenItemInfo.getExtInfo().put("isNewChat", false);
                        return;
                    }
                }

            }
        }
        //带入上一个检测id的pid
        if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
            screenItemInfo.setPid(pagination.getData().get(0).getPid());
        }
        // 不存在未结束记录时或者上一条检测记录强制创建新record，立即新建记录
        //创建服务逻辑
        ScreenRecordParam createParam = new ScreenRecordParam();
        createParam.setScreenItemId(screenItemInfo.getScreenItemId());
        createParam.setUserPin(screenItemInfo.getPin());
        createParam.setPid(screenItemInfo.getPid());

        //创建算法会话
        //创建咚咚群聊会话
        JSONObject sidMap = dongJDHCreateSessionStrategy.create(screenItemInfo);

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
        log.info("MultiRoleCreateServiceStrategy.createServiceStrategy3.isSummary:{}", screenItemInfo.isSummary());
        if (screenItemInfo.isSummary()) {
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
        jsonObject.putAll(sidMap);
        createParam.setExtInfo(JsonUtil.toJSONString(jsonObject));
        log.info("ScreenToolServiceImpl.createServiceStrategy3 duration={}", duration);
        if (duration > 0) {
            createParam.setExpireTime(DateUtil.addMinutes(new Date(), duration));
        }
        //创建新检测记录
        ScreenRecordDTO dto = screenToolExportRpc.saveScreenRecord(createParam);
        if (dto == null || dto.getScreenRecordId() == null) {
            log.error("ScreenToolServiceImpl.createServiceStrategy3 is error,dto1={}", JsonUtil.toJSONString(dto));
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        log.info("ScreenToolServiceImpl.createServiceStrategy3 创建新检测记录，screenRecordId={}", dto.getScreenRecordId());
        screenItemInfo.getExtInfo().put("isNewRecord", true);
        screenItemInfo.setScreenRecordId(dto.getScreenRecordId());
        screenItemInfo.setSid(dto.getSid());
        screenItemInfo.setStartTime(dto.getStartTime());
        screenItemInfo.setRecordExtInfo(dto.getExtInfo());
        robotScreenRecordInfoService.addScreenRecordCountToCache(screenItemInfo.getScreenItemId());

        // 后置处理器
        // 插入后置脚本
        try {
            Map<String, Map<String, Object>> screenDetailsExt1 = screenItemInfo.getScreenDetailsExt();
            Map<String, Object> map = screenDetailsExt1.get("createScreenRecordServiceCallBackVega");
            if (CollectionUtils.isEmpty(map)) {
                return;
            }
            ScreenRecordDTO forwardRecord = null;
            if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
                forwardRecord = pagination.getData().get(0);
            }
            String executeVega = map.keySet().iterator().next();
            Map<String, Object> fassParam = new HashMap<>();
            fassParam.put("forwardScreenRecordDTO", forwardRecord);
            fassParam.put("userPin", screenItemInfo.getPin());
            fassParam.put("screenItemId", screenItemInfo.getScreenItemId());
            fassParam.put("screenItemInfo", screenItemInfo);
            Object object = vegaService.executeScript(executeVega, fassParam);
            log.info("MultiRoleCreateServiceStrategy.createServiceStrategy3 创建新检测记录 executeVega={},result={}", executeVega, JsonUtil.toJSONString(object));
        } catch (Throwable ex) {
            log.error("MultiRoleCreateServiceStrategy.createServiceStrategy3 创建新检测记录 后置处理 ex", ex);
        }
    }

}
