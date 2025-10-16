package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DivisionDTO;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Map;

/**
 * 首页改造二期-定位数据获取
 * @author chenweixu3
 * @date 2022/5/30 3:20 PM
 **/
@Component("FindLocation")
public class FindLocationFloorElementServiceImpl implements FloorElementService {

    private final static Logger logger = LogUtil.getLogger(FindLocationFloorElementServiceImpl.class);

    @Autowired
    private LbsServiceRpc lbsServiceRpc;

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FindLocationFloorElementServiceImpl.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        // 参数校验
        checkParam(map);
        // 根据定位获取城市
        P2pServiceRequest request = new P2pServiceRequest();
        Double longitude = Double.parseDouble(map.get("longitude") + "");
        Double latitude = Double.parseDouble(map.get("latitude") + "");
        request.setLongitude(longitude);
        request.setLatitude(latitude);
        request.setLbsType(LbsTypeEnum.JD_TYPE);
        Division divisionByP2p = lbsServiceRpc.getDivisionByP2p(request);
        if (divisionByP2p != null) {
            DivisionDTO divisionDTO = new DivisionDTO();
            BeanUtil.copyProperties(divisionByP2p, divisionDTO);
            divisionDTO.setLongitude(longitude);
            divisionDTO.setLatitude(latitude);
            return divisionByP2p;
        }
        return null;
    }

    private void checkParam(Map map) {
        if (CollectionUtils.isEmpty(map) || map.get("longitude") == null || map.get("latitude") == null) {
            logger.info("FindLocationFloorElementServiceImpl#checkParam -> 参数错误");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            Double.parseDouble(map.get("longitude") + "");
            Double.parseDouble(map.get("latitude") + "");
        } catch (Exception e) {
            logger.error("FindLocationFloorElementServiceImpl#checkParam -> has error", e);
            throw new BusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        }
    }

}