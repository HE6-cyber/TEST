package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.builder;

import com.alibaba.fastjson.JSONObject;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.ServiceContentElement;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.ServiceInfoResDTO;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * 随访商详页-服务流程配置
 *
 * @author wufeifan5
 * @date 2022-09-21 17:32
 */
@Slf4j
@Service("serviceProcess")
public class SurveySkuDetailServiceProcessDataBuilder extends SurveySkuDetailModeDataBuilder {

    @Override
    public Object buildModeData(Map paramMap, JSONObject config) {
        log.info("SurveySkuDetailServiceProcessDataBuilder#buildModeData -> start");
        // 从配置中获取流程说明
        List<ServiceContentElement> elements = JsonUtil.parseArray(config.getString("elements"), ServiceContentElement.class);
        List<ServiceContentElement> describes = JsonUtil.parseArray(config.getString("describes"), ServiceContentElement.class);
        if (CollectionUtils.isEmpty(elements) || CollectionUtils.isEmpty(describes)) {
            log.error("SurveySkuDetailServiceProcessDataBuilder#buildModeData -> ducc静态数据elements或describes获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
        }
        // 1. 返回数据
        ServiceInfoResDTO serviceInfoResDTO = new ServiceInfoResDTO();
        // 3. 返回数据
        serviceInfoResDTO.setTitle(config.getString("title"));
        serviceInfoResDTO.setElements(elements);
        serviceInfoResDTO.setDescribes(describes);
        log.info("SurveySkuDetailServiceProcessDataBuilder#buildModeData -> result:{}", JsonUtil.toJSONString(serviceInfoResDTO));
        return serviceInfoResDTO;
    }

}