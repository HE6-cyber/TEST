package com.jd.newnethp.diag.front.center.service.diag;


import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.dto.EnterDiagDetailDTO;

/**
 * @Author zhangqi1011
 * @Date 2022/8/23 14:51
 * @PackageName:com.jd.newnethp.diag.front.center.service.diag
 * @ClassName: NethpDiagInfoService
 * @Description: 问诊服务
 * @Version 1.0
 */
public interface NethpDiagInfoService {

    /**
     * 患者端进入问诊接口
     * @param diagId
     * @param userPin
     * @param body
     * @return
     */
    EnterDiagDetailDTO enterDiag(Long diagId, String userPin, Long venderId, String body);

    /**
     * 无单-进入问诊接口
     * @param relationIdLong
     * @param userPin
     * @return
     */
    EnterDiagDetailDTO enterDiagNoDiagId(Long relationIdLong, String userPin, Long venderId);

    /**
     * 通过问诊单id+用户pin查询问诊单信息
     *
     * @param diagId 问诊单id
     * @param userPin 用户pin
     * @return 问诊单信息
     */
    NethpDiagInfo queryNethpDiagInfo(Long diagId, String userPin);
}
