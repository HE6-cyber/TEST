package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

/**
 * 当前时间加上入参时间{示例：#NowTimePlusTime{1000}}
 * 入参时间为毫秒数
 *
 * @author chenweixu3
 * @date 2021-04-15 15:55
 */
@Service("ParseFunction_NowTimePlusTime")
public class ParseFunctionNowTimePlusTimeImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(ParseFunctionNowTimePlusTimeImpl.class);

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return  转义后的字符串
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.ParseFunctionNowTimePlusTimeImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = "";
        try {
            long plusTime = Long.parseLong(param);
            result = String.valueOf(System.currentTimeMillis() + plusTime);
        } catch (Exception e) {
            logger.error("ParseFunctionNowTimePlusTimeImpl#execute -> has error", e);
        }
        return result;
    }

}