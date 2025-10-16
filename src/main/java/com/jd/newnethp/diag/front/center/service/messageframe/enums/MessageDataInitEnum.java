package com.jd.newnethp.diag.front.center.service.messageframe.enums;


import com.jd.newnethp.diag.front.center.service.messageframe.util.MessageConstants;

/**
 * 消息参数初始化枚举
 *
 * @author chenweixu3
 * @date 2021/04/08
 */
public enum MessageDataInitEnum {



    /*******************************************  通用属性排序从0开始  ***************************************************/
    /**
     * 问诊单信息（含自定义扩展信息）
     */
    COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT("diagInfo", 0, "问诊单信息（含扩展信息）"),
    /**
     * 问诊单信息（含自定义扩展信息）
     */
    COMMON_DIAGINFOOFFLINE_OF_MESSAGE_DATA_INIT("diagInfoOffline", 1, "问诊单信息（含扩展信息）"),
    /**
     * innerBusinessData
     */
    COMMON_INNERBUSINESSDATA_OF_MESSAGE_DATA_INIT("innerBusinessData", 1, "innerBusinessData"),
    /**
     * businessData
     */
    COMMON_BUSINESSDATA_OF_MESSAGE_DATA_INIT("businessData", 2, "businessData"),
    /**
     * relationDiagInfo
     */
    COMMON_RELATIONDIAGINFO_OF_MESSAGE_DATA_INIT("relationDiagInfo", 3, "relationDiagInfo"),
    /**
     * doctorInfoDetail
     */
    COMMON_DOCTORINFODETAIL_OF_MESSAGE_DATA_INIT("doctorInfoDetail", 4, "doctorInfoDetail"),
    /**
     * doctorInfo
     */
    COMMON_DOCTORINFO_OF_MESSAGE_DATA_INIT("doctorInfo", 5, "doctorInfo"),
    /**
     * doctorInfoByVenderId
     */
    COMMON_DOCTORINFOBYVENDERID_OF_MESSAGE_DATA_INIT("doctorInfoByVenderId", 6, "doctorInfoByVenderId"),
    /**
     * transferApply
     */
    COMMON_TRANSFERAPPLY_OF_MESSAGE_DATA_INIT("transferApply", 7, "transferApply"),
    /**
     * picArray
     */
    COMMON_PICARRAY_OF_MESSAGE_DATA_INIT("picArray", 9, "picArray"),
    /**
     * consultationInfoDTO
     */
    COMMON_CONSULTATIONINFODTO_OF_MESSAGE_DATA_INIT("consultationInfoDTO", 10, "consultationInfoDTO"),
    /**
     * baseDiagInfoDTO
     */
    COMMON_BASEDIAGINFODTO_OF_MESSAGE_DATA_INIT("baseDiagInfoDTO", 11, "baseDiagInfoDTO"),
    /**
     * triageDepartmentDTO
     */
    COMMON_TRIAGEDEPARTMENTDTO_OF_MESSAGE_DATA_INIT("triageDepartmentDTO", 12, "triageDepartmentDTO"),
    /**
     * picArrayDetail
     */
    COMMON_PICARRAYDETAIL_OF_MESSAGE_DATA_INIT("picArrayDetail", 13, "picArrayDetail"),
    /**
     * doctorAssistantRelationDTOS
     */
    COMMON_DOCTORASSISTANTRELATIONDTO_OF_MESSAGE_DATA_INIT("doctorAssistantRelationDTOS", 14, "doctorAssistantRelationDTOS"),
    /**
     * doctorBaseInfoClientDTO
     */
    COMMON_DOCTORBASEINFOCLIENTDTO_OF_MESSAGE_DATA_INIT("doctorBaseInfoClientDTO", 15, "doctorBaseInfoClientDTO"),
    /**
     * doctorSETag
     */
    COMMON_DOCTORSETAG_OF_MESSAGE_DATA_INIT("doctorSETag", 16, "doctorSETag"),
    /**
     * questionnaireInitDTO
     */
    COMMON_QUESTIONNAIRE_INITDTO_OF_MESSAGE_DATA_INIT("questionnaireInitDTO", 17, "questionnaireInitDTO"),
    /**
     * questionnaireInitDTO
     */
    COMMON_DOCTOR_INFO_OFFLINE_DATA_INIT("doctorInfoOffline", 18, "doctorInfoOffline"),
    /**
     * 是否存在诊后报道关系
     */
    COMMON_DOCTOR_PATIENT_AFTER_DIAG_RELATION_INIT("relationAfterDiag",19,"relationAfterDiag"),
    /**
     * 非医权益品牌采购-欢迎语查询
     */
    COMMON_NON_DOCTOR_BENEFICIAL_VENDER_MESSAGE("beneficialWelcomeWord",20,"beneficialWelcomeWord"),
    /**
     * 通过子单查询父单信息
     */
    COMMON_PARENT_DIAG_INFO_INIT("parentDiagInfo",21,"parentDiagInfo"),
    /**
     * 问诊单sku信息
     */
    COMMON_DIAG_SKU_INFO_INIT("diagSkuInfo",22,"diagSkuInfo"),
    /**
     * 问诊单sku信息-扩展字段
     */
    COMMON_DIAG_SKU_EXT_DATA_INIT("diagSkuExtInfo",23,"diagSkuExtInfo"),
    /**
     * 问诊单扩展字段faas实现
     */
    COMMON_DIAG_EXT_DATA_INIT("diagExtInfo",24,"问诊单扩展字段faas实现"),

