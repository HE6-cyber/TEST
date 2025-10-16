package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * url encode [#UrlEncode{xxx}]
 *
 * @author chenweixu3
 * @date 2021-11-11 15:16
 */
@Service("ParseFunction_UrlEncode")
public class UrlEncodeImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(UrlEncodeImpl.class);

    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return
     */
    @Override
    @JProfiler(jKey = "parsefunctionimpl.UrlEncodeImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = StringUtil.EMPTY;
        try {
            result = URLEncoder.encode(param, StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            logger.error("UrlEncodeImpl#execute -> has error", e);
        }
        return result;
    }

}