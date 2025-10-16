package com.jd.newnethp.diag.front.center.script.screen;

import com.jd.newnethp.diag.common.exchange.dto.product.SkuInfoDTO;
import com.jd.newnethp.diag.common.exchange.rpc.ProductQueryRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author houkaifan.1
 * @description: 测试
 * @date 2025/09/16 11:22
 */

public class querySkuInfoScriptTest extends SingletonScript {

    @Autowired
    private ProductQueryRpc productQueryRpc;
    @Override
    public Object run(Binding binding) {
        String skuId = binding.getVariable("skuId").toString();
        SkuInfoDTO skuInfoDTO = productQueryRpc.querySkuInfo(skuId);
        return skuInfoDTO;
    }
}
