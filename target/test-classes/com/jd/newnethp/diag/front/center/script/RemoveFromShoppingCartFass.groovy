package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSONObject
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.spring.SpringContextHolder
import com.jd.medicine.base.common.spring.service.JimRedisService
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ApplyDrugCartConfigBO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ApplyDrugInfoDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShoppingCartRemoveParam
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * 开药门诊清空购物车
 * author zhangshaodi
 * removeFromShoppingCart
 * @date 2023/4/6 18:13
 */
class RemoveFromShoppingCartFass extends Script{
    private Logger log = LoggerFactory.getLogger(getClass());
    public static final String PATIENT_ID = "patientId";
    @Override
    Object run() {
        Binding binding = this.getBinding();
        log.info("RemoveFromShoppingCartFass param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            log.error("RemoveFromShoppingCartFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Map<String, Object> param = (Map<String, Object>)paramObj;
        Object removeParamObject = param.get("removeParam");
        if(Objects.isNull(removeParamObject)){
            log.error("RemoveFromShoppingCartFass removeParamObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        ShoppingCartRemoveParam removeParam = (ShoppingCartRemoveParam)removeParamObject;

        // 获取患者购药箱缓存信息
        String cacheKeyByPid = getCartCacheKeyByPid(removeParam.getPatientId(),removeParam.getTenantType());
        log.info("RemoveFromShoppingCartFass->addToShopping cacheKeyByPid={}", cacheKeyByPid);

        JimRedisService jimRedisService = SpringContextHolder.getBean("jimGwConfigRedisService");
        String applyDrugInfoDTOStr = jimRedisService.hGet(cacheKeyByPid, removeParam.getDrugId().toString());
        log.info("RemoveFromShoppingCartFass -> hSet 获取缓存药品清单 applyDrugInfoDTOStr={}", applyDrugInfoDTOStr);
        if (StringUtil.isEmpty(applyDrugInfoDTOStr)) {
            return null;
        }
        ApplyDrugInfoDTO applyDrugInfoDTO = JsonUtil.parseObject(applyDrugInfoDTOStr, ApplyDrugInfoDTO.class);
        //获取开药门诊配置信息
        ApplyDrugCartConfigBO applyDrugCartConfigInfo = getApplyDrugCartConfigInfo(removeParam.getTenantType());
        if (applyDrugInfoDTO != null) {
            int remainCount = applyDrugInfoDTO.getNum() - removeParam.getMinusNum();
            if (remainCount <= 0) {
                jimRedisService.hDel(cacheKeyByPid, removeParam.getDrugId().toString());
                return null;
            } else {
                applyDrugInfoDTO.setNum(remainCount);
                log.info("RemoveFromShoppingCartFass -> hSet 更新缓存药品清单 applyDrugInfoDTO={}", JsonUtil.toJSONString(applyDrugInfoDTO));
                jimRedisService.hSet(cacheKeyByPid, removeParam.getDrugId().toString(), JsonUtil.toJSONString(applyDrugInfoDTO));
                //只要操作就延长过期时间
                jimRedisService.expire(cacheKeyByPid, applyDrugCartConfigInfo.getCartCacheTime());
                return applyDrugInfoDTO;
            }
        }
        return null;
    }
    private String getCartCacheKeyByPid(Long patientId, String tenantType) {
        //key =  apply_medicine_cart:patientId:12312
        String key = String.format("%s:%s:%s", RedisConstant.APPLY_MEDICINE_CART_CACHE_KEY, PATIENT_ID, patientId);
        if(StringUtil.isNotBlank(tenantType) && !"JD8888".equals(tenantType)){
            key = tenantType+"_"+key;
        }
        return key;
    }

    private ApplyDrugCartConfigBO getApplyDrugCartConfigInfo(String tenantType) {
        if(StringUtil.isBlank(tenantType)){
            tenantType = "JD8888";
        }

        DuccUtil duccUtil = SpringContextHolder.getBean("duccUtil");
        String applyDrugCartConfigInfo = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "applyDrugCartConfigInfoV2", "");
        JSONObject jsonConfig = JsonUtil.parseObject(applyDrugCartConfigInfo);
        String string = jsonConfig.getString(tenantType);
        log.info("MedicineServiceImpl -> getApplyDrugCartConfigInfo applyDrugCartConfigInfo={}",applyDrugCartConfigInfo);
        return JsonUtil.parseObject(string,ApplyDrugCartConfigBO.class);
    }
}
