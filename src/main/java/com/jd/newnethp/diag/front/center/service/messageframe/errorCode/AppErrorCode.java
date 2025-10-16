package com.jd.newnethp.diag.front.center.service.messageframe.errorCode;

import com.jd.medicine.b2c.base.export.error.ErrorCode;

/**
 * 消息触达业务异常码 此系统异常码统一 205开头共6位，构造枚举时，请直接传最后三位异常码即可
 *
 * @author dihuaide
 * @date 2018 -11-09 15:05
 */
public enum AppErrorCode implements ErrorCode {

    /**
     * Service unavailable check send success before app error code.
     */
    SERVICE_UNAVAILABLE_CHECK_SEND_SUCCESS_BEFORE("001", "服务异常，暂时无法判定此消息是否已经发送成功"),

    /**
     * Service unavailable add send msg key app error code.
     */
    SERVICE_UNAVAILABLE_ADD_SEND_MSG_KEY("002", "服务异常，消息发送前加防重锁失败"),

    /**
     * Param trans error app error code.
     */
    PARAM_TRANS_ERROR("004", "内部参数转换失败"),

    /**
     * Message converter can not null app error code.
     */
    MESSAGE_CONVERTER_CAN_NOT_NULL("006", "消息转换器或转换分发器为空"),

    /**
     * Send retry message to mq error app error code.
     */
    SEND_RETRY_MESSAGE_TO_MQ_ERROR("007", "服务异常，向重试MQ写数据异常"),

    /**
     * Message sender can not null app error code.
     */
    MESSAGE_SENDER_CAN_NOT_NULL("008", "服务异常，指定消息发送类为空"),

    /**
     * Not all success app error code.
     */
    NOT_ALL_SUCCESS("009", "消息部分发送成功"),

    /**
     * Already send success app error code.
     */
    ALREADY_SEND_SUCCESS("010", "消息已经发送成功，不需要重新发送"),

    /**
     * All send failed app error code.
     */
    ALL_SEND_FAILED("011", "消息全部发送失败"),

    /**
     * Param lack app error code.
     */
    PARAM_LACK("012", "参数不合法，缺少必要的参数"),

    /**
     * Order id error app error code.
     */
    ORDER_ID_ERROR("019", "订单id为空，消息发送失败"),
    /**
     * User pin error app error code.
     */
    USER_PIN_ERROR("020", "用户pin为空，消息发送失败"),
    /**
     * Doctor pin error app error code.
     */
    DOCTOR_PIN_ERROR("021", "医生pin为空，消息发送失败"),
    /**
     * Phone error app error code.
     */
    PHONE_ERROR("022", "手机号为空，消息发送失败"),
    /**
     * Json transfer error app error code.
     */
    JSON_TRANSFER_ERROR("023", "Json转换对象异常，消息发送失败"),
    /**
     * Param value error app error code.
     */
    PARAM_VALUE_ERROR("024", "入参对象参数错误，消息发送失败"),
    /**
     * Json object value error app error code.
     */
    JSON_OBJECT_VALUE_ERROR("025", "Json转化对象为空，消息发送失败"),
    /**
     * Patient name error app error code.
     */
    PATIENT_NAME_ERROR("027", "患者姓名为空，消息发送失败"),
    /**
     * Rx id error app error code.
     */
    RX_ID_ERROR("028", "处方id为空，消息发送失败"),
    /**
     * Doctor name error app error code.
     */
    DOCTOR_NAME_ERROR("029", "医生姓名为空，消息发送失败"),
    /**
     * Time null error app error code.
     */
    TIME_NULL_ERROR("030", "时间为空，发送消息失败"),
    /**
     * Appoint time error app error code.
     */
    APPOINT_TIME_ERROR("031", "预约时间为空，发送消息失败"),
    /**
     * Origin rx id error app error code.
     */
    ORIGIN_RX_ID_ERROR("035", "第三方处方id为空，发送消息失败"),
    /**
     * Cause null error app error code.
     */
    CAUSE_NULL_ERROR("036", "初步诊断结果为空，发送消息失败"),
    /**
     * Rx status null error app error code.
     */
    RX_STATUS_NULL_ERROR("037", "处方状态为空，发送消息失败"),
    /**
     * Doctor id error app error code.
     */
    DOCTOR_ID_ERROR("038", "医生id为空，发送消息失败"),
    /**
     * Diag info error app error code.
     */
    DIAG_INFO_ERROR("043", "问诊单信息为空，发送消息失败"),
    /**
     * Rx info error app error code.
     */
    RX_INFO_ERROR("044", "处方信息为空，发送消息失败"),

