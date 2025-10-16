package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.alibaba.fastjson.JSON;
import com.jd.cjgexpress.utils.StringUtils;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.rpc.remote.PriceInfoServiceRpc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * @Author zhangqi1011
 * @Date 2023/2/15 16:59
 * @PackageName: com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit
 * @ClassName: PageDisplaySkuPriceInit
 * @Description: 初始化skuId的价格信息
 * @Version 1.0
 */
@Component("pageDisplaySkuPriceInit")
public class PageDisplaySkuPriceInit implements PageDisplayInitData {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(PageDisplaySkuPriceInit.class);

    @Autowired
    private PriceInfoServiceRpc priceInfoServiceRpc;

    /**
     * 初始化数据
     *
     * @param pageDisplayContext
     */
    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        Object drugSkuIdObject = pageDisplayContext.getParamMap().get("drugskuId");
        if (Objects.isNull(drugSkuIdObject)) {
            logger.info("PageDisplaySkuPriceInit -> initData, drugSkuIdObject={}", JSON.toJSONString(drugSkuIdObject));
            return;
        }
        String drugSkuId = String.valueOf(drugSkuIdObject);
        if(StringUtils.isBlank(drugSkuId)){
            logger.info("PageDisplaySkuPriceInit -> initData,drugSkuId 为空 drugSkuId={}", drugSkuId);
            return;
        }
        Set<String> skuIds=new HashSet<String>(1);
        // 填充商品ID
        skuIds.add(drugSkuId);
        Map<String, String> realPriceInfo = priceInfoServiceRpc.getRealPriceInfo(skuIds);
        String skuPrice = realPriceInfo.get(drugSkuId);
        pageDisplayContext.put(PageDisplayConstant.SKU_PRICE, skuPrice);
    }
}
