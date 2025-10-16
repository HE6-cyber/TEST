package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.GetCardInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

/**
 * 获取用户权益
 *
 * @author pengdeman
 */
@Slf4j
@Service("userBeneficialDetail")
public class UserBeneficialDetailImpl implements GetCardInfoService {

    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Override
    public void buildCardInfo(SubmitOrderCardContext submitOrderCardContext, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo) {

        UserBeneficialDTO userBeneficialDTO = null;
        try {
            userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(submitOrdersCardParam.getUserPin(), submitOrdersCardParam.getBeneficialId());
        } catch (Exception e) {
            log.error("UserBeneficialDetailImpl -> buildCardInfo -> userAccountForAppExportServiceRpc.queryBeneficial error", e);
        }
        if (!validateUserBeneficial(userBeneficialDTO)) {
            userBeneficialDTO = null;
        }
        log.info("UserBeneficialDetailImpl -> buildCardInfo -> userBeneficialDTO={}", JsonUtil.toJSONString(userBeneficialDTO));
        submitOrderCardContext.setPlusUserBeneficial(userBeneficialDTO);
    }

    /**
     * 校验新用户权益是否有效
     *
     * @param userBeneficialDTO 用户权益详情
     * @return 校验结果
     */
    private boolean validateUserBeneficial(UserBeneficialDTO userBeneficialDTO) {
        if (Objects.isNull(userBeneficialDTO)) {
            return false;
        }
        Date now = new Date();
        try {
            if (now.after(userBeneficialDTO.getEffectiveDate())
                    && now.before(userBeneficialDTO.getExpiryDate())
                    && (userBeneficialDTO.getResidueCount() > 0 || Integer.valueOf(-1).equals(userBeneficialDTO.getResidueCount()))) {
                return true;
            }
        } catch (Throwable e) {
            log.info("UserBeneficialDetailImpl -> validateUserBeneficial -> error", e);
        }
        return false;
    }
}
