package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

/**
 * 生成短链接[#ContainsText{a,b}}]
 *
 * @author chenweixu3
 * @date 2021-04-23 20:55
 */
@Service("ParseFunction_ContainsText")
public class ParseContainsTextImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(ParseContainsTextImpl.class);

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return  转义后的字符串
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.ParseContainsTextImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = "false";
        try {
            String[] params = param.split(",");
            return Boolean.toString(params[0].contains(params[1]));
         } catch (Exception e) {
            logger.error("ParseContainsTextImpl#execute -> has error", e);
        }
        return result;
    }

}