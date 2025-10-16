package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorScheduleDetailDto;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallOnlineStatusEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.PatientHallInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallDoctorStoreDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallStoreVerifyDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDoctorParam;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallDoctorScheduleService;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallService;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorScheduleHallRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 门诊大厅信息构建组件
 *
 * @author wuhongguang1
 * @version 1.0
 * @date 2022/4/11 1:48 下午
 */
@Slf4j
@Component("doctorListHall")
public class DoctorListHallUnitImpl implements DoctorListSearchServiceUnit {

    /**
     * 切量为100%时,未登录也执行灰度
     * c的hashcode对100取模为99
     */
    private static final String GRAY_PIN = "c";

    /**
     * 灰度工具
     */
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 门诊大厅服务
     */
    @Autowired
    private PatientHallService patientHallService;

    /**
     * 查询医生排班
     */
    @Autowired
    private DoctorScheduleHallRpc doctorScheduleHallRpc;

    /**
     * duccUtil
     */
    @Autowired
    private DuccUtil duccUtil;
    /**
     * 门诊大厅医生排班服务
     */
    @Autowired
    private PatientHallDoctorScheduleService patientHallDoctorScheduleService;
    /**
     * 组装相关业务数据
     *
     * @param doctorInfoDtoMap       医生列表接口主数据基础信息 Map<医生id, 医生信息>
     * @param doctorListItemDtos     医生列表返回对象集合
     * @param doctorListSearchSuppor 医生列表展示配置
     */
    @Override
    @JProfiler(jKey = "doctor_list_frame_doctorListHall_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                                    DoctorListSearchSupportDTO doctorListSearchSuppor) {
        log.info("DoctorListHallUnitImpl buildDoctorListInfo begin!!!");
        // 执行门诊大厅信息组装逻辑
        // 从ducc获取医生列表门诊大厅标签信息
        String patientHallLabelConfig =
                JsonUtil.toJSONString(doctorListSearchSuppor.getDoctorListConfig().get(DuccConstant.PATIENT_HALL_DOCTOR_LIST_LABEL));
        if (StringUtil.isEmpty(patientHallLabelConfig)) {
            log.error("DoctorListHallUnitImpl buildDoctorListInfo failed,the ducc config of doctor_list-->doctorListHall is null!!!");
            return;
        }
        List<PatientHallBO.LabelBO> labelList = JsonUtil.parseArray(patientHallLabelConfig, PatientHallBO.LabelBO.class);
        Map<Integer, PatientHallBO.LabelBO> labelMap =
                labelList.stream().collect(Collectors.toMap(PatientHallBO.LabelBO::getOnlineStatus, Function.identity(), (v1, v2) -> v1));

        //图文和电话视频混合提单
        PageABTestDTO dto=new PageABTestDTO();
        dto.setPageName(GrayscaleConstants.PATIENT_HALL_SWITCH_V2);
        dto.setPin(doctorListSearchSuppor.getPin()==null?GrayscaleConstants.DEFAULT_NULL_PIN:doctorListSearchSuppor.getPin());
        dto.setBoolDefaultValue(true);
        PageTouchstoneResult grayResult=grayscaleService.pageTouchstone(dto);
        if (grayResult.getGrayscaleResultBool()) {

            log.info("DoctorListHallUnitImpl buildDoctorListInfo text and phone start!!!");
            //图文并发度 上限
            PatientHallBO.TextDoctorConfigBO textDoctorConfigBO = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_HALL_TEXT_DOCTOR_COUNT, PatientHallBO.TextDoctorConfigBO.class, new PatientHallBO.TextDoctorConfigBO());
            Integer concurrencyUpper = textDoctorConfigBO.getConcurrencyUpper();

            // 批量查询医生号源信息
            Set<Long> doctorIds = doctorListItemDtos.stream().map(DoctorListItemDTO::getDoctorId).collect(Collectors.toSet());
            HallDoctorParam hallDoctorParam = new HallDoctorParam();
            hallDoctorParam.setDoctorIds(doctorIds);
            Map<Long, List<HallDoctorStoreDTO>> doctorStoreMap = patientHallService.queryBatchDoctorStoreList(hallDoctorParam);
            //获取医生排班映射关系
            Map<Long, List<DoctorScheduleDetailDto>> doctorImageTextMap =  this.doctorScheduleInfoQuery(doctorIds);

            //医生并发度满的医生id集合
            List<Long> concurrencyFullList = patientHallDoctorScheduleService.concurrencyFull( new ArrayList<>(doctorIds),concurrencyUpper);
            // 遍历每个医生门诊大厅标签信息
            for (DoctorListItemDTO doctorListItemDTO : doctorListItemDtos) {

                HallStoreVerifyDTO hallStoreVerifyDTO = null;
                //先判断是不是门诊大厅图文
                if (Objects.nonNull(doctorImageTextMap) && !doctorImageTextMap.isEmpty()){
                    //获取排班信息
                    List<DoctorScheduleDetailDto> doctorScheduleDetailDtos = doctorImageTextMap.get(doctorListItemDTO.getDoctorId());
                    hallStoreVerifyDTO = PatientHallAssembler.verifyDoctorScheduleList(doctorScheduleDetailDtos,textDoctorConfigBO.getShowEndMinute()==null?30:textDoctorConfigBO.getShowEndMinute());
                }
                //若时间范围允许则判断图文并发度
                if (Objects.nonNull(hallStoreVerifyDTO) && Objects.nonNull(textDoctorConfigBO)){
                    //约满设置为空
                    if (concurrencyFullList.contains(doctorListItemDTO.getDoctorId())){
                        hallStoreVerifyDTO = null;
                    }
                }
                // 验证医生门诊大厅号源 电话视频
                if(Objects.isNull(hallStoreVerifyDTO) && !doctorStoreMap.isEmpty()){
                    List<HallDoctorStoreDTO> hallDoctorStoreDTOS = doctorStoreMap.get(doctorListItemDTO.getDoctorId());
                    hallStoreVerifyDTO = PatientHallAssembler.verifyDoctorStoreList(hallDoctorStoreDTOS);
                }
                //无数据则不赋值
                if (Objects.isNull(hallStoreVerifyDTO)){
                    continue;
                }
                // 约满或无服务状态,跳过门诊大厅信息遍历
                if (HallOnlineStatusEnum.OFF_LINE.getStatus().equals(hallStoreVerifyDTO.getOnlineStatus())) {
                    log.info("buildDoctorListInfo continue,the doctor have no hall stores,doctorId:{}", doctorListItemDTO.getDoctorId());
                    continue;
                }
                // 转换门诊大厅标签信息
                PatientHallInfoDTO patientHallInfoDTO = new PatientHallInfoDTO();
                patientHallInfoDTO.setOnlineStatus(hallStoreVerifyDTO.getOnlineStatus());
                patientHallInfoDTO.setOnlineDate(hallStoreVerifyDTO.getOnlineDate());
                patientHallInfoDTO.setServiceType(hallStoreVerifyDTO.getServiceType());
                // 根据ducc配置赋值标签信息
                PatientHallBO.LabelBO labelBo = labelMap.get(patientHallInfoDTO.getOnlineStatus());
                if (Objects.isNull(labelBo)) {
                    log.info("buildDoctorListInfo continue,there is no ducc config of this hall onlineStatus,doctorId:{},onlineStatus:{}",
                            doctorListItemDTO.getDoctorId(), patientHallInfoDTO.getOnlineStatus());
                    continue;
                }
                patientHallInfoDTO.setHallLabel(labelBo.getHallLabel());
                patientHallInfoDTO.setHallDesc(
                        ParseParamterUtil.findParamAndReplace(labelBo.getHallDesc(), JsonUtil.toJSONString(patientHallInfoDTO)));
                doctorListItemDTO.setPatientHallInfo(patientHallInfoDTO);
            }

            log.info("DoctorListHallUnitImpl buildDoctorListInfo text and phone success!!!");
            return;

        }

