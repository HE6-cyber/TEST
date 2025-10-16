package com.jd.newnethp.diag.front.center.service.patient.hall.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.reservation.center.export.outpatienthall.param.TimeSlotScheduleDoctorParam;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallScheduleTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallTimeSlotEnum;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.patient.hall.HallGuidePadding;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorScheduleHallRpc;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 请填写类的描述
 *  dataType":1  今天 当前时刻
 *  dataType":2  明天
 *  dataType":3 今天所有
 * {"timeDu":"08:00:00-22:00:00","subTitle":"当前${commonCount}名三甲医生在线","dataType":1},
 *{"timeDu":"22:00:00-23:59:59","subTitle":"明日将有${commonCount}名医生在线坐诊","dataType":2},
 * {"timeDu":"00:00:00-08:00:00","subTitle":"今日将有${commonCount}名医生在线坐诊","dataType":3}
 * @author liujiangshan1
 * @date 2022-05-26 14:51
 */
@Component(SubTitleTimePaddingImpl.COMPONENT_NAME)
@Slf4j
public class SubTitleTimePaddingImpl implements HallGuidePadding {

    /**
     * 时间格式
     */
    public static final String TIME_FORMAT_STR="HH:mm:ss";
    /**
     * 普通号时间数据bean
     */
    public static final String COMPONENT_NAME="timeRuleHallTitleData";

    @Autowired
    private DoctorScheduleHallRpc doctorScheduleHallRpc;



    @Override
    public  List<String> padding(PatientHallBO.CardBO cardBO) {
        log.debug("SubTitleTimePaddingImpl,开始处理cardBO:{}",cardBO);
        JSONObject paramObject=cardBO.getParam();
        if(paramObject == null){
            return null;
        }
        JSONArray jsonArray=paramObject.getJSONArray(COMPONENT_NAME);
        List<ParamItem> paramItemList=jsonArray.toJavaList(ParamItem.class);
        //符合当前时间段的数据
        ParamItem currentParamItem=null;
        LocalTime currentTime=LocalTime.now();
        for(ParamItem item:paramItemList){
            List<LocalTime> itemList=TimeUtil.parseTimeArr(item.getTimeDu(),TIME_FORMAT_STR);
            if(CollectionUtil.isEmpty(itemList) || itemList.size()!=2){
                continue;
            }
            if(currentTime.compareTo(itemList.get(0))>=0 && currentTime.compareTo(itemList.get(1))<=0){
                currentParamItem=item;
                break;
            }
        }
        //没有找到符合条件数据
        if(currentParamItem == null || CollectionUtil.isEmpty(currentParamItem.getSubTitle())){
            return null;
        }
        TimeSlotScheduleDoctorParam param=buildParam(currentParamItem);
        int count= param==null?0:doctorScheduleHallRpc.getActivityDoctorCount(param);
        List<String> resultList= currentParamItem.getSubTitle().stream().map(item->{
            if(item.contains("%s")){
                return String.format(item,count);
            }
            return item;
        }).collect(Collectors.toList());
        log.debug("SubTitlePersonCountPaddingImpl,处理结果:{}",resultList);
        return resultList;
    }


    public TimeSlotScheduleDoctorParam buildParam(ParamItem paramItem){
        Date  startDate=null;
        Date  endDate=null;
        Integer timeSlotType=null;
        // *  dataType":1  今天 当前时刻 ,dataType":2  明天, dataType":3 今天所有
        switch (paramItem.getDataType()){
            case 1:{
                startDate=new Date();
                endDate=startDate;
                timeSlotType=HallTimeSlotEnum.getSlotCodeByTime(LocalTime.now());
                //如果没匹配到时间段就不查了
                if(timeSlotType  == null){
                    return null;
                }
                break;
            }
            case 2:{
                startDate=DateUtil.addDays(new Date(),1);
                endDate=startDate;
                break;
            }
            case 3:{
                startDate=new Date();
                endDate=startDate;
            }
        }
        TimeSlotScheduleDoctorParam param=new TimeSlotScheduleDoctorParam();
        //查询最近七天的
        param.setTenantType(PatientHallAssembler.TEND_ID);
        param.setScheduleTimeStart(startDate);
        param.setScheduleTimeEnd(endDate);
        param.setTimeSlotType(timeSlotType);
        param.setScheduleTypeList(Arrays.asList(HallScheduleTypeEnum.NORMAL_TEXT.getCode()));
        return param;
    }


    @Data
    public static class ParamItem{
        /**
         * 时间段
         */
        private String timeDu;

        /**
         * 二级标题
         */
        private List<String> subTitle;

        /**
         * 数据类型
         */
        private Integer dataType;
    }
}
