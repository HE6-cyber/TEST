package com.jd.newnethp.diag.front.center.service.messageframe.service;

/**
 * The interface Short url remote service.
 * @author chenweixu3
 * @date 2021-04-08
 */
public interface ShortUrlService {

    /**
     * Build url.
     *
     * @param
     * @return the real url
     */
    String buildUrl(String landPage, Long venderId, Object... params);

    /**
     * 生成短连接
     */
    String getShortUrl(String realUrl);

    /**
     * 还原短连接
     */
    String short2RealUrl(String shortUrl);

}