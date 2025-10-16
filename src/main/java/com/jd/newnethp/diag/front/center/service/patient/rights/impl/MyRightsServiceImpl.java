package com.jd.newnethp.diag.front.center.service.patient.rights.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.base.common.util.ump.NhpJProfiler;
import com.jd.medicine.settlement.purse.export.account.UserAccountForAppExportService;
import com.jd.medicine.settlement.purse.export.account.UserBeneficialExportService;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialPackageDTO;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.rights.MyRightsService;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsInfoExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.UserRightPackageExportDTO;
import com.jd.newnethp.diag.patient.center.export.core.service.im.ImPageServiceExport;
import com.jd.newnethp.diag.review.center.export.dto.*;
import com.jd.newnethp.diag.review.center.export.service.OrderRightsExport;
import com.jd.newnethp.diag.review.center.export.service.RightsInfoExport;
import com.jd.newnethp.diag.review.center.export.service.RightsServiceExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 权益相关服务
 * @author guoyantao
 * @date 2020-05-16 22:46
 */
@Service
public class MyRightsServiceImpl implements MyRightsService {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    /**
     * 应用名称，对应j-one应用名
     */
    public static final String APP_NAME = "newnethp-diag-front-center";

    @Resource
    private UserBeneficialExportService userBeneficialExportService;

    @Resource
    private UserAccountForAppExportService userAccountForAppExportService;

    @Resource
    private ImPageServiceExport imPageServiceExport;

    @Resource
    private RightsInfoExport rightsInfoExport;

    @Resource
    private OrderRightsExport orderRightsExport;

    @Resource
    private RightsServiceExport rightsServiceExport;

    @Resource
    private RightsInfoExportRpc RightsInfoExportRpc;