    /**
     * 患者信息
     */
    COMMON_PATIENT_DATA_INIT("patient",25,"患者信息"),
    /**
     * 权益信息
     */
    COMMON_RIGHT_DATA_INIT("rightInfo",26,"权益信息"),

    /**
     * 医生详情信息
     */
    DOCTOR_INFO_DETAIL_CLIENT("doctorInfoDetailClientDTO",26,"医生详情信息（和医生主页是一个）"),


    PENNANT_INIT("pennantInfo",28,"锦旗详情"),
    /*******************************************  非通用属性排序从1000开始  **********************************************/


    /**
     * groupReceptionDoctorPin
     */
    PRI_GROUPRECEPTIONDOCTORPIN_OF_MESSAGE_DATA_INIT("groupReceptionDoctorPin", 1000, "groupReceptionDoctorPin"),
    /**
     * 问诊单完成事件咚咚消息 - 家庭医生 sid
     */
    PRI_DIAGFINISHDDFDOCTORORDERSID_OF_MESSAGE_DATA_INIT("diagFinishDDfDoctorOrderSid", 1001, "问诊单完事件咚咚消息 - 家庭医生 sid"),
    /**
     * 问诊单完成事件咚咚消息 - 家庭医生 单聊消息
     */
    PRI_DIAGFINISHDDBUILDFDOCTORMSGLIST_OF_MESSAGE_DATA_INIT("diagFinishDDbuildFDoctorMsgList", 1002, "问诊单完事件咚咚消息 - 家庭医生 单聊消息"),
    /**
     * 问诊单接诊事件咚咚消息 - diagReplyAfterImageMsgSys2Doctor
     */
    PRI_DIAGREPLYAFTERIMAGEMSGSYS2DOCTOR_OF_MESSAGE_DATA_INIT("diagReplyAfterImageMsgSys2Doctor", 1003, "diagReplyAfterImageMsgSys2Doctor"),
    /**
     * 问诊单接诊事件咚咚消息 - diagReplyYunDtpMsgIsFirstOrder
     */
    PRI_DIAGREPLYYUNDTPMSGISFIRSTORDER_OF_MESSAGE_DATA_INIT("diagReplyYunDtpMsgIsFirstOrder", 1004, "diagReplyYunDtpMsgIsFirstOrder"),
    /**
     * 问诊单接诊事件咚咚消息 - diagReplyFastDiagMsgLatestSession
     */
    PRI_DIAGREPLYFASTDIAGMSGLATESTSESSION_OF_MESSAGE_DATA_INIT("diagReplyFastDiagMsgLatestSession", 1005, "diagReplyFastDiagMsgLatestSession"),
    /**
     * 问诊单接诊事件咚咚消息 - diagReplyFastDiagMsgSysMsgPatientFirst
     */
    PRI_DIAGREPLYFASTDIAGMSGSYSMSGPATIENTFIRST_OF_MESSAGE_DATA_INIT("diagReplyFastDiagMsgSysMsgPatientFirst", 1006, "diagReplyFastDiagMsgSysMsgPatientFirst"),
    /**
     * 问诊单接诊事件咚咚消息 - diagReplyFastDiagMsgGykf2PhaseImFiltered
     */
    PRI_DIAGREPLYFASTDIAGMSGGYKF2PHASEIMFILTERED_OF_MESSAGE_DATA_INIT("diagReplyFastDiagMsgGykf2PhaseImFiltered", 1007, "diagReplyFastDiagMsgGykf2PhaseImFiltered"),
    /**
     * 问诊单接诊事件咚咚消息 - diagReplyFastDiagMsgAutoMsgForGykf
     */
    PRI_DIAGREPLYFASTDIAGMSGAUTOMSGFORGYKF_OF_MESSAGE_DATA_INIT("diagReplyFastDiagMsgAutoMsgForGykf", 1008, "diagReplyFastDiagMsgAutoMsgForGykf"),
    /**
     * 问诊单接诊事件咚咚消息 - diagReplyCommonMsgContent
     */
    PRI_DIAGREPLYCOMMONMSGCONTENT_OF_MESSAGE_DATA_INIT("diagReplyCommonMsgContent", 1009, "diagReplyCommonMsgContent"),
    /**
     * 问诊单接诊事件咚咚消息 - diagReplyCommonMsgIntroduce
     */
    PRI_DIAGREPLYCOMMONMSGINTRODUCE_OF_MESSAGE_DATA_INIT("diagReplyCommonMsgIntroduce", 1010, "diagReplyCommonMsgIntroduce"),
    /**
     * 问诊单接诊事件咚咚消息 - diagReplySingleFDoctorReplyCard
     */
    PRI_DIAGREPLYSINGLEFDOCTORREPLYCARD_OF_MESSAGE_DATA_INIT("diagReplySingleFDoctorReplyCard", 1011, "diagReplySingleFDoctorReplyCard"),
    /**
     * 问诊单接诊事件咚咚消息 - diagReplyAddAntSwitch
     */
    PRI_DIAGREPLYADDANTSWITCH_OF_MESSAGE_DATA_INIT("diagReplyAddAntSwitch", 1012, "diagReplyAddAntSwitch"),
    /**
     * 问诊单接诊事件咚咚消息 - diagReplyCheckApplyOpenRxEnable
     */
    PRI_DIAGREPLYCHECKAPPLYOPENRXENABLE_OF_MESSAGE_DATA_INIT("diagReplyCheckApplyOpenRxEnable", 1013, "diagReplyCheckApplyOpenRxEnable"),
    /**
     * 微信小程序消息自动回复消息配置 - wechatMiniProgramMsgData
     */
    PRI_WECHATMINIPROGRAMMSGDATA_OF_MESSAGE_DATA_INIT("wechatMiniProgramMsgData", 1014, "wechatMiniProgramMsgData"),
    /**
     * 问诊单接诊事件 用户消息暂存咚咚消息 - userMessageStorage
     */
    PRI_USERMESSAGESTORAGE_OF_MESSAGE_DATA_INIT("userMessageStorage", 1015, "userMessageStorage"),
    /**
     * 问诊单支付完成事件 依据权益包id和用户pin查询首单记录 - familyDoctorFirstOrderDTO
     */
    PRI_FAMILYDOCTORFIRSTORDERDTO_OF_MESSAGE_DATA_INIT("familyDoctorFirstOrderDTO", 1016, "familyDoctorFirstOrderDTO"),
    /**
     * 查询医生信息
     */
    PRI_DOCTORBASEINFOCLIENTDTO_OF_MESSAGE_DATA_INIT("doctorBaseInfoClientDTOPri", 1017, "doctorBaseInfoClientDTOPri"),
    /**
     * patientRelationBaseDTO
     */
    PRI_PATIENTRELATIONBASEDTO_OF_MESSAGE_DATA_INIT("patientRelationBaseDTO", 1018, "patientRelationBaseDTO"),
    /**
     * singleDiagInfoDTO
     */
    PRI_SINGLEDIAGINFODTO_OF_MESSAGE_DATA_INIT("singleDiagInfoDTO", 1019, "singleDiagInfoDTO"),
    /**
     * 健管-服务包履约成功消息触达
     */
    PRI_HM_FULFILFINISH_DATA_INIT("fulfilFinishData", 1020, "fulfilFinishData"),
    /**
     * diagInfo.userPin & diagInfo.doctorPin = hasYunDTPNum(true or false)
     */
    PRI_HASYUNDTPNUM_DATA_INIT("hasYunDTPNum", 1021, "hasYunDTPNum"),
    /**
     * DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM -> DIAG_PAY_FINISHED_TO_DOCTOR payFinishSmsExpertTeamData
     */
    PRI_PAYFINISHSMSEXPERTTEAMDATA_DATA_INIT("payFinishSmsExpertTeamData", 1022, "payFinishSmsExpertTeamData"),
    /**
     * buildMsgListForDiagCanceling
     */
    PRI_BUILDMSGLISTFORDIAGCANCELING_DATA_INIT("buildMsgListForDiagCanceling", 1023, "buildMsgListForDiagCanceling"),
    /**
     * whetherOverseasDiag
     */
    PRI_WHETHEROVERSEASDIAG_DATA_INIT("whetherOverseasDiag", 1024, "whetherOverseasDiag"),
    /**
     * latestSidInit
     */
    LATEST_SID_INIT("latestSid",1025,"最近会话"),
    /**
     * 复诊提醒入参
     */
    REVIEW_CALL_PARAM_INIT("reviewCallParam",1026,"复诊提醒入参"),
    /**
     * 最近的医患关系
     */
    LATEST_PATIENT_RELATION_INIT("latestPatientRelation",1027,"最近的医患会话"),
    /**
     * 是否购药
     */
    WHETHER_PURCHASE_DRUG_INIT("whetherPurchaseDrug",1028,"问诊单是否购药"),
    /**
     * 春节欢迎语
     */
    SPRING_WISH_WORDS_INIT("springWishWords",1029,"春节欢迎语"),
    /**
     * 线下就诊记录状态
     */
    OFFLINE_MEDICAL_RECORDS_STATUS("offlineMedicalRecords",1030,"线下就诊记录"),
    /**
     * 夜间速诊-问诊结束后查询该问诊单所有会话记录判定责任人
     */
    NIGHTFASTDIAG_COMMUNICATION_INFO("NFDExceptionResponsibleRole",1031,"问诊结束后查询该问诊单所有会话记录判定是否存在有效沟通"),
    /**
     * 订单转化是否新人和领取
     */
    USER_NEW_AND_RECEIVE_INIT("userNewAndReceive", 1032, "userNewAndReceive"),

