package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期格式化[#DateFormat{${diagInfo.appointmentTime},yyyy-MM-dd}]
 *
 * @author chenweixu3
 * @date 2021-04-19 20:55
 */
@Deprecated
@Service("ParseFunction_DateFormat")
public class ParseDateFormatImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(ParseDateFormatImpl.class);

    /**
     * @param param    入参
     * @param paramMap 扩展参数
     * @return 转义后的字符串
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.ParseDateFormatImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = "";
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            String[] params = param.split(",");
            Date date = fmt.parse(params[0]);
            String format = params[1];
            if (StringUtil.isNotBlank(format)) {
                result = DateUtil.formatDate(date, format);
            }
        } catch (Exception e) {
            logger.error("ParseDateFormatImpl#execute -> has error", e);
        }
        return result;
    }

}