package com.jd.newnethp.diag.front.center.service.rpc.medicine.impl;

import com.jd.medicine.b2c.app.domain.AddressRequestDto;
import com.jd.medicine.b2c.app.domain.nethp.SkuInfoDto;
import com.jd.medicine.b2c.app.domain.nethp.response.DrugAvailableResponse;
import com.jd.medicine.b2c.app.outexport.NethpPrescriptDrugQueryExport;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.NethpPrescriptDrugQueryExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 大药房接口判断该SKU是否无法开方
 * author zhangshaodi
 *
 * @date 2022/8/24 18:16
 */
@Service
public class NethpPrescriptDrugQueryExportRpcImpl implements NethpPrescriptDrugQueryExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private NethpPrescriptDrugQueryExport nethpPrescriptDrugQueryExport;
    @Override
    @JProfiler(jKey = "com.jd.medicine.b2c.app.outexport.NethpPrescriptDrugQueryExport.queryDrugsAvailability", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Map<Long, DrugAvailableResponse> queryDrugsAvailability(String userPin,List<SkuInfoDto> skuList, AddressRequestDto addressRequestDto) {
        try {
            logger.info("NethpPrescriptDrugQueryExportRpcImpl--queryDrugsAvailability skuList={},addressRequestDto={}", JsonUtil.toJSONString(skuList),JsonUtil.toJSONString(addressRequestDto));
            JsfResult<Map<Long, DrugAvailableResponse>> result = nethpPrescriptDrugQueryExport.queryDrugsAvailability(skuList, addressRequestDto);
            logger.info("NethpPrescriptDrugQueryExportRpcImpl--queryDrugsAvailability result={}",JsonUtil.toJSONString(result));
            if(result !=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
                return result.getData();
            }
        }catch (Exception e){
            logger.error("NethpPrescriptDrugQueryExportRpcImpl--queryDrugsAvailability-> Error!",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.NETHP_PRESCRIPT_DRUG_QUERY_EXPORT_QUERY_DRUGS_AVAILABILITY,
                    System.currentTimeMillis(),
                    String.format("大药房接口判断该SKU是否无法开方异常。活动id=%s,userPin=%s", MDC.get(SystemConstant.RX_LOGID),userPin));
        }
        return new HashMap<Long, DrugAvailableResponse>();
    }
}
