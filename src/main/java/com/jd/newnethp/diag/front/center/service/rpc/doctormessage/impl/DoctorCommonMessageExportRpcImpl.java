package com.jd.newnethp.diag.front.center.service.rpc.doctormessage.impl;

import com.jd.jdh.doctor.message.export.dto.ClientDTO;
import com.jd.jdh.doctor.message.export.param.TemplateMessageParam;
import com.jd.jdh.doctor.message.export.service.jsf.CommonMessageExport;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.rpc.doctormessage.DoctorCommonMessageExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Objects;

/**
 * 医生端通用消息发送接口
 * @author chenweixu3
 * @date 2023/2/23 2:30 PM
 **/
@Slf4j
@Service
public class DoctorCommonMessageExportRpcImpl implements DoctorCommonMessageExportRpc {
    
    @Autowired
    private CommonMessageExport commonMessageExport;
    
    @Override
    @JProfiler(jKey = "FC-rpc-DoctorCommonMessageExportRpcImpl.sendTemplateMessage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean sendTemplateMessage(TemplateMessageParam templateMessageParam) {
        log.info("DoctorCommonMessageExportRpcImpl#sendTemplateMessage -> templateMessageParam:{}", JsonUtil.toJSONString(templateMessageParam));
        if (Objects.isNull(templateMessageParam) ||
                StringUtil.hasBlank(templateMessageParam.getMsgCode(), templateMessageParam.getBusinessKey(), templateMessageParam.getToUserPin()) ||
                CollectionUtils.isEmpty(templateMessageParam.getDynamicData())
        ) {
            log.info("DoctorCommonMessageExportRpcImpl#sendTemplateMessage -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            ClientDTO clientDTO = new ClientDTO();
            clientDTO.setClientIp(IpUtil.getInet4AddressNoException());
            clientDTO.setAppName(FrontConstant.JDOS_APP_NAME);
            clientDTO.setSourceMethod("com.jd.newnethp.diag.front.center.service.rpc.doctormessage.impl.DoctorCommonMessageExportRpcImpl.sendTemplateMessage");
            Result<Boolean> result = commonMessageExport.sendTemplateMessage(templateMessageParam, clientDTO);
            log.info("DoctorCommonMessageExportRpcImpl#sendTemplateMessage -> result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Throwable e) {
            log.error("DoctorCommonMessageExportRpcImpl#sendTemplateMessage -> has error templateMessageParam:{}", JsonUtil.toJSONString(templateMessageParam), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }
    
}