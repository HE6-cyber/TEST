package com.jd.newnethp.diag.front.center.service.prediagguide.init;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.SubmitOrderPageService;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.patient.center.export.core.dto.prediag.PrePopupsActsDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.stereotype.Component;
import java.util.concurrent.ConcurrentMap;
import java.util.logging.Logger;

@Component("preDiagOrderQueryInit")
@Slf4j
public class PreDiagOrderQueryInit extends AbstractPreDiagGuideCodeInitComponent {
    @Autowired
    private SubmitOrderPageService submitOrderPageService;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_DRUG_ORDER_QUERY;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        Object submitOrderBusinessScene = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.SUBMIT_ORDER_BUSINESS_SCENE,Object.class);
        Integer businessScene = null;
        if(submitOrderBusinessScene != null){
            businessScene = Integer.valueOf((String) submitOrderBusinessScene);
        }
        Boolean haveOrder = Boolean.FALSE;
        PrePopupsActsDTO popupsActs = submitOrderPageService.getPopupsActs(preDiagGuideBaseParam.getUserPin(),businessScene);
        log.info("PreDiagOrderQueryInit->getPreDiagExecuteInitData,popupsActs={}", JsonUtil.toJSONString(popupsActs));
        if(popupsActs.getType() != "null"){
            haveOrder = Boolean.TRUE;
        }
        context.put(PreDiagGuideConstant.HAVE_ORDER,haveOrder);
        return context;
    }
}
