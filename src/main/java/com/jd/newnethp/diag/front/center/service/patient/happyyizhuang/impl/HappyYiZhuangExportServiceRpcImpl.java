package com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.impl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.LvtongBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.HappyYiZhuangExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.happyyizhuang.rpc.HappyYiZhuangExportRpc;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HappyYiZhuangExportServiceRpcImpl implements HappyYiZhuangExportServiceRpc {

    /** 日志 */
    private Logger logger = LogUtil.getLogger(getClass());

    /** 绿通门诊同步权益次数接口*/
    @Autowired
    private HappyYiZhuangExportRpc yiZhuangExportRpc;

    @Override
    public Boolean decrHappyYiZhuangLvtongOutpatientDepatment(LvtongBeneficialDTO beneficialDTO) {
        logger.info("HappyYiZhuangExportServiceRpcImpl-->decrHappyYiZhuangLvtongOutpatientDepatment,入参LvtongBeneficialDTO={}", JsonUtil.toJSONString(beneficialDTO));
        return yiZhuangExportRpc.syncLvtongTimes(beneficialDTO);
    }
}
