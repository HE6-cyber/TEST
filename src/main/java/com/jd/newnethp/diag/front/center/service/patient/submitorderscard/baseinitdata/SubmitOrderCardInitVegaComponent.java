package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.baseinitdata;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.commoncomponent.AbstractFAASCommonComponentExecute;
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.ComponentExecuteParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardParamProcessorConstant;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardParamProcessorContext;
import com.jd.newnethp.vega.core.VegaEngineRequest;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

@Component
public class SubmitOrderCardInitVegaComponent extends AbstractFAASCommonComponentExecute<SubmitOrderCardInitDataContext> {

    private static final Logger logger = LoggerFactory.getLogger(SubmitOrderCardInitVegaComponent.class);

    private static final String NAME= "submitOrderCardInitDataVegaComponent";

    @Override
    protected void virtualExecute(SubmitOrderCardInitDataContext componentBaseContext, ComponentExecuteParam componentExecuteParam, Object faasResult) {
        logger.info("提单卡初始化服务反参,组件名:{},functionId:{},initData:{}",name(),componentExecuteParam.getFunctionId(), JsonUtil.toJSONString(faasResult));
        if(Objects.isNull(faasResult)){
            return;
        }
        componentBaseContext.putAllContext((ConcurrentMap<String, Object>) faasResult);
    }

    @Override
    public String id() {
        return "submit_order_card_init_data_1";
    }

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public String desc() {
        return "提单卡c初始化处理器组件vega实现";
    }

    @Override
    public BusinessModuleEnum businessModule() {
        return BusinessModuleEnum.SUBMIT_ORDER_CARD_INIT_DATA;
    }
}
