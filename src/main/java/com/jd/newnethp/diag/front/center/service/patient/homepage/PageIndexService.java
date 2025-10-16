package com.jd.newnethp.diag.front.center.service.patient.homepage;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.DoctorFilterBarDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.HomeMiniPageDoctorDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingParam;
import com.jd.newnethp.diag.front.center.service.patient.card.param.ParamContext;
import com.jd.newnethp.diag.patient.center.export.core.dto.mydiag.PatientDoctorSimpleDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.mydiag.PdSimpleDelParam;
import com.jd.seckill.rpc.model.UserFollowParam;
import com.jd.seckill.rpc.model.UserFollowResult;

import java.util.List;
import java.util.Map;

/**
 * 首页service
 *
 * @author madekai
 * @date 2020-03-27 17:36
 */
public interface PageIndexService {

    /**
     * 查询首页医生楼层数据
     *
     * @param userPin     用户pin
     * @param tenantType  租户
     * @return Result<List<PatientDoctorSimpleDTO>>
     */
    Result<List<PatientDoctorSimpleDTO>> getPatientDoctorSimpleEfficacious(String userPin, String tenantType);


    /**
     * 删除首页医生楼层数据
     *
     * @param pdSimpleDelParam PdSimpleDelParam
     * @return Result<Boolean>
     */
    Result<Boolean> deletePDoctorSimple(PdSimpleDelParam pdSimpleDelParam);

    /**
     * 获取悬浮窗
     *
     * @param floatingParam
     * @return DoctorFollowDTO
     */
    List<FloatingDTO> getFloatingWindow(FloatingParam floatingParam);


    /**
     * 获取医生列表页筛选栏
     * @param channel
     * @param selectedProvince
     * @param gis
     * @return
     */
    DoctorFilterBarDTO getDoctorFilterBar(Integer channel, Integer selectedProvince, String gis);

    /**
     * 使用faas脚本的医生列表筛选栏
     *
     * @param channel 渠道
     * @param selectedProvince 省份
     * @param gis 坐标
     * @return
     */
    DoctorFilterBarDTO getDoctorFilterBarByFaasScript(Integer channel, Integer selectedProvince, String gis);

    /**
     * 使用faas脚本的医生列表筛选栏
     *
     * @param channel 渠道
     * @param selectedProvince 省份
     * @param gis 坐标
     * @return
     */
    DoctorFilterBarDTO getDoctorFilterBarByFaasScript(Integer channel, Integer selectedProvince, String gis, String tenantId, String businessSource);

    /**
     * 获取页面楼层信息
     *
     * 1、用户请求
     * 2、适配楼层-构建元素、脱敏处理等
     * 3、楼层策略-获取元素信息
     * @param map
     * @return
     */
    Object getPageFloorElement(Map map);

    /**
     * 获取页面楼层信息
     * @param map
     * @return
     */
    Object getPageFloor(Map map);

    /**
     * 用户关注服务
     * @param userFollowParam
     * @return
     */
    UserFollowResult userFollow(UserFollowParam userFollowParam);

    /***
     * 基于科室的坑位数据
     * @param map
     * @return
     */
    Object getDynamicData(Map map);

    /**
     * 小程序 -首页 推荐医生 迁移
     * @param userPin
     * @param departId
     * @param doctorNum
     * @param paramContext
     * @return
     */
    List<HomeMiniPageDoctorDetailDTO> homePageInfoDoctorDetail(String userPin, Long departId, Integer doctorNum, ParamContext paramContext);
}
