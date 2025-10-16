package com.jd.newnethp.diag.front.center.service.patient.medicine.impl;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.rx.doctor.export.dto.DrugInfoDTO;
import com.jd.nethp.rx.doctor.export.param.DrugSearchParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.medicine.MedicineCategoryDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.*;
import com.jd.newnethp.diag.front.center.service.patient.medicine.MedicineService;
import com.jd.newnethp.diag.front.center.service.patient.medicine.rpc.MedicineRpc;
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.RxCenterPatientExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.medicine.instrument.platform.export.medicine.dto.directory.CategoryDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 药品业务实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class MedicineServiceImpl implements MedicineService {

    /**
     * 不限购默认值
     */
    public static final int NOT_LIMIT_NUM = 999999;

    @Resource
    private MedicineRpc medicineRpc;

    @Resource
    private DuccUtil duccUtil;

    public static final String PATIENT_ID = "patientId";

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private RxCenterPatientExportServiceRpc rxCenterPatientExportServiceRpc;
    @Resource
    private VegaService vegaService;
    @Override
    public List<MedicineCategoryDTO> queryCategoryByType(Integer cateType, Integer cateLevel) {
        List<MedicineCategoryDTO> result = new ArrayList<>();

        String drugSecondLevel = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DRUG_SECOND_LEVEL_CLASSIFICATION_MAPPING, "");
        Map<String, String> drugSecondLevelMap = JsonUtil.parseObject(drugSecondLevel, Map.class);

        List<CategoryDTO> categoryDTOList = medicineRpc.queryCategoryByType(cateType, cateLevel);
        if (CollectionUtils.isNotEmpty(categoryDTOList) && MapUtils.isNotEmpty(drugSecondLevelMap)) {
            categoryDTOList.forEach(category -> {
                if (Objects.nonNull(category.getCategoryId()) && Objects.nonNull(drugSecondLevelMap.get(category.getCategoryId().toString()))) {
                    MedicineCategoryDTO medicineCategory = new MedicineCategoryDTO();
                    BeanUtil.copyProperties(category, medicineCategory);
                    medicineCategory.setCategoryName(drugSecondLevelMap.get(category.getCategoryId().toString()));
                    result.add(medicineCategory);
                }
            });
        } else {
            log.error("MedicineServiceImpl->queryCategoryByType->result is null");
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_DRUG_CLASSIFICATION_ERROR, String.format("查询药品分类异常，入参cateLevel=%s", cateLevel));
            return degradedList();
        }

        log.info("MedicineServiceImpl->queryCategoryByType->categoryDTOList={}", JsonUtil.toJSONString(result));
        return result;
    }

    @Override
    public List<MedicineCategoryDTO> queryCategoryByTypeV2(Map map) {
        log.info("MedicineServiceImpl->queryCategoryByTypeV2->map={}", JsonUtil.toJSONString(map));
        Map param = new HashMap<String,Map>();
        param.put("map",map);
        List<MedicineCategoryDTO> medicineCategorysDTOs = (List<MedicineCategoryDTO>)vegaService.getData("queryCategoryByType", param);
        log.info("AfterPreDiagorderServiceImpl->queryCategoryByTypeV2 vegaService.getData medicineCategorysDTOs:{}",medicineCategorysDTOs);
        return medicineCategorysDTOs;
    }

    /**
     * 未查到分类信息走兜底策略
     *
     * @return 兜底药品分类集合
     */
    private List<MedicineCategoryDTO> degradedList() {
        log.error("MedicineServiceImpl->degradedList->welCome");
        String drugSecondLevel = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DRUG_SECOND_LEVEL_CLASSIFICATION_DEGRADED, "");
        if (StringUtil.isNotBlank(drugSecondLevel)) {
            List<MedicineCategoryDTO> result = JsonUtil.parseArray(drugSecondLevel, MedicineCategoryDTO.class);
            log.info("MedicineServiceImpl->degradedList->result={}", JsonUtil.toJSONString(result));
            return result;
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "MedicineServiceImpl.getShoppingCartInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ApplyDrugInfoDTO> getShoppingCartInfo(ShoppingCartInfoQueryParam queryParam, JSFClientInfo clientInfo) {

        log.info("MedicineServiceImpl -> getShoppingCartInfo queryParam={} clientInfo={}", JsonUtil.toJSONString(queryParam), JsonUtil.toJSONString(clientInfo));

        List<ApplyDrugInfoDTO> applyDrugInfos = Lists.newArrayList();
        try {
            //1、从redis获取购物车信息   key = apply_medicine_cart:patientId:12312    field = drugId  value = {"drugNum":"","":""}
            Map<String, String> cartInfoMaps = jimRedisService.hGetAll(this.getCartCacheKeyByPid(queryParam.getPatientId()));
            log.info("MedicineServiceImpl -> getShoppingCartInfo cartInfoMaps={}", JsonUtil.toJSONString(cartInfoMaps));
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
            log.error("MedicineServiceImpl->getShoppingCartInfo exception error queryParam={}",JsonUtil.toJSONString(queryParam),e);
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_DRUG_CART_ERROR, String.format("查询药品清单异常，入参queryParam=%s", JsonUtil.toJSONString(queryParam)));
        }

        return applyDrugInfos;
    }
    @Override
    @JProfiler(jKey = "MedicineServiceImpl.getShoppingCartInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ApplyDrugInfoDTO> getShoppingCartInfoV2(ShoppingCartInfoQueryParam queryParam, JSFClientInfo clientInfo) {
        log.info("MedicineServiceImpl -> getShoppingCartInfo queryParam={} clientInfo={}", JsonUtil.toJSONString(queryParam), JsonUtil.toJSONString(clientInfo));
        Map param = new HashMap<String,Map>();
        param.put("queryParam",queryParam);
        List<ApplyDrugInfoDTO> applyDrugInfos = (List<ApplyDrugInfoDTO>)vegaService.getData("getShoppingCartInfo", param);
        log.info("MedicineServiceImpl->getShoppingCartInfoFass vegaService.getData applyDrugInfos:{}",JsonUtil.toJSONString(applyDrugInfos));
        return applyDrugInfos;
    }
    /**
     * @param patientId
     * @return
     */
    private String getCartCacheKeyByPid(Long patientId) {
        //key =  apply_medicine_cart:patientId:12312
        return String.format("%s:%s:%s", RedisConstant.APPLY_MEDICINE_CART_CACHE_KEY, PATIENT_ID, patientId);
    }
    private String getCartCacheKeyByPidV2(Long patientId, String tenantType) {
        //key =  apply_medicine_cart:patientId:12312
        String key = String.format("%s:%s:%s", RedisConstant.APPLY_MEDICINE_CART_CACHE_KEY, PATIENT_ID, patientId);
        if(StringUtil.isNotBlank(tenantType) && !"JD8888".equals(tenantType)){
            key = tenantType+"_"+key;
        }
        return key;
    }

    @Override
    public Boolean batchAddToShopping(List<ShoppingCartAddParam> batchAddParams) {
        log.info("MedicineServiceImpl -> batchAddToShopping addParam={}", JsonUtil.toJSONString(batchAddParams));

        List<ShoppingCartAddParam> distincResult = batchAddParams.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(ShoppingCartAddParam::getDrugId))), ArrayList::new));
        if (distincResult.size() > 5) {
            throw new BusinessException(AppBusinessErrorCode.TOO_MUCH_DRUG_ERROR);
        }

        // 清空患者药箱缓存
        String cacheKeyByPid = this.getCartCacheKeyByPid(batchAddParams.get(0).getPatientId());
        jimRedisService.del(cacheKeyByPid);

        ApplyDrugCartConfigBO applyDrugCartConfigInfo = getApplyDrugCartConfigInfo();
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
    @Override
    public Boolean batchAddToShoppingV2(List<ShoppingCartAddParam> batchAddParams) {
        log.info("MedicineServiceImpl -> batchAddToShoppingV2 addParam={}", JsonUtil.toJSONString(batchAddParams));
        Map param = new HashMap<String,Map>();
        param.put("batchAddParams",batchAddParams);
        Boolean batchAddResult = (Boolean)vegaService.getData("batchAddToShopping", param);
        log.info("MedicineServiceImpl -> batchAddToShoppingV2 batchAddResult={}", batchAddResult);
        return batchAddResult;
    }
    @Override
    public ApplyDrugInfoDTO addToShopping(ShoppingCartAddParam addParam) {
        log.info("MedicineServiceImpl->addToShopping addParam={}", JsonUtil.toJSONString(addParam));
        /**
         * 获取新增药品配置信息
         * 药品种类最大5种
         * 缓存一天
          */

        ApplyDrugCartConfigBO applyDrugCartConfigInfo = getApplyDrugCartConfigInfo();
        // 获取患者购药箱缓存信息
        String cacheKeyByPid = this.getCartCacheKeyByPid(addParam.getPatientId());
        Map<String, String> hGetAll = jimRedisService.hGetAll(cacheKeyByPid);
        // 购药箱最大drugId数校验，超出最大drugId数直接返回
        Set<String> drugIds = new HashSet<>(hGetAll.keySet());
        drugIds.add(addParam.getDrugId().toString());
        if (drugIds.size() > applyDrugCartConfigInfo.getKindOfDrugMax()){
            throw new BusinessException(AppBusinessErrorCode.TOO_MUCH_DRUG_ERROR);
        }
        // 获取本次添加药品缓存信息
        String drugInfoStr = hGetAll.get(addParam.getDrugId().toString());
        log.info("MedicineServiceImpl->addToShopping 查询drugId={}, 缓存信息={}", addParam.getDrugId(), drugInfoStr);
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
        log.info("MedicineServiceImpl->addToShopping hSet cacheKeyByPid={} drugId={} applyDrugInfoDTO={}", cacheKeyByPid, addParam.getDrugId(), JsonUtil.toJSONString(applyDrugInfoDTO));
        jimRedisService.hSet(cacheKeyByPid, addParam.getDrugId().toString(), JsonUtil.toJSONString(applyDrugInfoDTO));
        jimRedisService.expire(cacheKeyByPid, applyDrugCartConfigInfo.getCartCacheTime());
        return applyDrugInfoDTO;
    }
    @Override
    public ApplyDrugInfoDTO addToShoppingV2(ShoppingCartAddParam addParam) {
        log.info("MedicineServiceImpl->addToShopping addParam={}", JsonUtil.toJSONString(addParam));
        /**
         * 获取新增药品配置信息
         * 药品种类最大5种
         * 缓存一天
         */
        Map param = new HashMap<String,Map>();
        param.put("addParam",addParam);
        ApplyDrugInfoDTO applyDrugInfoDTO = (ApplyDrugInfoDTO)vegaService.getData("addToShopping", param);
        log.info("MedicineServiceImpl->addToShoppingFass vegaService.getData applyDrugInfoDTO:{}",JsonUtil.toJSONString(applyDrugInfoDTO));
        return applyDrugInfoDTO;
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
        log.info("MedicineServiceImpl->computeMaxCount limitCount={} addNum={} cacheNum={}", limitCount, addNum, cacheNum);
        if (limitCount == null || limitCount == NOT_LIMIT_NUM) {
            return addNum + cacheNum;
        }
        if (limitCount < addNum + cacheNum) {
            throw new BusinessException(AppBusinessErrorCode.DRUG_HAS_REACHED_MAX_NUM);
        } else {
            return addNum + cacheNum;
        }
    }

    /**
     * @return
     */
    private ApplyDrugCartConfigBO getApplyDrugCartConfigInfo() {

        String applyDrugCartConfigInfo = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "applyDrugCartConfigInfo", "");
        log.info("MedicineServiceImpl -> getApplyDrugCartConfigInfo applyDrugCartConfigInfo={}",applyDrugCartConfigInfo);
        return JsonUtil.parseObject(applyDrugCartConfigInfo,ApplyDrugCartConfigBO.class);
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
        List<DrugInfoDTO> drugInfoDTOS = rxCenterPatientExportServiceRpc.searchDrugInfo(paramList);
        if (CollectionUtil.isNotEmpty(drugInfoDTOS)) {
            limitCount = drugInfoDTOS.get(0).getLimitBuyNum();
        }
        return limitCount;
    }

    @Override
    @JProfiler(jKey = "MedicineServiceImpl.removeFromShoppingCart", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ApplyDrugInfoDTO removeFromShoppingCart(ShoppingCartRemoveParam removeParam, JSFClientInfo clientInfo) {

        log.info("MedicineServiceImpl -> removeFromShoppingCart removeParam={} clientInfo={}", JsonUtil.toJSONString(removeParam), JsonUtil.toJSONString(clientInfo));
        String cacheKeyByPid = this.getCartCacheKeyByPid(removeParam.getPatientId());
        String drugInfoStr = jimRedisService.hGet(cacheKeyByPid, removeParam.getDrugId().toString());
        log.info("MedicineServiceImpl -> hSet 获取缓存药品清单 drugInfoStr={}", drugInfoStr);

        if (StringUtil.isEmpty(drugInfoStr)) {
            return null;
        }
        ApplyDrugInfoDTO applyDrugInfoDTO = JsonUtil.parseObject(drugInfoStr, ApplyDrugInfoDTO.class);
        ApplyDrugCartConfigBO applyDrugCartConfigInfo = getApplyDrugCartConfigInfo();
        if (applyDrugInfoDTO != null) {
            int remainCount = applyDrugInfoDTO.getNum() - removeParam.getMinusNum();
            if (remainCount <= 0) {
                jimRedisService.hDel(cacheKeyByPid, removeParam.getDrugId().toString());

                return null;
            } else {
                applyDrugInfoDTO.setNum(remainCount);
                log.info("MedicineServiceImpl -> hSet 更新缓存药品清单 applyDrugInfoDTO={}", JsonUtil.toJSONString(applyDrugInfoDTO));
                jimRedisService.hSet(cacheKeyByPid, removeParam.getDrugId().toString(), JsonUtil.toJSONString(applyDrugInfoDTO));
                //只要操作就延长过期时间
                jimRedisService.expire(cacheKeyByPid, applyDrugCartConfigInfo.getCartCacheTime());

                return applyDrugInfoDTO;
            }
        }
        return null;
    }
    @Override
    @JProfiler(jKey = "MedicineServiceImpl.removeFromShoppingCart", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ApplyDrugInfoDTO removeFromShoppingCartV2(ShoppingCartRemoveParam removeParam, JSFClientInfo clientInfo) {
        log.info("MedicineServiceImpl -> removeFromShoppingCartV2 removeParam={} clientInfo={}", JsonUtil.toJSONString(removeParam), JsonUtil.toJSONString(clientInfo));
        Map param = new HashMap<String,Map>();
        param.put("removeParam",removeParam);
        ApplyDrugInfoDTO applyDrugInfoDTO = (ApplyDrugInfoDTO)vegaService.getData("removeFromShoppingCart", param);
        log.info("MedicineServiceImpl->removeFromShoppingCartV2 vegaService.getData applyDrugInfoDTO:{}",JsonUtil.toJSONString(applyDrugInfoDTO));
        return applyDrugInfoDTO;
    }

    @Override
    public Boolean truncateShoppingCart(Long patientId) {
        return jimRedisService.del(this.getCartCacheKeyByPid(patientId));
    }
    @Override
    public Boolean truncateShoppingCartV2(Long patientId,String tenantType) {
        return jimRedisService.del(this.getCartCacheKeyByPidV2(patientId, tenantType));
    }
}
