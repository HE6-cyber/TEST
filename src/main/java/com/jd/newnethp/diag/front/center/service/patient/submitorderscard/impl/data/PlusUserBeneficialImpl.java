package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.data;

import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.plus.PatientPlusService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.GetCardInfoService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 查询plus权益集合
 *
 * @author pengdeman
 */
@Slf4j
@Service("plusBeneficial")
public class PlusUserBeneficialImpl implements GetCardInfoService {

    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Resource
    private PatientPlusService patientPlusService;
    @Autowired
    private UserInfoSDKService userInfoService;

    @Override
    public void buildCardInfo(SubmitOrderCardContext submitOrderCardContext, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardInfo cardConfigInfo) {
        // 有执行结果直接返回
        if(isHavaExecuteResult(cardConfigInfo,SubmitOrderCardConstant.PLUS_BENEFICIAL_QUERY_FLAG)){
            return;
        }
        String userPin = submitOrdersCardParam.getUserPin();
        try {
//            boolean plusYn = userInfoService.isPlus(userPin);
//            submitOrderCardContext.setPlusYn(plusYn);
//            if(!plusYn){
//                submitOrderCardContext.put(SubmitOrderCardConstant.PLUS_BENEFICIAL_QUERY_FLAG,true);
//                return;
//            }
            List<UserBeneficialDTO> userBeneficialDTOS = userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials(userPin);
            UserBeneficialDTO userBeneficialDTO = UserBeneficialUtil.getSumCountBeneficial(userBeneficialDTOS);
            submitOrderCardContext.put(SubmitOrderCardConstant.PLUS_BENEFICIAL_QUERY_FLAG,true);
            if (Objects.isNull(userBeneficialDTO)) {
                return;
            }
            submitOrderCardContext.setPlusUserBeneficial(userBeneficialDTO);
        } catch (Exception e) {
            log.error("PlusUserBeneficialImpl -> buildCardInfo -> userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials error", e);
        }
    }
}
