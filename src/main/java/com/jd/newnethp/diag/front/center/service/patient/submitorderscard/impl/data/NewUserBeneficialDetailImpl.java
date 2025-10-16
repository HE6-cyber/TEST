package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.GetCardInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 获取用户新人权益
 *
 * @author pengdeman
 */
@Slf4j
@Service("newUserBeneficial")
public class NewUserBeneficialDetailImpl implements GetCardInfoService {

    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Override
    public void buildCardInfo(SubmitOrderCardContext submitOrderCardContext, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo) {

        Long beneficialId = submitOrdersCardParam.getBeneficialId();

        List<UserBeneficialDetailDTO> userBeneficialDetails = null;
        try {
            userBeneficialDetails = userAccountForAppExportServiceRpc.queryUserBeneficialPackageByProvider(submitOrdersCardParam.getUserPin(), submitOrderCardContext.getBeneficialProvider());
            log.info("NewUserBeneficialDetailImpl -> buildCardInfo -> userBeneficialDetails={}", JsonUtil.toJSONString(userBeneficialDetails));
        } catch (Exception e) {
            log.error("UserBeneficialDetailImpl -> buildCardInfo -> userAccountForAppExportServiceRpc.queryUserBeneficialPackageByProvider error", e);
        }

        UserBeneficialDetailDTO userBeneficialDetailDTO = null;

        // 获取指定的权益ID卡片
        if (CollectionUtils.isNotEmpty(userBeneficialDetails) && Objects.nonNull(beneficialId)) {
            List<UserBeneficialDetailDTO> result = userBeneficialDetails.stream().filter(userBeneficialDetail
                    -> beneficialId.equals(userBeneficialDetail.getBeneficialId())
                    && validateNewUserBeneficial(userBeneficialDetail)).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(result)) {
                userBeneficialDetailDTO = result.get(0);
            }
        }

        // 返回首个有效权益
        if (CollectionUtils.isNotEmpty(userBeneficialDetails) && Objects.isNull(userBeneficialDetailDTO)) {
            List<UserBeneficialDetailDTO> result = userBeneficialDetails.stream().filter(this::validateNewUserBeneficial).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(result)) {
                userBeneficialDetailDTO = result.get(0);
            }
        }

        log.info("NewUserBeneficialDetailImpl -> buildCardInfo -> userBeneficialDetailDTO={}", userBeneficialDetailDTO);
        submitOrderCardContext.setUserBeneficialDetail(userBeneficialDetailDTO);
    }

    /**
     * 校验新用户权益是否有效
     *
     * @param userBeneficialDetail 用户权益详情
     * @return 校验结果
     */
    private boolean validateNewUserBeneficial(UserBeneficialDetailDTO userBeneficialDetail) {
        if (Objects.isNull(userBeneficialDetail)) {
            return false;
        }
        Date now = new Date();
        try {
            if (now.after(userBeneficialDetail.getEffectiveDate())
                    && now.before(userBeneficialDetail.getExpiryDate())
                    && userBeneficialDetail.getResidueCount() > 0) {
                return true;
            }
        } catch (Throwable e) {
            log.info("UserBeneficialDetailImpl -> validateNewUserBeneficial -> error", e);
        }
        return false;
    }
}
