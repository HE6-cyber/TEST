package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 当前时间 格式化
 * 入参时间 时间格式参数
 *
 * @author chenweixu3
 * @date 2021-04-15 15:55
 */
@Service("ParseFunction_NowTimeFormat")
public class ParseFunctionNowTimeFormatImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(ParseFunctionNowTimeFormatImpl.class);

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return  转义后的字符串
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.ParseFunctionNowTimeFormatImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        logger.debug("ParseFunction_NowTimeFormat-->param:{},paramMap:{}",param,paramMap);
        String result = "";
        try {
           return DateUtil.formatDate(new Date(), param);
        } catch (Exception e) {
            logger.error("ParseFunctionNowTimePlusTimeImpl#execute -> has error", e);
        }
        return result;
    }

}