package com.jd.newnethp.diag.front.center.service.screenTool;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.newnethp.diag.front.center.export.dto.ScreenBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.dto.ScreenRecordInfoDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.ScreenRecordQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.RobotBaseParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ScreenRecordSessionParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.UpdateRobotLiveConfigParam;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;

import java.util.List;
import java.util.Map;

/**
 * @Classname ScreenToolService
 * @Description 自检工具服务
 * @Date 2023/8/14 4:09 下午
 * @Created by xuheng
 */
public interface ScreenToolService {
    /**
     * 获取检测项基础信息
     *
     * @param userPin
     * @param pid
     * @param screenItemId
     * @param screenRecordId
     * @param url
     * @return ScreenBaseInfoDTO
     */
    ScreenBaseInfoDTO getScreenBaseInfo(String userPin, Long pid, Long screenItemId, Long screenRecordId, String url, Integer role, String classId, String chapterId);

    /**
     * 分页查询检测记录
     *
     * @param screenRecordQueryParam
     * @return Pagination<ScreenRecordInfoDTO>
     */
    Pagination<ScreenRecordInfoDTO> listScreenRecord(ScreenRecordQueryParam screenRecordQueryParam);

    /**
     * 删除检测记录
     *
     * @param userPin
     * @param screenRecordId
     * @return true成功，false失败
     */
    boolean delScreenRecord(String userPin, Long screenRecordId);

    /**
     * 处理检测会话
     *
     * @param chatMessage
     * @return
     */
    boolean dealScreenChat(CommonChatMessage chatMessage);

    /**
     * 获取实时消息内容
     *
     * @param streamChatId
     * @param userPin
     * @param screenRecordId
     * @return
     */
    Map getRealTimeMsgContent(String streamChatId, String userPin, Long screenRecordId);

    /**
     * 缓存实时消息内容
     *
     * @param streamChatId
     * @param userPin
     * @param screenRecordId
     * @param body
     * @param isEnd
     * @return
     */
    boolean cacheRealTimeMsgContent(String json);

    /**
     * 缓存实时消息
     *
     * @param json
     * @return
     */
    boolean cacheRealTimeMsgContentForSse(JSONObject json);

    /**
     * 更新消息
     *
     * @param screenRecordId
     * @param mid
     * @param userPin
     * @param jsonObject
     * @return
     */
    boolean updateChatMsg(Long screenRecordId, Long mid, String userPin, JSONObject jsonObject);

    /**
     * 更新ai多轮会话id
     *
     * @param chatMultiTurnId
     * @param userPin
     * @param screenRecordId
     * @return
     */
    boolean updateChatMultiTurnId(String chatMultiTurnId, String userPin, Long screenRecordId);

    /**
     * 获取用户浏览历史记录列表
     *
     * @param userPin 用户PIN
     * @return 浏览历史记录列表
     */
    @Deprecated
    Map getBrowseHistoryByPin(String userPin);

    /**
     * 获取指定检测记录信息
     *
     * @param userPin
     * @param screenRecordId
     * @return
     */
    Map getScreenRecordInfo(String userPin, Long screenRecordId);

    /**
     * 追加评价信息至咚咚消息
     *
     * @param o
     * @return
     */
    boolean updateChatMsgEvaluation(EvaluationEvent o);

    /**
     * 流式消息结束回执
     *
     * @param mid
     * @param userPin
     * @param screenRecordId
     * @return
     */
    boolean streamChatShowEnd(Long mid, String userPin, Long screenRecordId);

    /**
     * 执行流程前的检查
     *
     * @return
     */
    Object executePreAction(String userPin, Long screenItemId);

    /**
     * 停止生成流式消息
     *
     * @param streamChatId
     * @param userPin
     * @param screenRecordId
     * @return
     */
    boolean stopStreamChat(String streamChatId, String userPin, Long screenRecordId, String content,Long diagId);

    /**
     * 获取用户浏览历史记录列表
     *
     * @param userPin
     * @param screenItemId
     * @return 浏览历史记录列表
     */
    Map getBrowseHistory(String userPin, Long screenItemId);

    Map<String, List<String>> getProductIdBrowseHistory(String userPin, Map<String, List<JSONObject>> skuCategoryMap, Integer limit);

    /**
     * 中间页逻辑
     *
     * @param userPin
     * @param screenItemId
     * @return
     */
    Object executeMiddleAction(String userPin, Long screenItemId);


    /**
     * 获取指定记录的倒计时
     *
     * @param userPin
     * @param screenRecordId
     * @param screenItemId
     * @return
     */
    Map getCountdown(String userPin, Long screenRecordId, Long screenItemId);

    /**
     * 获取检测项基础信息
     *
     * @param screenRecordSessionParam
     * @return
     */
    Long startRecordSession(ScreenRecordSessionParam screenRecordSessionParam);

    /**
     * 创建新话题
     *
     * @param screenRecordSessionParam
     * @return
     */
    Boolean createNewTopic(ScreenRecordSessionParam screenRecordSessionParam);

    /**
     * 获取卡片跳转主诉
     *
     * @param robotUUid
     * @return
     */
    String getRobotDoctorCardComplaint(String robotUUid, String pin);

    /**
     * 获取机器人配置信息
     *
     * @param param
     * @return
     */
    Map getRobotLiveConfig(RobotBaseParam param);

    /**
     * 修改机器人实时配置信息
     *
     * @param param
     * @return
     */
    Boolean updateRobotLiveConfig(UpdateRobotLiveConfigParam param);

    /**
     * 创建新的chatcode并更新到ScreenRecord
     * @param screenItemInfo
     * @return 新的chatcode
     */
    String createJDHAiChatCodeAndUpdate(ScreenItemInfo screenItemInfo);
}
