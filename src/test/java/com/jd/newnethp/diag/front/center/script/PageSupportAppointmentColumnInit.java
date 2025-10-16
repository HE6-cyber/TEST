package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.Date;
import java.util.Objects;

public class PageSupportAppointmentColumnInit extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private VegaService vegaService;
    @Override
    public Object run(Binding binding) {
        Object paramObj = binding.getVariable("param");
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
        DiagInfoDTO diagInfo = JsonUtil.parseObject(contextParam.getString("diagInfo"), DiagInfoDTO.class);
        if(!Objects.equals(diagInfo.getDiagType(), 30000) && !Objects.equals(diagInfo.getDiagType(), 20000)){
            return null;
        }

        //因为电话问诊修改预约时间进行了整体改造，所有只有新单才走新逻辑，所以当非新单时直接返回空，businessGraySign倒数第二位是1表明为新单
        String businessGraySign = diagInfo.getInnerBusinessDataInfo().getBusinessGraySign();
        boolean oldPhone = StringUtil.isBlank(businessGraySign) || businessGraySign.length() < 2 || !Objects.equals(businessGraySign.substring(businessGraySign.length() - 2, businessGraySign.length() - 1), "1");
        if (oldPhone && !getMeetingMode(diagInfo)){
            logger.info("PageSupportAppointmentColumnInit.return null");
            return null;
        }
        Integer businessScene =  0;
        if (diagInfo.getInnerBusinessDataInfo() != null) {
            businessScene = diagInfo.getInnerBusinessDataInfo().getBusinessScene();
        }
        long currentTimeMillis = System.currentTimeMillis();
        String appointmentTimeText = "";
        Integer time = 15;
        if(Objects.equals(diagInfo.getDiagType(), 30000) || Objects.equals(diagInfo.getDiagType(), 20000)){
            if(diagInfo.getInnerBusinessDataInfo() != null && diagInfo.getInnerBusinessDataInfo().getTelephoneServiceLength() != null){
                time = diagInfo.getInnerBusinessDataInfo().getTelephoneServiceLength()/60;
            }
            Date appointmentTime = diagInfo.getAppointmentTime();
            appointmentTimeText = DateUtil.formatDate(appointmentTime, "yyyy-MM-dd HH:mm") + "-" + DateUtil.formatDate(TimeUtil.addMinute(appointmentTime, time),"HH:mm");
            if(Arrays.asList(69, 320, 499, 507).contains(businessScene)) {
                if (time <= 5) {
                    appointmentTimeText = DateUtil.formatDate(appointmentTime, "yyyy-MM-dd HH:mm") + "开始，预计持续" + time + "分钟";
                } else {
                    appointmentTimeText = DateUtil.formatDate(appointmentTime, "yyyy-MM-dd HH:mm") + "开始，预计持续" + (time - 5) + "-" + time + "分钟";

                }
            }
        }
        Integer joinMeetingStatus = null;
        String joinMeetingRemindInfo = "";
        String joinMeetingRemindColor = "rgba(255,138,0,1)";

        //mobileStatus value:1代表无效接通;2代表有效接通,3代表未接通,map里修改预约时间相关状态的key为:appointTimeChange value:1代表申请中 2代表已确认
        //还没到预约时间
        if(diagInfo.getAppointmentTime().getTime() > currentTimeMillis){
            //视频会议模式-即将开始，预约时间前5分钟-预约开始
            Date beforeFiveMin = DateUtil.addMinutes(new Date(), 5);
            if (Objects.equals(diagInfo.getDiagType(), 20000) && beforeFiveMin.getTime() >= diagInfo.getAppointmentTime().getTime() && getMeetingMode(diagInfo)){
                joinMeetingStatus = 1;
                joinMeetingRemindInfo = "如遇未接通、异常中断等，可进入重新连线";
            }
        }

        //到达预约时间内
        if(diagInfo.getAppointmentTime().getTime() <= currentTimeMillis){
            //视频会议模式
            if (Objects.equals(diagInfo.getDiagType(), 20000) && getMeetingMode(diagInfo)){
                //预约时间内
                Date endDate = DateUtil.addMinutes(diagInfo.getAppointmentTime(), time);
                if (endDate.getTime() >= System.currentTimeMillis()){
                    logger.info("PageSupportAppointmentColumnInit -> getAppointmentInfoDTO 视频-预约时间内, getAppointmentTime={},endDate={}", diagInfo.getAppointmentTime(),endDate);
                    //连线中，预约时间内，没有通话、已存在双方都接通的通话但不存在通话时长>2min的通话、或者预约时间内已存在双方都接通的通话但均为意外中断的视频，这几种情况都展示“连线中”
                    joinMeetingStatus = 1;
                    joinMeetingRemindInfo = "如遇未接通、异常中断等，可进入重新连线";
                }
            }
        }
        JSONObject jsonObject = new JSONObject();
        JSONObject init = new JSONObject();
        if(StringUtil.isNotBlank(appointmentTimeText)) {
            init.put("appointmentTimeText", appointmentTimeText);
        }
        if(Objects.equals(diagInfo.getDiagType(), 30000)){
            init.put("title", "电话服务");
            init.put("appointmentPhone", MaskUtil.maskMobile(diagInfo.getAppointmentPhone()));
        }
        if(Objects.equals(diagInfo.getDiagType(), 20000)){
            init.put("title", "视频服务");
            init.put("joinMeetingRemindInfo", joinMeetingRemindInfo);
            init.put("joinMeetingRemindColor", joinMeetingRemindColor);
            init.put("joinMeetingStatus", joinMeetingStatus);
        }
        jsonObject.put("PageSupportAppointmentColumnInit", init);
        return jsonObject;
    }

    /**
     * 获取问诊单上视频会议标记
     */
    private boolean getMeetingMode(DiagInfoDTO diagInfo){
        JSONObject businessDataJson = JsonUtil.parseObject(diagInfo.getBusinessData());
        if (businessDataJson == null){
            return false;
        }
        JSONObject orderTagsJsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(businessDataJson.get("orderTags")));
        if (orderTagsJsonObject == null){
            return false;
        }
        if ("1".equals(orderTagsJsonObject.getString("meetingMode"))){
            return true;
        }
        return false;
    }
}
