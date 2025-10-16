package com.jd.newnethp.diag.front.center.service.screenTool.cache;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.service.rpc.drug.BpDrugInfoExportRpc;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugDetailInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class DrugInfoCacheService {

    @Autowired
    private BpDrugInfoExportRpc  bpDrugInfoExportRpc;

    @Autowired
    private JimRedisService jimRedisService;

    /**
     * 药品skuId查询药品信息
     * @param drugSkuId
     * @return
     */
    public Map<String,String>  getDrugInfoFromCache(Long drugSkuId){
        Map<String,String> drugInfoMap = new HashMap<>();
        try {
            String cacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_DRUG_ID_COMMON_NAME_CACHE,drugSkuId);
            String cacheValue = jimRedisService.get(cacheKey);
            log.info("DrugInfoCacheService.getDrugInfoFromCache cacheKey={},cacheValue={}",cacheKey,cacheValue);
            if (StringUtil.isNotBlank(cacheValue)){
                return  JsonUtil.parseObject(cacheValue,Map.class);
            }
            DrugDetailInfoDTO bpDrugDetailInfo = bpDrugInfoExportRpc.getBpDrugDetailInfo(drugSkuId);
            if (Objects.nonNull(bpDrugDetailInfo) && !CollectionUtils.isEmpty(bpDrugDetailInfo.getDrugInfoMap())){
                drugInfoMap = bpDrugDetailInfo.getDrugInfoMap();
                jimRedisService.setEx(cacheKey,JsonUtil.toJSONString(drugInfoMap),2, TimeUnit.DAYS);
            }
        }catch (Throwable ex){
            log.error("DrugInfoCacheService.getDrugInfoFromCache ex",ex);
        }
        return drugInfoMap;
    }


}
