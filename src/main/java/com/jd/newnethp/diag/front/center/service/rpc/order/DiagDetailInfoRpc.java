package com.jd.newnethp.diag.front.center.service.rpc.order;

import com.jd.newnethp.diag.front.center.common.domain.NhpDiagOrderGroupDTO;
import com.jd.newnethp.order.center.query.export.model.DiagDetailDTO;
import com.jd.newnethp.order.center.query.export.model.DiagSupplyInfoDTO;
import com.jd.newnethp.order.center.query.export.param.QueryDiagDetailByDiagIdParam;
import com.jd.newnethp.order.center.query.export.param.QueryDiagInfoListByParentDiagIdParam;
import com.jd.newnethp.order.center.query.export.param.QueryDiagSupplyInfoListParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;

import java.util.List;
import java.util.Map;

/**
 * 查询问诊单信息
 *
 * @author zhaobaolin1
 * @date 2021-11-29 3:50 下午
 **/
public interface DiagDetailInfoRpc {


    /**
     * 根据问诊单获取资料信息
     * @param queryDiagSupplyInfoListParam
     * @return
     */
    List<DiagSupplyInfoDTO> queryDiagSupplyInfoListByDiagId(QueryDiagSupplyInfoListParam queryDiagSupplyInfoListParam);
    /**
     * 根据问诊单查询问诊单详情
     * @param diagId
     * @return
     */
    DiagInfoDTO queryDiagInfoByDiagId(String userPin, Long diagId);

    /**
     * 查询问诊单状态（只会返回pin+问诊单状态+取消状态）
     * @param orderId
     * @return
     */
    DiagInfoDTO queryDiagInfoByOrderId(String userPin, Long orderId);

    /**
     * 查询问诊单
     * @param orderId
     * @return
     */
    DiagInfoDTO queryDiagInfoDetailByOrderId(String userPin, Long orderId);

    /**
     * 批量查询问诊单信息
     * @return
     */
    List<Map<String, Object>> queryDiagInfoListByDiagIds(List<Long> diagIdList);

    /**
     * 根据父单查询子单
     * @param query
     * @return
     */
    List<DiagInfoDTO> queryDiagDetailListByParentDiagId(QueryDiagInfoListByParentDiagIdParam query);

    /**
     * 查询分组 selectByGroupIdAndUserPin
     *
     * @param userPin
     * @param groupId
     * @param groupType
     * @return
     */
    List<NhpDiagOrderGroupDTO> selectByGroupIdAndUserPin(String userPin, String groupId, String groupType);

    /**
     * 通过问诊单id查询问诊单详情
     *
     * @param queryDiagDetailByDiagIdParam
     * @return
     */
    DiagDetailDTO queryDiagDetailByDiagId(QueryDiagDetailByDiagIdParam queryDiagDetailByDiagIdParam);

    /**
     * 批量查询问诊单信息
     * @param orderIdList
     * @return
     */
    List<Map<String, Object>> queryDiagInfoListByOrderIds(List<Long> orderIdList);

}