package com.jd.newnethp.diag.front.center.service.doctor.dto;

import lombok.Data;

import java.util.Date;

/**
 * 请填写类的描述
 *
 * @author fanxinxin
 * @date 2020-06-02 10:26
 */
@Data
public class DoctorInviteDTO {

    private Long enterpriseId;

    private String enterpriseName;

    private String enterpriseCode;

    private Integer enterpriseType;

    private Integer cooperationType;

    private String thirdId;

    private Integer enterpriseState;

    private String enterpriseIntroduce;

    private Integer representCount;

    private Integer doctorCount;

    private Date createTime;

    private Integer checkStatus;
}
