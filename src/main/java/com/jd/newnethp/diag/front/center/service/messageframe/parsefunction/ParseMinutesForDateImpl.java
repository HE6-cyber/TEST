package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 计算时间[#MinutesForDate{a,b}}]
 *
 * @author chenweixu3
 * @date 2021-04-23 20:55
 */
@Deprecated
@Service("ParseFunction_MinutesForDate")
public class ParseMinutesForDateImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(ParseMinutesForDateImpl.class);

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return  转义后的字符串
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.ParseMinutesForDateImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = "";
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            List<String> paramsList = Arrays.asList(param.split(","));
            if (paramsList.size() == 2) {
                Integer diagLimitTimes = Integer.parseInt(paramsList.get(0));
                Date appointmentTime = fmt.parse(paramsList.get(1));
                long diffTimeL = 0;
                long appointmentTimeL = appointmentTime.getTime();
                long nowTimeL = System.currentTimeMillis();
                if (appointmentTimeL > nowTimeL) {
                    diffTimeL = appointmentTimeL - nowTimeL;
                }
                Integer diffTimeI = new BigDecimal(diffTimeL / 1000 / 60).intValue();
                Integer days = (diagLimitTimes + diffTimeI) / (60 * 24);
                Integer hours = (diagLimitTimes + diffTimeI) % (60 * 24) / 60;
                if (days != 0) {
                    result = days + "天";
                }
                if (hours != 0) {
                    result = result + hours + "小时";
                }
            }
            return result;
         } catch (Exception e) {
            logger.error("ParseMinutesForDateImpl#execute -> has error", e);
        }
        return result;
    }

}