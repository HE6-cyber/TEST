package com.jd.newnethp.diag.front.center.service.screenTool.strategy.serviceimpl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotScreenRecordInfoService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.RobotCreateServiceStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.sessionimpl.DongJDHCreateSessionStrategy;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.util.CreateServiceUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordPageParam;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.SessionTenantItem;
import com.jd.newnethp.in.diag.export.im.dto.SessionTenantParam;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.detail.DoctorServiceBasicClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.net.URLDecoder;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 多角色创建服务策略, 综合机器人、药师、营养师在用
 * @date 2024/5/22 10:51
 */
@Slf4j
@Component("doctorAndUserCreateServiceStrategy")
public class DoctorAndUserCreateServiceStrategy implements RobotCreateServiceStrategy {

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;


    @Autowired
    private RobotScreenRecordInfoService robotScreenRecordInfoService;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Autowired
    private VegaService vegaService;

    @Autowired
    private ImQueryExportRpc imQueryExportRpc;

    @Autowired
    private FassExecuteService fassExecuteService;

    private static String CREATE_JDH_CHAT_FASS = "createJDHChatFass";

    private static final List<String> DOCTOR_SERVICE = Lists.newArrayList("1-0","2-0","3-0","4-19");

    @Override
    public void createService(ScreenItemInfo screenItemInfo) {
        createServiceStrategy3(screenItemInfo);
    }


    private void createServiceStrategy3(ScreenItemInfo screenItemInfo) {
        int duration = 0;
        // duration=持续时长，计算记录结束时间，interval=间隔，用于指定时段内存在未结束的记录时是否新建记录
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();
        Map<String, Object> objectMap = screenDetailsExt.get("getScreen_strategy10");
        Object durationObj = objectMap.get("duration");
        if (Objects.nonNull(durationObj)) {
            duration = (int) durationObj;
        }

        Long doctorId = null;
        String doctorIdString = CreateServiceUtil.getValueFromUrl(screenItemInfo.getUrl(), "doctorId");
        String querySentence = CreateServiceUtil.getValueFromUrl(screenItemInfo.getUrl(), "querySentence");
        if(StringUtil.isNotBlank(querySentence)){
            querySentence = URLDecoder.decode(querySentence) ;
        }

        if(StringUtil.isBlank(doctorIdString)){
            String skuIdString = CreateServiceUtil.getValueFromUrl(screenItemInfo.getUrl(), "skuId");
            if(StringUtil.isNotBlank(skuIdString)){
                DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
                clientParam.setTenantId("JD8888");
                clientParam.setSkuId(Long.parseLong(skuIdString));
                DoctorServiceInfoClientDTO dto = doctorSearchRpc.queryDoctorServiceBySkuId(clientParam);
                if(dto==null){
                    throw BusinessException.asBusinessException(AppBusinessErrorCode.DIAG_SKU_ID_NULL);
                }else{
                    doctorId = dto.getDoctorId();
                }
            }else{
                throw BusinessException.asBusinessException(AppBusinessErrorCode.DIAG_SKU_ID_NULL);
            }
        }else{
            doctorId = Long.parseLong(doctorIdString);
        }

        if(doctorId == null ){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DIAG_SKU_ID_NULL);
        }

        ScreenRecordPageParam param = new ScreenRecordPageParam();
        param.setUserPin(screenItemInfo.getPin());
        param.setPid(screenItemInfo.getPid());
        param.setScreenItemIds(Lists.newArrayList(screenItemInfo.getScreenItemId()));
        param.setGroupId(doctorId.toString());
        param.setIndex(1);
        param.setPageSize(1);

