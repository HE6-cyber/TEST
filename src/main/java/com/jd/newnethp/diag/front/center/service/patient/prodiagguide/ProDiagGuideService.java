package com.jd.newnethp.diag.front.center.service.patient.prodiagguide;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugInDiagParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugInDiagResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.ProDiagGuideParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.ProDiagGuideResultDTO;

/**
 * 预问诊指导
 * @author zhangkai317
 * @data 2021年06月23日
 */
public interface ProDiagGuideService {
    /**
     * 预问诊指导
     * @param proDiagGuideParamDTO
     * @return
     */
    ProDiagGuideResultDTO proDiagGuide(ProDiagGuideParamDTO proDiagGuideParamDTO);


    /**
     * 药品咨询是否有进行中问诊单
     * @param userPin
     * @param drugInDiagParamDTO
     * @return
     */
    DrugInDiagResultDTO drugInDiag(String userPin, DrugInDiagParamDTO drugInDiagParamDTO);
}
