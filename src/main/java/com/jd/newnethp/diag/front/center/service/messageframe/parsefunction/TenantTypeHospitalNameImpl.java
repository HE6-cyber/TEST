package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 取消原因[#TenantTypeHospitalName{${diagInfo.tenantType}}]
 *
 * @author chenweixu3
 * @date 2023-11-08
 */
@Slf4j
@Service("ParseFunction_TenantTypeHospitalName")
public class TenantTypeHospitalNameImpl implements ParseFunction {

    @Autowired
    private DuccUtil duccUtil;

    @Override
    @JProfiler(jKey = "messageframe.parsefunctionimpl.TenantTypeHospitalNameImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = StringUtil.EMPTY;
        try {
            if (StringUtil.isNotBlank(param)) {
                String config = duccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "tenantTypeHospitalName", "");
                if (StringUtil.isNotBlank(config)) {
                    JSONObject obj = JsonUtil.parseObject(config);
                    String hospitalName = obj.getString(param);
                    if (StringUtil.isNotBlank(hospitalName)) {
                        result = hospitalName;
                    }
                }
            }
        } catch (Exception e) {
            log.error("TenantTypeHospitalNameImpl#execute -> has error", e);
        }
        return result;
    }

}