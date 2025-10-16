package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.init;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.builder.SurveySkuDetailModeDataBuilder;
import com.jd.ump.profiler.CallerInfo;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * 随访商详页 数据整合
 *
 * @author wufeifan5
 * @date 2022-09-21 16:14
 */
@Slf4j
@Service("surveySkuDetailCombinationDataInit")
public class SurveySkuDetailCombinationDataInit implements PageDisplayInitData {

    @Autowired
    DuccUtil duccUtil;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.SURVEY_SKU_DETAIL_BUILDER);
        try {
            // 获取导航配置
            JSONObject config = getModelConfig(null);
            List<String> loadMode = JsonUtil.parseArray(config.getString(SurveyPlanSkuConstants.SERVICE_LOAD_MODE), String.class);
            if (CollectionUtils.isEmpty(loadMode)) {
                return;
            }
            for (String mode : loadMode) {
                CallerInfo callerInfoBusinessId = UmpUtil.getInstance().start(UmpKeyConstant.PAGE_DISPLAY + "-" + mode);
                try {
                    pageDisplayContext.put(mode, SurveySkuDetailModeDataBuilder.select(mode).buildModeData(pageDisplayContext.getContextParam(), getModelConfig(mode)));
                } catch (Exception e) {
                    log.error("SurveySkuDetailCombinationDataInit#initData -> mode:{}, has error", mode, e);
                    UmpUtil.getInstance().error(callerInfoBusinessId);
                } finally {
                    UmpUtil.getInstance().end(callerInfoBusinessId);
                }
            }
            if (StringUtil.isBlank(pageDisplayContext.getUserPin())) {
                pageDisplayContext.put("isLogin", false);
            } else {
                pageDisplayContext.put("isLogin", true);
            }
        } catch (Exception e) {
            log.error("SurveySkuDetailCombinationDataInit#initData -> has error", e);
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
    }

    /**
     * 获取模块配置
     * @param modelKey
     * @return
     */
    private JSONObject getModelConfig(String modelKey) {
        String surveyPlanSkuConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.SURVEY_PLAN_PAY_SKU_DETAIL_CONFIG);
        if (StringUtil.isBlank(surveyPlanSkuConfig)) {
            log.error("SurveySkuDetailCombinationDataInit#getModelConfig -> surveyPlanSkuConfig is blank");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
        }
        try {
            JSONObject skuConfigJson = JsonUtil.parseObject(surveyPlanSkuConfig);
            if (StringUtil.isBlank(modelKey)) {
                log.info("SurveySkuDetailCombinationDataInit#getModelConfig -> skuConfigJson:{}", JsonUtil.toJSONString(skuConfigJson));
                return skuConfigJson;
            }
            JSONObject modelConfig = skuConfigJson.getJSONObject(modelKey);
            if (Objects.isNull(modelConfig)) {
                log.error("SurveySkuDetailCombinationDataInit#getModelConfig -> modelConfig is blank");
                throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
            }
            log.info("SurveySkuDetailCombinationDataInit#getModelConfig -> modelKey:{}, modelConfig:{}", modelKey, JsonUtil.toJSONString(modelConfig));
            return modelConfig;
        } catch (Exception e) {
            log.error("SurveySkuDetailCombinationDataInit#getModelConfig -> has error, modelKey:{}", modelKey, e);
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
        }
    }

}