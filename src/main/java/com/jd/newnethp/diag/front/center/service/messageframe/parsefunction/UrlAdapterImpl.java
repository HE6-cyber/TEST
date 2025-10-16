package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.service.ShortUrlService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@Service("ParseFunction_UrlAdapter")
public class UrlAdapterImpl implements ParseFunction {

    private static final Logger logger = LogUtil.getLogger(UrlAdapterImpl.class);
    private final String YF_SU_YU_URL = "weixin://dl/business/?appid=wxee9c7bd58597d6f4&path=pages/bridge/bridge&query=%s&env_version=trial";
    private final String PRO_SU_YU_URL = "weixin://dl/business/?appid=wxee9c7bd58597d6f4&path=pages/bridge/bridge&query=%s";
    @Value("${ducc-env}")
    private String env;

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ShortUrlService shortUrlService;

    @Override
    @JProfiler(jKey = "front.center.messageframe.parsefunctionimpl.UrlAdapterImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        logger.info("UrlAdapterFunction#execute -> param={}", param);
        try {
            String[] splitParam = param.split(",");
            if (splitParam.length != 2) {
                throw new RuntimeException("UrlAdapterFunction#execute -> param length error");
            }
            String originUrl = splitParam[0];
            String subsystemDiagSourceStr = splitParam[1];
            if (StringUtil.hasBlank(originUrl, subsystemDiagSourceStr)) {
                throw new RuntimeException("UrlAdapterFunction#execute -> param data error");
            }
            Integer subsystemDiagSource = Integer.valueOf(subsystemDiagSourceStr);
            // 宿豫跳转链接处理
            if (duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "sendFilter_switch", false) && Objects.equals(subsystemDiagSource, 140)) {
                String realUrl = originUrl;
                if (originUrl.contains("3.cn")) {
                    realUrl = shortUrlService.short2RealUrl(originUrl);
                }
                String targetPageUrl = realUrl;
                if (realUrl.contains("h5_url=")) {
                    targetPageUrl = URLEncoder.encode("operate=h5&returnUrl=" + URLDecoder.decode(realUrl.split("h5_url=")[1], StandardCharsets.UTF_8.name()), StandardCharsets.UTF_8.name());
                } else {
                    targetPageUrl = URLEncoder.encode("operate=h5&returnUrl=" + targetPageUrl, StandardCharsets.UTF_8.name());
                }
                String su_yu_url;
                if (Objects.equals(env, "production")) {
                    su_yu_url = String.format(PRO_SU_YU_URL, targetPageUrl);
                } else {
                    su_yu_url = String.format(YF_SU_YU_URL, targetPageUrl);
                }
                String shortUrl = shortUrlService.getShortUrl(su_yu_url);
                logger.info("UrlAdapterFunction#execute -> suyu result={}", shortUrl);
                return shortUrl;
            } else {
                if (originUrl.contains("3.cn")) {
                    logger.info("UrlAdapterFunction#execute -> 已是短链直接返回原值 originUrl result={}", originUrl);
                    return originUrl;
                } else {
                    String shortUrl = shortUrlService.getShortUrl(originUrl);
                    logger.info("UrlAdapterFunction#execute -> 加工为短链 originUrl result={}", shortUrl);
                    return shortUrl;
                }
            }
        } catch (Exception e) {
            logger.error("UrlAdapterFunction#execute -> has error", e);
            return null;
        }
    }

}