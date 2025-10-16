package com.jd.newnethp.diag.front.center.service.rpc.healthlab.impl;

import com.jd.ais.health.domain.dto.GrantAuthForPatientDataDto;
import com.jd.ais.health.domain.param.GrantAuthForPatientDataParam;
import com.jd.health.lab.contract.AiBloodSugarService;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.healthlab.HealthLabService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.trade.basis.base.ResultBuilder;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class HealthLabServiceImpl implements HealthLabService {
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private AiBloodSugarService aiBloodSugarService;
    @Override
    @JProfiler(jKey = "rpc.HealthLabServiceImpl.AiBloodSugarService.grantAuthForPatientData", mState = {JProEnum.TP, JProEnum.FunctionError})
    public GrantAuthForPatientDataDto grantAuthForPatientData(GrantAuthForPatientDataParam param) {
        if(Objects.isNull(param)){
            return null;
        }
        logger.info("HealthLabServiceImpl-->grantAuthForPatientData param={}", JsonUtil.toJSONString(param));
        ResultBuilder<GrantAuthForPatientDataDto> result = aiBloodSugarService.grantAuthForPatientData(param);
        logger.info("HealthLabServiceImpl-->grantAuthForPatientData result={}", JsonUtil.toJSONString(result));
        if(result !=null && Integer.valueOf(0).equals(result.getCode()) && result.getData()!=null){
            return result.getData();
        }
        return null;
    }
}
