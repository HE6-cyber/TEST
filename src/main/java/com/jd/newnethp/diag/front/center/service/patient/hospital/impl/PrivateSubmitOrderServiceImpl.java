package com.jd.newnethp.diag.front.center.service.patient.hospital.impl;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.patient.hospital.PrivateSubmitOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * 私域提单相关Service
 *
 * @author madekai
 * @date 2020-02-13 14:43
 */
@Service
public class PrivateSubmitOrderServiceImpl implements PrivateSubmitOrderService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public void verifySubmitOrder(String pin, String start, String end) {
        logger.info("PrivateSubmitOrderServiceImpl.verifySubmitOrder,pin={} start={} end={}", pin, start, end);
        //校验当日是否已下过单
        /*if(false){
            throw new BusinessException(AppBusinessErrorCode.REGISTER_LIMIT_ERROR);
        }*/

        //校验是否在预约挂号时间段
        LocalTime startTime = LocalTime.parse(start, DateTimeFormatter.ofPattern("H:mm"));
        LocalTime endTime = LocalTime.parse(end, DateTimeFormatter.ofPattern("H:mm"));
        LocalTime nowTime = LocalTime.now();
        if(nowTime.isBefore(startTime) || nowTime.isAfter(endTime)){
            throw new BusinessException(AppBusinessErrorCode.REGISTER_TIME_ERROR);
        }
    }

}
