package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.gretting.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 默认患者信息
 * @author zhangkai317
 * @date 2023年12月28日
 */
@Component()
@Slf4j
public class PreDiagDiagOrderDefaultPatientInit extends AbstractPreDiagGuideCodeInitComponent {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_DIAG_ORDER_DEFAULT_PATIENT_INFO;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        DiagInfoDTO diagInfoDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INFO_DTO,DiagInfoDTO.class);
        if(Objects.isNull(diagInfoDTO)){
            return null;
        }
        List<PatientInfoListItemDTO> patientInfoListItemDTOList = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_PATIENT_INFO_LIST, List.class);
        if(CollectionUtil.isEmpty(patientInfoListItemDTOList)){
            return null;
        }
        PatientInfoListItemDTO defaultPatient = this.getDiagPatient(patientInfoListItemDTOList,diagInfoDTO);
        if(Objects.isNull(defaultPatient)){
            return null;
        }
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        context.put(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_DEFAULT_PATIENT,defaultPatient);
        return context;
    }

    private PatientInfoListItemDTO getDiagPatient(List<PatientInfoListItemDTO> patientInfoListItemDTOList,  DiagInfoDTO diagInfoDTO){
        PatientInfoListItemDTO patientInfoListItemDTO = null;
        if(Objects.nonNull(diagInfoDTO) && CollectionUtil.isNotEmpty(patientInfoListItemDTOList)){
            patientInfoListItemDTO = patientInfoListItemDTOList.stream().filter(p -> Objects.equals(p.getPatientId(),diagInfoDTO.getPatientId())).findFirst().orElse(null);
        }
        return patientInfoListItemDTO;
    }
}
