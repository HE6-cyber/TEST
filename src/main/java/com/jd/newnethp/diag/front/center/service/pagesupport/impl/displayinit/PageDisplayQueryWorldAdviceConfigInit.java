package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.RightItemRecordExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.message.center.export.constant.TenantTypeEnum;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 非医配置查询
 * 非医配置位
 * @author liliting
 * @date 2022年12月12日
 */
@Component("pageDisplayQueryWorldAdviceConfigInit")
public class PageDisplayQueryWorldAdviceConfigInit implements PageDisplayInitData {

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;


    @Autowired
    private RightItemRecordExportServiceRpc rightItemRecordExportServiceRpc;

    @Resource
    private DuccUtil duccUtil;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {

        String queryWord = (String) pageDisplayContext.getParamMap().get("queryWord");
        Integer configType = (Integer) pageDisplayContext.getParamMap().get("configType");
        Object pageFrom = pageDisplayContext.getParamMap().get("pageFrom");
        if (Objects.isNull(queryWord)){
            return;
        }
        //如果 configId 不为空，说明已经调用过二合一接口，兑换出configId了，不用再执行查询配置的逻辑
        Object configId = pageDisplayContext.getParamMap().get("configId");
        if (Objects.nonNull(configId)){
            return;
        }

        Integer channel = getChannel(pageFrom);
        AdviceParamDTO adviceParamDTO = new AdviceParamDTO();
        adviceParamDTO.setMaterial(queryWord);
        if (Objects.nonNull(configType)){
            adviceParamDTO.setConfigType(configType);
        }else {
            adviceParamDTO.setConfigType(AdviceConfigEnumCollection.ConfigType.QUERY.getType());
        }
        adviceParamDTO.setTenantId(TenantTypeEnum.JD_JD.getCode());
        adviceParamDTO.setChannel(channel);
        adviceParamDTO.setRole(1);//非医
        adviceParamDTO.setPin(pageDisplayContext.getUserPin());
        AdviceAssociateDTO adviceAssociateDTO = adviceConfigQueryExportRpc
                .singleQueryAdviceByMaterial(adviceParamDTO);
        if (Objects.isNull(adviceAssociateDTO)) {
            Boolean queryDoctorConfigSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "query_doctor_config_switch", true);
            if (queryDoctorConfigSwitch){
                adviceParamDTO.setRole(0);//医生
                adviceAssociateDTO = adviceConfigQueryExportRpc
                        .singleQueryAdviceByMaterial(adviceParamDTO);
            }
        }
        if (Objects.nonNull(adviceAssociateDTO)) {
            List<AdviceCardDTO> cardList = adviceAssociateDTO.getCardList();
            if (CollectionUtil.isNotEmpty(cardList)) {
                cardList.sort(Comparator.comparing(AdviceCardDTO::getSort));
                adviceAssociateDTO.setCardList(cardList);
            }
            pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_ADVICE_CONFIG, adviceAssociateDTO);
        }
    }

    /**
     * 渠道处理
     * @param pageFrom
     * @return
     */
    private Integer getChannel(Object pageFrom){
        //渠道处理
        String json = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PAGE_AND_CHANNEL_MAPPING,
                "{\"SkuDetailQA\":2,\"DrugDetail\":3}");
        Map<String, Integer> map = JsonUtil.parseObject(json, new TypeReference<Map<String, Integer>>() {
        });
        //获取非医配置位，可能没有pageFrom，默认是：商详问医生  渠道就是1
        Integer channel = 1;
        if (Objects.nonNull(pageFrom)) {
            channel = map.get(pageFrom);
            //如果有pageFrom，但是pageFrom映射不到任何渠道，说明是没有渠道，兜底到-1
            channel =  channel == null ? -1 : channel;
        }

        return  channel;
    }

}