    /**
     * 优惠券入参
     */
    COUPON_PARAM_INIT(MessageConstants.MSG_PARAM_COUPON,1033,"优惠券信息"),

    /**
     * 优惠券入参
     */
    CALL_ERROR_CODE_INIT(MessageConstants.MSG_PARAM_CALL_ERROR,1034,"通话异常code"),

    /**
     * passParam
     */
    PASS_PARAM_INIT("passParam",1035,"事件透传参数"),

    /**
     * 是否订阅微信模板
     */
    IS_SUBSCRIBE_INIT("isSubscribe",1036,"是否订阅微信模板"),

    /**
     * 互医返回跳转url
     */
    HY_URL_INIT("HYReturnUrl",1037,"互医返回跳转url"),

    /**
     * 安定venderName
     */
    ANDING_VENDER_NAME_INIT("anDingVenderName",1038,"安定venderName"),

    /**
     * 旧的预约时间
     */
    OLD_APPOINTMENT_TIME_INIT("oldAppointmentTime",1039,"旧的预约时间"),

    /**
     * 外呼电话号码初始化
     */
    OUTBOUND_PHONE_NUMBER_INIT("outboundPhoneNumber",1040,"外呼电话号码初始化"),

    /**
     * 复诊资料数据
     */
    SUBSEQUENT_VISIT_DATA("subsequentVisitData", 1041, "复诊资料数据"),
    /**
     * 医师节发送时间
     */
    MEDICAL_WORKERS_DAY_BLESSING_REMIND("medicalWorkersDayBlessingRemindDTO",1042,"医师节发送时间"),

