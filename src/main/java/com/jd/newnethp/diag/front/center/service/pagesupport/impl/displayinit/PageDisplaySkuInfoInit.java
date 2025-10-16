package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.jd.cjgexpress.utils.StringUtils;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 商品sku查询
 * @author zhangkai317
 * @date 2022年06月20日
 */
@Component("pageDisplaySkuInfoInit")
public class PageDisplaySkuInfoInit implements PageDisplayInitData {

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private ProductInfoRpc productInfoRpc;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        Object drugskuIdObject = pageDisplayContext.getParamMap().get("drugskuId");
        if (Objects.isNull(drugskuIdObject)) {
            return;
        }
        String drugskuId = String.valueOf(drugskuIdObject);

        if(StringUtils.isBlank(drugskuId)){
            return;
        }
        SkuInfoVO skuInfoVO = productInfoRpc.getSkuInfoVO(drugskuId);
        if(skuInfoVO == null){
            logger.info("PageDisplaySkuInfoInit--> find skuInfo is null");
            return;
        }
        Integer goodsType = productInfoRpc.getGoodsType(Long.valueOf(skuInfoVO.getSkuId()));
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SKU_INFO,skuInfoVO);
        if(Objects.nonNull(goodsType)){
            pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SKU_GOODS_TYPE,goodsType);
        }
    }

}
