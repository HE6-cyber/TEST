package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.cps.center.export.dto.skurecommend.CategoryDTO;
import com.jd.newnethp.cps.center.export.dto.skurecommend.ProductInfoDTO;
import com.jd.newnethp.cps.center.export.dto.skurecommend.param.SearchParam;
import com.jd.newnethp.diag.front.center.common.enums.WordTypeEnum;
import com.jd.newnethp.diag.front.center.export.generic.dto.GenericDTO;
import com.jd.newnethp.diag.front.center.service.generic.GenericService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorElementRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.ShowSkuInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 金刚位-商品类目信息
 *
 * @author dupenglun
 * @date 2022-02-18 14:09
 */
@Service("JGWCategory")
public class JGWCategoryFloorElementService implements FloorElementService {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private GenericService genericService;

    @Resource
    private FloorElementRpc floorElementRpc;

    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    private static final String GENERIC_ID = "22";

    private static final Integer PAGE_NO = 1;

    private static final Integer PAGE_SIZE = 1;

    private static final String PET_TENANT_ID = "PET1000";

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.JGWCategoryFloorElementService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        logger.info("JGWCategoryFloorElementService-->getElement start");
        if (map.get("genericId") == null || map.get("genericParam") == null) {
            logger.info("JGWCategoryFloorElementService-->getElement param is null");
            return null;
        }

        try {
            Integer wordType = null;
            if (map.get("wordType") != null) {
                wordType = Integer.parseInt(map.get("wordType").toString());
            }
            Integer wordSubType = null;
            if (map.get("wordSubType") != null) {
                wordSubType = Integer.parseInt(map.get("wordSubType").toString());
            }
            WordTypeEnum wordTypeEnum = WordTypeEnum.valueOfByWordTypeAndWordSubType(wordType, wordSubType);
            wordType = wordTypeEnum.getMappingWordType();
            GenericDTO genericDTO = new GenericDTO();
            //泛化标识
            genericDTO.setGenericId(map.get("genericId") == null?null:map.get("genericId").toString());
            genericDTO.setGenericParam(map.get("genericParam") == null?null:map.get("genericParam").toString());

            // 如果是泛化调用类目 且参数不为null  那么参数增加 wordType参数
            if(genericDTO.getGenericParam() != null  && GENERIC_ID.equals(genericDTO.getGenericId())) {
                JSONObject genericParamJsonObject = JSON.parseObject(genericDTO.getGenericParam());
                JSONArray queryParam = genericParamJsonObject.getJSONArray("queryParam");
                if(queryParam != null && queryParam.size() > 0) {
                    JSONObject param = queryParam.getJSONObject(0);
                    param.put("wordType",wordTypeEnum.getMappingWordType());
                    if(wordTypeEnum == WordTypeEnum.PET) {
                        param.put("tenantId",PET_TENANT_ID);
                    }
                }
                genericDTO.setGenericParam(genericParamJsonObject.toString());
            }

            Map<String,Object> resMap = genericService.getGenericResult(genericDTO);
            if (resMap == null && resMap.get("resKey") == null){
                return null;
            }
            List<CategoryDTO> categoryDTOS = JSONArray.parseArray(resMap.get("resKey").toString(), CategoryDTO.class);
            if (CollectionUtil.isEmpty(categoryDTOS)) {
                return null;
            }
            Map<Long, Boolean> resultMap = new ConcurrentHashMap<>();
            List<CompletableFuture<Map<Long, Boolean>>> futureList = new ArrayList<>();
            //按照类目设置子线程
            categoryDTOS.forEach(categoryDTO -> {
                CompletableFuture<Map<Long, Boolean>> cf = CompletableFuture.supplyAsync(()-> getCategoryHaveProduct(map, getCategoryId(categoryDTO),wordTypeEnum.getMappingWordType()), threadPoolTaskExecutor);
                futureList.add(cf);
            });
            //执行子线程
            futureList.forEach(future -> {
                try {
                    Map<Long, Boolean> result = future.get();
                    resultMap.putAll(result);
                } catch (BusinessException e) {
                    logger.error("JGWCategoryFloorElementService -> getCategoryHaveProduct is businessError", e);
                } catch (Throwable e) {
                    logger.error("JGWCategoryFloorElementService -> getCategoryHaveProduct is error", e);
                }
            });
            logger.error("JGWCategoryFloorElementService-->getElement resultMap:{}", JsonUtil.toJSONString(resultMap));
            categoryDTOS.removeIf(category -> !resultMap.get(getCategoryId(category)));
            if(!CollectionUtils.isEmpty(categoryDTOS)) {
                for (CategoryDTO categoryDTO : categoryDTOS) {
                    if(categoryDTO.getFirstCategoryId() == null && categoryDTO.getSecondCategoryId() != null) {
                        categoryDTO.setFirstCategoryId(categoryDTO.getSecondCategoryId());
                        categoryDTO.setFirstCategoryName(categoryDTO.getSecondCategoryName());
                    }
                }
            }
            return categoryDTOS;
        } catch (Throwable t) {
            logger.error("JGWCategoryFloorElementService-->getElement is error", t);
        }
        return null;
    }

    /**
     * 类目获取方式为 三级优先级最高 一级优先级最低 先获取一级 然后用二级 三级 覆盖
     * @param categoryDTO
     * @return
     */
    private Long getCategoryId(CategoryDTO categoryDTO){
        Long categoryId = categoryDTO.getFirstCategoryId();
        // 如果二级不为空 替换值
        if(categoryDTO.getSecondCategoryId() != null) {
            categoryId = categoryDTO.getSecondCategoryId();
        }
        // 如果三级不为空  替换值
        if(categoryDTO.getThirdCategoryId() != null) {
            categoryId = categoryDTO.getThirdCategoryId().longValue();
        }
        return categoryId;
    }

    /**
     * 查询类目下是否有商品
     * @param map
     * @param categoryId 类目ID
     * @return
     */
    private Map<Long, Boolean> getCategoryHaveProduct(Map map, Long categoryId,Integer wordType) {
        Map<Long, Boolean> resultMap = new HashMap<>();
        resultMap.put(categoryId, false);
        SearchParam param = new SearchParam();
        param.setPage(PAGE_NO);
        param.setPageSize(PAGE_SIZE);
        param.setAccountPin(map.get("pin") == null ? null : map.get("pin").toString());
        param.setKeyWord(map.get("searchWord").toString());
        param.setCategoryId(categoryId.intValue());
        param.setTenantType(TenantTypeEnum.JD_JD.getCode());
        param.setWordType(wordType);
        //查询主站推荐商品信息
        Pagination<ProductInfoDTO> productInfoDTOPagination = floorElementRpc.searchProductByMainSite(param);
        if (productInfoDTOPagination.getTotalCount() > 0) {
            resultMap.put(categoryId, true);
        }
        return resultMap;
    }
}
