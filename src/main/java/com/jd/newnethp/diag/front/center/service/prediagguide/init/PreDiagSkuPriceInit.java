package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.jd.cjgexpress.utils.StringUtils;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.remote.PriceInfoServiceRpc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author liliting1
 * @Date 2023/08/11 20:56
 * @ClassName: PreDiagSkuPriceInit
 * @Description: sku价格查询
 * @Version 1.0
 */
@Component("preDiagSkuPriceInit")
public class PreDiagSkuPriceInit extends AbstractPreDiagGuideCodeInitComponent {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(PreDiagSkuPriceInit.class);

    @Autowired
    private PriceInfoServiceRpc priceInfoServiceRpc;


    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_SKU_PRICE_INFO;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Object drugSkuIdObject = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.DRUG_SKU_ID, Object.class);
        if (Objects.isNull(drugSkuIdObject)) {
            return null;
        }
        String drugSkuId = String.valueOf(drugSkuIdObject);
        if(StringUtils.isBlank(drugSkuId)){
            logger.info("PreDiagSkuPriceInit -> getPreDiagExecuteInitData,drugSkuId 为空 drugSkuId={}", drugSkuId);
            return null;
        }
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        Set<String> skuIds=new HashSet<String>(1);
        // 填充商品ID
        skuIds.add(drugSkuId);
        Map<String, String> realPriceInfo = priceInfoServiceRpc.getRealPriceInfo(skuIds);
        String skuPrice = realPriceInfo.get(drugSkuId);
        if (StringUtil.isNotBlank(skuPrice)){
            context.put(PreDiagGuideConstant.SKU_PRICE, skuPrice);
        }
        return context;
    }
}
