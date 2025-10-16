package com.jd.newnethp.diag.front.center.service.rpc.patient.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patient.SubmitOrderPageServiceExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.ShowSkuInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.UserInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.param.SubmitOrderCardParam;
import com.jd.newnethp.diag.patient.center.export.core.service.diagorder.SubmitOrderPageServiceExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/9/24 17:15
 */
@Service
public class SubmitOrderPageServiceExportRpcImpl implements SubmitOrderPageServiceExportRpc {
    private Logger logger = LogUtil.getLogger(getClass());
    @Autowired
    private SubmitOrderPageServiceExport submitOrderPageServiceExport;
    @Override
    @JProfiler(jKey = "rpc.patient.submitOrderPageServiceExport.getSubmitOrderCardInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ShowSkuInfoDTO getSubmitOrderCardInfo(String userPin,Integer cardScene) {
        try {
            SubmitOrderCardParam submitOrderCardParam = new SubmitOrderCardParam();
            submitOrderCardParam.setUserPin(userPin);
            submitOrderCardParam.setCardScene(cardScene);
            logger.info("SubmitOrderPageServiceExportRpcImpl-->getSubmitOrderCardInfo submitOrderCardParam={}",JsonUtil.toJSONString(submitOrderCardParam));
            Result<List<ShowSkuInfoDTO>> result = submitOrderPageServiceExport.getSubmitOrderCardInfo(submitOrderCardParam);
            logger.info("SubmitOrderPageServiceExportRpcImpl-->getSubmitOrderCardInfo result={}",JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && CollectionUtil.isNotEmpty(result.getData())) {
                List<ShowSkuInfoDTO> data = result.getData();
                return data.get(0);
            }
        } catch (Exception e) {
            logger.error("SubmitOrderPageServiceExportRpcImpl-->getSubmitOrderCardInfo exception", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR, "call submitOrderPageServiceExport.getSubmitOrderCardInfo exception");
        }
        return null;
    }
}
