package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.AbstractPreDiagGuideCodeComponent;
import com.jd.newnethp.diag.front.center.service.prediagguide.PreDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ConcurrentMap;

/**
 * 初始化组件抽象
 * @author zhangkai317
 */
public abstract class AbstractPreDiagGuideCodeInitComponent extends AbstractPreDiagGuideCodeComponent {

    private static final Logger logger = LoggerFactory.getLogger(AbstractPreDiagGuideCodeInitComponent.class);

    @Override
    protected void preDiagExecute(PreDiagGuideContext preDiagGuideContext, JSONObject config) {
        PreDiagGuideBaseParam param = PreDiagGuideBaseParam.builder()
                .contextParam(preDiagGuideContext.getContextParam())
                .paramMap(preDiagGuideContext.getParamMap())
                .userPin(preDiagGuideContext.getUserPin())
                .scene(preDiagGuideContext.getScene())
                .build();
        ConcurrentMap<String, Object> preDiagExecuteInitData = getPreDiagExecuteInitData(param);
        logger.info("初始化组件执行结果-->组件名:{},组件描述:{},initData:{}",name(),desc(), JsonUtil.toJSONString(preDiagExecuteInitData));
        if(MapUtils.isNotEmpty(preDiagExecuteInitData)){
            preDiagGuideContext.putAllContext(preDiagExecuteInitData);
        }
    }

    protected abstract ConcurrentMap<String,Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam);
}



