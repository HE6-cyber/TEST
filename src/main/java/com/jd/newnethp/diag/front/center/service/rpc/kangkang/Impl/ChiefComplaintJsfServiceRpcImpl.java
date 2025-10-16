package com.jd.newnethp.diag.front.center.service.rpc.kangkang.Impl;

import cn.hutool.core.util.ObjectUtil;
import com.jd.medicine.b2c.commoncenter.safelog.Logger;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.kangkang.ChiefComplaintJsfServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.kangkang.soa.common.JsfResult;
import com.jdh.kangkang.soa.param.ChiefComplaintParam;
import com.jdh.kangkang.soa.service.ChiefComplaintExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author lijingyi30
 * @date 2024-06-11 16:26
 */
@Service
public class ChiefComplaintJsfServiceRpcImpl implements ChiefComplaintJsfServiceRpc {
    @Autowired
    private ChiefComplaintExportService chiefComplaintExportService;

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.rpc.kangkang.Impl.ChiefComplaintJsfServiceRpcImpl.getChiefComplaint", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String getChiefComplaint(Long chatId,String pin){
        ChiefComplaintParam param = new ChiefComplaintParam();
        param.setUserComplaintId(chatId);
        param.setPin(pin);
        Logger.info("ChiefComplaintJsfServiceRpcImpl->getChiefComplaint,param={}", JsonUtil.toJSONString(param));
        JsfResult<String> result = chiefComplaintExportService.queryChiefComplaint(param);
        Logger.info("ChiefComplaintJsfServiceRpcImpl->getChiefComplaint,result={}", JsonUtil.toJSONString(result));
        if(result.isSuccess() && ObjectUtil.isNotEmpty(result) && ObjectUtil.isNotEmpty(result.getData())){
            return result.getData();
        }
        return null;
    }
}
