package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 问诊单完成事件push消息businessId生成{示例：#BuildDiagFinishPushBID{${diagInfo.userPin}}}
 * 入参时间为毫秒数
 *
 * @author chenweixu3
 * @date 2021-04-15 15:55
 */
@Service("ParseFunction_BuildDiagFinishPushBID")
public class ParseFunctionBuildDiagFinishPushBIDImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(ParseFunctionBuildDiagFinishPushBIDImpl.class);

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return  转义后的字符串
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.ParseFunctionBuildDiagFinishPushBIDImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = "";
        try {
            Date d = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("MMddHHmmss");
            String dateNowStr = sdf.format(d);
            String businessId = param + "_" + dateNowStr;
            result = businessId.length() > 15 ? businessId.substring(0, 15) : businessId;
        } catch (Exception e) {
            logger.error("ParseFunctionBuildDiagFinishPushBIDImpl#execute -> has error", e);
        }
        return result;
    }

}