package com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.impl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.settlement.purse.export.dto.ExternalBeneficialInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.SurplusTimesServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.rpc.SurplusTimesRpc;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SurplusTimesServiceRpcImpl implements SurplusTimesServiceRpc {
    /** 日志 */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private SurplusTimesRpc timesRpc;

    @Override
    public ExternalBeneficialInfoDTO queryBeneficalResidueCount(String ownerPin, Long beneficialId) {
        return timesRpc.queryBeneficalResidueCount(ownerPin,beneficialId);
    }
}
