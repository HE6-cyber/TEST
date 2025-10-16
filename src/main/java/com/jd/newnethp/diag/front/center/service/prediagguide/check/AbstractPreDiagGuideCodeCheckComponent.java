package com.jd.newnethp.diag.front.center.service.prediagguide.check;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.commoncomponent.AbstractCodeCommonComponentExecute;
import com.jd.newnethp.diag.front.center.service.prediagguide.AbstractPreDiagGuideCodeComponent;
import com.jd.newnethp.diag.front.center.service.prediagguide.PreDiagGuideContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentMap;

/**
 * check组件抽象
 * @author zhangkai317
 */
public abstract class AbstractPreDiagGuideCodeCheckComponent extends AbstractPreDiagGuideCodeComponent {
    private static final Logger logger = LoggerFactory.getLogger(AbstractPreDiagGuideCodeCheckComponent.class);

    @Override
    protected void preDiagExecute(PreDiagGuideContext preDiagGuideContext, JSONObject config) {
        logger.info("校验组件开始执行-->组件名:{},组件描述:{}",name(),desc());
        getPreDiagExecuteCheck(preDiagGuideContext.getParamMap(),preDiagGuideContext.getContextParam(),config);
    }
    protected abstract void getPreDiagExecuteCheck(Map<String,Object> paramMap, ConcurrentMap<String, Object> contextMap, JSONObject config);
}



