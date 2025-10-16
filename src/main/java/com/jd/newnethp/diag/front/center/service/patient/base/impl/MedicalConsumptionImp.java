package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.jd.health.medical.examination.export.dto.CheckGroupDTO;
import com.jd.health.medical.examination.export.param.QueryCheckGroupSkuParam;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.MedicalConsumption;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.MedicalConsumptionRpc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author zhangshaodi
 * @date 2021-03-25 14:41
 */
@Service
public class MedicalConsumptionImp implements MedicalConsumption {
    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Resource
    MedicalConsumptionRpc medicalConsumptionRpc;

    @Override
    public Map<String, Integer> checkInspectionIsInStock(List<String> skuIds, Integer provinceId, Integer cityId) {
        logger.info("MedicalConsumptionImp-->checkInspectionIsInStock,skuIds={},provinceId={},cityId={}", skuIds,provinceId,cityId);
        Map<String,Integer> map=new HashMap<>();
        QueryCheckGroupSkuParam queryCheckGroupSkuParam=new QueryCheckGroupSkuParam();
        queryCheckGroupSkuParam.setSkuNos(skuIds);
        queryCheckGroupSkuParam.setProvinceId(provinceId);
        queryCheckGroupSkuParam.setCityId(cityId);
        List<CheckGroupDTO> checkGroupDTOS = medicalConsumptionRpc.queryCheckGroupByNo(queryCheckGroupSkuParam);

        if(CollectionUtil.isNotEmpty(checkGroupDTOS)){
            for(CheckGroupDTO checkGroupDTO:checkGroupDTOS){
                map.put(checkGroupDTO.getSkuNo(),checkGroupDTO.getServiceStatus());
            }
        }
        logger.info("MedicalConsumptionImp-->checkInspectionIsInStock,map={}", JsonUtil.toJSONString(map));
        return map;
    }
}
