package com.jd.newnethp.diag.front.center.service.rpc.address.impl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.address.AddressInfoExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.b2c.export.api.address.AddressInfoExport;
import com.jdh.b2c.export.base.ApiResult;
import com.jdh.b2c.export.dto.address.AddressInfoDTO;
import com.jdh.b2c.export.param.address.AddressQueryParam;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 获取用户地址
 * author zhangshaodi
 *
 * @date 2022/8/25 18:31
 */
@Service
public class AddressInfoExportRpcImpl implements AddressInfoExportRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private AddressInfoExport addressInfoExport;
    @Override
    @JProfiler(jKey = "com.jdh.b2c.export.api.address.AddressInfoExport.queryAddressList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<AddressInfoDTO> queryAddressList(String userPin) {
        try {
            AddressQueryParam addressQueryParam = new AddressQueryParam();
            addressQueryParam.setUserPin(userPin);
            logger.info("AddressInfoExportRpcImpl--queryAddressList addressQueryParam={},clientInfo={}", JsonUtil.toJSONString(addressQueryParam),JsonUtil.toJSONString(RxClientUtil.getClientInfo()));
            ApiResult<List<AddressInfoDTO>> result = addressInfoExport.queryAddressList(addressQueryParam, RxClientUtil.getClientInfo());
            logger.info("AddressInfoExportRpcImpl--queryAddressList result={}", JsonUtil.toJSONString(result));
            if(result !=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
                return result.getData();
            }
        }catch (Exception e){
            logger.error("AddressInfoExportRpcImpl--queryAddressList-> Error!",e);
            Profiler.businessAlarm(UmpCustomKeyConstant.NETHP_ADDRESSINFOEXPORTRPCIMPL_QUERYADDRESSLIST,
                    System.currentTimeMillis(),
                    String.format("获取用户默认地址异常。活动id=%s,userPin=%s", MDC.get(SystemConstant.RX_LOGID),userPin));
        }
        return new ArrayList<AddressInfoDTO>();
    }
}
