package com.jd.newnethp.diag.front.center.service.patient.base;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorListParamDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorAllInfo;
import com.jd.newnethp.diag.front.center.export.dto.QueryDoctorPhoneDiagServiceParam;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.QueryHospitalServiceParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.CouponDoctorPinDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.FastServiceDoctorBaseDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallDoctorDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.sensitive.SensitiveDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDepartmentParam;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDiagServiceDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.CheckDoctorOpenServiceDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.ReceiveCouponBatchRequest;
import com.jd.newnethp.diag.front.center.service.patient.base.param.SearchDoctorListFromESParam;
import com.jd.newnethp.diag.front.center.service.patient.card.param.ParamContext;
import com.jd.newnethp.diag.patient.center.export.core.dto.CmpPictureDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponDoctorPinVO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.ReceiveCouponRequest;
import com.jd.newnethp.trade.center.export.core.param.ArchivesInfoParam;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.servicepackage.ServicePackageClientDTO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 医生底层服务
 *
 * @author xuheng
 * @date 2019-01-10 10:28
 */
public interface DoctorBaseInfoService {

    /**
     * 搜索医生列表
     *
     * @param doctorListParamDTO
     * @param pageIndex
     * @param pageSize
     * @return DoctorSearchResultDTO
     */
    DoctorSearchResultDTO searchDoctorList(DoctorListParamDTO doctorListParamDTO, int pageIndex, int pageSize);

    /**
     * 获取医生详情
     *
     * @param param
     * @return
     */
    DoctorDetailDTO queryDoctorDetail(DoctorDetailParam param, JSONObject jsonObject);

    /**
     * 搜索联想热度
     * @param querySentence
     * @param siteId
     * @return
     */
    SearchCountDTO getSearchCount(String querySentence, String siteId);

    /**
     * 搜索医生列表(医生白名单依赖主数据)
     * @param searchDoctorListFromESParam
     * @return
     */
    Pagination<DoctorSearchFromESDTO> searchDoctorListFromES(SearchDoctorListFromESParam searchDoctorListFromESParam);

    /**
     * 查询慢病服务详情页
     *
     * @param doctorId
     * @param doctorServiceGroupId
     * @return
     */
    DoctorSlowDiseaseDetailDTO queryDoctorSlowDiseaseDetail(Long doctorId, Integer doctorServiceGroupId);

    /**
     * 添加查询优惠券信息
     *
     * @param doctorInfo
     * @param pin
     * @return
     */
    DoctorSearchResultDTO addcouponInfo(DoctorSearchResultDTO doctorInfo,String pin);

    /**
     * 获取医生要排除 优惠卷
     * @param pin
     * @return
     */
    Map<Long, Set<Long>> getUserNotFindCouponByDoctorList(Set<Long> doctorIdList, String pin);

    /**
     * 查询可领取优惠券信息
     *
     * @param couponForSkus
     * @return
     */
    List<CouponDoctorPinVO> queryCouponsBySkus(List<CouponForSkuDTO> couponForSkus);

    /**
     * 查询可领取优惠券信息
     *
     * @param couponForSkus
     * @return
     */
    List<CouponDoctorPinDTO> queryCouponsBySkus1(List<CouponForSkuDTO> couponForSkus);

    /**
     * 领取优惠券
     * @param request
     * @return
     */
    Boolean receiveCoupon(ReceiveCouponRequest request);

    /**
     * 查询医生问诊记录聊天详情
     *
     * @param orderId
     * @return
     */
    List<SensitiveDTO> querySensitiveDiagDetial(Long orderId,Long pageIndex, Long pageSize);

    /**
     * 设置 多条/单条 Diag隐私或公开
     *
     * @param orderId
     * @param visiable
     * @param blockReason
     * @return Boolean
     */
    Boolean shieldDiags(Long orderId, Long visiable, String blockReason);

    /**
     * 完善患者信息
     *
     * @param userPin
     * @param archivesInfoParam
     * @return
     */
    Boolean completePatientInfo(String userPin, ArchivesInfoParam archivesInfoParam);

    /**
     * 根据SKUID 来获取医生信息
     *
     * @param skuId SKUID
     * @return 医生信息
     */
    DoctorAllInfo getDoctorBySkuId(Long skuId);

