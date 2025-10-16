package com.jd.newnethp.diag.front.center.service.sessionlist.dto;

import lombok.Data;

import java.util.List;

/**
 * 会话列表-返回实体
 * @author chenweixu3
 * @date 2023/4/24 2:39 PM
 **/
@Data
public class SessionListDTO {

    /**
     * 总未读数
     */
    private Long allUnReadNum;
    /**
     * 私人医生会话
     */
    List<SessionInfoDTO> patientDoctorPersonalDetailDTOS;
    /**
     * 普通会话
     */
    List<SessionInfoDTO> patientDoctorDetailDTOS;

}