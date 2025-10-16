package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.common.enums.CancelStatusEnum;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 复诊续方标记是否第一次进入预问诊页
 * @author zhangkai317
 * @date 2021/12/10
 */
@Component("proDiagMarkInit")
public class ProDiagMarkInitImpl implements ProDiagInitParam {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());


    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {

        DiagInfoDTO diagInfoDTO = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_INFO,DiagInfoDTO.class);
        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_MARK,true);
        Boolean mark = Boolean.TRUE;
        if(!(CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfoDTO.getCancelStatus()) ||
                CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfoDTO.getCancelStatus()))){
            UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
            userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
            userOperateMarkDTO.setOperateType(15L);
            userOperateMarkDTO.setSpare(0L);
            userOperateMarkDTO.setPin(String.format("%s_%s", proDiagGuideContext.getUserPin(), diagInfoDTO.getPlatformDiagId()));
            userOperateMarkDTO.setDiagId(diagInfoDTO.getPlatformDiagId());
            userOperateMarkDTO.setTimeout(1800L);

            try{
                Boolean read = userOperateMarkExportRpc.isRead(userOperateMarkDTO);
                // 已经被标记
                if(read == null || !read){
                    userOperateMarkExportRpc.markRead(userOperateMarkDTO);
                    proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_MARK,false);
                    mark = Boolean.FALSE;
                }
//                if(read != null && read){
//                    proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_MARK,true);
//                }else {
                    // 没被标记--需要标记

//                    if(markRead != null){
//                        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_MARK,markRead);
//                    }else{
//                        proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_DIAG_ORDER_MARK,false);
//                    }
//                }
            }catch (Exception e){
                logger.info("proDiagMarkInitImpl--mark error",e);
            }
        }
        // 为了解决aviator造成的内存问题，临时将脚本的判断结果前置，后续优化
        if(Objects.equals(mark,Boolean.TRUE)){
            proDiagGuideContext.put("markPauseMode","1");
        }else{
            proDiagGuideContext.put("markPauseMode","3");
        }
    }
}
