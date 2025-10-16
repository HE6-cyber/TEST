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
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ApplyDrugCartConfigBO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ApplyDrugInfoDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShoppingCartAddParam
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.BeanUtils

import java.util.stream.Collectors

/**
 * 开药门诊批量添加购物车
 * author zhangshaodi
 * batchAddToShopping
 * @date 2023/4/7 09:47
 */
class BatchAddToShoppingFass extends Script{
    private Logger log = LoggerFactory.getLogger(getClass());
    public static final String PATIENT_ID = "patientId";
    @Override
    Object run() {

        Binding binding = this.getBinding();
        log.info("AddToShoppingFass param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            log.error("AddToShoppingFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Map<String, Object> paramMap = (Map<String, Object>)paramObj;
        Object batchAddParamsObject = paramMap.get("batchAddParams");
        if(Objects.isNull(batchAddParamsObject)){
            log.error("AddToShoppingFass diagInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        List<ShoppingCartAddParam> batchAddParams = (List<ShoppingCartAddParam>)batchAddParamsObject;

        List<ShoppingCartAddParam> distincResult = batchAddParams.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(ShoppingCartAddParam::getDrugId))), ArrayList::new));
        if (distincResult.size() > 5) {
            throw new BusinessException(AppBusinessErrorCode.TOO_MUCH_DRUG_ERROR);
        }

        // 清空患者药箱缓存
        String cacheKeyByPid = getCartCacheKeyByPid(batchAddParams.get(0).getPatientId(),batchAddParams.get(0).getTenantType());
        log.info("AddToShoppingFass->addToShopping cacheKeyByPid={}", cacheKeyByPid);
        JimRedisService jimRedisService = SpringContextHolder.getBean("jimGwConfigRedisService");
        jimRedisService.del(cacheKeyByPid);

        //获取开药门诊配置信息
        ApplyDrugCartConfigBO applyDrugCartConfigInfo = getApplyDrugCartConfigInfo(batchAddParams.get(0).getTenantType())
        batchAddParams.forEach(param -> {
            ApplyDrugInfoDTO applyDrugInfoDTO = new ApplyDrugInfoDTO();
            BeanUtils.copyProperties(param, applyDrugInfoDTO);
            applyDrugInfoDTO.setLimitNumOneOrder(9999);
            applyDrugInfoDTO.setDrugId(param.getDrugId());
            applyDrugInfoDTO.setNum(param.getAddNum());
            applyDrugInfoDTO.setPopFlag(Boolean.FALSE);
            jimRedisService.hSet(cacheKeyByPid, param.getDrugId().toString(), JsonUtil.toJSONString(applyDrugInfoDTO));
            jimRedisService.expire(cacheKeyByPid, applyDrugCartConfigInfo.getCartCacheTime());
        });
        return true;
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
