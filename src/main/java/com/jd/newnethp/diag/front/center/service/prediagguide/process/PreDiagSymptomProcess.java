package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @Author zhangqi1011
 * @Date 2023/2/3 14:16
 * @PackageName: com.jd.newnethp.diag.front.center.service.prediagguide.process
 * @ClassName: PreDiagNonDoctorMainComplaintProcess
 * @Description: 非医主诉
 * @Version 1.0
 */
@Component
public class PreDiagSymptomProcess extends AbstractPreDiagSymptomProcess {

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_SYMPTOM;
    }
}
