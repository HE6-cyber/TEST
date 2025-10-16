package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDetailDTO;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 新人权益,新人逻辑改动,不去从建管测查询
 * @author zhangkai317
 * @data 2021年07月02日
 */
@Component("proDiagNewUserBeneficialInit")
@Deprecated
public class ProDiagNewUserBeneficialInitImpl  implements ProDiagInitParam {
    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        // 查询新人
        try {
            List<UserBeneficialDetailDTO> newUser = userAccountForAppExportServiceRpc.queryUserBeneficialPackageByProvider(proDiagGuideContext.getUserPin(), 130);
            if(CollectionUtil.isNotEmpty(newUser)){
                //新人
                for (UserBeneficialDetailDTO item : newUser) {
                    // 是新人
                    if (validateNewUserBeneficial(item)) {
                        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_NEW_USER_BENEFICIAL,item);
                        break;
                    }
                }
            }
        } catch (Exception e) {
            logger.info("ProDiagNewUserBeneficialInitImpl--> find newUser is error",e);
        }
    }

    /**
     * 校验新用户权益是否有效
     *
     * @param userBeneficialDetailDTO
     * @return
     */
    private Boolean validateNewUserBeneficial(UserBeneficialDetailDTO userBeneficialDetailDTO) {
        if (userBeneficialDetailDTO == null) {
            return false;
        }

        Date now = new Date();

        try {
            if (now.after(userBeneficialDetailDTO.getEffectiveDate())
                    && now.before(userBeneficialDetailDTO.getExpiryDate())
                    && userBeneficialDetailDTO.getResidueCount() > 0) {

                return true;
            }
        } catch (Throwable t) {
            //nothing to do
        }

        return false;
    }
}
