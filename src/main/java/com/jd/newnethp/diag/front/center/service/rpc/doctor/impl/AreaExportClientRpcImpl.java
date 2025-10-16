package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.AreaExportClientRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.AreaDTO;
import com.jdh.nethp.doctor.base.client.param.baseInfo.AreaQueryParam;
import com.jdh.nethp.doctor.base.client.service.standard.AreaExportClient;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 获取省市县
 * author zhangshaodi
 *
 * @date 2022/1/14 18:40
 */
@Service
public class AreaExportClientRpcImpl implements AreaExportClientRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private AreaExportClient areaExportClient;
    @Override
    @JProfiler(jKey = "rpc.com.jdh.nethp.doctor.base.client.service.standard.AreaExportClient.searchAreaByParam", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<AreaDTO> searchAreaByParam(Long areaId) {

        AreaQueryParam param = new AreaQueryParam();
        param.setAreaId(areaId);
        //是否展示海外地址 1-是
        param.setOverSea("2");
        //是否展示已删除地址 true-是
        param.setHideDelete(false);
        logger.info("AreaExportClientRpcImpl-->searchAreaByParam param={}", JsonUtil.toJSONString(param));
        JsfResult<List<AreaDTO>> result = areaExportClient.searchAreaByParam(param, new NhpClientInfo());
        logger.info("AreaExportClientRpcImpl-->searchAreaByParam result={}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            return result.getData();
        }
        return null;
    }
}
