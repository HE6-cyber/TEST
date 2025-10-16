package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 字符串截取[#SubString{x,0,3,3,...}]
 *
 * @author chenweixu3
 * @date 2021-09-26 14:16
 */
@Service("ParseFunction_SubString")
public class SubStringImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(SubStringImpl.class);

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.SubStringImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = StringUtil.EMPTY;
        try {
            List<String> paramsList = Arrays.asList(param.split(","));
            String str = paramsList.get(0);
            int start = Integer.parseInt(paramsList.get(1));
            int end = Integer.parseInt(paramsList.get(2));
            int over = Integer.parseInt(paramsList.get(3));
            String overStr = paramsList.get(4);
            if (StringUtil.isNotBlank(str)) {
                if (str.length() <= over) {
                    result = str;
                } else {
                    result = str.substring(start, end) + overStr;
                }
            }
        } catch (Exception e) {
            logger.error("SubStringImpl#execute -> has error", e);
        }
        return result;
    }

}