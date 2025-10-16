package com.jd.newnethp.diag.front.center.service.rpc.pet.impl;

import com.jd.atop.pet.api.mo.pet.PetPetInfo;
import com.jd.atop.pet.api.mo.pet.request.PetPetGetRequest;
import com.jd.atop.pet.api.service.pet.PetPetReadServiceProvider;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.pet.PetPetReadServiceProviderRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author lijinzhao6
 * @description: PetPetReadServiceProviderRpcImpl
 * @date 2025/7/14 10:43
 */
@Slf4j
@Service
public class PetPetReadServiceProviderRpcImpl implements PetPetReadServiceProviderRpc {

    @Autowired
    private PetPetReadServiceProvider petPetReadServiceProvider;

    @Override
    @JProfiler(jKey = "PetPetReadServiceProviderRpcImpl.getUserPets", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<PetPetInfo> getUserPets(String userPin) {
        try {
            log.info("PetPetReadServiceProviderRpcImpl.getUserPets userPin:{}", userPin);
            PetPetGetRequest request = new PetPetGetRequest();
            request.setPin(userPin);
            log.info("PetPetReadServiceProviderRpcImpl.getUserPets request:{}", JsonUtil.toJSONString(request));
            final com.jd.blukit.common.domain.Result<List<PetPetInfo>> jsfResult = petPetReadServiceProvider.getUserPets(request);
            log.info("PetPetReadServiceProviderRpcImpl.getUserPets jsfResult:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult.getCode().equals("0")) {
                return jsfResult.getData();
            }
        } catch (Exception e) {
            log.error("PetPetReadServiceProviderRpcImpl.getUserPets exception:", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }


}
