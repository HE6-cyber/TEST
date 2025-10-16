package com.jd.newnethp.diag.front.center.service.patient.configBits.ConfigBitsLabelRuleServiceImpl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.export.dto.ConfigBitsDTO;
import com.jd.newnethp.diag.front.center.service.patient.configBits.ConfigBits;
import com.jd.newnethp.diag.front.center.service.patient.configBits.ConfigBitsContext;
import com.jd.newnethp.diag.front.center.service.patient.configBits.ConfigBitsLabelRuleService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/5/8 17:00
 */
@Service("exclusiveForPlus")
public class ExclusiveForPlusImpl implements ConfigBitsLabelRuleService {
    private Logger logger = LogUtil.getLogger(ExclusiveForPlusImpl.class);
    private static final String SUPPLEMENT_KEY = "plus";
    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Autowired
    private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc;


    @Override
    public Boolean runCheck(ConfigBitsDTO configBitsDTO, ConfigBits configBits, ConfigBitsContext preDiagContext, Map<String, JSONObject> supplementConfig) {
        logger.info("ExclusiveForPlusImpl-->runCheck userPin={}",preDiagContext.getUserPin());

        try {
//            Boolean plus = beneficialJdPlusExportServiceRpc.isPlus(preDiagContext.getUserPin());
//            if(!plus){
//                logger.info("ExclusiveForPlusImpl-->runCheck userBeneficialDTOS is not plus userPin={}",preDiagContext.getUserPin());
//                return false;
//            }

            List<UserBeneficialDTO> userBeneficialDTOS = userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials(preDiagContext.getUserPin());
            UserBeneficialDTO userBeneficialDTO = UserBeneficialUtil.getSumCountBeneficial(userBeneficialDTOS);
            if(Objects.nonNull(userBeneficialDTO)){
                configBitsDTO.setInitialPrice(configBits.getPrice());
                configBitsDTO.setPrice(new BigDecimal(0));
                configBitsDTO.setCardLabel("PLUS专享");
                configBitsDTO.setTotalCount(userBeneficialDTO.getTotalCount());
                configBitsDTO.setResidueCount(userBeneficialDTO.getResidueCount());
                configBitsDTO.setBeneficialId(userBeneficialDTO.getBeneficialId());
                configBitsDTO.setBeneficialProvider(userBeneficialDTO.getBeneficialProvider());
                if(MapUtils.isNotEmpty(supplementConfig) && Objects.nonNull(supplementConfig.get(SUPPLEMENT_KEY))){
                    JSONObject jsonObject = supplementConfig.get(SUPPLEMENT_KEY);
                    configBitsDTO.setCardLabel(jsonObject.getString("cardLabel"));
                    configBitsDTO.setInitialPrice(new BigDecimal(jsonObject.getString("initialPrice")));
                    configBitsDTO.setPrice(new BigDecimal(jsonObject.getString("price")));
                }
                logger.info("ExclusiveForPlusImpl-->userPin={},展示PLUS专享",preDiagContext.getUserPin());
                return true;
            }
        } catch (Exception e) {
            logger.error("ExclusiveForPlusImpl-->runCheck query queryUseableJdPlusBeneficials error",e);
        }
        logger.info("ExclusiveForPlusImpl-->runCheck return false userPin={}",preDiagContext.getUserPin());
        return false;
    }

    /**
     * 校验plus用户权益是否有效
     *
     * @param userBeneficialDTO 权益信息
     * @return
     */
    private Boolean validatePlusUserBeneficial(UserBeneficialDTO userBeneficialDTO) {
        if (userBeneficialDTO == null) {
            return false;
        }
        Date now = new Date();
        try {
            if (now.after(userBeneficialDTO.getEffectiveDate())
                    && now.before(userBeneficialDTO.getExpiryDate())
                    && (userBeneficialDTO.getResidueCount() > 0 || Integer.valueOf(-1).equals(userBeneficialDTO.getResidueCount()))) {
                return true;
            }
        } catch (Throwable t) {
            logger.error("QuickDiagFloorElementService--> validatePlusUserBeneficial is error", t);
        }
        return false;
    }
}
