package com.jd.newnethp.diag.front.center.service.patient.doctorteam;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamPageDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctorteam.DoctorTeamQueryParam;
import com.jd.pop.nethp.base.export.common.JSFClientInfo;
import com.jd.pop.nethp.base.export.dto.DoctorAssistantRelationDTO;
import com.jd.pop.nethp.base.export.param.DoctorTeamListParam;
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamListQueryParam;

import java.util.List;

/**
 * 专家团队相关操作接口
 *
 * @author wangyongpeng11
 * @date 2020-04-15 15:33
 */
public interface DoctorTeamService {
    /**
     * 进入专家团队详情页接口
     * 主数据已废弃该接口，禁止使用
     */
    @Deprecated
    DoctorTeamPageDTO getDoctorTeamBaseInfo(DoctorTeamQueryParam doctorTeamQueryParam, JSFClientInfo clientInfo);

    /**
     * 新的查询专家团队
     *
     * @param doctorTeamQueryParam 查询参数
     * @return 专家团队信息
     */
    DoctorTeamPageDTO getDoctorTeamBaseInfo(DoctorTeamQueryParam doctorTeamQueryParam);

    /**
     * 查询专家团队新旧接口逻辑开关
     *
     * @return 结果
     */
    Boolean getDoctorTeamBaseInfoLogicSwitch();

    /**
     * 根据医生PIN获取团队列表
     * 主数据已废弃该接口，禁止使用
     * @param doctorTeamListParam
     * @return
     */
    @Deprecated
    List<DoctorTeamPageDTO> getDoctorTeamPageList(DoctorTeamListParam doctorTeamListParam);

    /**
     * 查询专家团队列表
     *
     * @param queryParam 查询参数
     * @return 专家团队列表
     */
    Pagination<DoctorTeamPageDTO> getDoctorPageList(NethpTeamListQueryParam queryParam);

    /**
     * 查询专家团队列表新旧接口逻辑开关
     *
     * @return 结果
     */
    Boolean getDoctorPageListLogicSwitch();

    /**
     * 用医生pin查询医助信息(只查已经接受邀请的)
     * @param doctorPin
     * @return
     */
    List<DoctorAssistantRelationDTO> queryAssistantDoctorByPin(String doctorPin, boolean withDetailInfo);

    /**
     * 根据医生pin获取医生的团队信息
     * @param doctorPin
     * @return
     */
    DoctorTeamDTO getDoctorTeamInfo(String doctorPin, String tenantId);
}
