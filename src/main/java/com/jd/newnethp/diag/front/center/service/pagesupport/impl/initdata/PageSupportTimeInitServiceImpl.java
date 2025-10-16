package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ButtonConstant;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DiagEnhanceParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 组装问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("pageSupportTimeInit")
public class PageSupportTimeInitServiceImpl implements PageSupportInitData {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PageSupportTimeInitServiceImpl.class);

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public void initData(PageSupportContext pageSupportContext) {

        String enhancingConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ENHANCINGCONFIG, "");
        logger.info("PageSupportDefaultTimeInitServiceImpl-->initData--> enhancingConfig:{}", enhancingConfig);

        //平均接诊时间
        Long averageResponseTime = 14400L;
        //退诊时间
        Long withdrawalTimeLong = 14400L;
        //接诊后回复患者 默认超时时长 30分钟(白天)
        Long answerTimeoutDay = 1800L;
        //接诊后回复患者 默认超时时长 40分钟(夜晚)
        Long answerTimeoutNight = 2400L;
        //计时开始时间
        String startTime = "7:00:00";
        //计时结束时间
        String endTime = "23:00:00";
        Long isAskTime=14400L;
        if (StringUtil.isNotEmpty(enhancingConfig)) {
            JSONObject jsonObjectEnhancingConfig = JsonUtil.parseObject(enhancingConfig);
            //取默认退诊时间 4小时
            withdrawalTimeLong = jsonObjectEnhancingConfig.getLong(DiagOrderConstants.WITHDRAWAL);
            averageResponseTime = jsonObjectEnhancingConfig.getLong(DiagOrderConstants.DEFAULTAVERAGERESPONSETIME);
            Long doctorAverageResponseTime = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_AVERAGE_RESPONSEZ_TIME, Long.class);
            if(doctorAverageResponseTime != null){
                //若医生平均接诊时间大于4小时  按4小时算
                if (doctorAverageResponseTime < averageResponseTime) {
                    averageResponseTime = doctorAverageResponseTime;
                }
            }
            answerTimeoutDay = jsonObjectEnhancingConfig.getLong("answerTimeoutDay");
            answerTimeoutNight = jsonObjectEnhancingConfig.getLong("answerTimeoutNight");
            startTime = jsonObjectEnhancingConfig.getString("startTime");
            endTime = jsonObjectEnhancingConfig.getString("endTime");
            isAskTime = jsonObjectEnhancingConfig.getLong(ButtonConstant.ISASKTIME);
            //为了便于测试和线上验证，添加了白名单，白名单里的医生平均接诊时间 退诊时间可以随意设置
            String userPinValue = jsonObjectEnhancingConfig.getString(pageSupportContext.getUserPin() + "");
            logger.info("PageSupportDefaultTimeInitServiceImpl-->initData--> userPinValue:{}", userPinValue);
            if (StringUtil.isNotEmpty(userPinValue)) {
                logger.info("PageSupportDefaultTimeInitServiceImpl-->initData-->test pin");
                averageResponseTime = jsonObjectEnhancingConfig.getLong( "averageResponseTimeTest");
                withdrawalTimeLong = jsonObjectEnhancingConfig.getLong("withdrawalTimeTest");
                answerTimeoutDay = jsonObjectEnhancingConfig.getLong("answerTimeoutDayTest");
                answerTimeoutNight = jsonObjectEnhancingConfig.getLong("answerTimeoutNightTest");
                startTime = jsonObjectEnhancingConfig.getString("startTimeTest");
                endTime = jsonObjectEnhancingConfig.getString("endTimeTest");
                isAskTime = jsonObjectEnhancingConfig.getLong(ButtonConstant.ISASKTIMETEST);
            }
        }
        JSONObject pageSupportComponentConfig = pageSupportContext.getPageSupportComponentConfig();
        JSONObject pageIdConfig = pageSupportContext.getPageSupportCoreConfig();
        JSONArray componentIdList = pageIdConfig.getJSONArray(PageSupportConstant.PAGE_CORE_COMPONENT_IDS);
        for (Object componentId : componentIdList) {
            JSONObject component = pageSupportComponentConfig.getJSONObject(componentId.toString());
            if(component == null){
                continue;
            }
            String id = component.getString("id");
            buildTime(id, pageSupportContext, averageResponseTime, withdrawalTimeLong, answerTimeoutDay, answerTimeoutNight);
        }
        boolean isDay = true;
        try {
            isDay = TimeUtil.whetherInDefineTime(DateUtil.getTime(), startTime, endTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
        DiagEnhanceParam param=new DiagEnhanceParam();
        param.setAverageResponseTime(averageResponseTime);
        param.setWithdrawalTimeLong(withdrawalTimeLong);
        param.setAnswerTimeoutDay(answerTimeoutDay);
        param.setAnswerTimeoutNight(answerTimeoutNight);
        param.setStartTime(startTime);
        param.setEndTime(endTime);
        param.setIsAskTime(isAskTime);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_IS_DAY, isDay);
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DIAG_ENHANCE_PARAM, param);
    }

    /**
     * 计算时间差
     * @param dimensionTime
     * @param compareTime
     * @return
     */
    private Long getCountdownTime(Date dimensionTime, Long compareTime){
        try {
            Long betweenDate = TimeUtil.timeDifferce(dimensionTime);
            if (compareTime > betweenDate) {
                return compareTime - betweenDate;
            } else {
                return 0L;
            }
        } catch (Exception e) {
            return 0L;
        }
    }

    /**
     * 拼接个性化东西
     * @param id
     * @param pageSupportContext
     * @param averageResponseTime
     * @param withdrawalTimeLong
     * @param answerTimeoutDay
     * @param answerTimeoutNight
     */
    private void buildTime(String id, PageSupportContext pageSupportContext, Long averageResponseTime
            , Long withdrawalTimeLong, Long answerTimeoutDay, Long answerTimeoutNight){
        DiagInfoDTO diagInfoDTO = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO, DiagInfoDTO.class);
        if(id.equals("button-10001")){
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_TIMEOUT_THRESHOLD, averageResponseTime);
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_COUNTDOWN + "_" + id, getCountdownTime(diagInfoDTO.getPayTime(), averageResponseTime));
        }
        if(id.equals("button-10002")){
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_TIMEOUT_THRESHOLD, withdrawalTimeLong);
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_COUNTDOWN + "_" + id, getCountdownTime(diagInfoDTO.getPayTime(), withdrawalTimeLong));
        }
        if(id.equals("button-10003")){
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_TIMEOUT_THRESHOLD, answerTimeoutDay);
            Long currentTime = pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_CURRENT_TIME, Long.class);
            if(currentTime == null){
                currentTime = new Date().getTime();
            }
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_COUNTDOWN + "_" + id, getCountdownTime(new Date(currentTime), answerTimeoutDay));
        }
//        if(id.equals("button-10007")){
//            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_TIMEOUT_THRESHOLD, withdrawalTimeLong);
//            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_COUNTDOWN + "_" + id, getCountdownTime(diagInfoDTO.getPayTime(), withdrawalTimeLong));
//        }
    }
}
