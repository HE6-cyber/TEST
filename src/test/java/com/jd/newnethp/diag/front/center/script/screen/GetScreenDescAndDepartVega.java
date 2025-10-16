package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.export.dto.TriageDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.TriageDepartmentParam;
import com.jd.newnethp.diag.front.center.service.patient.order.AITriageService;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Classname GetScreenDescAndDepartVega
 * @Description 检测工具-获取检测主诉脚本
 * 本期支持图片
 * @Date 2023/8/28 6:16 下午
 * @Created by xuheng
 */
public class GetScreenDescAndDepartVega extends SingletonScript {
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;
    @Autowired
    private AITriageService aiTriageService;

    @Override
    public Object run(Binding binding) {
        logger.info("GetScreenDescAndDepartVega-->inter");
        Map map = new HashMap();
        try {
            Object screenRecord = binding.getVariable("ScreenItemInfo");
            Object param = binding.getVariable("ScreenRecordParam");
            if (Objects.isNull(screenRecord)) {
                logger.error("GetScreenDescAndDepartVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            ScreenItemInfo screenRecord1 = (ScreenItemInfo) screenRecord;
            ScreenRecordParam screenRecordParam = (ScreenRecordParam) param;
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("scene","skin");
            jsonObject.put("chainName","disease.check");
            Map<String, Object> paramsMap = new HashMap<>();
            paramsMap.put("screenRecordId",screenRecord1.getScreenRecordId());
            paramsMap.put("version",4);
            paramsMap.put("suitGen", Boolean.TRUE);
            jsonObject.put("body",paramsMap);
            String jsonString = JsonUtil.toJSONString(jsonObject);
            Object o = algorithmServiceRpc.inferByJsonString(jsonString);
            logger.info("GetScreenDescAndDepartVega#run o={}",JsonUtil.toJSONString(o));
            if (Objects.nonNull(o)){
                JSONObject jsonObject1 = JsonUtil.parseObject(JsonUtil.toJSONString(o));
                Object mainSuits = jsonObject1.get("mainSuits");
                List<String> stringList = JsonUtil.parseArray(JsonUtil.toJSONString(mainSuits), String.class);
                if (CollectionUtil.isNotEmpty(stringList)){
                    String screenDesc = stringList.get(0);
                    if (StringUtil.isNotBlank(screenDesc)){
                        screenRecordParam.setScreenDesc(screenDesc);
                        if (screenRecord1.getScreenDepartmentId() == null){
                            screenRecordParam.setScreenDepartmentId(getScreenDepartmentId(screenRecord1,screenDesc));
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("GetScreenDescAndDepartVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_GETSCREENDESCANDDEPARTVEGA_ERROR, String.format("GetScreenDescAndDepartVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        logger.info("GetScreenDescAndDepartVega#run result={}",JsonUtil.toJSONString(map));
        return map;
    }

    private Long getScreenDepartmentId(ScreenItemInfo screenItemInfo, String screenDesc) {
        if (screenItemInfo.getPid() != null && screenItemInfo.getScreenRecordId() != null && !StringUtil.isAnyBlank(screenItemInfo.getPin(),screenDesc)){
            TriageDepartmentParam triageDepartmentParam = new TriageDepartmentParam();
            triageDepartmentParam.setUserPin(screenItemInfo.getPin());
            triageDepartmentParam.setDiseaseDesc(screenDesc);
            triageDepartmentParam.setPatientId(screenItemInfo.getPid());
            triageDepartmentParam.setTriageId(screenItemInfo.getScreenRecordId().toString());
            logger.info("GetScreenDescAndDepartVega.getScreenDepartmentId,triageDepartmentParam={}", JsonUtil.toJSONString(triageDepartmentParam));
            TriageDepartmentDTO aiTriageResult = aiTriageService.getAITriageResult(triageDepartmentParam);
            logger.info("GetScreenDescAndDepartVega.getScreenDepartmentIdend,Result={}",JsonUtil.toJSONString(aiTriageResult));
            if (aiTriageResult != null){
                Long secondDepartmentId = aiTriageResult.getSecondDepartmentId();
                Long aLong = secondDepartmentId == null ? aiTriageResult.getFirstDepartmentId() : secondDepartmentId;
                return aLong;
            }
        }
        return null;
    }


}
