package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import org.springframework.stereotype.Component;

/**
 * @Author zhangqi1011
 * @Date 2023/2/3 14:16
 * @PackageName: com.jd.newnethp.diag.front.center.service.prediagguide.process
 * @ClassName: PreDiagNonDoctorMainComplaintProcess
 * @Description: 非医主诉
 * @Version 1.0
 */
@Component
public class PreDiagDoctorSymptomProcess extends AbstractPreDiagSymptomProcess {

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_DOCTOR_SYMPTOM;
    }
}
