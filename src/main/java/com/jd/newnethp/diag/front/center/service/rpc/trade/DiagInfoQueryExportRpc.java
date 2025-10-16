package com.jd.newnethp.diag.front.center.service.rpc.trade;

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.newnethp.diag.front.center.common.domain.DiagOrderListInnerParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiseaseDescDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListForDoctorPlatDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagChangeNumParam;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListForDoctorPlatParam;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.newnethp.trade.center.identify.export.dto.AliveDiagInfo;
import com.jd.newnethp.trade.center.identify.export.dto.CriticalDiagInfo;
import com.jd.newnethp.trade.center.identify.export.dto.DiagDoctorUserRelationInfo;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorPatientDiagParam;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorUserRelationParam;
import com.jd.newnethp.trade.center.identify.export.param.QueryRecentDiagInfoParam;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/6/27 21:16
 */
public interface DiagInfoQueryExportRpc {

    @Deprecated
    DiagInfoDTO getDiagInfoByDiagIdAndUserPin(Long diagId, String userPin);

    @Deprecated
    DiagInfoDTO getDiagInfoByOrderIdAndUserPin(Long orderId, String userPin);

    /**
     * 查询问诊单信息
     * @param queryEsListParam
     * @return
     */
    Pagination<QueryDiagListDTO> queryNethpDiagInfoList(QueryEsListParam queryEsListParam);

    /**
     * 查询医生进行中的问诊单
     * @param doctorIdList
     * @return
     */
    List<AliveDiagInfo> queryDoctorDiagCount(List<Long> doctorIdList, List<Integer> diagTypeList);

    /**
     * 查询问诊单信息
     * @param queryDoctorUserRelationParam
     * @return
     */
    List<DiagDoctorUserRelationInfo> queryDoctorUserRelations(QueryDoctorUserRelationParam queryDoctorUserRelationParam);

    /**
     * 查询医生12小时内问诊单信息
     * @param queryRecentDiagInfoParam
     * @return
     */
    List<CriticalDiagInfo> queryRecentDiagInfoList(QueryRecentDiagInfoParam queryRecentDiagInfoParam);
    /**
     * 查询医生问诊单列表
     * @param doctorId
     * @return
     */
    List<CriticalDiagInfo> getDoctorDiagList(Long doctorId);

    /**
     *根据用户pin和医生id查询用户未评论的问诊单列表(未评论)
     * @param diagOrderListInnerParam
     * @return
     */
    List<QueryDiagListDTO>  queryDiagInfoList(DiagOrderListInnerParam diagOrderListInnerParam);

    /**
     * 获取指定医患问诊单数据列表
     * @param queryDoctorPatientDiagParam
     * @return
     */
    List<QueryDiagListDTO> queryDiagInfoList(QueryDoctorPatientDiagParam queryDoctorPatientDiagParam);

    /**
     * 查询疾病资料已变更次数
     *
     * @param diagChangeNumParam
     * @return
     */
    Integer queryDataChangeNum(DiagChangeNumParam diagChangeNumParam);

    /**
     *
     * @param param
     * @return
     */
    Pagination<QueryDiagListForDoctorPlatDTO> queryNethpDiagInfoListForDoctorPlat(QueryEsListForDoctorPlatParam param);

}