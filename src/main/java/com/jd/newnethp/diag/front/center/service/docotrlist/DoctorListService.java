package com.jd.newnethp.diag.front.center.service.docotrlist;

import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.domain.QueryDoctorListParam;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.CommonQueryDoctorListParam;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListResultDTO;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.SortParam;

import java.util.List;
import java.util.Map;

/**
 * 医生列表逻辑
 *
 * @author pengdeman
 */
public interface DoctorListService {

    /**
     * 查询医生列表
     *
     * @param queryDoctorListParam 入参
     * @return
     */
    DoctorListResultDTO queryDoctorList(QueryDoctorListParam queryDoctorListParam);

    /**
     * 通用查询医生列表接口
     * 分两种情况：1：网关接口通过场景入参查询医生列表
     *           2：代码内调用可以直接传入医生id
     *
     * @param param 入参
     *        useScene 场景值必填，为了分析流量入口和确定配置
     *        pageIndex 不传默认1
     *        pageSize 不传默认10
     *        doctorIds 医生id集合，可直接传入医生id查询列表信息
     * @return 医生列表信息
     */
    DoctorListResultDTO commonQueryDoctorList(CommonQueryDoctorListParam param);

    /**
     * 依托医生列表框架获取医生列表信息-新版本
     *
     * @param config                 医生列表配置
     * @param doctorIds              医生id集合
     * @param doctorInfos            医生列表信息
     * @param doctorListSearchSuppor  医生列表框架支持
     * @param sortParamList 排序参数
     * @return 医生列表信息
     */
    List<DoctorListItemDTO> queryDoctorListFrame(String config, List<Long> doctorIds, List<DoctorInfoClientDTO> doctorInfos, DoctorListSearchSupportDTO doctorListSearchSuppor, List<SortParam> sortParamList);

    /**
     * 多线程执行医生列表组件
     *
     * @param doctorListComponentList 医生列表组件集合
     * @param doctorInfoList 医生信息集合
     * @param doctorListSearchSuppor 医生列表框架支持
     * @param doctorItemList 医生列表返回数据
     */
    void multithreadExecuteComponent(List<String> doctorListComponentList, List<DoctorInfoClientDTO> doctorInfoList, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList);

    /**
     * 将主数据的医生信息构建成医生列表的医生信息入参
     *
     *
     * @param doctorInfoClients 主数据接口的医生信息
     * @return 医生列表的医生信息入参
     */
    Map<Long, DoctorDetailInfoDTO> buildDoctorDetailInfoForDoctorList(List<DoctorInfoClientDTO> doctorInfoClients);

    /**
     * 根据医生pin集合获取医生基本信息
     *
     * 该方法不能查询出测试医生,应该废弃
     *
     * @param doctorPinList 医生列表配置
     * @return 医生基本信息
     */
    @Deprecated
    List<DoctorBaseDTO> queryBaseInfoByPins(List<String> doctorPinList);

    class ContextKey {
        /**
         * 框架内部的上下文内容
         */
        public final static  String FRAME_DOCTOR_INFO_CLIENTS = "frame.doctorInfoClients";
        /**
         * 医院简称第一条
         * key:医院id
         * value:医院简称第一条
         */
        public final static  String HOSPITAL_DESC_ONE_MAP = "frame.hospitalDescOneMap";
    }

    /**
     * 查询自定义的医生信息,如根据权益ID查询绑定的医生列表
     * 再根据医生id和配置进行构建
     *
     * 后续统一使用commonQueryDoctorList接口，此接口不要使用
     */
    @Deprecated
    DoctorListResultDTO queryCustomDoctorList(String pin, Integer pageIndex, Integer pageSize,Integer channel, Map paramMap);

    /**
     * 分批查询 医生数据
     *
     * @param doctorIds
     * @param tenantType
     * @param sortParamList
     * @return
     */
    List<DoctorInfoClientDTO> queryBaseInfoByIds(List<Long> doctorIds, String tenantType, List<SortParam> sortParamList);

    /**
     * 查询通天塔医生列表
     * @param param
     * @return
     */
    DoctorListResultDTO queryBabelDoctorList(QueryDoctorListParam param);

}
