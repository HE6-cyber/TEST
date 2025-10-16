package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.ttl.LogIdTtlRunable;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.ConfigConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorButtonInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.dto.DiagRelationDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.patient.doctorsidefront.DoctorRightsRpc;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.member.MemberInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.FollowUpPackageDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoQueryDTO;
import com.jd.newnethp.diag.review.center.export.dto.RightsPackageDTO;
import com.jd.newnethp.in.diag.export.im.dto.DoctorPinPatientIdParam;
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.enums.MedicalRecordExamineStatusEnum;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.math.NumberUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * 诊后扫码关注医生的按钮展示
 * 诊后服务中心【去开药】【问医生】医生列表专用组件
 *
 * @author yangqijie
 */
@Slf4j
@Component("diagAfterScanFollowDoctorsButton")
public class DiagAfterScanFollowDoctorsButtonUnitImpl implements DoctorListSearchServiceUnit {

    private Logger logger = LogUtil.getLogger(DiagAfterScanFollowDoctorsButtonUnitImpl.class);

    /**
     * 订单查询
     */
    @Resource
    private DiagDetailInfoRpc diagDetailInfoRpc;

    /**
     * 查询医患报到关系服务
     */
    @Autowired
    @Setter
    private AfterPreDiagorderService afterPreDiagorderService;

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 追问包相关rpc
     */
    @Autowired
    private RightsPackageExportRpc rightsPackageExportRpc;

    /**
     * 医生
     */
    @Autowired
    private DoctorRightsRpc doctorRightsRpc;

    /**
     * imMessageExportRpc
     */
    @Autowired
    private ImMessageExportRpc imMessageExportRpc;
    /**
     * 线程池服务
     */
    @Resource(name = "afterDiagPoolTaskExecutor")
    private ExecutorService executorService;

    @Autowired
    private GrayscaleService grayscaleService;


    @Autowired
    private MemberInfoExportRpc memberInfoExportRpc;

    @Autowired
    private PatientHealthRecordRpc patientHealthRecordRpc;


