package com.jd.newnethp.diag.front.center.service.rpc.mancenter.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.mancenter.SensitiveDiagInfoExportRpc;
import com.jd.newnethp.diag.man.center.export.SensitiveDiagInfoExport;
import com.jd.newnethp.diag.man.center.export.dto.SensitiveEvaLuaDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 脱敏后问诊单man端提供的jsf接口
 * @author chenweixu3
 * @date 2023/3/14 4:15 PM
 **/
@Slf4j
@Service
public class SensitiveDiagInfoExportRpcImpl implements SensitiveDiagInfoExportRpc {

    @Resource
    private SensitiveDiagInfoExport sensitiveDiagInfoExport;

    @Override
    @JProfiler(jKey = "front.center.rpc.SensitiveDiagInfoExportRpcImpl.queryDiagDetailByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SensitiveEvaLuaDTO queryDiagDetailByDiagId(Long diagId) {
        log.info("SensitiveDiagInfoExportRpcImpl#queryDiagDetailByDiagId -> diagId={}", diagId);
        try {
            JsfResult<SensitiveEvaLuaDTO> result = sensitiveDiagInfoExport.queryDiagDetailByDiagId(diagId);
            log.info("SensitiveDiagInfoExportRpcImpl#queryDiagDetailByDiagId -> result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("SensitiveDiagInfoExportRpcImpl#queryDiagDetailByDiagId -> has error", e);
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

}