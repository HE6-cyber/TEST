package com.jd.newnethp.diag.front.center.service.patient.card.impl;

import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail.DoctorDetailServiceListImpl;
import com.jd.newnethp.diag.front.center.service.patient.card.AssembleSkuService;
import com.jd.newnethp.diag.front.center.service.patient.card.PaddingDataInit;
import com.jd.newnethp.diag.front.center.service.patient.card.param.CardConfig;
import com.jd.newnethp.diag.front.center.service.patient.card.param.ParamContext;
import com.jd.newnethp.diag.patient.center.export.core.dto.ShowSkuInfoDTO;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-04-06 16:44
 */
public class AssembleSkuServiceImpl implements AssembleSkuService {
    /**
     * 日志组件
     */
    private Logger logger = LoggerFactory.getLogger(AssembleSkuServiceImpl.class);

    @Autowired
    private DuccUtil duccUtil;

    @Override
    public List<DoctorPhoneDiagDTO> querySkuData(ParamContext paramContext) {
        //duccc读取配置  prefix_scene
        CardConfig config=duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM,"",CardConfig.class,null);
        if(config == null){
            return null;
        }
        //初始化bean
        if(CollectionUtil.isNotEmpty(config.getInitData())){
            config.getInitData().forEach(item->{
                try{
                    PaddingDataInit data= SpringContextHolder.getBean(item);
                    paramContext.putObject(data.getKey(),data.initData(paramContext));
                }catch (Exception e){
                    //error,日志
                }
            });
        }
        //执行表达式
        if(CollectionUtil.isEmpty(config.getSkuList())){
            return null;
        }
        return config.getSkuList().stream().filter(item->{
            //使用el表达式判断
            return checkEl(item.getCheckEl(),paramContext.toSingleMap());}).map(item->{
            String skuInfoStr= ParseParamterUtil.findParamAndReplace(JsonUtil.toJSONString(item.getSkuItem()),JsonUtil.toJSONString(paramContext));
            logger.debug("WrapperDirectionalSkuGetServiceImpl -> getShowSkuInfoDTO,替换后的变量:{}",skuInfoStr);
            DoctorPhoneDiagDTO originSkuDto=JsonUtil.parseObject(skuInfoStr,DoctorPhoneDiagDTO.class);
            return originSkuDto;
        }).collect(Collectors.toList());
    }

    public boolean  checkEl(String elTemplate, Map<String,Object> dataMap){
        if(StringUtil.isBlank(elTemplate)){
            return true;
        }
        try{
            return (boolean) AviatorEvaluator.execute(elTemplate,dataMap,true);
        }catch (Exception e){
            logger.error("AssembleSkuServiceImpl,checkEl,error:{}",e.getMessage());
        }
        return false;
    }
}
