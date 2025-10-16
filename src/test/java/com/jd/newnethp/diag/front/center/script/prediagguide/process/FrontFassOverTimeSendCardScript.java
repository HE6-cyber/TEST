package com.jd.newnethp.diag.front.center.script.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.health.management.platform.man.export.enums.CategoryTenantIdEnum;
import com.jd.medicine.b2c.delayqueue.export.dto.DelayMessageDTO;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.ActivityAttendDetailDTO;
import com.jd.medicine.inventory.export.param.ActivityAttendDetailQueryParam;
import com.jd.newnethp.diag.common.exchange.rpc.GateExportRpc;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.CouponDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.enhancing.rpc.MsgChannelExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.message.center.export.constant.TenantTypeEnum;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongRetDTO;
import com.jd.newnethp.in.diag.export.im.dto.SessionMidParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

/**
 * 发送超时等待优惠券的卡片（后台工具勿调用）
 *
 * @Author liuxiaoye9
 * @Date 2025/01/06
 * @Description:
 * @Version 1.0
 */
public class FrontFassOverTimeSendCardScript extends SingletonScript {


    private static final String CHANNEL_TYPE = "template2";
    private static final String CHANNEL_RENDER = "user";
    private static final String CHANNEL_NATIVE_ID = "00010260";

    /**
     * 缓存
     */
    @Resource
    private JimRedisService jimRedisService;

    /**
     * 延迟接口调用服务类
     */
    @Resource
    private GateExportRpc gateExportRpc;

    /**
     * 消息触达
     */
    @Resource
    private MsgChannelExportRpc msgChannelExportRpc;

    /**
     * 活动rpc
     */
    @Resource
    private DeductionInfoRpc deductionInfoRpc;

    /**
     * 试金石
     */
    @Resource
    private GrayscaleService grayscaleService;

    /**
     * 问诊单信息
     */
    @Resource
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassOverTimeSendCardScript-->入参param={}", JsonUtil.toJSONString(binding));
        String userPin = (String) binding.getVariable("pin");
        if (Objects.isNull(userPin)) {
            return null;
        }
        String doctorPin = (String) binding.getVariable("doctorPin");
        if (Objects.isNull(doctorPin)) {
            return null;
        }
        Integer activityType = (Integer) binding.getVariable("activityType");
        if (Objects.isNull(activityType)) {
            return null;
        }
        Long diagId = (Long) binding.getVariable("diagId");
        if (Objects.isNull(diagId)) {
            return null;
        }

        JSONObject jsonObject = new JSONObject(binding.getVariables());
        // 返回结果
        Map<String, Object> result = new HashMap<>();
        // 查询刚发送的优惠券领取详情
        ActivityAttendDetailQueryParam activityAttendDetailQueryParam = new ActivityAttendDetailQueryParam();
        activityAttendDetailQueryParam.setActivityType(activityType);
        activityAttendDetailQueryParam.setUserPin(userPin);
        List<ActivityAttendDetailDTO> activityAttendDetails = deductionInfoRpc.getActivityAttendDetail(activityAttendDetailQueryParam);
        if (CollectionUtil.isEmpty(activityAttendDetails)) {
            return true;
        }
        // 查询问诊单信息，获取下单时间
        DiagInfoDTO diagInfoDTO = diagDetailInfoRpc.queryDiagInfoByDiagId(null, diagId);

        // 试金石
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName("oneHourTwo");
        pageABTestDTO.setPin(userPin);
        pageABTestDTO.setBoolDefaultValue(false);
        PageTouchstoneResult pageTouchstoneResultQianren = grayscaleService.pageTouchstone(pageABTestDTO);
        if(pageTouchstoneResultQianren != null) {
            String ab = pageTouchstoneResultQianren.getGrayscaleResultString();
            logger.info("FrontFassOverTimeSendCardScript->showReturnButton routeAB ab:{}", ab);
        }

        // 优惠券发送成功 构建咚咚卡片消息体
        DongDongMsgChannelDTO channelDTO = buildDongDongMsgChannelDTO(diagId,doctorPin,userPin, diagInfoDTO, activityAttendDetails, pageTouchstoneResultQianren);
        // 领取成功后发超时等待优惠券卡片
        DongDongRetDTO dongDongRetDTO = msgChannelExportRpc.sendDongDongMsgNewReturn(channelDTO);
        if (null == dongDongRetDTO || null == dongDongRetDTO.getMid()) {
            return true;
        }

