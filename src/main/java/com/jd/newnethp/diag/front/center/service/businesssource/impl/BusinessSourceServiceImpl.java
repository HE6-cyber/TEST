package com.jd.newnethp.diag.front.center.service.businesssource.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * 业务来源信息查询实现
 * @author pengdeman
 * @date 2024-03-01 16:38
 */
@Slf4j
@Service
public class BusinessSourceServiceImpl implements BusinessSourceService {

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Map<String, Object> queryBusinessSourceMappingInfo(QueryBusinessSourceMappingInfoParam param) {
        if (Objects.isNull(param) || Objects.isNull(param.getBusinessSource())) {
            log.error("queryBusinessSourceMappingInfo->业务来源字段必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR, "业务来源字段必传");
        }
        String businessSourceMappingInfoStr = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DUCC_KEY_BUSINESS_SOURCE_MAPPING_INFO, "{}");
        Map<String, Map<String, Object>> businessSourceMappingInfoMap = JsonUtil.parseObject(businessSourceMappingInfoStr, Map.class);
        if (MapUtils.isEmpty(businessSourceMappingInfoMap)) {
            log.info("queryBusinessSourceMappingInfo->业务来源{}没有匹配到对应的关联信息！", param.getBusinessSource());
            return null;
        }
        return businessSourceMappingInfoMap.get(param.getBusinessSource());
    }
}
