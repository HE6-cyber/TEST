package com.jd.newnethp.diag.front.center.service.messageframe.util;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * Class DateUtil
 *
 * @author jinxin25
 * @date 2019-10-09
 */
public class DateUtil extends com.jd.medicine.base.common.util.DateUtil {
    /**
     * 日志
     */
    private static Logger logger = LogUtil.getLogger(DateUtil.class);
    public static final String DEFAULT_PATTERN = "yyyy-MM-dd HH:mm:ss";
    //12小时制
    public static final String PATTERN_WEEK_NOON_HOUR_MINUTE  = "yyyy-MM-dd(E) a hh:mm";
    //24小时制
    public static final String PATTERN_WEEK_NOON_KK_MINUTE  = "yyyy-MM-dd(E) a kk:mm";
    /**
     * Method isBetween22PmAnd6AmNow returns the between22PmAnd6AmNow of this DateUtil object.
     * 判断当前时间是否是 晚10点到早9点
     *
     * @param date
     * @return the between22PmAnd6AmNow (type boolean) of this DateUtil object.
     */
    public static boolean isBetween22PmAnd6AmNow(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        if(hour >= 22 || hour <= 6) {
            return true;
        }
        return false;
    }

    public static boolean isBetween22PmAnd7AmNow(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        if(hour >= 22 || hour <= 7) {
            return true;
        }
        return false;
    }

    public static boolean isBetween23PmAnd7AmNow(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        if(hour >= 23 || hour <= 7) {
            return true;
        }
        return false;
    }


    public static Date parseDateWishDefault(final String str,Date defaultDate, final String... parsePatterns){
        try{
            return parseDate(str,parsePatterns);
        }catch (Exception e){
            logger.error("DateUtil 转化报错:{}",e.getMessage());
        }
        return defaultDate;
    }

    /**
     * 将入参时间（单位：分钟）转化为xx小时xx分钟
     * @param str
     * @return
     */
    public static String parseDateHourAndMinute(String str){
        try{
            String result = "";
            if (StringUtils.isNotBlank(str)) {
                Integer minute = Integer.valueOf(str);
                if (minute < 60) {
                    result = minute + "分钟";
                } else if (minute%60 == 0) {
                    result = minute/60 + "小时";
                } else {
                    result = minute/60 + "小时" + minute%60 + "分钟";
                }
            }
            return result;
        }catch (Exception e){
            logger.error("DateUtil -->parseDateHourAndMinute 转化报错:{}",e.getMessage());
        }
        return null;
    }
    /**
     * 根据给定的日期格式模式，将Date对象转换为字符串。
     *
     * @param date    需要转换的Date对象
     * @param pattern 日期格式模式，例如"yyyy-MM-dd HH:mm:ss"
     * @return 格式化后的日期字符串
     */
    public static String formatDate(Date date, String pattern) {
        if (date == null) {
            return null;
        }
        SimpleDateFormat formatter = new SimpleDateFormat(StringUtil.isBlank(pattern) ? DEFAULT_PATTERN : pattern);
        return formatter.format(date);
    }


}