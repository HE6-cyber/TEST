package com.jd.newnethp.diag.front.center.service.im;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.dto.RightImDTO;
import com.jd.newnethp.diag.front.center.service.patient.im.ImService;
import com.jd.newnethp.diag.front.center.service.patient.im.impl.ImServiceImpl;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.mancenter.impl.MessageTemplateInfoExportRpcImpl;
import com.jd.newnethp.diag.man.center.export.dto.MessageTemplateInfoDTO;
import com.jd.newnethp.in.diag.export.im.dto.TenantSessionDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * IM单元测试
 *
 * @author zhaobaolin1
 * @date 2022-08-08 2:15 下午
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ImSericeImpl {

    @InjectMocks
    private ImServiceImpl imServiceImpl;

    @Mock
    private ImQueryExportRpc imQueryExportRpc;

    @Mock
    private MessageTemplateInfoExportRpcImpl messageTemplateInfoExportRpc;

    @Test
    public void rightEnterIm(){

        //通过订单号获取会话信息
        Long orderId = 22222L;
        String userPin = "aaaa";
        PowerMockito.when(imQueryExportRpc.queryTenantSession(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(this.bulidTenantSessionDTO());
        PowerMockito.when(imQueryExportRpc.queryTenantSessions(Mockito.any(), Mockito.any())).thenReturn(this.bulidTenantSessionDTOList());
        PowerMockito.when(messageTemplateInfoExportRpc.queryOnline(Mockito.any())).thenReturn(this.buildMessageTemplateInfoDTO());

        RightImDTO rightImDTO = imServiceImpl.rightEnterIm(orderId, userPin);
        System.err.println(JsonUtil.toJSONString(rightImDTO));
        Assert.assertNotNull(rightImDTO);

        //通过用户PIN获取会话信息
        RightImDTO rightImDTO2 = imServiceImpl.rightEnterIm(null, userPin);
        System.err.println(JsonUtil.toJSONString(rightImDTO2));

        Assert.assertNotNull(rightImDTO2.getTenantType());
        Assert.assertNotNull(rightImDTO2);

    }

    private List<TenantSessionDTO> bulidTenantSessionDTOList(){
        List<TenantSessionDTO> tenantSessionDTOList = new ArrayList<>();
        TenantSessionDTO tenantSessionDTO = new TenantSessionDTO();
        tenantSessionDTO.setAddressBookType("");
        tenantSessionDTO.setId(0L);
        tenantSessionDTO.setTenantType("JD8888");
        tenantSessionDTO.setUserPin("");
        tenantSessionDTO.setPinType(0);
        tenantSessionDTO.setSid("");
        tenantSessionDTO.setStatus(0);
        tenantSessionDTO.setCreated(new Date());
        tenantSessionDTO.setModified(new Date());
        tenantSessionDTO.setInnerData("");
        tenantSessionDTO.setDealType(0);
        tenantSessionDTO.setDelPin("");
        tenantSessionDTO.setInnerData("{\"serviceSkuId\":11111}");
        tenantSessionDTO.setDelTime(new Date());
        tenantSessionDTOList.add(tenantSessionDTO);
        return tenantSessionDTOList;
    }

    private TenantSessionDTO bulidTenantSessionDTO(){
        TenantSessionDTO tenantSessionDTO = new TenantSessionDTO();
        tenantSessionDTO.setAddressBookType("");
        tenantSessionDTO.setId(0L);
        tenantSessionDTO.setTenantType("JD8888");
        tenantSessionDTO.setUserPin("");
        tenantSessionDTO.setPinType(0);
        tenantSessionDTO.setSid("");
        tenantSessionDTO.setStatus(0);
        tenantSessionDTO.setCreated(new Date());
        tenantSessionDTO.setModified(new Date());
        tenantSessionDTO.setInnerData("{\"serviceSkuId\":11111}");
        tenantSessionDTO.setDealType(0);
        tenantSessionDTO.setDelPin("");
        tenantSessionDTO.setDelTime(new Date());
        return tenantSessionDTO;
    }

    private List<MessageTemplateInfoDTO> buildMessageTemplateInfoDTO(){
        List<MessageTemplateInfoDTO> messageTemplateInfoDTOS = new ArrayList<>();
        MessageTemplateInfoDTO messageTemplateInfoDTO = new MessageTemplateInfoDTO();
        messageTemplateInfoDTO.setId("");
        messageTemplateInfoDTO.setTemplateId("");
        messageTemplateInfoDTO.setScene("");
        messageTemplateInfoDTO.setPaySuccessList(Lists.newArrayList());
        messageTemplateInfoDTO.setUploadSuccessList(Lists.newArrayList());
        messageTemplateInfoDTO.setErp("");
        messageTemplateInfoDTO.setStatus(0);
        messageTemplateInfoDTO.setStatusDesc("");
        messageTemplateInfoDTO.setServiceSkuId("");
        messageTemplateInfoDTO.setSkuid("");
        messageTemplateInfoDTO.setDiagCreateList(Lists.newArrayList());
        messageTemplateInfoDTO.setDoctorReplyList(Lists.newArrayList());
        messageTemplateInfoDTOS.add(messageTemplateInfoDTO);
        return messageTemplateInfoDTOS;
    }

    @Test
    public void testSid() {
        String resultUrl ="";
        com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO = JsonUtil.parseObject("{\"businessData\":\"{\\\"businessScene\\\":121,\\\"rightPackageId\\\":\\\"129439221415953\\\",\\\"graySign\\\":3,\\\"rightId\\\":\\\"129439221417153\\\",\\\"servicePackageId\\\":129439221415953}\",\"businessIdentification\":\"0000000000\",\"cancelStatus\":42,\"diagType\":10015,\"diagnoseStatus\":2,\"diseaseDesc\":\"的订单\",\"doctorId\":263511062412,\"doctorName\":\"测试huqingpeng-2\",\"doctorPin\":\"hqpM8010\",\"firstDepartmentCode\":35,\"firstDepartmentName\":\"其他科\",\"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000000\\\",\\\"businessScene\\\":121,\\\"customerTags\\\":[],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":749061}],\\\"doctorPartnerData\\\":{},\\\"familyServiceCardInnerData\\\":{\\\"beneficialId\\\":129439221417153,\\\"beneficialName\\\":\\\"个人版京东健康专家会诊预发\\\",\\\"beneficialProvider\\\":136,\\\"packageId\\\":129439221415953,\\\"relationDoctorId\\\":263511062412,\\\"relationDoctorName\\\":\\\"测试huqingpeng-2\\\",\\\"relationDoctorPin\\\":\\\"hqpM8010\\\"},\\\"gid\\\":\\\"1060001102427\\\",\\\"initialLimitTimes\\\":1440,\\\"isTrade\\\":12,\\\"patientInitials\\\":\\\"C\\\",\\\"patientPinyin\\\":\\\"CS\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"1\\\",\\\"productId\\\":9166816,\\\"realDoctorName\\\":\\\"测试huqingpeng-2\\\",\\\"receptionPin\\\":\\\"hqpM8010\\\",\\\"sceneCode\\\":\\\"basic\\\",\\\"sidStyle\\\":19,\\\"submitOrgId\\\":\\\"0\\\"}\",\"orderId\":256351547140,\"orderTime\":1667380242000,\"patientBirthday\":631123200000,\"patientId\":1184656283371,\"patientName\":\"测试\",\"patientSex\":2,\"payStatus\":83,\"platformDiagId\":219805089382415,\"receptionDoctorId\":263511062412,\"receptionDoctorName\":\"测试huqingpeng-2\",\"receptionFirstDepartmentName\":\"其他科\",\"receptionHospitalName\":\"天津市中西医结合医院\",\"receptionSecondDepartmentName\":\"护理咨询\",\"secondDepartmentCode\":7300115,\"secondDepartmentName\":\"护理咨询\",\"serviceType\":1,\"tenantType\":\"JD8888\",\"userPin\":\"jd_6834c8ac539ab\"}", com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO.class);
        if (Objects.nonNull(diagInfoDTO) && Objects.nonNull(diagInfoDTO.getInnerBusinessData()) && Objects.nonNull(diagInfoDTO.getBusinessData())) {
            String businessData = diagInfoDTO.getBusinessData();
            InnerBusinessData innerBusinessData = JsonUtil.parseObject(diagInfoDTO.getInnerBusinessData(), InnerBusinessData.class);
            JSONObject jsonObject = JsonUtil.parseObject(businessData);
            if (Objects.nonNull(jsonObject)) {
                Integer graySign = jsonObject.getInteger("graySign");
//                logger.info();
                //判断有无灰度标识，返回imUrl
                if (Objects.equals(graySign,3)) {
                    String sid = StringUtil.isNotBlank(innerBusinessData.getSid()) ? innerBusinessData.getSid() : innerBusinessData.getGid();
                    if (StringUtil.isNotBlank(sid)) {

                        //再根据环境给出url
                        if (StringUtil.equals("yfb","yfb")) {
                            //家医Im预发
                            resultUrl = "https://u8s0.m.jd.com/JDF_DoctorIm/im?jdfSid="+sid;
                        } else {
                            resultUrl = "https://hlc.m.jd.com/JDF_DoctorIm/im?jdfSid="+sid;
                        }
                    }
                }
            }
            System.out.println(resultUrl);

        }}

}
