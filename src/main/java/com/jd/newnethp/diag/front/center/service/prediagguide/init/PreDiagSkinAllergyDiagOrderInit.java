package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 查询问诊单信息-皮肤过敏
 * @author zhangkai317
 * @date 2025年03月25日
 */
@Component()
@Slf4j
public class PreDiagSkinAllergyDiagOrderInit extends AbstractPreDiagGuideCodeInitComponent {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Resource
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Resource
    private UserPrivacyExportRpc userPrivacyExportRpc;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_DIAG_SKIN_ALLERGY_ORDER_INFO;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        UserBeneficialDTO userBeneficialDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.USER_BENEFICIAL,UserBeneficialDTO.class);
        if(Objects.isNull(userBeneficialDTO)){
            return null;
        }
        if(Objects.isNull(userBeneficialDTO.getOrderId())){
            return null;
        }

        DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoDetailByOrderId(preDiagGuideBaseParam.getUserPin(), userBeneficialDTO.getOrderId());
        if(Objects.isNull(diagInfoDTO)){
            return null;
        }
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        context.put(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INFO_DTO,diagInfoDTO);

        // 查询患者档案看是否存在
        try {
            IntHosPatientInfoDTO intHosPatientInfoDTO = getPatientByPid(preDiagGuideBaseParam.getUserPin(),diagInfoDTO.getPatientId());
            if(Objects.nonNull(intHosPatientInfoDTO)){
                Boolean res = userPrivacyExportRpc.getUserPrivacy(preDiagGuideBaseParam.getUserPin());
                logger.info("PreDiagPatientInfoListInit--->res：{}",res);
                if (!res){
                    //根据患者隐私状态转换患者姓名
                    String privacyName = MaskUtil.maskPrivacyName(intHosPatientInfoDTO.getPatientName());
                    logger.info("PreDiagPatientInfoListInit--->隐私患者姓名转换：{}",privacyName);
                    intHosPatientInfoDTO.setPatientName(privacyName);
                }
                context.put(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT, intHosPatientInfoDTO);
            }
        } catch (Exception e) {
            logger.warn("PreDiagSkinAllergyDiagOrderInit->getPreDiagExecuteInitData Exception", e);
        }
        return context;
    }

    private IntHosPatientInfoDTO getPatientByPid(String userPin, Long pid) {
        IntHosPatientInfoDTO intHosPatientInfoDTO = patientHealthRecordRpc.getPatientDetailByPatientId(pid, userPin);
        return intHosPatientInfoDTO;

    }
}
