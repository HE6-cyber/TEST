package com.jd.newnethp.diag.front.center.service.utils;

import com.alibaba.fastjson.JSONObject;
import com.jd.common.util.StringUtils;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import java.util.Arrays;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 跳转地址选择工具类
 *
 * @author wufeifan5
 * @date 2022-10-19 11:38
 */
@Slf4j
@Component
public class JumpUrlSelectUtil {
    @Autowired
    DuccUtil duccUtil;
    @Autowired
    GrayscaleService grayscaleService;

    public String selectJumpUrl(String businessId,String key,String userPin){
        log.info("selectJumpUrl businessId :{}.key:{}.userPin:{}",businessId,key,userPin);
        String url = "";
        String urlConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.JUMP_URL_CONFIG, "");
        if (StringUtils.isEmpty(urlConfig)){
            log.info("JumpUrlSelectUtil -》selectJumpUrl urlConfig  not exist");
            return url;
        }
        try {
            JSONObject config = JsonUtil.parseObject(urlConfig);
            if (!config.containsKey(businessId)){
                log.info("JumpUrlSelectUtil -》selectJumpUrl businessId {[]} not exist",businessId);
                return url;
            }
            JSONObject businessConfig = config.getJSONObject(businessId);
            if (!businessConfig.containsKey(key)){
                log.info("JumpUrlSelectUtil -》selectJumpUrl key {[]} not exist",key);
                return url;
            }

            Boolean grayscale = grayscaleService.simpleGrayscale(businessId + "_" + key,userPin,false);

            JSONObject keyUrlConfig = businessConfig.getJSONObject(key);
            if (grayscale){
                return keyUrlConfig.getString("value");
            }else{
                return keyUrlConfig.getString("default");
            }

        }catch (Exception e){
            log.error("JumpUrlSelectUtil -》selectJumpUrl config error ");
        }
        return url;
    }
}
