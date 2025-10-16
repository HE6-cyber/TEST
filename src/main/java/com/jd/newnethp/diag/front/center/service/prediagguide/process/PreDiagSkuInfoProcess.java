package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.PageDisplaySkuPriceInit;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component("preDiagSkuInfoProcess")
public class PreDiagSkuInfoProcess extends AbstractPreDiagGuideCodeProcessComponent{

    private static final Logger logger = LoggerFactory.getLogger(PageDisplaySkuPriceInit.class);

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_SKU_INFO_SYMPTOM;
    }

    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        SkuInfoVO skuInfoVO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_SKU_INFO, SkuInfoVO.class);
        if(Objects.isNull(skuInfoVO) || Objects.isNull(skuInfoVO.getSkuName())){
            logger.info("PreDiagSkuInfoProcess -> getPreDiagExecuteProcessData, skuInfoVO is null");
            return null;
        }
        Object price = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.SKU_PRICE, Object.class);
        if (Objects.isNull(price)){
            logger.info("PreDiagSkuInfoProcess -> getPreDiagExecuteProcessData, price is null");
            return null;
        }
        ProcessComponentModel build = ProcessComponentModel.builder()
                .action(getAction(config))
                .text(config.getString(PreDiagGuideConstant.TEXT))
                .build();
        Map extendData = config.getObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA, new TypeReference<ConcurrentMap<String, Object>>(){});
        extendData.put("skuImgUrl",skuInfoVO.getSkuImgUrl());
        extendData.put("skuPrice",price);
        extendData.put("skuName",skuInfoVO.getSkuName());
        extendData.put("jumpUrl",extendData.get("jumpUrl").toString().replace("${skuId}",skuInfoVO.getSkuId()));

        build.putAllExtendData(extendData);
        return build;
    }
}
