package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import org.springframework.stereotype.Component;

/**
 * 头图  运营配置头图
 */
@Component
public class PreDiagJdDoctorBackGroundImgUrlProcess extends AbstractPreDiagBackGroundImgUrlProcess {


    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_JD_DOCTOR_BACKGROUND_IMG_URL;
    }
}
