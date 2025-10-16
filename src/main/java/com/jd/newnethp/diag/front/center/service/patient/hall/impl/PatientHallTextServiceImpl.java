package com.jd.newnethp.diag.front.center.service.patient.hall.impl;


import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.ttl.LogIdTtlRunable;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorScheduleDetailDto;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallDoctorDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDepartmentParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDoctorParam;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.NethpAICenterRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.builder.DepartAssembler;
import com.jd.newnethp.diag.front.center.service.patient.doctor.DoctorActiveService;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallDoctorScheduleService;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallTextService;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallTextAssembler;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;
import com.jd.newnethp.diag.front.center.service.patient.order.UserOrderRelation;
import com.jd.newnethp.diag.front.center.service.patient.user.UserInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorScheduleHallRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.user.UserBasicInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelClientDTO;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-05-26 20:31
 */
@Slf4j
@Service
public class PatientHallTextServiceImpl implements PatientHallTextService {

    /**
     * 医生推荐场景值
     */
    private static final String SCENE_CODE = "OphImageText";

    /**
     * 医生推荐场景值
     */
    private static final String SCENE_CODE_2 = "ophTextab";

    /**
     * 科室id特殊值 -99 表示全部
     */
    private static final String SPECIAL_DEPART_ID = "-99";

    /**
     * ducc工具类
     */
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DepartmentRpc departmentRpc;

    @Autowired
    private UserInfoService userInfoService;

    /**
     * AI服务RPC接口
     */
    @Autowired
    private NethpAICenterRpc nethpAiCenterRpc;

    /**
     * 主数据医生RPC接口
     */
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 门诊大厅医生排班服务
     */
    @Autowired
    private PatientHallDoctorScheduleService patientHallDoctorScheduleService;

    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Autowired
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;

    @Autowired
    private UserOrderRelation userOrderRelation;

    /**
     * 门诊大厅医生排班
     */
    @Autowired
    private DoctorScheduleHallRpc doctorScheduleHallRpc;

    @Autowired
    private DoctorActiveService doctorActiveService;

    @Override
    public List<HallDepartmentDTO> queryImageTextDepartmentList(HallDepartmentParam hallDepartmentParam) {
        log.info("queryImageTextDepartmentList begin,the param is:{}", JsonUtil.toJSONString(hallDepartmentParam));
        // 从ducc获取图文的科室排序配置
        List<PatientHallBO.SortBO> sortBoList = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_HALL_IMAGE_TEXT_DEPARTMENT_SORT, PatientHallBO.SortBO.class);
        log.debug("queryImageTextDepartmentList,sortBoList:{}", JsonUtil.toJSONString(sortBoList));
        //二次排序 如果用户是男生或者女生，把男科或者妇产科提成第一位
        UserBasicInfoDTO userInfo = userInfoService.getUserBaseInfoByPin(hallDepartmentParam.getUserPin());
        if (userInfo != null && userInfo.getGendar() != null) {
            sortBoList.forEach(item -> {
                if (userInfo.getGendar().equals(item.getGender())) {
                    log.debug("queryImageTextDepartmentList,当前用户符合性别，设置排序为0,gender:{},id:{}", userInfo.getGendar(), item.getDepartmentId());
                    item.setSortNo(0);
                }
            });
        }
        //获取最近下单科室code
        Long userOrderDeptId=userOrderRelation.getRecentFirstDeptId(hallDepartmentParam.getUserPin());
        //获取主数据科室信息
        List<TenantLineDepartClientDTO> departClientDTOList = departmentRpc.queryTenantLineDepartsByQueryWithoutError(DepartAssembler.builderCommQuery(PatientHallAssembler.TEND_ID));
        //获取当前时段的科室号源人数
        Map<Long,Integer> reservationNums=patientHallDoctorScheduleService.getCurrentTextDotorCount(sortBoList.stream().map(PatientHallBO.SortBO::getDepartmentId).collect(Collectors.toList()));
        // 参数转换
        List<HallDepartmentDTO> departmentDTOS = PatientHallAssembler.convertHallDepartmentDTOS(sortBoList, departClientDTOList,userOrderDeptId,reservationNums);
        // 排序规则: 根据优先级进行排序
        departmentDTOS.sort(Comparator.comparing(HallDepartmentDTO::getReservationNum,Comparator.reverseOrder()).thenComparing(HallDepartmentDTO::getFirstSortNo).thenComparing(HallDepartmentDTO::getSortNo));

