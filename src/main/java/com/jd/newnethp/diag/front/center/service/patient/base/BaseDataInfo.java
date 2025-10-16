package com.jd.newnethp.diag.front.center.service.patient.base;

import java.util.List;
import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author zhangshaodi
 * @date 2021-03-25 14:14
 */
public interface BaseDataInfo {
    /**
     *换取Cps推广链接
     * @param skuIds
     * @param sceneCode
     * @param diagId
     * @param doctorPin
     * @param tenantType
     * @return
     */
    Map<String,String> queryCpsUrlList(List<String> skuIds, String sceneCode, Long diagId, String doctorPin, String tenantType);
}
