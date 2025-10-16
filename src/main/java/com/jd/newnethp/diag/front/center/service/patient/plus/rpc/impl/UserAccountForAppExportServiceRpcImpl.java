package com.jd.newnethp.diag.front.center.service.patient.plus.rpc.impl;
import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.Maps;
import com.jd.health.management.platform.employee.export.dto.DiagInfoDTO;
import com.jd.health.management.platform.employee.export.dto.RightPropsRelationDTO;
import com.jd.health.management.platform.employee.export.dto.UserRightItemAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.terse.UserRightItemStandardDTO;
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum;
import com.jd.health.management.platform.employee.export.enums.ServicePackageStatusExportEnum;
import com.jd.health.management.platform.employee.export.param.DiagInfoParam;
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam;
import com.jd.health.management.platform.employee.export.param.terse.QueryUserRightItemParam;
import com.jd.health.management.platform.employee.export.service.DiagInfoExportService;
import com.jd.health.management.platform.employee.export.service.UserServicePackageExportService;
import com.jd.health.management.platform.employee.export.service.UserServicePackageStandardExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.account.UserAccountExportService;
import com.jd.medicine.settlement.purse.export.account.UserAccountForAppExportService;
import com.jd.medicine.settlement.purse.export.account.UserBeneficialExportService;
import com.jd.medicine.settlement.purse.export.doctorFamily.FamilyDoctorForAppExportService;
import com.jd.medicine.settlement.purse.export.dto.*;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 请填写类的描述
 *
 * @author wangyongpeng11
 * @date 2019-12-20 16:34
 */
@Service
public class UserAccountForAppExportServiceRpcImpl implements UserAccountForAppExportServiceRpc {
    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 自动注入外部依赖方法
     */
    @Autowired
    private UserAccountForAppExportService userAccountForAppExportService;

    /**
     * 自动注入外部依赖方法
     */
    @Autowired
    private UserBeneficialExportService userBeneficialExportService;
    /**
     *家庭医生接口
     */
    @Autowired
    private FamilyDoctorForAppExportService familyDoctorForAppExportService;

    /**
     * 用户权益详情服务
     */
    @Resource
    private UserAccountExportService userAccountExportService;

    @Autowired
    private UserServicePackageStandardExportService userServicePackageStandardExportService;

    @Autowired
    private DiagInfoExportService diagInfoExportService;