    /**
     * 医生便捷复诊服务
     */
    PRI_DOCTOR_SERVICE_CONVENIENT_FOLLOW_UP_INIT("doctorServiceConvenientFollowUp", 1043, "医生便捷复诊服务"),

    /**
     * 接诊推送医生卡片消息实体
     */
    DOCTOR_OTHER_INFO_DTO_INIT("doctorOtherInfoDTO",1044,"接诊推送医生卡片消息实体"),

    /**
     * 问诊单接诊事件咚咚消息 - diagReplyKeFuTransferCardMsg
     */
    PRI_DIAGREPLYKEFUTRANSFERCARDLSTESTSESSION_OF_MESSAGE_DATA_INIT("diagReplyKeFuTransferCardLstestSession", 1045, "diagReplyKeFuTransferCardLstestSession"),

    /**
     * 获取问医生卡片数据（随访任务-健康检测数据页面-问医生-发送数据卡片）
     */
    HEALTH_DETECTION_DATA_INIT("healthDetectionData",1050,"获取问医生卡片数据"),

    /**
     * im聊天页转极速问诊 - diagReplyImGuideFastMsg
     */
    PRI_DIAGREPLYIMGUIDE_OF_MESSAGE_DATA_INIT("diagReplyImGuideFastMsgInit", 1051, "diagReplyImGuideFastMsgInit"),

