package com.jd.newnethp.diag.front.center.script.submitordercard.level

import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.domain.CardLevelData
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.EntityTagRelationDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorPracticeAchievementClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.detail.DoctorServiceBasicClientDTO
import org.apache.commons.collections.MapUtils

import java.math.RoundingMode
import java.util.function.Function
import java.util.stream.Collectors

/**
 * 优选医生卡片层级处理
 * zhangkai317
 */
class SubmitOrderCardAssemblyRecommendDoctorScript extends SingletonScript {


    private static final String SUBTITLE_ICON = "https://img13.360buyimg.com/imagetools/jfs/t1/216538/15/27268/912/6461a2f0Fc2722abd/45bcacee9875061e.png"

    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        CardLevelData cardLevelData = binding.getVariable("cardLevelData") as CardLevelData
        // 医生数据
        NethpDoctorCombinedDTO nethpDoctorCombinedDTO = context.findContextVal("doctorInfo",NethpDoctorCombinedDTO.class)
        if(Objects.isNull(nethpDoctorCombinedDTO)){
            return null
        }
        // 医生服务
        List<DoctorServiceBasicClientDTO> doctorServiceList = nethpDoctorCombinedDTO.getDoctorSkuDTOList()
        // 推荐医生ab
        Map<String,DoctorServiceBasicClientDTO> doctorServiceMap = Maps.newHashMap()
        for(DoctorServiceBasicClientDTO doc : doctorServiceList){
            doctorServiceMap.put(doc.getServiceType() + "_"+ doc.getBusinessType() + "_" + doc.getSceneCode(),doc)
        }
        DoctorServiceBasicClientDTO doctorServiceBasicClientDTO
        if(doctorServiceMap.containsKey("1_0_sessionRound")){

            doctorServiceBasicClientDTO = doctorServiceMap.get("1_0_sessionRound")
            logger.info("SubmitOrderCardAssemblyGraphicOptimalChoiceDoctorScript-->doctorService->1_0_sessionRound")
        }else if(doctorServiceMap.containsKey("1_0_basic")){
            doctorServiceBasicClientDTO = doctorServiceMap.get("1_0_basic")
            logger.info("SubmitOrderCardAssemblyGraphicOptimalChoiceDoctorScript-->doctorService->1_0_basic")
        }else {
            // 都没匹配到直接返回空
            logger.info("SubmitOrderCardAssemblyGraphicOptimalChoiceDoctorScript-->doctorService->null")
            return null
        }

        cardLevelData.setSubTitle()
        return null
    }
}
