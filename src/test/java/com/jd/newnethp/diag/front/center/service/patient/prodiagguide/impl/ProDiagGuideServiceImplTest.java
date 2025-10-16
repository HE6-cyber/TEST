package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DiagStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugInDiagParamDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DrugInDiagResultDTO;
import com.jd.newnethp.diag.front.center.service.patient.order.OrderListService;
import com.jd.newnethp.diag.front.center.service.patient.presubmitorder.impl.ApplyPrescribeNewServiceImpl;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;


@RunWith(PowerMockRunner.class)
@PrepareForTest({ApplyPrescribeNewServiceImpl.class})
@PowerMockIgnore("javax.management.*")
public class ProDiagGuideServiceImplTest{

    @InjectMocks
    private ProDiagGuideServiceImpl proDiagGuideServiceImpl;

    @Mock
    private OrderListService orderListService;

    @Mock
    private DuccUtil duccUtil;

    @Test
    public void isHaveSameDrugDiagOrder() throws InvocationTargetException, IllegalAccessException {
        Method isHaveSameDrugDiagOrder = PowerMockito.method(ProDiagGuideServiceImpl.class, "isHaveSameDrugDiagOrder");
        String userPin = "zhang";
        DrugInDiagResultDTO drugInDiagResultDTO = new DrugInDiagResultDTO();
        DrugInDiagParamDTO drugInDiagParamDTO = new DrugInDiagParamDTO();
        PowerMockito.when(duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.RECOMMENDED_SCENE, Integer.class)).
                thenReturn(Lists.newArrayList(49,50,52,53,54,137,138,280,297,347,348));
        // case 没有进行中的问诊单
        PowerMockito.when(orderListService.getDiagInfoUnFinishedByUserPin(userPin,null)).thenReturn(null);
        isHaveSameDrugDiagOrder.invoke(proDiagGuideServiceImpl,userPin, drugInDiagResultDTO,drugInDiagParamDTO);
        Assert.assertEquals(drugInDiagResultDTO.getStatus(),DrugInDiagResultDTO.STATUS_NOTHING);

        drugInDiagParamDTO.setUserPin(userPin);
        drugInDiagParamDTO.setDrugSkuId(123L);
        // case sku 没有待接诊的
        PowerMockito.when(orderListService.getDiagInfoUnFinishedByUserPin(userPin,null)).thenReturn(getNethpDiagInfoSkuNoReply());
        isHaveSameDrugDiagOrder.invoke(proDiagGuideServiceImpl,userPin, drugInDiagResultDTO,drugInDiagParamDTO);
        Assert.assertEquals(drugInDiagResultDTO.getStatus(),DrugInDiagResultDTO.STATUS_FAKE_IM);

        // case sku 有待接诊的
        PowerMockito.when(orderListService.getDiagInfoUnFinishedByUserPin(userPin,null)).thenReturn(getNethpDiagInfoSkuReply());
        isHaveSameDrugDiagOrder.invoke(proDiagGuideServiceImpl,userPin, drugInDiagResultDTO,drugInDiagParamDTO);
        Assert.assertEquals(drugInDiagResultDTO.getStatus(),DrugInDiagResultDTO.STATUS_REAL_IM);

        drugInDiagParamDTO.setUserPin(userPin);
        drugInDiagParamDTO.setDrugSkuId(null);
        drugInDiagParamDTO.setMaterial("ceshi");
        // case query词 没有待接诊的
        PowerMockito.when(orderListService.getDiagInfoUnFinishedByUserPin(userPin,null)).thenReturn(getNethpDiagInfoQueryNoReply());
        isHaveSameDrugDiagOrder.invoke(proDiagGuideServiceImpl,userPin, drugInDiagResultDTO,drugInDiagParamDTO);
        Assert.assertEquals(drugInDiagResultDTO.getStatus(),DrugInDiagResultDTO.STATUS_FAKE_IM);

        // case query词 有待接诊的
        PowerMockito.when(orderListService.getDiagInfoUnFinishedByUserPin(userPin,null)).thenReturn(getNethpDiagInfoQueryReply());
        isHaveSameDrugDiagOrder.invoke(proDiagGuideServiceImpl,userPin, drugInDiagResultDTO,drugInDiagParamDTO);
        Assert.assertEquals(drugInDiagResultDTO.getStatus(),DrugInDiagResultDTO.STATUS_REAL_IM);

    }

    private List<NethpDiagInfo> getNethpDiagInfoSkuNoReply(){
        List<NethpDiagInfo> list = Lists.newArrayList();
        NethpDiagInfo nethpDiagInfo = new NethpDiagInfo();
        JSONObject innerBusinessData = new JSONObject();
        innerBusinessData.put("businessScene",49);
        JSONObject drugCommodityInfoInnerData = new JSONObject();
        drugCommodityInfoInnerData.put("skudId",123L);
        innerBusinessData.put("drugCommodityInfoInnerData",drugCommodityInfoInnerData);
        nethpDiagInfo.setInnerBusinessData(innerBusinessData.toJSONString());
        list.add(nethpDiagInfo);
        return list;
    }
    private List<NethpDiagInfo> getNethpDiagInfoSkuReply(){
        List<NethpDiagInfo> list = Lists.newArrayList();
        NethpDiagInfo nethpDiagInfo = new NethpDiagInfo();
        JSONObject innerBusinessData = new JSONObject();
        innerBusinessData.put("businessScene",49);
        JSONObject drugCommodityInfoInnerData = new JSONObject();
        drugCommodityInfoInnerData.put("skudId",123L);
        innerBusinessData.put("drugCommodityInfoInnerData",drugCommodityInfoInnerData);
        nethpDiagInfo.setInnerBusinessData(innerBusinessData.toJSONString());
        nethpDiagInfo.setDiagnoseStatus(DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus());
        list.add(nethpDiagInfo);
        return list;
    }

    private List<NethpDiagInfo> getNethpDiagInfoQueryNoReply(){
        List<NethpDiagInfo> list = Lists.newArrayList();
        NethpDiagInfo nethpDiagInfo = new NethpDiagInfo();
        JSONObject innerBusinessData = new JSONObject();
        innerBusinessData.put("businessScene",49);
        nethpDiagInfo.setInnerBusinessData(innerBusinessData.toJSONString());
        JSONObject businessData = new JSONObject();
        businessData.put("queryWord","ceshi");
        nethpDiagInfo.setInnerBusinessData(innerBusinessData.toJSONString());
        nethpDiagInfo.setBusinessData(businessData.toJSONString());
        list.add(nethpDiagInfo);
        return list;
    }
    private List<NethpDiagInfo> getNethpDiagInfoQueryReply(){
        List<NethpDiagInfo> list = Lists.newArrayList();
        NethpDiagInfo nethpDiagInfo = new NethpDiagInfo();
        JSONObject innerBusinessData = new JSONObject();
        innerBusinessData.put("businessScene",49);
        nethpDiagInfo.setInnerBusinessData(innerBusinessData.toJSONString());
        JSONObject businessData = new JSONObject();
        businessData.put("queryWord","ceshi");
        nethpDiagInfo.setInnerBusinessData(innerBusinessData.toJSONString());
        nethpDiagInfo.setBusinessData(businessData.toJSONString());
        nethpDiagInfo.setDiagnoseStatus(DiagStatusEnum.DOCTOR_REPLIED.getDiagnoseStatus());
        list.add(nethpDiagInfo);
        return list;
    }

}