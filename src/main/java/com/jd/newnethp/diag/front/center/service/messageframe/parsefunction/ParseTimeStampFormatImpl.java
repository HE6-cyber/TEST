package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;

/**
 * 时间戳(毫秒)格式化输出 [#TimeStampFormat{a,c}}]
 * a 时间戳，c 格式化输出的时间
 * @author liujiangshan
 * @date 2021-04-23 20:55
 */
@Service("ParseFunction_TimeStampFormat")
public class ParseTimeStampFormatImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(ParseTimeStampFormatImpl.class);

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return  转义后的字符串
     */
    @Override
    public String execute(String param, String paramMap) {
        String result = "";
        try {
             String[] paramsList =param.split(",");
            if (paramsList!=null && paramsList.length == 2) {
                Date date=new Date(Long.valueOf(paramsList[0]));
                return DateUtil.formatDate(date,paramsList[1]);
            }
            logger.info("ParseTimeStampFormatImpl,param:{},result:{}",param,result);
            return result;
         } catch (Exception e) {
            logger.error("ParseTimeStampFormatImpl#execute -> has error", e);
        }
        return result;
    }

}