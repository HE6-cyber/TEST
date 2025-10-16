package com.jd.newnethp.diag.front.center.service.doctor.domain;

import java.util.HashMap;
import java.util.Map;

public class WeekDescMapping {
    private static Map<Integer,String> weekDescMap;
    static {
        String[] weeks={"周一","周二","周三","周四","周五","周六","周日"};
        weekDescMap = new HashMap<>(weeks.length);
        int index=1;
        for (String week : weeks) {
            weekDescMap.put(index,week);
            index++;
        }
    }

    public static Map<Integer, String> getWeekDescMap() {
        return weekDescMap;
    }
}
