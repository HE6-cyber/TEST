package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

import com.jdh.nethp.doctor.base.client.dto.baseinfo.DoctorTitleClientDTO;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.DepartClientParam;
import com.jdh.nethp.doctor.base.client.dto.servicepackage.ServicePackageClientDTO;
import com.jdh.nethp.doctor.base.client.param.ProfessionInfoQueryParam;

import javax.annotation.Resource;
import java.util.List;

/**
 * 医生服务包RPC
 *
 * @author dupenglun
 * @date 2021-07-06 17:49
 */
public interface DoctorServicePackageRpc {

    /**
     * 根据医生id和上线渠道查询服务包列表
     * @param docId 医生ID
     * @param onLineChannelName 上线渠道
     * @return
     */
    List<ServicePackageClientDTO> queryServicePackageListByDocIdAndChannel(Long docId, String onLineChannelName);


    /**
     * 根据职业查询职称信息
     * @param departClientParam
     * @return
     */
    List<DoctorTitleClientDTO> queryTitleByProfession(DepartClientParam departClientParam);
    /**
     * 根据职业查询职称信息
     * @param professionInfoQueryParam
     * @return
     */
    List<ProfessionInfoClientDTO> queryProfessionListWithParam(ProfessionInfoQueryParam professionInfoQueryParam);
}
