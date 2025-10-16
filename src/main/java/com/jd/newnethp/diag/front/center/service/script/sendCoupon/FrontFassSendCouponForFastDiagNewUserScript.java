package com.jd.newnethp.diag.front.center.service.script.sendCoupon;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ReceiveNewUserRightDTO;
import com.jd.newnethp.diag.front.center.service.newuser.NewUserService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 极速新人自动领券，无弹窗(预问诊、医生列表等场景)
 * @author pengdeman
 */
public class FrontFassSendCouponForFastDiagNewUserScript extends SingletonScript {

    @Autowired
    private NewUserService newUserService;

    @Override
    public Object run(Binding binding) {
        if (!binding.hasVariable("userPin")) {
            logger.error("FrontFassSendCouponForFastDiagNewUserScript->userPin is null!");
            return null;
        }
        String userPin = (String) binding.getVariable("userPin");
        JSONObject bodyJson = new JSONObject();
        bodyJson.put("userPin", userPin);
        bodyJson.put("sceneCode", "QuickDiagNewUser");
        newUserService.getNewUserLabel(bodyJson);
        ReceiveNewUserRightDTO receiveNewUserRightDTO = new ReceiveNewUserRightDTO();
        receiveNewUserRightDTO.setPopUpFlag(false);
        return receiveNewUserRightDTO;
    }
}
