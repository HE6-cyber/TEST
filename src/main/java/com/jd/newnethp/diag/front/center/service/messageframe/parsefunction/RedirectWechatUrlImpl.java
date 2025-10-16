package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.service.ShortUrlService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.apache.logging.log4j.util.Strings;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * 生成微信跳转url（#RedirectWechatUrl{/pages/login/wv-common/wv-common?h5_url=,IM_WITHOUT_DIAG,${diagInfo.venderId},${latestPatientRelation.relationId}}）
 *
 * @author liujiangshan
 * @date 2021-07-02 16:40
 */
@Service("ParseFunction_RedirectWechatUrl")
public class RedirectWechatUrlImpl implements ParseFunction {

    /**
     * 迁移自消息的服务
     */
    @Autowired
    private ShortUrlService shortUrlService;
    /**
     * 参数分隔符
     */
    public static final String FUNC_PATAM_SPLIT_SYMBOL=",";

    /**
     * logger
     */
    private static final Logger logger = LogUtil.getLogger(RedirectWechatUrlImpl.class);
    /**
     *
     * @param param    入参
     * @param paramMap 扩展参数
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.messageframe.parsefunctionimpl.RedirectWechatUrlImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = Strings.EMPTY;
        try {
            String[] paramsArr=param.split(FUNC_PATAM_SPLIT_SYMBOL);
            //前缀拼接,landPage，vernderId,params,最终url：/pages/login/wv-common/wv-common?h5_url=${encodeURIComponent( URL )}
            if (paramsArr!=null&&paramsArr.length>=3) {
                String[] paramsSubArr=paramsArr.length==3?new String[]{}:Arrays.copyOfRange(paramsArr,3,paramsArr.length);
                String paramUrl=shortUrlService.buildUrl(paramsArr[1],Long.parseLong(paramsArr[2]),paramsSubArr);
                result=paramsArr[0]+ URLEncoder.encode(paramUrl, StandardCharsets.UTF_8.name());
            }
        } catch (Exception e) {
            logger.error("RedirectWechatUrlImpl#execute -> has error", e);
        }
        logger.info("RedirectWechatUrlImpl#execute,返回的url:{}",result);
        return result;
    }


}