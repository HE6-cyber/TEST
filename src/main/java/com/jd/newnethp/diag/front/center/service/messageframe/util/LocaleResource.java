package com.jd.newnethp.diag.front.center.service.messageframe.util;

import com.jd.medicine.base.common.util.StringUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.util.Locale;

/**
 * @author jinxin25
 * @date 2020/03/20
 */
public class LocaleResource {

    /**
     * logger
     */
    private static final Logger logger = LoggerFactory.getLogger(LocaleResource.class);

    /**
     * messageSource
     */
    private static ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();

    /**
     * 岁
     */
    private static final String SUI = "岁";

    /**
     * 个月
     */
    private static final String GE_YUE = "个月";

    /**
     * 天
     */
    private static final String TIAN = "天";

    static {
        // 指定国家化资源文件路径
        messageSource.setBasename("i18n/msg");
        // 指定将用来加载对应资源文件时使用的编码，默认为空，表示将使用默认的编码进行获取。
        messageSource.setDefaultEncoding("UTF-8");
    }

    /**
     * @param source
     * @param locale
     * @return {@link String}
     */
    public static String getI18nMsg(String source, Locale locale) {
        logger.info("LocaleResource->getI18nMsg,source:{},locale:{}", source, locale);
        try {
            String message = messageSource.getMessage(source, null, locale);
            logger.info("LocaleResource->getI18nMsg,source:{},locale:{},message:{}", source, locale, message);
            return message;
        } catch (Exception e) {
            // ignore
        }
        return source;
    }


    /**
     * 10岁  --10
     * 10个月 -- 10 months
     * 10天-- 10 days
     * 2岁3个月-- 27 months
     * 3个月2天-- 3months, 2days
     *
     * @param source
     * @param locale
     * @return String
     */
    public static String getI18nAge(String source, Locale locale) {

        logger.info("LocaleResource->getI18nAge,source:{},locale:{}", source, locale);
        if (StringUtil.isBlank(source) || locale == null || Locale.CHINA.equals(locale)) {
            return source;
        }
        try {
            // 3个月2天
            if (StringUtil.contains(source, GE_YUE) && StringUtil.contains(source, TIAN)) {
                source = StringUtil.replace(source, GE_YUE, " " + getI18nMsg(GE_YUE, locale) + ", ");
                source = StringUtil.replace(source, TIAN, " " + getI18nMsg(TIAN, locale));
                // 2岁3个月
            } else if (StringUtil.contains(source, SUI) && StringUtil.contains(source, GE_YUE)) {
                String[] sui = source.split(SUI);
                int suiInt = Integer.valueOf(sui[0]); // 2
                String[] yue = sui[1].split(GE_YUE);
                int yueInt = Integer.valueOf(yue[0]); // 3
                source = (suiInt * 12 + yueInt) + " " + getI18nMsg(GE_YUE, locale);
                // 10天
            } else if (StringUtil.contains(source, TIAN)) {
                source = StringUtil.replace(source, TIAN, " " + getI18nMsg(TIAN, locale));
                // 10个月
            } else if (StringUtil.contains(source, GE_YUE)) {
                source = StringUtil.replace(source, GE_YUE, " " + getI18nMsg(GE_YUE, locale));
                // 10岁
            } else if (StringUtil.contains(source, SUI)) {
                source = StringUtil.replace(source, SUI, "");
            }
            logger.info("LocaleResource->getI18nAge,source:{},locale:{},message:{}", source, locale, source);
        } catch (Exception e) {
            logger.error("LocaleResource->getI18nAge,cause error", e);
        }
        return source;
    }

}