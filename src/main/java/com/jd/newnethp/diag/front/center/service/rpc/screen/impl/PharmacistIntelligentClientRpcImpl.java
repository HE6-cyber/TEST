package com.jd.newnethp.diag.front.center.service.rpc.screen.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.screen.PharmacistIntelligentClientRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.diag.client.pharmacistintelligentanster.dto.DrugScaleInfoDTO;
import com.jdh.nethp.doctor.diag.client.pharmacistintelligentanster.param.QueryDrugParam;
import com.jdh.nethp.doctor.diag.client.pharmacistintelligentanster.service.PharmacistIntelligentClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class PharmacistIntelligentClientRpcImpl implements PharmacistIntelligentClientRpc {

    @Autowired
    private PharmacistIntelligentClient pharmacistIntelligentClient;


    @Override
    @JProfiler(jKey = "PharmacistIntelligentClientRpcImpl.queryDrugScaleInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DrugScaleInfoDTO> queryDrugScaleInfo(QueryDrugParam param) {
        log.info("PharmacistIntelligentClientRpcImpl.queryDrugScaleInfo param={}", JsonUtil.toJSONString(param));
        try {
            JsfResult<List<DrugScaleInfoDTO>> jsfResult = pharmacistIntelligentClient.queryDrugScaleInfo(new NhpClientInfo(),param);
            log.info("PharmacistIntelligentClientRpcImpl.queryDrugScaleInfo result={}",JsonUtil.toJSONString(jsfResult));
            if (Objects.isNull(jsfResult) || !jsfResult.isSuccess() || Objects.isNull(jsfResult.getData())){
                return new ArrayList<>();
            }
            return jsfResult.getData();
        }catch (Throwable ex){
            log.error("PharmacistIntelligentClientRpcImpl.queryDrugScaleInfo ex",ex);
            return new ArrayList<>();
        }
    }
}
