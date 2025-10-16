package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.excel.annotation.ExcelProperty;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotExcelUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 智能药师-skuId黑名单数据初始化
 */
public class RobotPharmacistDrugIdBlackListDataInitVega extends SingletonScript {


    @Autowired
    private JimRedisService jimRedisService;



    @Override
    public Object run(Binding binding) {
        logger.info("RobotPharmacistDrugIdBlackListDataInitVega-->inter={}", JsonUtil.toJSONString(binding));
        String  fileUrl = binding.getVariable("fileUrl").toString();
        if (StringUtil.isBlank(fileUrl)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String  biz = binding.getVariable("biz").toString();
        if (StringUtil.isBlank(biz)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Map<String, Object> resultMap = new HashMap<>();
        try {
            InputStream inputStream = ChatbotExcelUtils.getInputStream(fileUrl);

            List<RobotPharmacistDrugIdBlackListDataInitVega.SkuIdBlackData> helpChooseConfigDataList = ChatbotExcelUtils.parseFromInputSteam(inputStream, SkuIdBlackData.class);
            logger.info("RobotPharmacistDrugIdBlackListDataInitVega helpChooseConfigDataList={}",JsonUtil.toJSONString(helpChooseConfigDataList));
            // 初始化药师的帮你挑配置到缓存中,不过期
            for (SkuIdBlackData helpChooseConfigData : helpChooseConfigDataList) {
                String skuId = helpChooseConfigData.getDrugId();
                String skuIdRedisKey  =String.format(ChatbotCacheKeyConstants.CHATBOT_SCREEN_RECORD_BLACK_LIST_DRUG_ID,skuId);
                if (Objects.equals(biz,"add")){
                    jimRedisService.set(skuIdRedisKey,skuId);
                }else {
                    jimRedisService.del(skuIdRedisKey);
                }
                logger.info("RobotPharmacistDrugIdBlackListDataInitVega cacheKey={},jsonData={}",skuIdRedisKey,skuId);
            }
        }catch (Throwable ex){
            logger.error("RobotPharmacistDrugIdBlackListDataInitVega ex",ex);
        }
        return resultMap;
    }









    static class SkuIdBlackData{
        @ExcelProperty(index = 0)
        private String drugId;


        public String getDrugId() {
            return drugId;
        }

        public void setDrugId(String drugId) {
            this.drugId = drugId;
        }
    }





}
