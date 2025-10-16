package com.jd.newnethp.diag.front.center.service.rpc.usersdk;

import com.jd.jr.cis.user.export.vo.CustomerExInfoVo;
import com.jd.jr.cis.user.export.vo.GetUserAuthInfoResponse;
import com.jd.newnethp.diag.front.center.common.enums.LoadType;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto.DynamicInformationConfigV3DTO;
import com.jd.user.sdk.export.domain.UserBasicInfoVo;

import java.util.List;
import java.util.Map;

/**
 * 主站账号组相关
 */
public interface UserInfoSDKService {

    /**
     * 是否plus
     * @param pin
     * @return
     */
    boolean isPlus(String pin);


    /**
     * 根据患者PIN查询患者详细信息
     * @param pin
     * @return
     */
    UserBasicInfoVo getUserBasicInfoByPin(String pin, LoadType loadType);

    /**
     * 批量查询用户信息接口，返回每个帐号的昵称和头像信息
     * @param pins
     * @return
     */
    Map<String, String> getUserInfoByPins(List<String> pins, DynamicInformationConfigDTO dynamicInformationConfigDTO);

    Map<String, String> getUserInfoByPinsV2(List<String> pins, DynamicInformationConfigV3DTO dynamicInformationConfigV3DTO);

    /**
     * 查询用户实名信息
     * @param userPin
     * @return
     */
    GetUserAuthInfoResponse getUserAuthName(String userPin);

    /**
     * 查询用户实名扩展信息
     * @param userPin
     * @return
     */
    CustomerExInfoVo getCustomerExInfo(String userPin);
}
