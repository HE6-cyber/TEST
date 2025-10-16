package com.jd.newnethp.diag.front.center.afterprediagorderservice;

import com.alibaba.fastjson.TypeReference;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PreAfterDiagOrderDTO;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.impl.AfterPreDiagorderServiceImpl;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.service.DoctorInfoForDiagExportService;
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
 * 方法
 * com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService#getPreAfterDiagOrderInfo(java.lang.String, java.lang.Long, java.lang.Integer, java.lang.Integer)
 * 单元测试
 * @author chenweixu3
 * @date 2022/7/20 4:59 PM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class GetPreAfterDiagOrderInfoTest {

    @InjectMocks
    private AfterPreDiagorderServiceImpl afterPreDiagorderServiceImpl;

    @Mock
    private DoctorInfoForDiagExportService doctorInfoForDiagExportService;

    /**
     * 测试入参的校验
     */
    @Test
    public void getPreAfterDiagOrderInfoParamCheck(){
        // mock
        PowerMockito.when(doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType(Mockito.anyLong(), Mockito.anyInt(), Mockito.anyInt())).thenReturn(this.queryDoctorInfoByDocIdAndTypeForSuccessOne());
        // param
        String userPin = "";
        Long doctorId = null;
        Integer businessType = 1;
        Integer serviceTypeId = 1;
        // invoke
        PreAfterDiagOrderDTO preAfterDiagOrderInfo = afterPreDiagorderServiceImpl.getPreAfterDiagOrderInfo(userPin, doctorId, businessType, serviceTypeId);
        // print
        System.out.println("getPreAfterDiagOrderInfoParamCheck -> " + JsonUtil.toJSONString(preAfterDiagOrderInfo));
    }

    /**
     * doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType 正常返回
     * 其医生职业信息也正常返回且数组中只有一个元素-医生
     * @return
     */
    @Test
    public void getPreAfterDiagOrderInfoSuccessOne(){
        // mock
        PowerMockito.when(doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType(Mockito.anyLong(), Mockito.anyInt(), Mockito.anyInt())).thenReturn(this.queryDoctorInfoByDocIdAndTypeForSuccessOne());
        // param
        String userPin = "";
        Long doctorId = 264812459246L;
        Integer businessType = 1;
        Integer serviceTypeId = 1;
        // invoke
        PreAfterDiagOrderDTO preAfterDiagOrderInfo = afterPreDiagorderServiceImpl.getPreAfterDiagOrderInfo(userPin, doctorId, businessType, serviceTypeId);
        // assert
        Assert.assertNotNull(preAfterDiagOrderInfo);
        Assert.assertNotNull(preAfterDiagOrderInfo.getDoctorInfo());
        Assert.assertNotNull(preAfterDiagOrderInfo.getDoctorInfo().getProfessionType());
        Assert.assertNotNull(preAfterDiagOrderInfo.getDoctorInfo().getProfessionTypeName());
        // print
        System.out.println("getPreAfterDiagOrderInfoSuccessOne -> " + JsonUtil.toJSONString(preAfterDiagOrderInfo));
    }

    /**
     * doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType 正常返回
     * 其医生职业信息也正常返回且数组中有多个元素-医生
     * @return
     */
    @Test
    public void getPreAfterDiagOrderInfoSuccessTwo(){
        // mock
        PowerMockito.when(doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType(Mockito.anyLong(), Mockito.anyInt(), Mockito.anyInt())).thenReturn(this.queryDoctorInfoByDocIdAndTypeForSuccessTwo());
        // param
        String userPin = "";
        Long doctorId = 264812459246L;
        Integer businessType = 1;
        Integer serviceTypeId = 1;
        // invoke
        PreAfterDiagOrderDTO preAfterDiagOrderInfo = afterPreDiagorderServiceImpl.getPreAfterDiagOrderInfo(userPin, doctorId, businessType, serviceTypeId);
        // assert
        Assert.assertNotNull(preAfterDiagOrderInfo);
        Assert.assertNotNull(preAfterDiagOrderInfo.getDoctorInfo());
        Assert.assertNotNull(preAfterDiagOrderInfo.getDoctorInfo().getProfessionType());
        Assert.assertNotNull(preAfterDiagOrderInfo.getDoctorInfo().getProfessionTypeName());
        // print
        System.out.println("getPreAfterDiagOrderInfoSuccessTwo -> " + JsonUtil.toJSONString(preAfterDiagOrderInfo));
    }

    /**
     * doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType 正常返回
     * 其医生职业信息无数据-无
     * @return
     */
    @Test
    public void getPreAfterDiagOrderInfoSuccessThree(){
        // mock
        PowerMockito.when(doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType(Mockito.anyLong(), Mockito.anyInt(), Mockito.anyInt())).thenReturn(this.queryDoctorInfoByDocIdAndTypeForSuccessThree());
        // param
        String userPin = "";
        Long doctorId = 264812459246L;
        Integer businessType = 1;
        Integer serviceTypeId = 1;
        // invoke
        PreAfterDiagOrderDTO preAfterDiagOrderInfo = afterPreDiagorderServiceImpl.getPreAfterDiagOrderInfo(userPin, doctorId, businessType, serviceTypeId);
        // assert
        Assert.assertNotNull(preAfterDiagOrderInfo);
        Assert.assertNotNull(preAfterDiagOrderInfo.getDoctorInfo());
        Assert.assertNotNull(preAfterDiagOrderInfo.getDoctorInfo().getProfessionType());
        Assert.assertNotNull(preAfterDiagOrderInfo.getDoctorInfo().getProfessionTypeName());
        // print
        System.out.println("getPreAfterDiagOrderInfoSuccessThree -> " + JsonUtil.toJSONString(preAfterDiagOrderInfo));
    }

    /**
     * doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType 正常返回
     * 其医生职业信息无数据-非医
     * @return
     */
    @Test
    public void getPreAfterDiagOrderInfoSuccessFour(){
        // mock
        PowerMockito.when(doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType(Mockito.anyLong(), Mockito.anyInt(), Mockito.anyInt())).thenReturn(this.queryDoctorInfoByDocIdAndTypeForSuccessFour());
        // param
        String userPin = "";
        Long doctorId = 264812459246L;
        Integer businessType = 1;
        Integer serviceTypeId = 1;
        // invoke
        PreAfterDiagOrderDTO preAfterDiagOrderInfo = afterPreDiagorderServiceImpl.getPreAfterDiagOrderInfo(userPin, doctorId, businessType, serviceTypeId);
        // assert
        Assert.assertNotNull(preAfterDiagOrderInfo);
        Assert.assertNotNull(preAfterDiagOrderInfo.getDoctorInfo());
        Assert.assertNotNull(preAfterDiagOrderInfo.getDoctorInfo().getProfessionType());
        Assert.assertNotNull(preAfterDiagOrderInfo.getDoctorInfo().getProfessionTypeName());
        // print
        System.out.println("getPreAfterDiagOrderInfoSuccessFour -> " + JsonUtil.toJSONString(preAfterDiagOrderInfo));
    }

    /**
     * doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType 异常返回
     * @return
     */
    @Test
    public void getPreAfterDiagOrderInfoFault(){
        // mock
        PowerMockito.when(doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType(Mockito.anyLong(), Mockito.anyInt(), Mockito.anyInt())).thenReturn(this.queryDoctorInfoByDocIdAndTypeForFault());
        // param
        String userPin = "";
        Long doctorId = 264812459246L;
        Integer businessType = 1;
        Integer serviceTypeId = 1;
        // invoke
        PreAfterDiagOrderDTO preAfterDiagOrderInfo = afterPreDiagorderServiceImpl.getPreAfterDiagOrderInfo(userPin, doctorId, businessType, serviceTypeId);
        // assert
        Assert.assertNull(preAfterDiagOrderInfo);
        // print
        System.out.println("getPreAfterDiagOrderInfoFault -> " + JsonUtil.toJSONString(preAfterDiagOrderInfo));
    }

    private JsfResult<DoctorDiagDTO> queryDoctorInfoByDocIdAndTypeForSuccessOne(){
        String dtoStr = "{\"affiliationBelong\":218,\"affiliationSource\":3,\"departmentId\":13,\"departmentName\":\"中医科\",\"docIdCode\":\"141420100005171\",\"docSex\":1,\"doctorAffiliationList\":[{\"affiliation\":3,\"affiliationName\":\"京东互医\",\"id\":935944},{\"affiliation\":4,\"affiliationName\":\"百度\",\"id\":1097322},{\"affiliation\":40,\"id\":1099826},{\"affiliation\":70,\"id\":1100150},{\"affiliation\":28,\"affiliationName\":\"名医汇\",\"id\":1108287},{\"affiliation\":64,\"id\":1116720}],\"doctorGoodAt\":\"性功能障碍：勃起功能障碍，阳痿，性欲低下、肾亏，性冷淡、早泄，手淫症、龟头敏感，失眠多梦、易疲劳。\\n男性不育症：少精，弱精，畸形精子症，精不液化，血精，附睾炎，精索静脉曲张，不射精。\\n前列腺疾病：前列腺炎（急性细菌性前列腺炎、非细菌性前列腺炎）、前列腺增生，尿频尿急尿不尽，尿痛，阴囊潮湿。\",\"doctorHeadPic\":\"jfs/t1/194243/9/24956/21987/62863d33Ee524d081/6ae4dbfc99291660.jpg\",\"doctorId\":264911081412,\"doctorIntro\":\"硕士研究生，副主任医师，中华中医药男科委员会委员，湖北省中医男科委员会委员。\",\"doctorName\":\"陈国超\",\"doctorTitleId\":2,\"doctorTitleName\":\"副主任医师\",\"famous\":false,\"fastRx\":true,\"hospitalGradeId\":3,\"hospitalGradeName\":\"三级甲等\",\"hospitalId\":15010081899,\"hospitalName\":\"武汉市武昌医院\",\"jobType\":1,\"orgUnit\":\"1251\",\"originDocId\":\"264812459246\",\"pin\":\"chao027_m\",\"professionInfoList\":[{\"professionName\":\"医生\",\"professionType\":1}],\"secondDepartId\":7300224,\"secondDepartName\":\"中医男科\",\"skus\":[{\"businessType\":1,\"canOpenRx\":true,\"onSellStatus\":8,\"originPrice\":0.000000,\"sceneCode\":\"basic\",\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9124303,\"skuImg\":\"jfs/t1/68532/36/18455/155649/62863d35Ed9abee8c/cd8faae0188e19d1.png\",\"skuName\":\"陈国超 中医男科 副主任医师 武汉市武昌医院\",\"sourceId\":1,\"sourceName\":\"京东\"}],\"source\":1,\"sourceDesc\":\"京东\",\"tenantId\":\"JD8888\",\"testFlag\":0}";
        DoctorDiagDTO dto = JsonUtil.parseObject(dtoStr, new TypeReference<DoctorDiagDTO>(){});
        JsfResult jsfResult = new JsfResult();
        jsfResult.setCode("0000");
        jsfResult.setMsg("OK");
        jsfResult.setSuccess(true);
        jsfResult.setData(dto);
        return jsfResult;
    }

    private JsfResult<DoctorDiagDTO> queryDoctorInfoByDocIdAndTypeForSuccessTwo(){
        String dtoStr = "{\"affiliationBelong\":218,\"affiliationSource\":3,\"departmentId\":13,\"departmentName\":\"中医科\",\"docIdCode\":\"141420100005171\",\"docSex\":1,\"doctorAffiliationList\":[{\"affiliation\":3,\"affiliationName\":\"京东互医\",\"id\":935944},{\"affiliation\":4,\"affiliationName\":\"百度\",\"id\":1097322},{\"affiliation\":40,\"id\":1099826},{\"affiliation\":70,\"id\":1100150},{\"affiliation\":28,\"affiliationName\":\"名医汇\",\"id\":1108287},{\"affiliation\":64,\"id\":1116720}],\"doctorGoodAt\":\"性功能障碍：勃起功能障碍，阳痿，性欲低下、肾亏，性冷淡、早泄，手淫症、龟头敏感，失眠多梦、易疲劳。\\n男性不育症：少精，弱精，畸形精子症，精不液化，血精，附睾炎，精索静脉曲张，不射精。\\n前列腺疾病：前列腺炎（急性细菌性前列腺炎、非细菌性前列腺炎）、前列腺增生，尿频尿急尿不尽，尿痛，阴囊潮湿。\",\"doctorHeadPic\":\"jfs/t1/194243/9/24956/21987/62863d33Ee524d081/6ae4dbfc99291660.jpg\",\"doctorId\":264911081412,\"doctorIntro\":\"硕士研究生，副主任医师，中华中医药男科委员会委员，湖北省中医男科委员会委员。\",\"doctorName\":\"陈国超\",\"doctorTitleId\":2,\"doctorTitleName\":\"副主任医师\",\"famous\":false,\"fastRx\":true,\"hospitalGradeId\":3,\"hospitalGradeName\":\"三级甲等\",\"hospitalId\":15010081899,\"hospitalName\":\"武汉市武昌医院\",\"jobType\":1,\"orgUnit\":\"1251\",\"originDocId\":\"264812459246\",\"pin\":\"chao027_m\",\"professionInfoList\":[{\"professionName\":\"医生\",\"professionType\":1},{\"professionName\":\"营养师\",\"professionType\":2}],\"secondDepartId\":7300224,\"secondDepartName\":\"中医男科\",\"skus\":[{\"businessType\":1,\"canOpenRx\":true,\"onSellStatus\":8,\"originPrice\":0.000000,\"sceneCode\":\"basic\",\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9124303,\"skuImg\":\"jfs/t1/68532/36/18455/155649/62863d35Ed9abee8c/cd8faae0188e19d1.png\",\"skuName\":\"陈国超 中医男科 副主任医师 武汉市武昌医院\",\"sourceId\":1,\"sourceName\":\"京东\"}],\"source\":1,\"sourceDesc\":\"京东\",\"tenantId\":\"JD8888\",\"testFlag\":0}";
        DoctorDiagDTO dto = JsonUtil.parseObject(dtoStr, new TypeReference<DoctorDiagDTO>(){});
        JsfResult jsfResult = new JsfResult();
        jsfResult.setCode("0000");
        jsfResult.setMsg("OK");
        jsfResult.setSuccess(true);
        jsfResult.setData(dto);
        return jsfResult;
    }

    private JsfResult<DoctorDiagDTO> queryDoctorInfoByDocIdAndTypeForSuccessThree(){
        String dtoStr = "{\"affiliationBelong\":218,\"affiliationSource\":3,\"departmentId\":13,\"departmentName\":\"中医科\",\"docIdCode\":\"141420100005171\",\"docSex\":1,\"doctorAffiliationList\":[{\"affiliation\":3,\"affiliationName\":\"京东互医\",\"id\":935944},{\"affiliation\":4,\"affiliationName\":\"百度\",\"id\":1097322},{\"affiliation\":40,\"id\":1099826},{\"affiliation\":70,\"id\":1100150},{\"affiliation\":28,\"affiliationName\":\"名医汇\",\"id\":1108287},{\"affiliation\":64,\"id\":1116720}],\"doctorGoodAt\":\"性功能障碍：勃起功能障碍，阳痿，性欲低下、肾亏，性冷淡、早泄，手淫症、龟头敏感，失眠多梦、易疲劳。\\n男性不育症：少精，弱精，畸形精子症，精不液化，血精，附睾炎，精索静脉曲张，不射精。\\n前列腺疾病：前列腺炎（急性细菌性前列腺炎、非细菌性前列腺炎）、前列腺增生，尿频尿急尿不尽，尿痛，阴囊潮湿。\",\"doctorHeadPic\":\"jfs/t1/194243/9/24956/21987/62863d33Ee524d081/6ae4dbfc99291660.jpg\",\"doctorId\":264911081412,\"doctorIntro\":\"硕士研究生，副主任医师，中华中医药男科委员会委员，湖北省中医男科委员会委员。\",\"doctorName\":\"陈国超\",\"doctorTitleId\":2,\"doctorTitleName\":\"副主任医师\",\"famous\":false,\"fastRx\":true,\"hospitalGradeId\":3,\"hospitalGradeName\":\"三级甲等\",\"hospitalId\":15010081899,\"hospitalName\":\"武汉市武昌医院\",\"jobType\":1,\"orgUnit\":\"1251\",\"originDocId\":\"264812459246\",\"pin\":\"chao027_m\",\"secondDepartId\":7300224,\"secondDepartName\":\"中医男科\",\"skus\":[{\"businessType\":1,\"canOpenRx\":true,\"onSellStatus\":8,\"originPrice\":0.000000,\"sceneCode\":\"basic\",\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9124303,\"skuImg\":\"jfs/t1/68532/36/18455/155649/62863d35Ed9abee8c/cd8faae0188e19d1.png\",\"skuName\":\"陈国超 中医男科 副主任医师 武汉市武昌医院\",\"sourceId\":1,\"sourceName\":\"京东\"}],\"source\":1,\"sourceDesc\":\"京东\",\"tenantId\":\"JD8888\",\"testFlag\":0}";
        DoctorDiagDTO dto = JsonUtil.parseObject(dtoStr, new TypeReference<DoctorDiagDTO>(){});
        JsfResult jsfResult = new JsfResult();
        jsfResult.setCode("0000");
        jsfResult.setMsg("OK");
        jsfResult.setSuccess(true);
        jsfResult.setData(dto);
        return jsfResult;
    }

    private JsfResult<DoctorDiagDTO> queryDoctorInfoByDocIdAndTypeForSuccessFour(){
        String dtoStr = "{\"affiliationBelong\":218,\"affiliationSource\":3,\"departmentId\":13,\"departmentName\":\"中医科\",\"docIdCode\":\"141420100005171\",\"docSex\":1,\"doctorAffiliationList\":[{\"affiliation\":3,\"affiliationName\":\"京东互医\",\"id\":935944},{\"affiliation\":4,\"affiliationName\":\"百度\",\"id\":1097322},{\"affiliation\":40,\"id\":1099826},{\"affiliation\":70,\"id\":1100150},{\"affiliation\":28,\"affiliationName\":\"名医汇\",\"id\":1108287},{\"affiliation\":64,\"id\":1116720}],\"doctorGoodAt\":\"性功能障碍：勃起功能障碍，阳痿，性欲低下、肾亏，性冷淡、早泄，手淫症、龟头敏感，失眠多梦、易疲劳。\\n男性不育症：少精，弱精，畸形精子症，精不液化，血精，附睾炎，精索静脉曲张，不射精。\\n前列腺疾病：前列腺炎（急性细菌性前列腺炎、非细菌性前列腺炎）、前列腺增生，尿频尿急尿不尽，尿痛，阴囊潮湿。\",\"doctorHeadPic\":\"jfs/t1/194243/9/24956/21987/62863d33Ee524d081/6ae4dbfc99291660.jpg\",\"doctorId\":264911081412,\"doctorIntro\":\"硕士研究生，副主任医师，中华中医药男科委员会委员，湖北省中医男科委员会委员。\",\"doctorName\":\"陈国超\",\"doctorTitleId\":2,\"doctorTitleName\":\"副主任医师\",\"famous\":false,\"fastRx\":true,\"hospitalGradeId\":3,\"hospitalGradeName\":\"三级甲等\",\"hospitalId\":15010081899,\"hospitalName\":\"武汉市武昌医院\",\"jobType\":1,\"orgUnit\":\"1251\",\"originDocId\":\"264812459246\",\"pin\":\"chao027_m\",\"professionInfoList\":[{\"professionName\":\"营养师\",\"professionType\":2}],\"secondDepartId\":7300224,\"secondDepartName\":\"中医男科\",\"skus\":[{\"businessType\":1,\"canOpenRx\":true,\"onSellStatus\":8,\"originPrice\":0.000000,\"sceneCode\":\"basic\",\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9124303,\"skuImg\":\"jfs/t1/68532/36/18455/155649/62863d35Ed9abee8c/cd8faae0188e19d1.png\",\"skuName\":\"陈国超 中医男科 副主任医师 武汉市武昌医院\",\"sourceId\":1,\"sourceName\":\"京东\"}],\"source\":1,\"sourceDesc\":\"京东\",\"tenantId\":\"JD8888\",\"testFlag\":0}";
        DoctorDiagDTO dto = JsonUtil.parseObject(dtoStr, new TypeReference<DoctorDiagDTO>(){});
        JsfResult jsfResult = new JsfResult();
        jsfResult.setCode("0000");
        jsfResult.setMsg("OK");
        jsfResult.setSuccess(true);
        jsfResult.setData(dto);
        return jsfResult;
    }

    private JsfResult<DoctorDiagDTO> queryDoctorInfoByDocIdAndTypeForFault(){
        JsfResult jsfResult = new JsfResult();
        jsfResult.setCode("9999");
        jsfResult.setMsg("NO");
        jsfResult.setSuccess(false);
        jsfResult.setData(null);
        return jsfResult;
    }

}