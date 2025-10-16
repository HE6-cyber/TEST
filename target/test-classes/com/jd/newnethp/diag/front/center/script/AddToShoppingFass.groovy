package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSONObject
import com.google.common.collect.Lists
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.spring.SpringContextHolder
import com.jd.medicine.base.common.spring.service.JimRedisService
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.nethp.rx.doctor.export.dto.DrugInfoDTO
import com.jd.nethp.rx.doctor.export.param.DrugSearchParam
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ApplyDrugCartConfigBO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ApplyDrugInfoDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShoppingCartAddParam
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.impl.RxCenterPatientExportServiceRpcImpl
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.BeanUtils

/**
 * 开药门诊添加购物车
 * author zhangshaodi
 * addToShopping
 * @date 2023/4/6 17:23
 */
class AddToShoppingFass extends Script{
    private Logger log = LoggerFactory.getLogger(getClass());
    public static final String PATIENT_ID = "patientId";
    /**
     * 不限购默认值
     */
    public static final int NOT_LIMIT_NUM = 999999;
    @Override
    Object run() {

        Binding binding = this.getBinding();
        log.info("AddToShoppingFass param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            log.error("AddToShoppingFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Map<String, Object> param = (Map<String, Object>)paramObj;
        Object diagInfo = param.get("addParam");
        if(Objects.isNull(diagInfo)){
            log.error("AddToShoppingFass diagInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ShoppingCartAddParam addParam = (ShoppingCartAddParam)diagInfo;

        //获取开药门诊配置信息
        ApplyDrugCartConfigBO applyDrugCartConfigInfo = getApplyDrugCartConfigInfo(addParam.getTenantType());
        // 获取患者购药箱缓存信息
        String cacheKeyByPid = getCartCacheKeyByPid(addParam.getPatientId(),addParam.getTenantType());
        log.info("AddToShoppingFass->addToShopping cacheKeyByPid={}", cacheKeyByPid);
        JimRedisService jimRedisService = SpringContextHolder.getBean("jimGwConfigRedisService");
        Map<String, String> hGetAll = jimRedisService.hGetAll(cacheKeyByPid);
        log.info("AddToShoppingFass->addToShopping hGetAll={}", hGetAll);
        // 购药箱最大drugId数校验，超出最大drugId数直接返回
        Set<String> drugIds = new HashSet<>(hGetAll.keySet());
        drugIds.add(addParam.getDrugId().toString());
        if (drugIds.size() > applyDrugCartConfigInfo.getKindOfDrugMax()){
            throw new BusinessException(AppBusinessErrorCode.TOO_MUCH_DRUG_ERROR);
        }
        // 获取本次添加药品缓存信息
        String drugInfoStr = hGetAll.get(addParam.getDrugId().toString());
        log.info("AddToShoppingFass->addToShopping 查询drugId={}, 缓存信息={}", addParam.getDrugId(), drugInfoStr);
        // 查询限购信息，如果处方接口不可用 则默认不限购
        Integer limitCount = this.getDrugMaxNumConfig(addParam.getDrugId());
        ApplyDrugInfoDTO applyDrugInfoDTO = new ApplyDrugInfoDTO();

        if (StringUtil.isEmpty(drugInfoStr)) {
            Integer addAfterNum = this.computeAddAfterNum(limitCount, addParam.getAddNum(), 0);
            BeanUtils.copyProperties(addParam, applyDrugInfoDTO);
            applyDrugInfoDTO.setNum(addAfterNum);
        } else {
            applyDrugInfoDTO = JsonUtil.parseObject(drugInfoStr, ApplyDrugInfoDTO.class);
            Integer addAfterNum = this.computeAddAfterNum(limitCount, addParam.getAddNum(), applyDrugInfoDTO.getNum());
            BeanUtils.copyProperties(addParam,applyDrugInfoDTO);
            applyDrugInfoDTO.setNum(addAfterNum);
        }
        applyDrugInfoDTO.setLimitNumOneOrder(limitCount);
        log.info("AddToShoppingFass->addToShopping hSet cacheKeyByPid={} drugId={} applyDrugInfoDTO={}", cacheKeyByPid, addParam.getDrugId(), JsonUtil.toJSONString(applyDrugInfoDTO));
        jimRedisService.hSet(cacheKeyByPid, addParam.getDrugId().toString(), JsonUtil.toJSONString(applyDrugInfoDTO));
        jimRedisService.expire(cacheKeyByPid, applyDrugCartConfigInfo.getCartCacheTime());
        return applyDrugInfoDTO;
    }
    /**
     * @param drugId
     * @return
     */
    private Integer getDrugMaxNumConfig(Long drugId) {

        //处方侧 999999表示该药品不限购   为null则认为有问题，默认降级不限购，由后续侧兜底
        Integer limitCount = null;
        List<DrugSearchParam> paramList = Lists.newArrayList();

        DrugSearchParam drugSearchParam = new DrugSearchParam();
        drugSearchParam.setDrugId(drugId);
        paramList.add(drugSearchParam);
        RxCenterPatientExportServiceRpcImpl rxCenterPatientExportServiceRpc = SpringContextHolder.getBean("rxCenterPatientExportServiceRpcImpl");
        List<DrugInfoDTO> drugInfoDTOS = rxCenterPatientExportServiceRpc.searchDrugInfo(paramList);
        if (CollectionUtil.isNotEmpty(drugInfoDTOS)) {
            limitCount = drugInfoDTOS.get(0).getLimitBuyNum();
        }
        return limitCount;
    }
    /**
     * 计算添加后数量逻辑
     *
     * @param limitCount 限购数量
     * @param addNum 添加数量
     * @param cacheNum 原购药箱数量
     * @return 添加后数量
     */
    private Integer computeAddAfterNum(Integer limitCount, Integer addNum, Integer cacheNum) {
        log.info("AddToShoppingFass->computeMaxCount limitCount={} addNum={} cacheNum={}", limitCount, addNum, cacheNum);
        if (limitCount == null || limitCount == NOT_LIMIT_NUM) {
            return addNum + cacheNum;
        }
        if (limitCount < addNum + cacheNum) {
            throw new BusinessException(AppBusinessErrorCode.DRUG_HAS_REACHED_MAX_NUM);
        } else {
            return addNum + cacheNum;
        }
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
        log.info("MedicineServiceImpl -> getApplyDrugCartConfigInfo applyDrugCartConfigInfo={}",applyDrugCartConfigInfo);
        JSONObject jsonConfig = JsonUtil.parseObject(applyDrugCartConfigInfo);
        String string = jsonConfig.getString(tenantType);
        log.info("MedicineServiceImpl -> getApplyDrugCartConfigInfo string={}",string);
        return JsonUtil.parseObject(string,ApplyDrugCartConfigBO.class);
    }
}
