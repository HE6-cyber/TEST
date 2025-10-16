package com.jd.newnethp.diag.front.center.service.rpc.doctorList.Impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.YellowPageDoctorInfoSearchRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.yellow.YellowPageDoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.yellow.YellowPageDoctorListQueryClientParam;
import com.jdh.nethp.doctor.base.client.service.yellow.YellowPageDoctorInfoSearchExportClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 黄页医生列表批量查找
 * @author lijingyi30
 * @date 2023-12-19 11:05
 */
@Service
public class YellowPageDoctorInfoSearchRpcImpl implements YellowPageDoctorInfoSearchRpc {
    @Autowired
    private YellowPageDoctorInfoSearchExportClient yellowPageDoctorInfoSearchExportClient;
    private static final Logger logger = LoggerFactory.getLogger(YellowPageDoctorInfoSearchRpcImpl.class);

    @Override
    @JProfiler(jKey = "yellowPageDoctorInfoSearchRpcImpl.queryDoctorInfoFromEsWithPage", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<YellowPageDoctorInfoClientDTO> queryDoctorInfoFromEsWithPage(YellowPageDoctorListQueryClientParam var1) {
        try {
            JsfResult<Pagination<YellowPageDoctorInfoClientDTO>> result = yellowPageDoctorInfoSearchExportClient.queryDoctorInfoFromEsWithPage(var1, ClientUtil.buildClientInfo());
            if(result != null && result.isSuccess() && result.getData() != null){
                return result.getData();
            }
        }catch (Exception e){
            logger.error("黄页医生列表批量查找失败！",e);
        }
        return null;
    }
}
