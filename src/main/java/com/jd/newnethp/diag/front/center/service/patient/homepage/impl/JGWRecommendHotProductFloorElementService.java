package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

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
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorElementRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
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
@Service("JGWRecommendHotProduct")
public class JGWRecommendHotProductFloorElementService implements FloorElementService {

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


    private static final Integer PAGE_SIZE = 10;

    private static final Long LOCATION_ID_HOT_PRODUCT = 173231606L;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.JGWRecommendHotProductFloorElementService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        if (map.get("wordType") == null || map.get("searchWord") == null) {
            logger.info("JGWRecommendProductFloorElementService-->getElement param is null");
            return null;
        }
        // 文档地址 https://cf.jd.com/pages/viewpage.action?pageId=856972737
        MainSearchQueryParamForC queryParamForC = new MainSearchQueryParamForC();
        queryParamForC.setWordType(Integer.parseInt(map.get("wordType").toString()));
        queryParamForC.setSearchWord(map.get("searchWord").toString());
        queryParamForC.setLocationId(LOCATION_ID_HOT_PRODUCT);
        //查询主数据推荐商品信息
        List<MainSearchRecommendSkuDTO> searchRecommendSkuDTOS = floorElementRpc.getRecommendSkusByWord(queryParamForC);
        logger.info("JGWRecommendHotProductFloorElementService-->getElement searchRecommendSkuDTOS.size:{}", searchRecommendSkuDTOS.size());
        if (CollectionUtil.isEmpty(searchRecommendSkuDTOS)) {
            return null;
        }
        List<ProductInfoDTO> productInfoDTOList = new ArrayList<>();
        //去除重复
        List<ProductInfoDTO> mainProductInfoList = new ArrayList<>();
        for (MainSearchRecommendSkuDTO mainSearchRecommendSkuDTO : searchRecommendSkuDTOS) {
            ProductInfoDTO productInfoDTO = new ProductInfoDTO();
            BeanUtil.copyProperties(mainSearchRecommendSkuDTO, productInfoDTO);
            productInfoDTO.setSkuPic(mainSearchRecommendSkuDTO.getSkuPicUrl());
            productInfoDTO.setSkuPrice(orderServiceRpc.getSkuJdPrice(mainSearchRecommendSkuDTO.getSkuId()));
            productInfoDTOList.add(productInfoDTO);
        }
        logger.info("JGWRecommendHotProductFloorElementService-->getElement productInfoDTOListEnd.size:{}", productInfoDTOList.size());
        if (productInfoDTOList.size() > PAGE_SIZE) {
            productInfoDTOList = productInfoDTOList.subList(0, PAGE_SIZE);
        }
        return productInfoDTOList;
    }

}
