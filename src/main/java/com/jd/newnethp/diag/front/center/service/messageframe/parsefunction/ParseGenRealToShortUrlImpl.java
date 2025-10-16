package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.service.ShortUrlService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 生成真实链接并转换为短链接[#GenRealToShortUrl{${landpage,venderId,object[]}}]
 *
 * @author chenweixu3
 * @date 2021-04-19 20:55Ven
 */
@Service("ParseFunction_GenRealToShortUrl")
public class ParseGenRealToShortUrlImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(ParseGenRealToShortUrlImpl.class);

    @Autowired
    private ShortUrlService shortUrlService;

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return  转义后的字符串
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.ParseGenRealToShortUrlImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = "";
        try {
            List<String> paramsList = Arrays.asList(param.split(","));
            if (paramsList.size() > 0) {
                result = shortUrlService.getShortUrl(shortUrlService.buildUrl(paramsList.get(0), Long.parseLong(paramsList.get(1)), paramsList.subList(2, paramsList.size())));
            }
        } catch (Exception e) {
            logger.error("ParseGenRealToShortUrlImpl#execute -> has error", e);
        }
        return result;
    }

}