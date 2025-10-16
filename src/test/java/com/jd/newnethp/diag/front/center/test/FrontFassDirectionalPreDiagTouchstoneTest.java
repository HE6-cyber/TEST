package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.BusinessTouchstoneParam;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.BusinessTouchstoneResult;
import com.jd.newnethp.diag.front.center.script.FrontFassDirectionalPreDiagTouchstone;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import groovy.lang.Binding;
import org.apache.commons.lang3.math.NumberUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;

/**
 * @ClassName FrontFassDirectionalPreDiagTouchstoneTest
 * @Description
 * @Author lvyifan
 * @Date 2023/5/22 15:17
 **/
@RunWith(MockitoJUnitRunner.class)
public class FrontFassDirectionalPreDiagTouchstoneTest {
    
    @Mock
    private DuccUtil mockDuccUtil;
    
    /**
     * doctorSearchRpc
     */
    @Mock
    private DoctorSearchRpc doctorSearchRpc;
    
    /**
     * grayscaleService
     */
    @Mock
    private GrayscaleService grayscaleService;
    
    @InjectMocks
    private FrontFassDirectionalPreDiagTouchstone frontFassDirectionalPreDiagTouchstoneTest;
    
    
    @Test
    public void testNonDermatology() {
        Map<String, Object> param = new HashMap<>();
        param.put("pin", "1111");
        param.put("doctorId", 245610747306L);
        final Binding binding = new Binding(param);
        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, FrontFassDirectionalPreDiagTouchstone.DIRECTIONAL_PRE_DIAG_TOUCHSTONE_ROUTER)).thenReturn(
                "[{\"module\":\"directionalPreDiag\",\"experimentKey\":\"defaultDepartment\",\"defaultVal\":\"0\",\"defaultConfig\":true,\"secondDepartIdList\":[]},{\"module\":\"directionalPreDiag\",\"experimentKey\":\"dermatologyDepartment\",\"defaultVal\":\"0\",\"defaultConfig\":false,\"secondDepartIdList\":[7300035,7300036,7300239,7300043,7300099]}]");
    
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
        doctorDetailClientParam.setDoctorId((Long) param.get("doctorId"));
    
        DoctorInfoDetailClientDTO detailClientDTO = JsonUtil.parseObject("{\"region\":\"\",\"doctorId\":245610747306,\"tenantId\":\"JD8888\",\"created\":1577417328000,\"modified\":1683587897000,\"status\":1,\"pin\":\"jd_ypZCZvjeEwyD\",\"cityId\":502,\"jobType\":1,\"hospitalName\":\"南阳市中心医院\",\"provinceId\":7,\"visibleStatus\":1,\"docName\":\"裴书飞\",\"departName\":\"内科\",\"docIntro\":\"郑州大学附属南阳中心医院消化内科。研究生学历，十二年临床一线工作经验，对消化内科常见多发疾病经验丰富，对各种危重症也有大量的临床经验和自己独到见解。愿为解除你的病痛，保驾护航。愿早日康复！\",\"docIdCode\":\"110410000054876\",\"commonName\":\"\",\"fullRecommend\":1,\"city\":\"南阳市\",\"doctorHeadPic\":\"jfs/t1/213512/5/20294/53691/62b959f8E59a92fe0/c507b8c0967b0316.jpg\",\"departId\":33,\"isFreeClinic\":0,\"famous\":false,\"docGoodAt\":\"累计7.3万接诊量。擅长胃炎  腹泻，便秘，肝炎，胃溃疡，十二指肠溃疡，幽门螺旋杆菌感染，反流性食管炎，肝硬化，营养不良等消化内科疾病的诊治。\",\"orgUnit\":\"1952\",\"doctorSex\":2,\"hospitalGrade\":3,\"testFlag\":0,\"doctorTitleId\":2,\"doctorType\":1,\"hospitalId\":15010079487,\"province\":\"河南\",\"isOverload\":0,\"operationalOpenRxStatus\":1,\"secondDepartId\":7300075,\"secondDepartName\":\"消化内科\",\"doctorTitleName\":\"副主任医师\",\"affiliationBelong\":3,\"professionTypeName\":\"医生\",\"professionType\":1,\"affiliationSource\":12,\"hospitalGradeName\":\"三级甲等\"}", DoctorInfoDetailClientDTO.class);
        when(doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam)).thenReturn(detailClientDTO);
    
        
        // 设置返回试金石结果
        BusinessTouchstoneResult businessTouchstoneResult = JsonUtil.parseObject("{\"grayscaleResult\":\"B\",\"resultKey\":\"result\",\"experimentId\":\"JDHNethpPatient_31915\"}", BusinessTouchstoneResult.class);
        when(grayscaleService.getBusinessTouchstoneResult(Mockito.any())).thenReturn(businessTouchstoneResult);
        final Object result = frontFassDirectionalPreDiagTouchstoneTest.run(binding);
        
        Assert.assertNotNull(result);
    }
    
    
    @Test
    public void testDermatology() {
        Map<String, Object> param = new HashMap<>();
        param.put("pin", "1111");
        param.put("doctorId", 364013585246L);
        final Binding binding = new Binding(param);
        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, FrontFassDirectionalPreDiagTouchstone.DIRECTIONAL_PRE_DIAG_TOUCHSTONE_ROUTER)).thenReturn(
                "[{\"module\":\"directionalPreDiag\",\"experimentKey\":\"defaultDepartment\",\"defaultVal\":\"0\",\"defaultConfig\":true,\"secondDepartIdList\":[]},{\"module\":\"directionalPreDiag\",\"experimentKey\":\"dermatologyDepartment\",\"defaultVal\":\"0\",\"defaultConfig\":false,\"secondDepartIdList\":[7300035,7300036,7300239,7300043,7300099]}]");
        
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
        doctorDetailClientParam.setDoctorId((Long) param.get("doctorId"));
        
        DoctorInfoDetailClientDTO detailClientDTO = JsonUtil.parseObject("{\"region\":\"光明区\",\"doctorId\":364013585246,\"tenantId\":\"JD8888\",\"created\":1679725116000,\"modified\":1684300743000,\"onSellStatus\":8,\"status\":1,\"pin\":\"jd_kanhurPsknws\",\"cityId\":1607,\"jobType\":1,\"hospitalName\":\"中国科学院大学深圳医院光明\",\"provinceId\":19,\"visibleStatus\":1,\"docName\":\"朱霞\",\"departName\":\"中医科\",\"docIntro\":\"从医二十余年，医学硕士，擅长中西医治疗临床常见皮肤病。并擅长常见中草药野外辨识。新冠疫情中，支援发热门诊，参与抗疫近三年。\",\"docIdCode\":\"141440300002678\",\"commonName\":\"中国科学院大学深圳医院（光明）,光明新区人民医院,深圳市光明新区中心医院\",\"fullRecommend\":0,\"city\":\"深圳市\",\"doctorHeadPic\":\"jfs/t1/116017/18/32105/34866/641da69aF2f3e3e1e/bfd385f07cfdf2f1.jpg\",\"departId\":13,\"isFreeClinic\":0,\"famous\":false,\"docGoodAt\":\"常见皮肤病如湿疹、痤疮、银屑病、白癜风、过敏性皮炎、神经性皮炎、带状疱疹、单纯疱疹、玫瑰糠疹、毛囊炎、体癣、股癣等的中西医治疗；常见性病如生殖器疱疹、复发性尿道炎的中西医治疗及其他性病的咨询与治疗；其他各科常见病及亚健康的中医调理和治疗；常见植物辨识及身边中草药应用。\",\"orgUnit\":\"750\",\"doctorSex\":2,\"hospitalGrade\":3,\"regionId\":6675,\"testFlag\":0,\"doctorTitleId\":2,\"doctorType\":1,\"hospitalId\":16011365603,\"province\":\"广东\",\"isOverload\":0,\"operationalOpenRxStatus\":1,\"secondDepartId\":7300043,\"secondDepartName\":\"中医皮肤科\",\"doctorTitleName\":\"副主任医师\",\"affiliationBelong\":20,\"professionTypeName\":\"医生\",\"professionType\":1,\"affiliationSource\":3,\"hospitalGradeName\":\"三级甲等\"}", DoctorInfoDetailClientDTO.class);
        when(doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam)).thenReturn(detailClientDTO);
        
        
        // 设置返回试金石结果
        BusinessTouchstoneResult businessTouchstoneResult = JsonUtil.parseObject("{\"grayscaleResult\":\"B\",\"resultKey\":\"result\",\"experimentId\":\"JDHNethpPatient_31919\"}", BusinessTouchstoneResult.class);
        when(grayscaleService.getBusinessTouchstoneResult(Mockito.any())).thenReturn(businessTouchstoneResult);
        final Object result = frontFassDirectionalPreDiagTouchstoneTest.run(binding);
        
        Assert.assertNotNull(result);
    }
}