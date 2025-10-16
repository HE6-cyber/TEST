package com.jd.newnethp.diag.front.center.service.patient.msgcenter.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.delayqueue.export.GateExport;
import com.jd.medicine.b2c.delayqueue.export.dto.DelayClientDTO;
import com.jd.medicine.b2c.delayqueue.export.dto.DelayMessageDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.DelayDiagExportRpc;
import com.jd.newnethp.in.diag.export.delaydiag.DelayDiagExport;
import com.jd.newnethp.in.diag.export.delaydiag.dto.DelayDiagDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by liudehui1 on 2019/10/22
 *
 * @author liudehui1
 * @date 2019-10-22 18:36
 */
@Service
public class DelayDiagExportRpcImpl implements DelayDiagExportRpc {
    /***/
    private Logger logger = LogUtil.getLogger(getClass());

    /**
     * gateExport 延迟
     */
    @Autowired
    private GateExport gateExport;

    /**
     * delayDiagExport
     */
    @Autowired
    private DelayDiagExport delayDiagExport;


    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.patient.center.service.core.rpc.impl.DelayDiagExportRpcImpl.push", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean push(DelayMessageDTO delayMessageDTO) {
        logger.info("DelayDiagExportRpcImpl-->push before|delayMessageDTO={}", JsonUtil.toJSONString(delayMessageDTO));
        Result<Boolean> result = gateExport.push(getDelayClientDTO(delayMessageDTO), delayMessageDTO);
        logger.info("DelayDiagExportRpcImpl-->push end={} ", JsonUtil.toJSONStringWithDateFormat(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
            return result.getData();
        }
        throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
    }

    /**
     * 查询最新延诊信息
     *
     * @param userPin   用户pin
     * @param doctorPin
     * @param diagId    问诊id
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.patient.center.service.core.rpc.impl.DelayDiagExportRpcImpl.queryNewDelayDiag", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DelayDiagDTO queryNewDelayDiag(String userPin, String doctorPin, Long diagId) {
        try {
            logger.info("DelayDiagExportRpcImpl-->queryNewDelayDiag before|userPin={},doctorPin={},diagId={}", userPin, doctorPin, diagId);
            Result<DelayDiagDTO> dtoResult = delayDiagExport.queryNewDelayDiag(RxClientUtil.getRxClientDTO(""), userPin, doctorPin, diagId);
            logger.info("DelayDiagExportRpcImpl-->queryNewDelayDiag end={} ", JsonUtil.toJSONStringWithDateFormat(dtoResult));
            return dtoResult.getData();
        } catch (Throwable e) {
            logger.error("DelayDiagExportRpcImpl-->queryNewDelayDiag error ", e);
            throw new BusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
    }

    /**
     * 延迟队列客户端信息
     */
    private DelayClientDTO getDelayClientDTO(DelayMessageDTO delayMessageDTO) {
        DelayClientDTO delayClientDTO = new DelayClientDTO();
        delayClientDTO.setServerIp(IpUtil.getInet4AddressNoException());
        delayClientDTO.setClient(delayMessageDTO.getAppName());
        return delayClientDTO;
    }
}
