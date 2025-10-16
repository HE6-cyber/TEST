package com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.patient.gw.lrj.dto.DiagOrderListDTO;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjBindRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.BindRelationDTO;
import com.jd.newnethp.diag.patient.center.export.core.param.RelativeBindParam;
import com.jd.newnethp.diag.patient.center.export.core.service.relative.RelativeBindExport;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 老人机 绑定rpc
 *
 * @author liudehui1
 * @date 2019-11-20 17:28
 */
@Service
public class LrjBindRpcImpl implements LrjBindRpc {

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private RelativeBindExport relativeBindExport;

    /**
     * 患者中心解绑错误码-绑定信息不存在
     */
    private final static String PATIENT_ERROR_CODE_UNBIND = "201153";

    @Override
    public String getParentPin(String childrenPin, String parentPhone) {
        logger.info("LrjBindRpcImpl-->getParentPin childrenPin={},parentPhone={}", childrenPin, parentPhone);
        Result<BindRelationDTO> result = relativeBindExport.getRelationByRelativePinAndAgedPhone(childrenPin, parentPhone);
        logger.info("LrjBindRpcImpl-->getParentPin result={}", JsonUtil.toJSONString(result));
        if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
        if (result.getData() == null) {
            return "";
        }
        return result.getData().getAgedPin();
    }

    @Override
    public Boolean bind(RelativeBindParam relativeBindParam) {
        logger.info("LrjBindRpcImpl-->bind relativeBindParam={}", JsonUtil.toJSONString(relativeBindParam));
        Result<Boolean> result = relativeBindExport.bind(relativeBindParam);
        logger.info("LrjBindRpcImpl-->bind result={}", JsonUtil.toJSONString(result));
        if (result == null) {
            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
        if (!BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            throw new BusinessException(AppBusinessErrorCode.RELATIVE_BIND_ERROR);
        }
        return result.getData();
    }

    @Override
    public Boolean unbind(String oldmanPin, String childrenPin) {
        logger.info("LrjBindRpcImpl-->unbind oldmanPin={},childrenPin={}", oldmanPin, childrenPin);
        Result<Boolean> result = relativeBindExport.unbind(oldmanPin, childrenPin);
        logger.info("LrjBindRpcImpl-->unbind result={}", JsonUtil.toJSONString(result));
        if (result == null) {
            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
        if (!BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            if (PATIENT_ERROR_CODE_UNBIND.equals(result.getCode())) {
                throw new BusinessException(AppBusinessErrorCode.HAVE_NO_BIND_RELATION);
            }
            throw new BusinessException(AppBusinessErrorCode.RELATIVE_UNBIND_ERROR);
        }
        return result.getData();
    }

    @Override
    public Integer countRelationByChildrenPin(String childrenPin) {
        logger.info("LrjBindRpcImpl-->countRelationByChildrenPin childrenPin={}", childrenPin);
        Result<Integer> result = relativeBindExport.countRelationByRelativePin(childrenPin);
        logger.info("LrjBindRpcImpl-->countRelationByChildrenPin result={}", JsonUtil.toJSONString(result));
        if (result == null || !BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
        return result.getData();
    }
}