    @Autowired
    private UserServicePackageExportService userServicePackageExportService;
    /**
     * 权益信息缓存，主要用于避免一次请求多次rpc调用
     */
    private Cache<String, List<UserBeneficialDTO>> beneficialCache = CacheBuilder.newBuilder().expireAfterWrite(2, TimeUnit.SECONDS).build();
    @Resource
    private DuccUtil duccUtil;
    /**
     * @param userPin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurplusTimesServiceRpcImpl.queryUseableJdPlusBeneficials", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<UserBeneficialDTO> queryUseableJdPlusBeneficials(String userPin) {
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryUseableJdPlusBeneficials before rcp call| userPin={}", userPin);
        UserServicePackageCommonParam param = new UserServicePackageCommonParam();
        param.setUserPin(userPin);
        List<BeneficialProviderExportEnum> beneficialProviderExportEnumList = new ArrayList<>();
        beneficialProviderExportEnumList.add(BeneficialProviderExportEnum.JD_PLUS);
        beneficialProviderExportEnumList.add(BeneficialProviderExportEnum.NEW_JD_PLUS);
        param.setBeneficialProviderExportEnums(beneficialProviderExportEnumList);
        List<ServicePackageStatusExportEnum> servicePackageStatusExportEnums = new ArrayList<>();
        servicePackageStatusExportEnums.add(ServicePackageStatusExportEnum.EXCHANGED);
        param.setServicePackageStatusExportEnums(servicePackageStatusExportEnums);
        param.setIsQueryVirtualRight(Boolean.TRUE);
        List<UserServicePackageAllFieldDTO> userServicePackageAllFieldDTOS = queryUserServicePackageAllFieldDTO(param);
        List<UserBeneficialDTO> userBeneficialDTOS = conversionListUserBeneficialDTO(userServicePackageAllFieldDTOS);
        logger.info("UserAccountForAppExportServiceRpcImpl->queryUseableJdPlusBeneficials,conversionResult-->{}",JsonUtil.toJSONString(userBeneficialDTOS));
        return userBeneficialDTOS;
    }

    private List<UserBeneficialDTO> conversionListUserBeneficialDTO(List<UserServicePackageAllFieldDTO> userServicePackageAllFieldDTOS) {
        if (CollectionUtil.isEmpty(userServicePackageAllFieldDTOS)){
            return null;
        }
        List<UserBeneficialDTO> list = null;
        try {
            list = new ArrayList<>();
            for (UserServicePackageAllFieldDTO userServicePackageAllFieldDTO : userServicePackageAllFieldDTOS) {
                List<UserRightItemAllFieldDTO> rightItems = userServicePackageAllFieldDTO.getRightItems();
                for (UserRightItemAllFieldDTO rightItem : rightItems) {
                    //排除非互医权益plus
                    if (!(Integer.valueOf(2).equals(rightItem.getCategory()) && (rightItem.getCategoryType() == null || Integer.valueOf(4).equals(rightItem.getCategoryType())))){
                        continue;
                    }
                    UserBeneficialDTO dto = new UserBeneficialDTO();
                    dto.setBeneficialId(rightItem.getBusinessUserRightItemId());
                    dto.setBeneficialName(rightItem.getRightItemName());
                    if (StringUtil.isNotEmpty(rightItem.getAdvantageDescription())){
                        List<String> advantageDescriptions = new ArrayList<>();
                        advantageDescriptions.add(rightItem.getAdvantageDescription());
                        dto.setAdvantageDescriptions(advantageDescriptions);
                    }
                    dto.setTotalCount(rightItem.getTotalNum());
                    dto.setResidueCount(rightItem.getRemainingNum());
                    dto.setEffectiveDate(rightItem.getRightItemBegin());
                    dto.setExpiryDate(rightItem.getRightItemEnd());
                    if (rightItem.getStatus() != null){
                        switch (rightItem.getStatus()){
                            case 1 : dto.setCurrentStatus(2); break;
                            case 2 : dto.setCurrentStatus(3); break;
                            case 3 : dto.setCurrentStatus(5); break;
                            case 4 : dto.setCurrentStatus(1); break;
                            case 5 : dto.setCurrentStatus(4); break;
                        }
                    }
                    if (rightItem.getHmpRightItemExtends() != null){
                        List<String> hospitalGradeIds = rightItem.getHmpRightItemExtends().getHospitalGradeIds();
                        if (CollectionUtil.isNotEmpty(hospitalGradeIds)){
                            dto.setHospitalGrades(hospitalGradeIds.stream().map(Integer::parseInt).collect(Collectors.toList()));
                        }
                        List<String> doctorTitleIds = rightItem.getHmpRightItemExtends().getDoctorTitleIds();
                        if (CollectionUtil.isNotEmpty(doctorTitleIds)){
                            dto.setDoctorTitles(doctorTitleIds.stream().map(Integer::parseInt).collect(Collectors.toList()));
                        }
                        List<String> departmentIds = rightItem.getHmpRightItemExtends().getDepartmentIds();
                        if (CollectionUtil.isNotEmpty(departmentIds)){
                            dto.setDepartments(departmentIds.stream().map(Long::parseLong).collect(Collectors.toList()));
                        }
                        dto.setDiagTypes(rightItem.getHmpRightItemExtends().getDiagTypes());
                        dto.setOpenRx(rightItem.getHmpRightItemExtends().getOpenrx() !=null ? rightItem.getHmpRightItemExtends().getOpenrx().intValue() : null);
                        dto.setDoctorPins(rightItem.getHmpRightItemExtends().getDoctorPins());
                        if (StringUtil.isNotEmpty(rightItem.getHmpRightItemExtends().getSettleAddPriceCodes())){
                            List<Long> objects = JsonUtil.parseArray(rightItem.getHmpRightItemExtends().getSettleAddPriceCodes(), Long.class);
                            dto.setSettleAddPriceCodes(objects);
                        }
                        if(StringUtil.isNotBlank(rightItem.getExtend())){
                            try{
                                Map<String,Object> ext = JsonUtil.parseObject(rightItem.getExtend()).getInnerMap();
                                dto.setExtend(ext);
                            }catch (Exception e){
                                logger.info("UserAccountForAppExportServiceRpcImpl->conversionListUserBeneficialDTO，extendConversionError",e);
                            }
                        }
                        if(MapUtils.isEmpty(dto.getExtend())){
                            dto.setExtend(Maps.newHashMap());
                        }
                        dto.getExtend().put("specialFlag",userServicePackageAllFieldDTO.getSpecialFlag());
                        dto.setDiagDuration(rightItem.getHmpRightItemExtends().getDiagDuration());
                    }
                    dto.setCardSign(rightItem.getCardSign());
                    if (StringUtil.isNotEmpty(rightItem.getRightItemDescription())){
                        List<String> stringList = new ArrayList<>();
                        stringList.add(rightItem.getRightItemDescription());
                        dto.setServiceIntroduces(stringList);
                    }
                    dto.setSkuId(rightItem.getSkuId());

                    dto.setUseFlag(Integer.valueOf(1).equals(rightItem.getIsUseStatus()) ? 0 : 1);
                    dto.setBeneficialType(rightItem.getBeneficialType());
                    dto.setBeneficialProvider(rightItem.getProviderId());
                    dto.setPackageId(userServicePackageAllFieldDTO.getRecordId());
                    dto.setBeneficialCategory(rightItem.getCategoryType());
                    dto.setDistributionChannel(0);
                    JSONObject jsonObject = JsonUtil.parseObject(rightItem.getExtend());
                    dto.setRelationId(jsonObject.getLong("relationId"));
                    dto.setDiagType(jsonObject.getInteger("diagType"));
                    dto.setRelationFlag(jsonObject.getInteger("relationFlag"));
                    dto.setBeneficialAttribute(jsonObject.getInteger("beneficialAttribute"));
                    dto.setSpecialMark(jsonObject.getInteger("specialMark"));
                    dto.setOrderScene(jsonObject.getInteger("orderScene"));
                    dto.setServicePackageRecordId(rightItem.getServicePackageRecordId());
                    dto.setServicePackageConfigId(userServicePackageAllFieldDTO.getServicePackageConfigId());
                    List<RightPropsRelationDTO> rightProps = rightItem.getRightProps();
                    if (CollectionUtil.isNotEmpty(rightProps)){
                        List<com.jd.medicine.settlement.purse.export.dto.RightPropsRelationDTO> list1 = new ArrayList<>();
                        for (RightPropsRelationDTO relationDTO : rightProps) {
                            com.jd.medicine.settlement.purse.export.dto.RightPropsRelationDTO dto1 = new com.jd.medicine.settlement.purse.export.dto.RightPropsRelationDTO();
                            BeanUtil.copyProperties(relationDTO,dto1);
                            list1.add(dto1);
                        }
                        dto.setRightProps(list1);
                    }
                    list.add(dto);
                }
            }
        } catch (Exception e) {
            logger.error("conversionListUserBeneficialDTO is error",e);
        }
        return list;
    }

    /**
     * @param param
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.UserAccountForAppExportServiceRpcImpl.queryUserServicePackageAllFieldDTO", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<UserServicePackageAllFieldDTO> queryUserServicePackageAllFieldDTO(UserServicePackageCommonParam param) {
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryUserServicePackageAllFieldDTO before rcp call| param={}", JsonUtil.toJSONString(param));
        List<UserServicePackageAllFieldDTO> result = null;         // 初始默认返回值
        if (!checkParam(param)) {
            // 参数校验不通过，快速失败
            return result;
        }
        // 直接远程rpc调用外部服务实现
        JsfResult<List<UserServicePackageAllFieldDTO>> listJsfResult = userServicePackageExportService.queryBeneficialsWithPackage(param);
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryUserServicePackageAllFieldDTO after rcp call| result={}", JsonUtil.toJSONString(listJsfResult));
        if (listJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode()) && listJsfResult.getData() != null){
            result = listJsfResult.getData();
        }
        return result;
    }

    private boolean checkParam(UserServicePackageCommonParam param) {
        if (param == null || StringUtil.isEmpty(param.getUserPin())){
            return false;
        }
        if (CollectionUtil.isEmpty(param.getServicePackageStatusExportEnums())){
            return false;
        }
        return true;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.plus.rpc.impl.SurplusTimesServiceRpcImpl.queryUsableOldPeopleBeneficial", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<UserBeneficialDTO> queryUsableOldPeopleBeneficial(String userPin) {
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryUsableOldPeopleBeneficial before rcp call| userPin={}", userPin);
        List<UserBeneficialDTO> result = new ArrayList<>();
        JsfResult<List<UserBeneficialDTO>> listJsfResult = userAccountForAppExportService.queryUsableOldPeopleBeneficial(userPin);
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryUsableOldPeopleBeneficial after rcp call| listJsfResult={}", JsonUtil.toJSONString(listJsfResult));
        if (listJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode()) && listJsfResult.getData() != null){
            result = listJsfResult.getData();
            logger.info("UserAccountForAppExportServiceRpcImpl-->queryUsableOldPeopleBeneficial after rcp call| result={}", JsonUtil.toJSONString(listJsfResult));
        }
        return result;
    }

    @Override
    @JProfiler(jKey = "front.UserAccountForAppExportServiceRpcImpl.queryUserBeneficialPackage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserBeneficialPackageDTO queryFamilyDoctorBeneficialPackage(String userPin, Long packageId) {
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryUserBeneficialPackage入参userPin={},packageId={}", userPin,packageId);
        UserBeneficialPackageDTO result = new UserBeneficialPackageDTO();
        JsfResult<UserBeneficialPackageDTO> jsfResult = userAccountForAppExportService.queryFamilyDoctorBeneficialPackage(userPin,packageId);
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryUserBeneficialPackage出参jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }

    @Override
    public Long getVideoBeneficialIdBySN(String pin, String snCode) {
        logger.info("UserAccountForAppExportServiceRpcImpl-->getVideoBeneficialIdBySN before rcp call| snCode={}", snCode);
        Long resultId = null;
        JsfResult<Long> listJsfResult = userAccountForAppExportService.queryBeneficialBySnPin(snCode);
        logger.info("UserAccountForAppExportServiceRpcImpl-->getVideoBeneficialIdBySN after rcp call| listJsfResult={}", JsonUtil.toJSONString(listJsfResult));
        if (listJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode()) && listJsfResult.getData() != null){
            resultId = listJsfResult.getData();
            logger.info("UserAccountForAppExportServiceRpcImpl-->getVideoBeneficialIdBySN after rcp call| result={}", JsonUtil.toJSONString(listJsfResult));
        }
        return resultId;
    }

    @Override
    public Long getVideoBeneficialId(String pin, String snCode,Integer firmSeq) {
        logger.info("UserAccountForAppExportServiceRpcImpl-->getVideoBeneficialId before rcp call| snCode={}", snCode);
        Long resultId = null;
        JsfResult<Long> listJsfResult = userAccountForAppExportService.queryBeneficialBySnPinAndFirm(snCode,firmSeq);
        logger.info("UserAccountForAppExportServiceRpcImpl-->getVideoBeneficialId after rcp call| listJsfResult={}", JsonUtil.toJSONString(listJsfResult));
        if (listJsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode()) && listJsfResult.getData() != null){
            resultId = listJsfResult.getData();
            logger.info("UserAccountForAppExportServiceRpcImpl-->getVideoBeneficialId after rcp call| result={}", JsonUtil.toJSONString(listJsfResult));
        }
        return resultId;
    }

    @Override
    public List<UserBeneficialPackageDTO> queryBeneficialPackage(String userPin, Integer beneficialProvider, Long orderId) {
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryBeneficialPackage userPin={},beneficialProvider={},orderId={}", userPin, beneficialProvider, orderId);
        JsfResult<List<UserBeneficialPackageDTO>> beneficialPackage = userBeneficialExportService.queryBeneficialPackage(userPin, beneficialProvider, orderId);
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryBeneficialPackage result={}", JsonUtil.toJSONStringWithDateFormat(beneficialPackage));

        if (beneficialPackage != null && BusinessErrorCode.SUCCESS.getCode().equals(beneficialPackage.getCode()) && beneficialPackage.getData() != null){
            return beneficialPackage.getData();
        }
        return null;
    }

    @Override
    public UserAccountInfoDTO queryBeneficalByServicePackageId(Long servicePackageId) {
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryBeneficialPackageByServicePackageId ServicePackageId={}", servicePackageId);
        JsfResult<UserAccountInfoDTO> beneficialPackage = familyDoctorForAppExportService.queryBeneficalByServicePackageId(servicePackageId);
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryBeneficialPackageByServicePackageId result={}", JsonUtil.toJSONStringWithDateFormat(beneficialPackage));

        if (beneficialPackage != null && BusinessErrorCode.SUCCESS.getCode().equals(beneficialPackage.getCode()) && beneficialPackage.getData() != null){

            return beneficialPackage.getData();
        }else if(beneficialPackage!=null){
            throw new BusinessException(new RpcResultErrorCode(beneficialPackage.getCode(),beneficialPackage.getMsg()));

        }
        return null;
    }

    @Override
    public String queryPrimaryPin(String userPin, Long beneficialId) {
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryPrimaryPin userPin={},beneficialId={}", userPin, beneficialId);
        JsfResult<String> mainPinResult = userAccountForAppExportService.queryPrimaryPin(userPin, beneficialId);
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryPrimaryPin result={}", JsonUtil.toJSONStringWithDateFormat(mainPinResult));
        // 这里没有判断data是否是null 如果为null的话 表示没有找到对应的权益信息 交给上游判断
        if (mainPinResult != null && BusinessErrorCode.SUCCESS.getCode().equals(mainPinResult.getCode())){
            return mainPinResult.getData();
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    /**
     * 根据用户pin和provider查询用户权益
     *
     * @param userPin
     * @param beneficialProvider
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp.front.UserAccountForAppExportServiceRpcImpl.queryUserBeneficialPackageByProvider", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<UserBeneficialDetailDTO> queryUserBeneficialPackageByProvider(String userPin, Integer beneficialProvider) {
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryUserBeneficialPackageByProvider rpc, userPin={}, beneficialProvider={}", userPin, beneficialProvider);
        JsfResult<UserBeneficialPackageDTO> result = userAccountForAppExportService.queryUserBeneficialPackageByProvider(userPin, null, beneficialProvider);
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryUserBeneficialPackageByProvider rpc result={}", JsonUtil.toJSONString(result));

        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())
                && result.getData() != null) {
            return result.getData().getUserBeneficialDetailDTOList();
        }

        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    /**
     * 查询权益详情
     *
     * @param userPin      用户PIN
     * @param beneficialId 权益ID
     * @return 权益详情
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.plus.rpc.impl.UserAccountForAppExportServiceRpcImpl.queryBeneficial", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserBeneficialDTO queryBeneficial(String userPin, Long beneficialId) {
        logger.info("UserAccountForAppExportServiceRpcImpl->queryBeneficial,before->userPin:{},beneficialId:{}", userPin, beneficialId);
        if (StringUtil.isEmpty(userPin) || beneficialId == null){
            return null;
        }
        JsfResult<UserBeneficialDTO> userBeneficialDTOJsfResult = userAccountExportService.queryBeneficial(userPin, beneficialId);
        logger.info("UserAccountForAppExportServiceRpcImpl->queryBeneficial,after->{}", JsonUtil.toJSONString(userBeneficialDTOJsfResult));
        if (userBeneficialDTOJsfResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(userBeneficialDTOJsfResult.getCode())) {
            logger.error("UserAccountForAppExportServiceRpcImpl->queryBeneficial,权益查询失败!");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.BENEFICIAL_DETAIL_ERROR);
        }
        //检查权益详情
        this.checkBeneficialDetail(userBeneficialDTOJsfResult.getData());
        return userBeneficialDTOJsfResult.getData();
    }

    @Override
    @JProfiler(jKey = "newnethp.front.UserAccountForAppExportServiceRpcImpl.queryUseableBeneficials", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<UserBeneficialDTO> queryUseableBeneficials(String userPin, Integer openRx, Long beneficialId) {
        try {
            logger.info("UserAccountForAppExportServiceRpcImpl-->queryUseableBeneficials,userPin={} openRx={} beneficialId={}", userPin, openRx, beneficialId);
            List<UserBeneficialDTO> beneficialList = beneficialCache.get("Bene_" + userPin + beneficialId.toString(), () -> {
                BeneficialsQueryDTO beneficialsQueryDTO = new BeneficialsQueryDTO();
                beneficialsQueryDTO.setUserPin(userPin);
                //是否能开方 1：能开方 2：不能开方
                beneficialsQueryDTO.setOpenRx(openRx);
                beneficialsQueryDTO.setBeneficialId(beneficialId);

                logger.info("UserAccountForAppExportServiceRpcImpl-->queryUseableBeneficials,beneficialQueryDTO:{}", JsonUtil.toJSONString(beneficialsQueryDTO));
                JsfResult<List<UserBeneficialDTO>> jsfResult = userAccountForAppExportService.queryUseableBeneficials(beneficialsQueryDTO);
                logger.info("UserAccountForAppExportServiceRpcImpl-->queryUseableBeneficials,rpc result:{}", JsonUtil.toJSONString(jsfResult));
                if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                    return jsfResult.getData();
                }
                return null;
            });
            logger.info("UserAccountForAppExportServiceRpcImpl-->queryUseableBeneficials,beneficialList:{}", JsonUtil.toJSONString(beneficialList));
            return beneficialList;
        } catch (Throwable e) {
            logger.error("UserAccountForAppExportServiceRpcImpl-->queryUseableBeneficials,cause error", e);
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    @Override
    @JProfiler(jKey = "newnethp.front.UserAccountForAppExportServiceRpcImpl.queryStandardUserRightItemInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserRightItemStandardDTO queryStandardUserRightItemInfo(QueryUserRightItemParam param) {
        logger.info("UserAccountForAppExportServiceRpcImpl->queryStandardUserRightItemInfo,before->param:{}", JsonUtil.toJSONString(param));
        JsfResult<UserRightItemStandardDTO> userBeneficialDTOJsfResult = userServicePackageStandardExportService.queryStandardUserRightItemInfo(param);
        logger.info("UserAccountForAppExportServiceRpcImpl->queryStandardUserRightItemInfo,after->{}", JsonUtil.toJSONString(userBeneficialDTOJsfResult));
        if (userBeneficialDTOJsfResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(userBeneficialDTOJsfResult.getCode())) {
            logger.error("UserAccountForAppExportServiceRpcImpl->queryStandardUserRightItemInfo,权益查询失败!");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.BENEFICIAL_DETAIL_ERROR);
        }
        return userBeneficialDTOJsfResult.getData();
    }

    @Override
    @JProfiler(jKey = "newnethp.front.UserAccountForAppExportServiceRpcImpl.queryDiagBeneficialByOrderES", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<UserBeneficialSummaryInfoDTO> queryDiagBeneficialByOrderES(String userPin, Long orderId) {
        logger.info("FamilyDoctorRemoteServiceImpl-->queryDiagBeneficialByOrderES,userPin:{},orderId:{}", userPin, orderId);
        List<UserBeneficialSummaryInfoDTO> result;
        try {
            JsfResult<List<UserBeneficialSummaryInfoDTO>> jsfResult = userBeneficialExportService.queryDiagBeneficialByOrderES(userPin, orderId);
            logger.info("FamilyDoctorRemoteServiceImpl-->queryDiagBeneficialByOrderES,rpc result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                result = jsfResult.getData();
                return result;
            }
        } catch (Throwable e) {
            logger.error("FamilyDoctorRemoteServiceImpl-->queryDiagBeneficialByOrderES,cause error", e);
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    /**
     * 按照orderId查询权益列表，这个接口可以返回互医和非互医的权益
     *
     * @param userPin
     * @param orderId
     * @return
     */
    @Override
    public List<UserBeneficialDTO> queryOwnBeneficialsByOrderId(String userPin, Long orderId) {
        logger.info("FamilyDoctorRemoteServiceImpl-->queryOwnBeneficialsByOrderId,userPin:{},orderId:{}", userPin, orderId);
        List<UserBeneficialDTO> result;
        try {
            JsfResult<List<UserBeneficialDTO>> jsfResult = userAccountForAppExportService.queryOwnBeneficialsByOrderId(userPin, orderId);
            logger.info("FamilyDoctorRemoteServiceImpl-->queryOwnBeneficialsByOrderId,rpc result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                result = jsfResult.getData();
                return result;
            }
        } catch (Throwable e) {
            logger.error("FamilyDoctorRemoteServiceImpl-->queryOwnBeneficialsByOrderId,cause error", e);
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    @Override
    @JProfiler(jKey = "newnethp.front.UserAccountForAppExportServiceRpcImpl.queryLastDiagInfoByBeneficialId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagInfoDTO queryLastDiagInfoByBeneficialId(DiagInfoParam param) {
        logger.info("UserAccountForAppExportServiceRpcImpl-->queryLastDiagInfoByBeneficialId,param:{}", JsonUtil.toJSONString(param));
        try {
            JsfResult<DiagInfoDTO> jsfResult = diagInfoExportService.queryLastDiagInfoByBeneficialId(param);
            logger.info("UserAccountForAppExportServiceRpcImpl-->queryLastDiagInfoByBeneficialId,rpc result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        } catch (Throwable e) {
            logger.error("UserAccountForAppExportServiceRpcImpl-->queryLastDiagInfoByBeneficialId,cause error", e);
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    /**
     * 检查是否有分可以兑换plus权益
     *
     * @param userPin
     * @return
     */
    @JProfiler(jKey = "newnethp.front.UserAccountForAppExportServiceRpcImpl.canExchangePlusRights", mState = {JProEnum.TP, JProEnum.FunctionError})
    @Override
    public Boolean canExchangePlusRights(String userPin) {
        logger.info("UserAccountForAppExportServiceRpcImpl->canExchangePlusRights->userPin:{}", userPin);
        try {
            JsfResult<Boolean> jsfResult = userServicePackageStandardExportService.canExchangePlusRights(userPin);
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                return jsfResult.getData();
            }
        } catch (Exception e) {
            logger.error("UserAccountForAppExportServiceRpcImpl->canExchangePlusRights->业务异常, userPin:{}", userPin, e);
        }
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVER_ERROR);
    }

    /**
     * 检查权益详情
     *
     * @param userBeneficialDTO 权益详情
     */
    private void checkBeneficialDetail(UserBeneficialDTO userBeneficialDTO) {
        if (userBeneficialDTO == null) {
            logger.error("OrderRightsServiceImpl->checkBeneficialDetail,权益为null!");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.BENEFICIAL_DETAIL_ERROR);
        }
        if (userBeneficialDTO.getBeneficialId() == null) {
            logger.error("OrderRightsServiceImpl->checkBeneficialDetail,权益ID为空!");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.BENEFICIAL_DETAIL_ERROR);
        }
        if (StringUtil.isBlank(userBeneficialDTO.getBeneficialName())) {
            logger.error("OrderRightsServiceImpl->checkBeneficialDetail,权益名称为空!");
            throw BusinessException.asBusinessException(AppBusinessErrorCode.BENEFICIAL_DETAIL_ERROR);
        }
    }


}
