package com.jd.newnethp.diag.front.center.service.patient.checkrule.reminddrugskurxcheckruleserviceimpl;

import com.jd.health.triage.api.domain.IntentResultBo;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.export.dto.param.RemindDrugSkuRxParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugSkuStatusDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.RemindDrugSkuConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.RemindDrugSkuRxCheckRuleService;
import com.jd.newnethp.diag.front.center.service.rpc.triage.IntentRecognitionServiceRpc;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 是否有购药意图
 * author zhangshaodi
 *
 * @date 2022/8/28 16:07
 */
@Service("isHaveBuyDrugIntent")
public class IsHaveBuyDrugIntentImpl implements RemindDrugSkuRxCheckRuleService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private IntentRecognitionServiceRpc intentRecognitionServiceRpc;
    @Override
    public DrugSkuStatusDTO checkRule(RemindDrugSkuRxParam remindDrugSkuRxParam, RemindDrugSkuConfigDTO remindDrugSkuConfigDTO) {
        DrugSkuStatusDTO drugSkuStatusDTO = new DrugSkuStatusDTO();
        drugSkuStatusDTO.setWhetherRemind(false);

        if(remindDrugSkuConfigDTO.getCheckBuyDrugIntent() != null && !remindDrugSkuConfigDTO.getCheckBuyDrugIntent()){
            logger.info("IsAppointBusinessSceneImpl-->checkRule CheckAppointBusinessScene is false,not check appointBusinessScene");
            drugSkuStatusDTO.setContinueOrNot(true);
            return drugSkuStatusDTO;
        }

        IntentResultBo intentResult = intentRecognitionServiceRpc.getIntentResult(remindDrugSkuRxParam.getUserPin(), 0L, remindDrugSkuRxParam.getDiseaseDesc());
        if(intentResult == null){
            logger.info("IsHaveBuyDrugIntentImpl--checkRule intentResult is null not haveBuyDrugIntent");
            drugSkuStatusDTO.setContinueOrNot(false);
            return drugSkuStatusDTO;
        }
        Long intentId = intentResult.getIntentId();
        if (intentId == 0L){
            logger.info("IsHaveBuyDrugIntentImpl--checkRule haveBuyDrugIntent");
            drugSkuStatusDTO.setContinueOrNot(true);
            return drugSkuStatusDTO;
        }
        logger.info("IsHaveBuyDrugIntentImpl--checkRule not haveBuyDrugIntent");
        drugSkuStatusDTO.setContinueOrNot(false);
        return drugSkuStatusDTO;
    }
}
