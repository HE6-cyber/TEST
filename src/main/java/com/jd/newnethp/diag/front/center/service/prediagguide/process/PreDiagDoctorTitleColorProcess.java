package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import org.springframework.stereotype.Component;

/**
 * @Author zhangqi1011
 * @Date 2023/2/13 16:31
 * @PackageName: com.jd.newnethp.diag.front.center.service.prediagguide.process
 * @ClassName: PreDiagJdDoctorTitleColorProcess
 * @Description: 背景图
 * @Version 1.0
 */
@Component
public class PreDiagDoctorTitleColorProcess extends AbstractPreDiagTitleColorProcess {
    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_DOCTOR_TITLE_COLOR;
    }
}
