package com.jd.newnethp.diag.front.center.service.patient.beneficial.impl;

import com.jd.health.management.platform.employee.export.dto.EquityCategoryDoctorDTO;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.domain.DoctorAllInfo;
import com.jd.newnethp.diag.front.center.common.enums.BusinessModeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeTransformationEnum;
import com.jd.newnethp.diag.front.center.common.enums.DoctorJobType;
import com.jd.newnethp.diag.front.center.common.enums.VirtualDoctorEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.beneficial.BeneficialDoctorDTO;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.message.NethpDiagInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.beneficial.BeneficialService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemRecordServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.*;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 请填写类的描述
 *
 * @author wufeifan5
 * @date 2022-08-10 10:16
 */
@Slf4j
@Service
public class BeneficialServiceImpl implements BeneficialService {

    @Autowired
    private NethpDiagInfoExportServiceRpc nethpDiagInfoExportServiceRpc;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;
    @Autowired
    private RightItemRecordServiceRpc rightItemRecordServiceRpc;
    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 根据权益id查询医生信息
     * @param beneficialId 权益id
     * @param userPin 登录pin 白名单使用
     * @return
     */
    @Override
    public BeneficialDoctorDTO queryDiagDoctorInfoByBeneficialId(Long beneficialId, String userPin) {
        BeneficialDoctorDTO beneficialDoctorDTO = null;
        PageABTestDTO dto=new PageABTestDTO();
        dto.setPageName(GrayscaleConstants.BENEFICIAL_DOCTOR_PROCESS_SWITCH);
        dto.setPin(userPin==null?GrayscaleConstants.DEFAULT_NULL_PIN:userPin);
        dto.setBoolDefaultValue(true);
        //根据试金石灰度切量
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(dto);
        if (!pageTouchstoneResult.getGrayscaleResultBool()){
            log.info("invoke nethpDiagInfoExportServiceRpc.queryDiagDoctorInfoByBeneficialId");
            //查询患者中心
            beneficialDoctorDTO = nethpDiagInfoExportServiceRpc.queryDiagDoctorInfoByBeneficialId(userPin,beneficialId);
            if (Objects.isNull(beneficialDoctorDTO)){
                throw BusinessException.asBusinessException(AppBusinessErrorCode.BENEFICIAL_DETAIL_ERROR);
            }
            return beneficialDoctorDTO;
        }
        //查询新流程
        UserBeneficialDTO userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(userPin, beneficialId);
        //校验权益信息
        checkUserBeneficial(userBeneficialDTO);
        //查询权益绑定医生
        List<EquityCategoryDoctorDTO> itemDoctorInfo = rightItemRecordServiceRpc.getItemDoctorInfo(beneficialId);
        EquityCategoryDoctorDTO equityCategoryDoctorDTO = checkAndGetEquityCategoryDoctorDTO(itemDoctorInfo,userBeneficialDTO);
        //查询医生信息
        DoctorInfoDetailClientDTO doctorInfoDetail = doctorSearchRpc.queryDoctorInfoByDocId(buildDoctorDetailClientParam(equityCategoryDoctorDTO));
        //查询虚拟医生
        DoctorAllInfo doctorAllInfo = getVirtualDoctorByScene(VirtualDoctorEnum.RIGHTS_ONLINE.getId(),
                ServiceTypeEnum.IMAGE_TEXT.getId(),
                BusinessTypeEnum.RIGHTS.getType(),
                DiagSubmitSceneEnum.IMAGE_TEXT_basic.getMainDataCode());
        //构建权益医生信息
        beneficialDoctorDTO = buildBeneficialDoctor(equityCategoryDoctorDTO,doctorInfoDetail,doctorAllInfo);

        return beneficialDoctorDTO;
    }

