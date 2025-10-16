package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.check;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.CheckCardShowRuleService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.rpc.ai.IntentIdentificationExportRpc;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @Classname CheckDiseaseDescImpl
 * @Description 校验主诉描述所述分类是否满足要求
 * @Date 2022/12/14 2:38 下午
 * @Created by xuheng
 */
@Service("checkDiseaseDesc")
public class CheckDiseaseDescImpl implements CheckCardShowRuleService {

    private static final Logger logger = LogUtil.getLogger(CheckDiseaseDescImpl.class);

    @Autowired
    private IntentIdentificationExportRpc intentIdentificationExportRpc;

    @Override
    public boolean runCheck(SubmitOrderCardInfo cardConfigInfo, DoctorSKUDTO doctorSku, DoctorDiagDTO doctorDiag, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardContext submitOrderCardContext) {
        try{
            String desc = submitOrdersCardParam.getDiseaseDesc();
            // 使用缓存接口
            String covid19 = intentIdentificationExportRpc.isCovid19(desc);
            return !Objects.equals("0",covid19);
        }catch (Exception e){
            logger.error("CheckDiseaseDescImpl->runCheck->intentIdentification error",e);
        }

        return false;
    }
}
