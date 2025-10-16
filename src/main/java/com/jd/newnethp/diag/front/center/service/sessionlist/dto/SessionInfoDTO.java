package com.jd.newnethp.diag.front.center.service.sessionlist.dto;

import lombok.Data;

import java.util.Date;

/**
 * 会话列表-会话信息数据实体
 * @author chenweixu3
 * @date 2023/4/24 2:39 PM
 **/
@Data
public class SessionInfoDTO {

    /**
     * 数据标识（1：私人医生+权益私人医生；2：普通）
     */
    private Integer dataType;
    /**
     * 未读数
     */
    private Long unReadNum;
    /**
     * 角色前缀
     */
    private String rolePrefix;
    /**
     * 最后一句话
     */
    private String lastContent;
    /**
     * 最后一次聊天时间戳
     */
    private Long lastChatTime;
    /**
     * 会话问诊单id
     */
    private Long diagId;
    /**
     * payTime 支付时间
     */
    private Long payTime;
    /**
     * expireTime 过期时间
     */
    private Long expireTime;
    /**
     * 私人医生服务包的医生接诊时间
     */
    private Long diagnoseStartTime;
    /**
     * expireTime 距离结束时间
     */
    private Long diagLimitTimes;
    /**
     * 问诊单类型
     */
    private Integer diagType;
    /**
     * 问诊单截止时间
     */
    private Date diagDeadLine;
    /**
     * 商家id
     */
    private Long venderId;
    /**
     * 租户
     */
    private String tenantType;
    /**
     * 会话ID
     */
    private String sid;
    /**
     * 会话风格
     */
    private Integer sidStyle;
    /**
     * 医患唯一标识
     */
    @Deprecated
    private String patientDoctorUniqueId;
    /**
     * 医患关系ID
     */
    private String relationId;
    /**
     * 专家团队id
     */
    private String teamId;
    /**
     * 权益id
     */
    private Long beneficialId;
    /**
     * 权益名字
     */
    private String beneficialName;
    /**
     * 权益包名字
     */
    private String packageName;
    /**
     * cancelStatus 取消状态
     */
    private Integer cancelStatus;
    /**
     * 医生状态  1: 正常，0: 被注销
     */
    private Integer status;
    /**
     * 是否在线
     */
    private Boolean hasOnline;
    /**
     * 患者Id
     */
    private String patientId;
    /**
     * 患者姓名
     */
    private String patientName;
    /**
     * 医生姓名
     */
    private String doctorName;
    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * 医生PIN
     */
    private String doctorPin;
    /**
     * 医生职称
     */
    private String doctorTitle;
    /**
     * 医院
     */
    private String hospital;
    /**
     * 科室
     */
    private String department;
    /**
     * 医生头像
     */
    private String doctorPortrait;
    /**
     *  职业类型 1医生 2护士 3西药师 4公共营养师 5康复师 6心理咨询师 7健康管理师
     */
    private Integer professionType;
    /**
     *  职业类型 1医生 2护士 3西药师 4公共营养师 5康复师 6心理咨询师 7健康管理师
     */
    private String professionTypeName;

    /**
     * 医院ID
     */
    private Long hospitalId;

    public String getDoctorPatientRelation(){
        return this.doctorPin + this.patientId;
    }

}