    /**
     * 查询虚拟医生
     * @param virtualDoctorId
     * @param serviceType
     * @param businessType
     * @param sceneCode
     * @return
     */
    private DoctorAllInfo getVirtualDoctorByScene(Integer virtualDoctorId, Integer serviceType, Integer businessType, String sceneCode) {
        //查询虚拟医生信息
        DoctorDiagDTO virtualDoctor = doctorInfoForSearchExportServiceRpc.getVirtualDoctor(virtualDoctorId);
        //校验虚拟医生信息
        checkVirtualDoctor(virtualDoctor);
        //找到对应的服务
        DoctorSKUDTO finalSkuInfo = this.getDoctorServiceBySceneCode(serviceType, businessType, sceneCode, virtualDoctor.getSkus());
        //判断虚拟医生服务是否存在
        if (finalSkuInfo == null || finalSkuInfo.getSkuId() == null) {
            log.info("DoctorInfoServiceImpl->getVirtualDoctorByScene->虚拟医生不存在本服务!");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SUBMIT_ORDER_VIRTUAL_DOCTOR_NOT_HAVE_SERVICE);
        }
        DoctorAllInfo doctorAllInfo = new DoctorAllInfo();
        doctorAllInfo.setDoctorDiagDTO(virtualDoctor);
        doctorAllInfo.setDoctorSKUDTO(finalSkuInfo);
        return doctorAllInfo;
    }

    /**
     * 获取在某个场景下的医生服务-精确到场景级别
     *
     * @param serviceType  服务类型
     * @param businessType 业务类型
     * @param doctorSkus   医生服务集合
     * @param scene        场景
     * @return 某个医生服务
     */
    private DoctorSKUDTO getDoctorServiceBySceneCode(Integer serviceType, Integer businessType, String scene, List<DoctorSKUDTO> doctorSkus) {
        for (DoctorSKUDTO doctorSKUDTO : doctorSkus) {
            if (this.isThatServiceBySceneCode(serviceType, businessType, scene, doctorSKUDTO)) {
                return doctorSKUDTO;
            }
        }
        return null;
    }

    /**
     * 检查在该场景下是否有这个服务-精确到场景级别
     *
     * @param serviceType  服务类型
     * @param businessType 业务类型
     * @param doctorSKUDTO 医生服务
     * @param scene        场景
     * @return 是否有
     */
    private boolean isThatServiceBySceneCode(Integer serviceType, Integer businessType, String scene, DoctorSKUDTO doctorSKUDTO) {
        if (StringUtil.isBlank(doctorSKUDTO.getSceneCode())) {
            log.info("DoctorInfoDiagOrderServiceImpl->isThatServiceBySceneCode,场景为空!");
            return false;
        }
        return serviceType.equals(doctorSKUDTO.getServiceTypeId()) && businessType.equals(doctorSKUDTO.getBusinessType()) && scene.equals(doctorSKUDTO.getSceneCode());
    }

    /**
     * 检查虚拟医生信息
     * @param virtualDoctor
     */
    private void checkVirtualDoctor(DoctorDiagDTO virtualDoctor) {
        if (Objects.isNull(virtualDoctor)){
            log.info("DoctorInfoServiceImpl->getVirtualDoctorByScene->未查询到虚拟医生信息!");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.SUBMIT_ORDER_VIRTUAL_DOCTOR_ERROR);
        }
        if (virtualDoctor.getDepartmentId() == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_DEPART_NULL);
        }
        if (virtualDoctor.getSecondDepartId() == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_SECOND_DEPART_NULL);
        }
        if (virtualDoctor.getHospitalId() == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_HOSPITAL_NULL);
        }
        if (virtualDoctor.getDoctorId() == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_ID_NULL);
        }
        if (DoctorJobType.fromType(virtualDoctor.getJobType()) == null) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_JOB_TYPE_ERROR);
        }
        if (CollectionUtil.isEmpty(virtualDoctor.getSkus())) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_SERVICE_NULL);
        }
    }

    /**
     * 构建权益医生信息
     * @param equityCategoryDoctorDTO
     * @param doctorInfoDetail
     * @param doctorAllInfo
     * @return
     */
    private BeneficialDoctorDTO buildBeneficialDoctor(EquityCategoryDoctorDTO equityCategoryDoctorDTO,
            DoctorInfoDetailClientDTO doctorInfoDetail,
            DoctorAllInfo doctorAllInfo) {
        if (Objects.isNull(doctorInfoDetail)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_SERVICE_ERROR);
        }
        BeneficialDoctorDTO beneficialDoctorDTO = new BeneficialDoctorDTO();
        beneficialDoctorDTO.setDoctorId(equityCategoryDoctorDTO.getDoctorId());
        beneficialDoctorDTO.setDiagType(equityCategoryDoctorDTO.getDiagType());
        beneficialDoctorDTO.setDoctorHeadPic(doctorInfoDetail.getDoctorHeadPic());
        beneficialDoctorDTO.setDoctorName(doctorInfoDetail.getDoctorName());
        beneficialDoctorDTO.setSecondDepartId(doctorInfoDetail.getSecondDepartId());
        beneficialDoctorDTO.setSecondDepartName(doctorInfoDetail.getSecondDepartName());
        beneficialDoctorDTO.setVirtualSkuId(doctorAllInfo.getDoctorSKUDTO().getSkuId());

        //判断问诊类型是否存在，不存在抛出权益错误异常
        if (beneficialDoctorDTO.getDiagType() == null) {
            log.error("userBeneficialDTO no diagType");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.BENEFICIAL_DETAIL_ERROR);
        }
        log.info("equityCategoryDoctor no bind skuId");
        /** 2.根据医生真实skuList信息、问诊diagType，获取diagType对应的真实skuId**/
        if(CollectionUtil.isNotEmpty(doctorInfoDetail.getDoctorServiceInfoClientDTO())){
            DiagTypeTransformationEnum diagTypeTransformationEnum=DiagTypeTransformationEnum.fromType(beneficialDoctorDTO.getDiagType());
            for (DoctorServiceInfoClientDTO services : doctorInfoDetail.getDoctorServiceInfoClientDTO()) {
                //如果医生服务与权益绑定服务不同，跳过
                if (Objects.nonNull(equityCategoryDoctorDTO.getSkuId()) && !services.getSkuId().equals(equityCategoryDoctorDTO.getSkuId())){
                    continue;
                }
                if(!DiagOrderConstants.SERVICE_ON_SELL_STATUS.equals(services.getOnSellStatus())){
                    continue;
                }
                if(SceneCodeEnum.overseas.getCode().equals(services.getSceneCode())){
                    continue;
                }
                if(diagTypeTransformationEnum.getServiceType().equals(services.getServiceTypeId()) && diagTypeTransformationEnum.getBusinessType().equals(services.getBusinessTypeId())){
                    if(DiagTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getId().equals(beneficialDoctorDTO.getDiagType())){
                        beneficialDoctorDTO.setTeamId(services.getTeamId());
                        beneficialDoctorDTO.setTeamName(services.getTeamName());
                    }
                    if(DiagTypeEnum.IMAGE_TEXT_COMMON.getId().equals(beneficialDoctorDTO.getDiagType())){
                        if(!"basic".equals(services.getSceneCode())){
                            continue;
                        }
                    }
                    beneficialDoctorDTO.setRealSkuId(services.getSkuId());
                    break;
                }
            }
        }
        //检查医生服务是否存在
        if (Objects.isNull(beneficialDoctorDTO.getRealSkuId())){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.DOCTOR_SERVICE_NULL);
        }
        return beneficialDoctorDTO;
    }


    /**
     * 构建查询医生参数
     * @param equityCategoryDoctorDTO
     * @return
     */
    private DoctorDetailClientParam buildDoctorDetailClientParam(EquityCategoryDoctorDTO equityCategoryDoctorDTO) {
        List<Integer> businessTypeList=new ArrayList<>();
        businessTypeList.add(BusinessTypeEnum.COMMON.getType());
        businessTypeList.add(BusinessTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getType());

        DoctorDetailClientParam clientParam=new DoctorDetailClientParam();
        clientParam.setDoctorId(equityCategoryDoctorDTO.getDoctorId());
        clientParam.setBusinessTypeList(businessTypeList);
        clientParam.setBusinessMode(BusinessModeEnum.PUBLIC_DOMAIN.getCode());
        clientParam.setStatus(-1);
        return clientParam;
    }

    /**
     * 检查获取 医生信息
     * @param equityCategoryDoctors
     * @param userBeneficialDTO
     * @return
     */
    private EquityCategoryDoctorDTO checkAndGetEquityCategoryDoctorDTO(List<EquityCategoryDoctorDTO> equityCategoryDoctors
            ,UserBeneficialDTO userBeneficialDTO) {
        EquityCategoryDoctorDTO equityCategoryDoctorDTO = new EquityCategoryDoctorDTO();
        if (CollectionUtil.isNotEmpty(equityCategoryDoctors)){
            equityCategoryDoctorDTO =  equityCategoryDoctors.get(0);
            if (Objects.isNull(equityCategoryDoctorDTO.getDiagType())) {
                equityCategoryDoctorDTO.setDiagType(userBeneficialDTO.getDiagType());
            }
            return equityCategoryDoctorDTO;
        }
        if (Objects.isNull(userBeneficialDTO.getRelationId())){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.BENEFICIAL_DETAIL_ERROR);
        }
        log.info("use userBeneficialDTO relationId");
        equityCategoryDoctorDTO.setDoctorId(userBeneficialDTO.getRelationId());
        equityCategoryDoctorDTO.setDiagType(userBeneficialDTO.getDiagType());
        return equityCategoryDoctorDTO;
    }

    /**
     * 校验用户权益信息
     * @param userBeneficialDTO
     */
    private void checkUserBeneficial(UserBeneficialDTO userBeneficialDTO) {
        if(Objects.isNull(userBeneficialDTO.getExpiryDate())){
            return;
        }
        Date expiryDate = userBeneficialDTO.getExpiryDate();
        //权益需要校验权益时长是否在生效期内（比当前时间小认为就已经过期）
        if(expiryDate.getTime()-System.currentTimeMillis()<0){
            log.error("OrderRightsServiceImpl->checkBeneficialDetail,权益已过期!，权益时长：{}",expiryDate.getTime());
            throw BusinessException.asBusinessException(AppBusinessErrorCode.BENEFICIAL_DETAIL_ERROR);
        }
    }
}
