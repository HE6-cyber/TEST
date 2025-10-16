package com.jd.newnethp.diag.front.center.service.messageframe.parsefunction;

import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseFunction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 医患间是否存在诊后订单[#hasAfterDiagOrder{${diagInfo.userPin},${diagInfo.doctorPin}}]
 *
 * @author chenweixu3
 * @date 2022-12-2 20:55
 */
@Slf4j
@Service("ParseFunction_hasAfterDiagOrder")
public class HasAfterDiagOrderImpl implements ParseFunction {

    @Autowired
    private ImMessageExportRpc imMessageExportRpc;

    @Override
    @JProfiler(jKey = "front.center.parsefunction.HasAfterDiagOrderImpl.execute", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String execute(String param, String paramMap) {
        String result = Boolean.TRUE.toString();
        try {
            if (StringUtil.isNotBlank(param)) {
                String[] paramArr = param.split(",");
                if (paramArr.length == 2) {
                    String userPin = paramArr[0];
                    String doctorPin = paramArr[1];
                    Boolean doctorNewPatient = imMessageExportRpc.isDoctorNewPatient(userPin, doctorPin);
                    if (Objects.equals(Boolean.TRUE, doctorNewPatient)) {
                        result = Boolean.FALSE.toString();
                    }
                }
            }
        } catch (Exception e) {
            log.error("HasAfterDiagOrderImpl#execute -> has error", e);
        }
        return result;
    }

}