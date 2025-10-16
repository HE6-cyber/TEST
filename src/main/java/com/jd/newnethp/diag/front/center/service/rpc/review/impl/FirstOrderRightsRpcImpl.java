package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.review.FirstOrderRightsRpc;
import com.jd.newnethp.diag.review.center.export.dto.FirstOrderRightsDTO;
import com.jd.newnethp.diag.review.center.export.dto.WhetherHaveOrderRightsDTO;
import com.jd.newnethp.diag.review.center.export.param.FirstOrderRightsParam;
import com.jd.newnethp.diag.review.center.export.service.FirstOrderRightsExport;
import com.jd.newnethp.diag.review.center.export.service.OrderRightsExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-01-18 20:14
 */
@Service
public class FirstOrderRightsRpcImpl implements FirstOrderRightsRpc {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private FirstOrderRightsExport firstOrderRightsExport;
    @Autowired
    private OrderRightsExport orderRightsExport;


    @Override
    @JProfiler(jKey = "rpc.review.MessageSendExportRpcImpl.getSupplementButtonSentTime", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<FirstOrderRightsDTO> getFirstOrderRights(String userPin, Integer diagType) {
        logger.info("FirstOrderRightsRpcImpl-->getFirstOrderRights userPin:{},diagType:{}", userPin,diagType);
        try {
            FirstOrderRightsParam param=new FirstOrderRightsParam().setUserPin(userPin).setDiagType(diagType);
            Result<List<FirstOrderRightsDTO>> result = firstOrderRightsExport.getFirstOrderRights(RxClientUtil.getRxClientDTO(null), param);
            logger.info("FirstOrderRightsRpcImpl->getFirstOrderRights,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("FirstOrderRightsRpcImpl->getFirstOrderRights,error,msg:{},cause:{}", e.getMessage(),e.getCause());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    /**
     * 分页查询用户首单
     *
     * @param param 查询条件
     * @return 用户首单分页信息
     */
    @Override
    @JProfiler(jKey = "rpc.review.MessageSendExportRpcImpl.pageFirstOrderRight", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<FirstOrderRightsDTO> pageFirstOrderRight(FirstOrderRightsParam param) {
        logger.info("FirstOrderRightsRpcImpl-->pageFirstOrderRight param:{}", JsonUtil.toJSONString(param));
        try {
            Result<Pagination<FirstOrderRightsDTO>> result =
                    firstOrderRightsExport.pageFirstOrderRight(RxClientUtil.getRxClientDTO(null), param);
            logger.info("FirstOrderRightsRpcImpl->pageFirstOrderRight,result={}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } catch (Exception e) {
            logger.info("FirstOrderRightsRpcImpl-->pageFirstOrderRight error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "rpc.review.MessageSendExportRpcImpl.whetherHaveOrderRightsWithoutResourceLock", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean whetherHaveOrderRightsWithoutResourceLock(WhetherHaveOrderRightsDTO whetherHaveOrderRightsDTO) {
        logger.info("FirstOrderRightsRpcImpl-->whetherHaveOrderRightsWithoutResourceLock whetherHaveOrderRightsDTO:{}", JsonUtil.toJSONString(whetherHaveOrderRightsDTO));
        try {
            if (whetherHaveOrderRightsDTO == null ||
                    StringUtils.isBlank(whetherHaveOrderRightsDTO.getUserPin()) ||
                    StringUtils.isBlank(whetherHaveOrderRightsDTO.getDoctorPin()) ||
                    whetherHaveOrderRightsDTO.getDiagType() == null
            ) {
                logger.error("FirstOrderRightsRpcImpl->whetherHaveOrderRightsWithoutResourceLock rpc 参数错误 whetherHaveOrderRightsDTO:{}", JsonUtil.toJSONString(whetherHaveOrderRightsDTO));
                throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Result<Boolean> result = orderRightsExport.whetherHaveOrderRightsWithoutResourceLock(RxClientUtil.getRxClientDTO(null), whetherHaveOrderRightsDTO);
            logger.info("FirstOrderRightsRpcImpl->whetherHaveOrderRightsWithoutResourceLock,result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
            logger.error("FirstOrderRightsRpcImpl->whetherHaveOrderRightsWithoutResourceLock, rpc调用返回失败");
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } catch (Throwable e) {
            logger.error("FirstOrderRightsRpcImpl->whetherHaveOrderRightsWithoutResourceLock,error,msg:{},cause:{}", e.getMessage(),e.getCause());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

}