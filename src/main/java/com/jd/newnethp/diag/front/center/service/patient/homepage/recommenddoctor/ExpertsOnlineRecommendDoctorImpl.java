package com.jd.newnethp.diag.front.center.service.patient.homepage.recommenddoctor;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.google.common.collect.Maps;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.color.RecommendDoctorService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.IMRecommendDoctorListItem;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 专家在线推荐医生
 *
 * @author pengdeman
 */
@Slf4j
@Service("expertsOnlineRecommendDoctor")
public class ExpertsOnlineRecommendDoctorImpl implements FloorElementService {

    @Autowired
    private RecommendDoctorService recommendDoctorService;

    @Autowired
    private DuccUtil duccUtil;

    @Override
    @SentinelResource(value = "expertsOnlineRecommendDoctor", defaultFallback = "expertsOnlineRecommendDoctorFallback")
    @JProfiler(jKey = "newnethp-diag-front-center.ExpertsOnlineRecommendDoctorImpl.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        try {
            log.info("ExpertsOnlineRecommendDoctorImpl->getElement->param={}", JsonUtil.toJSONString(map));
            if (MapUtils.isEmpty(map) || Objects.isNull(map.get("sceneCode"))) {
                log.error("ExpertsOnlineRecommendDoctorImpl-->getElement sceneCode is null");
                Profiler.businessAlarm(UmpCustomKeyConstant.EXPERTS_ONLINE_RECOMMEND_DOCTOR_ERROR, "专家在线推荐医生参数异常，logId="+ MDC.get(SystemConstant.RX_LOGID));
                return null;
            }
            List<DoctorRecommendRankDTO> recommendRanks = recommendDoctorService.generalizationCallRecommend(RecommendConstants.DOCTOR_RECOMMEND_GENERIC_ID, map);
            if (CollectionUtil.isEmpty(recommendRanks)) {
                return null;
            }

            //增加测试医生的判断
            String testId = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,DuccConstant.DOCTOR_TEST_ID_LIST);
            if(StringUtil.isNotBlank(testId)){
                DoctorRecommendRankDTO dto = recommendRanks.get(0);
                recommendRanks.addAll(0,Arrays.stream(testId.split(FrontConstant.SYMBAL_COMMA)).map(item->{
                    DoctorRecommendRankDTO itemVo = new DoctorRecommendRankDTO();
                    BeanUtils.copyProperties(dto,itemVo);
                    itemVo.setDoctorId(item);
                    return itemVo; }
                ).collect(Collectors.toList()));
            }

            List<Long> doctorIds = recommendRanks.stream().filter(recommendRank -> Objects.nonNull(recommendRank.getDoctorId())).map(recommendRank -> Long.parseLong(recommendRank.getDoctorId())).collect(Collectors.toList());
            log.info("ExpertsOnlineRecommendDoctorImpl->getElement->doctorIds={}", JsonUtil.toJSONString(doctorIds));
            String traceId = recommendRanks.stream().map(DoctorRecommendRankDTO::getTraceId).filter(Objects::nonNull).collect(Collectors.toList()).get(0);

            String doctorListConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.IM_RECOMMEND_DOCTOR_LIST, "");
            List<DoctorListItemDTO> doctorListItems = recommendDoctorService.buildRecommendDoctorInfoList(doctorListConfig, doctorIds, map);
            if (CollectionUtil.isEmpty(doctorListItems)) {
                return null;
            }

            List<IMRecommendDoctorListItem> imRecommendDoctorListItems = new ArrayList<>();
            Map<Long,IMRecommendDoctorListItem> mapRecommendDoctor = Maps.newHashMapWithExpectedSize(doctorListItems.size());
            for (DoctorListItemDTO item : doctorListItems) {
                if (CollectionUtil.isEmpty(item.getServiceList())) {
                    continue;
                }
                IMRecommendDoctorListItem imRecommendDoctorListItem = new IMRecommendDoctorListItem();
                BeanUtil.copyProperties(item, imRecommendDoctorListItem);
                imRecommendDoctorListItem.setTraceId(traceId);
                mapRecommendDoctor.put(item.getDoctorId(),imRecommendDoctorListItem);
            }

            //白名单医生放前面
            if(StringUtil.isNotBlank(testId)){
                String[] doctorIdStrs = testId.split(FrontConstant.SYMBAL_COMMA);
                for (String doctorIdStr : doctorIdStrs){
                    Long doctorId = Long.valueOf(doctorIdStr);
                    if (mapRecommendDoctor.containsKey(doctorId)){
                        imRecommendDoctorListItems.add(mapRecommendDoctor.get(doctorId));
                        mapRecommendDoctor.remove(doctorId);
                    }
                }
            }

            for (Long doctorId : doctorIds){
                if(mapRecommendDoctor.containsKey(doctorId)){
                    imRecommendDoctorListItems.add(mapRecommendDoctor.get(doctorId));
                }
            }
            log.info("ExpertsOnlineRecommendDoctorImpl->getElement->imRecommendDoctorListItems={}", JsonUtil.toJSONString(imRecommendDoctorListItems));
            return imRecommendDoctorListItems;
        } catch (Exception e) {
            Profiler.businessAlarm(UmpCustomKeyConstant.EXPERTS_ONLINE_RECOMMEND_DOCTOR_ERROR, "专家在线推荐医生异常，logId="+ MDC.get(SystemConstant.RX_LOGID));
        }
        return null;
    }

    /**
     * 触发限流 返回成功无数据
     * @return
     */
    public Result expertsOnlineRecommendDoctorFallback() {
        JsfResult jsfResult = new JsfResult();
        jsfResult.setCode(AppBusinessErrorCode.SERVICE_LIMIT.getCode());
        jsfResult.setMsg("trigger limit");
        log.error("ExpertsOnlineRecommendDoctorImpl->expertsOnlineRecommendDoctorFallback trigger limit");
        Profiler.businessAlarm(TriggerLimitAlarmConstant.TRIGGER_LIMIT_ALARM_EXPERTS_ONLINE_RECOMMEND_DOCTOR,"专家在线推荐医生 触发限流");
        return jsfResult;
    }
}