    /**
     * 获取一个可用的权益id
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.MyRightsServiceImpl.getOneBeneficialIdByPackageIdAndDiagType", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long getOneBeneficialIdByPackageIdAndDiagType(String userPin, Long packageId, Integer diagType) {
        logger.info("MyRightsServiceImpl-->getOneBeneficialIdByPackageIdAndDiagType userPin={},packageId={},diagType={}", userPin,packageId,diagType);
        JsfResult<Long> result=userBeneficialExportService.queryOneBeneficialIdByPackageIdAndDiagType(userPin,packageId,diagType);
        logger.info("MyRightsServiceImpl-->getOneBeneficialIdByPackageIdAndDiagType result={}", JsonUtil.toJSONStringWithDateFormat(result));
        if(result.isSuccess() && result.getData()!=null){
            return result.getData();
        }else{
            throw BusinessException.asBusinessException(AppBusinessErrorCode.NO_USABLE_RIGHT);
        }
    }

    /**
     * 根据权益包id查询权益信息
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.MyRightsServiceImpl.queryBeneficialByPackageId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public UserBeneficialPackageDTO queryBeneficialByPackageId(String userPin, Long packageId) {
        logger.info("MyRightsServiceImpl-->queryBeneficialByPackageId userPin={},packageId={}", userPin,packageId);
        com.jd.medicine.b2c.base.export.domain.JsfResult<com.jd.medicine.settlement.purse.export.dto.UserBeneficialPackageDTO> jsfResult = userAccountForAppExportService.queryUserBeneficialPackage(userPin,packageId);
        logger.info("MyRightsServiceImpl-->queryBeneficialByPackageId result={}", JsonUtil.toJSONStringWithDateFormat(jsfResult));
        if(jsfResult.isSuccess() && jsfResult.getData()!=null){
            return jsfResult.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.MyRightsServiceImpl.queryBeneficialByProviderAndPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<UserBeneficialPackageDTO> queryBeneficialByProviderAndPin(String userPin, Integer provider) {
        logger.info("MyRightsServiceImpl-->queryBeneficialByProviderAndPin userPin={},provider={}", userPin,provider);
        JsfResult <List<UserBeneficialPackageDTO>> jsfResult = userBeneficialExportService.queryBeneficialPackage(userPin, provider, null);
        logger.info("MyRightsServiceImpl-->queryBeneficialByProviderAndPin result={}", JsonUtil.toJSONStringWithDateFormat(jsfResult));
        if(jsfResult.isSuccess() && jsfResult.getData()!=null){
            return jsfResult.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.MyRightsServiceImpl.getJDMMemberGrade", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Integer getJDMMemberGrade(String userPin) {
        logger.info("MyRightsServiceImpl-->getJDMMemberGrade userPin={}", userPin);
        JsfResult <Integer> jsfResult = userAccountForAppExportService.getJDMedicineMemberGrade(userPin);
        logger.info("MyRightsServiceImpl-->getJDMMemberGrade result={}", JsonUtil.toJSONStringWithDateFormat(jsfResult));
        if(jsfResult.isSuccess() && jsfResult.getData()!=null){
            return jsfResult.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.MyRightsServiceImpl.queryUserServicePackage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<UserRightPackageExportDTO> queryUserServicePackage(String userPin, Long diagId) {
        logger.info("MyRightsServiceImpl-->queryUserServicePackage userPin={},diagid:{}",userPin,diagId);
        Result<List<UserRightPackageExportDTO>> result = imPageServiceExport.queryUserServicePackage(userPin, diagId);
        logger.info("MyRightsServiceImpl-->queryUserServicePackage result={}",JsonUtil.toJSONString(result));
        if(result!=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
            List<UserRightPackageExportDTO> data = result.getData();
            return data;
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.MyRightsServiceImpl.queryUserCommonService", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<UserRightPackageExportDTO> queryUserCommonServicePackage(String userPin, Long diagId) {
        logger.info("MyRightsServiceImpl-->queryUserCommonServicePackage userPin={},diagid:{}",userPin,diagId);
        Result<List<UserRightPackageExportDTO>> result = imPageServiceExport.queryUserCommonService(userPin, diagId);
        logger.info("MyRightsServiceImpl-->queryUserCommonServicePackage result={}",JsonUtil.toJSONString(result));
        if(result!=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
            List<UserRightPackageExportDTO> data = result.getData();
            return data;
        }
        return null;
    }

    /**
     * 店铺会员服务包领取（oppo需求）
     */
    @Override
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.MyRightsServiceImpl.receiveVenderMemberServicePack", mState = {JProEnum.TP, JProEnum.FunctionError}, ignoreCodes = {"200917"})
    public Boolean receiveVenderMemberServicePack(String userPin, Long servicePackId, Long venderId) {
        RxClientDTO rxClientDTO = ClientUtil.getRxClientDTO(null);
        logger.info("MyRightsServiceImpl#receiveVenderMemberServicePack -> 入参 rxClientDTO={}, venderId={}, servicePackId={}, userPin={}", JsonUtil.toJSONString(rxClientDTO), venderId, servicePackId, userPin);
        Result<Boolean> result = rightsInfoExport.receiveVenderMemberServicePack(rxClientDTO, venderId, servicePackId, userPin);
        logger.info("MyRightsServiceImpl#receiveVenderMemberServicePack -> 返回 result={}", JsonUtil.toJSONString(result));
        if (null != result && StringUtil.isNotBlank(result.getCode()) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && null != result.getData()) {
            return result.getData();
        } else {
            RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
            throw BusinessException.asBusinessException(rpcResultErrorCode);
        }
    }
    /**
     * 店铺会员服务包领取（oppo需求）
     */
    @Override
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.MyRightsServiceImpl.receiveVenderMemberServicePackNew", mState = {JProEnum.TP, JProEnum.FunctionError}, ignoreCodes = {"200917"})
    public Boolean receiveVenderMemberServicePackNew(String userPin, Long servicePackId, Long venderId,String type) {
        RxClientDTO rxClientDTO = ClientUtil.getRxClientDTO(null);
        logger.info("MyRightsServiceImpl#receiveVenderMemberServicePack -> 入参 rxClientDTO={}, venderId={}, servicePackId={}, userPin={}, type={}", JsonUtil.toJSONString(rxClientDTO), venderId, servicePackId, userPin,type);
        Boolean result = RightsInfoExportRpc.receiveVenderMemberServicePackNew(userPin,servicePackId,venderId,type);
        logger.info("MyRightsServiceImpl#receiveVenderMemberServicePack -> 返回 result={}", JsonUtil.toJSONString(result));
        return result;
    }
    /**
     * 是否异步履约成功
     */
    @Override
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.MyRightsServiceImpl.isApplyServicePackageByConfigSucc", mState = {JProEnum.TP, JProEnum.FunctionError}, ignoreCodes = {"200917"})
    public Boolean isApplyServicePackageByConfigSucc(String userPin, Long servicePackId) {
        RxClientDTO rxClientDTO = ClientUtil.getRxClientDTO(null);
        logger.info("MyRightsServiceImpl#isApplyServicePackageByConfigSucc -> 入参 rxClientDTO={},servicePackId={}, userPin={}", JsonUtil.toJSONString(rxClientDTO), servicePackId, userPin);
        Boolean result = RightsInfoExportRpc.isApplyServicePackageByConfigSucc(servicePackId, userPin);
        logger.info("MyRightsServiceImpl#isApplyServicePackageByConfigSucc -> 返回 result={}", result);
        return result;
    }
    /**
     * 是否异步履约成功
     */
    @Override
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.MyRightsServiceImpl.getVenderInfoByServicePackId", mState = {JProEnum.TP, JProEnum.FunctionError}, ignoreCodes = {"200917"})
    public VenderInfoDTO getVenderInfoByServicePackId(Long servicePackId) {
        RxClientDTO rxClientDTO = ClientUtil.getRxClientDTO(null);
        logger.info("MyRightsServiceImpl#isApplyServicePackageByConfigSucc -> 入参 rxClientDTO={},servicePackId={}", JsonUtil.toJSONString(rxClientDTO), servicePackId);
        VenderInfoDTO result = RightsInfoExportRpc.getVenderInfoByServicePackId(servicePackId);
        logger.info("MyRightsServiceImpl#isApplyServicePackageByConfigSucc -> 返回 result={}", result);
        return result;
    }
    /**
     * 店铺会员服务包列表（oppo需求）
     */
    @Override
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.MyRightsServiceImpl.getVenderMemberServicePackCardList", mState = {JProEnum.TP, JProEnum.FunctionError}, ignoreCodes = {"200913"})
    public VenderMemberServicePackListResponseDTO getVenderMemberServicePackCardList(String userPin, Long venderId) {
        RxClientDTO rxClientDTO = ClientUtil.getRxClientDTO(null);
        logger.info("MyRightsServiceImpl#getVenderMemberServicePackCardList -> 入参 rxClientDTO={}, venderId={}, userPin={}", JsonUtil.toJSONString(rxClientDTO), venderId, userPin);
        Result<VenderMemberServicePackListResponseDTO> result = rightsInfoExport.getVenderMemberServicePackCardList(rxClientDTO, venderId, userPin);
        logger.info("MyRightsServiceImpl#getVenderMemberServicePackCardList -> 返回 result={}", JsonUtil.toJSONString(result));
        if (null != result && StringUtil.isNotBlank(result.getCode()) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && null != result.getData()) {
            return result.getData();
        } else {
            RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
            throw BusinessException.asBusinessException(rpcResultErrorCode);
        }
    }
    /**
     * 会员服务包列表（新）
     */
    @Override
    @NhpJProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.MyRightsServiceImpl.getMemberServicePackCardList", mState = {JProEnum.TP, JProEnum.FunctionError}, ignoreCodes = {"200913"})
    public VenderMemberServicePackListResponseDTO getMemberServicePackCardList(String userPin, Long venderId,String type) {
        RxClientDTO rxClientDTO = ClientUtil.getRxClientDTO(null);
        logger.info("MyRightsServiceImpl#getMemberServicePackCardList -> 入参 rxClientDTO={}, venderId={}, userPin={}, type={}", JsonUtil.toJSONString(rxClientDTO), venderId, userPin, type);
        Result<VenderMemberServicePackListResponseDTO> result = rightsInfoExport.getMemberServicePackCardList(rxClientDTO, venderId, userPin,type);
        logger.info("MyRightsServiceImpl#getMemberServicePackCardList -> 返回 result={}", JsonUtil.toJSONString(result));
        if (null != result && StringUtil.isNotBlank(result.getCode()) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && null != result.getData()) {
            return result.getData();
        } else {
            RpcResultErrorCode rpcResultErrorCode = RpcResultErrorCode.buildErrorResult(result);
            throw BusinessException.asBusinessException(rpcResultErrorCode);
        }
    }

