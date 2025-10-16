package com.jd.newnethp.diag.front.center.service.patient.agreeproto.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.agreeproto.rpc.PatientUserOperateMarkServiceRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.service.UserOperateMarkExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * rpc层调用依赖
 *
 * @author wangyongpeng11
 * @date 2020-01-07 11:42
 */
@Service
public class PatientUserOperateMarkServiceRpcImpl implements PatientUserOperateMarkServiceRpc {
    /** logger */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private UserOperateMarkExport userOperateMarkExport;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.agreeproto.rpc.impl.PatientUserOperateMarkServiceRpcImpl.isRead", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean isRead(UserOperateMarkDTO userOperateMarkDTO) {
        logger.info("PatientUserOperateMarkServiceRpcImpl-->isRead before rcp call| userOperateMarkDTO={}", JsonUtil.toJSONString(userOperateMarkDTO));
        Boolean result ;  // 注意空 - 没有data
        // 直接远程rpc调用外部服务实现
        Result<Boolean> isRead = userOperateMarkExport.isRead(userOperateMarkDTO);
        logger.info("PatientUserOperateMarkServiceRpcImpl-->isRead after rcp call| isRead={}", JsonUtil.toJSONString(isRead));
        if (isRead != null && BusinessErrorCode.SUCCESS.getCode().equals(isRead.getCode()) && isRead.getData() != null){
            result = isRead.getData();
            logger.info("PatientUserOperateMarkServiceRpcImpl-->isRead isRead.getData()={}", JsonUtil.toJSONString(result));
        }else {
            result = false;
        }
        return result;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.agreeproto.rpc.impl.PatientUserOperateMarkServiceRpcImpl.markRead", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean markRead(UserOperateMarkDTO userOperateMarkDTO) {
        logger.info("PatientUserOperateMarkServiceRpcImpl-->markRead before rcp call| userOperateMarkDTO={}", JsonUtil.toJSONString(userOperateMarkDTO));
        Boolean result;
        // 直接远程rpc调用外部服务实现
        Result<Boolean> isAgree = userOperateMarkExport.markRead(userOperateMarkDTO);
        if (isAgree == null){
            result = false;
        }
        logger.info("PatientUserOperateMarkServiceRpcImpl-->markRead after rcp call| isAgree={}", JsonUtil.toJSONString(isAgree));
        if (isAgree != null && BusinessErrorCode.SUCCESS.getCode().equals(isAgree.getCode()) && isAgree.getData() != null){
            result = isAgree.getData();
        }else {
            result = false;
        }
        return result;
    }
}
