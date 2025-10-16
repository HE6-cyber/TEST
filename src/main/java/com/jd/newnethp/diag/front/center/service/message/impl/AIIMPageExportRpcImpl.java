package com.jd.newnethp.diag.front.center.service.message.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.message.AIIMPageExportRpc;
import com.jd.newnethp.in.diag.export.impage.ai.AIIMPageExport;
import com.jd.newnethp.in.diag.export.impage.dto.AIPreDiagCollectionNodesDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 待接诊AI问题收集-消息流程
 * @author ：zhangna12
 * @date ：2024/4/8 3:46 下午
 */
@Service
public class AIIMPageExportRpcImpl implements AIIMPageExportRpc {

    private static final Logger log = LoggerFactory.getLogger(AIIMPageExportRpcImpl.class);

    @Resource
    private AIIMPageExport aiImPageExport;

    /**
     * AI诊前信息收集节点变更信息
     */
    @Override
    @JProfiler(jKey = "front.center.AIIMPageExportRpcImpl.aiPreDiagCollectionProcess", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean aiPreDiagCollectionProcess(AIPreDiagCollectionNodesDTO param) {
        log.info("AIIMPageExportRpcImpl -> aiPreDiagCollectionProcess start, param={}", JsonUtil.toJSONString(param));
        try{
            RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.AIIMPageExportRpcImpl.aiPreDiagCollectionProcess");
            Result<Boolean> jsfResult = aiImPageExport.aiPreDiagCollectionProcess(rxClientDTO, param);
            log.info("AIIMPageExportRpcImpl -> aiPreDiagCollectionProcess, jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                return jsfResult.getData();
            }
        }catch (Throwable t){
            log.error("AIIMPageExportRpcImpl -> aiPreDiagCollectionProcess error.", t);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "front.center.AIIMPageExportRpcImpl.aiPreDiagCollectionSwitch", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean aiPreDiagCollectionSwitch(Long diagId, String userPin) {
        log.info("AIIMPageExportRpcImpl -> aiPreDiagCollectionSwitch start, diagId={}, userPin={}", diagId, userPin);
        try{
            RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("com.jd.newnethp.diag.front.center.AIIMPageExportRpcImpl.aiPreDiagCollectionSwitch");
            Result<Boolean> jsfResult = aiImPageExport.aiPreDiagCollectionSwitch(rxClientDTO, diagId, userPin);
            log.info("AIIMPageExportRpcImpl -> aiPreDiagCollectionSwitch, jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        }catch (Throwable t){
            log.error("AIIMPageExportRpcImpl -> aiPreDiagCollectionSwitch error.", t);
        }
        return false;
    }

}