        // 批量查询医生号源信息
        Set<Long> doctorIds = doctorListItemDtos.stream().map(DoctorListItemDTO::getDoctorId).collect(Collectors.toSet());
        HallDoctorParam hallDoctorParam = new HallDoctorParam();
        hallDoctorParam.setDoctorIds(doctorIds);
        Map<Long, List<HallDoctorStoreDTO>> doctorStoreMap = patientHallService.queryBatchDoctorStoreList(hallDoctorParam);
        // 遍历每个医生门诊大厅标签信息
        for (DoctorListItemDTO doctorListItemDTO : doctorListItemDtos) {
            List<HallDoctorStoreDTO> hallDoctorStoreDTOS = doctorStoreMap.get(doctorListItemDTO.getDoctorId());
            // 验证医生门诊大厅号源
            HallStoreVerifyDTO hallStoreVerifyDTO = PatientHallAssembler.verifyDoctorStoreList(hallDoctorStoreDTOS);
            // 约满或无服务状态,跳过门诊大厅信息遍历
            if (HallOnlineStatusEnum.OFF_LINE.getStatus().equals(hallStoreVerifyDTO.getOnlineStatus())) {
                log.info("buildDoctorListInfo continue,the doctor have no hall stores,doctorId:{}", doctorListItemDTO.getDoctorId());
                continue;
            }
            // 转换门诊大厅标签信息
            PatientHallInfoDTO patientHallInfoDTO = new PatientHallInfoDTO();
            patientHallInfoDTO.setOnlineStatus(hallStoreVerifyDTO.getOnlineStatus());
            patientHallInfoDTO.setOnlineDate(hallStoreVerifyDTO.getOnlineDate());
            // 根据ducc配置赋值标签信息
            PatientHallBO.LabelBO labelBo = labelMap.get(patientHallInfoDTO.getOnlineStatus());
            if (Objects.isNull(labelBo)) {
                log.info("buildDoctorListInfo continue,there is no ducc config of this hall onlineStatus,doctorId:{},onlineStatus:{}",
                        doctorListItemDTO.getDoctorId(), patientHallInfoDTO.getOnlineStatus());
                continue;
            }
            patientHallInfoDTO.setHallLabel(labelBo.getHallLabel());
            patientHallInfoDTO.setHallDesc(
                    ParseParamterUtil.findParamAndReplace(labelBo.getHallDesc(), JsonUtil.toJSONString(patientHallInfoDTO)));
            doctorListItemDTO.setPatientHallInfo(patientHallInfoDTO);
        }
        log.info("DoctorListHallUnitImpl buildDoctorListInfo success!!!");
    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_doctorListHall", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        log.info("DoctorListHallUnitImpl buildDoctorListInfo begin!!!");
        // 执行门诊大厅信息组装逻辑
        // 从ducc获取医生列表门诊大厅标签信息
        String patientHallLabelConfig =
                JsonUtil.toJSONString(doctorListSearchSuppor.getDoctorListConfig().get(DuccConstant.PATIENT_HALL_DOCTOR_LIST_LABEL));
        if (StringUtil.isEmpty(patientHallLabelConfig)) {
            log.error("DoctorListHallUnitImpl buildDoctorListInfo failed,the ducc config of doctor_list-->doctorListHall is null!!!");
            return;
        }
        List<PatientHallBO.LabelBO> labelList = JsonUtil.parseArray(patientHallLabelConfig, PatientHallBO.LabelBO.class);
        Map<Integer, PatientHallBO.LabelBO> labelMap =
                labelList.stream().collect(Collectors.toMap(PatientHallBO.LabelBO::getOnlineStatus, Function.identity(), (v1, v2) -> v1));

