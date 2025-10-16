package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.jsf.gd.util.StringUtils;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.kangkang.ChiefComplaintJsfServiceRpc;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 查主诉
 */

@Slf4j
@Component
public class PreDiagChiefComplaintInit extends AbstractPreDiagGuideCodeInitComponent {

    @Autowired
    private ChiefComplaintJsfServiceRpc chiefComplaintJsfServiceRpc;

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        log.info("PreDiagChiefComplaintInit->getPreDiagExecuteInitData,开始执行");
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        if(StringUtil.isBlank(preDiagGuideBaseParam.getUserPin())){
            return context;
        }
        String userChiefComplaint = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.USER_CHIEF_COMPLAINT,String.class);
        if (StringUtils.isNotEmpty(userChiefComplaint)){
            context.put(PreDiagGuideConstant.DEFAULT_DISEASE_DESC,userChiefComplaint);
            return context;
        }
        try {
            Object userComplaintId= preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.USER_COMPLAINT_ID,Object.class);
            if (Objects.isNull(userComplaintId)) {
                return context;
            }
            String chiefComplaint = chiefComplaintJsfServiceRpc.getChiefComplaint(Long.parseLong((String) userComplaintId),preDiagGuideBaseParam.getUserPin());
            if(StringUtil.isNotBlank(chiefComplaint)){
                context.put(PreDiagGuideConstant.DEFAULT_DISEASE_DESC,chiefComplaint);
            }
        }catch (Exception e){
            log.error("PreDiagChiefComplaintInit->getPreDiagExecuteInitData,error",e);
        }
        return context;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_CHIEF_COMPLAINT_QUERY;
    }

}
