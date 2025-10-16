package com.jd.newnethp.diag.front.center.service.screenTool;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.EventMessage;
import com.jd.newnethp.diag.message.center.export.dto.dongdong.base.ChatMessageUser;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.in.diag.export.im.dto.SessionTenantParam;
import org.apache.commons.collections.MapUtils;

import java.util.*;

/**
 * @Classname ScreenInfo
 * @Description 检测项信息
 * @Date 2023/8/14 9:02 下午
 * @Created by xuheng
 */
public class ScreenItemInfo {
    /**
     * 检测项id
     * 关联检测模版
     */
    private Long screenItemId;
    /**
     * 检测项名称
     * 关联检测模版
     */
    private String screenItemName;

    /**
     * 检测主诉
     */
    private String screenDesc;

    /**
     * 检测科室id
     */
    private Long screenDepartmentId;
    /**
     * 父id
     */
    private Long parentId;
    /**
     * 检测项集合(兄弟检测项)
     */
    private List<Long> screenItemIds;
    /**
     * 检测记录id
     * 业务主键
     */
    private Long screenRecordId;
    /**
     * 会话id
     */
    private String sid;
    /**
     * 会话类型
     * 0单聊  1群聊
     */
    private Integer chatType;
    /**
     * 租户
     */
    private String tenantType;
    /**
     * 用户pin
     */
    private String pin;

    /**
     * 患者id
     */
    private Long pid;

    /**
     * 机器人pin
     */
    private String chatBotPin;

    /**
     * 检测项详情扩展
     */
    private Map<String, Map<String, Object>> screenDetailsExt = new HashMap<>();
    /**
     * 扩展属性
     */
    private Map extInfo;

    /**
     * 机器人物角色
     */
    private Integer role;

    /**
     * 服务的开始时间
     */
    private Date startTime;

    /**
     * screenRecord对象中的extinfo值
     */
    private String recordExtInfo;

    /**
     * 配置，1为后端立刻发送，0为前端调用接口触发发送
     * 从配置初始化，不可修改
     */
    private Integer msgPush = 1;

    /**
     * 流程id相关物料缓存过期延迟时间
     */
    private Long materialCacheDelaySecond;

    /**
     * 客户端请求连接
     */
    private String url;
    /**
     * 场景标记 心情树洞：moodTreeHold
     */
    private String robotSceneFlag = "jdhChatbot";

    /**
     * 是否开启markdown格式展示
     */
    private Boolean markdown = false;

    /**
     * sse的配置信息
     */
    private Map sseConfig = new HashMap();

    private String unionId;

    private String groupId;

    /**
     * 是否创建新的检测Id
     */
    private boolean createNewRecord =false;
    /**
     * 业务标记
     */
    private String businessFlag;
    /**
     * 给算法的相关参数
     */
    private Map<String,Object>   parameterMap =new HashMap<>();

    /**
     * 是否开启总结
     * @return
     */
    private boolean isSummary;

    public boolean isSummary() {
        return isSummary;
    }

    public void setSummary(boolean summary) {
        isSummary = summary;
    }

    public Long getScreenItemId() {
        return screenItemId;
    }

