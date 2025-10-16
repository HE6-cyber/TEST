package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.model.center.export.domain.DoctorRecommendParam;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.nethp.model.center.export.domain.DoctorRecommendResultDTO;
import com.jd.nethp.model.center.export.domain.ReservationInfoDto;
import com.jd.nethp.model.center.export.service.DoctorRecommendExport;
import com.jd.nethp.model.center.export.service.OutpatientHallExport;
import com.jd.nethp.model.center.export.service.RankInfoQueryExport;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.NethpAICenterRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Classname NethpAICenterRpcImpl
 * @Description 互医AI
 * @Date 2021/4/14 2:11 AM
 * @Created by xuheng
 */
@Service
public class NethpAICenterRpcImpl implements NethpAICenterRpc {
    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private RankInfoQueryExport rankInfoQueryExport;

    @Resource
    private DoctorRecommendExport doctorRecommendExport;

    /**
     * 科室预约RPC接口
     */
    @Resource
    private OutpatientHallExport outpatientHallExport;

    /**
     * 首页根据经纬度推荐医生
     *
     * @param param
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-rpc-NethpAICenterRpc.getDoctorRankByGrid", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorRecommendResultDTO> getDoctorRankByGrid(DoctorRecommendParam param) {
        logger.info("NethpAICenterRpcImpl-->getDoctorRankByGrid|rpc call before,param: {}", JsonUtil.toJSONString(param));
        Result<List<DoctorRecommendResultDTO>> result = rankInfoQueryExport.getDoctorRankByGrid(param);
        logger.info("NethpAICenterRpcImpl-->getDoctorRankByGrid|rpc call after,result: {}", JsonUtil.toJSONString(result));
        if(result!=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && CollectionUtil.isNotEmpty(result.getData())){
            return result.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-rpc-NethpAICenterRpc.doctorRecommend", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DoctorRecommendRankDTO> doctorRecommend(String sceneCode, Map map) {
        logger.info("NethpAICenterRpcImpl-->doctorRecommend|rpc call before,param: {},{}", sceneCode, JsonUtil.toJSONString(map));
        Result<List<DoctorRecommendRankDTO>> listResult = doctorRecommendExport.doctorRecommend(sceneCode, map);
        logger.info("NethpAICenterRpcImpl-->doctorRecommend|rpc call after,result: {}", JsonUtil.toJSONString(listResult));
        if(listResult!=null && BusinessErrorCode.SUCCESS.getCode().equals(listResult.getCode()) && CollectionUtil.isNotEmpty(listResult.getData())){
            return listResult.getData();
        }
        return null;
    }

    /**
     * 查询科室可预约信息
     * 接口文档：https://cf.jd.com/pages/viewpage.action?pageId=831067542
     *
     * @param departId 科室id
     * @param dateList 日期列表
     * @return 可预约信息列表
     */
    @Override
    public List<ReservationInfoDto> reservationInformation(String departId, List<String> dateList) {
        logger.info("NethpAICenterRpcImpl-->reservationInformation|rpc call before,departId:{},dateList:{}", departId, dateList);
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.RESERVATION_INFORMATION_RPC);
        try {
            Result<List<ReservationInfoDto>> result = outpatientHallExport.reservationInformation(departId, dateList);
            logger.info("NethpAICenterRpcImpl-->reservationInformation|rpc call after,result: {}", JsonUtil.toJSONString(result));
            if (Objects.nonNull(result) && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("NethpAICenterRpcImpl-->reservationInformation|rpc cal error", e);
            UmpUtil.getInstance().error(callerInfo);
        }
        return null;
    }
}