        return departmentDTOS;
    }

    @Override
    public List<HallDoctorDTO> queryTextDoctorList(HallDepartmentParam hallDepartmentParam) {
        log.info("queryDoctorList begin,the param is:{}", JsonUtil.toJSONString(hallDepartmentParam));
        // 获取ducc配置的推荐医生数量
        PatientHallBO.TextDoctorConfigBO textDoctorConfigBO = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_HALL_TEXT_DOCTOR_COUNT, PatientHallBO.TextDoctorConfigBO.class, new PatientHallBO.TextDoctorConfigBO());
        Long userOrderDeptId = null;
        //如果科室id不是特殊值 则不传最近下单科室id 少一次rpc
        String sceneCode = SCENE_CODE;
        if (SPECIAL_DEPART_ID.equals(hallDepartmentParam.getDepartmentId())){
            sceneCode = SCENE_CODE_2;
            // 获取用户最近下单的科室id
            userOrderDeptId = userOrderRelation.getRecentFirstDeptId(hallDepartmentParam.getUserPin());
        }

        // 从AI侧查询推荐医生信息
        Map<String, Object> paramMap = PatientHallAssembler.buildTextRecommendRankParam(hallDepartmentParam, textDoctorConfigBO.getQueryCount(), sceneCode, userOrderDeptId);
        List<DoctorRecommendRankDTO> doctorRecommendRankDTOS = nethpAiCenterRpc.doctorRecommend(sceneCode, paramMap);
        if (CollectionUtil.isEmpty(doctorRecommendRankDTOS)) {
            return Collections.emptyList();
        }
        // 从主数据查询医生信息,线上查不出测试医生
        List<Long> doctorIds = doctorRecommendRankDTOS.stream().map(DoctorRecommendRankDTO::getDoctorId).map(Long::valueOf).collect(Collectors.toList());
        List<DoctorInfoClientDTO> doctorClientDTOS = doctorSearchRpc.queryDoctorInfoByIdList(doctorIds, PatientHallAssembler.TEND_ID);
        if(grayscaleService.simpleGrayscale(GrayscaleConstants.PATIENT_HALL_SWITCH_V4,  hallDepartmentParam.getUserPin()==null?GrayscaleConstants.DEFAULT_NULL_PIN: hallDepartmentParam.getUserPin(),false)){
            //初始化
            List<String> doctorIdList=Optional.ofNullable(doctorClientDTOS).orElse(Collections.emptyList()).stream().map(DoctorInfoClientDTO::getDocId).map(String::valueOf).collect(Collectors.toList());
            List<HallDoctorDTO> hallDoctorDTOS=doctorRecommendRankDTOS.stream().filter(item->{return doctorIdList.contains(item.getDoctorId());}).map(item->{
                HallDoctorDTO dto=new HallDoctorDTO();
                dto.setDoctorId(Long.valueOf(item.getDoctorId()));
                return dto;
            }).collect(Collectors.toList());
            asyBuild(hallDoctorDTOS,doctorRecommendRankDTOS,doctorClientDTOS,textDoctorConfigBO);
            return hallDoctorDTOS;
        }
        //查询疾病标签
        List<DoctorDiseaseLabelParam> doctorDiseaseLabelParams = doctorIds.stream().map(docId-> {
            DoctorDiseaseLabelParam doctorDiseaseLabelParam = new DoctorDiseaseLabelParam();
            doctorDiseaseLabelParam.setDoctorId(docId);
            doctorDiseaseLabelParam.setTenantId(PatientHallAssembler.TEND_ID);
            return doctorDiseaseLabelParam;
        } ).collect(Collectors.toList());
        Map<Long,DoctorDiseaseLabelClientDTO> doctorDiseaseLabelMap = doctorEvaluationRemoteService.queryDoctorDiseaseLabelMap(doctorDiseaseLabelParams);
        // 根据主数据返回转换医生信息明细,并设置服务
        List<HallDoctorDTO> hallDoctorDTOS = PatientHallAssembler.convertTextDoctorDTOS(doctorRecommendRankDTOS, doctorClientDTOS, textDoctorConfigBO,doctorDiseaseLabelMap);
        return hallDoctorDTOS;
    }

    /**
     * 异步处理疾病标签和 排班数据
     * @param hallDoctorDTOS
     * @param doctorRecommendRankDTOS
     * @param doctorClientDTOS
     * @param textDoctorConfigBO
     */
    public void asyBuild(List<HallDoctorDTO> hallDoctorDTOS,List<DoctorRecommendRankDTO> doctorRecommendRankDTOS, List<DoctorInfoClientDTO> doctorClientDTOS, PatientHallBO.TextDoctorConfigBO textDoctorConfigBO) {
        //专家在线配置信息
        Map<String, Object> configInfo = JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.EXPERTS_ONLINE_CONFIG, "{}"), Map.class);
        //查询医生在线状态
        Map<Long, Boolean> onlineStatus = doctorActiveService.queryOnlineStatus(doctorClientDTOS);
        PatientHallAssembler.buildTextDoctorDTOS(configInfo,onlineStatus,hallDoctorDTOS,doctorRecommendRankDTOS,doctorClientDTOS,textDoctorConfigBO,null);
        //查询疾病标签
        CompletableFuture<Void> lableData=CompletableFuture.runAsync(LogIdTtlRunable.get(()->{
            List<DoctorDiseaseLabelParam> doctorDiseaseLabelParams = Optional.ofNullable(doctorClientDTOS).orElse(Collections.emptyList()).stream().map(item-> {
                DoctorDiseaseLabelParam doctorDiseaseLabelParam = new DoctorDiseaseLabelParam();
                doctorDiseaseLabelParam.setDoctorId(item.getDocId());
                doctorDiseaseLabelParam.setTenantId(PatientHallAssembler.TEND_ID);
                return doctorDiseaseLabelParam;
            } ).collect(Collectors.toList());
            Map<Long,DoctorDiseaseLabelClientDTO> doctorDiseaseLabelMap = doctorEvaluationRemoteService.queryDoctorDiseaseLabelMap(doctorDiseaseLabelParams);
            PatientHallAssembler.buildTextDoctorDiseaseLabel(hallDoctorDTOS,doctorClientDTOS,doctorDiseaseLabelMap);
        }));
        //处理 排班数据
        CompletableFuture<Void> scheduleData=CompletableFuture.runAsync(LogIdTtlRunable.get(()->{
            Map<Long, List<DoctorScheduleDetailDto>> doctorSchedulMap= doctorScheduleHallRpc.mapDoctorScheduleListForDoctorIdList(hallDoctorDTOS.stream().map(HallDoctorDTO::getDoctorId).collect(Collectors.toList()),new Date(),null);
            PatientHallTextAssembler.buildDoctorSchedule(hallDoctorDTOS,doctorSchedulMap,textDoctorConfigBO);
        }));
        //处理总的数据
        CompletableFuture<Void> allTask=CompletableFuture.allOf(lableData,scheduleData);
        try{
            allTask.get(1000, TimeUnit.MILLISECONDS);
        }catch (Exception e){
            log.error("PatientHallTextServiceImpl.asyBuild,等待超时,",e);
        }
        Collections.sort(hallDoctorDTOS,(i1,i2)->{return i1.getSortNum()-i2.getSortNum();});
    }

    @Override
    public Boolean verifyDoctorActive(HallDoctorParam doctorParam) {
        //判断医生是否在 活动
        boolean isActive = patientHallDoctorScheduleService.isDoctorInActivityNow(doctorParam.getDoctorId());
        if (!isActive) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_HALL_SCHEDULE_TIME_END);
        }
        //判断并发度
        PatientHallBO.TextDoctorConfigBO textDoctorConfigBO = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_HALL_TEXT_DOCTOR_COUNT, PatientHallBO.TextDoctorConfigBO.class, new PatientHallBO.TextDoctorConfigBO());
        if (textDoctorConfigBO == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_HALL_SCHEDULE_CONCU_FULL);
        }
        boolean isFull=patientHallDoctorScheduleService.isConcurrencyFull(doctorParam.getDoctorId(),textDoctorConfigBO.getConcurrencyUpper());
        if(isFull){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PATIENT_HALL_SCHEDULE_CONCU_FULL);
        }
        return true;
    }
}
