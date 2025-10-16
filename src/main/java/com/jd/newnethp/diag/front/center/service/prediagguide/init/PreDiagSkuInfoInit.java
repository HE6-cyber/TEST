package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.cjgexpress.utils.StringUtils;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 商品sku查询
 * @author liliting
 * @date 2023年08月10日
 */
@Component("preDiagSkuInfoInit")
public class PreDiagSkuInfoInit  extends AbstractPreDiagGuideCodeInitComponent {

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private ProductInfoRpc productInfoRpc;


    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return  PreDiagComponentEnum.INIT_SKU_INFO;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Object drugSkuIdObject = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.DRUG_SKU_ID, Object.class);
        if (Objects.isNull(drugSkuIdObject)) {
            return null;
        }
        String drugskuId = String.valueOf(drugSkuIdObject);

        if(StringUtils.isBlank(drugskuId)){
            return null;
        }
        SkuInfoVO skuInfoVO = productInfoRpc.getSkuInfoVO(drugskuId);
        if(skuInfoVO == null){
            logger.info("PreDiagSkuInfoInit--> find skuInfo is null");
            return null;
        }
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();

        Integer goodsType = productInfoRpc.getGoodsType(Long.valueOf(skuInfoVO.getSkuId()));
        context.put(PreDiagGuideConstant.CONTEXT_SKU_INFO,skuInfoVO);
        if(Objects.nonNull(goodsType)){
            context.put(PageDisplayConstant.CONTEXT_PARAM_SKU_GOODS_TYPE,goodsType);
        }
        logger.info("PreDiagSkuInfoInit--> context={}", JsonUtil.toJSONString(context));
        return context;

    }
}
