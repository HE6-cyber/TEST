package com.jd.newnethp.diag.front.center.service.patient.order;

import com.jd.newnethp.diag.front.center.common.domain.QueryAppendDoctorDiagInfoParam;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.dto.diagorder.DiagOrderListOneResult;
import com.jd.newnethp.diag.front.center.export.dto.param.DiagOrderListParam;
import com.jd.newnethp.diag.front.center.export.patient.color.diagList.DiagListDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.review.center.export.dto.NewnethpFamilyDoctorFirstOrderDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import java.util.List;
import java.util.Map;

public interface OrderListService {

    /**
     * 获取问诊单列表
     */
    List<DiagOrderListItemResult> showDiagListByParam(DiagOrderListParam requestParam);
    /**
     * 获取问诊单列表
     */
    List<DiagOrderListOneResult> showDiagList(DiagOrderListParam diagOrderListParam);
    /**
     * 患者端会话列表未读小红点
     */
    SessionListUnreadDTO getSessionListUnRead(SessionListUnReadQuery sessionListUnReadQuery);
    /**
     * 患者端问诊单列表未读小红点
     */
    DiagListUnreadDTO getDiagListUnread(DiagListUnreadQuery diagListUnreadQuery);
    /**
     * 根据用户pin和权益id获取首单信息
     */
    NewnethpFamilyDoctorFirstOrderDTO queryFamilyDoctorFirstOrderByUserPinAndBeneficialId(String userPin, Long benficialId);
    /**
     * 根据用户pin和权益包id获取首单信息
     */
    NewnethpFamilyDoctorFirstOrderDTO queryFamilyDoctorFirstOrderByUserPinAndBeneficialPackageId(String userPin,Long beneficialPackageId);
    /**
     * 获取问诊单列表【这个接口不通用，内部返回了一些页面上独有的东西】
     * 页面链接是https://m.healthjd.com/inquiry/drugInquiryList?batchNo=2248019730000182
     */
    DiagListDTO queryDiagListByParam(QueryEsListParam queryEsListParam);
    /**
     * 查询es
     */
    List<NethpDiagInfo> getDiagInfoUnFinishedByUserPin(String userPin, List<Integer> diagTypes);
    /**
     * 根据父单查询有效的子单
     */
    DiagInfoDTO queryValidDiagInfoByParentDiagId(String userPin,Long parentDiagId);

    /**
     * 查询追加医生的问诊单信息-针对多医生追加定制，其他业务勿用
     * @param queryAppendDoctorDiagInfoParam
     * @return
     */
    List<Map<String, Object>> queryDoingAppendDoctorDiagInfo(QueryAppendDoctorDiagInfoParam queryAppendDoctorDiagInfoParam);

}