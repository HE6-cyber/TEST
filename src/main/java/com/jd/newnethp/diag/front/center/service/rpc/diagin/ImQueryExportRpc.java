package com.jd.newnethp.diag.front.center.service.rpc.diagin;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.newnethp.in.diag.export.im.dto.*;
import com.jd.newnethp.in.diag.export.im.query.IMQueryParamDTO;
import com.jd.newnethp.in.diag.export.im.query.IMUnReadParamDTO;

import java.util.List;

/**
 * 诊中会话查询rpc
 * <p>
 * author zhangshaodi
 *
 * @date 2022/7/5 17:31
 */
public interface ImQueryExportRpc {

    /**
     * 查询指定时间区间的数据
     *
     * @param iMQueryParamDTO
     * @return
     */
    List<CurrentContentDTO> queryCurrentSessionList(IMQueryParamDTO iMQueryParamDTO);

    /**
     * 通过PIN和sid获取会话
     *
     * @param userPin
     * @param sid
     * @param type
     * @return
     */
    TenantSessionDTO queryTenantSession(String userPin, String sid, Integer type);

    /**
     * 通过用户PIN和type获取会话集合
     *
     * @param userPin
     * @param type
     * @return
     */
    List<TenantSessionDTO> queryTenantSessions(String userPin, Integer type);

    /**
     * 仅返回用户总未读
     *
     * @param imUnReadParamDTO
     * @return
     */
    Long queryUserUnReadNum(IMUnReadParamDTO imUnReadParamDTO);

    /**
     * @param userPin
     * @param doctorPin
     * @return
     */
    PatientDoctorRelationPinDTO queryRelation(String userPin, String doctorPin);

    /**
     * 根据群成员、通讯录类型、租户创建会话
     * @param items
     * @param addressBookType
     * @param tenantType
     * @return 会话id
     */
    String createGroup(SessionTenantParam param);

    /**
     * 修改指定会话消息内容
     *
     * @param param@return
     */
    boolean updateMsgByMid(SessionMidParam param);


    PatientDoctorRelationPinDTO queryRelationCache(String userPin, String doctorPin);

    /**
     * 更新会话指定mid的消息（追加更新change）
     */
    Boolean updateMergeChangeSessionByMid(SessionMidParam param);
}