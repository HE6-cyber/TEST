package com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.cps.center.export.dto.jingang.floor.MainSearchFloorDTO;
import com.jd.newnethp.cps.center.export.service.jingang.floor.FloorManageExportServiceForC;
import com.jd.newnethp.cps.center.export.service.jingang.recommend.BannerRecommendExportServiceForC;
import com.jd.newnethp.diag.front.center.service.patient.homepage.rpc.FloorManageRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 楼层管理服务
 *
 * @author dupenglun
 * @date 2021-06-30 15:31
 */
@Service
public class FloorManageRpcImpl implements FloorManageRpc {

    /**
     * 主数据楼层服务
     */
    @Resource
    private FloorManageExportServiceForC floorManageExportServiceForC;

    @Resource
    private BannerRecommendExportServiceForC bannerRecommendExportServiceForC;

    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.FloorManageRpcImpl.getFloorsByWord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<MainSearchFloorDTO> getFloorsByWord(String word, Integer wordType) {
        logger.info("FloorManageRpcImpl-->getFloorsByWord, word:{}, wordType:{}", word, wordType);
        List<MainSearchFloorDTO> mainSearchFloorDTOList = null;
        try {
            JsfResult<List<MainSearchFloorDTO>> result = floorManageExportServiceForC.getFloorsByWord(word, wordType);
            logger.info("FloorManageRpcImpl-->getFloorsByWord, rpcResult:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                mainSearchFloorDTOList = result.getData();
            }
        } catch (Throwable e) {
            logger.info("FloorManageRpcImpl-->getFloorsByWord, error:{}", e.getMessage());
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return mainSearchFloorDTOList;
    }
}
