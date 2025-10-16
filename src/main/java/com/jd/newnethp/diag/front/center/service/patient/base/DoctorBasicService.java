package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorTagSearchDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.*;
import com.jd.newnethp.diag.front.center.service.patient.base.param.*;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;

import java.util.List;
import java.util.Map;

/**
 * 医生基础信息服务
 */
public interface DoctorBasicService {

    /**
     * 通用查询医生详情接口
     *
     * @param queryDoctorDetailParam 查询入参
     * @return 医生详情
     */
    Map<String, Object> commonQueryDoctorDetail(QueryDoctorDetailParam queryDoctorDetailParam);

    /**
     * 医生详情新接口
     * 废弃！使用com.jd.newnethp.diag.front.center.service.doctordetail.DoctorDetailInfoService#getDoctorMainDetail
     * @param queryDoctorDetailParam 请求参数
     * @return
     */
    @Deprecated
    DoctorDetailConfigDTO getDoctorDetailData(QueryDoctorDetailParam queryDoctorDetailParam);

    /**
     * 根据订单ID查询医生详情
     *
     * @param queryDoctorDetailParam 请求参数
     * @return
     */
    DoctorDetailConfigDTO getDoctorDetailDataByOrderId(QueryDiagDoctorDetailParam queryDoctorDetailParam);

    /**
     * 查询医生主页非核心信息
     * @param queryDoctorDetailParam 请求参数
     * @return
     */
    DoctorOtherInfoDTO getDoctorOther(QueryDoctorDetailParam queryDoctorDetailParam);

    /**
     * 查询黄页医生非核心信息
     * @param queryDoctorOtherParam 请求参数
     * @return
     */
    YellowPageDoctorOtherInfoDTO getYellowPageDoctorOther(QueryYellowPageDoctorOtherParam queryDoctorOtherParam);

    /**
     * 处理医生标签
     * 从主数据查出医生打标原数据，处理后返回给前端指定格式
     * 医生打标Map<打标type, 同一type的打标数据集合>
     * 打标type：1-医生分类；2-营销标签；6-医生特征标签
     * cofingKey-DUCC配置结构：
     * {
     *     "6":{
     *         "10139":{
     *             "tagType":4,
     *             "tagContent":"自营医生",
     *             "tagUrl":"",
     *             "tagBackgroundUrl":"",
     *             "tagSort":3
     *         }
     *     }
     * }
     *
     * @param tagMap 主数据医生打标数据
     * @param configKey ducc配置key
     * @return 处理后的医生标签
     */
    List<DoctorTagDTO> processDoctorTag(Map<Integer, List<DoctorTagClientDTO>> tagMap, String configKey);

    /**
     * 医生打标bean转换
     *
     * @param tagMap 主数据医生打标数据
     * @return 转换结果
     */
    Map<Integer, List<DoctorTagClientDTO>> doctorTagBeanConvert(Map<Integer, List<DoctorTagSearchDTO>> tagMap);

    Map<Integer, List<DoctorTagClientDTO>> doctorTagBeanConvertNew(Map<Integer, List<com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO>> tagMap);

    /**
     * 根据医生sku查询埋点相关信息
     * @return
     */
    DoctorSkuReportLogDTO getReportLogByDoctorSku(QuerySkuReportLogParam querySkuReportLogParam);

    /**
     * 本地生活获取医生信息
     *
     * @param queryDoctorDetailParam 请求参数
     * @return
     */
    DoctorDetailConfigDTO getDoctorDetailDataForLocalLife(QueryDoctorDetailParam queryDoctorDetailParam);

    /**
     * 获取医生详情
     * @param param
     * @return
     */
    DoctorInfoDetailClientDTO getDoctorDetail(DoctorDetailClientParam param);


    /**
     * 查询医生服务详情
     *
     * @param queryDoctorDetailParam 请求参数
     * @return
     */
    DoctorDetailConfigDTO getDoctorBaseServiceInfo(QueryDoctorDetailParam queryDoctorDetailParam);

    /**
     * 通用查询公私域医生详情
     *
     * @param generalQueryDoctorDetail 查询入参
     * @return 医生详情
     */
    DoctorDetailDTO generalQueryDoctorDetail(GeneralQueryDoctorDetailParam generalQueryDoctorDetail);
}