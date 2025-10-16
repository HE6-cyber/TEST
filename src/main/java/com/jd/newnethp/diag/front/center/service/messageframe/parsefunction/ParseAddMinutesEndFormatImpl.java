package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 计算时间[#AddMinutes{a,b,c}}] 并格式化输出
 * a 时间 b 增加的分钟数 ，c 格式化输出的时间,第二天
 *
 * @author buming
 * @date 2023-06-1 20:55
 */
@Service("ParseFunction_AddMinutesEndFormat")
public class ParseAddMinutesEndFormatImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(ParseAddMinutesEndFormatImpl.class);

    /**
     * @param param    入参
     * @param paramMap 扩展参数
     * @return 转义后的字符串
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.ParseAddMinutesEndFormatImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = "";
        try {
            logger.info("ParseAddMinutesEndFormatImpl,param:{}", param);
            String[] paramsList = param.split(",");
            logger.debug("ParseAddMinutesEndFormatImpl,array:{}", paramsList);
            if (paramsList != null && paramsList.length == 3) {
                LocalDateTime dateTime = TimeUtil.parseCustom(paramsList[0], TimeUtil.DEFAULT_PATTERN);
                long addMinitue = Long.parseLong(paramsList[1]) + 1440;
                LocalDateTime dateTime1=dateTime.plusMinutes(addMinitue);
                return TimeUtil.formatCustom(dateTime1, paramsList[2]);
            }
            return result;
        } catch (Exception e) {
            logger.error("ParseAddMinutesEndFormatImpl#execute -> has error", e);
        }
        return result;
    }

}