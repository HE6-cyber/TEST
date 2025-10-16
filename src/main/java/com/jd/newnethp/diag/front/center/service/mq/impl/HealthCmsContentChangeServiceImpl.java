package com.jd.newnethp.diag.front.center.service.mq.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.cmp.soa.ugc.dto.ContentAttributeDTO;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.param.ContentParam;
import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.VenderIdEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.mq.HealthCmsContentChangeService;
import com.jd.newnethp.diag.front.center.service.mq.async.AsyncSendMsg;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.content.ContentExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.trade.center.identify.export.dto.CriticalDiagInfo;
import com.jd.newnethp.trade.center.identify.export.param.QueryRecentDiagInfoParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 医生新动态提醒消息处理
 * @author chenweixu3
 * @date 2022/8/29 5:53 PM
 **/
@Service
public class HealthCmsContentChangeServiceImpl implements HealthCmsContentChangeService {

    private final static Logger logger = LogUtil.getLogger(HealthCmsContentChangeServiceImpl.class);
    private final static String NON_NULL = "nonNull";
    private final static String DUCC_KEY_DOCTORPIN_WHITE_LIST = "HEALTH_CMS_CONTENT_CHANGE_doctorPin_whiteList";

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Autowired
    private RedisLock redisLock;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private AsyncSendMsg asyncSendMsg;
    @Autowired
    private ContentExportServiceRpc contentExportServiceRpc;

