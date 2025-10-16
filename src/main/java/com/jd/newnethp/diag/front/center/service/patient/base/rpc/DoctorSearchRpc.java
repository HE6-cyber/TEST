package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorForPageDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorListParamDTO;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.HospitalDoctorSearchParamDTO;
import com.jd.nethp.algorithm.engineering.search.export.domain.SearchResultDto;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.qrcode.DoctorQrCodeClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.*;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.resource.NethpDoctorResourceAggrDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.resource.NethpDoctorResourceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.resource.reception.ReceptionRequirementsDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 医生搜索rpc
 *
 * @author jinxin25
 * @date 2018-12-25 14:12
 */
public interface DoctorSearchRpc {

    /**
     * 搜索医生列表
     *
     * @param doctorListParamDTO
     * @param pageIndex
     * @param pageSize
     * @return DoctorForPageDTO
     */
    DoctorForPageDTO searchDoctorList(DoctorListParamDTO doctorListParamDTO, int pageIndex, int pageSize);

    DoctorForPageDTO searchDoctorListForPrivate(HospitalDoctorSearchParamDTO doctorListParamDTO, int pageIndex, int pageSize);

    /**
     * 批量查询医生详情
     *
     * @param doctorPins 医生PIN集合
     * @return 医生基本信息
     */
    List<DoctorBaseDTO> queryBaseInfoByPins(List<String> doctorPins);

    /**
     * 判断医生是否为私域医生
     *
     * @param clientParam 入参
     * @param nhpClientInfo 客户端信息
     * @return true 私域医生 false 公域医生
     */
    DoctorBaseInfoClientDTO queryDoctorBaseInfoByDocId(DoctorDetailClientParam clientParam, NhpClientInfo nhpClientInfo);

    /**
     * 批量查询医生详情
     *
     * @param doctorIds 医生id集合
     * @param tenantId 租户id
     * @return 医生基本信息
     */
    List<DoctorInfoClientDTO> queryDoctorInfoByIdList(List<Long> doctorIds, String tenantId);

    /**
     * 搜索医生列表 出参包含预问诊预期管理信息的
     *https://cf.jd.com/pages/viewpage.action?pageId=198878433
     * @param nethpDoctorResourceQueryClientParam
     * @return DoctorForPageDTO
     */
    ReceptionRequirementsDTO queryDoctorReceptionRequirementsDTO(NethpDoctorResourceQueryClientParam nethpDoctorResourceQueryClientParam);

    /**
     * 查询医生详情
     * @param doctorDetailClientParam 查询参数
     * @return 医生详情
     */
    DoctorInfoDetailClientDTO queryDoctorInfoByDocId(DoctorDetailClientParam doctorDetailClientParam);

    /**
     * 根据医生pin查询医生详情
     *
     * @param doctorDetailClientParam 查询参数
     * @return 医生详情
     */
    DoctorInfoDetailClientDTO queryDoctorInfoByDocPin(DoctorDetailClientParam doctorDetailClientParam);

    /**
     * 根据医生pin 查询医生信息
     * @param
     * @param tenantId
     * @return
     */
    List<DoctorInfoClientDTO> queryDoctorInfoByPinList(List<String> doctorPins, String tenantId);

    /**
     * 根据skuId查询医生信息
     * @param doctorDetailClientParam 查询参数
     * @return 医生详情
     */
    DoctorInfoDetailClientDTO queryDoctorInfoBySkuId(DoctorServiceQueryClientParam doctorDetailClientParam);

    /**
     * 根据pin和租户ID查询医生基本信息（不包含医生服务、医生标签信息   pin+租户ID）
     * @param clientParam
     * @return
     */
    DoctorBaseInfoClientDTO queryDoctorBaseInfo(DoctorDetailClientParam clientParam);

    /**
     * 查询医生服务信息
     *
     * @param clientParam   医生条件
     * @return 医生服务列表
     */
    List<DoctorOpenServiceClientDTO> queryDoctorServiceByDocId(DoctorServiceQueryClientParam clientParam);

    /**
     * 根据医生pin 查询医生信息,可能返回多条医生信息
     * @param
     * @param tenantId
     * @return
     */
    List<DoctorInfoClientDTO> queryDoctorInfoByPinListEs(Set<String> doctorPins, String tenantId);

    List<DoctorInfoClientDTO> queryDoctorInfoByDoctorIdListEs(DoctorListClientParam doctorListClientParam);

    /**
     * 通过参数查询主数据
     * 返回乱序
     * 注意:PageSize 与 gaoyanguo 确认可以为200
     *
     * @param doctorListClientParam
     * @return
     */
    List<DoctorInfoClientDTO> queryDoctorInfoByEsParam(DoctorListClientParam doctorListClientParam);

    /**
     * 根据SKUID查询医生服务信息(skuId+租户)
     * @param clientParam
     * @return
     */
    DoctorServiceInfoClientDTO queryDoctorServiceBySkuId(DoctorServiceQueryClientParam clientParam);

    /**
     * 从es通过医生id查询医生信息
     * 支持查询测试医生
     * 支持不限制医生数量查询，最大支持200，超过200分批查询
     *
     * @param doctorIds 医生id集合
     * @param status 医生状态 -1不限制状态查询
     * @param baseTestDoctor 是否是测试医生 0 否 1 是 -1 不限制;如果未传，自动根据环境区分
     * @param tenantId 租户id
     * @return 医生列表
     */
    List<DoctorInfoClientDTO> queryDoctorInfoByIdsForEs(List<Long> doctorIds, Integer status, Integer baseTestDoctor, String tenantId);

    /**
     * 人医列表搜索
     * 接口文档：https://cf.jd.com/pages/viewpage.action?pageId=1070193580
     *
     * @param sceneCode 场景code
     * @param paramMap 入参map
     * @return
     */
    SearchResultDto humanDoctorSearch(String sceneCode, Map<String, Object> paramMap);

    /**
     * 缓存-根据pin查询医生二维码(pin+租户Id)
     */
    DoctorQrCodeClientDTO queryDoctorQrCode(DoctorQrCodeClientParam doctorQrCodeClientParam);

    /**
     *  根据医生id查询咨询师特有数据
     * @param doctorDetailClientParam
     * @return
     */
    NethpDoctorResourceAggrDTO querConsultantResourceAggrDTO(NethpDoctorResourceQueryClientParam doctorDetailClientParam);

    /**
     * 批量查询医生基本信息
     * @param param
     * @return
     */
    List<NethpDoctorCombinedDTO> queryDoctorListFromCache(DoctorBatchClientParam param);

    /**
     * 查询医生资源数据列表
     * @param param
     * @return
     */
    List<NethpDoctorResourceClientDTO> queryDoctorResource(NethpDoctorResourceQueryClientParam param);


}