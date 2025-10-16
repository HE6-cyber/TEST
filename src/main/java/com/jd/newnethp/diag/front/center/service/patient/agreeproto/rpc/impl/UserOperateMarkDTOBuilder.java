package com.jd.newnethp.diag.front.center.service.patient.agreeproto.rpc.impl;

import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;

/**
 * cf地址
 * https://cf.jd.com/pages/viewpage.action?pageId=247509291
 *
 * @author liujiangshan1
 * @date 2022-01-18 11:43
 */
public class UserOperateMarkDTOBuilder {

    /**
     * appNum 1：老人机急速视频， 2:患者端
     */
    public static int PATIENT_APP_ENUM=1;
    /**
     * 春节送祝福标记
     */
    public static long SPRING_OPERATION_TYPE=20L;
    /**
     * 首页新人浮层弹窗标记
     */
    public static long HOME_PAGE_NEW_USER_TYPE=69L;
    /**
     * 催医生开方
     */
    public static long URGE_DOC_RX_OPERATION_TYPE=52L;

    /**
     * 默认的值
     */
    public static long DEFAULT_SPARE=0L;

    public static UserOperateMarkDTO builderWishQuery(String userPin){
        UserOperateMarkDTO dto=new UserOperateMarkDTO();
        dto.setAppEnum(PATIENT_APP_ENUM);
        dto.setOperateType(SPRING_OPERATION_TYPE);
        dto.setPin(userPin);
        dto.setSpare(DEFAULT_SPARE);
        return dto;
    }

    public static UserOperateMarkDTO buildHomePageNewUserFloatQuery(String userPin){
        UserOperateMarkDTO dto=new UserOperateMarkDTO();
        dto.setAppEnum(PATIENT_APP_ENUM);
        dto.setOperateType(HOME_PAGE_NEW_USER_TYPE);
        dto.setPin(userPin);
        dto.setSpare(DEFAULT_SPARE);
        return dto;
    }

    public static UserOperateMarkDTO builderUrgeDocRxQuery(Long diagId, String userPin){
        UserOperateMarkDTO dto=new UserOperateMarkDTO();
        dto.setAppEnum(2);
        dto.setOperateType(URGE_DOC_RX_OPERATION_TYPE);
        dto.setPin(diagId+userPin);
        dto.setSpare(DEFAULT_SPARE);
        return dto;
    }

}
