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

/**
 * 帮你挑生成的猜你想问数据初始化
 */

public class RobotPharmacistOpenGuessDataInitVega extends SingletonScript {



    @Autowired
    private JimRedisService jimRedisService;



    @Override
    public Object run(Binding binding) {
        logger.info("RobotPharmacistHelpChooseConfigDataInitVega-->inter={}", JsonUtil.toJSONString(binding));
        String  fileUrl = binding.getVariable("fileUrl").toString();
        if (StringUtil.isBlank(fileUrl)){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> resultMap = new HashMap<>();
        try {
            InputStream inputStream = ChatbotExcelUtils.getInputStream(fileUrl);

            List<HelpChooseGuessData> helpChooseConfigDataList = ChatbotExcelUtils.parseFromInputSteam(inputStream, HelpChooseGuessData.class);
            logger.info("RobotPharmacistHelpChooseConfigDataInitVega helpChooseConfigDataList={}",JsonUtil.toJSONString(helpChooseConfigDataList));
            // 初始化药师的帮你挑配置到缓存中,不过期
            for (HelpChooseGuessData helpChooseConfigData : helpChooseConfigDataList) {
                String genericName = helpChooseConfigData.getDrugName().trim();
                String redisKey = "chatbot_pharmacist_open_guess_data_"+genericName;
                String guessData = helpChooseConfigData.getGuessDataList();
                jimRedisService.set(redisKey,guessData);
                logger.info("RobotPharmacistHelpChooseConfigDataInitVega cacheKey={},jsonData={}",redisKey,guessData);
            }
        }catch (Throwable ex){
            logger.error("RobotPharmacistHelpChooseConfigDataInitVega ex",ex);
        }
        return resultMap;
    }









    static class HelpChooseGuessData{
        @ExcelProperty(index = 0)
        private String drugName;
        @ExcelProperty(index = 1)
        private String guessDataList;

        public String getDrugName() {
            return drugName;
        }

        public void setDrugName(String drugName) {
            this.drugName = drugName;
        }

        public String getGuessDataList() {
            return guessDataList;
        }

        public void setGuessDataList(String guessDataList) {
            this.guessDataList = guessDataList;
        }
    }

}
