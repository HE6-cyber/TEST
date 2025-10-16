package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 计算时间[#AddSecondsFormat{a,b,c}}] 并格式化输出
 *  * a 时间 b 增加的秒数，c 格式化输出的时间
 *
 * @author chailin6
 * @date 2023-05-08 11:07
 */
@Service("ParseFunction_AddSecondsFormat")
public class ParseAddSecondsFormatImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(ParseAddSecondsFormatImpl.class);

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunction.ParseAddSecondsFormatImpl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = "";
        try {
            logger.info("ParseAddMinutesFormatImpl,param:{}", param);
            String[] paramsList = param.split(",");
            logger.debug("ParseAddMinutesFormatImpl,array:{}", paramsList);
            if (Objects.nonNull(paramsList) && paramsList.length == 3) {
                LocalDateTime dateTime = TimeUtil.parseCustom(paramsList[0], TimeUtil.DEFAULT_PATTERN);
                long addSeconds = Long.parseLong(paramsList[1]);
                LocalDateTime dateTime1=dateTime.plusSeconds(addSeconds);
                return TimeUtil.formatCustom(dateTime1, paramsList[2]);
            }
            return result;
        } catch (Exception e) {
            logger.error("ParseMinutesForDateImpl#execute -> has error", e);
        }
        return result;
    }
}
