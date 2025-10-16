package com.jd.newnethp.diag.front.center.service.rpc.benefical.impl;

import com.jd.health.management.platform.employee.export.dto.EquityCategoryDoctorDTO;
import com.jd.health.management.platform.employee.export.service.RightItemRecordExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemRecordServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 请填写类的描述
 *
 * @author wufeifan5
 * @date 2022-08-11 10:58
 */
@Slf4j
@Service
public class RightItemRecordServiceRpcImpl implements RightItemRecordServiceRpc {

    @Autowired
    private RightItemRecordExportService rightItemRecordExportService;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.benefical.impl.RightItemRecordServiceRpcImpl.getItemDoctorInfo", mState = {
            JProEnum.TP, JProEnum.FunctionError})
    public List<EquityCategoryDoctorDTO> getItemDoctorInfo(Long beneficialId) {
        try{
            log.info("RightItemRecordServiceRpcImpl.getItemDoctorInfo |beneficialId:{}",beneficialId);
            if (beneficialId == null){
                return null;
            }
            JsfResult<List<EquityCategoryDoctorDTO>> itemDoctorInfo = rightItemRecordExportService
                    .getItemDoctorInfo(beneficialId);
            log.info("RightItemRecordServiceRpcImpl.getItemDoctorInfo | result : {}", JsonUtil.toJSONString(itemDoctorInfo));
            //RPC异常
            if (Objects.isNull(itemDoctorInfo) || !itemDoctorInfo.isSuccess()) {
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            return itemDoctorInfo.getData();

        }catch (Exception e){
            log.error("RightItemRecordServiceRpcImpl.getItemDoctorInfo | error :",e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }
}
