package com.jd.newnethp.diag.front.center.script.screen.fass;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.delayqueue.client.util.ThreadUtil;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.LogSDKUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.review.center.export.dto.ScreenRecordDocument;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * FrontFassRobotUserPersonalSessionListVega
 * 个人中心会话列表删除
 * @author lihongdou3
 * @date 2025/6/9
 */
public class FrontFassRobotUserPersonalSessionDeleteVega extends SingletonScript {

    @Resource
    private ScreenToolExportRpc  screenToolExportRpc;

    @Autowired
    private ThreadPoolExecutor asyncThreadPoolTaskExecutor;

    @Resource
    private JimRedisService jimRedisService;
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotUserPersonalSessionDeleteVega -> run:{}", JsonUtil.toJSONString(binding));
        //不传检测id的话按照默认顺序返回
        Object screenItemId = binding.getVariable("screenItemId");
        Object userPin = binding.getVariable("pin");
        if (Objects.isNull(screenItemId) || Objects.isNull(userPin)) {
            logger.error("FrontFassRobotUserPersonalSessionDeleteVega screenItemId or userPin is null");
            return null;
        }

        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        String deleteLockKey = RobotRedisKeyUtil.getRecordDeleteLockKey((Long) screenItemId, userPin.toString());
        String lockValue = UuidUtils.getUUID();
        jimRedisService.setEx(deleteLockKey, lockValue, 60, TimeUnit.SECONDS);
        logger.error("FrontFassRobotUserPersonalSessionDeleteVega msg deleting");
        //异步执行
        CompletableFuture.supplyAsync(() -> {
            try {
                MDC.put(SystemConstant.RX_LOGID, logId);
                MDC.put(SystemConstant.NHP_TRACE_LOGID, traceLogId);

                //构建查询复诊map参数
                JSONObject params = new JSONObject();
                params.put("userPin", userPin);
                params.put("screenItemId", screenItemId);
                params.put("pageNo", 1);
                params.put("pageSize", 20);
                //获取当前日期一年前的日期
                Date sessionStartTime = DateUtil.addYears(new Date(), -1);
                params.put("sessionStartTime", sessionStartTime);
                //只查询更新为空的数据
                List<String> nullExtInfoFields = new ArrayList<>();
                nullExtInfoFields.add("noShowInPersonalCenter");
                params.put("nullExtInfoFields", nullExtInfoFields);

                Map paramMap = new HashMap();
                paramMap.put("body", JsonUtil.toJSONString(params));
                while (true) {
                    Pagination<ScreenRecordDocument> screenRecordDTOPagination = screenToolExportRpc.pageListScreenRecordFromES(paramMap);
                    if (Objects.isNull(screenRecordDTOPagination) || CollectionUtil.isEmpty(screenRecordDTOPagination.getData())) {
                        logger.info("FrontFassRobotUserPersonalSessionDeleteVega -> screenRecordDTOPagination查询结果为空");
                        break;
                    }

                    for (ScreenRecordDocument screenRecord : screenRecordDTOPagination.getData()) {
                        processScreenRecord(screenRecord, screenItemId);
                        //睡一下,同步es状态
                        ThreadUtil.sleepMills(30);
                    }
                    logger.info("FrontFassRobotUserPersonalSessionDeleteVega -> screenRecordDTOPagination," +
                            "当前处理数量:{},当前页数:{},是否还有下一页:{}", screenRecordDTOPagination.getData().size(), screenRecordDTOPagination.getPageNo(), screenRecordDTOPagination.hasNextPage());
                    if (!screenRecordDTOPagination.hasNextPage()) {
                        break;
                    }
                    params.put("pageNo", params.getInteger("pageNo") + 1);
                }
                return null;
            } catch (Throwable e) {
                logger.error("FrontFassRobotUserPersonalSessionDeleteVega.删除会话失败.error", e);
                return null;
            } finally {
                LogSDKUtil.setTraceIdNull();
            }
        }, PfinderContext.executorServiceWrapper(asyncThreadPoolTaskExecutor));
        return null;
    }

    /**
     * 处理单条ScreenRecordDTO逻辑
     */
    private void processScreenRecord(ScreenRecordDocument screenRecord, Object screenItemId) {
        try {
            ScreenRecordParam recordParamUpdate = new ScreenRecordParam();
            recordParamUpdate.setScreenRecordId(screenRecord.getExamId());
            recordParamUpdate.setUserPin(screenRecord.getUserPin());
            recordParamUpdate.setScreenItemId((Long) screenItemId);
            String extInfo = screenRecord.getExtInfo();
            JSONObject jsonObject = JSON.parseObject(extInfo);
            if (Objects.isNull(jsonObject)) {
                jsonObject = new  JSONObject();
            }
            jsonObject.put("noShowInPersonalCenter", true);
            recordParamUpdate.setExtInfo(jsonObject.toJSONString());
            screenToolExportRpc.saveScreenRecord(recordParamUpdate);
        } catch (Exception e) {
            logger.error("FrontFassRobotUserPersonalSessionDeleteVega.删除会话失败.error",e);
        }
    }
}
