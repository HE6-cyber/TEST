package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import org.springframework.stereotype.Component;

/**
 * @Author zhangqi1011
 * @Date 2023/2/13 16:31
 * @PackageName: com.jd.newnethp.diag.front.center.service.prediagguide.process
 * @ClassName: PreDiagJdDoctorTitleColorProcess
 * @Description: 背景图
 * @Version 1.0
 */
public abstract class AbstractPreDiagTitleColorProcess extends AbstractPreDiagGuideCodeProcessComponent {

    /**
     * 配置
     *     {
     *       "name": "preDiagJdDoctorTitleColorProcess",
     *       "action": "jdDoctorTitleColor"
     *     }
     * @param preDiagGuideBaseParam
     * @param config
     * @return
     */
    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam, JSONObject config) {
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if (adviceAssociateDTO == null || StringUtil.isBlank(adviceAssociateDTO.getPreGuideTitleBarColor())) {
            return null;
        }
        return ProcessComponentModel.builder()
                .action(getAction(config))
                .text(adviceAssociateDTO.getPreGuideTitleBarColor())
                .build();
    }
}
