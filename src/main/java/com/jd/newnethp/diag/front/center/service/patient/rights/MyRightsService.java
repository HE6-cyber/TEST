package com.jd.newnethp.diag.front.center.service.patient.rights;

import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialPackageDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.UserRightPackageExportDTO;
import com.jd.newnethp.diag.review.center.export.dto.*;
import com.jd.newnethp.diag.review.center.export.dto.NewUserTagDTO;

import java.util.List;
import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author guoyantao
 * @date 2020-05-16 22:44
 */
public interface MyRightsService {

    /**
     * 获取一个可用的权益id
     * @param userPin
     * @param packageId
     * @param daigType
     * @return
     */
    Long getOneBeneficialIdByPackageIdAndDiagType(String userPin,Long packageId,Integer daigType);

    /**
     * 根据权益包id查询权益信息
     * @param userPin
     * @param packageId
     * @return
     */
    UserBeneficialPackageDTO queryBeneficialByPackageId(String userPin, Long packageId);

    /**
     * 根据userPin和provider查询权益
     * @param userPin
     * @param provider
     * @return
     */
    List<UserBeneficialPackageDTO> queryBeneficialByProviderAndPin(String userPin,Integer provider);

    Integer getJDMMemberGrade(String userPin);

    /**
     * 获取用户加医按钮信息
     * @param userPin
     * @param diagId
     * @return
     */
    List<UserRightPackageExportDTO> queryUserServicePackage(String userPin, Long diagId);

    /**
     * 获取用户互医按钮
     * @param userPin
     * @param diagId
     * @return
     */
    List<UserRightPackageExportDTO> queryUserCommonServicePackage(String userPin, Long diagId);

    /**
     * 店铺会员服务包领取（oppo需求）
     * @param userPin 用户pin
     * @param servicePackId 服务包id
     * @param venderId 商家id
     * @return
     */
    Boolean receiveVenderMemberServicePack(String userPin, Long servicePackId, Long venderId);
    /**
     * 店铺会员服务包领取（oppo需求）
     * @param userPin 用户pin
     * @param servicePackId 服务包id
     * @param venderId 商家id
     * @return
     */
    Boolean receiveVenderMemberServicePackNew(String userPin, Long servicePackId, Long venderId,String type);
    /**
     * 是否异步履约成功
     * @param userPin 用户pin
     * @param servicePackId 服务包id
     * @return
     */
    Boolean isApplyServicePackageByConfigSucc(String userPin, Long servicePackId);
    /**
     * 查询店铺导诊语接口
     * @param servicePackId 服务包id
     * @return
     */
    VenderInfoDTO getVenderInfoByServicePackId(Long servicePackId);
    /**
     * 店铺会员服务包列表（oppo需求）
     * @param userPin 用户pin
     * @param venderId 商家id
     * @return
     */
    VenderMemberServicePackListResponseDTO getVenderMemberServicePackCardList(String userPin, Long venderId);
    /**
     * 会员服务包列表（新）
     * @param venderId 店铺属性（店铺ID）  用户属性（校园用户（58） 陪伴用户（62）） 京享值（不传）
     * @param userPin 用户pin
     * @param type 用户属性 1：店铺属性 2：用户属性 3：京享值
     * @return
     */
    VenderMemberServicePackListResponseDTO getMemberServicePackCardList(String userPin, Long venderId,String type);

    /**
     * 判断是否新人并领取新人权益
     * @param userPin 用户pin
     * @return
     */
    NewUserTagDTO whetherNewUserAndAutomaticReceiveRights(String userPin);

    /**
     * 是否有权益
     * @param occupyDTO
     * @return
     */
    Boolean haveRights(OccupyDTO occupyDTO);

    /**
     * 获取权益码
     * @param param
     * @return
     */
    RightsInfoDTO getRightsInfoBySku(RightsInfoDTO param);

    /**
     * 获取新人权益
     *
     * @param userPin 用户PIN
     * @param source  来源
     * @return 结果
     */
    NewUserTagDTO getNewUserRight(String userPin, Integer source);

}