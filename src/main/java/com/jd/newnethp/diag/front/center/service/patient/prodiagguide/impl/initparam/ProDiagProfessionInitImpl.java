package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorServicePackageRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.param.ProfessionInfoQueryParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 描述 根据职业id  获取职业信息
 * author zhangshaodi
 *
 * @date 2022/5/9 01:18
 */
@Component("proDiagProfessionInit")
public class ProDiagProfessionInitImpl implements ProDiagInitParam {
    private Logger logger = LogUtil.getLogger(getClass());
    @Autowired
    private DoctorServicePackageRpc doctorServicePackageRpc;
    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        logger.info("ProDiagProfessionInitImpl-->queryTitleByProfession proDiagGuideContext={}", JsonUtil.toJSONString(proDiagGuideContext));
        // 查询plus
        try{
            Map<String, Object> paramMap = proDiagGuideContext.getParamMap();
            logger.info("ProDiagProfessionInitImpl-->queryTitleByProfession paramMap={}", JsonUtil.toJSONString(paramMap));
            String professionId = paramMap.get("professionId")+"";
            logger.info("ProDiagProfessionInitImpl-->queryTitleByProfession professionId={}", professionId);
            ProfessionInfoQueryParam professionInfoQueryParam = new ProfessionInfoQueryParam();
            professionInfoQueryParam.setTenantId("JD8888");
            List<ProfessionInfoClientDTO> professionInfoClientDTOs = doctorServicePackageRpc.queryProfessionListWithParam(professionInfoQueryParam);
            logger.info("ProDiagProfessionInitImpl-->queryTitleByProfession professionInfoClientDTOs={}", JsonUtil.toJSONString(professionInfoClientDTOs));
            if(CollectionUtil.isEmpty(professionInfoClientDTOs)){
                proDiagGuideContext.put(ProDiagGuideConstant.ASK_TITLE_NAME,"");
                proDiagGuideContext.put(ProDiagGuideConstant.TITLE_NAME,"");
            }else {
                for (ProfessionInfoClientDTO professionInfoClientDTO : professionInfoClientDTOs){
                    if(professionId.equals(professionInfoClientDTO.getProfessionType()+"")){
                        proDiagGuideContext.put(ProDiagGuideConstant.ASK_TITLE_NAME,"向"+professionInfoClientDTO.getProfessionName());
                        proDiagGuideContext.put(ProDiagGuideConstant.TITLE_NAME,professionInfoClientDTO.getProfessionName());
                        return;
                    }
                }


            }
        }catch (Exception e){
            logger.error("ProDiagProfessionInitImpl-->queryTitleByProfession error",e);
            proDiagGuideContext.put(ProDiagGuideConstant.ASK_TITLE_NAME,"");
            proDiagGuideContext.put(ProDiagGuideConstant.TITLE_NAME,"");
        }
    }
}
