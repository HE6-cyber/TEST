package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @ClassName BuildDetailedMedicalEvaluationAttachment
 * @Author gaoyanguo3
 * @Description 详细问诊进度数据构建
 * @Date 14:39 2025/4/17
 **/
public class BuildDetailedQaProcessInfoCustomBiz extends SingletonScript {


    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;

    private static final String  HAVE_ROUND_TEXT = "预计%s轮提问后，为您提供精准建议";
    private static final String  NO_ROUND_TEXT = "已进入详细问答";

    private static final List<Long> showDetailedItemIds  = Arrays.asList(165L,177L);

    @Override
    public Object run(Binding binding) {
        logger.info("BuildDetailedQaProcessInfoCustomBiz.run binding={}", JsonUtil.toJSONString(binding));
        String  userPin = (String) binding.getVariable("userPin");
        Long   screenRecordId = (Long) binding.getVariable("screenRecordId");
        Long    screenItemId = (Long) binding.getVariable("screenItemId");
        ChatBotDetailQaInfo detailedQaInfoCache = null;
        if (binding.hasVariable("chatBotDetailQaInfo")){
            detailedQaInfoCache = (ChatBotDetailQaInfo) binding.getVariable("chatBotDetailQaInfo");
        }
        // 兼容，前端通过faas脚本直接修改的
        if (Objects.isNull(detailedQaInfoCache)){
            detailedQaInfoCache = robotDetailedQaCacheUtils.getDetailedQaInfoCache(userPin, screenRecordId);
        }
        if (Objects.isNull(detailedQaInfoCache)){
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        String detailedAaStatus = detailedQaInfoCache.getDetailedAaStatus();
        Integer remainingRound = detailedQaInfoCache.getRemainingRound();
        if (Objects.equals(remainingRound,-1)){
            detailedAaStatus ="end";
            remainingRound = null;
        }
        if (Objects.equals(detailedAaStatus,"-1")){
            detailedAaStatus ="end";
        }
        Long detailedQaId = detailedQaInfoCache.getDetailedQaId();
        jsonObject.put("detailedId",detailedQaId);
        jsonObject.put("diagId",detailedQaInfoCache.getDiagId());
        jsonObject.put("orderId",detailedQaInfoCache.getOrderId());
        jsonObject.put("hideBar",true);
        jsonObject.put("currentRounds",detailedQaInfoCache.getCurrentRounds());
        if (showDetailedItemIds.contains(screenItemId)){
            jsonObject.put("hideBar",false);
        }

        jsonObject.put("status",detailedAaStatus);
        jsonObject.put("actionText","结束");
        jsonObject.put("query","不想答了，直接给我解答建议");
        jsonObject.put("enterDetailedQuery",detailedQaInfoCache.getQuery());
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "stopDetailedQaProcess");
        jsonObject.put("customBiz", JsonUtil.toJSONString(bizData));
        if (Objects.nonNull(remainingRound)){
            jsonObject.put("remainingRound",remainingRound);
            jsonObject.put("desc",String.format(HAVE_ROUND_TEXT,remainingRound));
        }else {
            jsonObject.put("desc",NO_ROUND_TEXT);
        }
        return jsonObject;
    }




}
