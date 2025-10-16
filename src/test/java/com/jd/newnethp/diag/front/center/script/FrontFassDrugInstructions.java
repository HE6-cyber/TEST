package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.ProductInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.drug.BpDrugInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.remote.PriceInfoServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugDetailInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.*;

public class FrontFassDrugInstructions extends SingletonScript {

    /**
     * logger
     */
    private final static Logger logger = LoggerFactory.getLogger(FrontFassDrugInstructions.class);

    @Resource
    private ProductInfoRpc productInfoRpc;
    @Resource
    private PriceInfoServiceRpc priceInfoServiceRpc;
    @Resource
    private BpDrugInfoExportRpc bpDrugInfoExportRpc;

    @Override
    public Object run(Binding binding) {
        Map variables = binding.getVariables();
        if (MapUtils.isEmpty(variables)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> result = new HashMap<>();
        JSONObject param = new JSONObject(variables);
        String drugskuId = param.getString("drugskuId");
        if (StringUtil.isBlank(drugskuId)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        logger.info("FrontFassDrugInstructions->drugskuId:{}", drugskuId);
        //sku信息 价格，名称，图片等信息Map
        SkuInfoVO drugSkuInfo = productInfoRpc.getSkuInfoVO(drugskuId);
        logger.info("FrontFassDrugInstructions->getPreDiagExecuteInitData,drugSkuInfo={}", JsonUtil.toJSONString(drugSkuInfo));
        //拼接药品说明书上的药品sku展示的相关参数
        String skuImgUrl = drugSkuInfo.getSkuImgUrl();
        Map<String, String> skuMap = priceInfoServiceRpc.getRealPriceInfo(new HashSet<>(Arrays.asList(drugSkuInfo.getSkuId())));
        logger.info("FrontFassDrugInstructions->skuMap={}", skuMap);
        if (org.apache.commons.collections4.MapUtils.isNotEmpty(skuMap) && StringUtil.isNotBlank(skuImgUrl) && StringUtil.isNotBlank(drugSkuInfo.getSkuName()) && StringUtil.isNotBlank(drugSkuInfo.getSkuId())) {
            skuImgUrl = "https://img13.360buyimg.com/imagetools/" + skuImgUrl;
            Map<String,Object> skuInfoMap = new HashMap();
            skuInfoMap.put("skuImgUrl", skuImgUrl);
            skuInfoMap.put("skuName", drugSkuInfo.getSkuName());
            skuInfoMap.put("skuId", drugSkuInfo.getSkuId());
            skuInfoMap.put("skuPrice", skuMap.get(drugSkuInfo.getSkuId()));
            logger.info("FrontFassDrugInstructions->skuInfoMap={}", skuInfoMap);
            //将药品sku放入返回结果中
            result.put("skuInfo", skuInfoMap);
        }
        //药品信息 用法用量，主治功能等
        DrugDetailInfoDTO bpDrugDetailInfo = bpDrugInfoExportRpc.getBpDrugDetailInfo(Long.valueOf(drugskuId));
        logger.info("FrontFassDrugInstructions->bpDrugDetailInfo={}", JsonUtil.toJSONString(bpDrugDetailInfo));
        if (bpDrugDetailInfo == null || bpDrugDetailInfo.getDrugInfoMap().isEmpty()) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, String> drugInfoMap = bpDrugDetailInfo.getDrugInfoMap();
        logger.info("FrontFassDrugInstructions->drugInfoMap={}", drugInfoMap);

        //基本配置信息先行写入
        logger.info("FrontFassDrugInstructions->prepare write config");
        String config = getConfig();
        logger.info("FrontFassDrugInstructions->read config={}",config);
        Map configObject = JsonUtil.parseObject(config, Map.class);
        logger.info("FrontFassDrugInstructions->read configObject={}",configObject);
        result.putAll(configObject);
        logger.info("FrontFassDrugInstructions->read result={}",result);
        //主治功能
        Object indications = drugInfoMap.get("indications");
        //简版-主治功能
        Object indicationsBrief = drugInfoMap.get("indicationsBrief");
        //用法用量
        Object dosageAdministration = drugInfoMap.get("dosageAdministration");

        //没有主治功能,只显示用法用量，否则显示其他药品信息
        if (Objects.isNull(indications) && Objects.isNull(indicationsBrief)) {
            if (Objects.nonNull(drugInfoMap.get("dosageAdministrationBrief"))) {
                result.put("dosageAdministration", drugInfoMap.get("dosageAdministrationBrief"));

            } else if (Objects.nonNull(dosageAdministration)) {
                result.put("dosageAdministration", dosageAdministration);
            }
            logger.info("FrontFassDrugInstructions->null exists result={}", result);
            return result;
        }
        /**
         * 功能主治 indications
         * 用法用量 dosageAdministration
         * 有效期(月) shelfLife
         * 用药禁忌 contraindications
         * 储藏 storage
         * 注意事项  precautions
         * 不良反应 adverseReactions
         * 生产企业 manufacturer
         * 不良反应简版 adverseReactionsBrief、
         * 禁忌简版contraindicationsBrief、
         * 注意事项简版precautionsBrief、
         * 用法用量dosageAdministrationBrief、
         * 适应症简版indicationsBrief
         *其中 功能主治、 用法用量、用药禁忌、注意事项、不良反应 5字段有简洁版优先取简洁版本，否则取默认字段
         */
        //主治功能
        if (Objects.nonNull(indicationsBrief)) {
            //如果简短的主治功能不为null 优先取简短版
            result.put("indications", indicationsBrief);
        } else {
            result.put("indications", indications);
        }
        if (Objects.nonNull(drugInfoMap.get("dosageAdministrationBrief"))) {
            result.put("dosageAdministration", drugInfoMap.get("dosageAdministrationBrief"));
        } else if (Objects.nonNull(dosageAdministration)) {
            result.put("dosageAdministration", dosageAdministration);
        }
        if (Objects.nonNull(drugInfoMap.get("shelfLife"))) {
            result.put("shelfLife", drugInfoMap.get("shelfLife") + "月");
        }
        //优先取简短的用药禁忌
        if (Objects.nonNull(drugInfoMap.get("contraindicationsBrief"))) {
            result.put("contraindications", drugInfoMap.get("contraindicationsBrief"));
        } else if (Objects.nonNull(drugInfoMap.get("contraindications"))) {
            result.put("contraindications", drugInfoMap.get("contraindications"));
        }
        if (Objects.nonNull(drugInfoMap.get("storage"))) {
            result.put("storage", drugInfoMap.get("storage"));
        }
        // 优先取简短的 注意事项
        if (Objects.nonNull(drugInfoMap.get("precautionsBrief"))) {
            result.put("precautions", drugInfoMap.get("precautionsBrief"));
        } else if (Objects.nonNull(drugInfoMap.get("precautions"))) {
            result.put("precautions", drugInfoMap.get("precautions"));
        }
        // 优先取简短的 不良反应
        if (Objects.nonNull(drugInfoMap.get("adverseReactionsBrief"))) {
            result.put("adverseReactions", drugInfoMap.get("adverseReactionsBrief"));
        } else if (Objects.nonNull(drugInfoMap.get("adverseReactions"))) {
            result.put("adverseReactions", drugInfoMap.get("adverseReactions"));
        }
        if (Objects.nonNull(drugInfoMap.get("manufacturer"))) {
            result.put("manufacturer", drugInfoMap.get("manufacturer"));
        }
        logger.info("FrontFassDrugInstructions->exists result={}", result);
        return result;
    }


    //药品说明书基本配置信息
    private static String getConfig() {
        String jsonString = "{\n" +
                "    \"avatar\": \"https://img14.360buyimg.com/imagetools/jfs/t1/102936/23/44637/7036/66470b67Fee658d89/11021cec71d98131.png\",\n" +
                "    \"subTitle\": \"京东健康药师团队整理编写，严格校验\",\n" +
                "    \"backgroundImgUrl\": \"https://img11.360buyimg.com/imagetools/jfs/t1/136409/8/34302/94258/64dcdf68Faff92707/12ffd00046916173.png\",\n" +
                "    \"indicationsTitle\": \"常用于\",\n" +
                "    \"dosageAdministrationTitle\": \"建议剂量\",\n" +
                "    \"shelfLifeTitle\": \"有效期\",\n" +
                "    \"contraindicationsTitle\": \"用药禁忌\",\n" +
                "    \"storageTitle\": \"储藏\",\n" +
                "    \"precautionsTitle\": \"注意事项\",\n" +
                "    \"adverseReactionsTitle\": \"不良反应\",\n" +
                "    \"manufacturerTitle\": \"生产企业\",\n" +
                "    \"indicationsIcon\": \"https://img11.360buyimg.com/imagetools/jfs/t1/110605/24/37531/1004/64dd80dfF321b4ffa/9482f80459a5c0f2.png\",\n" +
                "    \"dosageAdministrationIcon\": \"https://img11.360buyimg.com/imagetools/jfs/t1/212057/16/35600/952/64dd80deF1d88b0fa/91c2642820c08aa6.png\",\n" +
                "    \"shelfLifeIcon\": \"https://img13.360buyimg.com/imagetools/jfs/t1/7426/38/22685/780/64df24a9F72251f94/79405ab1c4087e46.png\",\n" +
                "    \"contraindicationsIcon\": \"https://img11.360buyimg.com/imagetools/jfs/t1/193328/16/36339/1068/64dd80dfFfeb6b34f/25b1cbc4eefa4f80.png\",\n" +
                "    \"storageIcon\": \"https://img11.360buyimg.com/imagetools/jfs/t1/59921/32/22205/858/64df24a9F35bfe8c1/0d939000d90b81d0.png\",\n" +
                "    \"precautionsIcon\": \"https://img10.360buyimg.com/imagetools/jfs/t1/216468/20/32443/1158/64df24a9Fed4463ce/ac81b91c02a23efc.png\",\n" +
                "    \"adverseReactionsIcon\": \"https://img14.360buyimg.com/imagetools/jfs/t1/192902/2/36480/1293/64df24a9F81887e69/e6d5fb47bdf009b2.png\",\n" +
                "    \"manufacturerIcon\": \"https://img11.360buyimg.com/imagetools/jfs/t1/132970/3/36342/988/64df24a9F19d0098e/893dcec207ac2031.png\",\n" +
                "    \"title\": \"药品使用说明\",\n" +
                "    \"haveButton\": false\n" +
                "}";
        return jsonString;
    }
}