    /**
     * 判断是否新人并领取新人权益
     * @param userPin 用户pin
     * @return
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.MyRightsServiceImpl.whetherNewUserAndAutomaticReceiveRights", mState = {JProEnum.TP, JProEnum.FunctionError})
    public NewUserTagDTO whetherNewUserAndAutomaticReceiveRights(String userPin) {
        RxClientDTO rxClientDTO = ClientUtil.getRxClientDTO(null);
        logger.info("MyRightsServiceImpl#whetherNewUserAndAutomaticReceiveRights -> 入参 rxClientDTO={}, userPin={}", JsonUtil.toJSONString(rxClientDTO), userPin);
        try {
            Result<NewUserTagDTO> result = orderRightsExport.whetherNewUserAndAutomaticReceiveRights(rxClientDTO, userPin);
            logger.info("MyRightsServiceImpl#whetherNewUserAndAutomaticReceiveRights -> 返回 result={}", JsonUtil.toJSONString(result));
            if (null != result && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && null != result.getData()) {
                return result.getData();
            }
        } catch (Throwable t) {
            logger.error("MyRightsServiceImpl#whetherNewUserAndAutomaticReceiveRights -> error{}", t.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.MyRightsServiceImpl.haveRights", mState = {JProEnum.TP})
    public Boolean haveRights(OccupyDTO occupyDTO) {
        logger.info("MyRightsServiceImpl-->haveRights|occupyDTO:{}", JsonUtil.toJSONString(occupyDTO));
        Boolean haveRights = null;
        try{
            RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
            Result<Boolean> jsfResult = rightsServiceExport.haveRights(rxClientDTO,occupyDTO);
            logger.info("MyRightsServiceImpl-->haveRights result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
                haveRights = jsfResult.getData();
                logger.info("MyRightsServiceImpl-->haveRights|return:{}", JsonUtil.toJSONString(jsfResult.getData()));
                return haveRights;
            }else{
                logger.info("MyRightsServiceImpl-->haveRights|exception:{}", jsfResult.getMsg());
                return false;
            }
        }catch (Throwable e){
            logger.info("MyRightsServiceImpl-->haveRights|err:{}", e.getMessage());
            return false;
        }
    }

    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.MyRightsServiceImpl.haveRights", mState = {JProEnum.TP})
    public RightsInfoDTO getRightsInfoBySku(RightsInfoDTO param) {
        logger.info("MyRightsServiceImpl-->getRightsInfoBySku|rightsInfoDTO:{}", JsonUtil.toJSONString(param));
        RightsInfoDTO rightsInfoDTO = null;
        try{
            RxClientDTO rxClientDTO = RxClientUtil.getRxClientDTO("");
            Result<RightsInfoDTO> jsfResult = rightsInfoExport.getRightsInfoByThirdBusinessId(rxClientDTO,param);
            logger.info("MyRightsServiceImpl-->getRightsInfoBySku getRightsInfoByThirdBusinessId result:{}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                rightsInfoDTO = jsfResult.getData();
                logger.info("MyRightsServiceImpl-->getRightsInfoBySku|return:{}",rightsInfoDTO == null ? "null" : JsonUtil.toJSONString(jsfResult.getData()));
                return rightsInfoDTO;
            }else{
                logger.info("MyRightsServiceImpl-->getRightsInfoBySku|exception:{}", jsfResult.getMsg());
                return null;
            }
        }catch (Throwable e){
            logger.info("MyRightsServiceImpl-->getRightsInfoBySku|err:{}", e.getMessage());
            return null;
        }
    }

    /**
     * 获取新人权益
     * 传入1则会既查询是否弹框也会记录弹框
     * 传入2则是查询弹框以外的值
     *
     * @param userPin 用户PIN
     * @param source  来源
     * @return 结果
     */
    @Override
    @JProfiler(jKey = "com.jd.newnethp.diag.front.center.service.patient.rights.impl.OrderRightsServiceImpl.getNewUserRight", mState = {JProEnum.TP, JProEnum.FunctionError})
    public NewUserTagDTO getNewUserRight(String userPin, Integer source) {
        //构造客户端参数
        RxClientDTO clientInfo = new RxClientDTO();
        clientInfo.setClient(APP_NAME + "_submitOrder");
        clientInfo.setServerIp(IpUtil.getInet4AddressNoException());
        logger.info("OrderRightsServiceImpl->getNewUserRight,before,userPin:{},source:{},clientInfo:{}", userPin, source, JsonUtil.toJSONString(clientInfo));
        Result<NewUserTagDTO> newUserTagDTOResult = orderRightsExport.whetherNewUser(clientInfo, userPin, source);
        logger.info("OrderRightsServiceImpl->getNewUserRight,after:{}", JsonUtil.toJSONString(newUserTagDTOResult));
        if (newUserTagDTOResult == null || !BusinessErrorCode.SUCCESS.getCode().equals(newUserTagDTOResult.getCode()) || newUserTagDTOResult.getData() == null) {
            logger.error("OrderRightsServiceImpl->getNewUserRight,查询权益失败!");
            return null;
        }
        return newUserTagDTOResult.getData();
    }

}