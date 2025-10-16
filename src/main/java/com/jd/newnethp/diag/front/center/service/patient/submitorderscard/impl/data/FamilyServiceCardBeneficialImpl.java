package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data;

import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.GetCardInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.FamilyServiceCardBeneficialDTO;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.RightsServiceExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.VenderInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 获取家庭服务卡权益
 *
 * @author pengdeman
 */
@Slf4j
@Service("familyServiceCardBeneficial")
public class FamilyServiceCardBeneficialImpl implements GetCardInfoService {

    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Resource
    private RightsServiceExportRpc rightsServiceExportRpc;

    @Override
    public void buildCardInfo(SubmitOrderCardContext submitOrderCardContext, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo) {

        String userPin = submitOrdersCardParam.getUserPin();
        Integer openRx = submitOrdersCardParam.getOpenRx();
        Long beneficialId = submitOrdersCardParam.getBeneficialId();

        List<UserBeneficialDTO> result = null;
        try {
            result = userAccountForAppExportServiceRpc.queryUseableBeneficials(userPin, openRx, beneficialId);
        } catch (Exception e) {
            log.error("FamilyServiceCardBeneficialImpl -> buildCardInfo -> userAccountForAppExportServiceRpc.queryUseableBeneficials error", e);
        }

        if (Objects.isNull(cardConfigInfo.getParam().get("beneficialProvider")) || CollectionUtils.isEmpty(result)) {
            return;
        }

        FamilyServiceCardBeneficialDTO familyServiceCardBeneficial = new FamilyServiceCardBeneficialDTO();
        for (UserBeneficialDTO userBeneficial : result) {
            if (submitOrderCardContext.getBeneficialProvider().equals(34) || userBeneficial.getBeneficialProvider().equals(submitOrderCardContext.getBeneficialProvider())) {
                BeanUtil.copyProperties(userBeneficial, familyServiceCardBeneficial);
                if (userBeneficial.getBeneficialProvider().equals(submitOrderCardContext.getBeneficialProvider())) {
                    getMemberInfoByBeneficialPackageId(userBeneficial, familyServiceCardBeneficial);
                }
                break;
            }
        }

        submitOrderCardContext.setFamilyServiceCardBeneficial(familyServiceCardBeneficial);

    }

    /**
     * 根据店铺会员服务包id获取店铺信息
     *
     * @param beneficialDTO 权益信息
     * @param familyServiceCardBeneficialDTO 家庭服务卡权益信息
     */
    private void getMemberInfoByBeneficialPackageId(UserBeneficialDTO beneficialDTO, FamilyServiceCardBeneficialDTO familyServiceCardBeneficialDTO) {
        VenderInfoDTO venderInfoDTO = null;
        try{
            venderInfoDTO = rightsServiceExportRpc.getVenderInfoByServicePackId(beneficialDTO.getServicePackageConfigId());
        }catch (Exception e){
            log.error("ServiceCardSkuGetServiceImpl-->getMemberInfoByBeneficialPackageId, error:{}", e.getMessage());
        }
        if (venderInfoDTO == null) {
            return;
        }
        if (StringUtil.isNoneBlank(venderInfoDTO.getDiagCardTitle())) {
            familyServiceCardBeneficialDTO.setDiagCardTitle(venderInfoDTO.getDiagCardTitle());
        }
    }
}
