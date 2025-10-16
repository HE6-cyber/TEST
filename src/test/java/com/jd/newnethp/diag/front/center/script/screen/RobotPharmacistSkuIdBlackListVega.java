package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.DrugInfoCacheService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * 智能药师 skuId黑名单处理
 */
public class RobotPharmacistSkuIdBlackListVega extends SingletonScript {



    @Autowired
    private DrugInfoCacheService drugInfoCacheService;

    @Autowired
    private JimRedisService jimRedisService;












    @Override
    public Object run(Binding binding) {
        try {
            Long skuId = (Long) binding.getVariable("skuId");
            logger.info("RobotPharmacistSkuIdBlackListVega -> run | skuId:{}", skuId);
            Map<String, String> drugInfoFromCache = drugInfoCacheService.getDrugInfoFromCache(skuId);
            String drugIdStr = drugInfoFromCache.get("drugId");
            if (StringUtil.isNotBlank(drugIdStr)){
                Long drugId = Long.valueOf(drugIdStr);
                String  drugIdRedisKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SCREEN_RECORD_BLACK_LIST_DRUG_ID,drugId);
                boolean existed = jimRedisService.exsits(drugIdRedisKey);
                if (existed){
                    logger.info("RobotPharmacistSkuIdBlackListVega skuId命中drugId配置的黑名单 skuId={},drugId={}",skuId,drugId);
                    return true;
                }
            }
            // 1:如果在skuId的黑名单中，则走真人
            String  skuIdRedisKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SCREEN_RECORD_BLACK_LIST_SKU_ID,skuId);
            boolean existed = jimRedisService.exsits(skuIdRedisKey);
            if (existed){
                logger.info("RobotPharmacistSkuIdBlackListVega skuId命中skuId配置的黑名单 skuId={}",skuId);
                return true;
            }
            return false;
        }catch (Throwable ex){
            logger.error("RobotPharmacistSkuIdBlackListVega -> run  ex");
            return false;
        }

    }






}
