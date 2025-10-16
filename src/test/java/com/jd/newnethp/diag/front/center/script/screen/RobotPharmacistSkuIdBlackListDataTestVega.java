package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 智能药师-skuId黑名单数据初始化
 */
public class RobotPharmacistSkuIdBlackListDataTestVega extends SingletonScript {


    @Autowired
    private JimRedisService jimRedisService;



    @Override
    public Object run(Binding binding) {
        logger.info("RobotPharmacistSkuIdBlackListDataTestVega-->inter={}", JsonUtil.toJSONString(binding));
        String  biz = binding.getVariable("biz").toString();
        if (StringUtil.isBlank(biz)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        List<Long>  dataList = (List<Long>) binding.getVariable("skuIdList");
        List<Long>  drugIdList = (List<Long>) binding.getVariable("drugIdList");
        if (CollectionUtil.isEmpty(dataList) && CollectionUtil.isEmpty(drugIdList)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }


        Map<String, Object> resultMap = new HashMap<>();
        try {

            logger.info("RobotPharmacistSkuIdBlackListDataTestVega dataList={}",JsonUtil.toJSONString(dataList));
            logger.info("RobotPharmacistSkuIdBlackListDataTestVega drugIdList={}",JsonUtil.toJSONString(drugIdList));
            // 初始化药师的帮你挑配置到缓存中,不过期
            for (Long id : dataList) {
                String skuId =String.valueOf(id);
                String skuIdRedisKey  =String.format(ChatbotCacheKeyConstants.CHATBOT_SCREEN_RECORD_BLACK_LIST_SKU_ID,skuId);
                if (Objects.equals(biz,"add")){
                    jimRedisService.set(skuIdRedisKey,skuId);
                }else {
                    jimRedisService.del(skuIdRedisKey);
                }
                logger.info("RobotPharmacistSkuIdBlackListDataInitVega.skuId cacheKey={},jsonData={}",skuIdRedisKey,skuId);
            }


            for (Long id : drugIdList) {
                String skuId =String.valueOf(id);
                String skuIdRedisKey  =String.format(ChatbotCacheKeyConstants.CHATBOT_SCREEN_RECORD_BLACK_LIST_DRUG_ID,skuId);
                if (Objects.equals(biz,"add")){
                    jimRedisService.set(skuIdRedisKey,skuId);
                }else {
                    jimRedisService.del(skuIdRedisKey);
                }
                logger.info("RobotPharmacistSkuIdBlackListDataInitVega.drugId cacheKey={},jsonData={}",skuIdRedisKey,skuId);
            }

        }catch (Throwable ex){
            logger.error("RobotPharmacistSkuIdBlackListDataInitVega ex",ex);
        }
        return resultMap;
    }















}
