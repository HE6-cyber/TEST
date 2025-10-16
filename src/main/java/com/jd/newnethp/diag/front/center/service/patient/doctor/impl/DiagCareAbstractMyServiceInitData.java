package com.jd.newnethp.diag.front.center.service.patient.doctor.impl;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.inventory.export.dto.ActivityServiceDetailDTO;
import com.jd.medicine.inventory.export.param.ActivityAttendDetailQueryParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagCareServiceCardDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MyDoctorServiceListNewDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PatientCouponDataDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityUtil;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.doctor.bo.MyServiceParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Classname DiagCareAbstractMyServiceInitData
 * @Description 问诊关爱卡数据初始化
 * @Date 2023/1/11 6:34 下午
 * @Created by xuheng
 */
@Service("DiagCareAbstractMyServiceInitData")
public class DiagCareAbstractMyServiceInitData extends AbstractMyServiceInitData{

//    @Autowired
//    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
//    @Autowired
//    private CouponInfoService couponInfoService;
    @Autowired
    private DeductionInfoRpc deductionInfoRpc;
    /**
     * 优惠券接口
     */
    @Autowired
    CouponInfoService couponInfoService;
    @Autowired
    private ActivityService activityService;
    @Override
    protected int beenCount(MyServiceParam param) {
        ActivityAttendDetailQueryParam param1  = new ActivityAttendDetailQueryParam();
        param1.setUserPin(param.getUserPin());
        param1.setPageNo(1);
        param1.setPageSize(1);
        param1.setTenantType(param.getTenantType());
        Pagination<ActivityServiceDetailDTO> pagination = deductionInfoRpc.getReceivedCouponListByPage(param1);
        if (pagination != null){
            return pagination.getTotalCount();
        }
        return 0;
    }

    @Override
    protected void beenInitData(MyServiceParam param, MyDoctorServiceListNewDTO dto) {
        ActivityAttendDetailQueryParam param1  = new ActivityAttendDetailQueryParam();
        param1.setUserPin(param.getUserPin());
        param1.setPageNo(param.getPageNum());
        param1.setPageSize(param.getPageSize());
        param1.setTenantType(param.getTenantType());
        Pagination<ActivityServiceDetailDTO> pagination = deductionInfoRpc.getReceivedCouponListByPage(param1);;
        if (pagination == null || CollectionUtil.isEmpty(pagination.getData())){
            return;
        }
        List<ActivityServiceDetailDTO> collect = pagination.getData().stream().skip(param.getStartDeviation()).limit(param.getOldPageSize()).collect(Collectors.toList());
        //获取用户可用优惠券集合
        List<PatientCouponDataDTO> userAllUsableCoupons = null;
        if (CollectionUtil.isNotEmpty(collect)){
            userAllUsableCoupons = couponInfoService.getUserAllUsableCoupons(param.getUserPin());
        }

        List<DiagCareServiceCardDTO> result = buildDiagCareCardDetailDTOSResult(collect,userAllUsableCoupons);
            dto.setDiagCareCardDetailDTOS(result);
    }

    private List<DiagCareServiceCardDTO> buildDiagCareCardDetailDTOSResult(List<ActivityServiceDetailDTO> collect, List<PatientCouponDataDTO> userAllUsableCoupons) {
        if (CollectionUtil.isEmpty(collect)){
            return null;
        }
        List<DiagCareServiceCardDTO> list = new ArrayList<>(collect.size());
        for (ActivityServiceDetailDTO activityServiceDetailDTO : collect) {
            DiagCareServiceCardDTO dto = ActivityUtil.buildDiagCareCardDetailDTOSResult(activityServiceDetailDTO, userAllUsableCoupons, null);
            if (dto != null){
                list.add(dto);
            }
        }
        return list;
    }

