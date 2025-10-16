package com.jd.newnethp.diag.front.center.script

import com.google.common.collect.Lists
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.spring.SpringContextHolder
import com.jd.medicine.base.common.spring.service.JimRedisService
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ApplyDrugInfoDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShoppingCartInfoQueryParam
import com.jd.ump.profiler.proxy.Profiler
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * 开药门诊查购物车
 * author zhangshaodi
 * getShoppingCartInfo
 * @date 2023/4/6 17:57
 */
class GetShoppingCartInfoFass extends Script{
    private Logger log = LoggerFactory.getLogger(getClass());
    public static final String PATIENT_ID = "patientId";
    @Override
    Object run() {

        Binding binding = this.getBinding();
        log.info("GetShoppingCartInfoFass param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            log.error("GetShoppingCartInfoFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Map<String, Object> param = (Map<String, Object>)paramObj;
        Object queryParamObject = param.get("queryParam");
        if(Objects.isNull(queryParamObject)){
            log.error("GetShoppingCartInfoFass queryParamObject is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ShoppingCartInfoQueryParam queryParam = (ShoppingCartInfoQueryParam)queryParamObject;

        List<ApplyDrugInfoDTO> applyDrugInfos = Lists.newArrayList();
        try {
            // 获取患者购药箱缓存信息
            String cacheKeyByPid = getCartCacheKeyByPid(queryParam.getPatientId(),queryParam.getTenantType());
            log.info("GetShoppingCartInfoFass->getShoppingCartInfo cacheKeyByPid={}", cacheKeyByPid);

            //1、从redis获取购物车信息   key = apply_medicine_cart:patientId:12312    field = drugId  value = {"drugNum":"","":""}
            JimRedisService jimRedisService = SpringContextHolder.getBean("jimGwConfigRedisService");
            Map<String, String> cartInfoMaps = jimRedisService.hGetAll(cacheKeyByPid);
            log.info("GetShoppingCartInfoFass -> getShoppingCartInfo cartInfoMaps={}", JsonUtil.toJSONString(cartInfoMaps));
            if (cartInfoMaps == null || cartInfoMaps.size() == 0) {
                return applyDrugInfos;
            }
            //2、信息转化组装
            for (Map.Entry<String, String> entry : cartInfoMaps.entrySet()) {
                if (StringUtil.isNotEmpty(entry.getValue())) {
                    ApplyDrugInfoDTO applyDrugInfoDTO = JsonUtil.parseObject(entry.getValue(), ApplyDrugInfoDTO.class);
                    if (applyDrugInfoDTO != null) {
                        applyDrugInfos.add(applyDrugInfoDTO);
                    }
                }
            }
        } catch (Exception e) {
            log.error("GetShoppingCartInfoFass->getShoppingCartInfo exception error queryParam={}",JsonUtil.toJSONString(queryParam),e);
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_DRUG_CART_ERROR, String.format("查询药品清单异常，入参queryParam=%s", JsonUtil.toJSONString(queryParam)));
        }
        return applyDrugInfos;
    }

    private String getCartCacheKeyByPid(Long patientId, String tenantType) {
        //key =  apply_medicine_cart:patientId:12312
        String key = String.format("%s:%s:%s", RedisConstant.APPLY_MEDICINE_CART_CACHE_KEY, PATIENT_ID, patientId);
        if(StringUtil.isNotBlank(tenantType) && !"JD8888".equals(tenantType)){
            key = tenantType+"_"+key;
        }
        return key;
    }
}