        //图文和电话视频混合提单
        PageABTestDTO dto=new PageABTestDTO();
        dto.setPageName(GrayscaleConstants.PATIENT_HALL_SWITCH_V2);
        dto.setPin(doctorListSearchSuppor.getPin()==null?GrayscaleConstants.DEFAULT_NULL_PIN:doctorListSearchSuppor.getPin());
        dto.setBoolDefaultValue(true);
        PageTouchstoneResult grayResult=grayscaleService.pageTouchstone(dto);
        if (grayResult.getGrayscaleResultBool()) {

            log.info("DoctorListHallUnitImpl buildDoctorListInfo text and phone start!!!");
            //图文并发度 上限
            PatientHallBO.TextDoctorConfigBO textDoctorConfigBO = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_HALL_TEXT_DOCTOR_COUNT, PatientHallBO.TextDoctorConfigBO.class, new PatientHallBO.TextDoctorConfigBO());
            Integer concurrencyUpper = textDoctorConfigBO.getConcurrencyUpper();

            // 批量查询医生号源信息
            Set<Long> doctorIds = doctorItemList.stream().map(DoctorListItemDTO::getDoctorId).collect(Collectors.toSet());
            HallDoctorParam hallDoctorParam = new HallDoctorParam();
            hallDoctorParam.setDoctorIds(doctorIds);
            Map<Long, List<HallDoctorStoreDTO>> doctorStoreMap = patientHallService.queryBatchDoctorStoreList(hallDoctorParam);
            //获取医生排班映射关系
            Map<Long, List<DoctorScheduleDetailDto>> doctorImageTextMap =  this.doctorScheduleInfoQuery(doctorIds);

