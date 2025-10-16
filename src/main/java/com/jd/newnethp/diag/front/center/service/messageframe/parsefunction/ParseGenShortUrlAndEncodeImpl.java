package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.service.ShortUrlService;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 生成短链接[#GenShortGenShortUrlAndEncoding{${realUrl},${suffixUrlToBeEncode}}]
 *
 * @author chailin6
 * @date 2023-05-19 11:26
 */
@Service("ParseFunction_GenShortUrlAndEncoding")
public class ParseGenShortUrlAndEncodeImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(ParseGenShortUrlAndEncodeImpl.class);

    @Autowired
    private ShortUrlService shortUrlService;

    @Override
    public String execute(String param, String paramMap) {
        String result = "";
        try {
            String[] params = param.split(",");
            if (params.length != 2) {
                return result;
            }
            String url = params[0] + URLEncoder.encode(params[1], StandardCharsets.UTF_8.name());
            if (StringUtil.isNotBlank(url)) {
                result = shortUrlService.getShortUrl(url);
            }
        } catch (Exception e) {
            logger.error("ParseGenShortUrlImpl#execute -> has error", e);
            UmpUtil.getInstance().businessAlarm(UmpKeyConstant.PARSE_GEN_SHORT_URL_AND_ENCODE_IMPL, System.currentTimeMillis(), "短链拼接与解析异常");
        }
        // 为了让短链后的文字不被识别为链接本身, 放一个空格
        return result + " ";
    }
}

