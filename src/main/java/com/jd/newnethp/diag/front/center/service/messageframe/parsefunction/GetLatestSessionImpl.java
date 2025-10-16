package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
//import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

/**
 * 将上下文中diagReplyFastDiagMsgLatestSession返回[#GetLatestSession{}]
 *
 * @author chenweixu3
 * @date 2021-11-18 10:25
 */
@Service("ParseFunction_GetLatestSession")
public class GetLatestSessionImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(GetLatestSessionImpl.class);

//    private static final String CUSTOM_JSON_DATA = "customJsonData";
    private static final String LATEST_SESSION = "diagReplyFastDiagMsgLatestSession";

    @Override
    @JProfiler(jKey = "parsefunction.TransferMarksImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        try {
            JSONObject jsonObject = JSONObject.parseObject(paramMap);
            logger.info("TransferMarksImpl#execute -> jsonObject={}", jsonObject.toJSONString());
            String latestSession = jsonObject.getString(LATEST_SESSION);
            logger.info("TransferMarksImpl#execute -> latestSession={}", latestSession);
            if (StringUtil.isNotBlank(latestSession)) {
                return latestSession;
            }
//            if (StringUtil.isNotBlank(latestSession)) {
//                if (latestSession.contains(CUSTOM_JSON_DATA)) {
//                    String[] msgArray = latestSession.split(CUSTOM_JSON_DATA);
//                    StringBuilder sb = new StringBuilder();
//                    for (int i = 0; i < msgArray.length; i++) {
//                        if (i == 0) {
//                            sb.append(msgArray[i]);
//                        } else {
//                            String s1 = msgArray[i];
//                            String s2 = s1.substring(3, s1.indexOf("}") + 1);
//                            String s3 = JsonUtil.toJSONString(s2);
//                            String rep = s1.replace(s2, s3.substring(1, s3.length() - 1));
//                            sb.append(CUSTOM_JSON_DATA);
//                            sb.append(rep);
//                        }
//                    }
//                    logger.info("ransferMarksImpl#execute -> sb.toString():{}", sb.toString());
//                    return sb.toString();
//                } else {
//                    logger.info("TransferMarksImpl#execute -> don't have customerJsonData, return latestSession={}", latestSession);
//                    return latestSession;
//                }
//            }
        } catch (Exception e) {
           logger.error("TransferMarksImpl#execute -> has error", e);
        }
        logger.info("TransferMarksImpl#execute -> error or don't have latestSession, return null");
        return null;
    }

}