package com.jd.newnethp.diag.front.center.service.patient.user;

import com.jd.newnethp.diag.front.center.service.patient.user.initData.vo.UserTagVO;
import com.jd.newnethp.diag.patient.center.export.core.dto.user.UserBasicInfoDTO;

import java.util.List;

/**
 * 用户信息接口
 *
 * @author liujiangshan1
 * @date 2022-05-26 19:36
 */
public interface UserInfoService {

    /**
     * 根据pin获取用户信息
     * @param pin
     * @return
     */
    UserBasicInfoDTO getUserBaseInfoByPin(String pin);


    List<UserTagVO> userTag(String userPin, String pageId);
}
