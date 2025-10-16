package com.jd.newnethp.diag.front.center.service.rpc.jingbean.impl;

import com.jd.jpos.jingbean.rpc.dto.JPeasRequest;
import com.jd.jpos.jingbean.rpc.jsf.JingBeanJsfFacade;
import com.jd.jpos.jingbean.rpc.vo.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.JPeasRequestParam;
import com.jd.newnethp.diag.front.center.service.rpc.jingbean.JingBeanJsfFacadeRpc;
import com.jd.registry.util.Md5Util;
import com.jd.tp.common.masterdata.BU;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 京豆服务
 * author zhangshaodi
 *
 * @date 2022/8/24 10:14
 */
@Service
public class JingBeanJsfFacadeImpl implements JingBeanJsfFacadeRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private JingBeanJsfFacade jingBeanJsfFacade;

    @Resource
    private RedisLock redisLock;

    private static final String INCOME_BEANS_LOCK_KEY = "income_beans_lock_key_";

    @Override
    public Integer balanceBeans(String userPin) {


        try {
            JPeasRequest jPeasRequest = new JPeasRequest();
//        {'site': 301, 'domain': 'test', 'key': 'c1a054c49caf4df09ec52bcc6b2bc5a9', 'platformSource': 3,
//                'amount': 10, 'businessBill1': '123456', 'businessBill2': '789', 'businessId': '1112449',
//                'callerId': '129', 'memo': '备注信息', 'operator': 'admin', 'orgId': '6', 'pin': 'jjj', 'secondBusinessId': '10013',
//                'signature': '${md5(129_1112449_jjj_c1a054c49caf4df09ec52bcc6b2bc5a9)}', 'topBusinessId': '10000', 'sn': 'jjj_${timestamp()}",', 'userVisible': '1',
//                'userVisibleInfo': {'zh_CN': '迁移测试'}}

//            调用者编号（callId）：681
//            业务编号（businessId）：1007038
//            一级业务编号（topBusinessId）：10125
//            二级业务编号（secondBusinessId）：10126
//            密钥（key）：7d8894740caa4dee988b243e2bce60bc
//            机构号（orgId）：6

            jPeasRequest.setCallerId("681");
            jPeasRequest.setBusinessId("1007038");
            jPeasRequest.setPin(userPin);
            String sourStr = "681_1007038_"+userPin+"_7d8894740caa4dee988b243e2bce60bc";
            String md5Str = Md5Util.encode(sourStr);
            jPeasRequest.setSignature(md5Str);
            jPeasRequest.setTopBusinessId("10125");
            jPeasRequest.setSecondBusinessId("10126");
            jPeasRequest.setKey("7d8894740caa4dee988b243e2bce60bc");
            jPeasRequest.setDomain("newnethpfront");
            jPeasRequest.setSite(301);
            jPeasRequest.setOrgId("6");
            logger.info("JingBeanJsfFacadeImpl-->balanceBeans jPeasRequest={}", JsonUtil.toJSONString(jPeasRequest));
            Result<Integer> integerResult = jingBeanJsfFacade.balanceBeans(jPeasRequest);
            logger.info("JingBeanJsfFacadeImpl-->balanceBeans integerResult={}", JsonUtil.toJSONString(integerResult));
            if(integerResult !=null && BusinessErrorCode.SUCCESS.getCode().equals(integerResult.getCode()) && integerResult.getData()!=null){
                return integerResult.getData();
            }
        } catch (Exception e) {
            logger.error("JingBeanJsfFacadeImpl-->balanceBeans exception", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.GET_BALANCE_BEANS,
                    System.currentTimeMillis(),
                    String.format("查京豆余额异常。活动id=%s,userPin=%s", MDC.get(SystemConstant.RX_LOGID),userPin));
        }
        return null;
    }


    @Override
    public Boolean incomeBeans(JPeasRequestParam jPeasRequestParam) {
        try {
            boolean flag = redisLock.tryLock(INCOME_BEANS_LOCK_KEY + jPeasRequestParam.getBusinessBill1(), UUID.randomUUID().toString(), 5, TimeUnit.SECONDS);
            if(!flag){
                //防止重复调用，5秒内不能重复调用兜底
                return false;
            }
            JPeasRequest jPeasRequest = new JPeasRequest();
            jPeasRequest.setCallerId(jPeasRequestParam.getCallerId());
            jPeasRequest.setBusinessId(jPeasRequestParam.getBusinessId());
            jPeasRequest.setTopBusinessId(jPeasRequestParam.getTopBusinessId());
            jPeasRequest.setSecondBusinessId(jPeasRequestParam.getSecondBusinessId());
            jPeasRequest.setOrgId("6");
            jPeasRequest.setKey(jPeasRequestParam.getKey());
            jPeasRequest.setDomain(FrontConstant.JDOS_APP_NAME);

            StringBuilder sb = new StringBuilder();
            sb.append(jPeasRequestParam.getCallerId());
            sb.append("_");
            sb.append(jPeasRequestParam.getBusinessId());
            sb.append("_");
            sb.append(jPeasRequestParam.getUserPin());
            sb.append("_");
            sb.append(jPeasRequestParam.getKey());
            String signature = DigestUtils.md5DigestAsHex(sb.toString().getBytes()).toLowerCase();
            jPeasRequest.setSignature(signature);

            StringBuilder sn = new StringBuilder();
            sn.append(jPeasRequestParam.getUserPin());
            sn.append("_");
            sn.append(System.currentTimeMillis());
            jPeasRequest.setSn(sn.toString());
            jPeasRequest.setPin(jPeasRequestParam.getUserPin());
            jPeasRequest.setAmount(jPeasRequestParam.getAmount());

            //将原来memo的值转成 userVisibleInfo， key 是站点ID 值是前台展示信息
            Map<String, String> map = new HashMap<String, String>();
            map.put(BU.JD_COM.getLocaleCode(), jPeasRequestParam.getTitle());
            jPeasRequest.setUserVisibleInfo(map);
            jPeasRequest.setSite(BU.JD_COM.getId());

            jPeasRequest.setUserVisible("1");
            jPeasRequest.setBusinessBill1(jPeasRequestParam.getBusinessBill1());
            if(StringUtil.isNotBlank(jPeasRequestParam.getBusinessBill2())) {
                jPeasRequest.setBusinessBill2(jPeasRequestParam.getBusinessBill2());
            }
            Map<String, String> extMap = new HashMap<>();
            extMap.put("risk_subSys", FrontConstant.JDOS_APP_NAME);
            extMap.put("risk_ip", IpUtil.getInet4AddressNoException());
            jPeasRequest.setExtMap(extMap);
            logger.info("JingBeanJsfFacadeImpl-->incomeBeans jPeasRequest={}", JsonUtil.toJSONString(jPeasRequest));
            Result<String> result = jingBeanJsfFacade.incomeBeans(jPeasRequest);
            logger.info("JingBeanJsfFacadeImpl-->incomeBeans integerResult={}", JsonUtil.toJSONString(result));
            if(result !=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
                return true;
            }
        } catch (Exception e) {
            logger.error("JingBeanJsfFacadeImpl-->incomeBeans exception", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_INCOMEBEANS,
                    System.currentTimeMillis(),
                    String.format("发放京豆异常。logid=%s,userPin=%s", MDC.get(SystemConstant.RX_LOGID),jPeasRequestParam.getUserPin()));
        }
        return false;
    }
}