    /**
     * Have no data app error code.
     */
    HAVE_NO_DATA("045", "没有数据"),

    /**
     * EXE_SEND_ERROR
     */
    EXE_SEND_ERROR("046", "执行具体消息发送时出现异常"),

    /**
     * 开方验证码错误
     */
    RX_SMS_VERIFICATIONCODE_ERROR("047", "开方验证码错误"),

    /**
     * 开方验证码发送过于频繁
     */
    RX_SMS_VERIFICATIONCODE_TOO_OFEN("048", "开方验证码发送过于频繁"),

    /**
     * 查询医患关系患者详情异常
     */
    RPC_CALL_DOCTORPATIENTRELATION_ERROR("051", "查询医患关系患者详情异常"),

    /**
     * 查询医患最新sid异常
     */
    RPC_CALL_LATESTSID_ERROR("052", "查询医患最新sid异常"),

    /**
     * 向群发消息接收MQ写数据异常
     */
    SEND_MESSAGE_TO_GROUP_RECEIVE_MQ_ERROR("053", "服务异常，向群发消息接收MQ写数据异常"),

    /**
     * 向群发消息分组MQ写数据异常
     */
    SEND_MESSAGE_TO_GROUP_SPLIT_MQ_ERROR("054", "服务异常，向群发消息分组MQ写数据异常"),
    /**
     * Json transfer error app error code.
     */
    JSON_TRANSFER_ARRAY_ERROR("055", "Json转换对象数组异常，消息发送失败"),

    /**
     * 验证码发送过于频繁
     */
    SMS_VERIFICATIONCODE_TOO_OFEN("056", "验证码发送过于频繁"),

    /**
     * 验证码错误
     */
    SMS_VERIFICATIONCODE_ERROR("057", "验证码错误"),


    /**
     * 查询医患最新diagId异常
     */
    RPC_CALL_LATESTDIAGID_ERROR("058", "查询医患最新diagId异常"),

    /**
     * Field SEND_MESSAGE_TO_MSGCENTER_RECEIVE_MQ_ERROR
     */
    SEND_MESSAGE_TO_MSGCENTER_RECEIVE_MQ_ERROR("059", "服务异常，向消息中心接收MQ写数据异常"),

    /**
     * Field MESSAGE_CENTER_2DB_ERROR
     */
    MESSAGE_CENTER_2DB_ERROR("060", "消息中心消息入库异常"),

    /**
     * Field MESSAGE_CENTER_MSG_INFO_2DB_ERROR
     */
    MESSAGE_CENTER_MSG_INFO_2DB_ERROR("061", "消息中心消息入库异常"),

    /**
     * 群主必须为患者（群成员变更需要）
     */
    GROUP_OWNER_MAST_BE_USER("062", "群主必须为患者"),

    /**
     * 专家团队创建群聊 需要团队id
     */
    NEED_TEAM_ID("064", "需要团队ID"),

    /**
     * 消息类型不存在
     */
    NO_MSG_TYPE("066", "消息类型不存在"),

    /**
     * 消息类型不存在
     */
    PARAM_TYPE_ERROR("067", "参数类型错误"),
    /**
     * 配置不存在
     */
    CONFIG_ERROR("068", "配置不存在"),
    /**
     * 消息组件化，发送校验不通过
     */
    MSG_CHECK_ERROR("069", "消息组件化，发送校验不通过"),
    /**
     * 消息组件化，msgid获取失败
     */
    MSG_ID_CHECK_ERROR("070", "消息组件化，msgId获取失败"),
    /**
     * 私域id不存在
     */
    VENDER_NOT_EXSIST_ERROR("071", "私域不存在"),
    /**
     * 参数不合法
     */
    PARAM_CHECHK_ERROR("072", "参数不合法，校验失败"),
    /**
     * 保存失败，请刷新后重试
     */
    SAVE_FAILURE_ERROR("073", "保存失败，请刷新后重试"),
    /**
     * 持久化失败
     */
    PERSIST_FAILURE_ERROR("074", "持久化失败"),



    ;

    /**
     * code
     */
    private final String code;
    /**
     * description
     */
    private final String description;

    /**
     * @param code
     * @param description
     */
    AppErrorCode(String code, String description) {
        this.code = "205" + code;
        this.description = description;
    }

    @Override
    public String getCode() {
        return this.code;
    }

    @Override
    public String getDescription() {
        return this.description;
    }
}
