package com.jd.newnethp.diag.front.center.service.grayscale.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.PageABTestBusinessService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 权益ab
 */
@Component("proDiagBeneficialIdABTestBusinessImpl")
public class ProDiagBeneficialIdABTestBusinessImpl implements PageABTestBusinessService {

    /**
     * 用户权益服务
     */
    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Override
    public String abTest(PageABTestDTO pageABTestDTO, JSONObject abConfig, String testId) {
        String paramKey = abConfig.getString("paramKey");
        Map<String,Object> paramMap = pageABTestDTO.getParamMap();
        Object beneficialId = paramMap.get(paramKey);
        if(beneficialId != null){
            UserBeneficialDTO userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(pageABTestDTO.getPin(), Long.valueOf(paramMap.get("beneficialId").toString()));
            if(userBeneficialDTO == null){
                return testId;
            }
            testId = testId+(userBeneficialDTO.getBeneficialProvider() == null ? "" : userBeneficialDTO.getBeneficialProvider());
        }
        return testId;
    }
}
