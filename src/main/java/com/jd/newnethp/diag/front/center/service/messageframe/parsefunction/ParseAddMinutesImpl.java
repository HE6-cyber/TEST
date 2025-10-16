package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 计算时间[#AddMinutes{a,b}}]
 *
 * @author chenweixu3
 * @date 2021-04-23 20:55
 */
@Deprecated
@Service("ParseFunction_AddMinutes")
public class ParseAddMinutesImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(ParseAddMinutesImpl.class);

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return  转义后的字符串
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.ParseAddMinutesImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = "";
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        try {
            List<String> paramsList = Arrays.asList(param.split(","));
            if (paramsList.size() == 2) {
                Date a = fmt.parse(paramsList.get(0));
                Integer b = Integer.parseInt(paramsList.get(1));
                result = fmt.format(DateUtil.addMinutes(a, b).getTime());
            }
            return result;
         } catch (Exception e) {
            logger.error("ParseMinutesForDateImpl#execute -> has error", e);
        }
        return result;
    }

}