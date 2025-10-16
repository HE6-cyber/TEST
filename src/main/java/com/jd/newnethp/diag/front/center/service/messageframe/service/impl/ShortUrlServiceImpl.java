package com.jd.newnethp.diag.front.center.service.messageframe.service.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DomainEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.RedirectUrlEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.service.ShortUrlService;
import com.jd.shorturl.model.UrlInfo;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The type Short url remote service.
 * http://s.3.cn/open-api/
 * @author chenweixu3
 * @date 2021-04-08
 */
@Service
public class ShortUrlServiceImpl implements ShortUrlService {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Value("${com.jd.shorturl.api.jsf.ShortUrlService.pwd}")
    private String pwd;
    private final static String SUCCESS_CODE = "200";
    private static final Map<String, String> URL_CACHE = new ConcurrentHashMap<>();
    private static final Map<String, String> DOMAIN_CACHE = new ConcurrentHashMap<>();

    @Resource
    private com.jd.shorturl.api.jsf.ShortUrlService shortUrlService;


    @Override
    public String buildUrl(String landPage, Long venderId, Object... params) {
        logger.info("ShortUrlServiceImpl#buildUrl -> landPage:{}, venderId:{}, params:{}", landPage, venderId, JsonUtil.toJSONString(params));
        // 查询url（不含域名）
        String url = URL_CACHE.get(landPage + venderId);
        if (StringUtil.isEmpty(url)) {
            RedirectUrlEnum[] redirectUrlEnums = RedirectUrlEnum.values();
            for (RedirectUrlEnum redirectUrlEnum : redirectUrlEnums) {
                if (redirectUrlEnum.getLandPage().equals(landPage) && Arrays.asList(redirectUrlEnum.getVender()).contains(venderId)) {
                    url = redirectUrlEnum.getUrl();
                    URL_CACHE.put(landPage + venderId, url);
                }
            }
        }
        if (StringUtil.isEmpty(url)) {
            logger.error("ShortUrlServiceImpl#buildUrl -> can not resolve url");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "can not resolve url");
        }
        RedirectUrlEnum redirectUrlEnum = RedirectUrlEnum.fromUrl(url);
        String domainType = redirectUrlEnum.getDomainType();
        // 查询域名
        String domain = DOMAIN_CACHE.get(domainType + venderId);
        if (StringUtil.isEmpty(domain)) {
            DomainEnum[] domainEnums = DomainEnum.values();
            for (DomainEnum domainEnum : domainEnums) {
                if(domainEnum.getType().equals(domainType) && Arrays.asList(domainEnum.getVenderId()).contains(venderId)) {
                    domain = domainEnum.getDomain();
                    DOMAIN_CACHE.put(domainType + venderId, domainEnum.getDomain());
                }
            }
        }
        // 拼接公共参数 venderId productCode
        int paramLen = params.length;
        Object[] param = new Object[paramLen + 2];
        // TODO 待优化
        if (url.contains("tenantType=%s") && VenderIdEnum.HUIAI.getId().equals(venderId)) {
            param = new Object[paramLen + 3];
        }
        if (paramLen > 0) {
            System.arraycopy(params, 0, param, 0, paramLen);
        }
        // 公共参数 venderId
        param[paramLen] = venderId;
        // 公共参数 productCode
        param[paramLen + 1] = "";
        String productCode = queryProductCodeByVenderId(venderId);
        param[paramLen + 1] = productCode;
        // TODO 待优化
        if (url.contains("tenantType=%s") && VenderIdEnum.HUIAI.getId().equals(venderId)) {
            domain = "https://hospital.healthjd.com";
            param[paramLen + 2] = "POP" + venderId;
        }
        String urlResult = domain + String.format(url, param);
        logger.info("ShortUrlServiceImpl#buildUrl -> landPage:{}, venderId:{}, params:{}, result:{}", landPage, venderId, JsonUtil.toJSONString(params), urlResult);
        return urlResult;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.ShortUrlServiceImpl.getShortUrl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String getShortUrl(String realUrl) {
        try {
            logger.info("ShortUrlServiceImpl#getShortUrl -> realUrl:{}", realUrl);
            UrlInfo urlInfo = shortUrlService.generateURLFastest("3.cn", 9, realUrl, pwd, 0);
            logger.info("ShortUrlServiceImpl#getShortUrl -> rpc result:{}", JsonUtil.toJSONString(urlInfo));
            if (urlInfo != null && SUCCESS_CODE.equals(urlInfo.getCode()) && !StringUtil.isBlank(urlInfo.getShortUrl())) {
                return urlInfo.getShortUrl();
            }
        } catch (Throwable e) {
            logger.error("ShortUrlServiceImpl#getShortUrl -> has error", e);
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR, "com.jd.shorturl.api.jsf.ShortUrlService.generateURLFastest error");
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.ShortUrlServiceImpl.short2RealUrl", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String short2RealUrl(String shortUrl) {
        try {
            logger.info("ShortUrlServiceImpl#short2RealUrl -> shortUrl:{}", shortUrl);
            UrlInfo urlInfo = shortUrlService.short2RealUrl(shortUrl, pwd);
            logger.info("ShortUrlServiceImpl#short2RealUrl -> rpc result:{}", JsonUtil.toJSONString(urlInfo));
            if (urlInfo != null && SUCCESS_CODE.equals(urlInfo.getCode()) && !StringUtil.isBlank(urlInfo.getShortUrl())) {
                return urlInfo.getRealUrl();
            }
        } catch (Throwable e) {
            logger.error("ShortUrlServiceImpl#short2RealUrl -> has error", e);
        }
        return null;
    }

    private String queryProductCodeByVenderId(Long venderId) {
        logger.info("ShortUrlServiceImpl#queryProductCodeByVenderId -> venderId:{}", venderId);
        if (venderId != null) {
            try {
                if (VenderIdEnum.ANDING.getId().equals(venderId)) {
                    return "SYAD";
                } else if(VenderIdEnum.HNZYY.getId().equals(venderId)) {
                    return "SYHNZY";
                } else if(VenderIdEnum.NANKAI.getId().equals(venderId)) {
                    return "SYNK";
                } else if(VenderIdEnum.HUIAI.getId().equals(venderId)) {
                    return "syhuiai";
                }
            } catch (Throwable e) {
                logger.error("ShortUrlServiceImpl#queryProductCodeByVenderId -> has error", e);
            }
        }
        return StringUtil.EMPTY;
    }

}