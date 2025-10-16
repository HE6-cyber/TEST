package com.jd.newnethp.diag.front.center.service.patient.pennant;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.export.dto.GiftSwitch;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingParam;
import com.jd.newnethp.diag.front.center.export.patient.pennant.dto.*;

import java.util.List;
import java.util.Map;

/**
 * 锦旗服务
 *
 * @author xumiao12
 * @date 2022/12/27 11:04
 */
public interface PennantService {

    /**
     * 构建医生主页锦旗入口
     *
     * @param param com.jd.newnethp.diag.front.center.export.patient.pennant.param.PennantInfoParam
     * @return com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingDTO
     */
    FloatingDTO doctorPennantService(FloatingParam param);

    /**
     * 获取锦旗列表
     * @return
     */
    List<PennantInfoDTO> queryPennantList(FloatingParam floatingParam);

    /**
     * 获取医患锦旗
     * @param diagId
     * @return
     */
    PennantInfoDTO findDiagPennant(Long diagId, Integer identity);

    /**
     * 根据医生id查询锦旗入口展示状态 to getDoctorPennantVisibleStatusByDoctorIds
     *
     * @param doctorId
     * @param client
     * @return
     */
    @Deprecated
    Boolean getDoctorPennantVisibleStatusByDoctorId(Long doctorId, String client);

    JSONObject getIMPagePennantInfo(Long diagId);

    /**
     * @param doctorIds
     * @param client
     * @param param
     * @return
     */
    Map<Long, GiftSwitch> getDoctorPennantVisibleStatusByDoctorIds(List<Long> doctorIds, String client, FloatingParam param);

    /**
     * 获取锦旗价格限制信息
     * @param skuId
     * @param param
     * @return
     * {
     *     "customPrice": true, //是否自定义价格
     *     "toastContent": "请输入0.01-500之间的金额新春33",
     *     "darkCopyContent": "请输入0.01-500元之间的整数新春22",
     *     "minPrice": 1.01, //极小值
     *     "maxPrice": 500   //极大值
     * }
     */
    JSONObject getPennantPriceLimit(Long skuId, FloatingParam param);

    /**
     * 获取基础配置数据
     * @param giftDetailParamDTO
     * @return
     */
    GiftConfigDetailDTO getBaseGiftDetail(GiftDetailParamDTO giftDetailParamDTO);

    /**
     * 获取基础配置数据
     * @param giftDetailParamDTO
     * @return
     */
    GiftConfigDetailToPatientDTO getBaseGiftDetailToPatient(GiftDetailParamDTO giftDetailParamDTO);


    /**
     * 获取批量配置
     * @param giftDetailListParamDTO
     * @return
     */
    List<GiftConfigDetailDTO> getBaseGiftDetailList(GiftDetailListParamDTO giftDetailListParamDTO);


    JSONObject getGiftInfoBySku(Long skuId);

    JSONObject getPennantConfig(FloatingParam floatingParam);

}
