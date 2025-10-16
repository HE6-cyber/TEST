package com.jd.newnethp.diag.front.center.service.script.utils;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.diag.NethpDiagInfoService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;

/**
 * DiagEventCheckDiagListener监听历史数据刷新用户问诊单id缓存工具脚本
 *
 * @author pengdeman
 */
public class FrontFassRefreshUserDiagIdCacheScript extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private NethpDiagInfoService nethpDiagInfoService;

    @Override
    public Object run(Binding binding) {
        String pinDiagIdJson = "{\"jd_5c438c91a4c6f\":219384001528451,\"jd_7601aab5effc9\":219394018660573,\"jd_zTbkPOTPiZeG\":219394026123080,\"jd_TdFQtrDjkbVo\":219404043867608,\"jd_pGYzBeOwddNn\":219404041003927,\"jd_76cad2edcafa0\":219404042096485,\"jd_MHuYdNnEfxqf\":219474209959244,\"兰轩722\":219474209411394,\"jd_55d00a2cc91ad\":219474206628668,\"陈小忠49\":219474215653077,\"jd_56301434e2461\":219684692607476,\"jd_OYfHKYgwxzdY\":219714777952558,\"ed850607\":219664647813126,\"jd_WXwGBCDDiRRY\":219664647000720,\"jd_yQZBbnICyuuU\":219604501126006,\"jd_LSgsIazxXtuv\":219604508822087,\"jd_7f6dbd560ac3b\":223711718018299,\"jd_45474406be255\":223721725523071,\"jd_oFHZOsMiYFFI\":219474206912920,\"jd_tLKwanbfEffR\":219474209649694,\"jd_776007e976cd5\":219383995074115,\"jd_76cad2edcafa0\":219404042381403,\"jd_7d584add723bc\":219564410017594,\"jd_4ba1f66234bbf\":219434120692781,\"jd_6134f8c5499e9\":219404044510275,\"jd_jAaeniczTXLs\":219414064147290,\"jd_548ccd4ae81ac\":219404050344380,\"jd_53bca298c4a85\":219614526070750,\"jd_5bbed31023ad0\":219744861915147,\"jd_4440a7377f430\":219744861747435,\"jd_5b92f17ba0849\":219815120259128,\"jd_LuFkjmQZbudy\":220035835954670,\"海升浆果\":2237021722931148,\"13920331180\":2237321854656299,\"jd_664559ad6c85e\":223731728975649,\"jd_4f0d72348a937\":223661687531735,\"jd_6d3864eb90c68\":21682856418970,\"jd_658341db8edf0\":219394017170520,\"jd_739304016b04f\":219394020783877,\"A1548036367\":219394024489380,\"jd_SXukxFyrXwRs\":219404043120191,\"jd_CYGmylNErbsx\":219394027031214,\"jd_xhLsGuQjVGDh\":219394028071163,\"jd_645b3a97a70c4\":219614526383893,\"jd_jqSJHRHgmPUp\":219614524534051,\"jd_78ee837f625d2\":219614523947994,\"jd_MgJWNUpgZUBE\":219474210116104,\"jd_5bce24aac3628\":219474209803718,\"jd_JJdLOwjiLmQa\":219474208825841,\"johnny3366\":219454168577904,\"jd_566e90ea66681\":219664649696352,\"jd_mVYiZjqfgOln\":219664649594026,\"jd_7dbe6ba87f8dd\":219724807083634,\"jd_MIuigGnblZgJ\":219744861341045,\"jd_JmRbDSAUlZPL\":219805073805099,\"FENGYANTU\":2219614133643801,\"jd_4bd34c2ee3322\":223641671443849,\"jd_aKNCAMLeTXyR\":219384002859207,\"jd_DnJmImvBpWyk\":219383996193671,\"jd_417986edb774d\":219434112565437,\"654917685_m\":219444144872158,\"jd_kaIyqFbIYlxQ\":219614525318453,\"jd_tYWAqTwdWtDp\":219614525673951,\"jd_5e87480037a96\":219614524999139,\"jd_NntPZxnZadZG\":219604509046033,\"jd_mVYiZjqfgOln\":219664649447349,\"jd_521b7d2c21d6d\":219684693090262,\"jd_7ef3289503c42\":220136147266204,\"fitying\":2209210087954930,\"lqdcnmdb\":2237321874584671,\"wuhttt_m\":2237321873337007,\"SeaQL\":2237221838117364,\"jd_YDqIDdFiDEEM\":223711719707306,\"jd_qxBCajpe55iqtc8\":2237021727141520,\"jd_44ca63f77cc02\":223721726430897,\"fengming020\":219474209067625,\"jd_ragMLVBdeLFX\":219474207662476,\"jd_IqemNTKhDaiK\":219474207456550,\"吴国光55446\":219474206837903,\"jd_5014eeda548c1\":219373971833823,\"jd_5b95456d38d1c\":219404043146680,\"jd_62d6386ed6ae2\":219404041901322,\"jd_ZMqCWRWQGOkO\":219594478093739,\"jd_63905aba63f92\":219604510903774,\"jd_4b91dda1fb31f\":219604510370454,\"jd_5e839edf9f2af\":219604511339502,\"jd_BuUmhICZieOv\":219614527440585,\"salina6650\":219614527400274,\"jd_gpjtkJGZiYxo\":219614527561368,\"jd_ovDRAeCZtwKo\":219614527101295,\"jd_4c6c77c0bf532\":219614523679956,\"jd_7d60071fc3d7c\":219614525544647,\"jd_791a485724df1\":219594485391293,\"jd_vUMUHyPlkCID\":219684691921988,\"jd_oBGnbBtkbzJp\":219574439341367,\"jd_470630505940d\":220569076082600,\"10181818-56300853\":2215612669733840,\"ym19921214\":223661683352900,\"南山现\":2236421358764286,\"jd_7766315f7a5f8\":219394019742431,\"jd_5a3096e43808d\":219404041393311,\"jd_49de944dafce3\":219404042772141,\"jd_48247792f11b6\":219414063986865,\"jd_tYWAqTwdWtDp\":219614525757107,\"jd_VgwUzhfKycfn\":219614527911681,\"jd_627cce549321f\":219614526943073,\"jd_ULSLXUtfkYYx\":219644591404313,\"jd_7cfbabcc79048\":219474206814618,\"jd_aENFBWiKJUAt\":219474207035121,\"jd_5db51b4e1efbb\":219474207618829,\"wduIUAiPYbnNeg\":219474208432233,\"jd_DFAaGvUGEYRi\":219474207301161,\"jd_fnsFRfQjyett\":219604509421375,\"jd_5c7b26e7a656c\":219604509539109,\"jd_5e8db0375f38a\":219684692340540,\"jd_cdGNFkQtxvaW\":219724807285678,\"jd_CfLCwHxJbced\":219724806938435,\"jd_5504c9ff6275e\":2214312228336635,\"jd_56dbe879b97af\":2223615497550917,\"wdRRqpLFeVyDOv\":2236821586375580,\"jd_624415014b43e\":2236721505208099,\"h12987\":223721726700666,\"jd_6902a83ff283a\":219384001553794,\"jd_7dbf227791358\":219384002021978,\"jd_50026f9c4af45\":219383995694052,\"artistok\":219383996546467,\"jd_tMvYzFcEUUsz\":219394020733635,\"jd_55142fbcaac8a\":219394025623087,\"jd_IeoRZuiymNsN\":219404048196088,\"jd_67fac085d11c1\":219474209459927,\"jd_4e5207a4c4dee\":219604505108985,\"jd_WmWPNeyBzXtM\":219614526137872,\"jd_645bd1e394650\":219614528280202,\"jd_DENndoklARbi\":219614524721221,\"jd_NIPVBUFWNTJT\":219614524360910,\"jd_NyndhROPkTZx\":219614524966932,\"jd_764123ebb3548\":219674666726345,\"jd_5725650ee192f\":220569086840989,\"wdqPwhMrWzVtLp\":2237121771748028,\"jd_5409d2d250793\":223701711716570,\"jd_5e2f608ceb0e4\":219604502419817,\"jd_VtmOTuDLIiEp\":219614525913145,\"jd_VtmOTuDLIiEp\":219614525764902,\"jd_5d7c17249cf06\":219614526741178,\"jd_VKxfBEXLDqFH\":219644592515788,\"wdNDmACwxfUrgrc\":219684695256983,\"jd_79870bac03acc\":219684691352274,\"jd_6caf4109ea6e8\":219464184739940,\"jd_bPxXkkJNDXIH\":219474206608897,\"jd_5d2ceb1388152\":219474208384623,\"jd_5fece3971ad6e\":219474209212190,\"jd_6e5f46d0a005c\":219474210198928,\"jd_48dab358cf539\":219404041421142,\"jd_wmUAOaxLvDse\":219404043967938,\"jd_48f47dca706fb\":219744860761232,\"jd_sFPOsafdAxrG\":219744861174077,\"wangjunqiang0531\":223721728476507,\"jd_4a988d1d7a5ee\":223711718659747,\"wdbkLaCVCmLqIL\":2237121749037623,\"wdBLFPSKWIGZKh\":223701710654211,\"jd_5eab0ba0a974d\":2236521414511371}";
        Map<String, Long> pinDiagIdMap = JsonUtil.parseObject(pinDiagIdJson, Map.class);
        pinDiagIdMap.forEach((k, v) -> {
            NethpDiagInfo diagInfo = nethpDiagInfoService.queryNethpDiagInfo(v, k);
            if (!Objects.equals(DiagTypeEnum.SURVEY_SKU_DIAG_TYPE.getId(), diagInfo.getDiagType()) && !Objects.equals(DiagTypeEnum.FAMILY_CARD.getId(), diagInfo.getDiagType())) {
                String cacheKey = this.getCacheKey(diagInfo);
                Long num = jimRedisService.sAdd(cacheKey, diagInfo.getPlatformDiagId().toString());
                logger.info("FrontFassRefreshUserDiagIdCacheScript, cacheKey={}, 成功写入{}个, diagId:{}", cacheKey, num, diagInfo.getPlatformDiagId());
            } else {
                logger.info("FrontFassRefreshUserDiagIdCacheScript, 写入失败 diagId:{}，diagType:{}", diagInfo.getPlatformDiagId(), diagInfo.getDiagType());
            }
        });
        logger.info("FrontFassRefreshUserDiagIdCacheScript end");
        return null;
    }

    public String getCacheKey(NethpDiagInfo diagInfo) {
        String userPin = diagInfo.getUserPin();
        String cacheKey = RedisConstant.USER_DIAG_CACHE + userPin;
        String innerBusinessData = diagInfo.getInnerBusinessData();
        if (StringUtil.isNotBlank(innerBusinessData)) {
            JSONObject innerBusinessDataJsonObject = JsonUtil.parseObject(innerBusinessData);
            Integer businessScene = innerBusinessDataJsonObject.getInteger("businessScene");
            if (businessScene != null) {
                // 判断业务场景值是否家医
                if (duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DiagOrderConstants.FAMILY_DOCTOR_BUSINESS_SCENE, businessScene + "")) {
                    cacheKey = RedisConstant.USER_FAMILY_DIAG_CACHE + userPin;
                }
            }
        }
        return cacheKey;
    }
}
