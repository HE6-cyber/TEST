package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.newnethp.diag.review.center.export.dto.FirstOrderRightsDTO;
import com.jd.newnethp.diag.review.center.export.dto.WhetherHaveOrderRightsDTO;
import com.jd.newnethp.diag.review.center.export.param.FirstOrderRightsParam;

import java.util.List;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-01-18 20:01
 */
public interface FirstOrderRightsRpc {
    /**
     * 查询当前用户首单
     * @param diagType
     * @param userPin
     * @return
     */
    List<FirstOrderRightsDTO> getFirstOrderRights(String userPin, Integer diagType);

    /**
     * 分页查询用户首单
     *
     * @param param 查询条件
     * @return 用户首单分页信息
     */
    Pagination<FirstOrderRightsDTO> pageFirstOrderRight(FirstOrderRightsParam param);

    /**
     * 有没有诊后单
     *
     * @param whetherHaveOrderRightsDTO
     * @return
     */
    Boolean whetherHaveOrderRightsWithoutResourceLock(WhetherHaveOrderRightsDTO whetherHaveOrderRightsDTO);

}