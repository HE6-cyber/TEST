package com.jd.newnethp.diag.front.center.service.rpc.trade.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DiagInfoUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.AllowReplyDoctor;
import com.jd.newnethp.trade.center.export.core.service.basediag.DiagDetailExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/7/1 20:35
 */
@Service
public class DiagDetailExportRpcImpl implements DiagDetailExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private DiagDetailExport diagDetailExport;
    @Override
    @JProfiler(jKey = "rpc.trade.DiagDetailExportRpcImpl.getNethpDiagDetailByDiagId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagDetailDTO getNethpDiagDetailByDiagId(Long diagId, String userPin) {
        logger.info("DiagDetailExportRpcImpl-->getNethpDiagDetailByDiagId diagId={},userPin={}",diagId,userPin);
        Result<DiagDetailDTO> diagDetailDTO = diagDetailExport.getNethpDiagDetailByDiagId(diagId, userPin);
        logger.info("DiagDetailExportRpcImpl-->getNethpDiagDetailByDiagId diagDetailDTO={}", JsonUtil.toJSONString(diagDetailDTO));
        if(diagDetailDTO !=null && BusinessErrorCode.SUCCESS.getCode().equals(diagDetailDTO.getCode()) && diagDetailDTO.getData()!=null){
            DiagDetailDTO data = diagDetailDTO.getData();
            DiagInfoUtil.setDoctorMsg(data);
            return diagDetailDTO.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.trade.DiagDetailExportRpcImpl.getNethpDiagDetailByOrderId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagDetailDTO getNethpDiagDetailByOrderId(Long orderId, String userPin) {
        logger.info("DiagDetailExportRpcImpl-->getNethpDiagDetailByOrderId orderId={},userPin={}",orderId,userPin);
        Result<DiagDetailDTO> diagDetailDTO = diagDetailExport.getNethpDiagDetailByOrderId(orderId, userPin);
        logger.info("DiagDetailExportRpcImpl-->getNethpDiagDetailByOrderId diagDetailDTO={}", JsonUtil.toJSONString(diagDetailDTO));
        if(diagDetailDTO !=null && BusinessErrorCode.SUCCESS.getCode().equals(diagDetailDTO.getCode()) && diagDetailDTO.getData()!=null){
            DiagDetailDTO data = diagDetailDTO.getData();
            DiagInfoUtil.setDoctorMsg(data);
            return data;
        }
        return null;
    }


}
