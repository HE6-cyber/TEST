package com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.impl;

import com.jd.gms.GoodsTypeDiscerner;
import com.jd.gms.crs.enums.Language;
import com.jd.gms.crs.enums.Site;
import com.jd.gms.crs.enums.Terminal;
import com.jd.gms.crs.model.CrsResult;
import com.jd.gms.crs.request.Request;
import com.jd.gms.crs.request.RequestBuilder;
import com.jd.gms.crs.rpc.ProductRpc;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.patient.ant.dto.SkuInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * @author wangmeng247
 * @date 2019/11/18 16:14:57
 */
@Service
public class ProductInfoRpcImpl implements ProductInfoRpc {

    private Logger logger = LogUtil.getLogger(ProductInfoRpcImpl.class);

    @Resource
    ProductRpc productRpc;
    /**
     * 订单服务
     */
    @Autowired
    OrderServiceRpc orderServiceRpc;

    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;

    /**
     * 系统码
     */
    private static final String SYSTEM_KEY = "health_newnethpfront";

    /**
     *
     */
    private static final String vender_id = "vender_id";
    private static final String isCanUseDQ = "isCanUseDQ";
    private static final String isCanUseJQ = "isCanUseJQ";
    private static final String category_id = "category_id";
    private static final String category_id1 = "category_id1";
    private static final String category_id2 = "category_id2";
    private static final String img_dfs_url = "img_dfs_url";
    private static final String sku_name = "sku_name";
    private static final String product_name = "product_name";
    private static final String item_id = "item_id";
    private static final String shop_id = "shop_id";
    private static final String spu_id = "spu_id";
    private static final String isGlobalPurchase = "isGlobalPurchase";
    private static final String vender_bizid = "vender_bizid";
    private static final String IsSXQJ = "IsSXQJ";
    private static final String msbybt = "msbybt";
    private static final String sku_status = "sku_status";

    /**
     * @param skuId
     * @return
     */
    @JProfiler(jKey = "newnethp-diag-front-center.ProductInfoRpcImpl.getSkuInfoVO", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public SkuInfoVO getSkuInfoVO(String skuId) {
        SkuInfoVO skuInfoVO = null;
        Set<String> skuIdSet = new HashSet<>();
        skuIdSet.add(skuId);
        Request<String> request = RequestBuilder.newBuilder(Language.ZH, SYSTEM_KEY)
                .skuIds(skuIdSet)
                .site(Site.JD_COM)
                .language(Language.ZH)
                .terminal(Terminal.PC)
                .build();
        logger.info("ProductInfoRpcImpl-->SkuInfoVO-->request:{}",JsonUtil.toJSONString(request));
        CrsResult<String,Map<String,String>> crsResult = productRpc.querySku(request);
        logger.info("ProductInfoRpcImpl-->SkuInfoVO-->crsResult:{}",JsonUtil.toJSONString(crsResult));
        if (crsResult != null && crsResult.isSuccess()){
            Map<String,String> result = crsResult.getValue(skuId);
            logger.info("ProductInfoRpcImpl-->SkuInfoVO-->skuId:{},result:{}",skuId,JsonUtil.toJSONString(result));
            if (!CollectionUtils.isEmpty(result)){
                skuInfoVO = skuMapToSkuInfoVO(skuId, result);
            }
        }
        return skuInfoVO;
    }

    @Override
    public SkuInfoDTO getSkuInfoDTOForAnt(SkuInfoDTO skuInfoDTO) {
        String skuId = skuInfoDTO.getSkuId().toString();
        Set<String> skuIdSet = new HashSet<>();
        skuIdSet.add(skuId);
        Request<String> request = RequestBuilder.newBuilder(Language.ZH, SYSTEM_KEY)
                .skuIds(skuIdSet)
                .site(Site.JD_COM)
                .language(Language.ZH)
                .terminal(Terminal.PC)
                .build();
        logger.info("ProductInfoRpcImpl-->getSkuInfoDTOForAnt-->request:{}",JsonUtil.toJSONString(request));
        CrsResult<String,Map<String,String>> crsResult = productRpc.querySku(request);
        logger.info("ProductInfoRpcImpl-->getSkuInfoDTOForAnt-->crsResult:{}",JsonUtil.toJSONString(crsResult));
        if (crsResult != null && crsResult.isSuccess()){
            Map<String,String> result = crsResult.getValue(skuId);
            logger.info("ProductInfoRpcImpl-->getSkuInfoDTOForAnt-->skuId:{},result:{}",skuId,JsonUtil.toJSONString(result));
            if (!CollectionUtils.isEmpty(result)){
                skuInfoDTO.setSkuImgUrl(result.get(img_dfs_url));
                skuInfoDTO.setSkuName(result.get(sku_name));
                skuInfoDTO.setProductName(result.get(product_name));
            }
        }

        BigDecimal jdPrice = orderServiceRpc.getSkuJdPrice(skuInfoDTO.getSkuId());
        skuInfoDTO.setJdPrice(jdPrice);

        return skuInfoDTO;
    }

    @Override
    public Integer getGoodsType(Long skuId) {
        try {
            // 返回结果就是识别出的商品类型   10：自营
            int goodsType = goodsTypeDiscerner.discern(skuId);
            logger.info("ProductInfoRpcImpl-->isOperateOwnBusiness drugSkuId:{},goodsType{}",skuId,goodsType);
            if(goodsType == 10){
                return goodsType;
            }else {
                return 0;
            }
        }catch (Exception e){
            logger.error("ProductInfoRpcImpl-->isOperateOwnBusiness error",e);
        }
        return 0;
    }

    private SkuInfoVO skuMapToSkuInfoVO(String skuId, Map<String, String> result) {
        SkuInfoVO skuInfoVO = new SkuInfoVO();
        skuInfoVO.setCanUseDQ(NumberUtil.toInt(result.get(isCanUseDQ),1));
        skuInfoVO.setCanUseJQ(NumberUtil.toInt(result.get(isCanUseJQ), 1));
        skuInfoVO.setSkuId(skuId);
        skuInfoVO.setVenderId(Integer.valueOf(NumberUtil.toInt(result.get(vender_id),0)));
        skuInfoVO.setCid(Integer.valueOf(NumberUtil.toInt(result.get(category_id),0)));
        skuInfoVO.setCid1(NumberUtil.toInt(result.get(category_id1), 0));
        skuInfoVO.setCid2(NumberUtil.toInt(result.get(category_id2), 0));
        skuInfoVO.setItemId(StringUtil.isNotBlank(result.get(item_id)) ? result.get(item_id) : "-1");
        skuInfoVO.setShopId(StringUtil.isNotBlank(result.get(shop_id)) ? result.get(shop_id) : "");
        skuInfoVO.setSkuName(StringUtil.isNotBlank(result.get(sku_name)) ? result.get(sku_name) : "");
        skuInfoVO.setProductName(StringUtil.isNotBlank(result.get(product_name)) ? result.get(product_name) : "");
        skuInfoVO.setSkuImgUrl(result.get(img_dfs_url));
        skuInfoVO.setSpuId(StringUtil.isNotBlank(result.get(spu_id)) ? result.get(spu_id) : "");
        skuInfoVO.setIsGlobalPurchase(NumberUtil.toInt(result.get(isGlobalPurchase),1));
        skuInfoVO.setVenderBizid(result.get(vender_bizid));
        skuInfoVO.setSkuStatus(Integer.valueOf(NumberUtil.toInt(result.get(sku_status),0)));
        skuInfoVO.setMsbybt(result.get(msbybt));
        skuInfoVO.setSxqj(result.get(IsSXQJ));
        return skuInfoVO;
    }
}
