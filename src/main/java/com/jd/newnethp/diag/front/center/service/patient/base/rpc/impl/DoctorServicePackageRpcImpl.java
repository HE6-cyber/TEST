package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorServicePackageRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.DoctorTitleClientDTO;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.DepartClientParam;
import com.jdh.nethp.doctor.base.client.dto.servicepackage.ServicePackageClientDTO;
import com.jdh.nethp.doctor.base.client.param.ProfessionInfoQueryParam;
import com.jdh.nethp.doctor.base.client.param.servicepackage.ServicePackageQueryClientParam;
import com.jdh.nethp.doctor.base.client.service.servicepackage.ServicePackageSearchExportClient;
import com.jdh.nethp.doctor.base.client.service.standard.NethpBaseInfoExportClient;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 医生服务包RPC
 *
 * @author dupenglun
 * @date 2021-07-06 17:54
 */
@Service
public class DoctorServicePackageRpcImpl implements DoctorServicePackageRpc {

    private final Logger logger = LogUtil.getLogger(getClass());

    @Resource
    private ServicePackageSearchExportClient servicePackageSearchExportClient;

    @Resource
    private NethpBaseInfoExportClient nethpBaseInfoExportClient;
  /**
     * 根据医生id和上线渠道查询服务包列表
     * @param docId 医生ID
     * @param onLineChannelName 上线渠道
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServicePackageRpcImpl.queryServicePackageListByDocIdAndChannel", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ServicePackageClientDTO> queryServicePackageListByDocIdAndChannel(Long docId, String onLineChannelName) {
        List<ServicePackageClientDTO> servicePackageClients = new ArrayList<>();
        try {
            ServicePackageQueryClientParam servicePackageQueryClientParam = new ServicePackageQueryClientParam();
            servicePackageQueryClientParam.setDocId(docId);
            servicePackageQueryClientParam.setOnlineChannelId(onLineChannelName);
            logger.info("DoctorServicePackageRpcImpl-->queryServicePackageListByDocIdAndChanne, param:{}", JsonUtil.toJSONString(servicePackageQueryClientParam));
            JsfResult<List<ServicePackageClientDTO>> result = servicePackageSearchExportClient
                    .queryServicePackageListByDocIdAndChannel(servicePackageQueryClientParam, ClientUtil.buildNhpClientInfo(null));
            logger.info("DoctorServicePackageRpcImpl-->queryServicePackageListByDocIdAndChanne, result:{}", JsonUtil.toJSONString(result));
            if (result != null && result.isSuccess() && CollectionUtil.isNotEmpty(result.getData())) {
                servicePackageClients = result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorServicePackageRpcImpl-->queryServicePackageListByDocIdAndChanne, is error:{}", e.getMessage());
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return servicePackageClients;
    }

    /**
     * 根据职业查询职称信息
     * @param departClientParam
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServicePackageRpcImpl.queryTitleByProfession", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorTitleClientDTO> queryTitleByProfession(DepartClientParam departClientParam) {
        try {
            logger.info("DoctorServicePackageRpcImpl-->queryTitleByProfession, departClientParam:{}", JsonUtil.toJSONString(departClientParam));
            JsfResult<List<DoctorTitleClientDTO>> result = nethpBaseInfoExportClient.queryTitleByProfession(departClientParam, ClientUtil.buildNhpClientInfo(null));
            logger.info("DoctorServicePackageRpcImpl-->queryTitleByProfession, result:{}", JsonUtil.toJSONString(result));
            if (result != null && result.isSuccess() && CollectionUtil.isNotEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorServicePackageRpcImpl-->queryTitleByProfession, is error:{}", e.getMessage());
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DoctorServicePackageRpcImpl.queryTitleByProfession", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ProfessionInfoClientDTO> queryProfessionListWithParam(ProfessionInfoQueryParam professionInfoQueryParam) {
        try {
            logger.info("DoctorServicePackageRpcImpl-->queryTitleByProfession, professionInfoQueryParam:{}", JsonUtil.toJSONString(professionInfoQueryParam));
            JsfResult<List<ProfessionInfoClientDTO>> result = nethpBaseInfoExportClient.queryProfessionListWithParam(professionInfoQueryParam, ClientUtil.buildNhpClientInfo(null));
            logger.info("DoctorServicePackageRpcImpl-->queryTitleByProfession, result:{}", JsonUtil.toJSONString(result));
            if (result != null && result.isSuccess() && CollectionUtil.isNotEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorServicePackageRpcImpl-->queryTitleByProfession, is error:{}", e.getMessage());
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }
}
