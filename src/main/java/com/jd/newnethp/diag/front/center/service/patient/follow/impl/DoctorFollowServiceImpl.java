package com.jd.newnethp.diag.front.center.service.patient.follow.impl;

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorFollowDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorFollowResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.follow.DoctorFollowService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jd.newnethp.diag.review.center.export.dto.DoctorFollowQueryDTO;
import com.jd.newnethp.diag.review.center.export.service.DoctorFollowExport;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.*;
import com.jd.pop.nethp.base.export.dto.standard.ProfessionInfoDTO;
import com.jd.pop.nethp.base.export.enums.ServiceGroupTypeEnum;
import com.jd.pop.nethp.base.export.param.DoctorEsBaseQueryParam;
import com.jd.pop.nethp.base.export.service.DoctorInfoForSearchExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorAffiliationClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorListClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.ServiceGroupDescClientDTO;
import com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生关注服务
 *
 * @author yinqikuo
 * @date 2020-08-14 11:10
 */
@Service
public class DoctorFollowServiceImpl implements DoctorFollowService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 医生关注服务
     */
    @Autowired
    private DoctorFollowExport doctorFollowExport;

    /**
     * 医生信息查询接口
     */
    @Autowired
    private DoctorInfoForSearchExportService doctorInfoForSearchExportService;

    /**
     * 医生列表查询服务
     */
    @Autowired
    private DoctorInfoSearchExportClient doctorInfoSearchExportClient;

    /**
     * ducc配置
     */
    @Resource
    private DuccUtil duccUtil;

    @Autowired
    private HospitalBaseInfoService hospitalBaseInfoService;
    @Autowired
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;

    /**
     * 关注
     *
     * @param doctorFollowDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.follow.impl.DoctorFollowServiceImpl.follow", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean follow(com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO doctorFollowDTO) {
        logger.info("DoctorFollowServiceImpl-->follow,doctorFollowDTO:{}", JsonUtil.toJSONString(doctorFollowDTO));
        Result<Boolean> result = doctorFollowExport.follow(doctorFollowDTO);
        logger.info("DoctorFollowServiceImpl-->follow|result:{}", JsonUtil.toJSONString(result));

        if (null != result && (result.getCode().equals(BusinessErrorCode.SUCCESS.getCode()))) {

            return result.getData();
        }

        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     * 取消关注
     *
     * @param doctorFollowDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.follow.impl.DoctorFollowServiceImpl.unfollow", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean unfollow(com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO doctorFollowDTO) {
        logger.info("DoctorFollowServiceImpl-->unfollow,doctorFollowDTO:{}", JsonUtil.toJSONString(doctorFollowDTO));
        Result<Boolean> result = doctorFollowExport.unfollow(doctorFollowDTO);
        logger.info("DoctorFollowServiceImpl-->unfollow|result:{}", JsonUtil.toJSONString(result));

        if (null != result && (result.getCode().equals(BusinessErrorCode.SUCCESS.getCode()))) {

            return result.getData();
        }

        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     * 获取当前用户已关注医生列表
     *
     * @param doctorFollowQueryDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.follow.impl.DoctorFollowServiceImpl.getFollowListByUserPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorFollowDTO> getFollowListByUserPin(DoctorFollowQueryDTO doctorFollowQueryDTO) {
        logger.info("DoctorFollowServiceImpl-->getFollowListByUserPin,doctorFollowQueryDTO:{}", JsonUtil.toJSONString(doctorFollowQueryDTO));

        Pagination followListByUserPinWithTotalNumber = this.getFollowListByUserPinWithTotalNumber(doctorFollowQueryDTO);
        if(followListByUserPinWithTotalNumber == null || CollectionUtil.isEmpty(followListByUserPinWithTotalNumber.getData())){
            return new ArrayList<>();
        }

        List<DoctorFollowDTO> followList = followListByUserPinWithTotalNumber.getData();
        return followList;
    }
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.follow.impl.DoctorFollowServiceImpl.getFollowListByUserPinWithTotalNumber", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination getFollowListByUserPinWithTotalNumber(DoctorFollowQueryDTO doctorFollowQueryDTO) {
        logger.info("DoctorFollowServiceImpl-->getFollowListByUserPinWithTotalNumber,doctorFollowQueryDTO:{}", JsonUtil.toJSONString(doctorFollowQueryDTO));
        Result<Pagination<com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO>> result = doctorFollowExport.getFollowListByUserPin(doctorFollowQueryDTO);
        logger.info("DoctorFollowServiceImpl-->getFollowListByUserPinWithTotalNumber|result:{}", JsonUtil.toJSONString(result));
        Pagination pagination = new Pagination(doctorFollowQueryDTO.getIndex(),doctorFollowQueryDTO.getPageSize());
        if (null == result || (!result.getCode().equals(BusinessErrorCode.SUCCESS.getCode())) || result.getData() == null) {
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }

        pagination.setTotalCount(result.getData().getTotalCount());
        Pagination<com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO> followListPagination = result.getData();
        if (null == followListPagination || CollectionUtil.isEmpty(followListPagination.getData())) {
            pagination.setData(new ArrayList<>());
            return pagination;
        }

        Set<Long> doctorIdSet = followListPagination.getData().stream().map(com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO::getDoctorId).collect(Collectors.toSet());
        NhpClientInfo clientInfo = RxClientUtil.getNhpClientInfo("getFollowListByUserPin", "");
        DoctorListClientParam param = new DoctorListClientParam();
        param.setDoctorIdSet(doctorIdSet);
        param.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
        param.setPageIndex(1);
        param.setPageSize(100);
        param.setStatus(-1);
        logger.info("BatchDoctorInfoServiceImpl -> getFollowListByUserPinWithTotalNumber param = {}", JsonUtil.toJSONString(param));
        com.jd.medicine.b2c.base.export.domain.JsfResult<Pagination<DoctorInfoClientDTO>> jsfResult = doctorInfoSearchExportClient.queryDoctorInfoList(param, clientInfo);
        logger.info("BatchDoctorInfoServiceImpl -> getFollowListByUserPinWithTotalNumber result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
            logger.error("BatchDoctorInfoServiceImpl -> getFollowListByUserPinWithTotalNumber , 查询医生信息异常!");
            throw new BusinessException(AppBusinessErrorCode.BATCH_QUERY_DOCTOR_ERROR);
        }

        if (jsfResult.getData() == null || CollectionUtil.isEmpty(jsfResult.getData().getData())) {
            pagination.setData(new ArrayList<>());
            return pagination;
        }
        List<DoctorBaseDTO> followListByUserPin = this.filterDoctorInfo(jsfResult.getData().getData());

        // 批量查询医院信息，获取医院简称
        Set<Long> hospitalIdSet = followListByUserPin.stream().map(e -> e.getHospitalId()).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> hospitalDescOneMap = hospitalInfoSearchExportClientRpc.queryHospitalDescOne(hospitalIdSet);

        List<DoctorFollowDTO> followList = new ArrayList<>(followListByUserPin.size());
        followListByUserPin.forEach(item -> {
            DoctorFollowDTO floatWindowDTO = new DoctorFollowDTO();
            BeanUtil.copyProperties(item, floatWindowDTO);

            boolean privateDoctor = false;
            if(CollectionUtil.isNotEmpty(item.getDoctorServiceInfoList())){
                //判断医生是否开通了私人医生服务，1001，1002
                privateDoctor = item.getDoctorServiceInfoList().stream().
                        anyMatch(i -> (ServiceGroupTypeEnum.JD_BASE_FAMILY_DAY30 == ServiceGroupTypeEnum.getByCode(i.getServiceGroupId())) ||
                                (ServiceGroupTypeEnum.JD_BASE_FAMILY_DAY90 == ServiceGroupTypeEnum.getByCode(i.getServiceGroupId())));
            }
            floatWindowDTO.setPrivateDoctor(privateDoctor);
            floatWindowDTO.setHospitalDescOne(hospitalDescOneMap.get(floatWindowDTO.getHospitalId()));
            //设置关注时间
            Date followTime = followListPagination.getData().stream().filter(i -> i.getDoctorId().equals(item.getDocId())).findFirst().get().getFollowTime();
            floatWindowDTO.setFollowTime(followTime);
            //替换医院名称
            hospitalBaseInfoService.replaceHospital(Arrays.asList(floatWindowDTO),Arrays.asList("hospitalName"),
                    String.valueOf(floatWindowDTO.getHospitalId()),floatWindowDTO.getClass());
            followList.add(floatWindowDTO);
        });

        //根据关注时间倒序排列
        followList.sort((o1, o2) -> o2.getFollowTime().compareTo(o1.getFollowTime()));
        pagination.setData(followList);
        return pagination;
    }
    @Override
    public int countDoctorFollow(DoctorFollowQueryDTO doctorFollowQueryDTO) {
        logger.info("DoctorFollowServiceImpl-->countDoctorFollow,doctorFollowQueryDTO:{}", JsonUtil.toJSONString(doctorFollowQueryDTO));
        Result<Pagination<com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO>> result = doctorFollowExport.getFollowListByUserPin(doctorFollowQueryDTO);
        logger.info("DoctorFollowServiceImpl-->countDoctorFollow|result:{}", JsonUtil.toJSONString(result));

        if (null != result && result.getData() != null && result.getCode().equals(BusinessErrorCode.SUCCESS.getCode())) {
            if (!ObjectUtils.isEmpty(result.getData())) {
                return result.getData().getTotalCount();
            }
        }
        return 0;
    }

    /**
     * 关注医生并返回信息
     * @param doctorFollowDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.follow.impl.DoctorFollowServiceImpl.followWithResult", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorFollowResultDTO followWithResult(
            com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO doctorFollowDTO) {
        logger.info("DoctorFollowServiceImpl-->followWithResult,doctorFollowDTO:{}", JsonUtil.toJSONString(doctorFollowDTO));
        Result<com.jd.newnethp.diag.review.center.export.dto.DoctorFollowResultDTO> result = doctorFollowExport.followWithResult(doctorFollowDTO);
        logger.info("DoctorFollowServiceImpl-->followWithResult|result:{}", JsonUtil.toJSONString(result));

        if (null != result && (result.getCode().equals(BusinessErrorCode.SUCCESS.getCode()))) {
            DoctorFollowResultDTO resultDTO = new DoctorFollowResultDTO();
            BeanUtil.copyProperties(result.getData(),resultDTO);
            return resultDTO;
        }

        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     * 查询是否首次关注
     * @param doctorFollowDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.follow.impl.DoctorFollowServiceImpl.isFirstFollowDoctor", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DoctorFollowResultDTO isFirstFollowDoctor(
            com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO doctorFollowDTO) {
        logger.info("DoctorFollowServiceImpl-->isFirstFollowDoctor,doctorFollowDTO:{}", JsonUtil.toJSONString(doctorFollowDTO));
        Result<com.jd.newnethp.diag.review.center.export.dto.DoctorFollowResultDTO> result = doctorFollowExport.isFirstFollowDoctor(doctorFollowDTO);
        logger.info("DoctorFollowServiceImpl-->isFirstFollowDoctor|result:{}", JsonUtil.toJSONString(result));

        if (null != result && (result.getCode().equals(BusinessErrorCode.SUCCESS.getCode()))) {
            DoctorFollowResultDTO resultDTO = new DoctorFollowResultDTO();
            BeanUtil.copyProperties(result.getData(),resultDTO);
            return resultDTO;
        }

        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     * 查询是否已经关注
     * @param doctorFollowDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.follow.impl.DoctorFollowServiceImpl.isFollowed", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean isFollowed(com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO doctorFollowDTO) {
        logger.info("DoctorFollowServiceImpl-->isFollowed,doctorFollowDTO:{}", JsonUtil.toJSONString(doctorFollowDTO));
        Result<Boolean> result = doctorFollowExport.isFollowed(doctorFollowDTO);
        logger.info("DoctorFollowServiceImpl-->isFollowed|result:{}", JsonUtil.toJSONString(result));

        if (null != result && (result.getCode().equals(BusinessErrorCode.SUCCESS.getCode()))) {
            return result.getData();
        }

        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.follow.impl.DoctorFollowServiceImpl.getDoctorFollowUserList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<DoctorFollowDTO> getDoctorFollowUserList(DoctorFollowQueryDTO doctorFollowQueryDTO) {
        Pagination<DoctorFollowDTO> pageFollowList = new Pagination<>(doctorFollowQueryDTO.getIndex(), doctorFollowQueryDTO.getPageSize());
        logger.info("DoctorFollowServiceImpl-->getDoctorFollowUserList,doctorFollowQueryDTO:{}", JsonUtil.toJSONString(doctorFollowQueryDTO));
        Result<Pagination<com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO>> result = doctorFollowExport.getDoctorFollowUserList(doctorFollowQueryDTO);
        logger.info("DoctorFollowServiceImpl-->getDoctorFollowUserList|result:{}", JsonUtil.toJSONString(result));
        if (Objects.isNull(result) || !Objects.equals(result.getCode(), BusinessErrorCode.SUCCESS.getCode())) {
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        Pagination<com.jd.newnethp.diag.review.center.export.dto.DoctorFollowDTO> followListPagination = result.getData();
        if (Objects.isNull(followListPagination) || CollectionUtil.isEmpty(followListPagination.getData())) {
            return pageFollowList;
        }
        List<DoctorFollowDTO> followList = new ArrayList<>(followListPagination.getData().size());
        followListPagination.getData().forEach(follow -> {
            DoctorFollowDTO doctorFollowDTO = new DoctorFollowDTO();
            BeanUtil.copyProperties(follow, doctorFollowDTO);
            followList.add(doctorFollowDTO);
        });
        pageFollowList.setTotalCount(followListPagination.getTotalCount());
        pageFollowList.setData(followList);
        return pageFollowList;
    }

    /**
     * 过滤医生信息
     *
     * @param doctorBaseDTOS 医生基本数据
     * @return 过滤掉无效数据
     */
    private List<DoctorBaseDTO> filterDoctorInfo(List<DoctorInfoClientDTO> doctorBaseDTOS) {
        List<DoctorBaseDTO> finalDoctorBaseDTOS = new ArrayList<>();
        for (DoctorInfoClientDTO doctorInfoClientDTO : doctorBaseDTOS) {
            if (StringUtil.isBlank(doctorInfoClientDTO.getPin())) {
                logger.info("BatchDoctorInfoServiceImpl->checkDoctorInfo,医生基本信息:Pin为空,跳过!");
                continue;
            }
            if (StringUtil.isBlank(doctorInfoClientDTO.getHospitalName())) {
                logger.info("BatchDoctorInfoServiceImpl->checkDoctorInfo,医生基本信息:医院为空,跳过!pin:{}", doctorInfoClientDTO.getPin());
                continue;
            }
            if (StringUtil.isBlank(doctorInfoClientDTO.getDocTitleName())) {
                logger.info("BatchDoctorInfoServiceImpl->checkDoctorInfo,医生基本信息:医生职称为空,跳过!pin:{}", doctorInfoClientDTO.getPin());
                continue;
            }
            if (StringUtil.isBlank(doctorInfoClientDTO.getDocHeadPic())) {
                logger.info("BatchDoctorInfoServiceImpl->checkDoctorInfo,医生基本信息:医生头像为空,跳过!pin:{}", doctorInfoClientDTO.getPin());
                continue;
            }
            if (StringUtil.isBlank(doctorInfoClientDTO.getDocName())) {
                logger.info("BatchDoctorInfoServiceImpl->checkDoctorInfo,医生基本信息:医生名称为空,跳过!pin:{}", doctorInfoClientDTO.getPin());
                continue;
            }
            if (StringUtil.isBlank(doctorInfoClientDTO.getDepartName())) {
                logger.info("BatchDoctorInfoServiceImpl->checkDoctorInfo,医生基本信息:医生科室为空,跳过!pin:{}", doctorInfoClientDTO.getPin());
                continue;
            }
            doctorInfoClientDTO.setPin(doctorInfoClientDTO.getPin().toLowerCase());
            DoctorBaseDTO doctorBaseDTO = convert2DoctorBaseDTO(doctorInfoClientDTO);
            finalDoctorBaseDTOS.add(doctorBaseDTO);
        }
        return finalDoctorBaseDTOS;
    }

    /**
     * 实体转换成DoctorBaseDTO
     * @param doctorInfoClientDTO
     * @return
     */
    private DoctorBaseDTO convert2DoctorBaseDTO(DoctorInfoClientDTO doctorInfoClientDTO){
        DoctorBaseDTO doctorBaseDTO=new DoctorBaseDTO();
        doctorBaseDTO.setAffiliationBelongDesc(doctorInfoClientDTO.getAffiliationBelongDesc());
        doctorBaseDTO.setHospitalGradeName(doctorInfoClientDTO.getHospitalName());
        //doctorBaseDTO.setSexId(doctorInfoClientDTO.getsex);
        doctorBaseDTO.setDocId(doctorInfoClientDTO.getDocId());
        doctorBaseDTO.setDocHeadPic(doctorInfoClientDTO.getDocHeadPic());
        doctorBaseDTO.setDocName(doctorInfoClientDTO.getDocName());
        doctorBaseDTO.setProvince(doctorInfoClientDTO.getProvince());
        doctorBaseDTO.setCity(doctorInfoClientDTO.getCity());
        doctorBaseDTO.setProvinceId(doctorInfoClientDTO.getProvinceId());
        doctorBaseDTO.setCityId(doctorInfoClientDTO.getCityId());
        doctorBaseDTO.setHospitalName(doctorInfoClientDTO.getHospitalName());
        doctorBaseDTO.setHospitalId(doctorInfoClientDTO.getHospitalId());
        doctorBaseDTO.setHospitalGrade(doctorInfoClientDTO.getHospitalGrade());
        doctorBaseDTO.setHospitalGradeName(doctorInfoClientDTO.getHospitalGradeName());
        doctorBaseDTO.setDepartId(doctorInfoClientDTO.getDepartId());
        doctorBaseDTO.setDepartName(doctorInfoClientDTO.getDepartName());
        doctorBaseDTO.setSecondDepartId(doctorInfoClientDTO.getSecondDepartId());
        doctorBaseDTO.setSecondDepartName(doctorInfoClientDTO.getSecondDepartName());
        doctorBaseDTO.setDocIntro(doctorInfoClientDTO.getDocIntro());
        doctorBaseDTO.setDocGoodAt(doctorInfoClientDTO.getDocGoodAt());
        doctorBaseDTO.setIsFamous(doctorInfoClientDTO.getIsFamous());
        doctorBaseDTO.setDocTitle(doctorInfoClientDTO.getDocTitle());
        doctorBaseDTO.setOperationalOpenRxStatus(doctorInfoClientDTO.getOperationalOpenRxStatus());
        doctorBaseDTO.setIsTest(doctorInfoClientDTO.getIsTest());
        doctorBaseDTO.setVisibleStatus(doctorInfoClientDTO.getVisibleStatus());
        doctorBaseDTO.setStatus(doctorInfoClientDTO.getStatus());
        doctorBaseDTO.setSortScoreDepart(doctorInfoClientDTO.getSortScoreDepart());
        doctorBaseDTO.setSortScoreFamous(doctorInfoClientDTO.getSortScoreFamous());
        doctorBaseDTO.setSortFastDiag(doctorInfoClientDTO.getSortFastDiag());
        doctorBaseDTO.setFictitiousSign(doctorInfoClientDTO.getFictitiousSign());
        doctorBaseDTO.setDocTitleName(doctorInfoClientDTO.getDocTitleName());
        // 风险治理，不允许返回pin信息
        if (duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "doctor_follow_not_pin", true)) {
            doctorBaseDTO.setPin(doctorInfoClientDTO.getPin());
        }
        doctorBaseDTO.setDoctorType(doctorInfoClientDTO.getDoctorType());
        doctorBaseDTO.setIsFullRecommend(doctorInfoClientDTO.getIsFullRecommend());
        doctorBaseDTO.setPartnerCode(doctorInfoClientDTO.getPartnerCode());
        doctorBaseDTO.setPracticeTime(doctorInfoClientDTO.getPracticeTime());
        doctorBaseDTO.setPatientEvaluationRate(doctorInfoClientDTO.getPatientEvaluationRate());
        doctorBaseDTO.setReceivePatientNum(doctorInfoClientDTO.getReceivePatientNum());
        doctorBaseDTO.setAverageResponseTime(doctorInfoClientDTO.getAverageResponseTime());
        //doctorBaseDTO.setDoctorAffiliationList(doctorInfoClientDTO.getDoctorAffiliationList());
        doctorBaseDTO.setIsFreeClinic(doctorInfoClientDTO.getIsFreeClinic());
        doctorBaseDTO.setIsOverload(doctorInfoClientDTO.getIsOverload());
        doctorBaseDTO.setDocVedioUrl(doctorInfoClientDTO.getDocVedioUrl());
        doctorBaseDTO.setDocVedioPic(doctorInfoClientDTO.getDocVedioPic());
        doctorBaseDTO.setLandline(doctorInfoClientDTO.getLandline());
        doctorBaseDTO.setFamilyDocBindNum(doctorInfoClientDTO.getFamilyDocBindNum());
        //doctorBaseDTO.setDoctorTagDTOMap(doctorInfoClientDTO.getDoctorTagDTOMap());
        //doctorBaseDTO.setProfessionInfoList(doctorInfoClientDTO.get);
        //doctorBaseDTO.setDoctorServiceInfoList();
        doctorBaseDTO.setAffiliationSource(doctorInfoClientDTO.getAffiliationSource());
        doctorBaseDTO.setAffiliationBelong(doctorInfoClientDTO.getAffiliationBelong());
        doctorBaseDTO.setJobType(doctorInfoClientDTO.getJobType());
        //doctorBaseDTO.setPhone(doctorInfoClientDTO.getpho);
        doctorBaseDTO.setTenantId(doctorInfoClientDTO.getTenantId());
        //doctorBaseDTO.setDoctorQrCodeList();
        //doctorBaseDTO.setSpecializedSubjectCenter(doctorInfoClientDTO.getSpe);
        doctorBaseDTO.setSource(doctorInfoClientDTO.getAffiliationSource());
        List<DoctorServiceInfoDTO> doctorServiceInfoDTOS=new ArrayList<>();
        List<DoctorServiceInfoClientDTO> doctorServiceInfoList = doctorInfoClientDTO.getDoctorServiceInfoList();
        List<ProfessionInfoClientDTO> professionInfoList = doctorInfoClientDTO.getProfessionInfoList();
        List<DoctorAffiliationClientDTO> doctorAffiliationList = doctorInfoClientDTO.getDoctorAffiliationList();
        Map<Integer, List<DoctorTagClientDTO>> doctorTagDTOMap = doctorInfoClientDTO.getDoctorTagDTOMap();
        if(!CollectionUtils.isEmpty(doctorServiceInfoList)){
            for (DoctorServiceInfoClientDTO serviceInfoClientDTO : doctorServiceInfoList) {
                DoctorServiceInfoDTO doctorServiceInfoDTO=new DoctorServiceInfoDTO();
                doctorServiceInfoDTO.setSkuImg(serviceInfoClientDTO.getSkuImg());
                doctorServiceInfoDTO.setServiceTypeId(serviceInfoClientDTO.getServiceTypeId());
                doctorServiceInfoDTO.setServiceTypeName(serviceInfoClientDTO.getServiceTypeName());
                doctorServiceInfoDTO.setJdPrice(serviceInfoClientDTO.getJdPrice());
                doctorServiceInfoDTO.setSkuId(serviceInfoClientDTO.getSkuId());
                doctorServiceInfoDTO.setSkuName(serviceInfoClientDTO.getSkuName());
                //doctorServiceInfoDTO.setJdVolunteerStartTime(serviceInfoClientDTO.getjd);
                //doctorServiceInfoDTO.setJdVolunteerEndTime();
                doctorServiceInfoDTO.setCurrentPrice(serviceInfoClientDTO.getCurrentPrice());
                //doctorServiceInfoDTO.setJdVolunteerNum(serviceInfoClientDTO.jdvo);
                //doctorServiceInfoDTO.setJdVolunteer();
                //doctorServiceInfoDTO.setJdVolunteerName();
                doctorServiceInfoDTO.setSourceId(serviceInfoClientDTO.getSourceId());
                doctorServiceInfoDTO.setSourceName(serviceInfoClientDTO.getSourceName());
                doctorServiceInfoDTO.setOnSellStatus(serviceInfoClientDTO.getOnSellStatus());
                doctorServiceInfoDTO.setServiceLength(serviceInfoClientDTO.getServiceLength());
                doctorServiceInfoDTO.setServiceUserNum(serviceInfoClientDTO.getServiceUserNum());
                doctorServiceInfoDTO.setSceneCode(serviceInfoClientDTO.getSceneCode());
                doctorServiceInfoDTO.setBusinessTypeId(serviceInfoClientDTO.getBusinessTypeId());
                doctorServiceInfoDTO.setTeamId(serviceInfoClientDTO.getTeamId());
                doctorServiceInfoDTO.setTeamName(serviceInfoClientDTO.getTeamName());
                doctorServiceInfoDTO.setTeamMemberAmount(serviceInfoClientDTO.getTeamMemberAmount());
                doctorServiceInfoDTO.setServiceGroupId(serviceInfoClientDTO.getServiceGroupId());
                //doctorServiceInfoDTO.setServiceGroupDescDTO(serviceInfoClientDTO.);
                doctorServiceInfoDTO.setSessionRound(serviceInfoClientDTO.getSessionRound());
                ServiceGroupDescClientDTO serviceGroupDescClientDTO = serviceInfoClientDTO.getServiceGroupDescClientDTO();
                if(serviceGroupDescClientDTO!=null) {
                    ServiceGroupDescDTO serviceGroupDescDTO = new ServiceGroupDescDTO();
                    serviceGroupDescDTO.setTitle(serviceGroupDescClientDTO.getTitle());
                    serviceGroupDescDTO.setDescDetailList(serviceGroupDescClientDTO.getDescDetailList());
                    serviceGroupDescDTO.setServiceGroupId(serviceGroupDescClientDTO.getServiceGroupId());
                    doctorServiceInfoDTO.setServiceGroupDescDTO(serviceGroupDescDTO);
                }
                doctorServiceInfoDTOS.add(doctorServiceInfoDTO);
            }
            doctorBaseDTO.setDoctorServiceInfoList(doctorServiceInfoDTOS);
        }
        if(!CollectionUtils.isEmpty(professionInfoList)){
            List<ProfessionInfoDTO> professionInfoDTOS=new ArrayList<>();
            for (ProfessionInfoClientDTO professionInfoClientDTO : professionInfoList) {
                ProfessionInfoDTO professionInfoDTO=new ProfessionInfoDTO();
                professionInfoDTO.setProfessionType(professionInfoClientDTO.getProfessionType());
                professionInfoDTO.setProfessionName(professionInfoClientDTO.getProfessionName());
                professionInfoDTOS.add(professionInfoDTO);
            }
            doctorBaseDTO.setProfessionInfoList(professionInfoDTOS);
        }
        if(!CollectionUtils.isEmpty(doctorAffiliationList)){
            List<DoctorAffiliationDTO> doctorAffiliationDTOS=new ArrayList<>();
            for (DoctorAffiliationClientDTO doctorAffiliationClientDTO : doctorAffiliationList) {
                DoctorAffiliationDTO target=new DoctorAffiliationDTO();
                target.setId(doctorAffiliationClientDTO.getId());
                target.setAffiliation(doctorAffiliationClientDTO.getAffiliation());
                target.setAffiliationName(doctorAffiliationClientDTO.getAffiliationName());
                doctorAffiliationDTOS.add(target);
            }
            doctorBaseDTO.setDoctorAffiliationList(doctorAffiliationDTOS);
        }
        if(!CollectionUtils.isEmpty(doctorTagDTOMap)){
            Map<Integer, List<DoctorTagDTO>> doctorTagMap=new HashMap<>();
            for (Map.Entry<Integer, List<DoctorTagClientDTO>> item : doctorTagDTOMap.entrySet()) {

                List<DoctorTagDTO> doctorTagDTOList=new ArrayList<>();
                List<DoctorTagClientDTO> doctorTagClientDTO = item.getValue();
                if(CollectionUtils.isEmpty(doctorTagClientDTO)) {
                    continue;
                }
                for (DoctorTagClientDTO tagClientDTO : doctorTagClientDTO) {
                    DoctorTagDTO target=new DoctorTagDTO();
                    target.setDictionaryType(tagClientDTO.getDictionaryType());
                    target.setDictionaryId(tagClientDTO.getDictionaryId());
                    target.setDictionaryDesc(tagClientDTO.getDictionaryDesc());
                    doctorTagDTOList.add(target);
                }
                doctorTagMap.put(item.getKey(),doctorTagDTOList);
            }
            doctorBaseDTO.setDoctorTagDTOMap(doctorTagMap);
        }
        return doctorBaseDTO;
    }
}
