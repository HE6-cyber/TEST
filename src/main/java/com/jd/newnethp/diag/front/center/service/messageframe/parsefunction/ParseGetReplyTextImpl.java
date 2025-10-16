package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

/**
 * 生成短链接[#GetReplyText{${diagInfoDTO.getDiagLimitTimes()}}]
 *
 * @author chenweixu3
 * @date 2021-04-23 20:55
 */
@Service("ParseFunction_GetReplyText")
public class ParseGetReplyTextImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(ParseGetReplyTextImpl.class);

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return  转义后的字符串
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.ParseGetReplyTextImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = "";
        try {
            int diagLimitTimes = Integer.parseInt(param);
            if (diagLimitTimes < 60) {
                result = "本次问诊可持续30分钟";
            } else {
                int divisor = diagLimitTimes / 60;
                int remain = diagLimitTimes % 60;
                result = remain == 0 ? String.format("本次问诊可持续%s小时", divisor) : String.format("本次问诊可持续%s小时%s分钟", divisor, remain);
            }
        } catch (Exception e) {
            logger.error("ParseGetReplyTextImpl#execute -> has error", e);
        }
        return result;
    }

}