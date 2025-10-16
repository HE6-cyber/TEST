package com.jd.newnethp.diag.front.center.service.patient.plus.rpc;

import com.jd.health.management.platform.employee.export.dto.DiagInfoDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.terse.UserRightItemStandardDTO;
import com.jd.health.management.platform.employee.export.param.DiagInfoParam;
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam;
import com.jd.health.management.platform.employee.export.param.terse.QueryUserRightItemParam;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.settlement.purse.export.dto.*;

import java.util.List;

/**
 * 查询用户可用的plus权益
 *
 * @author wangyongpeng11
 * @date 2019-12-20 16:32
 */
public interface UserAccountForAppExportServiceRpc {
    /**
     * 查询用户可用的plus权益
     * @param userPin
     * @return JsfResult<List<UserBeneficialDTO>>
     */
    List<UserBeneficialDTO> queryUseableJdPlusBeneficials(String userPin);
    /**
     * 查询用户权益（带包信息）
     * @param param
     * @return
     */
    List<UserServicePackageAllFieldDTO> queryUserServicePackageAllFieldDTO(UserServicePackageCommonParam param);
    /**
     * 查询老年机可以的权益
     * @param userPin
     * @return
     */
    List<UserBeneficialDTO> queryUsableOldPeopleBeneficial(String userPin);
    /**
     * 查询用户权益包
     */
    UserBeneficialPackageDTO queryFamilyDoctorBeneficialPackage(String userPin, Long packageId);

    /**
     *
     * @param pin
     * @param snCode
     * @return
     */
    Long getVideoBeneficialIdBySN(String pin, String snCode);

    /**
     *
     * @param pin
     * @param snCode
     * @param firmSeq
     * @return
     */
    Long getVideoBeneficialId(String pin, String snCode,Integer firmSeq);

    /**
     * 查询权益数据
     * @param userPin 用户
     * @param beneficialProvider 类型
     * @param orderId 订单好
     * @return权益信息
     */
    List<UserBeneficialPackageDTO> queryBeneficialPackage(String userPin, Integer beneficialProvider, Long orderId);

    /**
     * 根据 传入的权益id和 pin返回主pin
     * @param userPin
     * @param beneficialId
     * @return
     */
    String queryPrimaryPin(String userPin, Long beneficialId);

    /**
     *
     * @param servicePackageId
     * @return
     */
    UserAccountInfoDTO queryBeneficalByServicePackageId(Long servicePackageId);

    /**
     * 根据用户pin和provider查询用户权益
     *
     * @param userPin
     * @param beneficialProvider
     * @return
     */
    List<UserBeneficialDetailDTO> queryUserBeneficialPackageByProvider(String userPin, Integer beneficialProvider);

    /**
     * 查询权益详情
     *
     * @param userPin      用户PIN
     * @param beneficialId 权益ID
     */
    UserBeneficialDTO queryBeneficial(String userPin, Long beneficialId);

    /**
     * 获取家庭服务卡权益接口
     *
     * @param userPin      用户pin
     * @param openRx       处方
     * @param beneficialId 权益ID
     * @return 权益集合
     */
    List<UserBeneficialDTO> queryUseableBeneficials(String userPin, Integer openRx, Long beneficialId);

    /**
     * 根据权益项id查询权益项配置id
     * @param param
     * @return
     */
    UserRightItemStandardDTO queryStandardUserRightItemInfo(QueryUserRightItemParam param);


    /**
     * 按订单查询用户的问诊权益摘要信息【ES查询】，这个接口只会返回互医的权益(即权益侧的二级分类只为2)
     * @param userPin
     * @param orderId
     * @return
     */
    List<UserBeneficialSummaryInfoDTO> queryDiagBeneficialByOrderES(String userPin, Long orderId);

    /**
     * 按照orderId查询权益列表，这个接口可以返回互医和非互医的权益
     *
     * @param userPin
     * @param orderId
     * @return
     */
    List<UserBeneficialDTO> queryOwnBeneficialsByOrderId(String userPin, Long orderId);

    /**
     * 根据权益id查询问诊单
     * @param param
     * @return
     */
    DiagInfoDTO queryLastDiagInfoByBeneficialId(DiagInfoParam param);

    /**
     * 检查是否有分可以兑换plus权益
     * @param userPin
     * @return
     */
    Boolean canExchangePlusRights(String userPin);

}
