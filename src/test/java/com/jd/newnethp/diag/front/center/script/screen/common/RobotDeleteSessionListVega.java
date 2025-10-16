package com.jd.newnethp.diag.front.center.script.screen.common;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.delayqueue.client.util.ThreadUtil;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.ScreenRecordDocument;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * RobotDeleteSessionListVega
 * 监听删除会话事件，删除Ai会话
 * @author lihongdou3
 * @date 2025/6/9
 */
public class RobotDeleteSessionListVega extends SingletonScript {

    @Resource
    private ScreenToolExportRpc  screenToolExportRpc;

    private static final List<Long> screenItemIdList = Arrays.asList(174L);

    private static final List<String> whitePinList = new ArrayList<>();

    static {
        whitePinList.add("anyongcong000");
        whitePinList.add("hyxinren190");
        whitePinList.add("plus-154");
        whitePinList.add("jd_EKskxxCJZaWj");
    }


    @Override
    public Object run(Binding binding) {
        JSONObject result = new JSONObject();
        try {
            logger.info("RobotDeleteSessionListVega -> run:{}", JsonUtil.toJSONString(binding));
            Map variables = binding.getVariables();
            if (MapUtils.isEmpty(variables)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            // 获取参数
            JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(variables));
            String userPin = jsonObject.getString("userPin");
            String sid = jsonObject.getString("sid");
            Long deleteTime = jsonObject.getLong("deleteTime");
            if (StringUtil.hasBlank(sid, userPin) || deleteTime == null){
                logger.info("RobotDiagEndSendWelcomeMsgVega-->run end, 参数不全不处理");
                result.put("data", true);
                return result;
            }
            // 预发只处理白名单pin
            if (CollectionUtil.isNotEmpty(whitePinList) && !whitePinList.contains(userPin)){
                logger.info("RobotDiagEndSendWelcomeMsgVega-->run end, 非测试pin不处理，userPin={}", userPin);
                result.put("data", true);
                return result;
            }
            //构建查询复诊map参数
            JSONObject params = new JSONObject();
            params.put("userPin", userPin);
            params.put("sessionId", sid);
            params.put("pageNo", 1);
            params.put("pageSize", 20);
            params.put("sessionEndDate", new Date(deleteTime));
            //只查询更新为空的数据
            List<String> nullExtInfoFields = new ArrayList<>();
            nullExtInfoFields.add("noShowInPersonalCenter");
            params.put("nullExtInfoFields", nullExtInfoFields);

            Map paramMap = new HashMap();
            paramMap.put("body", JsonUtil.toJSONString(params));
            while (true) {
                try {
                    Pagination<ScreenRecordDocument> screenRecordDTOPagination = screenToolExportRpc.pageListScreenRecordFromES(paramMap);
                    if (Objects.isNull(screenRecordDTOPagination) || CollectionUtil.isEmpty(screenRecordDTOPagination.getData())) {
                        logger.info("RobotDeleteSessionListVega -> screenRecordDTOPagination查询结果为空");
                        break;
                    }

                    for (ScreenRecordDocument screenRecord : screenRecordDTOPagination.getData()) {
                        if (!screenItemIdList.contains(screenRecord.getScreenItemId())) {
                            continue;
                        }
                        processScreenRecord(screenRecord);
                        //睡一下,同步es状态
                        ThreadUtil.sleepMills(30);
                    }
                    logger.info("RobotDeleteSessionListVega -> screenRecordDTOPagination," +
                            "当前处理数量:{},当前页数:{},是否还有下一页:{}", screenRecordDTOPagination.getData().size(), screenRecordDTOPagination.getPageNo(), screenRecordDTOPagination.hasNextPage());
                    if (!screenRecordDTOPagination.hasNextPage()) {
                        break;
                    }
                    params.put("pageNo", params.getInteger("pageNo") + 1);
                }catch (Exception e){
                    logger.error("RobotDeleteSessionListVega-->run exception:", e);
                }
            }

            result.put("data", true);
            return result;
        }catch (Throwable throwable) {
            logger.error("RobotDeleteSessionListVega.删除会话失败.error", throwable);
            result.put("data", false);
            return result;
        }
    }

    /**
     * 处理单条ScreenRecordDTO逻辑
     */
    private void processScreenRecord(ScreenRecordDocument screenRecord) {
        try {
            ScreenRecordParam recordParamUpdate = new ScreenRecordParam();
            recordParamUpdate.setScreenRecordId(screenRecord.getExamId());
            recordParamUpdate.setUserPin(screenRecord.getUserPin());
            recordParamUpdate.setScreenItemId(screenRecord.getScreenItemId());
            String extInfo = screenRecord.getExtInfo();
            JSONObject jsonObject = JSON.parseObject(extInfo);
            if (Objects.isNull(jsonObject)) {
                jsonObject = new  JSONObject();
            }
            jsonObject.put("noShowInPersonalCenter", true);
            recordParamUpdate.setExtInfo(jsonObject.toJSONString());
            screenToolExportRpc.saveScreenRecord(recordParamUpdate);
        } catch (Exception e) {
            logger.error("RobotDeleteSessionListVega.删除会话失败.error",e);
        }
    }

}
