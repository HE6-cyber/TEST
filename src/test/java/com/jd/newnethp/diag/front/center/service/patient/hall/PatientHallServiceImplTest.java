package com.jd.newnethp.diag.front.center.service.patient.hall;

import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import org.junit.Test;

/**
 * @author wangmeng247
 * @date 2019/12/19 18:15:38
 */

public class PatientHallServiceImplTest {

    @Test
    public void getAntSkuInfoList() {

        //线上文案：可约xx  改为  最快YY可通话，关于“YY”的展示逻辑如下：
        //1）如果当天可约，且最近可约时间（通话的起始时间）减去  当前时间 小于等于 60分钟，YY的文案如：30分钟（向下取整）
        //2）如果当天可约，且最近可约时间（通话的起始时间）减去  当前时间 大于 60分钟，YY的文案如：1.2小时（保留一位小数，向下取一位小数）
        //3）如果第二天可约，YY的文案为：明天
        //4）如果第三天可约，YY的文案为：后天
        //5）如果第4-7天可约，展示为具体日期，YY的文案如：8月25日
        //yyyy-MM-dd HH:mm
        String earlyAvailableTimeString = "2022-09-01 10:00:00";
        String result = PatientHallAssembler.setEarlyAvailableTime(earlyAvailableTimeString);
        System.err.println(result);
    }

}