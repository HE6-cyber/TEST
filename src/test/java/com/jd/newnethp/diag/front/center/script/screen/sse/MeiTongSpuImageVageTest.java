package com.jd.newnethp.diag.front.center.script.screen.sse;

import com.google.common.collect.Sets;
import com.jd.gms.crs.enums.Language;
import com.jd.gms.crs.enums.Site;
import com.jd.gms.crs.enums.Terminal;
import com.jd.gms.crs.model.CrsResult;
import com.jd.gms.crs.model.Image;
import com.jd.gms.crs.request.JdRequestBuilder;
import com.jd.gms.crs.request.Request;
import com.jd.gms.crs.rpc.MaterialRpc;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.product.MaterialRpcService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.CallerInfo;
import groovy.lang.Binding;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author houkaifan.1
 * @description: 测试规格方图
 * @date 2025/09/15 14:09
 */

public class MeiTongSpuImageVageTest extends SingletonScript {


    @Autowired
    private MaterialRpc materialRpc;


    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassMeiTongSpuImageVega-->inter={}", JsonUtil.toJSONString(binding));
        String skuid = (String) binding.getVariable("skuid");
        Set<String> skuSet = new HashSet<>();
        skuSet.add(skuid);
        Request<String> request = JdRequestBuilder.newBuilder("health_newnethpfront")
                .site(Site.JD_COM)         // 根据申请站点配置
                .language(Language.ZH)     // 根据申请语言配置
                .terminal(Terminal.APP)    // 根据申请终端配置，主站默认用PC
                //Set类型，写入集合即可，r(长图),a(区域主图),d(方图),hc(健康合规图),per(健康个性化图片),phc(处方药合规图) ppyjhx(拍拍以旧换新)hyj（扶摇合约机定制主图）kzh（星巴克客制化商品图）glass（配镜主图素材）
                .addExtension("imageTypeSet", Sets.newHashSet("d"))
                .skuIds(skuSet)
                .build();
        logger.info("MaterialRpcServiceImpl-->queryImage-->request:{}", JsonUtil.toJSONString(request));
        CrsResult<String, List<Image>> result = materialRpc.queryImage(request);
        logger.info("MaterialRpcServiceImpl-->queryImage-->result:{}", JsonUtil.toJSONString(result));
        if (result == null || !result.isSuccess()) {
            throw new RuntimeException("接口请求异常");
        }
        return result.getResultMap();
    }

}