            //医生并发度满的医生id集合
            List<Long> concurrencyFullList = patientHallDoctorScheduleService.concurrencyFull( new ArrayList<>(doctorIds),concurrencyUpper);
            // 遍历每个医生门诊大厅标签信息
            for (DoctorListItemDTO doctorListItemDTO : doctorItemList) {

                HallStoreVerifyDTO hallStoreVerifyDTO = null;
                //先判断是不是门诊大厅图文
                if (Objects.nonNull(doctorImageTextMap) && !doctorImageTextMap.isEmpty()){
                    //获取排班信息
                    List<DoctorScheduleDetailDto> doctorScheduleDetailDtos = doctorImageTextMap.get(doctorListItemDTO.getDoctorId());
                    hallStoreVerifyDTO = PatientHallAssembler.verifyDoctorScheduleList(doctorScheduleDetailDtos,textDoctorConfigBO.getShowEndMinute()==null?30:textDoctorConfigBO.getShowEndMinute());
                }
                //若时间范围允许则判断图文并发度
                if (Objects.nonNull(hallStoreVerifyDTO) && Objects.nonNull(textDoctorConfigBO)){
                    //约满设置为空
                    if (concurrencyFullList.contains(doctorListItemDTO.getDoctorId())){
                        hallStoreVerifyDTO = null;
                    }
                }
                // 验证医生门诊大厅号源 电话视频
                if(Objects.isNull(hallStoreVerifyDTO) && !doctorStoreMap.isEmpty()){
                    List<HallDoctorStoreDTO> hallDoctorStoreDTOS = doctorStoreMap.get(doctorListItemDTO.getDoctorId());
                    hallStoreVerifyDTO = PatientHallAssembler.verifyDoctorStoreList(hallDoctorStoreDTOS);
                }
                //无数据则不赋值
                if (Objects.isNull(hallStoreVerifyDTO)){
                    continue;
                }
                // 约满或无服务状态,跳过门诊大厅信息遍历
                if (HallOnlineStatusEnum.OFF_LINE.getStatus().equals(hallStoreVerifyDTO.getOnlineStatus())) {
                    log.info("buildDoctorListInfo continue,the doctor have no hall stores,doctorId:{}", doctorListItemDTO.getDoctorId());
                    continue;
                }
                // 转换门诊大厅标签信息
                PatientHallInfoDTO patientHallInfoDTO = new PatientHallInfoDTO();
                patientHallInfoDTO.setOnlineStatus(hallStoreVerifyDTO.getOnlineStatus());
                patientHallInfoDTO.setOnlineDate(hallStoreVerifyDTO.getOnlineDate());
                patientHallInfoDTO.setServiceType(hallStoreVerifyDTO.getServiceType());
                // 根据ducc配置赋值标签信息
                PatientHallBO.LabelBO labelBo = labelMap.get(patientHallInfoDTO.getOnlineStatus());
                if (Objects.isNull(labelBo)) {
                    log.info("buildDoctorListInfo continue,there is no ducc config of this hall onlineStatus,doctorId:{},onlineStatus:{}",
                            doctorListItemDTO.getDoctorId(), patientHallInfoDTO.getOnlineStatus());
                    continue;
                }
                patientHallInfoDTO.setHallLabel(labelBo.getHallLabel());
                patientHallInfoDTO.setHallDesc(
                        ParseParamterUtil.findParamAndReplace(labelBo.getHallDesc(), JsonUtil.toJSONString(patientHallInfoDTO)));
                doctorListItemDTO.setPatientHallInfo(patientHallInfoDTO);
            }

