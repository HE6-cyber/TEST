package com.jd.newnethp.diag.front.center.service.rpc.pet;

import com.jd.atop.pet.api.mo.pet.PetPetInfo;

import java.util.List;

/**
 * @author lijinzhao6
 * @description: 宠物档案
 * @date 2025/7/14 10:43
 */
public interface PetPetReadServiceProviderRpc {

    /**
     * 获取用户宠物档案
     *
     * @param userPin
     * @return
     */
    List<PetPetInfo> getUserPets(String userPin);

}
