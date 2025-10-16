package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author zhangqi1011
 * @Date 2023/2/14 10:20
 * @PackageName: com.jd.newnethp.diag.front.center.service.prediagguide.process
 * @ClassName: PreDiagUserWhetherUseDocProcess
 * @Description: ai引导-实验3
 * @Version 1.0
 */
@Component
public class PreDiagAIAutoGuideProcess extends AbstractPreDiagGuideCodeProcessComponent {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(PreDiagAIAutoGuideProcess.class);

    /**
     * 配置
     *     {
     *       "name": "preDiagAIGuideAutoProcess",
     *       "action": "aiAutoGuide",
     *       "attr": {
     *         "cardBusinessScene": 130,
     *         "process": [
     *           "1",
     *           "2",
     *           "3"
     *         ]
     *       }
     *     }
     * @param preDiagGuideBaseParam
     * @param config
     */
    @Override
    protected ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam,JSONObject config) {
        // 咚咚不执行
        if(Objects.equals("dongDongCustomer",preDiagGuideBaseParam.findParamVal("pageFrom",String.class))){
            return null;
        }
        AdviceAssociateDTO adviceAssociateDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE, AdviceAssociateDTO.class);
        if (adviceAssociateDTO == null) {
            return null;
        }
        // 实验3才能继续运行
        if(Objects.equals(adviceAssociateDTO.getExperimentalScheme(),3)){
            ConcurrentMap<String,Object> extendData = config.getObject(PreDiagGuideConstant.PROCESS_EXTEND_DATA, new TypeReference<ConcurrentMap<String, Object>>(){});
            ProcessComponentModel processComponentModel = ProcessComponentModel.builder()
                    .action(getAction(config))
                    .text(config.getString(PreDiagGuideConstant.TEXT))
                    .build();
            processComponentModel.putAllExtendData(extendData);
            return processComponentModel;
        }
        return null;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.PROCESS_AI_AUTO_GUIDE;
    }
}
