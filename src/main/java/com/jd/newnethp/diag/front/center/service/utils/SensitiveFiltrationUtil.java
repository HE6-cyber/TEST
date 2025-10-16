package com.jd.newnethp.diag.front.center.service.utils;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.pop.keeper.sdk.domain.TextDetectResult;
import com.jd.pop.keeper.sdk.exception.KeeperException;
import com.jd.pop.keeper.sdk.service.KeeperDetectionService;
import com.jd.pop.seller.i18n.common.params.I18nParam;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * @Classname sensitiveFiltrationUtil
 * @Description 敏感词过滤
 * @Date 2021/6/28 10:57 AM
 * @Created by xuheng
 */
@Service
public class SensitiveFiltrationUtil {
    /**
     * logger
     */
    private static final Logger logger = LogUtil.getLogger(DuccUtil.class);

    /**
     * 红盾敏感词
     */
    @Resource
    private KeeperDetectionService keeperDetectionService;

    @Autowired
    private DuccUtil duccUtil;


    public String maskKeeperDetection(String value, String switchSign) {
        if (value == null || value.length() == 0) {
            return null;
        }
        if (duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.SENSITIVEFILTRATIONUTIL_MASK_KEEPERDETECTION_CONFIG, switchSign)){
            List<String> strings = textRedLineDetect(value);

            if (CollectionUtil.isNotEmpty(strings)){
                for (String string : strings) {
                    value = value.replace(string,"*");
                }
            }
        }
        return value;
    }
    public String maskKeeperDetection(String value) {
        if (value == null || value.length() == 0) {
            return null;
        }
        List<String> strings = textRedLineDetect(value);

        if (CollectionUtil.isNotEmpty(strings)){
            for (String string : strings) {
                value = value.replace(string,"*");
            }
        }
        return value;
    }




    @JProfiler(jKey = "newnethp-diag-front-center.SensitiveFiltrationUtil.textRedLineDetect", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<String> textRedLineDetect(String text) {
        logger.info("SensitiveFiltrationUtil#textRedLineDetect -> text={}", text);
        if (StringUtil.isEmpty(text)){
            return null;
        }
        try {
            I18nParam i18nParam = new I18nParam();
            i18nParam.setBusinessUnit(301);//京东商城
            i18nParam.setCountry("CN");//CN -> 中国
            TextDetectResult textDetectResult = keeperDetectionService.textRedLineDetect(i18nParam, text);
            logger.info("SensitiveFiltrationUtil#textRedLineDetect -> textDetectResult={}", JsonUtil.toJSONString(textDetectResult));
            if (textDetectResult != null && textDetectResult.getSensitive() && StringUtil.isNotEmpty(textDetectResult.getSensitiveWords())){
                return Arrays.asList(textDetectResult.getSensitiveWords().split(","));
            }
        } catch (KeeperException e) {
            logger.info("SensitiveFiltrationUtil#textRedLineDetect is error", e);
        }
        return null;
    }


}
