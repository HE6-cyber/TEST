package com.jd.newnethp.diag.front.center.service.doctor.base.rpc;

import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.common.Pagination;
import com.jd.pop.nethp.base.export.dto.*;
import com.jd.pop.nethp.base.export.param.DoctorEsBaseQueryParam;
import com.jd.pop.nethp.base.export.param.YellowPagesDoctorQueryParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorListClientParam;
import com.jdh.nethp.doctor.base.client.page.EsSearchPagination;

import java.util.List;

/**
 * 请填写类的描述
 *
 * @author chaijin12
 * @date 2020-02-06 18:04
 */
public interface DoctorInfoForSearchExportServiceRpc {

    /**
     * 查询医生基本信息接口
     *
     * @param doctorPin
     * @return
     */
    DoctorBaseDTO queryDoctorInfoByPin(String doctorPin);

    /**
     * 查询医生完整信息接口
     *
     * @param docId
     * @param clientInfo
     * @return
     * @throws Exception
     */
    DoctorIncludeExtendsInfoDTO queryDoctorAndExtendsByDocId(Long docId, JSFClientInfo clientInfo) throws Exception;

    /**
     * 根据医生id查询医生基本信息
     *
     * @param doctorId
     * @return
     */
    DoctorBaseDTO queryDoctorInfoByDoctorId(Long doctorId);

    /**
     * 查询医生基本信息
     *
     * @param doctorId
     * @return
     */
    DoctorInfoDetailDTO queryDoctorDetailByDoctorId(Long doctorId, List<Integer> businessTypeList);

    /**
     * 获取医生详情
     *
     * @param doctorId
     * @param serviceType
     * @param businessTypeList
     * @return
     */
    DoctorInfoDetailDTO queryDoctorDetail(Long doctorId, Integer serviceType, List<Integer> businessTypeList);

    /**
     * 从主数据查询医生列表信息(或者医生白名单)
     * <p>
     * https://cf.jd.com/pages/viewpage.action?pageId=164573123 （10，从es查询医生数据）
     *
     * @param param 从es中查询医生，基础查询对象
     * @return 医生详情
     */
    Pagination<DoctorBaseDTO> pageFromEs(DoctorEsBaseQueryParam param);

    /**
     * 查询黄页医生详情
     *
     * @param yellowPagesDoctorQueryParam
     * @param clientInfo
     * @return
     */
    YellowPagesDoctorDTO queryYellowPagesDoctorDetail(YellowPagesDoctorQueryParam yellowPagesDoctorQueryParam, JSFClientInfo clientInfo);

    /**
     * 根据虚拟类型查询虚拟医生信息
     *
     * @param fictitiousType
     * @return
     */
    DoctorDiagDTO getVirtualDoctor(Integer fictitiousType);

    /**
     * 根据虚拟类型查询虚拟医生信息
     *
     * @param fictitiousType
     * @param serviceType
     * @param businessType
     * @param sceneCode
     * @return
     */
    DoctorSKUDTO getVirtualDoctorSku(Integer fictitiousType, Integer serviceType, Integer businessType, String sceneCode);

    /**
     * 根据医生ID查询医生服务类型
     *
     * @param doctorId
     * @return
     */
    List<DoctorServiceInfoDTO> queryDoctorServiceInfoByDoctorId(Long doctorId);

    /**
     * 查询医生信息es
     * @param param
     */
    EsSearchPagination<DoctorInfoClientDTO> queryDoctorInfoListBySearchAfter(DoctorListClientParam param);

}