        Pagination<ScreenRecordDTO> pagination = screenToolExportRpc.pageListScreenRecord(param);
        if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
            int finalDuration = duration;
            Object intervalObj = objectMap.get("interval");
            if (Objects.nonNull(intervalObj)) {
                finalDuration = (int) intervalObj;
            }
            //兼容旧流程
            int finalDuration1 = finalDuration;
            ScreenRecordDTO dto = pagination.getData().stream().filter(v -> v.getScreenStatus().equals(1) &&
                    DateUtil.compareDate(DateUtil.addMinutes(v.getStartTime(), finalDuration1), new Date()) > 0).findFirst().orElse(null);
            if (dto != null) {
                JSONObject jsonObject = JsonUtil.parseObject(dto.getExtInfo());
                //标识用户清空了历史会话，需要新创建sid，不使用就检测id
                boolean isCreateNewSid = jsonObject.containsKey("noShowInPersonalCenter") && jsonObject.getBoolean("noShowInPersonalCenter");
                if (!isCreateNewSid) {
                    String currentBizCode = CreateServiceUtil.getValueFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
                    ChatbotUrlBizEnum bizEnum = ChatbotUrlBizEnum.fromCode(currentBizCode);
                    if(Objects.isNull(bizEnum) || !bizEnum.getContinueRecord()) {
                        String forwardRecordUrl = ScreenRecordUtil.getStringValueFromExtInfo(dto.getExtInfo(), "url");
                        currentBizCode = CreateServiceUtil.getValueFromUrl(forwardRecordUrl, ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
                        bizEnum = ChatbotUrlBizEnum.fromCode(currentBizCode);
                    }
                    //上一个检测id强制创建检测id，则转换到无biz的泛场，需要建新的检测id
                    if (bizEnum == null || bizEnum.getContinueRecord() || !bizEnum.getCreateRecord()) {
                        //最近一条record记录是进行中并且未过期并且上一条检测记录非强制创建新record，则直接返回当前record
                        screenItemInfo.setScreenRecordId(dto.getScreenRecordId());
                        screenItemInfo.setSid(dto.getSid());
                        screenItemInfo.setPid(dto.getPid());
                        screenItemInfo.setStartTime(dto.getStartTime());
                        screenItemInfo.setRecordExtInfo(dto.getExtInfo());

                        //使用进行中的检测记录
                        log.info("DoctorAndUserCreateServiceStrategy.createServiceStrategy10 使用进行中的检测记录，screenRecordId={}", dto.getScreenRecordId());
                        screenItemInfo.getExtInfo().put("isNewChat", false);
                        return;
                    }
                }

            }
        }
        //带入上一个检测id的pid
        if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
            screenItemInfo.setPid(pagination.getData().get(0).getPid());
        }
        // 不存在未结束记录时或者上一条检测记录强制创建新record，立即新建记录
        //创建服务逻辑
        ScreenRecordParam createParam = new ScreenRecordParam();
        createParam.setScreenItemId(screenItemInfo.getScreenItemId());
        createParam.setUserPin(screenItemInfo.getPin());
        createParam.setPid(screenItemInfo.getPid());
        // 将医生id放入groupId中
        createParam.setGroupId(doctorId.toString());

        //医生分身虚拟角色
        SessionTenantItem item = new SessionTenantItem();
        item.setPin(doctorId.toString());
        item.setDoctorId(doctorId);
        item.setType(0);
        item.setRole("0");
        item.setNickName("医生数字分身");

        if (doctorId != null) {
            DoctorBatchClientParam doctorBatchClientParam = new DoctorBatchClientParam();
            doctorBatchClientParam.setDoctorIdSet(new HashSet<>(Collections.singletonList(doctorId)));
            doctorBatchClientParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
            doctorBatchClientParam.setQueryType("11");
            List<NethpDoctorCombinedDTO> nethpDoctorCombinedDTOs = doctorSearchRpc.queryDoctorListFromCache(doctorBatchClientParam);
            if(CollectionUtil.isNotEmpty(nethpDoctorCombinedDTOs)){
                NethpDoctorCombinedDTO doctorInfo = nethpDoctorCombinedDTOs.get(0);
                if(doctorInfo!=null){
                    List<DoctorServiceBasicClientDTO> doctorServiceInfoClientDTO = doctorInfo.getDoctorSkuDTOList();
                    Set<String> distinctServiceTypeName = new HashSet<>();
                    if(CollectionUtil.isNotEmpty(doctorServiceInfoClientDTO)){
                        List<DoctorServiceBasicClientDTO> onDoctorService = doctorServiceInfoClientDTO.stream()
                                .filter(o -> Objects.equals(o.getOnSellStatus(), 8))
                                .filter(o-> DOCTOR_SERVICE.contains(o.getServiceType()+"-"+o.getBusinessType()))
                                .collect(Collectors.toList());
                        // 将onDoctorSer中的serviceTypeName去重，将去重后的结果按照、隔开拼接成字符串
                        distinctServiceTypeName = onDoctorService.stream().map(DoctorServiceBasicClientDTO::getServiceTypeName).filter(StringUtil::isNotBlank).collect(Collectors.toSet());
                    }

                    String professionTypeName = null;
                    professionTypeName = doctorInfo.getProfessionTypeName();
                    Map map =  screenItemInfo.getExtInfo();
                    if(map==null){
                        map = new HashMap();
                    }
                    map.put("doctorId",doctorInfo.getDocId());
                    map.put("name",doctorInfo.getDocName());
                    map.put("occupation",professionTypeName);
                    map.put("department",doctorInfo.getSecondDepartName());
                    map.put("adopt",doctorInfo.getDocGoodAt());
                    map.put("service", JsonUtil.toJSONString(distinctServiceTypeName));
                    map.put("introduction",doctorInfo.getDocIntro());
                    map.put("querySentence",querySentence);
                    item.setAvatar(doctorInfo.getDocHeadPic());
                    //        item.setAvatar("https://m.360buyimg.com/babel/jfs/t1/173928/3/32983/8641/640ad3e6F15270c84/8c772031ba2e5928.png");
                }
            }
        }

        //创建算法会话
        //创建咚咚群聊会话
        JSONObject sidMap = createSid2(screenItemInfo,item);

        createParam.setSid(sidMap.getString("sid"));
        createParam.setScreenDesc(screenItemInfo.getScreenDesc());
        createParam.setScreenDepartmentId(screenItemInfo.getScreenDepartmentId());
        createParam.setStartTime(new Date());
        List<JSONObject> chatList = CreateServiceUtil.getChatList(screenItemInfo);
        createParam.setScreenStatus(1);
        if (CollectionUtil.isEmpty(chatList)) {
            createParam.setScreenStatus(2);
        }
        JSONObject jsonObject = new JSONObject();
        log.info("DoctorAndUserCreateServiceStrategy.createServiceStrategy10.isSummary:{}", screenItemInfo.isSummary());
        if (screenItemInfo.isSummary()) {
            jsonObject.put("summary", "新咨询");
        }
        jsonObject.put("parentId", screenItemInfo.getParentId());
        jsonObject.put("tenantType", screenItemInfo.getTenantType());
        jsonObject.put("chatbotPin", screenItemInfo.getChatBotPin());
        jsonObject.put("url", screenItemInfo.getUrl());
        if (screenItemInfo.getUrl().contains("page_sourceid")) {
            jsonObject.put("page_sourceid", CreateServiceUtil.getValueFromUrl(screenItemInfo.getUrl(), "page_sourceid"));
        }
        jsonObject.putAll(sidMap);
        createParam.setExtInfo(JsonUtil.toJSONString(jsonObject));
        log.info("DoctorAndUserCreateServiceStrategy.createServiceStrategy10 duration={}", duration);
        if (duration > 0) {
            createParam.setExpireTime(DateUtil.addMinutes(new Date(), duration));
        }
        //创建新检测记录
        ScreenRecordDTO dto = screenToolExportRpc.saveScreenRecord(createParam);
        if (dto == null || dto.getScreenRecordId() == null) {
            log.error("DoctorAndUserCreateServiceStrategy.createServiceStrategy10 is error,dto1={}", JsonUtil.toJSONString(dto));
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
        log.info("DoctorAndUserCreateServiceStrategy.createServiceStrategy10 创建新检测记录，screenRecordId={}", dto.getScreenRecordId());
        screenItemInfo.getExtInfo().put("isNewRecord", true);
        screenItemInfo.setScreenRecordId(dto.getScreenRecordId());
        screenItemInfo.setSid(dto.getSid());
        screenItemInfo.setStartTime(dto.getStartTime());
        screenItemInfo.setRecordExtInfo(dto.getExtInfo());
        robotScreenRecordInfoService.addScreenRecordCountToCache(screenItemInfo.getScreenItemId());
        log.info("DoctorAndUserCreateServiceStrategy.createServiceStrategy10.screenItemInfo:{}", JsonUtil.toJSONString(screenItemInfo));

        // 后置处理器
        // 插入后置脚本
        try {
            Map<String, Map<String, Object>> screenDetailsExt1 = screenItemInfo.getScreenDetailsExt();
            Map<String, Object> map = screenDetailsExt1.get("createScreenRecordServiceCallBackVega");
            if (CollectionUtils.isEmpty(map)) {
                return;
            }
            ScreenRecordDTO forwardRecord = null;
            if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
                forwardRecord = pagination.getData().get(0);
            }
            String executeVega = map.keySet().iterator().next();
            Map<String, Object> fassParam = new HashMap<>();
            fassParam.put("forwardScreenRecordDTO", forwardRecord);
            fassParam.put("userPin", screenItemInfo.getPin());
            fassParam.put("screenItemId", screenItemInfo.getScreenItemId());
            fassParam.put("screenItemInfo", screenItemInfo);
            fassParam.put("doctorId", doctorId);
            Object object = vegaService.executeScript(executeVega, fassParam);
            log.info("DoctorAndUserCreateServiceStrategy.createServiceStrategy10 创建新检测记录 executeVega={},result={}", executeVega, JsonUtil.toJSONString(object));
        } catch (Throwable ex) {
            log.error("DoctorAndUserCreateServiceStrategy.createServiceStrategy10 创建新检测记录 后置处理 ex", ex);
        }
    }

    private JSONObject createSid2(ScreenItemInfo screenItemInfo,SessionTenantItem doctorItem) {
        JSONObject map = new JSONObject();
        String sid = null;
        Date sidCreateTime = null;
        String chatCode = null;
        String chatBotPin = null;
        Map<String, Map<String, Object>> screenDetailsExt = screenItemInfo.getScreenDetailsExt();
        //多次检测合并会话
        if (screenDetailsExt.containsKey("getSid_strategy")) {
            Map<String, Object> objectMap = screenDetailsExt.get("getSid_strategy");
            ScreenRecordPageParam param = new ScreenRecordPageParam();
            param.setUserPin(screenItemInfo.getPin());
            param.setPid(screenItemInfo.getPid());
            param.setScreenItemIds(Lists.newArrayList(screenItemInfo.getScreenItemId()));
            //医生数字人特殊逻辑：需要根据医生、患者双人信息创建群聊，不能用医生pin！！！会把医生拉入群聊
            param.setGroupId(doctorItem.getDoctorId().toString());
            param.setIndex(1);
            param.setPageSize(1);

            Pagination<ScreenRecordDTO> pagination = screenToolExportRpc.pageListScreenRecord(param);
            if (pagination != null && CollectionUtil.isNotEmpty(pagination.getData())) {
                Object duration = objectMap.get("duration");
                int duration1 = (int) duration;
                ScreenRecordDTO dto = pagination.getData().stream().findFirst().orElse(new ScreenRecordDTO());
                String extInfo = dto.getExtInfo();
                JSONObject jsonObject = JsonUtil.parseObject(extInfo);
                if (StringUtil.isNotBlank(extInfo)) {
                    sidCreateTime = jsonObject.getDate("sidCreateTime");
                    chatCode = jsonObject.getString("chatCode");
                    chatBotPin = jsonObject.getString("chatbotPin");

                }

                sidCreateTime = sidCreateTime != null ? sidCreateTime : dto.getStartTime();
                if (DateUtil.compareDate(DateUtil.addMinutes(sidCreateTime, duration1), new Date()) > 0) {
                    sid = dto.getSid();
                }
                //置空
                if(jsonObject.containsKey("noShowInPersonalCenter") &&  jsonObject.getBoolean("noShowInPersonalCenter")) {
                    log.info("DongJDHCreateSessionStrategy -> createSid2 | noShowInPersonalCenter,用户清空个人中心历史会话,新建sid");
                    sid = "";
                }
            }
        }

        if (StringUtil.isNotBlank(sid)) {
            map.put("sid", sid);
            map.put("sidCreateTime", sidCreateTime);
//            map.put("chatCode", chatCode);
            Map chatCodeMap = createAiChatCode(screenItemInfo, sid, false);
            log.info("DongJDHCreateSessionStrategy -> createSid2 | chatCodeMap:{}", JSON.toJSONString(chatCodeMap));
            if (MapUtils.isNotEmpty(chatCodeMap) && chatCodeMap.containsKey("chatCode")) {
                map.put("chatCode", chatCodeMap.get("chatCode"));
                map.putAll(chatCodeMap);
            } else {
                throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
            }
            screenItemInfo.setChatBotPin(chatBotPin);
            screenItemInfo.getExtInfo().put("isNewChat", false);
            return map;
        } else {
            //创建咚咚会话
            if (screenDetailsExt.containsKey("createGroupParam") && screenDetailsExt.containsKey("createGroupChatBotListParam")) {

                final Object o = screenDetailsExt.get("createGroupChatBotListParam").get("robotRoleList");

                final List<SessionTenantItem> chatBotListParam = JSON.parseArray(JSON.toJSONString(o), SessionTenantItem.class);
//            List<SessionTenantItem> chatBotListParam = (List<SessionTenantItem>) screenDetailsExt.get("createGroupChatBotListParam").get("robotRoleList");
                log.info("ScreenToolServiceImpl -> createSid2 | chatBotListParam:{}", JSON.toJSONString(chatBotListParam));
                if (CollectionUtil.isEmpty(chatBotListParam)) {
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
                }

                for (SessionTenantItem item : chatBotListParam) {
                    if (Objects.equals(item.getType(), 2)) {
                        item.setPin(screenItemInfo.getPin());
                    }
                }

                List<SessionTenantItem> items = new ArrayList<>(chatBotListParam);
                items.add(doctorItem);
                //创建新会话
                Map<String, Object> objectMap = screenDetailsExt.get("createGroupParam");
                SessionTenantParam param = JsonUtil.parseObject(JsonUtil.toJSONString(objectMap), SessionTenantParam.class);
                param.setOperatePin(screenItemInfo.getPin());
                param.setTenantType(screenItemInfo.getTenantType());
                param.setSessionTenantItemList(items);
                param.setBusinessId(screenItemInfo.getScreenItemId() + "_" + screenItemInfo.getPin() + "_" + System.currentTimeMillis());
                param.setSessionName(screenItemInfo.getScreenItemName());
                sid = imQueryExportRpc.createGroup(param);
                sidCreateTime = new Date();
                map.put("sid", sid);
                map.put("sidCreateTime", sidCreateTime);
                screenItemInfo.getExtInfo().put("isNewChat", true);
            } else {
                throw BusinessException.asBusinessException(AppBusinessErrorCode.HAVE_NO_DATA);
            }
        }

        if (StringUtil.isBlank(sid)) {
            log.error("ScreenToolServiceImpl.createSid2 is error,sid={}", sid);
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }

        //创建算法会话
        Map chatCodeMap = createAiChatCode(screenItemInfo, sid, false);
        if (MapUtils.isNotEmpty(chatCodeMap) && chatCodeMap.containsKey("chatCode")) {
            map.putAll(chatCodeMap);
        } else {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }

        return map;
    }

    private Map createAiChatCode(ScreenItemInfo screenItemInfo, String sid, boolean isNewTopic) {
        Map<String, Object> objectMap = screenItemInfo.getScreenDetailsExt().get(CREATE_JDH_CHAT_FASS);
        if (MapUtils.isNotEmpty(objectMap)) {
            Map<String, Object> faasParam = Maps.newHashMap();
            faasParam.put("param", screenItemInfo);
            faasParam.put("userPin", screenItemInfo.getPin());
            faasParam.put("sid", sid);
            faasParam.put("isNewTopic", isNewTopic);
            return fassExecuteService.executeFaasScriptList(faasParam, new ArrayList<>(objectMap.keySet()));
        }
        return null;
    }

}