    @Override
    @AngelEyeInvoker(description = "文章设置发送消息", paraDesc = "消息体")
    public Boolean sendMessage(String text) {
        logger.info("HealthCmsContentChangeServiceImpl#sendMessage -> sendMessage text={}", text);
        Boolean result = true;
        if (StringUtils.isNotBlank(text)) {
            // 根据文章的上下线状态&是否对外公开 进行过滤
            JSONObject jsonObject = JsonUtil.parseObject(text);
            try {
                Long tenantId = jsonObject.getLong("tenantId");
                Long contentId = jsonObject.getLong("contentId");
                ContentParam contentParam = new ContentParam();
                contentParam.setTenantId(tenantId);
                contentParam.setContentId(contentId);
                ContentDTO contentDTO = contentExportServiceRpc.queryContentById(contentParam);
                if (Objects.isNull(contentDTO)) {
                    logger.info("HealthCmsContentChangeServiceImpl#sendMessage -> 查询文章详情为空, contentId={}", contentId);
                    return true;
                }
                if (!Objects.equals(contentDTO.getContentStatus(), 1)) {
                    logger.info("HealthCmsContentChangeServiceImpl#sendMessage -> 文章非上线状态, contentId={}", contentId);
                    return true;
                }
                boolean isPublic = false;
                List<ContentAttributeDTO> contentAttributes = contentDTO.getContentAttributes();
                if (CollectionUtils.isNotEmpty(contentAttributes)) {
                    for (ContentAttributeDTO contentAttributeDTO : contentAttributes) {
                        if (Objects.equals(contentAttributeDTO.getCode(), "1") && Objects.equals(contentAttributeDTO.getType(), 6)) {
                            isPublic = true;
                            break;
                        }
                    }
                }
                if (!isPublic) {
                    logger.info("HealthCmsContentChangeServiceImpl#sendMessage -> 文章非对外展示, contentId={}", contentId);
                    return true;
                }
            } catch (Exception e) {
                logger.error("HealthCmsContentChangeServiceImpl#sendMessage -> queryContentById has error", e);
                return false;
            }
            // 获取文章作者并进行消息发送
            String authorPin = null;
            JSONArray jsonArray = jsonObject.getJSONArray("contentAuthors");
            if (Objects.nonNull(jsonArray)) {
                for (int i = 0, size = jsonArray.size(); i < size; i++) {
                    JSONObject objectInArray = jsonArray.getJSONObject(i);
                    if (Objects.equals(7, objectInArray.getInteger("authorType"))) {
                        authorPin = objectInArray.getString("authorPin");
                        break;
                    }
                }
            }
            if (StringUtils.isNotBlank(authorPin)) {
                jsonObject.put("authorPin", authorPin);

                if (StringUtils.isBlank(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DUCC_KEY_DOCTORPIN_WHITE_LIST)) ||
                        duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DUCC_KEY_DOCTORPIN_WHITE_LIST, authorPin)) {
                    String lockKey = RedisConstant.LOCK_CMSCONTENT_CHANGE + authorPin;
                    boolean lockResult = redisLock.tryLock(lockKey, authorPin, 1L, TimeUnit.MINUTES);
                    try {
                        if (lockResult) {
                            if (!paramCheck(jsonObject)) {
                                logger.info("HealthCmsContentChangeServiceImpl#sendMessage -> paramCheck is false, return true.");
                                return result;
                            }
                            if (!filter(jsonObject)) {
                                logger.info("HealthCmsContentChangeServiceImpl#sendMessage -> filter is false, return true.");
                                return result;
                            }
                            // 发送消息
                            sendCmsContentChangeMsg(jsonObject);
                        }
                    } catch (Exception e) {
                        logger.error("ConvenientFollowUpMsgServiceImpl#sendConvenientFollowUpMsg -> has error", e);
                        result = false;
                    } finally {
                        if (lockResult) {
                            redisLock.unLock(lockKey);
                        }
                    }
                }
            } else {
                logger.info("HealthCmsContentChangeServiceImpl#sendMessage -> sendMessage 非原创 text={}", text);
            }
        }
        return result;
    }

    /**
     * 参数校验
     * 结合ducc配置动态校验消息体
     */
    private boolean paramCheck(JSONObject textJson) {
        try {
            if (Objects.isNull(textJson)) {
                logger.info("HealthCmsContentChangeServiceImpl#paramCheck -> textJson is null");
            }
            String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.HEALTH_SMS_CONTENT_CHANGE_PARAM_CHECK, "");
            if (StringUtil.isBlank(stringConfig)) {
                logger.info("HealthCmsContentChangeServiceImpl#paramCheck -> stringConfig is null");
            }
            JSONObject configJson = JsonUtil.parseObject(stringConfig);
            if (Objects.isNull(configJson)) {
                logger.info("HealthCmsContentChangeServiceImpl#paramCheck -> configJson is null");
            }
            int configSize = configJson.size();
            AtomicInteger passNum = new AtomicInteger(0);
            configJson.forEach((k,v) -> {
                Object textV = textJson.get(k);
                if (v instanceof List) {
                    ((List<?>) v).forEach(item -> {
                        if (textV.toString().equals(item.toString())) {
                            passNum.getAndIncrement();
                        }
                    });
                } else if (NON_NULL.equals(v.toString())) {
                    if (StringUtil.isNotBlank(textV.toString())) {
                        passNum.getAndIncrement();
                    }
                } else {
                    if (textV.toString().equals(v.toString())) {
                        passNum.getAndIncrement();
                    }
                }
            });
            return configSize == passNum.get();
        } catch (Exception e) {
            logger.error("HealthCmsContentChangeServiceImpl#paramCheck -> has error", e);
        }
        return false;
    }

    /**
     * 条件过滤
     * 条件过滤1：当前时间是否在 22:00-7:00 之间，是，则不发送
     * 条件过滤2：该医生今日是否第一次发布动态
     */
    private boolean filter(JSONObject textJson) {
        // 1、判断时间
        Calendar now = Calendar.getInstance();
        int nowHour = now.get(Calendar.HOUR_OF_DAY);
        if (nowHour >= 22 || nowHour < 7) {
            logger.debug("HealthCmsContentChangeServiceImpl#filter -> time is illegal");
            return false;
        }
        // 2、判断该医生今日是否第一次发布动态
        String docPin = textJson.getString("authorPin");
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        userOperateMarkDTO.setOperateType(41L);
        userOperateMarkDTO.setSpare(0L);
        userOperateMarkDTO.setPin(docPin);
        Boolean send = userOperateMarkExportRpc.isRead(userOperateMarkDTO);
        if (Objects.equals(send, Boolean.TRUE)) {
            logger.debug("HealthCmsContentChangeServiceImpl#filter -> is read");
            return false;
        }
        return true;
    }

    /**
     * 消息发送
     * @return
     */
    private void sendCmsContentChangeMsg(JSONObject jsonObject) {
        logger.info("HealthCmsContentChangeServiceImpl.sendCmsContentChangeMsg -——>jsonObject={}", jsonObject.toJSONString());
        // 1、获取医生id
        Long doctorId = null;
        String doctorPin = jsonObject.getString("authorPin");
        DoctorDetailClientParam queryParam = new DoctorDetailClientParam();
        queryParam.setDoctorPin(doctorPin);
        queryParam.setTenantId(VenderIdEnum.JINGDONG.getTenantType());
        DoctorBaseInfoClientDTO doctorBaseData = doctorSearchRpc.queryDoctorBaseInfo(queryParam);
        JSONObject doctorJsonObject = new JSONObject();
        if (Objects.nonNull(doctorBaseData)) {
            doctorId = doctorBaseData.getDoctorId();
            doctorJsonObject.put("docName", doctorBaseData.getDocName());
            doctorJsonObject.put("professionName", doctorBaseData.getProfessionTypeName());
        } else {
            logger.info("HealthCmsContentChangeServiceImpl.sendCmsContentChangeMsg -——>未查询到医生信息，doctorPin={}", doctorPin);
            return;
        }
        // 2、查询12小时内医生的问诊列表
        QueryRecentDiagInfoParam queryRecentDiagInfoParam = new QueryRecentDiagInfoParam();
        queryRecentDiagInfoParam.setDoctorId(doctorId);
        List<CriticalDiagInfo> diagInfoList = diagInfoQueryExportRpc.queryRecentDiagInfoList(queryRecentDiagInfoParam);
        List<String> userPinList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(diagInfoList)) {
            userPinList = diagInfoList.stream().filter(diagInfo->
                    StringUtil.isNotBlank(diagInfo.getUserPin())).map(diagInfo->diagInfo.getUserPin()).collect(Collectors.toList());
        }
        // 3、异步发送消息
        asyncSendMsg.asyncSendMsg(doctorId, doctorPin, userPinList, jsonObject, doctorJsonObject, MDC.get(SystemConstant.RX_LOGID));
        // 4、发送成功后，打标
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        userOperateMarkDTO.setOperateType(41L);
        userOperateMarkDTO.setSpare(0L);
        userOperateMarkDTO.setPin(doctorPin);
        // 计算超时时间
        Date now = new Date();
        Date MaxDate = TimeUtil.getEndOfDay(now);
        Long timeout = (MaxDate.getTime() - now.getTime()) / 1000;
        userOperateMarkDTO.setTimeout(timeout);
        userOperateMarkExportRpc.markRead(userOperateMarkDTO);
    }

}