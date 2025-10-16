package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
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
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentMap;

@Component("preDiagDrugInfoInit")
@Slf4j
public class PreDiagDrugInfoInit extends AbstractPreDiagGuideCodeInitComponent {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private BpDrugInfoExportRpc bpDrugInfoExportRpc;
    @Resource
    private ProductInfoRpc productInfoRpc;
    @Resource
    private PriceInfoServiceRpc priceInfoServiceRpc;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_DRUG_INFO;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Object drugSkuId = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.DRUG_SKU_ID, Object.class);
        if (drugSkuId == null){
            return null;
        }
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        try {
            DrugDetailInfoDTO bpDrugDetailInfo = bpDrugInfoExportRpc.getBpDrugDetailInfo(Long.valueOf(drugSkuId.toString()));
            if (bpDrugDetailInfo == null){
                return null;
            }
            Map<String, String> drugInfoMap = bpDrugDetailInfo.getDrugInfoMap();
            if(Objects.nonNull(drugInfoMap)){
                context.put(PreDiagGuideConstant.DRUG_INFO_MAP,drugInfoMap);
            }
            String pageFrom = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.PAGE_FROM, String.class);
            if(Objects.nonNull(pageFrom)){
                context.put(PreDiagGuideConstant.PAGE_FROM,pageFrom);
            }
        }catch (Exception e){
            logger.error("PreDiagDrugInfoInit->getPreDiagExecuteInitData,error",e);
            return null;
        }
        return context;
    }
}