    public void setScreenItemId(Long screenItemId) {
        this.screenItemId = screenItemId;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Long getScreenRecordId() {
        return screenRecordId;
    }

    public void setScreenRecordId(Long screenRecordId) {
        this.screenRecordId = screenRecordId;
    }

    public String getSid() {
        return sid;
    }

    public void setSid(String sid) {
        this.sid = sid;
    }

    public List<Long> getScreenItemIds() {
        return screenItemIds;
    }

    public void setScreenItemIds(List<Long> screenItemIds) {
        this.screenItemIds = screenItemIds;
    }

    public String getScreenItemName() {
        return screenItemName;
    }

    public void setScreenItemName(String screenItemName) {
        this.screenItemName = screenItemName;
    }

    public String getTenantType() {
        return tenantType;
    }

    public void setTenantType(String tenantType) {
        this.tenantType = tenantType;
    }

    public Map<String, Map<String, Object>> getScreenDetailsExt() {
        return screenDetailsExt;
    }

    public void setScreenDetailsExt(Map<String, Map<String, Object>> screenDetailsExt) {
        this.screenDetailsExt = screenDetailsExt;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public Long getPid() {
        return pid;
    }

    public void setPid(Long pid) {
        this.pid = pid;
    }

    public Integer getChatType() {
        return chatType;
    }

    public void setChatType(Integer chatType) {
        this.chatType = chatType;
    }

    public String getScreenDesc() {
        return screenDesc;
    }

    public void setScreenDesc(String screenDesc) {
        this.screenDesc = screenDesc;
    }

    public Long getScreenDepartmentId() {
        return screenDepartmentId;
    }

    public void setScreenDepartmentId(Long screenDepartmentId) {
        this.screenDepartmentId = screenDepartmentId;
    }

    public Map getExtInfo() {
        return extInfo;
    }

    public void setExtInfo(Map extInfo) {
        this.extInfo = extInfo;
    }

    public Integer getRole() {
        return role;
    }

    public void setRole(Integer role) {
        this.role = role;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public String getRecordExtInfo() {
        return recordExtInfo;
    }

    public void setRecordExtInfo(String recordExtInfo) {
        this.recordExtInfo = recordExtInfo;
    }

    public Integer getMsgPush() {
        return msgPush;
    }

    public void setMsgPush(Integer msgPush) {
        this.msgPush = msgPush;
    }

    public Long getMaterialCacheDelaySecond() {
        return materialCacheDelaySecond;
    }

    public void setMaterialCacheDelaySecond(Long materialCacheDelaySecond) {
        this.materialCacheDelaySecond = materialCacheDelaySecond;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getRobotSceneFlag() {
        return robotSceneFlag;
    }

    public void setRobotSceneFlag(String robotSceneFlag) {
        this.robotSceneFlag = robotSceneFlag;
    }

    public Boolean getMarkdown() {
        return markdown;
    }

    public void setMarkdown(Boolean markdown) {
        this.markdown = markdown;
    }

    public Map getSseConfig() {
        return sseConfig;
    }

    public void setSseConfig(Map sseConfig) {
        this.sseConfig = sseConfig;
    }

    public String getUnionId() {
        return unionId;
    }

    public void setUnionId(String unionId) {
        this.unionId = unionId;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public boolean isCreateNewRecord() {
        return createNewRecord;
    }

    public void setCreateNewRecord(boolean createNewRecord) {
        this.createNewRecord = createNewRecord;
    }



    public String getBusinessFlag() {
        return businessFlag;
    }

    public void setBusinessFlag(String businessFlag) {
        this.businessFlag = businessFlag;
    }

    public Map<String, Object> getParameterMap() {
        return parameterMap;
    }

    public void setParameterMap(Map<String, Object> parameterMap) {
        this.parameterMap = parameterMap;
    }

    public Integer getChatIndexByChatBackSource(String msgBackSource) {
        if (StringUtil.isBlank(msgBackSource)) {
            return 0;
        }
        int sort = 0;
        List<JSONObject> jsonObjects = new ArrayList<>();
        Map<String, Object> objectMap = this.getScreenDetailsExt().get("chatConfig");
        if (MapUtils.isNotEmpty(objectMap)) {
            Collection<Object> values = objectMap.values();
            if (CollectionUtil.isNotEmpty(values)) {
                for (Object obj : values) {
                    if (Objects.isNull(obj)) {
                        continue;
                    }
                    List<JSONObject> jsonObjects1 = (List<JSONObject>) obj;
                    if (CollectionUtil.isNotEmpty(jsonObjects1)) {
                        for (JSONObject jsonObject : jsonObjects1) {
                            if (jsonObject == null) {
                                continue;
                            }
                            if (Objects.isNull(jsonObject.get("screenChatSort"))) {
                                jsonObject.put("screenChatSort", sort);
                            }
                            if (jsonObject.containsKey("msgBackSource") && jsonObject.get("msgBackSource").equals(msgBackSource)) {
                                return sort;
                            }
                            sort++;
                        }
                        jsonObjects.addAll(jsonObjects1);
                    }
                }
            }
        }
        return sort;
    }

    /**
     * 生成检测项缓存key
     * 用户+检测记录
     * 用于获取检测记录对应的检测项缓存，确保检测项在筛查过程中是固定不变的。
     *
     * @param pin
     * @param screenRecordId
     * @return key
     */
    public static String getScreenItemInfoCacheKey(String pin, String screenRecordId) {
        String key = "screenBaseInfo_" + pin + "_" + screenRecordId;
        return key.toLowerCase();
    }

    /**
     * 生成检测项缓存key
     * 用户+检测记录
     * 用于获取检测记录对应的检测项缓存，确保检测项在筛查过程中是固定不变的。
     *
     * @param pin
     * @param groupId
     * @return key
     */
    public static String getScreenItemInfoGroupIdCacheKey(String pin, String groupId) {
        String key = "screenBaseInfo_groupId_" + pin + "_" + groupId;
        return key.toLowerCase();
    }


    public EventMessage buildEventMessage(Map<String, String> msgLoad) {
        if (MapUtils.isEmpty(msgLoad)) {
            return null;
        }
        final EventMessage eventMessage = new EventMessage();
//        eventMessage.setSid(this.getSid());
        eventMessage.setFromPin(this.getChatBotPin());
        eventMessage.setFromApp(DongDongAppEnum.fromTenant(this.getTenantType()).getDoctorApp());
        eventMessage.setMsgId(this.getScreenRecordId() + "_" + this.getPin() + "_" + System.currentTimeMillis());
        eventMessage.setToApp(DongDongAppEnum.fromTenant(this.getTenantType()).getPatientApp());
        final ChatMessageUser chatMessageUser = new ChatMessageUser();
        chatMessageUser.setApp(DongDongAppEnum.fromTenant(this.getTenantType()).getPatientApp());
        chatMessageUser.setPin(this.getPin());
        eventMessage.setMsgload(msgLoad);
        eventMessage.setTos(Collections.singletonList(chatMessageUser));
        return eventMessage;
    }

    public DongDongMsgChannelDTO buildTextMessage(JSONObject msg) {
        DongDongMsgChannelDTO dongDongMsgChannelDTO = null;
        if (MapUtils.isNotEmpty(msg) && msg.containsKey("screenChatSort") && msg.containsKey("msgType")) {
            dongDongMsgChannelDTO = new DongDongMsgChannelDTO();
            dongDongMsgChannelDTO.setMsgId(this.getScreenRecordId() + "_" + this.getPin() + "_" + System.currentTimeMillis());
            dongDongMsgChannelDTO.setDiagId(this.getScreenRecordId() + "");
            Long diagId = msg.getLong("diagId");
            if (Objects.nonNull(diagId)){
                dongDongMsgChannelDTO.setDiagId(diagId + "");
            }
            dongDongMsgChannelDTO.setSid(this.getSid());
            dongDongMsgChannelDTO.setType(msg.getString("msgType"));
            dongDongMsgChannelDTO.setNativeId(msg.getString("nativeId"));
            dongDongMsgChannelDTO.setUrl(msg.getString("url"));
            dongDongMsgChannelDTO.setWidth(msg.getString("width"));
            dongDongMsgChannelDTO.setHeight(msg.getString("height"));
            dongDongMsgChannelDTO.setDuration(msg.getString("duration"));
            dongDongMsgChannelDTO.setActionCode(msg.getString("actionCode"));
            //消息发送者医生端
            dongDongMsgChannelDTO.setFromApp(DongDongAppEnum.fromTenant(this.getTenantType()).getDoctorApp());
            //固定值
            String chatBotPin = this.getChatBotPin();
            if (StringUtil.isBlank(chatBotPin)) {
                chatBotPin = "JDHchatbot";
            }
            dongDongMsgChannelDTO.setFromPin(chatBotPin);
            dongDongMsgChannelDTO.setToApp(DongDongAppEnum.fromTenant(this.getTenantType()).getPatientApp());
            //系统消息
            String render = msg.getString("render");
            dongDongMsgChannelDTO.setRender("user");
            if (StringUtil.isNotBlank(render)) {
                dongDongMsgChannelDTO.setRender(render);
            }
            //content
            dongDongMsgChannelDTO.setContent(msg.getString("text"));
            //chatInfo
            ScreenItemInfo info1 = JsonUtil.parseObject(JsonUtil.toJSONString(this), ScreenItemInfo.class);
            info1.setScreenDetailsExt(null);
            info1.setExtInfo(null);
            info1.setRecordExtInfo(null);
            info1.setSseConfig(null);
            JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(info1));
            if (Objects.nonNull(diagId)){
                jsonObject.put("diagId", diagId+"");
                msg.put("diagIdAsScreenRecordId", false);
            }else {
                jsonObject.put("diagId",this.getScreenRecordId() + "");
                msg.put("diagIdAsScreenRecordId", true);
            }
            jsonObject.put("customJsonData", msg);
            jsonObject.put("userPin", this.getPin());
            jsonObject.put("content", msg.getString("text"));
            Map<String, Object> objectMap = this.getScreenDetailsExt().get("createGroupParam");
            SessionTenantParam param = JsonUtil.parseObject(JsonUtil.toJSONString(objectMap), SessionTenantParam.class);
            jsonObject.put("addressBook", param.getAddressBookType());
            Map map = new HashMap();
            map.put("22", "1");
            jsonObject.put("msgLabelExt", map);
            if (msg.containsKey("hide")) {
                jsonObject.put("hide", msg.getBoolean("hide"));
            }
            dongDongMsgChannelDTO.setChatinfo(JsonUtil.toJSONString(jsonObject));
        }
        return dongDongMsgChannelDTO;
    }


    public DongDongMsgChannelDTO buildUserTextMessage(JSONObject msg) {
        DongDongMsgChannelDTO dongDongMsgChannelDTO = null;
        if (MapUtils.isNotEmpty(msg) && msg.containsKey("screenChatSort") && msg.containsKey("msgType")) {
            dongDongMsgChannelDTO = new DongDongMsgChannelDTO();
            dongDongMsgChannelDTO.setMsgId(this.getScreenRecordId() + "_" + this.getPin() + "_" + System.currentTimeMillis());
            dongDongMsgChannelDTO.setDiagId(this.getScreenRecordId() + "");
            dongDongMsgChannelDTO.setSid(this.getSid());
            dongDongMsgChannelDTO.setType(msg.getString("msgType"));
            dongDongMsgChannelDTO.setNativeId(msg.getString("nativeId"));
            dongDongMsgChannelDTO.setUrl(msg.getString("url"));
            dongDongMsgChannelDTO.setWidth(msg.getString("width"));
            dongDongMsgChannelDTO.setHeight(msg.getString("height"));
            dongDongMsgChannelDTO.setDuration(msg.getString("duration"));
            dongDongMsgChannelDTO.setActionCode(msg.getString("actionCode"));
            dongDongMsgChannelDTO.setFromApp(DongDongAppEnum.fromTenant(this.getTenantType()).getPatientApp());
            dongDongMsgChannelDTO.setFromPin(this.getPin());
            dongDongMsgChannelDTO.setToApp(DongDongAppEnum.fromTenant(this.getTenantType()).getDoctorApp());
            //content
            dongDongMsgChannelDTO.setContent(msg.getString("text"));
            //chatInfo
            JSONObject jsonObject = new JSONObject();
            //放上一条的mid
            JSONObject jsonObject1 = new JSONObject();
            final Long mid = msg.getLong("mid");
            if (Objects.nonNull(mid)) {
                jsonObject1.put("mid", mid);
            } else {
                jsonObject1.put("screenChatSort", msg.getInteger("screenChatSort"));
            }
            jsonObject.put("customJsonData", jsonObject1);
            jsonObject.put("diagId", this.getScreenRecordId());
            jsonObject.put("sid", this.getSid());
            Map<String, Object> objectMap = this.getScreenDetailsExt().get("createGroupParam");
            SessionTenantParam param = JsonUtil.parseObject(JsonUtil.toJSONString(objectMap), SessionTenantParam.class);
            jsonObject.put("addressBook", param.getAddressBookType());
            dongDongMsgChannelDTO.setChatinfo(JsonUtil.toJSONString(jsonObject));
        }
        return dongDongMsgChannelDTO;
    }

    /**
     * 获取会话mid
     * 检测记录id+流式消息id
     *
     * @param screenRecordId
     * @param streamChatId
     * @return
     */
    public static String getStreamChatMidkey(Long screenRecordId, String streamChatId) {
        return "screenTool_streamChat_" + screenRecordId + "_" + streamChatId;
    }

    public String getChatBotPin() {
        return chatBotPin;
    }

    public void setChatBotPin(String chatBotPin) {
        this.chatBotPin = chatBotPin;
    }

    /**
     * session级别缓存标记，当前存储的是用户是否触发过消息推送标记，流式会话需要，并且只能启动一次
     * 缓存的对象：ScreenItemSessionCacheDto
     *
     * @param pin
     * @param sessionId
     * @return
     */
    public static String getScreenItemSessionCacheKey(String pin, String sessionId) {
        String key = "screenItem_session_" + pin + "_" + sessionId;
        return key.toLowerCase();
    }

    /**
     * 最后一条消息id，缓存后返回给前端，发送新消息时传入
     * 因为后端发送咚咚消息后立刻查询消息无法获取消息id
     *
     * @param pin
     * @param screenRecordId
     * @return
     */
    public static String getRecordLastMidKey(String pin, String screenRecordId) {
        String key = "screen_LastMid_" + pin + "_" + screenRecordId;
        return key.toLowerCase();
    }

    /**
     * record服务周期内，是否有用户发送过消息标记
     *
     * @param pin
     * @param screenRecordId
     * @return
     */
    public static String getRecordUserMsgFlagKey(String pin, String screenRecordId) {
        String key = "screen_record_usermsg_" + pin + "_" + screenRecordId;
        return key.toLowerCase();
    }

    /**
     * record的启动标记
     *
     * @param pin
     * @param screenRecordId
     * @return
     */
    public static String getRecordStartFlagCacheKey(String pin, String screenRecordId) {
        String key = "screenItem_record_start_" + pin + "_" + screenRecordId;
        return key.toLowerCase();
    }

    /**
     * 获取服务时长配置
     * 如果服务时长未配置，则返回会话时长配置
     * 如果会话时长未配置，则返回MaterialCacheDelaySecond；
     * 如果都为空，默认7天
     *
     * @return
     */
    public Long getRecordStrategyDurationSecond() {
        Integer strategyDuration = 0;
        if (MapUtils.isNotEmpty(this.getScreenDetailsExt())) {
            for (String extKey : this.getScreenDetailsExt().keySet()) {
                if (extKey.indexOf("getScreen_strategy") == 0) {
                    if (this.getScreenDetailsExt().get(extKey).containsKey("interval")) {
                        strategyDuration = (Integer) this.getScreenDetailsExt().get(extKey).get("interval");
                        strategyDuration = strategyDuration * 60;
                    }
                    if (this.getScreenDetailsExt().get(extKey).containsKey("duration")) {
                        int duration = ((Integer) this.getScreenDetailsExt().get(extKey).get("duration")) * 60;
                        if (duration > strategyDuration) {
                            strategyDuration = duration;
                        }
                    }
                }
            }
            if (strategyDuration == 0 && this.getScreenDetailsExt().containsKey("getSid_strategy")) {
                if (this.getScreenDetailsExt().get("getSid_strategy").containsKey("duration")) {
                    strategyDuration = (Integer) this.getScreenDetailsExt().get("getSid_strategy").get("duration");
                    strategyDuration = strategyDuration * 60;
                }
            }
        }
        if (strategyDuration == 0) {
            strategyDuration = 7 * 24 * 60 * 60;
        }
        if (Objects.nonNull(this.getMaterialCacheDelaySecond())) {
            strategyDuration += this.getMaterialCacheDelaySecond().intValue();
        }
        return strategyDuration.longValue();
    }

    public Long getSessionStrategyDurationSecond() {
        Long strategyDuration = null;
        if (MapUtils.isNotEmpty(this.getScreenDetailsExt())) {
            for (String extKey : this.getScreenDetailsExt().keySet()) {
                if (extKey.indexOf("getSid_strategy") == 0) {
                    if (this.getScreenDetailsExt().get(extKey).containsKey("duration")) {
                        strategyDuration = ((Integer) this.getScreenDetailsExt().get(extKey).get("duration")).longValue();
                        strategyDuration = strategyDuration * 60;
                        break;
                    }
                }
            }
        }
        if (strategyDuration == null) {
            strategyDuration = 7 * 24 * 60 * 60L;
        }
        if (Objects.nonNull(this.getMaterialCacheDelaySecond())) {
            strategyDuration += this.getMaterialCacheDelaySecond();
        }
        return strategyDuration;
    }

    public static JSONObject buildRealTimeJSONObject(JSONObject jsonObject, String streamChatId) {
        if (jsonObject.isEmpty()) {
            return null;
        }

        JSONObject result = new JSONObject();
        result.put("streamChatId", streamChatId);
        result.put("content", jsonObject.getString("content"));
        result.put("incrementContent", jsonObject.getString("incrementContent"));
        result.put("sysTime", System.currentTimeMillis());
        result.put("seqNumber", jsonObject.getLong("seqNumber"));
        if (jsonObject.containsKey("isfinish")) {
            result.put("isfinish", jsonObject.getBooleanValue("isfinish"));
        } else {
            result.put("isfinish", false);
        }
        if (jsonObject.containsKey("type")) {
            result.put("type", jsonObject.getString("type"));
        } else {
            result.put("type", "text");
        }
        if (jsonObject.containsKey("attachment")) {
            result.put("attachment", jsonObject.get("attachment"));
        }
        if (jsonObject.containsKey("isError")) {
            result.put("isError", jsonObject.getBoolean("isError"));
        }

        return result;
    }

}
