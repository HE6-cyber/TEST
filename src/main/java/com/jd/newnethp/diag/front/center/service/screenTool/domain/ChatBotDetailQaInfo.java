package com.jd.newnethp.diag.front.center.service.screenTool.domain;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName ChatBotDetailQaInfo
 * @Author gaoyanguo3
 * @Description
 * @Date 17:18 2025/4/21
 **/
@Data
public class ChatBotDetailQaInfo {

    private Long  detailedQaId;

    private Integer remainingRound;

    private String detailedAaStatus;

    private String  intent;

    private String  subcommand;
    /**
     * 进入详细问诊的时候的pid
     */
    private Long  patientId;
    /**
     * 入参中的query 字段
     */
    @JSONField(serialize = false)
    private String query;
    /**
     * 问诊单Id
     */
    private Long diagId;

    private Long orderId;
    /**
     * 主动打断详细问诊的场景。newTopic:创建新话题  patientSelect: 用户主动切换档案  userStop:用户主动结束   newRecord: 重新进入打断
     * 新话题：中断当前
     * 切档案：中断当前
     * 主动结束： 强制end,属于正常逻辑
     * 重新进入打断上一个：中断上一个
     */
    private String userStopScene;

    private long  detailedStartTime;

    private long  detailedEndTime;

    private long  diagCreateTime;

    private long  diagEndTime;

    private long  startTime;

    private Integer currentRounds= 0;

    private Map<String,Object> extInfo =new HashMap<>();
    /**
     * 兼容线上逻辑
     */
    private String isClickCard;

    private String bizCode;

    private String  detailedQaIdStr;

    private Long screenRecordId;

    private String pictureBizCode;

    private String pictureAiType;









}
