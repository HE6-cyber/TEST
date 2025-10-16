package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.cps.center.export.dto.jingang.floor.MainSearchQueryParamForC;
import com.jd.newnethp.cps.center.export.dto.jingang.sku.MainSearchRecommendSkuDTO;
import com.jd.newnethp.cps.center.export.dto.skurecommend.ProductInfoDTO;
import com.jd.newnethp.cps.center.export.dto.skurecommend.param.SearchParam;
import com.jd.newnethp.diag.front.center.common.enums.WordTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.TenantTypeUtil;
import com.jd.newnethp.diag.front.center.export.generic.dto.GenericDTO;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorElementRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.depart.DepartStatisticsClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.DepartStatisticsClientParam;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 金刚位-科室词落地页科室信息
 *
 * @author dupenglun
 * @date 2021-08-05 14:09
 */
@Service("JGWRecommendProduct")
public class JGWRecommendProductFloorElementService implements FloorElementService {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());


    @Resource
    private FloorElementRpc floorElementRpc;

    /**
     * sku相关服务
     */
    @Resource
    private OrderServiceRpc orderServiceRpc;

    /**
     * 商品类目，0：所有
     */
    private static final Integer CATEGORY_ID = 0;

    private static final Integer PAGE_NO = 1;

    private static final Integer PAGE_SIZE = 9;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.JGWRecommendProductFloorElementService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        if (map.get("wordType") == null || map.get("searchWord") == null) {
            logger.info("JGWRecommendProductFloorElementService-->getElement param is null");
            return null;
        }
        String pin = map.get("pin") == null ? null : map.get("pin").toString();
        Integer wordType = Integer.parseInt(map.get("wordType").toString());

        // wordType子类型转换
        if(map.get("wordSubType") != null && StringUtil.isNotBlank(map.get("wordSubType").toString())) {
            WordTypeEnum wordTypeEnum= WordTypeEnum.valueOfByWordTypeAndWordSubType(wordType,Integer.parseInt(map.get("wordSubType").toString()));
            if(wordTypeEnum!=null){
                wordType = wordTypeEnum.getMappingWordType();
            }
        }
        //类目入参为空，默认查询全部类目
        Integer categoryId = map.get("categoryId") == null ? CATEGORY_ID : Integer.parseInt(map.get("categoryId").toString());
        SearchParam param = new SearchParam();
        param.setPage(PAGE_NO);
        param.setPageSize(PAGE_SIZE);
        param.setAccountPin(pin);
        param.setKeyWord(map.get("searchWord").toString());
        param.setCategoryId(categoryId);
        if(wordType!= null && WordTypeEnum.PET.getMappingWordType().equals(wordType)) {
            param.setTenantType(TenantTypeEnum.JD_PETS.getCode());
        }else {
            param.setTenantType(TenantTypeEnum.JD_JD.getCode());
        }
        param.setWordType(wordType);
        List<ProductInfoDTO> productInfoDTOList = new ArrayList<>();
        //查询主站推荐商品信息
        Pagination<ProductInfoDTO> productInfoDTOPagination = floorElementRpc.searchProductByMainSite(param);
        if (productInfoDTOPagination != null && CollectionUtil.isNotEmpty(productInfoDTOPagination.getData())) {
            productInfoDTOList = productInfoDTOPagination.getData();
        }
        //查询非"全部"品类时，只返回主站推荐商品数据
        if (!CATEGORY_ID.equals(categoryId)) {
            return  productInfoDTOList;
        }
        logger.info("JGWRecommendProductFloorElementService-->getElement productInfoDTOList.size:{}", productInfoDTOList.size());



        MainSearchQueryParamForC queryParamForC = new MainSearchQueryParamForC();
        queryParamForC.setWordType(wordType);
        queryParamForC.setSearchWord(map.get("searchWord").toString());
        //查询主数据推荐商品信息
        List<MainSearchRecommendSkuDTO> searchRecommendSkuDTOS = floorElementRpc.getRecommendSkusByWord(queryParamForC);
        logger.info("JGWRecommendProductFloorElementService-->getElement searchRecommendSkuDTOS.size:{}", searchRecommendSkuDTOS.size());
        if (CollectionUtil.isEmpty(searchRecommendSkuDTOS)) {
            return productInfoDTOList;
        }
        //去除重复
        removeSku(productInfoDTOList, searchRecommendSkuDTOS);
        List<ProductInfoDTO> mainProductInfoList = new ArrayList<>();
        for (MainSearchRecommendSkuDTO mainSearchRecommendSkuDTO : searchRecommendSkuDTOS) {
            ProductInfoDTO productInfoDTO = new ProductInfoDTO();
            BeanUtil.copyProperties(mainSearchRecommendSkuDTO, productInfoDTO);
            productInfoDTO.setSkuPic(mainSearchRecommendSkuDTO.getSkuPicUrl());
            productInfoDTO.setSkuPrice(orderServiceRpc.getSkuJdPrice(mainSearchRecommendSkuDTO.getSkuId()));
            mainProductInfoList.add(productInfoDTO);
        }
        //主数据配置商品展示在前
        productInfoDTOList.addAll(0, mainProductInfoList);
        logger.info("JGWRecommendProductFloorElementService-->getElement productInfoDTOListEnd.size:{}", productInfoDTOList.size());
        if (productInfoDTOList.size() > PAGE_SIZE) {
            productInfoDTOList = productInfoDTOList.subList(0, PAGE_SIZE);
        }
        return productInfoDTOList;
    }

    /**
     * 替换skuName
     * searchRecommendSkuDTOS中的SKU存在productInfoDTOList 中时，去除重复
     * @param productInfoDTOList
     * @param searchRecommendSkuDTOS
     */
    private void removeSku(List<ProductInfoDTO> productInfoDTOList, List<MainSearchRecommendSkuDTO> searchRecommendSkuDTOS) {
        Map<Long, MainSearchRecommendSkuDTO> skuMap = searchRecommendSkuDTOS.stream()
                .collect(Collectors.toMap(MainSearchRecommendSkuDTO::getSkuId, mainSearchRecommendSkuDTO -> mainSearchRecommendSkuDTO));
        logger.info("JGWRecommendProductFloorElementService-->replaceSku skuMap:{}", JsonUtil.toJSONString(skuMap));
        if (skuMap == null || skuMap.isEmpty()) {
            return;
        }
        Iterator<ProductInfoDTO> iterator = productInfoDTOList.iterator();
        while (iterator.hasNext()) {
            ProductInfoDTO productInfoDTO = iterator.next();
            if (!skuMap.containsKey(productInfoDTO.getSkuId())) continue;
            if (StringUtil.isBlank(skuMap.get(productInfoDTO.getSkuId()).getSkuName())) continue;
            iterator.remove();
        }
    }
}
