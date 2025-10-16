package com.jd.newnethp.diag.front.center.service.patient.hall.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.reservation.center.export.outpatienthall.param.TimeSlotScheduleDoctorParam;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallScheduleTypeEnum;
import com.jd.newnethp.diag.front.center.service.patient.hall.HallGuidePadding;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorScheduleHallRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 专家号二级医生填充标题
 *
 * @author liujiangshan1
 * @date 2022-05-26 14:51
 */
@Component(SubTitlePersonCountPaddingImpl.COMPONENT_NAME)
@Slf4j
public class SubTitlePersonCountPaddingImpl implements HallGuidePadding {
    /**
     * 专家号时间数据bean
     */
    public static final String COMPONENT_NAME="personHallTitleData";

    @Autowired
    private DoctorScheduleHallRpc doctorScheduleHallRpc;

    @Override
    public List<String> padding(PatientHallBO.CardBO cardBO) {
        log.debug("SubTitlePersonCountPaddingImpl,开始处理cardBO:{}",cardBO);
        JSONObject paramObject=cardBO.getParam();
        JSONArray functionParam=paramObject.getJSONArray(COMPONENT_NAME);
        List<String> subList=functionParam.toJavaList(String.class);
        if(CollectionUtil.isEmpty(subList)){
            return null;
        }
        int count=doctorScheduleHallRpc.getActivityDoctorCount(buildParam());
        List<String> resultList= subList.stream().map(item->{
            if(item.contains("%s")){
                return String.format(item,count);
            }
            return item;
        }).collect(Collectors.toList());
        log.debug("SubTitlePersonCountPaddingImpl,处理结果:{}",resultList);
        return resultList;
    }

    public TimeSlotScheduleDoctorParam buildParam(){
        TimeSlotScheduleDoctorParam param=new TimeSlotScheduleDoctorParam();
        //查询最近七天的
        Date date=new Date();
        Date endDate= DateUtil.addDays(date,6);
        param.setTenantType(PatientHallAssembler.TEND_ID);
        param.setScheduleTimeStart(date);
        param.setScheduleTimeEnd(endDate);
        param.setScheduleTypeList(Arrays.asList(HallScheduleTypeEnum.NORMAL.getCode(),HallScheduleTypeEnum.PROFESSION.getCode(),HallScheduleTypeEnum.SPECIAL.getCode()));
        return param;
    }
}
