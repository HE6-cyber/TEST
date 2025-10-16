package com.jd.newnethp.diag.front.center.service.patient.base;

import java.util.List;
import java.util.Map;

/**
 * 消费医疗接口
 *
 * @author zhangshaodi
 * @date 2021-03-25 14:40
 */
public interface MedicalConsumption {
    /**
     * 查看检验单服务是否有货
     * @param skuIds
     * @param provinceId
     * @param cityId
     * @return
     */
    Map<String,Integer> checkInspectionIsInStock(List<String> skuIds, Integer provinceId, Integer cityId);
}