    @Override
    @JProfiler(jKey = "doctor_list_frame_diagAfterScanFollowDoctorsButton_old", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorListInfo(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDTOList, DoctorListSearchSupportDTO doctorListSearchSuppor) {
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->buildDoctorListInfo->doctorInfoDtoMap:{}", JsonUtil.toJSONString(doctorInfoDtoMap));
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->buildDoctorListInfo->doctorListItemDTOList:{},doctorListSearchSuppor:{}", JsonUtil.toJSONString(doctorListItemDTOList), JsonUtil.toJSONString(doctorListSearchSuppor));
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->buildDoctorListInfo->doctorListSearchSuppor:{}", JsonUtil.toJSONString(doctorListSearchSuppor));
        if (this.downgrade()) {
            logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->buildDoctorListInfo,组件发生降级,不进行后续处理");
            return;
        }
        //如果已经登录,则不为空
        String userPin = doctorListSearchSuppor.getPin();
        List<Long> doctorIdList = doctorListItemDTOList.stream().map(DoctorListItemDTO::getDoctorId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(doctorIdList)) {
            logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->buildDoctorListInfo|doctorIdList为空,不进行后续处理");
            return;
        }
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->buildDoctorListInfo,doctorIdList={}", JsonUtil.toJSONString(doctorIdList));
        String tenantType = (String) doctorListSearchSuppor.getParamContext().get("tenantType");
        String appId = (String) doctorListSearchSuppor.getParamContext().get("appId");
        String businessSource = (String) doctorListSearchSuppor.getParamContext().get("businessSource");
        String currentOpenId = (String) doctorListSearchSuppor.getParamContext().get("openId");
        String hy_entry = (String) doctorListSearchSuppor.getParamContext().get("hy_entry");

        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->buildDoctorListInfo,businessSource={}", businessSource);
        Map<Long, DiagRelationDTO> doctorDiagRelationMap = (Map<Long, DiagRelationDTO>) doctorListSearchSuppor.getParamContext().get("doctorDiagRelationMap");
        if (doctorDiagRelationMap == null || doctorDiagRelationMap.size() <= 0) {
            logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->buildDoctorListInfo|doctorDiagRelationMap结果为空");
            return;
        }
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->buildDoctorListInfo,doctorDiagRelationMap={}", JsonUtil.toJSONString(doctorDiagRelationMap));
        Set<String> alreadyLinkedDoctorSet = this.alreadyLinkedDoctorSet(userPin, doctorDiagRelationMap);
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->buildDoctorListInfo,alreadyLinkedDoctorSet={}", JsonUtil.toJSONString(alreadyLinkedDoctorSet));
        Map<Long, Integer> doctorFollowUpPackageMap = this.getDoctorFollowUpPackageMap(userPin, doctorDiagRelationMap);
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->buildDoctorListInfo,doctorFollowUpPackageMap={}", JsonUtil.toJSONString(doctorFollowUpPackageMap));

        if (DiagAfterBusinessSourceEnum.PRESCRIPTION_CLINIC.getType().equals(businessSource)) {
            Map<Long, Boolean> doctorRightPackageMap = this.doctorRightPackageMap(alreadyLinkedDoctorSet, doctorDiagRelationMap);
            logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->buildDoctorListInfo,doctorRightPackageMap={}", JsonUtil.toJSONString(doctorRightPackageMap));
            log.info("DiagAfterScanFollowDoctorsButtonUnitImpl->buildDoctorListInfo->prescriptionClinic scene");
            //异步获取医生开通服务标识
            Map<Long, Boolean> openFlagMap = this.buildOpenFlagMap(userPin, doctorIdList);
            log.info("DiagAfterScanFollowDoctorsButtonUnitImpl->buildDoctorListInfo->openFlagMap={}", JsonUtil.toJSONString(openFlagMap));
            //遍历去购药医生按钮信息
            this.buildDoctorListItemDTOList(doctorListItemDTOList, doctorDiagRelationMap, doctorListSearchSuppor, alreadyLinkedDoctorSet, doctorFollowUpPackageMap, doctorRightPackageMap, openFlagMap);
        } else {
            //遍历赋值医生按钮信息
            doctorListItemDTOList.forEach(doctorListItemDTO -> {
                Long doctorId = doctorListItemDTO.getDoctorId();
                DiagRelationDTO diagRelationDTO = doctorDiagRelationMap.get(doctorId);
                String doctorPin = diagRelationDTO.getDoctorPin();
                Long patientId = diagRelationDTO.getPatientId();
                String userPin1 = diagRelationDTO.getUserPin();
                Map<String, Object> paramMap = new HashMap<>();
                paramMap.put("businessSource", businessSource);
                paramMap.put("tenantType", tenantType);
                paramMap.put("doctorId", doctorId);
                paramMap.put("patientId", patientId);
                paramMap.put("userPin", userPin1);
                paramMap.put("hy_entry", hy_entry);


                //这里的放入登录时的appId和openId
                paramMap.put("appId", appId);
                paramMap.put("openId", currentOpenId);
                //String skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
                // 只有一个医生直接跳问医生登录中间页
                // 处理文案
                Map<String, String> copywriteMap = dealCopywriteByReportStatus(paramMap, diagRelationDTO, doctorId, doctorPin, alreadyLinkedDoctorSet, doctorFollowUpPackageMap);
                String buttonName = copywriteMap.get("buttonName");
                String reportStatusPicUrl = copywriteMap.get("reportStatusPicUrl");
                String tips = copywriteMap.get("tips");
                String doctorCardUrl = copywriteMap.get("doctorCardUrl");
                String doctorButtonUrl = copywriteMap.get("doctorButtonUrl");
                // 这个字段没赋过值，原来就定义了这个字段，本次调整不删，保留字段
                String doctorButtonDesc = copywriteMap.get("doctorButtonDesc");

                //组装获取单医生按钮信息
                DoctorButtonInfoDTO doctorButtonInfoDTO = new DoctorButtonInfoDTO();
                doctorButtonInfoDTO.setDoctorButtonName(buttonName);
                doctorButtonInfoDTO.setDoctorButtonTip(tips);
                doctorButtonInfoDTO.setDoctorCardUrl(doctorCardUrl);
                doctorButtonInfoDTO.setDoctorButtonUrl(doctorButtonUrl);
                doctorButtonInfoDTO.setDoctorButtonDesc(doctorButtonDesc);

                doctorListItemDTO.setReportStatus(diagRelationDTO.getReportStatus());
                doctorListItemDTO.setCreateTime(diagRelationDTO.getCreated());
                doctorListItemDTO.setReportTime(diagRelationDTO.getCreated());
                doctorListItemDTO.setDoctorButtonInfoDTO(doctorButtonInfoDTO);
                doctorListItemDTO.setReportStatusPicUrl(reportStatusPicUrl);
            });
        }
    }

    @Override
    @JProfiler(jKey = "doctor_list_frame_diagAfterScanFollowDoctorsButton", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void componentExecute(Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->componentExecute->doctorInfoDtoMap:{}", JsonUtil.toJSONString(doctorInfoDtoMap));
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->componentExecute->doctorItemList:{}", JsonUtil.toJSONString(doctorItemList));
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->componentExecute->doctorListSearchSuppor:{}", JsonUtil.toJSONString(doctorListSearchSuppor));
        if (this.downgrade()) {
            logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->componentExecute,组件发生降级,不进行后续处理");
            return;
        }
        //如果已经登录,则不为空
        String userPin = doctorListSearchSuppor.getPin();
        List<Long> doctorIdList = doctorItemList.stream().map(DoctorListItemDTO::getDoctorId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(doctorIdList)) {
            logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->componentExecute|doctorIdList为空,不进行后续处理");
            return;
        }
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->componentExecute,doctorIdList={}", JsonUtil.toJSONString(doctorIdList));
        String tenantType = (String) doctorListSearchSuppor.getParamContext().get("tenantType");
        String appId = (String) doctorListSearchSuppor.getParamContext().get("appId");
        String businessSource = (String) doctorListSearchSuppor.getParamContext().get("businessSource");
        String currentOpenId = (String) doctorListSearchSuppor.getParamContext().get("openId");
        String hy_entry = (String) doctorListSearchSuppor.getParamContext().get("hy_entry");

        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->componentExecute,businessSource={}", businessSource);
        Map<Long, DiagRelationDTO> doctorDiagRelationMap = (Map<Long, DiagRelationDTO>) doctorListSearchSuppor.getParamContext().get("doctorDiagRelationMap");
        if (doctorDiagRelationMap == null || doctorDiagRelationMap.size() <= 0) {
            logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->componentExecute|doctorDiagRelationMap结果为空");
            return;
        }
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->componentExecute,doctorDiagRelationMap={}", JsonUtil.toJSONString(doctorDiagRelationMap));
        Set<String> alreadyLinkedDoctorSet = this.alreadyLinkedDoctorSet(userPin, doctorDiagRelationMap);
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->componentExecute,alreadyLinkedDoctorSet={}", JsonUtil.toJSONString(alreadyLinkedDoctorSet));
        Map<Long, Integer> doctorFollowUpPackageMap = this.getDoctorFollowUpPackageMap(userPin, doctorDiagRelationMap);
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->componentExecute,doctorFollowUpPackageMap={}", JsonUtil.toJSONString(doctorFollowUpPackageMap));

        if (DiagAfterBusinessSourceEnum.PRESCRIPTION_CLINIC.getType().equals(businessSource)) {
            Map<Long, Boolean> doctorRightPackageMap = this.doctorRightPackageMap(alreadyLinkedDoctorSet, doctorDiagRelationMap);
            logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->componentExecute,doctorRightPackageMap={}", JsonUtil.toJSONString(doctorRightPackageMap));
            log.info("DiagAfterScanFollowDoctorsButtonUnitImpl->componentExecute->prescriptionClinic scene");
            //异步获取医生开通服务标识
            Map<Long, Boolean> openFlagMap = this.buildOpenFlagMap(userPin, doctorIdList);
            log.info("DiagAfterScanFollowDoctorsButtonUnitImpl->componentExecute->openFlagMap={}", JsonUtil.toJSONString(openFlagMap));
            //遍历去购药医生按钮信息
            this.buildDoctorListItemDTOList(doctorItemList, doctorDiagRelationMap, doctorListSearchSuppor, alreadyLinkedDoctorSet, doctorFollowUpPackageMap, doctorRightPackageMap, openFlagMap);
        } else {
            //遍历赋值医生按钮信息
            doctorItemList.forEach(doctorListItemDTO -> {
                Long doctorId = doctorListItemDTO.getDoctorId();
                DiagRelationDTO diagRelationDTO = doctorDiagRelationMap.get(doctorId);
                String doctorPin = diagRelationDTO.getDoctorPin();
                Long patientId = diagRelationDTO.getPatientId();
                String userPin1 = diagRelationDTO.getUserPin();
                Map<String, Object> paramMap = new HashMap<>();
                paramMap.put("businessSource", businessSource);
                paramMap.put("tenantType", tenantType);
                paramMap.put("doctorId", doctorId);
                paramMap.put("patientId", patientId);
                paramMap.put("userPin", userPin1);
                paramMap.put("hy_entry", hy_entry);


                //这里的放入登录时的appId和openId
                paramMap.put("appId", appId);
                paramMap.put("openId", currentOpenId);
                //String skipUrl = this.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
                // 只有一个医生直接跳问医生登录中间页
                // 处理文案
                Map<String, String> copywriteMap = dealCopywriteByReportStatus(paramMap, diagRelationDTO, doctorId, doctorPin, alreadyLinkedDoctorSet, doctorFollowUpPackageMap);
                String buttonName = copywriteMap.get("buttonName");
                String reportStatusPicUrl = copywriteMap.get("reportStatusPicUrl");
                String tips = copywriteMap.get("tips");
                String doctorCardUrl = copywriteMap.get("doctorCardUrl");
                String doctorButtonUrl = copywriteMap.get("doctorButtonUrl");
                // 这个字段没赋过值，原来就定义了这个字段，本次调整不删，保留字段
                String doctorButtonDesc = copywriteMap.get("doctorButtonDesc");

                //组装获取单医生按钮信息
                DoctorButtonInfoDTO doctorButtonInfoDTO = new DoctorButtonInfoDTO();
                doctorButtonInfoDTO.setDoctorButtonName(buttonName);
                doctorButtonInfoDTO.setDoctorButtonTip(tips);
                doctorButtonInfoDTO.setDoctorCardUrl(doctorCardUrl);
                doctorButtonInfoDTO.setDoctorButtonUrl(doctorButtonUrl);
                doctorButtonInfoDTO.setDoctorButtonDesc(doctorButtonDesc);

                doctorListItemDTO.setReportStatus(diagRelationDTO.getReportStatus());
                doctorListItemDTO.setCreateTime(diagRelationDTO.getCreated());
                doctorListItemDTO.setReportTime(diagRelationDTO.getCreated());
                doctorListItemDTO.setDoctorButtonInfoDTO(doctorButtonInfoDTO);
                doctorListItemDTO.setReportStatusPicUrl(reportStatusPicUrl);
            });
        }
    }

    /**
     * 根据诊后报到状态处理文案
     * @param paramMap 入参
     * @param diagRelationDTO 从李治查来的问诊单医患关系，包含报到资料的填写和审核情况（doctorAuditStatus和operatorAuditStatus两个字段）
     * @param doctorId 当前这条医生id
     * @param doctorPin 当前这条医生pin
     * @param alreadyLinkedDoctorSet 已经和用户存在报到关系的医生pin
     * @param doctorFollowUpPackageMap 诊后报到追问包数据，用来处理tips 文案
     * @return
     */
    public Map<String, String> dealCopywriteByReportStatus(Map<String, Object> paramMap, DiagRelationDTO diagRelationDTO, Long doctorId, String doctorPin, Set<String> alreadyLinkedDoctorSet, Map<Long, Integer> doctorFollowUpPackageMap) {
        Map<String, String> result = new HashMap<>();
        String buttonName = "";
        // 只有报道成功不处理
        String reportStatusPicUrl = "";
        // 只有报道成功才处理
        String tips = "";
        String doctorCardUrl = "";
        String doctorButtonUrl = "";
        // 这个字段一直也没啥用，暂时保留
        String doctorButtonDesc = "";

        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setExperimenter(String.valueOf(doctorId));
        pageABTestDTO.setPageName(GrayscaleConstants.MEDICAL_RECORD_AUDIT);
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pageABTestDTO);
        // 先做灰度实验，因为后置中转页获取真实链接的接口也在做实验，使用同一个实验保持逻辑一致，如果命中实验，就走新逻辑，未命中走老逻辑
        if(!pageTouchstoneResult.getGrayscaleResultBool()) {
            if (alreadyLinkedDoctorSet.contains(doctorPin)) {
                buttonName = "和医生沟通";
                Integer followUpPackage = doctorFollowUpPackageMap.get(doctorId);
                if (followUpPackage != null && followUpPackage > 0) {
                    if (followUpPackage == 9999) {
                        tips = "不限次咨询";
                    } else {
                        tips = "剩余" + followUpPackage + "轮次";
                    }
                }

                doctorButtonUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
                doctorCardUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_15.getId());

            } else {
                buttonName = "和医生沟通";
                tips = "";

                //进医生诊室，走问诊的医患关系建立流程
                //doctorId businessSource openId appId
                String skipUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_6.getId());
                doctorButtonUrl = skipUrl;
                doctorCardUrl = skipUrl;
                // 待添加，这块前端已经改了逻辑，原本链接是前端自己做的，现在迁移到后端了，本次在未命中实验时兼容老逻辑也得返回图片，只是只返回待添加的图片
                reportStatusPicUrl = ConfigConstants.AFTER_DIAG_REPORT_STATUS_PIC_URL_UNSUBMIT;
            }
        } else {
            // 命中新实验走新逻辑，此时需要将businessSource替换为去购药的businessSource，因为在后置中转页获取真实链接的接口中处理了去购药的逻辑
            paramMap.put("businessSource", DiagAfterBusinessSourceEnum.MEDICAL_RECORD_AUDIT.getType());

            // 1、报到成功，需处理tips/doctorButtonUrl/doctorCardUrl/buttonName，不处理了reportStatusPicUrl(因为报到成功页面上没图片)
            if (alreadyLinkedDoctorSet.contains(doctorPin)) {
                buttonName = "和医生沟通";
                // 有10001单是没有报到状态图片，无需给reportStatusPicUrl赋值
                Integer followUpPackage = doctorFollowUpPackageMap.get(doctorId);
                if (followUpPackage != null && followUpPackage > 0) {
                    if (followUpPackage == 9999) {
                        tips = "不限次咨询";
                    } else {
                        tips = "剩余" + followUpPackage + "轮次";
                    }
                }
                // 处理链接，报到成功卡片和按钮都返回后置中转页，后置中转页会跳真实地址（真实地址是假im页），这里已经有10001单，所以一定会跳真im
                String skipUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
                doctorButtonUrl = skipUrl;
                doctorCardUrl = skipUrl;
                logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->dealCopywriteByReportStatus|doctorId:{}, tag1, skipUrl:{}", doctorId, skipUrl);
            } else {
                // 2、无报到关系，用doctorAuditStatus和operatorAuditStatus判断资料状态，注意doctorAuditStatus和operatorAuditStatus其中某些值也能代表报到成功，但是老数据没有这俩字段，所以还是使用是否有10001单来判断是否报道成功
                if (Objects.isNull(diagRelationDTO.getDoctorAuditStatus()) && Objects.isNull(diagRelationDTO.getOperatorAuditStatus())) {
                    // 2.1 扫码未提交资料：doctorAuditStatus == null && operatorAuditStatus == null，卡片和按钮都返回诊室页
                    // 诊室页SKIP_URL_6
                    String skipUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_6.getId());
                    doctorButtonUrl = skipUrl;
                    doctorCardUrl = skipUrl;
                    buttonName = "去补充资料";
                    reportStatusPicUrl = ConfigConstants.AFTER_DIAG_REPORT_STATUS_PIC_URL_UNSUBMIT;
                    logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->dealCopywriteByReportStatus|doctorId:{}, tag2, skipUrl:{}", doctorId, skipUrl);
                } else {
                    // 2.2、已提交资料待审核：doctorAuditStatus == 1 && operatorAuditStatus == 1，处理doctorButtonUrl/doctorCardUrl，卡片和按钮都返回后置中转页，后置中转页会跳真实地址（真实地址是假im页）
                    // 2.3、已提交资料(医生拒收 || 运营驳回)：doctorAuditStatus == 2 || operatorAuditStatus == 2，处理doctorButtonUrl/doctorCardUrl，卡片和按钮都返回后置中转页，后置中转页会跳真实地址（真实地址是假im页）
                    // 2.4、报到成功：只要不满足2.1、 2.2、 2.3、就是报到成功了，处理doctorButtonUrl/doctorCardUrl，卡片和按钮都返回后置中转页，后置中转页会跳真实地址（真实地址是真im页），由于上面已经使用有10001单判断了报到成功，所以这里实际上是永远不会出现2.4、的逻辑的
                    // 后置中转页 SKIP_URL_13，后置中转页会跳真实地址
                    String skipUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
                    doctorButtonUrl = skipUrl;
                    doctorCardUrl = skipUrl;
                    if (Objects.equals(diagRelationDTO.getDoctorAuditStatus(), MedicalRecordExamineStatusEnum.Patient_Submit.getExamineDoctorStatus()) && Objects.equals(diagRelationDTO.getOperatorAuditStatus(), MedicalRecordExamineStatusEnum.Patient_Submit.getExamineOperateStatus())) {
                        // 2.2、已提交资料待审核：doctorAuditStatus == 1 && operatorAuditStatus == 1，处理buttonName/reportStatusPicUrl
                        buttonName = "去查看资料";
                        reportStatusPicUrl = ConfigConstants.AFTER_DIAG_REPORT_STATUS_PIC_URL_WAIT_AUDIT;
                    } else if (Objects.equals(diagRelationDTO.getDoctorAuditStatus(), MedicalRecordExamineStatusEnum.Doctor_Reject.getExamineDoctorStatus()) || Objects.equals(diagRelationDTO.getOperatorAuditStatus(), MedicalRecordExamineStatusEnum.Operate_Reject.getExamineOperateStatus())) {
                        // 2.3、已提交资料(医生拒收 || 运营驳回)：doctorAuditStatus == 2 || operatorAuditStatus == 2，处理buttonName/reportStatusPicUrl
                        buttonName = "去补充资料";
                        reportStatusPicUrl = ConfigConstants.AFTER_DIAG_REPORT_STATUS_PIC_URL_REJECT;
                    } else {
                        // 2.4、报到成功：只要不满足2.1、 2.2、 2.3、就是报到成功了，处理buttonName，不处理了reportStatusPicUrl(因为报到成功页面上没图片)，由于上面已经使用有10001单判断了报到成功，所以这里实际上是永远不会出现2.4、的逻辑的，这里的处理和最前面判断10001单存在的代码也是重复的冗余的
                        buttonName = "和医生沟通";
                        // 有10001单是没有报到状态图片，无需给reportStatusPicUrl赋值
                        Integer followUpPackage = doctorFollowUpPackageMap.get(doctorId);
                        if (followUpPackage != null && followUpPackage > 0) {
                            if (followUpPackage == 9999) {
                                tips = "不限次咨询";
                            } else {
                                tips = "剩余" + followUpPackage + "轮次";
                            }
                        }
                    }
                    logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->dealCopywriteByReportStatus|doctorId:{}, tag3, skipUrl:{}", doctorId, skipUrl);
                }
            }
        }

        result.put("buttonName", buttonName);
        result.put("reportStatusPicUrl", reportStatusPicUrl);
        result.put("tips", tips);
        result.put("doctorCardUrl", doctorCardUrl);
        result.put("doctorButtonUrl", doctorButtonUrl);
        result.put("doctorButtonDesc", doctorButtonDesc);

        return result;
    }

    /**
     * 是否降级
     *
     * @return
     */
    private boolean downgrade() {
        boolean config = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.DEGRADATION_UNIT_SCAN_FOLLOW_DOCTORS_BUTTON_KEY, false);
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->downgrade|获得降级策略:{}", config);
        return config;
    }

    //封装去购药医生按钮
    private void buildDoctorListItemDTOList(List<DoctorListItemDTO> doctorListItemDTOList, Map<Long, DiagRelationDTO> doctorDiagRelationMap, DoctorListSearchSupportDTO doctorListSearchSuppor, Set<String> alreadyLinkedDoctorSet, Map<Long, Integer> doctorFollowUpPackageMap, Map<Long, Boolean> doctorRightPackageMap, Map<Long, Boolean> openFlagMap) {
        //遍历组装医生按钮信息
        doctorListItemDTOList.forEach(doctorListItemDTO -> {
            Long doctorId = doctorListItemDTO.getDoctorId();

            //判断医生是否开通开药门诊
            Boolean openFlag = openFlagMap.get(doctorId);

            DoctorButtonInfoDTO doctorButtonInfoDTO = null;
            boolean switchFlag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AFTER_SCAN_FOLLOW_DOCTOR_BUTTON__SWITCH, false);
            if (switchFlag) {
                doctorButtonInfoDTO = this.buildDoctorButtonInfoDTOV2(openFlag, alreadyLinkedDoctorSet, doctorDiagRelationMap, doctorListSearchSuppor, doctorFollowUpPackageMap, doctorRightPackageMap, doctorListItemDTO);
            }else {
                 doctorButtonInfoDTO = this.buildDoctorButtonInfoDTO(openFlag, alreadyLinkedDoctorSet, doctorDiagRelationMap, doctorListSearchSuppor, doctorFollowUpPackageMap, doctorRightPackageMap, doctorListItemDTO);
            }

            DiagRelationDTO diagRelationDTO = doctorDiagRelationMap.get(doctorId);
            doctorListItemDTO.setReportStatus(diagRelationDTO.getReportStatus());
            doctorListItemDTO.setCreateTime(diagRelationDTO.getCreated());
            doctorListItemDTO.setReportTime(diagRelationDTO.getCreated());
            doctorListItemDTO.setDoctorButtonInfoDTO(doctorButtonInfoDTO);
        });
    }

    /**
     * 封装信息:去购药医生按钮
     */
    private DoctorButtonInfoDTO buildDoctorButtonInfoDTO(Boolean openFlag, Set<String> alreadyLinkedDoctorSet, Map<Long, DiagRelationDTO> doctorDiagRelationMap, DoctorListSearchSupportDTO doctorListSearchSuppor, Map<Long, Integer> doctorFollowUpPackageMap, Map<Long, Boolean> doctorRightPackageMap, DoctorListItemDTO doctorListItemDTO) {
        log.info("DiagAfterScanFollowDoctorsButtonUnitImplV2 -> buildDoctorButtonInfoDTO start");
        //医患关系
        Long doctorId = doctorListItemDTO.getDoctorId();
        DiagRelationDTO diagRelationDTO = doctorDiagRelationMap.get(doctorId);
        Map<String, Object> paramMap = this.buildParamMap(diagRelationDTO, doctorListItemDTO, doctorListSearchSuppor);
        String doctorButtonUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
        log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO doctorId={}", doctorId);

        //处方权标识
        Boolean openRxFlag = Integer.valueOf(1).equals(doctorListItemDTO.getOperationalOpenRxStatus());
        log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO doctorId={}-openRxFlag={}", doctorId, openRxFlag);

        //根据报道状态做处理，diagId不准
        boolean haveRelationFlag = null != diagRelationDTO && ReportStatusEnum.REPORT_STATUS_3.getCode().equals(diagRelationDTO.getReportStatus());
        log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO doctorId={}-haveRelationFlag={}", doctorId, haveRelationFlag);
        DoctorButtonInfoDTO doctorButtonInfoDTO = new DoctorButtonInfoDTO();
        log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO doctorId={}-openFlag={}", doctorId, openFlag);
        if (openFlag && !haveRelationFlag) {
            log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO  doctorId={}：开通服务-无医患关系", doctorId);
            doctorButtonInfoDTO.setDoctorButtonCode(DoctorButtonEnum.BUTTON_ENUM_1.getDoctorButtonCode());
            doctorButtonInfoDTO.setDoctorButtonName(DoctorButtonEnum.BUTTON_ENUM_1.getDoctorButtonName());
            doctorButtonInfoDTO.setDoctorButtonDesc("");
            String buttonTip = this.getButtonTip(alreadyLinkedDoctorSet, doctorDiagRelationMap, doctorFollowUpPackageMap, doctorRightPackageMap, doctorListItemDTO);
            doctorButtonInfoDTO.setDoctorButtonTip(buttonTip);
            String doctorCardUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_6.getId());
            doctorButtonInfoDTO.setDoctorButtonUrl(doctorCardUrl);
            doctorButtonInfoDTO.setDoctorCardUrl(doctorCardUrl);
        } else if (openFlag && haveRelationFlag) {
            log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO  doctorId={}：开通服务-有医患关系", doctorId);
            doctorButtonInfoDTO.setDoctorButtonCode(DoctorButtonEnum.BUTTON_ENUM_1.getDoctorButtonCode());
            doctorButtonInfoDTO.setDoctorButtonName(DoctorButtonEnum.BUTTON_ENUM_1.getDoctorButtonName());
            //doctorButtonInfoDTO.setDoctorButtonDesc("加入后可免费向医生咨询");
            String buttonTip = this.getButtonTip(alreadyLinkedDoctorSet, doctorDiagRelationMap, doctorFollowUpPackageMap, doctorRightPackageMap, doctorListItemDTO);
            doctorButtonInfoDTO.setDoctorButtonTip(buttonTip);
            doctorButtonInfoDTO.setDoctorButtonUrl(doctorButtonUrl);
            String doctorCardUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_15.getId());
            doctorButtonInfoDTO.setDoctorCardUrl(doctorCardUrl);
        } else if (!openFlag && !haveRelationFlag) {
            log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO  doctorId={}：未开通服务-无医患关系", doctorId);
            doctorButtonInfoDTO.setDoctorButtonCode(DoctorButtonEnum.BUTTON_ENUM_2.getDoctorButtonCode());
            doctorButtonInfoDTO.setDoctorButtonName(DoctorButtonEnum.BUTTON_ENUM_2.getDoctorButtonName());
            doctorButtonInfoDTO.setDoctorButtonDesc("加入后可免费向医生咨询");
            String buttonTip = this.getButtonTip(alreadyLinkedDoctorSet, doctorDiagRelationMap, doctorFollowUpPackageMap, doctorRightPackageMap, doctorListItemDTO);
            doctorButtonInfoDTO.setDoctorButtonTip(buttonTip);
            String doctorCardUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_6.getId());
            doctorButtonInfoDTO.setDoctorButtonUrl(doctorCardUrl);
            doctorButtonInfoDTO.setDoctorCardUrl(doctorCardUrl);
        } else if (!openFlag && haveRelationFlag) {
            log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO  doctorId={}：未开通服务-有医患关系", doctorId);
            doctorButtonInfoDTO.setDoctorButtonCode(DoctorButtonEnum.BUTTON_ENUM_2.getDoctorButtonCode());
            doctorButtonInfoDTO.setDoctorButtonName(DoctorButtonEnum.BUTTON_ENUM_2.getDoctorButtonName());
            doctorButtonInfoDTO.setDoctorButtonDesc("");
            String buttonTip = this.getButtonTip(alreadyLinkedDoctorSet, doctorDiagRelationMap, doctorFollowUpPackageMap, doctorRightPackageMap, doctorListItemDTO);
            doctorButtonInfoDTO.setDoctorButtonTip(buttonTip);
            paramMap.put("businessSource", DiagAfterBusinessSourceEnum.ASK_DOCTOR.getType());
            doctorButtonUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
            doctorButtonInfoDTO.setDoctorButtonUrl(doctorButtonUrl);
            String doctorCardUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_15.getId());
            doctorButtonInfoDTO.setDoctorCardUrl(doctorCardUrl);
        }
        return doctorButtonInfoDTO;
    }

    /**
     * 封装信息:去购药医生按钮
     */
    private DoctorButtonInfoDTO buildDoctorButtonInfoDTOV2(Boolean openFlag, Set<String> alreadyLinkedDoctorSet,
                                                           Map<Long, DiagRelationDTO> doctorDiagRelationMap,
                                                           DoctorListSearchSupportDTO doctorListSearchSuppor,
                                                           Map<Long, Integer> doctorFollowUpPackageMap,
                                                           Map<Long, Boolean> doctorRightPackageMap,
                                                           DoctorListItemDTO doctorListItemDTO) {
        log.info("DiagAfterScanFollowDoctorsButtonUnitImplV2 -> buildDoctorButtonInfoDTO start");
        //医患关系
        Long doctorId = doctorListItemDTO.getDoctorId();
        DiagRelationDTO diagRelationDTO = doctorDiagRelationMap.get(doctorId);
        Map<String, Object> paramMap = this.buildParamMap(diagRelationDTO, doctorListItemDTO, doctorListSearchSuppor);
        // 命中新实验走新逻辑，此时需要将businessSource替换为去购药的businessSource，因为在后置中转页获取真实链接的接口中处理了去购药的逻辑
        paramMap.put("businessSource", DiagAfterBusinessSourceEnum.MEDICAL_RECORD_AUDIT.getType());
        String doctorButtonUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
        log.info("DiagAfterScanFollowDoctorsButtonUnitImplV2 -> buildDoctorButtonInfoDTO doctorId={}", doctorId);

        //处方权标识
        Boolean openRxFlag = Integer.valueOf(1).equals(doctorListItemDTO.getOperationalOpenRxStatus());
        log.info("DiagAfterScanFollowDoctorsButtonUnitImplV2 -> buildDoctorButtonInfoDTO doctorId={}-openRxFlag={}", doctorId, openRxFlag);

        DoctorButtonInfoDTO doctorButtonInfoDTO = new DoctorButtonInfoDTO();
        log.info("DiagAfterScanFollowDoctorsButtonUnitImplV2 -> buildDoctorButtonInfoDTO doctorId={}-openFlag={}，diagRelationDTO={}",
                doctorId, openFlag,JsonUtil.toJSONString(diagRelationDTO));
        String reportStatusPicUrl = "";
        if ( !ReportStatusEnum.REPORT_STATUS_3.getCode().equals(diagRelationDTO.getReportStatus())
                && Objects.isNull(diagRelationDTO.getDoctorAuditStatus()) && Objects.isNull(diagRelationDTO.getOperatorAuditStatus())) {
            // 2.1 扫码未提交资料：doctorAuditStatus == null && operatorAuditStatus == null，卡片和按钮都返回诊室页
            //已扫码，未提交资料
            log.info("DiagAfterScanFollowDoctorsButtonUnitImplV2 -> buildDoctorButtonInfoDTO  doctorId={}：开通服务-无医患关系", doctorId);
            doctorButtonInfoDTO.setDoctorButtonCode(DoctorButtonEnum.BUTTON_ENUM_1.getDoctorButtonCode());
            doctorButtonInfoDTO.setDoctorButtonName(DoctorButtonEnum.BUTTON_ENUM_1.getDoctorButtonName());
            doctorButtonInfoDTO.setDoctorButtonDesc("");
            String buttonTip = this.getButtonTip(alreadyLinkedDoctorSet, doctorDiagRelationMap, doctorFollowUpPackageMap, doctorRightPackageMap, doctorListItemDTO);
            doctorButtonInfoDTO.setDoctorButtonTip(buttonTip);
            String doctorCardUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_6.getId());
            doctorButtonInfoDTO.setDoctorButtonUrl(doctorCardUrl);
            doctorButtonInfoDTO.setDoctorCardUrl(doctorCardUrl);
            reportStatusPicUrl = ConfigConstants.AFTER_DIAG_REPORT_STATUS_PIC_URL_UNSUBMIT;
        }else {
            if (Objects.equals(MedicalRecordExamineStatusEnum.Patient_Submit.getExamineDoctorStatus(), diagRelationDTO.getDoctorAuditStatus())
                    && Objects.equals(MedicalRecordExamineStatusEnum.Patient_Submit.getExamineDoctorStatus(), diagRelationDTO.getOperatorAuditStatus())) {
                log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO  doctorId={}：已扫提交资料，待审核", doctorId);
                //已扫提交资料，待审核.(待审核) 医生未接收and运营未审核
                doctorButtonInfoDTO.setDoctorButtonCode(DoctorButtonEnum.BUTTON_ENUM_3.getDoctorButtonCode());
                doctorButtonInfoDTO.setDoctorButtonName(DoctorButtonEnum.BUTTON_ENUM_3.getDoctorButtonName());
                doctorButtonInfoDTO.setDoctorButtonDesc("");
                String doctorCardUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
                doctorButtonInfoDTO.setDoctorButtonUrl(doctorCardUrl);
                doctorButtonInfoDTO.setDoctorCardUrl(doctorCardUrl);
                reportStatusPicUrl = ConfigConstants.AFTER_DIAG_REPORT_STATUS_PIC_URL_WAIT_AUDIT;

            } else if (Objects.equals(diagRelationDTO.getDoctorAuditStatus(), MedicalRecordExamineStatusEnum.Doctor_Reject.getExamineDoctorStatus()) || Objects.equals(diagRelationDTO.getOperatorAuditStatus(), MedicalRecordExamineStatusEnum.Operate_Reject.getExamineOperateStatus())
                    && Objects.equals(diagRelationDTO.getDoctorAuditStatus(), MedicalRecordExamineStatusEnum.Operate_Reject.getExamineDoctorStatus()) )
            {
                log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO  doctorId={}：已扫提交资料，被驳回", doctorId);
                //已扫提交资料，
                //(被驳回)
                //医生未接收and(运营审核驳回 or医生拒收)
                //已扫提交资料，待审核.(待审核) 医生未接收and运营未审核
                doctorButtonInfoDTO.setDoctorButtonCode(DoctorButtonEnum.BUTTON_ENUM_4.getDoctorButtonCode());
                doctorButtonInfoDTO.setDoctorButtonName(DoctorButtonEnum.BUTTON_ENUM_4.getDoctorButtonName());
                doctorButtonInfoDTO.setDoctorButtonDesc("");
                String doctorCardUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
                doctorButtonInfoDTO.setDoctorButtonUrl(doctorCardUrl);
                doctorButtonInfoDTO.setDoctorCardUrl(doctorCardUrl);
                reportStatusPicUrl = ConfigConstants.AFTER_DIAG_REPORT_STATUS_PIC_URL_REJECT;
            }else  {
                log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO  doctorId={}：已建立关系", doctorId);
                //已建立关系
                //(已有10001)
                //医生接收或者运营审核通过后，有10001单时，就不显示角标
                doctorButtonInfoDTO.setDoctorButtonCode(DoctorButtonEnum.BUTTON_ENUM_1.getDoctorButtonCode());
                doctorButtonInfoDTO.setDoctorButtonName(DoctorButtonEnum.BUTTON_ENUM_1.getDoctorButtonName());
                doctorButtonInfoDTO.setDoctorButtonDesc("");
                String buttonTip = this.getButtonTipV2(alreadyLinkedDoctorSet, doctorDiagRelationMap, doctorFollowUpPackageMap, doctorRightPackageMap, doctorListItemDTO);
                doctorButtonInfoDTO.setDoctorButtonTip(buttonTip);
                String doctorCardUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_15.getId());
                doctorButtonInfoDTO.setDoctorCardUrl(doctorCardUrl);
                String buttonUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
                if (openFlag && StringUtils.isBlank(buttonTip)) {
                    paramMap.put("businessSource", DiagAfterBusinessSourceEnum.PRESCRIPTION_CLINIC.getType());
                    buttonUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_13.getId());
                }
                doctorButtonInfoDTO.setDoctorButtonUrl(buttonUrl);

                //走这里说明已经有报到关系了，开始判断私人医生的服务
                String privateSkipUrl = getPrivateSkipUrl(doctorDiagRelationMap, doctorListItemDTO);
                if(StringUtil.isNotEmpty(privateSkipUrl)){
                    doctorButtonInfoDTO.setDoctorButtonUrl(privateSkipUrl);
                    doctorButtonInfoDTO.setDoctorCardUrl(privateSkipUrl);
                }

            }
        }
        doctorListItemDTO.setReportStatusPicUrl(reportStatusPicUrl);
        return doctorButtonInfoDTO;
    }

    /**
     * 获取建立报到关系的私人医生订单跳转地址
     * @return
     */
    private String getPrivateSkipUrl(Map<Long, DiagRelationDTO> doctorDiagRelationMap,DoctorListItemDTO doctorListItemDTO){
        try{
            DiagRelationDTO diagRelationDTO = doctorDiagRelationMap.get(doctorListItemDTO.getDoctorId());
            List<IntHosPatientInfoDTO> intHosPatientInfoDTOS = patientHealthRecordRpc.getPatientInfoList(diagRelationDTO.getUserPin());
            if(CollectionUtil.isEmpty(intHosPatientInfoDTOS)){
                return null;
            }
            Set<Long> patientIds = intHosPatientInfoDTOS.stream()
                    .map(IntHosPatientInfoDTO::getPatientId)
                    .collect(Collectors.toSet());


            MemberInfoQueryDTO memberInfoQueryDTO = new MemberInfoQueryDTO();
            memberInfoQueryDTO.setQueryType(3);
            memberInfoQueryDTO.setPatientPin(diagRelationDTO.getUserPin());
            memberInfoQueryDTO.setDoctorId(doctorListItemDTO.getDoctorId());
            memberInfoQueryDTO.setMemberTypeList(Lists.newArrayList(2,4));

            List<MemberInfoDTO> memberInfoDTOS = memberInfoExportRpc.queryMultiDimensionByCondition(memberInfoQueryDTO);


            //过滤得到进行中的私人医生订单
            Date date = new Date();
            List<MemberInfoDTO> inDiagMemberOpt = memberInfoDTOS.stream()
                    .filter(memberInfoDTO -> memberInfoDTO.getMemberStartTime().getTime() <= date.getTime()
                            && memberInfoDTO.getMemberEndTime().getTime() >= date.getTime() && patientIds.contains(memberInfoDTO.getPatientId())).collect(Collectors.toList());

            if( CollectionUtil.isEmpty(inDiagMemberOpt) ){
                return null;
            }
            String skipUrl;
            if( Objects.equals(1,inDiagMemberOpt.size()) ){
                Map<String, Object> paramMap = Maps.newHashMap();
                MemberInfoDTO firstMember = inDiagMemberOpt.get(0);
                paramMap.put("diagId", firstMember.getDiagId());
                skipUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_14.getId());
                log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO SKIP_URL_14={}", skipUrl);
            }else{
                Map<String, Object> paramMap = Maps.newHashMap();
                skipUrl = afterPreDiagorderService.getSkipUrl(paramMap, DiagAfterSkipUrlEnum.SKIP_URL_19.getId());
                log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO SKIP_URL_19={}", skipUrl);
            }
            return skipUrl;
        }catch (Throwable t){
            log.error("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildDoctorButtonInfoDTO e:", t);
            return null;
        }
    }

    /**
     * 封装方法:组装链接入参
     */
    private Map<String, Object> buildParamMap(DiagRelationDTO diagRelationDTO, DoctorListItemDTO doctorListItemDTO, DoctorListSearchSupportDTO doctorListSearchSuppor) {
        String tenantType = (String) doctorListSearchSuppor.getParamContext().get("tenantType");
        String appId = (String) doctorListSearchSuppor.getParamContext().get("appId");
        String openId = (String) doctorListSearchSuppor.getParamContext().get("openId");
        String businessSource = (String) doctorListSearchSuppor.getParamContext().get("businessSource");
        String hy_entry = (String) doctorListSearchSuppor.getParamContext().get("hy_entry");
        Long doctorId = doctorListItemDTO.getDoctorId();
        Long patientId = diagRelationDTO.getPatientId();
        String userPin1 = diagRelationDTO.getUserPin();
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("businessSource", businessSource);
        paramMap.put("tenantType", tenantType);
        paramMap.put("doctorId", doctorId);
        paramMap.put("patientId", patientId);
        paramMap.put("userPin", userPin1);
        //使用登录时的appId和openId
        paramMap.put("appId", appId);
        paramMap.put("openId", openId);
        paramMap.put("hy_entry", hy_entry);
        return paramMap;
    }

    /**
     * 封装方法:获取按钮提示信息
     */
    private String getButtonTip(Set<String> alreadyLinkedDoctorSet, Map<Long, DiagRelationDTO> doctorDiagRelationMap, Map<Long, Integer> doctorFollowUpPackageMap, Map<Long, Boolean> doctorRightPackageMap, DoctorListItemDTO doctorListItemDTO) {
        String tip = "";
        Long doctorId = doctorListItemDTO.getDoctorId();
        DiagRelationDTO diagRelationDTO = doctorDiagRelationMap.get(doctorId);
        String doctorPin = diagRelationDTO.getDoctorPin();
        if (alreadyLinkedDoctorSet.contains(doctorPin)) {
            Integer followUpPackage = doctorFollowUpPackageMap.get(doctorId);
            if (followUpPackage != null && followUpPackage > 0) {
                if (followUpPackage == 9999) {
                    tip = "不限次咨询";
                } else {
                    tip = "剩余" + followUpPackage + "轮次";
                }
            }
        } else {
            //医生若设置报到成功赠送追问包，则展示此标签
            Boolean doctorHasRightPackage = doctorRightPackageMap.get(doctorId);
            if (doctorHasRightPackage != null && doctorHasRightPackage) {
                tip = "免费咨询";
            }
        }
        return tip;
    }

    /**
     * 封装方法:获取按钮提示信息
     */
    private String getButtonTipV2(Set<String> alreadyLinkedDoctorSet, Map<Long, DiagRelationDTO> doctorDiagRelationMap, Map<Long, Integer> doctorFollowUpPackageMap, Map<Long, Boolean> doctorRightPackageMap, DoctorListItemDTO doctorListItemDTO) {
        String tip = "";
        Long doctorId = doctorListItemDTO.getDoctorId();
        DiagRelationDTO diagRelationDTO = doctorDiagRelationMap.get(doctorId);
        String doctorPin = diagRelationDTO.getDoctorPin();
        if (alreadyLinkedDoctorSet.contains(doctorPin)) {
            Integer followUpPackage = doctorFollowUpPackageMap.get(doctorId);
            if (followUpPackage != null && followUpPackage > 0) {
                if (followUpPackage == 9999) {
                    tip = "不限次咨询";
                } else {
                    tip = "剩余" + followUpPackage + "轮次";
                }
            }
        } else {
            tip ="";
        }
        return tip;
    }

    /**
     * 判断是否有设置追问包
     *
     * @param doctorDiagRelationMap
     * @return
     */
    private Map<Long, Boolean> doctorRightPackageMap(Set<String> alreadyLinkedDoctorSet, Map<Long, DiagRelationDTO> doctorDiagRelationMap) {
        try {
            ConcurrentHashMap<Long, Boolean> doctorRightPackageMap = new ConcurrentHashMap<>();

            List<Future<Void>> futures = new ArrayList<>();
            for (Map.Entry<Long, DiagRelationDTO> entry : doctorDiagRelationMap.entrySet()) {
                DiagRelationDTO value = entry.getValue();
                String doctorPin = value.getDoctorPin();
                Long doctorId = value.getDoctorId();

                //alreadyLinkedDoctorSet 是已经签到的,不关心医生是否设置追问包,所以就跳过查询
                if (alreadyLinkedDoctorSet.contains(doctorPin)) {
                    continue;
                }

                CompletableFuture<Void> booleanCompletableFuture = CompletableFuture.runAsync(LogIdTtlRunable.get(() -> {
                    Integer rights = doctorRightsRpc.getRights(doctorPin);
                    boolean hasRightPackage = rights != null && rights > 0;
                    doctorRightPackageMap.put(doctorId, hasRightPackage);
                }), executorService);
                futures.add(booleanCompletableFuture);
            }

            futures.forEach(o -> {
                try {
                    o.get(2, TimeUnit.SECONDS);
                } catch (Exception e) {
                    logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->doctorRightPackageMap|", e);
                }
            });
            return doctorRightPackageMap;
        } catch (Exception e) {
            logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->doctorRightPackageMap|error", e);
            return Collections.emptyMap();
        }
    }


    /**
     * 获得医生的追问包次数
     * <p>
     * 只有绑定关系的才会使用追问包次数
     *
     * @param doctorDiagRelationMap
     * @return
     */
    private Map<Long, Integer> getDoctorFollowUpPackageMap(String userPin, Map<Long, DiagRelationDTO> doctorDiagRelationMap) {
        try {
            Set<DiagRelationDTO> collect = null;
            //没登录时
            if (StringUtils.isBlank(userPin)) {
                collect = doctorDiagRelationMap.values().stream()
                        .filter(o -> DiagTypeEnum.AFTER_IMAGE_TEXT.getId().equals(o.getDiagType()))
                        .filter(o -> Objects.nonNull(o.getPatientId()))
                        .collect(Collectors.toSet());
            } else {
                //已经登录,只关心登录后的信息
                collect = doctorDiagRelationMap.values().stream()
                        .filter(o -> StringUtils.equals(o.getUserPin(), userPin))
                        .filter(o -> DiagTypeEnum.AFTER_IMAGE_TEXT.getId().equals(o.getDiagType()))
                        .filter(o -> Objects.nonNull(o.getPatientId()))
                        .collect(Collectors.toSet());
            }


            List<DoctorPinPatientIdParam> diagRelationDTOS = new ArrayList<>();
            for (DiagRelationDTO diagRelationDTO : collect) {
                DoctorPinPatientIdParam patientIdParam = new DoctorPinPatientIdParam();
                patientIdParam.setPatientId(diagRelationDTO.getPatientId());
                patientIdParam.setDoctorPin(diagRelationDTO.getDoctorPin());
                patientIdParam.setTenantType(diagRelationDTO.getTenantType());
                diagRelationDTOS.add(patientIdParam);
            }
            if (CollectionUtils.isEmpty(diagRelationDTOS)) {
                logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->getDoctorFollowUpPackageMap|userPin:{},doctorDiagRelationMap:{}", userPin, JsonUtil.toJSONString(doctorDiagRelationMap));
                return Collections.EMPTY_MAP;
            }

            List<PatientRelationBaseDTO> batchRelation = this.batchRelation(diagRelationDTOS);
            if (CollectionUtils.isEmpty(batchRelation)) {
                logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->getDoctorFollowUpPackageMap|医生最新问诊单为空.不进行后续处理");
                return Collections.EMPTY_MAP;
            }
            List<Long> diagIds = batchRelation.stream().map(PatientRelationBaseDTO::getDiagId).collect(Collectors.toList());
            //批量查询订单信息,获得sid
            List<Map<String, Object>> maps = diagDetailInfoRpc.queryDiagInfoListByDiagIds(diagIds);
            if (CollectionUtils.isEmpty(maps)) {
                logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->getDoctorFollowUpPackageMap|返回订单信息为空,diagIds:{}", diagIds);
                return Collections.EMPTY_MAP;
            }

            Map<Long, String> sidMap = new HashMap<>();
            for (Map<String, Object> objectMap : maps) {
                Long diagId = NumberUtils.toLong(Objects.toString(objectMap.get("platformDiagId")));
                //通过sid查询追问包次数,优先使用gid, 然后使用sid
                String sessionId = null;

                if (Objects.nonNull(objectMap.get("innerBusinessData"))) {
                    JSONObject jsonObject = JsonUtil.parseObject(String.valueOf(objectMap.get("innerBusinessData")));
                    // 以gid为准
                    if (Objects.nonNull(jsonObject) && Objects.nonNull(jsonObject.get("gid"))) {
                        sessionId = jsonObject.get("gid").toString();
                    } else if (Objects.nonNull(jsonObject) && Objects.nonNull(jsonObject.get("sid"))) {
                        sessionId = jsonObject.get("sid").toString();
                    }
                }
                if (Objects.isNull(sessionId)) {
                    continue;
                }
                sidMap.put(diagId, sessionId);
            }

            Map<String, PatientRelationBaseDTO> patientRelationBaseDTOMap = new HashMap<>();
            for (PatientRelationBaseDTO patientRelationBaseDTO : batchRelation) {
                //TOD  增加租户
                String key = StringUtils.joinWith("_", patientRelationBaseDTO.getTenantType(), patientRelationBaseDTO.getPatientId(), patientRelationBaseDTO.getDoctorPin());
                patientRelationBaseDTOMap.put(key, patientRelationBaseDTO);
            }


            ConcurrentHashMap<Long, Integer> doctorFollowUpPackMap = new ConcurrentHashMap<>();
            List<Future<Void>> futures = new ArrayList<>();

            for (DiagRelationDTO diagRelationDTO : collect) {
                String key = StringUtils.joinWith("_", diagRelationDTO.getTenantType(), diagRelationDTO.getPatientId(), diagRelationDTO.getDoctorPin());
                PatientRelationBaseDTO patientRelationBaseDTO = patientRelationBaseDTOMap.get(key);
                if (patientRelationBaseDTO == null) {
                    continue;
                }
                String sid = sidMap.get(patientRelationBaseDTO.getDiagId());
                if (StringUtils.isBlank(sid)) {
                    logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->getDoctorFollowUpPackageMap|未获得sid.tenantType:{},patientId:{},doctorPin:{}", diagRelationDTO.getTenantType(), diagRelationDTO.getPatientId(), diagRelationDTO.getDoctorPin());
                    continue;
                }

                CompletableFuture<Void> rightsPackageFuture = CompletableFuture.runAsync(LogIdTtlRunable.get(() -> {
                    RightsPackageDTO rightsPackageDTO = new RightsPackageDTO();
                    rightsPackageDTO.setSid(sid);
                    rightsPackageDTO.setTenantType(diagRelationDTO.getTenantType());
                    FollowUpPackageDTO followUpPackageRestInfo = rightsPackageExportRpc.getFollowUpPackageRestInfo(rightsPackageDTO);
                    if (followUpPackageRestInfo != null) {
                        Integer followUpPackageNum = followUpPackageRestInfo.getFollowUpPackageNum();
                        if (followUpPackageNum != null && followUpPackageNum > 0) {
                            doctorFollowUpPackMap.put(diagRelationDTO.getDoctorId(), followUpPackageNum);
                        }
                    }
                }), executorService);
                futures.add(rightsPackageFuture);
            }

            futures.forEach(o -> {
                try {
                    o.get(2, TimeUnit.SECONDS);
                } catch (Exception e) {
                    logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->doctorRightPackageMap|", e);
                }
            });
            return doctorFollowUpPackMap;
        } catch (Exception e) {
            logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->getDoctorFollowUpPackageMap|error", e);
            return Collections.emptyMap();
        }
    }

    /**
     * 批量
     *
     * @param diagRelationDTOS
     * @return
     */
    private List<PatientRelationBaseDTO> batchRelation(List<DoctorPinPatientIdParam> diagRelationDTOS) {
        List<PatientRelationBaseDTO> batchRelations = new ArrayList<>();
        if (diagRelationDTOS.size() > 50) {
            List<List<DoctorPinPatientIdParam>> partitions = Lists.partition(diagRelationDTOS, 50);
            for (List<DoctorPinPatientIdParam> partition : partitions) {
                List<PatientRelationBaseDTO> batchRelation = imMessageExportRpc.getBatchRelation(partition);

                if (CollectionUtils.isEmpty(batchRelation)) {
                    continue;
                }
                batchRelations.addAll(batchRelation);
            }
        } else {
            batchRelations = imMessageExportRpc.getBatchRelation(diagRelationDTOS);
        }
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->batchRelation|batchRelations:{}", JsonUtil.toJSONString(batchRelations));
        return batchRelations;
    }


    /**
     * 已经签到的医生集合
     * <p>
     * userPin 为空, 说明没有登录,可以返回所有医生数据
     * userPin 不为空, 已经登录,该接口只能返回和userPin相关的数据
     *
     * @param userPin
     * @param doctorDiagRelationMap
     * @return
     */
    private Set<String> alreadyLinkedDoctorSet(String userPin, Map<Long, DiagRelationDTO> doctorDiagRelationMap) {
        Set<String> alreadyLinkedDoctorSet = null;
        if (StringUtils.isBlank(userPin)) {
            alreadyLinkedDoctorSet = doctorDiagRelationMap.values().stream()
                    .filter(o -> DiagTypeEnum.AFTER_IMAGE_TEXT.getId().equals(o.getDiagType()))
                    .map(DiagRelationDTO::getDoctorPin)
                    .collect(Collectors.toSet());
        } else {
            alreadyLinkedDoctorSet = doctorDiagRelationMap.values().stream()
                    .filter(o -> org.apache.commons.lang3.StringUtils.equals(o.getUserPin(), userPin))
                    .filter(o -> DiagTypeEnum.AFTER_IMAGE_TEXT.getId().equals(o.getDiagType()))
                    .map(DiagRelationDTO::getDoctorPin)
                    .collect(Collectors.toSet());
        }
        logger.info("DiagAfterScanFollowDoctorsButtonUnitImpl->alreadyFollowDoctorSet|获得已经关注的医生pin:{}", JsonUtil.toJSONString(alreadyLinkedDoctorSet));
        return alreadyLinkedDoctorSet;
    }


    /**
     * 封装方法；异步获取医生开通开药问诊
     */
    private Map<Long, Boolean> buildOpenFlagMap(String patientPin, List<Long> doctorIdList) {
        if (CollectionUtil.isEmpty(doctorIdList)) {
            log.info("DiagAfterScanFollowDoctorsButtonUnitImpl -> buildOpenFlagMap patientPin={},doctorIdList为空", patientPin);
            return Collections.emptyMap();
        }
        Map<Long, Boolean> openFlagMap = afterPreDiagorderService.batchJudgePrescriptionClinicService(patientPin, doctorIdList);
        return openFlagMap;
    }
}
