package com.jd.newnethp.diag.front.center.service.patient.checkrule.reminddrugskurxcheckruleserviceimpl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.cps.center.export.dto.advise.ProductAdviseDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.RemindDrugSkuRxParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugSkuStatusDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.RemindDrugSkuConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.RemindDrugSkuRxCheckRuleService;
import com.jd.newnethp.diag.front.center.service.patient.cps.ProductAdviseService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 非合作sku
 * author zhangshaodi
 *
 * @date 2022/8/28 15:59
 */
@Service("isCooperateProduct")
public class IsCooperateProductImpl implements RemindDrugSkuRxCheckRuleService {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private ProductAdviseService productAdviseService;
    @Override
    public DrugSkuStatusDTO checkRule(RemindDrugSkuRxParam remindDrugSkuRxParam, RemindDrugSkuConfigDTO remindDrugSkuConfigDTO) {
        DrugSkuStatusDTO drugSkuStatusDTO = new DrugSkuStatusDTO();
        drugSkuStatusDTO.setWhetherRemind(false);
        if(remindDrugSkuConfigDTO.getCheckCooperateProduct() != null && !remindDrugSkuConfigDTO.getCheckCooperateProduct()){
            logger.info("IsCooperateProductImpl-->checkRule checkCooperateProduct is false,not check cooperateProduct");
            drugSkuStatusDTO.setContinueOrNot(true);
            return drugSkuStatusDTO;
        }

        ProductAdviseDTO productAdviseDTO = productAdviseService.queryProductAdviseInfoBySkuId(remindDrugSkuRxParam.getDrugSkuId(), "JD8888");
        if(productAdviseDTO == null){
            logger.info("IsCooperateProductImpl-->checkRule is not cooperateProduct return true");
            drugSkuStatusDTO.setContinueOrNot(true);
            return drugSkuStatusDTO;
        }
        logger.info("IsCooperateProductImpl-->checkRule cooperateProduct return false do nothing");
        drugSkuStatusDTO.setContinueOrNot(false);
        return drugSkuStatusDTO;
    }
}
