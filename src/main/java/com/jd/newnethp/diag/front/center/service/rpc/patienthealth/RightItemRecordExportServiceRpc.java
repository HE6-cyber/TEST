package com.jd.newnethp.diag.front.center.service.rpc.patienthealth;

import com.jd.health.management.platform.employee.export.dto.EmployeeRightItemRpcDTO;
import com.jd.health.management.platform.employee.export.dto.RightItemCarryGroupUrlDTO;
import com.jd.health.management.platform.employee.export.param.RightItemQueryParam;
import com.jd.health.management.platform.employee.export.param.StandardDeductionParam;

import com.jd.health.management.platform.employee.export.dto.RightItemRecordDTO;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;

import java.util.List;

/**
 * 描述 author zhangshaodi
 *
 * @link https://cf.jd.com/pages/viewpage.action?pageId=656560907
 * @date 2022/8/10 22:01
 */
public interface RightItemRecordExportServiceRpc {

    List<EmployeeRightItemRpcDTO> getRightItems(String userPin, Long servicePackageId);

    /**
     * 查询用户权益项ID查询权益详情
     *
     * @param userPin
     * @param beneficialId
     * @return
     */
    RightItemRecordDTO queryRightItemRecordInfo(String userPin, Long beneficialId);


    /**
     * 根据用户pin+provider分页查询权益项信息搭载权益组的跳转链接
     * 需求文档：https://cf.jd.com/pages/viewpage.action?pageId=529265380
     * @param rightItemQueryParam
     * @return
     */
    Pagination<RightItemCarryGroupUrlDTO> queryRightItemsCarryGroupUrl(RightItemQueryParam rightItemQueryParam);

}
