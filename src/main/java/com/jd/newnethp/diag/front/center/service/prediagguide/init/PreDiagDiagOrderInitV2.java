package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 查询问诊单信息
 * @author zhangkai317
 * @date 2023年12月28日
 */
@Component()
@Slf4j
public class PreDiagDiagOrderInitV2 extends AbstractPreDiagGuideCodeInitComponent {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Resource
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_DIAG_ORDER_INFO_V2;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Object diagId = preDiagGuideBaseParam.findParamVal("diagId",Object.class);

        String type = "normal";
        // 走新的
        if(Objects.isNull(diagId)){
            diagId = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.IN_DIAG_ID,Object.class);
        }
        if(Objects.isNull(diagId)){
            // 查最新单
            diagId = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.DOCTOR_PATIENT_RECENT_DIAG,Object.class);
            logger.info("PreDiagDiagOrderInitV2->doctorPatientRecentDiag-diagId:{}", diagId);
            if(Objects.isNull(diagId)){
                return null;
            }
            type = "newDiag";
        }
        DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(preDiagGuideBaseParam.getUserPin(), Long.valueOf(diagId.toString()));
        if(Objects.isNull(diagInfoDTO)){
            return null;
        }
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        context.put(PreDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INFO_DTO,diagInfoDTO);
        context.put("diagSourceType",type);
        return context;
    }
}
