package com.jd.newnethp.diag.front.center.service.patient.base.impl;
import com.google.common.collect.Lists;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.ColorRequest;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.MaterialExport;
import com.jd.newnethp.diag.front.center.export.patient.color.material.MaterialInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.material.MaterialInfoParam;
import com.jd.newnethp.diag.front.center.service.patient.cmppit.rpc.CmpPitJsfServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.CmpPictureDTO;
import com.jd.ump.profiler.CallerInfo;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author zhangqi1011
 * @Date 2022/9/25 21:26
 * @PackageName: com.jd.newnethp.diag.front.center.service.patient.base.impl
 * @ClassName: Export
 * @Description:
 * @Version 1.0
 */
@Service
public class MaterialExportImpl implements MaterialExport {

    /**
     * logger 日志
     */
    private static final Logger log = LoggerFactory.getLogger(MaterialExportImpl.class);


    /**
     * 医生列表页 新人免费问诊 坑位
     */
    public static final Integer DOCTOR_LIST_NEW_USER_DIAG_PIT_ID = 2487;

    /**
     * 素材id
     */
    public static final String PIT_ID = "pitId";

    /**
     * duccUtil ducc
     */
    @Resource
    private DuccUtil duccUtil;

    /**
     * cmpPitJsfServiceRpc 获取素材信息
     */
    @Resource
    private CmpPitJsfServiceRpc cmpPitJsfServiceRpc;


    /**
     * 根据场景获取banner位
     * NHPFCoreDoctorList_getMaterialInfoByScene
     * 目前坑位id不能新增了，看能不能在ducc上配下图片链接和跳转链接
     * @param map
     * @return Result<String>
     */
    @Override
    public Result<List<MaterialInfoDTO>> getMaterialInfoByScene(Map map) {
        log.info("MaterialExportImpl--> getMaterialInfoByScene-->request:{}", JsonUtil.toJSONString(map));
        Result<List<MaterialInfoDTO>> gwResult;
        CallerInfo callerInfo = UmpUtil.getInstance().start(UmpKeyConstant.GET_MATERIAL_INFO_BY_SCENE);
        try {
            ColorRequest jsfGwRequest = new ColorRequest(map);
            String body = jsfGwRequest.getBody();
            if (StringUtil.isEmpty(body)) {
                return JsfResultUtil.buildJsfResult(BusinessErrorCode.ILLEGAL_ARG_ERROR,null);
            }
            MaterialInfoParam materialInfoParam = jsfGwRequest.toDoamin(MaterialInfoParam.class);
            if (materialInfoParam == null || StringUtil.isBlank(materialInfoParam.getScene())) {
                return JsfResultUtil.buildJsfResult(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            List<MaterialInfoDTO> materialInfoDTOS = getPitIdByScene(materialInfoParam);
            /*log.info("MaterialExportImpl -> getMaterialInfoByScene, pitIdByScene = {}", JSON.toJSONString(pitIdByScene));
            List<CmpPictureDTO> picturesByPitId = cmpPitJsfServiceRpc.getPicturesByPitId(pitIdByScene);*/
            if (CollectionUtil.isEmpty(materialInfoDTOS)){
                log.info("MaterialExportImpl -> getMaterialInfoByScene, 从素材服务未获取到对应的素材信息");
                return JsfResultUtil.buildSuccessJsfResult(null);
            }
            /*buildMaterialInfoDTOList(picturesByPitId);*/
            return JsfResultUtil.buildSuccessJsfResult(materialInfoDTOS);
        } catch (BusinessException e) {
            log.error("MaterialExportImpl--> getMaterialInfoByScene-->,business error", e);
            gwResult = JsfResultUtil.buildJsfResult(e.getErrorCode(), null);
            UmpUtil.getInstance().error(callerInfo);
        } catch (Throwable e) {
            log.error("MaterialExportImpl--> getMaterialInfoByScene-->,unknown error", e);
            gwResult = JsfResultUtil.buildJsfResult(BusinessErrorCode.UNKNOWN_ERROR);
            UmpUtil.getInstance().error(callerInfo);
        } finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return gwResult;
    }


    /**
     * 获取素材id
     *
     * @param materialInfoParam
     * @return 素材id
     */
    private List<MaterialInfoDTO> getPitIdByScene(MaterialInfoParam materialInfoParam) {
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.MATERIAL_INFO_BY_SCENE, "");
        if (StringUtils.isBlank(stringConfig)) {
            return null;
        }
        JSONObject recDoctorCigBySceneCode = JSON.parseObject(stringConfig);
        String materialInfoConfigString = recDoctorCigBySceneCode.getString(materialInfoParam.getScene());
        if (StringUtil.isBlank(materialInfoConfigString)) {
            return null;
        }
        List<MaterialInfoDTO> materialInfoDTOS = JsonUtil.parseArray(materialInfoConfigString, MaterialInfoDTO.class);

        return materialInfoDTOS;
    }
}