    /**
     * 根据医生id和上线渠道查询服务包列表
     * @param docId 医生ID
     * @param onLineChannelName 上线渠道
     * @return
     */
    List<ServicePackageClientDTO> queryServicePackageListByDocIdAndChannel(Long docId, String onLineChannelName);

    /**
     * 获取医生电话问诊服务列表
     * @param doctorId
     * @param tenantType
     * @param userPin  患者pin
     * @param submitBusinessScene 提单场景值
     * @return
     */
    List<DoctorPhoneDiagDTO> queryDoctorPhoneDiagServiceList(QueryDoctorPhoneDiagServiceParam queryDoctorPhoneDiagServiceParam);

    /**
     * 获取医生电话问诊服务列表
     * @param doctorId
     * @param tenantType
     * @param userPin  患者pin
     * @return
     */
    List<DoctorDiagServiceDTO> getDoctorDiagServiceList(Long doctorId, String tenantType, String userPin);

    /**
     * 获取医生的排班表
     * 患者查询医生排班模板 ，并按时段切分，并除去了不能预约的时段（已预约时段和医生停诊的时段 且 剩余时长小于服务所需时长）
     */
    List queryDoctorPhoneDiagScheduleList(DoctorScheduleQueryParam doctorScheduleQueryParam);


    /**
     * 医生列表中获取查询快速问诊/新人免费问诊坑位
     * @param userPin 用户pin
     * @return 坑位信息
     */
    List<CmpPictureDTO> queryDoctorListWzWindow(String userPin);

    /**
     * 医生黄页邀请医生接口
     *
     * @param userPin 邀请人用户pin
     * @param inviteDoctorId 邀请医生id
     * @return 邀请结果 true邀请成功 false已邀请
     */
    Boolean inviteDoctor(String userPin, String inviteDoctorId);

    /**
     * 判断是否为私域医生
     *
     * @param clientParam 入参
     * @param nhpClientInfo 客户端信息
     * @return true 私域医生 false 公域医生
     */
    Boolean judgePrivateDoctor(DoctorDetailClientParam clientParam, NhpClientInfo nhpClientInfo);

    /**
     * 批量领取优惠券
     * @param param
     * @return
     */
    Boolean receiveCouponBatch(ReceiveCouponBatchRequest param);
    /**
     * 校验医生是否开通某个服务
     *
     * @param doctorPin 医生pin
     * @param tenantId 租户id
     * @param serviceTypeId 服务类型
     * @param businessTypeId 业务类型
     * @param sceneCode 场景code
     * @return 检验结果
     */
    CheckDoctorOpenServiceDTO checkDoctorOpenService(String doctorPin, String tenantId, Integer serviceTypeId, Integer businessTypeId, String sceneCode);

    /**
     * 校验医生医生是否展示 便捷复诊服务
     * @param doctorId
     * @param userPin
     * @return
     */
    Boolean checkDoctorShowFastService(Long doctorId, String userPin);

    /**
     * 便捷复诊服务 提单页面获取医生信息
     * @param doctorId
     * @return
     */
    FastServiceDoctorBaseDTO getFastServiceDoctorBaseInfo(Long doctorId);

    /**
     * 搜索医生列表-改
     *
     * @param doctorListParamDTO
     * @param pageIndex
     * @param pageSize
     * @return DoctorSearchResultDTO
     */
    DoctorSearchResultDTO searchDoctorListContext(DoctorListParamDTO doctorListParamDTO, int pageIndex, int pageSize,ParamContext paramContext);

    /**
     * 判断是否存在新人优惠券
     *
     * @param batchIds 可领取券批次id
     * @param pin 患者pin
     * @param tenantType 租户类型
     * @return 是否存在新人优惠券
     */
    Boolean judgeNewUserCoupon(List<Long> batchIds, String pin, String tenantType);


    /**
     * 查询医生列表(门诊加号)
     *
     * @param queryHospitalServiceParam 查询入参
     * @return
     */
    Boolean queryHospitalService(QueryHospitalServiceParam queryHospitalServiceParam);



    /**
     * 查询医生信息列表
     *
     * @param hallDepartmentParam 入参
     * @return 医生列表
     */
    List<HallDoctorDTO> queryDoctorListByScene(HallDepartmentParam hallDepartmentParam);
}