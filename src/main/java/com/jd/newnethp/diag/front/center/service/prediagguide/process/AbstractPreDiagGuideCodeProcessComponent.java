package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.AbstractPreDiagGuideCodeComponent;
import com.jd.newnethp.diag.front.center.service.prediagguide.PreDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 流程|步骤组件抽象
 * @author zhangkai317
 */
public abstract class AbstractPreDiagGuideCodeProcessComponent extends AbstractPreDiagGuideCodeComponent {

    private static final Logger logger = LoggerFactory.getLogger(AbstractPreDiagGuideCodeProcessComponent.class);

    @Override
    protected void preDiagExecute(PreDiagGuideContext preDiagGuideContext, JSONObject config) {
        PreDiagGuideBaseParam param = PreDiagGuideBaseParam.builder()
                .contextParam(preDiagGuideContext.getContextParam())
                .paramMap(preDiagGuideContext.getParamMap())
                .userPin(preDiagGuideContext.getUserPin())
                .scene(preDiagGuideContext.getScene())
                .build();
        ProcessComponentModel processComponentModel = getPreDiagExecuteProcessData(param,config);
        logger.info("流程组件执行结果-->组件名:{},组件描述:{},processData:{}",name(),desc(), JsonUtil.toJSONString(processComponentModel));
        if(Objects.nonNull(processComponentModel)){
            preDiagGuideContext.putPreDiagGuideProcess(processComponentModel);
        }
    }

    protected abstract ProcessComponentModel getPreDiagExecuteProcessData(PreDiagGuideBaseParam preDiagGuideBaseParam,JSONObject config);
}



