package com.jd.newnethp.diag.front.center.service.doctor.domain;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.yellowpagesdoctor.TypeDescDTO;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 当天时间段描述信息
 */
public class CurrentDayPeriodMapping {
    /**
     * 初始化当天的时间段
     */
    private final static List<TypeDescDTO> currentDayPeriodList=new ArrayList<>(3);
    private final static List<TypeDescDTO> weekDescList=new ArrayList<>(7);
    static {
        TypeDescDTO morning=new TypeDescDTO();
        morning.setType(1);
        morning.setDesc("上午");
        TypeDescDTO afternoon=new TypeDescDTO();
        afternoon.setType(2);
        afternoon.setDesc("下午");
        TypeDescDTO evening=new TypeDescDTO();
        evening.setType(1);
        evening.setDesc("晚上");
        currentDayPeriodList.add(morning);
        currentDayPeriodList.add(afternoon);
        currentDayPeriodList.add(evening);
        String[] weeks={"周一","周二","周三","周四","周五","周六","周日"};
        int index=1;
        for (String week : weeks) {
            TypeDescDTO typeDescDTO=new TypeDescDTO();
            typeDescDTO.setType(index);
            typeDescDTO.setDesc(week);
            weekDescList.add(typeDescDTO);
            index++;
        }
    }

    /**
     * 获取当天时间周期
     * @return
     */
    public static List<TypeDescDTO> getCurrentDayPeriodList() {
        return currentDayPeriodList;
    }

    public static List<TypeDescDTO> getWeekDescList() {
        return weekDescList;
    }
}
