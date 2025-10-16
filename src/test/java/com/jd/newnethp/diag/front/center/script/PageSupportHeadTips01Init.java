package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ConfigConstants;
import com.jd.newnethp.diag.front.center.common.utils.TimeOutUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DiagEnhanceParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.Objects;

/**
 * 待接诊页面的倒计时展示
 */
public class PageSupportHeadTips01Init extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());
    @Override
    public Object run(Binding binding) {
        Object paramObj = binding.getVariable("param");
        logger.info("DoctorFollowExport.isRead->run|:body:{}", paramObj);
        if(Objects.isNull(paramObj)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        JSONObject param = JsonUtil.parseObject(JsonUtil.toJSONString(paramObj));
        if(Objects.isNull(param)){
            return null;
        }
        JSONObject contextParam = param.getJSONObject("contextParam");
        if(Objects.isNull(contextParam)){
            return null;
        }
        JSONObject diagInfoJson = contextParam.getJSONObject("diagInfo");
        if(Objects.isNull(diagInfoJson)){
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        DiagInfoDTO diagInfo = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);
        String text = "";
        if((Objects.equals(diagInfo.getDiagType(), 30000) || Objects.equals(diagInfo.getDiagType(), 20000))
                && diagInfo.getInnerBusinessDataInfo() != null && diagInfo.getInnerBusinessDataInfo().getTelephoneServiceLength() != null){
            Integer time = 15;
            if(diagInfo.getInnerBusinessDataInfo() != null && diagInfo.getInnerBusinessDataInfo().getTelephoneServiceLength() != null){
                time = diagInfo.getInnerBusinessDataInfo().getTelephoneServiceLength()/60;
            }
            Date appointmentTime = diagInfo.getAppointmentTime();
            String appointmentTimeText = DateUtil.formatDate(appointmentTime, "yyyy-MM-dd HH:mm") +
                    "-" + DateUtil.formatDate(TimeUtil.addMinute(appointmentTime, time),"HH:mm");
            text = "预约时间："+ appointmentTimeText +"，超时未接将退款";
        }
        if((Objects.equals(diagInfo.getDiagType(), 10013) || Objects.equals(diagInfo.getDiagType(), 10000) || Objects.equals(diagInfo.getDiagType(), 10008) || Objects.equals(diagInfo.getDiagType(), 10030)) && Objects.equals(diagInfo.getDiagnoseStatus(), 1)
                && Objects.equals(diagInfo.getPayStatus(), 82)
                && !Objects.equals(diagInfo.getCancelStatus(), 41)
                && !Objects.equals(diagInfo.getCancelStatus(), 42)){

            String msg00 = null;
            Long averageResponseTime = null;
            String msg02 = null;
            Integer professionType = 1;
            String doctorBaseInfoStr = contextParam.getString("doctorBaseInfoClientDTO");
            if (doctorBaseInfoStr != null){
                DoctorBaseInfoClientDTO doctorBaseInfo = JsonUtil.parseObject(doctorBaseInfoStr, DoctorBaseInfoClientDTO.class);
                msg00 = doctorBaseInfo.getProfessionTypeName();
                msg02 = doctorBaseInfo.getProfessionType() == 1 ? "接诊" : "接单";
                professionType = doctorBaseInfo.getProfessionType();
            }

            String diagEnhanceParamStr = contextParam.getString("diagEnhanceParam");
            if (diagEnhanceParamStr != null){
                DiagEnhanceParam diagEnhanceParam = JsonUtil.parseObject(diagEnhanceParamStr, DiagEnhanceParam.class);
                averageResponseTime = diagEnhanceParam.getAverageResponseTime();
            }
            long timeout = TimeOutUtil.calPastMinSecond(diagInfo.getPayTime(), ConfigConstants.MAX_WATING_DAY) * 1000;
            logger.info("PageSupportHeadTips01Init -> run, msg00={}, averageResponseTime={}, msg02={}", msg00,averageResponseTime,msg02);
            if (StringUtil.isNotBlank(msg00) && StringUtil.isNotBlank(msg02) && averageResponseTime != null){
                //已提醒{0}，预计将在{1}内{2}  headTips-10001
                text = String.format("已提醒%s，预计将在countdown内%s", msg00 , msg02);
                timeout = averageResponseTime * 1000;
            } else {
                text = "剩countdown时间，超时自动退款";
            }
            if(Objects.equals(diagInfo.getDiagType(), 10013) || Objects.equals(diagInfo.getDiagType(), 10000)){
                text = String.format("已提醒%s，请您耐心等待医生接诊", msg00);
                if(!Objects.equals(professionType, 1)){
                    text = String.format("已提醒%s，请您耐心等待", msg00);
                }
            }

            //计算待接诊等待时间, 最大等待时间3天
            jsonObject.put("PageSupportHeadTips01Init_countdown", timeout);
        }
        if(StringUtil.isNotBlank(text)) {
            jsonObject.put("PageSupportHeadTips01Init_headTipsText", text);
        }
        return jsonObject;
    }
}
