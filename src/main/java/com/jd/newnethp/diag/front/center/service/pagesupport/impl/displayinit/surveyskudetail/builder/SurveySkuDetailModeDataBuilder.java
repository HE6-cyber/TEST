package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.builder;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import java.util.Map;
import java.util.Objects;
import org.springframework.util.StringUtils;

/**
 * 请填写类的描述
 *
 * @author wufeifan5
 * @date 2022-09-21 16:43
 */
public abstract class SurveySkuDetailModeDataBuilder<T> {

    /**
     * 构建导航数据
     * @param paramMap
     * @param config
     * @return
     */
    public abstract T buildModeData(Map<String, Object> paramMap, JSONObject config);

    /**
     * 根据模式和导航key 获取构建类
     * @param builder
     * @return
     */
    public static SurveySkuDetailModeDataBuilder select(String builder) {
        if (StringUtils.isEmpty(builder)){
            throw new BusinessException(AppBusinessErrorCode.SURVEY_SERVICE_NAVIGATION_BUILDER_NO_BEAN);
        }
        SurveySkuDetailModeDataBuilder builderBean = SpringContextHolder.getBean(builder);
        if (Objects.isNull(builderBean)) {
            throw new BusinessException(AppBusinessErrorCode.SURVEY_SERVICE_NAVIGATION_BUILDER_NO_BEAN);
        }
        return builderBean;
    }

}