            log.info("DoctorListHallUnitImpl buildDoctorListInfo text and phone success!!!");
            return;

        }

        // 批量查询医生号源信息
        Set<Long> doctorIds = doctorItemList.stream().map(DoctorListItemDTO::getDoctorId).collect(Collectors.toSet());
        HallDoctorParam hallDoctorParam = new HallDoctorParam();
        hallDoctorParam.setDoctorIds(doctorIds);
        Map<Long, List<HallDoctorStoreDTO>> doctorStoreMap = patientHallService.queryBatchDoctorStoreList(hallDoctorParam);
        // 遍历每个医生门诊大厅标签信息
        for (DoctorListItemDTO doctorListItemDTO : doctorItemList) {
            List<HallDoctorStoreDTO> hallDoctorStoreDTOS = doctorStoreMap.get(doctorListItemDTO.getDoctorId());
            // 验证医生门诊大厅号源
            HallStoreVerifyDTO hallStoreVerifyDTO = PatientHallAssembler.verifyDoctorStoreList(hallDoctorStoreDTOS);
            // 约满或无服务状态,跳过门诊大厅信息遍历
            if (HallOnlineStatusEnum.OFF_LINE.getStatus().equals(hallStoreVerifyDTO.getOnlineStatus())) {
                log.info("buildDoctorListInfo continue,the doctor have no hall stores,doctorId:{}", doctorListItemDTO.getDoctorId());
                continue;
            }
            // 转换门诊大厅标签信息
            PatientHallInfoDTO patientHallInfoDTO = new PatientHallInfoDTO();
            patientHallInfoDTO.setOnlineStatus(hallStoreVerifyDTO.getOnlineStatus());
            patientHallInfoDTO.setOnlineDate(hallStoreVerifyDTO.getOnlineDate());
            // 根据ducc配置赋值标签信息
            PatientHallBO.LabelBO labelBo = labelMap.get(patientHallInfoDTO.getOnlineStatus());
            if (Objects.isNull(labelBo)) {
                log.info("buildDoctorListInfo continue,there is no ducc config of this hall onlineStatus,doctorId:{},onlineStatus:{}",
                        doctorListItemDTO.getDoctorId(), patientHallInfoDTO.getOnlineStatus());
                continue;
            }
            patientHallInfoDTO.setHallLabel(labelBo.getHallLabel());
            patientHallInfoDTO.setHallDesc(
                    ParseParamterUtil.findParamAndReplace(labelBo.getHallDesc(), JsonUtil.toJSONString(patientHallInfoDTO)));
            doctorListItemDTO.setPatientHallInfo(patientHallInfoDTO);
        }
        log.info("DoctorListHallUnitImpl buildDoctorListInfo success!!!");
    }

    /**
     * 获取医生排班映射关系
     * @param doctorIds
     * @return
     */
    private Map<Long, List<DoctorScheduleDetailDto>> doctorScheduleInfoQuery(Set<Long> doctorIds) {
        // 数据查询
        Date currentDate=new Date();
        return doctorScheduleHallRpc.mapDoctorScheduleListForDoctorIdList(new ArrayList<>(doctorIds),currentDate,null);
    }
}
