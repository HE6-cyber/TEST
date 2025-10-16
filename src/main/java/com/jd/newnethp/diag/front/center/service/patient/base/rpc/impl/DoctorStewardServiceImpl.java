package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.export.doctor.dto.workbench.StewardInfoDTO;
import com.jd.newnethp.diag.export.doctor.workbench.DoctorStewardForManFrontExport;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorStewardService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class DoctorStewardServiceImpl implements DoctorStewardService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DoctorStewardForManFrontExport doctorStewardForManFrontExport;


    /**
     * 根据管家pin查管家信息
     * @param stewardPin
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.trade.center.service.core.doctorcenter.DoctorStewardService.getStewardInfoByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public StewardInfoDTO getStewardInfoByPin(String stewardPin) {
        logger.info("DoctorStewardServiceImpl->getStewardInfoByPin.before,stewardPin:{}",
                JsonUtil.toJSONString(stewardPin));
        Result<StewardInfoDTO> result = doctorStewardForManFrontExport.queryStewardInfoDTOByPin( RxClientUtil.getRxClientDTO(""),stewardPin);
        logger.info("DoctorStewardServiceImpl->getStewardInfoByPin.after,result:{}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null){
            return  result.getData();
        }else{
            throw BusinessException.asBusinessException(AppBusinessErrorCode.RPC_ERROR);
        }
    }
}
