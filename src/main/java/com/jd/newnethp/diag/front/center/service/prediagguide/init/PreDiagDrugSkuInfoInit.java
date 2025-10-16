package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.drug.BpDrugInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.remote.PriceInfoServiceRpc;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugDetailInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentMap;

/**
 * 构造商品sku相关信息（包括商品名称、价格、图片）
 */
@Component("preDiagDrugSkuInfoInit")
@Slf4j
public class PreDiagDrugSkuInfoInit extends AbstractPreDiagGuideCodeInitComponent {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private BpDrugInfoExportRpc bpDrugInfoExportRpc;
    @Resource
    private ProductInfoRpc productInfoRpc;
    @Resource
    private PriceInfoServiceRpc priceInfoServiceRpc;
    @Resource
    private DuccUtil duccUtil;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_DRUG_SKU_INFO;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Object drugSkuId = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.DRUG_SKU_ID, Object.class);
        if (drugSkuId == null){
            return null;
        }
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        try {
            SkuInfoVO drugSkuInfo = productInfoRpc.getSkuInfoVO(drugSkuId.toString());
            logger.info("PreDiagDrugSkuInfoInit->getPreDiagExecuteInitData,drugSkuInfo={}",JsonUtil.toJSONString(drugSkuInfo));
            //拼接药品说明书上的药品sku展示的相关参数
            String skuImgUrl = drugSkuInfo.getSkuImgUrl();
            Map<String, String> skuMap = priceInfoServiceRpc.getRealPriceInfo(new HashSet<>(Arrays.asList(drugSkuInfo.getSkuId())));
            if(MapUtils.isNotEmpty(skuMap) && StringUtil.isNotBlank(skuImgUrl) && StringUtil.isNotBlank(drugSkuInfo.getSkuName()) && StringUtil.isNotBlank(drugSkuInfo.getSkuId())){
                skuImgUrl = "https://img13.360buyimg.com/imagetools/" + skuImgUrl;
                Map skuInfoMap = new HashMap();
                skuInfoMap.put("skuImgUrl",skuImgUrl);
                skuInfoMap.put("skuName",drugSkuInfo.getSkuName());
                skuInfoMap.put("skuId",drugSkuInfo.getSkuId());
                skuInfoMap.put("skuPrice",skuMap.get(drugSkuInfo.getSkuId()));
                context.put(PreDiagGuideConstant.CONTEXT_SKU_INFO_MAP,skuInfoMap);
            }
        }catch (Exception e){
            logger.error("PreDiagDrugSkuInfoInit->getPreDiagExecuteInitData,error",e);
            return null;
        }
        return context;
    }
}