    public static void main(String[] args) {
        Set<String> collect1 = Arrays.asList("a", "d").stream().collect(Collectors.toSet());
        Set<String> collect2 = Arrays.asList("c", "e").stream().collect(Collectors.toSet());
        System.out.println(collect1.retainAll(collect2));
        System.out.println(collect1.size());

    }

//    private List<DiagCareServiceCardDTO> buildDiagCareCardDetailDTOSResultold(MyServiceParam param, List<QueryDiagListDTO> diagCollect) {
//        if (CollectionUtil.isEmpty(diagCollect)){
//            return null;
//        }
//        //获取所有活动id
//        Map<Long ,Long> diagActivityMap = getDiagActivityMap(diagCollect);
//        if (MapUtils.isEmpty(diagActivityMap)){
//            //订单无活动信息=数据异常直接失败
//            return null;
//        }
//
//        List<Long> activeIdList = diagActivityMap.values().stream().distinct().collect(Collectors.toList());
//        ActivityAttendDetailQueryParam queryParam = new ActivityAttendDetailQueryParam();
//        queryParam.setUserPin(param.getUserPin());
//        queryParam.setActivityIdList(activeIdList);
//        // 获取活动信息
////        CompletableFuture<List<ActivityServiceDetailDTO>> listCompletableFuture1 = CompletableFuture.supplyAsync(() -> deductionInfoRpc.getReceivedCouponListByActivity(queryParam), myServiceThreadPoolTaskExecutor);
//
//        //用户可用优惠券
////        CompletableFuture<List<PatientCouponDataDTO>> listCompletableFuture = CompletableFuture.supplyAsync(() -> couponInfoService.getUserAllUsableCoupons(param.getUserPin()), myServiceThreadPoolTaskExecutor);
//        List<ActivityServiceDetailDTO> activityServiceDetailDTOS = null;
//        List<PatientCouponDataDTO> patientCouponDataDTOS = null;
//        try {
////            activityServiceDetailDTOS = listCompletableFuture1.get(300, TimeUnit.MILLISECONDS);
//        } catch (Throwable e) {
//            logger.error("DiagCareAbstractMyServiceInitData.couponGeneralListResult is error", e);
//        }
//        try {
////            patientCouponDataDTOS = listCompletableFuture.get(300, TimeUnit.MILLISECONDS);
//        } catch (Throwable e) {
//            logger.error("DiagCareAbstractMyServiceInitData.getUserAllUsableCoupons is error", e);
//        }
//
//
//        Map<Long, List<String>> activityCouponMap = getActivityCouponMap(activityServiceDetailDTOS);
//        Map<Long, ActivityServiceDetailDTO> activityMap = activityServiceDetailDTOS.stream().collect(Collectors.toMap(ActivityServiceDetailDTO::getActivityId, Function.identity()));
//
//        Map<String, PatientCouponDataDTO> couponMap = patientCouponDataDTOS.stream().collect(Collectors.toMap(PatientCouponDataDTO::getCouponId, Function.identity()));
//
//        //计算单个活动优惠券可用数量，活动过期=剩余0次。map<活动id,剩余次数>   3(活动优惠券）-（3（活动优惠券）-2（可用优惠券）） = 2（剩余2次）
//        Map<Long,Integer> countMap = getCountMap(activityCouponMap,couponMap);
//        //计算订单到期时间
//        Map<Long,Date> diagDateMap = getDiagDateMap(diagCollect,activityServiceDetailDTOS,couponMap);
//
//        List<DiagCareServiceCardDTO> list = new ArrayList<>(diagCollect.size());
//        for (QueryDiagListDTO queryDiagListDTO : diagCollect) {
//            DiagCareServiceCardDTO dto = new DiagCareServiceCardDTO();
//            dto.setTitleName("问诊优惠卡 享{}次立减￥{}");
//            //剩余次数 活动到期  剩余0次
//            Long activityId = diagActivityMap.get(queryDiagListDTO.getPlatformDiagId());
//            Integer residueDegree = countMap.get(activityId);
//            dto.setDiscountCounts(residueDegree);
//
//            //到期时间
//            Date date = diagDateMap.get(queryDiagListDTO.getPlatformDiagId());
//            if (date == null){
//                //无有效期  数据异常跳过
//                continue;
//            }
//            dto.setEndTimeString(DateUtil.formatDate(date, FrontConstant.DATE_TIME_FORMAT_STYLE2));
//
//
//
//
//        }
//        return list;
//    }

//    private Map<Long, Date> getDiagDateMap(List<QueryDiagListDTO> diagCollect, List<ActivityServiceDetailDTO> activityServiceDetailDTOS, Map<String, PatientCouponDataDTO> couponMap) {
//        Map<Long, Date> map = new HashMap<>();
//        Map<Long, Long> diagActivityMap = getDiagActivityMap(diagCollect);
//        Map<Long, List<String>> activityCouponMap = getActivityCouponMap(activityServiceDetailDTOS);
//        for (QueryDiagListDTO queryDiagListDTO : diagCollect) {
//            Long activityId = diagActivityMap.get(queryDiagListDTO.getPlatformDiagId());
//            List<String> stringList = activityCouponMap.get(activityId);
//            for (String s : stringList) {
//                PatientCouponDataDTO patientCouponDataDTO = couponMap.get(s);
//                if (patientCouponDataDTO != null){
//                    Date endTime = patientCouponDataDTO.getEndTime();
//                    map.put(queryDiagListDTO.getPlatformDiagId(),endTime);
//                    break;
//                }
//            }
//
//        }
//        return map;
//    }

//    private Map<Long, Long> getDiagActivityMap(List<QueryDiagListDTO> diagCollect) {
//        Map<Long, Long> map = new HashMap<>();
//        for (QueryDiagListDTO queryDiagListDTO : diagCollect) {
//            if (queryDiagListDTO != null && StringUtil.isNotEmpty(queryDiagListDTO.getBusinessData())) {
//                JSONObject jsonObject = JsonUtil.parseObject(queryDiagListDTO.getBusinessData());
//                if (jsonObject.containsKey(DiagOrderConstants.DIAGINFO_BUSINESSDATA_CARECARD_ACTIVITY_KEY)) {
//                    Long aLong = jsonObject.getLong(DiagOrderConstants.DIAGINFO_BUSINESSDATA_CARECARD_ACTIVITY_KEY);
//                    map.put(queryDiagListDTO.getPlatformDiagId(),aLong);
//                }
//            }
//        }
//        return map;
//    }

//    private Map<Long, List<String>> getActivityCouponMap(List<ActivityServiceDetailDTO> activityServiceDetailDTOS) {
//        Map<Long, List<String>> map = new HashMap<>();
//        for (ActivityServiceDetailDTO activityServiceDetailDTO : activityServiceDetailDTOS) {
//            List<String> couponIdList = activityServiceDetailDTO.getCouponInfoDTOList().stream().map(CouponInfoDTO::getCouponId).collect(Collectors.toList());
//            map.put(activityServiceDetailDTO.getActivityId(),couponIdList);
//        }
//        return map;
//    }

//    private Map<Long, Integer> getCountMap(Map<Long, List<String>> activityCouponMap, Map<String, PatientCouponDataDTO> couponMap) {
//        Set<String> strings = couponMap.keySet();
//        Map<Long, Integer> countMap = new HashMap<>();
//        for (Map.Entry<Long, List<String>> entry : activityCouponMap.entrySet()) {
//            int count = 0;
//            List<String> values = entry.getValue();
//            int size = values.size();
//            values.removeAll(strings);
//            int size1 = values.size();
//            count = size-size1;
//            countMap.put(entry.getKey(),count);
//        }
//        return countMap;
//    }
}
