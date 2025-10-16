package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 挽留弹窗信息接口
 */
public class FrontFassRobotExitTipsVega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    private static final Map<Long, Map> alertConfigMap = new HashMap<>();

    private static final Map<Long, List<String>> textMap = new HashMap<>();

    static {
        textMap.put(144L, Lists.newArrayList(
                "我是您的健康助手,随时解答您的健康问题~",
                "您需要任何进一步的健康建议，请随时回来~"
        ));
        textMap.put(147L, Lists.newArrayList(
                "我是您的智能药师，随时为您答疑解惑~",
                "我是您的智能药师，助您科学合理用药~",
                "您需要任何进一步的健康建议，请随时回来~"
        ));
        textMap.put(148L, Lists.newArrayList(
                "我是您的智能营养师，随时为您答疑解惑~",
                "营养品繁杂难选，随时为您专业选购哦~",
                "您需要任何进一步的健康建议，请随时回来~"
        ));
        textMap.put(154L, Lists.newArrayList(
                "我是您的健康助手，随时解答您的健康问题~",
                "您需要任何进一步的健康建议，请随时回来~"
        ));
        textMap.put(156L, Lists.newArrayList(
                "我是您的健康助手,随时解答您的健康问题~",
                "您需要任何进一步的健康建议，请随时回来~"
        ));

        alertConfigMap.put(144L, new HashMap<String, Object>() {{
            put("roleImgUrl", "https://img13.360buyimg.com/imagetools/jfs/t1/225152/17/24517/15587/66b58523F4d14ee88/b1335d411f733844.png");
            put("guidText", "京东搜索“健康助手”可以快速找到我哦~");
            put("fgImgUrl", "https://img12.360buyimg.com/imagetools/jfs/t1/229667/36/23470/22259/66b58523F576accb8/d1e0e438ad82b9c8.png");
        }});
        alertConfigMap.put(147L, new HashMap<String, Object>() {{
            put("roleImgUrl", "https://img11.360buyimg.com/imagetools/jfs/t1/276109/9/4694/179168/67d7d17eF06205b92/5822cb4326c789f6.png");
            put("guidText", "京东搜索“智能药师”可以快速找到我哦~");
            put("fgImgUrl", "https://img14.360buyimg.com/imagetools/jfs/t1/42603/5/22622/78479/66bab78dF62542e01/5e73629fbf4cb924.png");
        }});
        alertConfigMap.put(148L, new HashMap<String, Object>() {{
            put("roleImgUrl", "https://img11.360buyimg.com/imagetools/jfs/t1/54330/1/25685/51958/66bab6e6Fd95c2a85/0fc2d36c66bcbc5f.png");
            put("guidText", "京东搜索“智能营养师”可以快速找到我哦~");
            put("fgImgUrl", "https://img10.360buyimg.com/imagetools/jfs/t1/228998/34/25547/78867/66bab78dFe161026c/7830ed97878638b6.png");
        }});
        alertConfigMap.put(154L, new HashMap<String, Object>() {{
            put("roleImgUrl", "https://img13.360buyimg.com/imagetools/jfs/t1/225152/17/24517/15587/66b58523F4d14ee88/b1335d411f733844.png");
            put("guidText", "京东搜索“健康助手”可以快速找到我哦~");
            put("fgImgUrl", "https://img12.360buyimg.com/imagetools/jfs/t1/229667/36/23470/22259/66b58523F576accb8/d1e0e438ad82b9c8.png");
        }});
        alertConfigMap.put(156L, new HashMap<String, Object>() {{
            put("roleImgUrl", "https://img13.360buyimg.com/imagetools/jfs/t1/225152/17/24517/15587/66b58523F4d14ee88/b1335d411f733844.png");
            put("guidText", "京东搜索“健康助手”可以快速找到我哦~");
            put("fgImgUrl", "https://img12.360buyimg.com/imagetools/jfs/t1/229667/36/23470/22259/66b58523F576accb8/d1e0e438ad82b9c8.png");
        }});
    }

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotExitTipsVega -> binding:{}", JSON.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        result.put("isShow", false);
        try {
            Object screenRecordIdObj = binding.getVariable("screenRecordId");
            if (Objects.isNull(screenRecordIdObj)) {
                logger.error("FrontFassRobotExitTipsVega screenRecordId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Object screenItemIdObj = binding.getVariable("screenItemId");
            if (Objects.isNull(screenItemIdObj)) {
                logger.error("FrontFassRobotExitTipsVega screenItemId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Object pinObj = binding.getVariable("pin");
            if (Objects.isNull(pinObj)) {
                logger.error("FrontFassRobotExitTipsVega pin is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Object clientTypeObj = binding.getVariable("clientType");
            if (Objects.isNull(clientTypeObj)) {
                logger.error("FrontFassRobotExitTipsVega clientTypeObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            //只有京东app弹出提示
            if (clientTypeObj.toString().equals("JDAPP")) {
                String exitTipsFlagKey = ChatbotCacheKeyConstants.CHATBOT_PAGE_EXIT_TIPFLAG_PREFIX + screenItemIdObj + "_" + pinObj;
                String exitTipsFlag = jimRedisService.get(exitTipsFlagKey);
                if (!"1".equals(exitTipsFlag)) {
                    //如果没有弹出过，则返回弹窗信息
                    long screenItemId = Long.parseLong(screenItemIdObj.toString());
                    if (alertConfigMap.containsKey(screenItemId) && textMap.containsKey(screenItemId)) {
                        Map alertConfig = alertConfigMap.get(screenItemId);
                        List<String> textList = textMap.get(screenItemId);
                        result.putAll(alertConfig);
                        Collections.shuffle(textList);
                        result.put("text", textList.get(0));
                        result.put("isShow", true);
                        //写入缓存，标记当天已弹出
                        Long cacheSeconds = TimeUtil.getSecondsLeftToSometimeInADay(0, 23, 59, 59);
                        jimRedisService.setEx(exitTipsFlagKey, "1", cacheSeconds, TimeUnit.SECONDS);
                    }
                }
            }
        } catch (Exception e) {
            boolean alarm = true;
            if (e instanceof BusinessException) {
                BusinessException be = (BusinessException) e;
                if (be.getErrorCode().getCode().equals(BusinessErrorCode.ILLEGAL_ARG_ERROR.getCode())
                        || !be.getErrorCode().getCode().equals(AppBusinessErrorCode.PARAM_INVALID.getCode())) {
                    alarm = false;
                }
            }
            logger.error("FrontFassRobotExitTipsVega#run error", e);
            if (alarm) {
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FRONTFASSROBOTEXITTIPSVEGA_ERROR, String.format("FrontFassRobotExitTipsVega error，logid:%s, error=%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            }
        }
        logger.info("FrontFassRobotExitTipsVega -> result:{}", JSON.toJSONString(result));
        return result;
    }
}