        // 构建延迟消息体
        DelayMessageDTO delayMessageDTO = this.buildDelayMessage(userPin, diagInfoDTO, activityAttendDetails.get(0), dongDongRetDTO);
        // 根据优惠券过期时间发送延时队列，然后发送change事件，使优惠券卡片到期后置灰
        logger.info("FrontFassOverTimeSendCardScript -> delayMessageDTO={}", JsonUtil.toJSONString(delayMessageDTO));
        boolean pushFlag = gateExportRpc.push(delayMessageDTO);
        logger.info("FrontFassOverTimeSendCardScript -> push end, pushFlag={}", pushFlag);
        if (pushFlag) {
            Long doctorId  = diagInfoDTO.getReceptionDoctorId() == null ? diagInfoDTO.getDoctorId() : diagInfoDTO.getReceptionDoctorId();
            // 发送延时成功后，删除弹窗缓存
            jimRedisService.del(RedisConstant.PRE_DIAG_SHOW_POPUP_PREFIX + userPin + doctorId );
        }

        return result;
    }

    /**
     * 构建咚咚卡片消息体
     * @param diagInfoDTO
     * @param activityAttendDetails
     * @return
     */
    private DongDongMsgChannelDTO buildDongDongMsgChannelDTO(Long diagId,String doctorPin,String userPin, DiagInfoDTO diagInfoDTO, List<ActivityAttendDetailDTO> activityAttendDetails, PageTouchstoneResult pageTouchstoneResultQianren) {
        // 优惠券信息
        List<Map<String, Object>> couponInfos = Lists.newArrayListWithCapacity(activityAttendDetails.size());
        // 过滤出发送成功的优惠券
        activityAttendDetails.stream().filter(activityAttendDetail -> (Objects.nonNull(activityAttendDetail.getResultCode())
                        && ("999".equals(activityAttendDetail.getResultCode())||"200".equals(activityAttendDetail.getResultCode())) && CollectionUtil.isNotEmpty(activityAttendDetail.getResultData())))
                .forEach(activityAttendDetail -> couponInfos.addAll(activityAttendDetail.getResultData()));
        DongDongMsgChannelDTO channelDTO = new DongDongMsgChannelDTO();
        channelDTO.setMsgId(String.valueOf(diagId)+activityAttendDetails.get(0).getActivityAttendId());
        channelDTO.setDiagId(String.valueOf(diagId));
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
        String sid = StringUtil.isNotBlank(innerBusinessData.getSid()) ? innerBusinessData.getSid() : innerBusinessData.getGid();
        channelDTO.setSid(sid);
        channelDTO.setType(CHANNEL_TYPE);
        if (CategoryTenantIdEnum.PET_CATEGORY.getDesc().equals(diagInfoDTO.getTenantType())) {
            channelDTO.setFromApp("jd.joydoctor");
        } else {
            channelDTO.setFromApp("jd.doctor");
        }
        channelDTO.setToApp("jd.dyf");
        channelDTO.setFromPin(doctorPin);
        channelDTO.setToPin(userPin);
        channelDTO.setRender(CHANNEL_RENDER);
        channelDTO.setNativeId(CHANNEL_NATIVE_ID);
        channelDTO.setContent("为感谢您超时等待，赠送您优惠券");

        HashMap<String, Object> chatInfo = new HashMap<>();
        //先取接诊医生pin，没有再取doctorPin
        String dongdongDoctorPin = diagInfoDTO.getReceptionDoctorPin();
        if (StringUtil.isEmpty(dongdongDoctorPin)){
            dongdongDoctorPin = diagInfoDTO.getDoctorPin();
        }
        chatInfo.put("doctorPin", dongdongDoctorPin);
        //透传字符串
        JSONObject customJsonData = new JSONObject();
        customJsonData.put("icon", "/jfs/t1/279683/19/14580/5538/67edfccbFe0788070/af44f2e71f1773ed.png");
        JSONObject titleObject = new JSONObject();
        titleObject.put("text", "超时等待优惠券补贴");
        titleObject.put("highlight", "优惠券补贴");
        titleObject.put("btnText","可用服务");
        titleObject.put("queryTips","超时问诊优惠券适用于平台大部分医生，可抵【图文问诊】服务的付费金额，有效期7天（自领取起）");
        titleObject.put("queryIcon","/jfs/t1/276122/9/14896/1103/67ee4538F99770407/cd404075e98c7ba7.png");
        customJsonData.put("title", titleObject);
        // 优惠券的详细信息
        List<CouponDTO> couponDTOList = new ArrayList<>();
        for (Map<String, Object> map : couponInfos) {
            if((Long)map.get("endTime") > System.currentTimeMillis()){
                CouponDTO couponDTO = new CouponDTO();
                couponDTO.setDiscount((BigDecimal) map.get("discount"));
                couponDTO.setQuota((BigDecimal) map.get("quota"));
                couponDTO.setType((Integer) map.get("type"));
                couponDTO.setCouponStyle((Integer) map.get("style"));
                String couponIdStr = (String) map.get("couponId");
                Long batchId = (Long) map.get("batchId");
                Long couponId = Long.valueOf(couponIdStr);
                couponDTO.setName("为感谢您超时等待，赠送您优惠券");
                // 返回给前端的跳转链接，注意couponId传的value是batchId的 这个前端刘洋志说之前就是这么传的  不要传错*******
                couponDTO.setUrl("openApp.jdMobile://virtual?params={\"des\":\"productList\",\"sourceType\":\"PCUBE_CHANNEL\",\"tip\":\"XXX\",\"from\":\"couponBatch\",\"sourceValue\":\"0_productList_0\",\"couponId\":\"" + batchId + "\",\"category\":\"jump\",\"intel\":\"XXX\"}");
                couponDTO.setBeginTime((Long) map.get("beginTime"));
                couponDTO.setEndTime((Long) map.get("endTime"));
                couponDTO.setCouponId(couponId);
                couponDTO.setBatchId(batchId);
                couponDTOList.add(couponDTO);
            }
        }
        if(null!=pageTouchstoneResultQianren && null!=pageTouchstoneResultQianren.getBuriedStr()){
            // 增加棱镜埋点
            customJsonData.put("touchstone_expids",pageTouchstoneResultQianren.getBuriedStr());
        }
        customJsonData.put("couponList", couponDTOList);
        chatInfo.put("customJsonData", customJsonData);
        chatInfo.put("diagId", String.valueOf(diagId));
        if (StringUtil.isNotEmpty(diagInfoDTO.getTenantType())) {
            chatInfo.put("tenantType", diagInfoDTO.getTenantType());
        } else {
            chatInfo.put("tenantType", TenantTypeEnum.JD_JD.getCode());
        }
        channelDTO.setChatinfo(JsonUtil.toJSONString(chatInfo));
        logger.info("FrontFassOverTimeSendCardScript-->buildDongDongMsgChannelDTO，diagId={}，channelDTO={}", diagId,JSONObject.toJSONString(channelDTO));
        return channelDTO;
    }

    /**
     * 构建延迟队列消息体
     * @param userPin
     * @param diagInfoDTO
     * @param dongDongRetDTO
     * @return
     */
    private DelayMessageDTO buildDelayMessage(String userPin, DiagInfoDTO diagInfoDTO, ActivityAttendDetailDTO activityAttendDetailDTO,DongDongRetDTO dongDongRetDTO) {
        DelayMessageDTO delayMessageDTO = new DelayMessageDTO();
        delayMessageDTO.setAppName(FrontConstant.JDOS_APP_NAME);
        long fromDefaultSequence = activityAttendDetailDTO.getActivityAttendId();
        delayMessageDTO.setId(String.valueOf(fromDefaultSequence));
        delayMessageDTO.setTopic("overtimeWaitCouponExpireDelayTopic_yfb");
        // 消息延迟的时间,单位：秒。
        if (CollectionUtils.isEmpty(activityAttendDetailDTO.getResultData())) {
            return null;
        }
        Map<String, Object> couponMap = activityAttendDetailDTO.getResultData().get(0);
        if( couponMap.get("endTime") == null){
            return null;
        }
        long endTime =Long.parseLong(couponMap.get("endTime").toString());
        logger.info("FrontFassOverTimeSendCardScript-->buildDongDongMsgChannelDTO,endTime={}" , endTime);
        long currentMilliseconds = new Date().getTime();
        logger.info("FrontFassOverTimeSendCardScript-->buildDongDongMsgChannelDTO,currentMilliseconds={}" ,currentMilliseconds);
        int delay = (int) (endTime-currentMilliseconds)/1000;
        logger.info("FrontFassOverTimeSendCardScript-->buildDongDongMsgChannelDTO,delay={}" , delay);
        // todo 上线 记得注释掉
//        delay =600;
        delayMessageDTO.setDelay(delay);
        // 消息消费超时时间,单位：秒。
        delayMessageDTO.setTtr(10);
        SessionMidParam sessionMidParam = new SessionMidParam();
        InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
        String sid = StringUtil.isNotBlank(innerBusinessData.getSid()) ? innerBusinessData.getSid() : innerBusinessData.getGid();
        sessionMidParam.setSid(sid);
        sessionMidParam.setMid(String.valueOf(dongDongRetDTO.getMid()));
        if (CategoryTenantIdEnum.PET_CATEGORY.getDesc().equals(diagInfoDTO.getTenantType())) {
            sessionMidParam.setApp("jd.joydoctor");
        } else {
            sessionMidParam.setApp("jd.doctor");
        }
        sessionMidParam.setPin(userPin);
        sessionMidParam.setClientType("gw");
        sessionMidParam.setFapp("jd.dyf");
        sessionMidParam.setFpin(diagInfoDTO.getUserPin());
        sessionMidParam.setTimeStamp(System.currentTimeMillis());
        Map map = new HashMap();
        // 优惠券卡片状态 2为撤回
        map.put("couponStatus",2);
        sessionMidParam.setChangeJson(JSONObject.toJSONString(map));
        // 构建消息体 监听时候更改卡片
        String body = JsonUtil.toJSONString(sessionMidParam);
        delayMessageDTO.setBody(body);
        delayMessageDTO.setCreated(System.currentTimeMillis());
        return delayMessageDTO;
    }


}
