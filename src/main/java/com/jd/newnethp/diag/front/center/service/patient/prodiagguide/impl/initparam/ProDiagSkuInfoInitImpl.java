package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * 查询主站sku信息
 * @author zhangkai317
 * @data 2021年07月02日
 */
@Component("proDiagSkuInfoInit")
public class ProDiagSkuInfoInitImpl implements ProDiagInitParam {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());
    @Autowired
    private ProductInfoRpc productInfoRpc;

    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        String drugSkuIdStr = proDiagGuideContext.getParamMap().get("drugskuId")+"";
        SkuInfoVO skuInfoVO = productInfoRpc.getSkuInfoVO(drugSkuIdStr);
        if(skuInfoVO == null){
            logger.info("ProDiagSkuInfoInitImpl--> find skuInfo is null");
            return;
        }
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_SKU_INFO,skuInfoVO);
    }
}
