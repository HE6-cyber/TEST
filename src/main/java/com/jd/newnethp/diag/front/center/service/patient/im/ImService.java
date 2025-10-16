package com.jd.newnethp.diag.front.center.service.patient.im;

import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.dto.RightImDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamPageDTO;

import java.util.List;
import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author zhaobaolin
 * @date 2020-05-06 11:39
 */
public interface ImService {

    /**
     * IM页获取成员信息
     * NHPFCoreLinkWordExport/getLinkWord
     * @return
     */
    DoctorTeamPageDTO getTeamInfo(Long diagId, String userPin);

    /**
     * 校验是否可以进入IM页
     * @return
     */
    Map checkEnterDiag(Long rxId, String userPin);

    /**
     * IM页面获取医生服务信息
     *
     * @param paramMap 入参
     *         param 请求参数
     *         venderId 医院商家ID
     *         config 配置信息
     * @return 医生服务信息
     */
    @Deprecated
    DoctorDetailDTO ImPageQueryDoctorService(Map<String, Object> paramMap);

    /**
     * 权益IM页
     * @return
     */
    RightImDTO rightEnterIm(Long orderId, String uerPin);

    /**
     * 根据sid 将患者端消息标记为已读
     *
     * @param nethpDiagInfo
     * @param sid of type String
     * @return Boolean
     */
    Boolean markPatientRead(NethpDiagInfo nethpDiagInfo, String sid);

    /**
     * Method whetherDrugInfoCardSendSuccess
     *
     * @param diagId of type Long
     * @return Boolean
     */
    Boolean whetherDrugInfoCardSendSuccess(Long diagId);

    /**
     * 查询diagId或relationId对应该进入的IM页链接
     * 若返回String为空，则前端处理默认跳转互医IM
     */
    String queryDiagIMJumpUrl(Long diagId, Long relationId, String userPin);


    List<String> getRecordPicByDiagId(Long diagId, String userPin);
}
