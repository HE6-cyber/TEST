package com.jd.newnethp.diag.front.center.script

import com.alibaba.fastjson.JSONObject
import com.alibaba.fastjson.TypeReference
import com.jd.medicine.b2c.base.export.util.JsfResultUtil
import com.jd.medicine.base.common.domain.request.JsfGwRequest
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.spring.SpringContextHolder
import com.jd.medicine.base.common.util.BeanUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.export.patient.color.medicine.MedicineCategoryDTO
import com.jd.newnethp.diag.front.center.service.patient.medicine.rpc.MedicineRpc
import com.jd.ump.profiler.proxy.Profiler
import com.jdh.medicine.instrument.platform.export.medicine.dto.directory.CategoryDTO
import org.apache.commons.collections.CollectionUtils
import org.apache.commons.collections.MapUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * 门诊开药查药品分类集合
 * author zhangshaodi
 * queryCategoryByType
 * @date 2023/3/31 18:32
 */
class QueryCategoryByTypeFass extends Script{
    private Logger logger = LoggerFactory.getLogger(getClass());
    @Override
    Object run() {
        Binding binding = this.getBinding();
        logger.info("GetPrescriptionClinicCardSceneFass param:{}", binding.getVariable("param"));
        Object paramObj = binding.getVariable("param");
        if(Objects.isNull(paramObj)){
            logger.error("GetPrescriptionClinicCardSceneFass paramObj is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        Map<String, Map> param = (Map<String, Map>)paramObj;
        Map<String, Map> map = param.get("map");
        if(Objects.isNull(map)){
            logger.error("GetPrescriptionCli nicCardSceneFass map is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        JsfGwRequest jsfGwRequest = new JsfGwRequest(map);
        String userPin = JsfGwRequest.getPin(map, true);
        if (StringUtil.isBlank(jsfGwRequest.getBody())) {
            return JsfResultUtil.buildJsfResult(AppBusinessErrorCode.PARAM_INVALID);
        }
        JSONObject jsonObject = JsonUtil.parseObject(jsfGwRequest.getBody());

        String tenantType = jsonObject.getString("tenantType");
        if(StringUtil.isBlank(tenantType)){
            tenantType = "JD8888";
        }

        List<MedicineCategoryDTO> result = new ArrayList<>();
        DuccUtil duccUtil = SpringContextHolder.getBean("duccUtil");

        if("JD8888".equals(tenantType)){
            String drugSecondLevel = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DRUG_SECOND_LEVEL_CLASSIFICATION_MAPPING, "");
            result = getMedicineCategoryDTO(drugSecondLevel);
        }else {
            String drugSecondLevel = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DRUG_SECOND_LEVEL_CLASSIFICATION_MAPPING+"_"+tenantType, "");
            List<MedicineCategoryDTO> drugSecondLevelMap = JsonUtil.parseObject(drugSecondLevel, new TypeReference<List<MedicineCategoryDTO>>() {});
            logger.info("MedicineServiceImpl->queryCategoryByType->drugSecondLevelMap={}", JsonUtil.toJSONString(drugSecondLevelMap));
//            CategoryConfig drugSecondLevelMap = JsonUtil.parseObject(drugSecondLevel, CategoryConfig.class);
            result = getSortMedicineCategoryDTO(drugSecondLevelMap);
        }
        logger.info("MedicineServiceImpl->queryCategoryByType->categoryDTOList={}", JsonUtil.toJSONString(result));
        return result;
    }

    private List<MedicineCategoryDTO> getSortMedicineCategoryDTO(List<MedicineCategoryDTO> medicineCategoryDTOs){
        List<MedicineCategoryDTO> result = new ArrayList<>();
        MedicineRpc medicineRpc = SpringContextHolder.getBean("medicineRpcImpl");
        List<CategoryDTO> categoryDTOList = medicineRpc.queryCategoryByType(null, 2);
        if (CollectionUtils.isNotEmpty(categoryDTOList) && CollectionUtils.isNotEmpty(medicineCategoryDTOs)) {
            Map<String,CategoryDTO> categoryDTOMap = getCategoryDTOMap(categoryDTOList);
            logger.info("MedicineServiceImpl->queryCategoryByType->categoryDTOMap={}", JsonUtil.toJSONString(categoryDTOMap));
            medicineCategoryDTOs.forEach(medicineCategoryDTO -> {
                if (Objects.nonNull(categoryDTOMap.get(medicineCategoryDTO.getCategoryId()+""))) {
                    MedicineCategoryDTO medicineCategory = new MedicineCategoryDTO();
                    CategoryDTO categoryDTO = categoryDTOMap.get(medicineCategoryDTO.getCategoryId()+"");
                    BeanUtil.copyProperties(categoryDTO, medicineCategory);
                    medicineCategory.setCategoryName(medicineCategoryDTO.getCategoryName());
                    result.add(medicineCategory);
                }
            });
            return result;
        } else {
            logger.error("MedicineServiceImpl->queryCategoryByType->result is null");
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_DRUG_CLASSIFICATION_ERROR, String.format("查询药品分类异常，入参cateLevel=%s", cateLevel));
            return degradedList();
        }
    }


    private Map<String,CategoryDTO> getCategoryDTOMap(List<CategoryDTO> categoryDTOList){
        Map<String,CategoryDTO> result = new HashMap<>();
        categoryDTOList.forEach(category -> {
            if (Objects.nonNull(category.getCategoryId())) {
                result.put(category.getCategoryId()+"",category);
            }
        });
        return result;
    }


    /**
     *
     * @param drugSecondLevel
     * @param result
     * @return
     */
    private List<MedicineCategoryDTO> getMedicineCategoryDTO(String drugSecondLevel){
        List<MedicineCategoryDTO> result = new ArrayList<>();
        Map<String, String> drugSecondLevelMap = JsonUtil.parseObject(drugSecondLevel, Map.class);

        MedicineRpc medicineRpc = SpringContextHolder.getBean("medicineRpcImpl");
        List<CategoryDTO> categoryDTOList = medicineRpc.queryCategoryByType(null, 2);
        if (CollectionUtils.isNotEmpty(categoryDTOList) && MapUtils.isNotEmpty(drugSecondLevelMap)) {
            categoryDTOList.forEach(category -> {
                if (Objects.nonNull(category.getCategoryId()) && Objects.nonNull(drugSecondLevelMap.get(category.getCategoryId().toString()))) {
                    MedicineCategoryDTO medicineCategory = new MedicineCategoryDTO();
                    BeanUtil.copyProperties(category, medicineCategory);
                    medicineCategory.setCategoryName(drugSecondLevelMap.get(category.getCategoryId().toString()));
                    result.add(medicineCategory);
                }
            });
            return result;
        } else {
            logger.error("MedicineServiceImpl->queryCategoryByType->result is null");
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_DRUG_CLASSIFICATION_ERROR, String.format("查询药品分类异常，入参cateLevel=%s", cateLevel));
            return degradedList();
        }
    }

    /**
     * 未查到分类信息走兜底策略
     *
     * @return 兜底药品分类集合
     */
    private List<MedicineCategoryDTO> degradedList() {
        logger.error("MedicineServiceImpl->degradedList->welCome");
        DuccUtil duccUtil = SpringContextHolder.getBean("duccUtil");
        String drugSecondLevel = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DRUG_SECOND_LEVEL_CLASSIFICATION_DEGRADED, "");
        if (StringUtil.isNotBlank(drugSecondLevel)) {
            List<MedicineCategoryDTO> result = JsonUtil.parseArray(drugSecondLevel, MedicineCategoryDTO.class);
            logger.info("MedicineServiceImpl->degradedList->result={}", JsonUtil.toJSONString(result));
            return result;
        }
        return null;
    }
}