    /**
     * 处方复诊日历提醒-咚咚卡片-卡中卡初始化类
     */
    RX_REVIEW_SUB_DD_CARD_IN_CARD_INIT("rxReviewSubDDCardInCard", 1052, "rxReviewSubDDCardInCard"),

    /**
     * 处方复诊日历提醒-短信-跳转链接初始化类
     */
    RX_REVIEW_SUB_SMS_URL_INIT("rxReviewSubSmsUrl", 1053, "rxReviewSubSmsUrl"),

    /**
     * 药品sku信息
     */
    DRUG_SKU_INFO("drugSkuInfo", 1054, "药品sku信息"),

    /**
     * 随访评估任务
     */
    DIAGREPLYASSESSMENTTASKSINIT_OF_MESSAGE_DATA_INIT("assessmentTask", 1055, "assessmentTask"),

    /**
     * 是否补充问诊单信息
     */
    DIAGSUPPLY_INFO("diagSupplyInfo", 1056, "diagSupplyInfo"),

    /**
     * AI意图识别
     */
    PSYCHOLOGY_INTENT("psychologyIntent", 1057, "psychologyIntent"),


    /**
     * 复诊资料数据
     */
    SUBSEQUENT_VISIT_DATA_DIAG_ID("subsequentVisitDataDiagId", 1058, "复诊资料数据"),

    ;

    /**
     * 框架获取实现类使用的key
     */
    private String key;
    /**
     * 实现类排序
     */
    private Integer order;
    /**
     * 描述
     */
    private String desc;

    MessageDataInitEnum(String key, Integer order, String desc) {
        this.key = key;
        this.order = order;
        this.desc = desc;
    }

    public String getKey() {
        return key;
    }

    public Integer getOrder() {
        return order;
    }

    public String getDesc() {
        return desc;
    }

    @Override
    public String toString() {
        return "MessageDataInitEnum{" +
                "key='" + key + '\'' +
                ", order=" + order +
                ", desc='" + desc + '\'' +
                '}';
    }

}