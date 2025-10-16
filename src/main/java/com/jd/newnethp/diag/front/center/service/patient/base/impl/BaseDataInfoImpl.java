package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.cps.center.export.dto.skurecommend.CpsSkuUrlDTO;
import com.jd.newnethp.cps.center.export.dto.skurecommend.param.QueryCpsUrlParam;
import com.jd.newnethp.diag.front.center.service.patient.base.BaseDataInfo;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.BaseDataInfoRpc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author zhangshaodi
 * @date 2021-03-25 14:15
 */
@Service
public class BaseDataInfoImpl implements BaseDataInfo {
    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Resource
    BaseDataInfoRpc baseDataInfoRpc;
    @Override
    public Map<String,String> queryCpsUrlList(List<String> skuIds, String sceneCode, Long diagId, String doctorPin, String tenantType) {
        Map<String, String> map = new HashMap<>();
        List<Long> list = new ArrayList<Long>();
        if(CollectionUtil.isNotEmpty(skuIds)) {
            for (String aa : skuIds) {
                list.add(Long.parseLong(aa));
            }
        }
        QueryCpsUrlParam queryCpsUrlParam=new QueryCpsUrlParam();
        queryCpsUrlParam.setSkuIds(list);
        queryCpsUrlParam.setDiagId(diagId);
        queryCpsUrlParam.setDoctorPin(doctorPin);
        queryCpsUrlParam.setSceneCode(sceneCode);
        queryCpsUrlParam.setTenantType(tenantType);
        logger.info("BaseDataInfoImpl-->queryCpsUrlList queryCpsUrlParam={}", JsonUtil.toJSONString(queryCpsUrlParam));
        List<CpsSkuUrlDTO> cpsSkuUrlDTOS = baseDataInfoRpc.queryCpsUrlList(queryCpsUrlParam);
        logger.info("BaseDataInfoImpl-->cpsSkuUrlDTOS",JsonUtil.toJSONString(cpsSkuUrlDTOS));
        if (CollectionUtil.isNotEmpty(cpsSkuUrlDTOS)) {
            for (CpsSkuUrlDTO cpsSkuUrlDTO : cpsSkuUrlDTOS) {
                map.put(cpsSkuUrlDTO.getSkuId() + "", cpsSkuUrlDTO.getUrl());
            }
        }
        return map;
    }
}
