package com.jd.newnethp.diag.front.center.service.vega.script;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AllDepartmentDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DepartmentService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.HospitalInfoSearchExportClientRpc;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import groovy.lang.Binding;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class QueryHospitalAndDepartScriptTest extends TestCase {

    @Rule
    public final ExpectedException exception = ExpectedException.none();
    private String excepted1 = "{\"isFamous\":0,\"commonName\":\"浙大一院,浙一,浙大一\",\"hospitalEmail\":\"\",\"subwayRoute\":\"\",\"city\":\"杭州市\",\"busRoute\":\"\",\"hospitalLogo\":\"\",\"cityId\":1213,\"hospitalHomeUrl\":\"https://m.healthjd.com/s/hospital/detail?hospitalId=15010079283\",\"focusHospital\":0,\"hospitalSortTop\":0,\"hospitalBlurb\":\"\",\"province\":\"浙江\",\"hospitalId\":15010079283,\"modified\":1684914374000,\"turnOutwardUrl\":\"\",\"departId\":2,\"departLevel\":1,\"medicalServiceGuide\":\"预约挂号 1、手机预约： 支付宝生活号“浙江大学医学院附属第一医院”、关注微信公众号“浙大一院”、支付宝小程序“浙江大学医学院附属第一医院”预约；\\n2、医院预约：自助机预约、医生诊间预约\\n3、社区预约：社区卫生服务中心 （可提前10天预约）\\n4、官网https://www.zy91.com/server#hlwyy浙大一院互联网医院预约；\\n开始放号时间：提前4周的下午15：00\\n\\n预约挂号须知：\\n1、实名制预约：需要您提供姓名、有效身份证件号码、有效手机号码等信息。预约不收取任何费用。\\n2、预约无效：若因就诊人提供的信息不正确，将视为无效预约。\\n3、预约取消：预约成功后，若不能按时就诊，请至少提前一天通过原途径取消预约。\\n4、分时段就诊：预约成功后，您会收到预约短信，短信内容提示您具体的就诊时段，请您合理安排时间、按时到达候诊区并进行自助报到。\\n5、温馨提示：就诊挂号当日有效，隔日自动作废。\\n*具体违约规则请查看各预约平台须知 联系浙江大学医学院附属第一医院，咨询预约挂号查询如何预约挂号。 总机：0571-87236114 突发原因导致门诊时间、出诊地点、门诊类型（普通、专家或特需门诊）、挂号费用的改变，请以医院当日公布为准。 门诊时间： 夏令08:00～12:00 14:00～17:30； 冬令08:00～12:00 08:00～12:00；\",\"introduction\":\"浙江大学医学院附属第一医院是集医疗、教学、科研于一体的大型三级甲等综合医院，以综合实力雄厚，医疗质量过硬，学科特色鲜明享誉海内外；同时也是浙江省医疗、教学、科研指导中心。建院至今，形成了“以卓越的医疗品质促进人类健康”的使命和“成为国际一流的医学中心”的愿景，创立了“严谨求实”的核心价值观和“以严谨的教育培养为基石，创新的科学研究为引领，卓越的医疗技术为保障，一流的健康服务为目标，依托科学的规范化管理，实现员工自我价值，创建国际一流医学中心”的发展思路。\",\"departName\":\"眼科\",\"hospitalDesc\":\"浙大一院,浙一,浙大一\",\"address\":\"浙江省杭州市上城区庆春路79号\",\"coordinate\":\"30.257612,120.177970\",\"hospitalGrade\":3,\"created\":1500705392000,\"hospitalSort\":14,\"hospitalName\":\"浙江大学医学院附属第一医院\",\"provinceId\":15,\"isState\":1,\"phone\":\"0571-87236114;0571-87236666\",\"regionId\":3408,\"isMilitaryHospital\":0,\"hospitalImage\":\"\",\"region\":\"上城区\",\"status\":1}";
    private String excepted2 = "{\"isFamous\":0,\"commonName\":\"浙大一院,浙一,浙大一\",\"hospitalEmail\":\"\",\"subwayRoute\":\"\",\"city\":\"杭州市\",\"busRoute\":\"\",\"hospitalLogo\":\"\",\"cityId\":1213,\"hospitalHomeUrl\":\"https://m.healthjd.com/s/hospital/detail?hospitalId=15010079283\",\"focusHospital\":0,\"hospitalSortTop\":0,\"hospitalBlurb\":\"\",\"province\":\"浙江\",\"hospitalId\":15010079283,\"modified\":1684914374000,\"turnOutwardUrl\":\"\",\"departId\":7300015,\"departLevel\":2,\"medicalServiceGuide\":\"预约挂号 1、手机预约： 支付宝生活号“浙江大学医学院附属第一医院”、关注微信公众号“浙大一院”、支付宝小程序“浙江大学医学院附属第一医院”预约；\\n2、医院预约：自助机预约、医生诊间预约\\n3、社区预约：社区卫生服务中心 （可提前10天预约）\\n4、官网https://www.zy91.com/server#hlwyy浙大一院互联网医院预约；\\n开始放号时间：提前4周的下午15：00\\n\\n预约挂号须知：\\n1、实名制预约：需要您提供姓名、有效身份证件号码、有效手机号码等信息。预约不收取任何费用。\\n2、预约无效：若因就诊人提供的信息不正确，将视为无效预约。\\n3、预约取消：预约成功后，若不能按时就诊，请至少提前一天通过原途径取消预约。\\n4、分时段就诊：预约成功后，您会收到预约短信，短信内容提示您具体的就诊时段，请您合理安排时间、按时到达候诊区并进行自助报到。\\n5、温馨提示：就诊挂号当日有效，隔日自动作废。\\n*具体违约规则请查看各预约平台须知 联系浙江大学医学院附属第一医院，咨询预约挂号查询如何预约挂号。 总机：0571-87236114 突发原因导致门诊时间、出诊地点、门诊类型（普通、专家或特需门诊）、挂号费用的改变，请以医院当日公布为准。 门诊时间： 夏令08:00～12:00 14:00～17:30； 冬令08:00～12:00 08:00～12:00；\",\"introduction\":\"浙江大学医学院附属第一医院是集医疗、教学、科研于一体的大型三级甲等综合医院，以综合实力雄厚，医疗质量过硬，学科特色鲜明享誉海内外；同时也是浙江省医疗、教学、科研指导中心。建院至今，形成了“以卓越的医疗品质促进人类健康”的使命和“成为国际一流的医学中心”的愿景，创立了“严谨求实”的核心价值观和“以严谨的教育培养为基石，创新的科学研究为引领，卓越的医疗技术为保障，一流的健康服务为目标，依托科学的规范化管理，实现员工自我价值，创建国际一流医学中心”的发展思路。\",\"departName\":\"新生儿科\",\"hospitalDesc\":\"浙大一院,浙一,浙大一\",\"address\":\"浙江省杭州市上城区庆春路79号\",\"coordinate\":\"30.257612,120.177970\",\"hospitalGrade\":3,\"created\":1500705392000,\"hospitalSort\":14,\"hospitalName\":\"浙江大学医学院附属第一医院\",\"provinceId\":15,\"isState\":1,\"phone\":\"0571-87236114;0571-87236666\",\"regionId\":3408,\"isMilitaryHospital\":0,\"hospitalImage\":\"\",\"region\":\"上城区\",\"status\":1}";
    @InjectMocks
    QueryHospitalAndDepartScript script;

    @Mock
    private HospitalInfoSearchExportClientRpc hospitalInfoSearchExportClientRpc;
    @Mock
    private DepartmentService departmentService;

    private HospitalDetailInfoClientDTO hospitalDto = JsonUtil.parseObject("{\"address\":\"浙江省杭州市上城区庆春路79号\",\"busRoute\":\"\",\"city\":\"杭州市\",\"cityId\":1213,\"commonName\":\"浙大一院,浙一,浙大一\",\"coordinate\":\"30.257612,120.177970\",\"created\":1500705392000,\"focusHospital\":0,\"hospitalBlurb\":\"\",\"hospitalDesc\":\"浙大一院,浙一,浙大一\",\"hospitalEmail\":\"\",\"hospitalGrade\":3,\"hospitalId\":15010079283,\"hospitalImage\":\"\",\"hospitalLogo\":\"\",\"hospitalName\":\"浙江大学医学院附属第一医院\",\"hospitalSort\":14,\"hospitalSortTop\":0,\"introduction\":\"浙江大学医学院附属第一医院是集医疗、教学、科研于一体的大型三级甲等综合医院，以综合实力雄厚，医疗质量过硬，学科特色鲜明享誉海内外；同时也是浙江省医疗、教学、科研指导中心。建院至今，形成了“以卓越的医疗品质促进人类健康”的使命和“成为国际一流的医学中心”的愿景，创立了“严谨求实”的核心价值观和“以严谨的教育培养为基石，创新的科学研究为引领，卓越的医疗技术为保障，一流的健康服务为目标，依托科学的规范化管理，实现员工自我价值，创建国际一流医学中心”的发展思路。\",\"isFamous\":0,\"isMilitaryHospital\":0,\"isState\":1,\"medicalServiceGuide\":\"预约挂号 1、手机预约： 支付宝生活号“浙江大学医学院附属第一医院”、关注微信公众号“浙大一院”、支付宝小程序“浙江大学医学院附属第一医院”预约；\\n2、医院预约：自助机预约、医生诊间预约\\n3、社区预约：社区卫生服务中心 （可提前10天预约）\\n4、官网https://www.zy91.com/server#hlwyy浙大一院互联网医院预约；\\n开始放号时间：提前4周的下午15：00\\n\\n预约挂号须知：\\n1、实名制预约：需要您提供姓名、有效身份证件号码、有效手机号码等信息。预约不收取任何费用。\\n2、预约无效：若因就诊人提供的信息不正确，将视为无效预约。\\n3、预约取消：预约成功后，若不能按时就诊，请至少提前一天通过原途径取消预约。\\n4、分时段就诊：预约成功后，您会收到预约短信，短信内容提示您具体的就诊时段，请您合理安排时间、按时到达候诊区并进行自助报到。\\n5、温馨提示：就诊挂号当日有效，隔日自动作废。\\n*具体违约规则请查看各预约平台须知 联系浙江大学医学院附属第一医院，咨询预约挂号查询如何预约挂号。 总机：0571-87236114 突发原因导致门诊时间、出诊地点、门诊类型（普通、专家或特需门诊）、挂号费用的改变，请以医院当日公布为准。 门诊时间： 夏令08:00～12:00 14:00～17:30； 冬令08:00～12:00 08:00～12:00；\",\"modified\":1684914374000,\"phone\":\"0571-87236114;0571-87236666\",\"province\":\"浙江\",\"provinceId\":15,\"region\":\"上城区\",\"regionId\":3408,\"status\":1,\"subwayRoute\":\"\",\"turnOutwardUrl\":\"\"}", HospitalDetailInfoClientDTO.class);
    String alldepartStr = "[{\"departLevel\":1,\"departName\":\"内科\",\"id\":33,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"内分泌科\",\"id\":7300078},{\"departLevel\":2,\"departName\":\"消化内科\",\"id\":7300075},{\"departLevel\":2,\"departName\":\"呼吸内科\",\"id\":7300072},{\"departLevel\":2,\"departName\":\"神经内科\",\"id\":7300074},{\"departLevel\":2,\"departName\":\"普通内科\",\"id\":7300106},{\"departLevel\":2,\"departName\":\"心血管内科\",\"id\":7300073},{\"departLevel\":2,\"departName\":\"老年病科\",\"id\":7300080},{\"departLevel\":2,\"departName\":\"风湿免疫科\",\"id\":7300079},{\"departLevel\":2,\"departName\":\"血液科\",\"id\":7300077},{\"departLevel\":2,\"departName\":\"肾病内科\",\"id\":7300076},{\"departLevel\":2,\"departName\":\"感染内科\",\"id\":7300241}]},{\"departLevel\":1,\"departName\":\"中医科\",\"id\":13,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"中医男科\",\"id\":7300224},{\"departLevel\":2,\"departName\":\"中医内科\",\"id\":7300037},{\"departLevel\":2,\"departName\":\"中医儿科\",\"id\":7300041},{\"departLevel\":2,\"departName\":\"中医皮肤科\",\"id\":7300043},{\"departLevel\":2,\"departName\":\"中医骨科\",\"id\":7300040},{\"departLevel\":2,\"departName\":\"中医呼吸科\",\"id\":7300133},{\"departLevel\":2,\"departName\":\"中医妇产科\",\"id\":7300039},{\"departLevel\":2,\"departName\":\"中医消化科\",\"id\":7300132},{\"departLevel\":2,\"departName\":\"中医外科\",\"id\":7300105},{\"departLevel\":2,\"departName\":\"中医眼科\",\"id\":7300038},{\"departLevel\":2,\"departName\":\"中医肛肠科\",\"id\":7300131},{\"departLevel\":2,\"departName\":\"中医心身医学科\",\"id\":7300126},{\"departLevel\":2,\"departName\":\"中医神经内科\",\"id\":7300136},{\"departLevel\":2,\"departName\":\"中医肝胆科\",\"id\":7300127},{\"departLevel\":2,\"departName\":\"中医肿瘤科\",\"id\":7300044},{\"departLevel\":2,\"departName\":\"中医心内科\",\"id\":7300135},{\"departLevel\":2,\"departName\":\"针灸推拿科\",\"id\":7300042},{\"departLevel\":2,\"departName\":\"中医内分泌科\",\"id\":7300114},{\"departLevel\":2,\"departName\":\"中医乳腺科\",\"id\":7300128},{\"departLevel\":2,\"departName\":\"中医治未病科\",\"id\":7300112},{\"departLevel\":2,\"departName\":\"中医耳鼻喉科\",\"id\":7300130},{\"departLevel\":2,\"departName\":\"中医康复科\",\"id\":7300103},{\"departLevel\":2,\"departName\":\"中医肾病科\",\"id\":7300113},{\"departLevel\":2,\"departName\":\"中医周围血管病科\",\"id\":7300125},{\"departLevel\":2,\"departName\":\"中医泌尿科\",\"id\":7300129},{\"departLevel\":2,\"departName\":\"中医风湿免疫科\",\"id\":7300134},{\"departLevel\":2,\"departName\":\"中医血液科\",\"id\":7300137},{\"departLevel\":2,\"departName\":\"中医老年病科\",\"id\":7300123}]},{\"departLevel\":1,\"departName\":\"皮肤性病科\",\"id\":4,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"皮肤科\",\"id\":7300035},{\"departLevel\":2,\"departName\":\"性病科\",\"id\":7300036},{\"departLevel\":2,\"departName\":\"小儿皮肤科\",\"id\":7300239}]},{\"departLevel\":1,\"departName\":\"儿科\",\"id\":5,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"小儿内科\",\"id\":7300016},{\"departLevel\":2,\"departName\":\"小儿呼吸科\",\"id\":7300121},{\"departLevel\":2,\"departName\":\"小儿消化科\",\"id\":7300203},{\"departLevel\":2,\"departName\":\"新生儿科\",\"id\":7300015},{\"departLevel\":2,\"departName\":\"小儿神经内科\",\"id\":7300204},{\"departLevel\":2,\"departName\":\"小儿血液科\",\"id\":7300018},{\"departLevel\":2,\"departName\":\"小儿心脏科\",\"id\":7300205},{\"departLevel\":2,\"departName\":\"小儿内分泌科\",\"id\":7300207},{\"departLevel\":2,\"departName\":\"小儿免疫科\",\"id\":7300208}]},{\"departLevel\":1,\"departName\":\"妇产科\",\"id\":6,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"妇科\",\"id\":7300084},{\"departLevel\":2,\"departName\":\"产科\",\"id\":7300085},{\"departLevel\":2,\"departName\":\"生殖健康与不孕症科\",\"id\":7300086},{\"departLevel\":2,\"departName\":\"计划生育科\",\"id\":7300202}]},{\"departLevel\":1,\"departName\":\"外科\",\"id\":3,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"泌尿外科\",\"id\":7300025},{\"departLevel\":2,\"departName\":\"普通外科\",\"id\":7300026},{\"departLevel\":2,\"departName\":\"肛肠科\",\"id\":7300032},{\"departLevel\":2,\"departName\":\"乳腺外科\",\"id\":7300030},{\"departLevel\":2,\"departName\":\"神经外科\",\"id\":7300027},{\"departLevel\":2,\"departName\":\"胸外科\",\"id\":7300029},{\"departLevel\":2,\"departName\":\"肝胆外科\",\"id\":7300024},{\"departLevel\":2,\"departName\":\"心血管外科\",\"id\":7300028},{\"departLevel\":2,\"departName\":\"整形外科\",\"id\":7300201},{\"departLevel\":2,\"departName\":\"烧伤科\",\"id\":7300034},{\"departLevel\":2,\"departName\":\"甲状腺外科\",\"id\":7300033},{\"departLevel\":2,\"departName\":\"胃肠外科\",\"id\":7300104},{\"departLevel\":2,\"departName\":\"血管外科\",\"id\":7300031}]},{\"departLevel\":1,\"departName\":\"男科\",\"id\":34,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"男科\",\"id\":7300070}]},{\"departLevel\":1,\"departName\":\"骨科\",\"id\":11,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"足踝外科\",\"id\":7300119},{\"departLevel\":2,\"departName\":\"创伤科\",\"id\":7300091},{\"departLevel\":2,\"departName\":\"关节科\",\"id\":7300089},{\"departLevel\":2,\"departName\":\"脊柱科\",\"id\":7300090},{\"departLevel\":2,\"departName\":\"手外科\",\"id\":7300122},{\"departLevel\":2,\"departName\":\"骨科\",\"id\":7300227}]},{\"departLevel\":1,\"departName\":\"精神心理科\",\"id\":69,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"临床心理科\",\"id\":7300088},{\"departLevel\":2,\"departName\":\"精神科\",\"id\":7300087},{\"departLevel\":2,\"departName\":\"青少年儿童心理科\",\"id\":7300222},{\"departLevel\":2,\"departName\":\"老年精神科\",\"id\":7300223},{\"departLevel\":2,\"departName\":\"成瘾医学科\",\"id\":7300221}]},{\"departLevel\":1,\"departName\":\"营养科\",\"id\":83,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"营养科\",\"id\":7300228}]},{\"departLevel\":1,\"departName\":\"全科\",\"id\":85,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"全科\",\"id\":7300230}]},{\"departLevel\":1,\"departName\":\"耳鼻咽喉头颈外科\",\"id\":7,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"耳鼻咽喉科\",\"id\":7300046},{\"departLevel\":2,\"departName\":\"头颈外科\",\"id\":7300047},{\"departLevel\":2,\"departName\":\"小儿耳鼻咽喉科\",\"id\":7300220}]},{\"departLevel\":1,\"departName\":\"眼科\",\"id\":2,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"眼科\",\"id\":7300216},{\"departLevel\":2,\"departName\":\"眼底科\",\"id\":7300048},{\"departLevel\":2,\"departName\":\"视光中心\",\"id\":7300052},{\"departLevel\":2,\"departName\":\"角膜科\",\"id\":7300217},{\"departLevel\":2,\"departName\":\"青光眼科\",\"id\":7300049},{\"departLevel\":2,\"departName\":\"白内障科\",\"id\":7300051},{\"departLevel\":2,\"departName\":\"小儿眼科\",\"id\":7300219},{\"departLevel\":2,\"departName\":\"眼整形科\",\"id\":7300053},{\"departLevel\":2,\"departName\":\"眼外伤科\",\"id\":7300050}]},{\"departLevel\":1,\"departName\":\"口腔科\",\"id\":68,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"口腔综合科\",\"id\":7300110},{\"departLevel\":2,\"departName\":\"牙周科\",\"id\":7300059},{\"departLevel\":2,\"departName\":\"颌面外科\",\"id\":7300054},{\"departLevel\":2,\"departName\":\"牙体牙髓科\",\"id\":7300058},{\"departLevel\":2,\"departName\":\"口腔修复科\",\"id\":7300055},{\"departLevel\":2,\"departName\":\"儿童口腔科\",\"id\":7300061},{\"departLevel\":2,\"departName\":\"种植科\",\"id\":7300057},{\"departLevel\":2,\"departName\":\"正畸科\",\"id\":7300056},{\"departLevel\":2,\"departName\":\"口腔黏膜科\",\"id\":7300060}]},{\"departLevel\":1,\"departName\":\"小儿外科\",\"id\":81,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"小儿外科\",\"id\":7300211},{\"departLevel\":2,\"departName\":\"小儿骨科\",\"id\":7300213},{\"departLevel\":2,\"departName\":\"小儿泌尿科\",\"id\":7300214},{\"departLevel\":2,\"departName\":\"小儿心胸外科\",\"id\":7300212},{\"departLevel\":2,\"departName\":\"小儿神经外科\",\"id\":7300215}]},{\"departLevel\":1,\"departName\":\"儿童保健科\",\"id\":80,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"小儿保健科\",\"id\":7300209},{\"departLevel\":2,\"departName\":\"小儿康复科\",\"id\":7300210}]},{\"departLevel\":1,\"departName\":\"肿瘤科\",\"id\":12,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"肿瘤内科\",\"id\":7300081},{\"departLevel\":2,\"departName\":\"肿瘤外科\",\"id\":7300082},{\"departLevel\":2,\"departName\":\"肿瘤妇科\",\"id\":7300144},{\"departLevel\":2,\"departName\":\"骨肿瘤科\",\"id\":7300145},{\"departLevel\":2,\"departName\":\"介入与放疗中心\",\"id\":7300083}]},{\"departLevel\":1,\"departName\":\"中西医结合科\",\"id\":82,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"中西医结合科\",\"id\":7300226}]},{\"departLevel\":1,\"departName\":\"预防保健科\",\"id\":86,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"预防保健科\",\"id\":7300231}]},{\"departLevel\":1,\"departName\":\"医学影像科\",\"id\":87,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"放射科\",\"id\":7300232},{\"departLevel\":2,\"departName\":\"超声科\",\"id\":7300233},{\"departLevel\":2,\"departName\":\"核医学科\",\"id\":7300234}]},{\"departLevel\":1,\"departName\":\"医疗美容科\",\"id\":7300097,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"医疗美容科\",\"id\":7300099}]},{\"departLevel\":1,\"departName\":\"康复医学科\",\"id\":84,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"康复医学科\",\"id\":7300229}]},{\"departLevel\":1,\"departName\":\"药学门诊\",\"id\":91,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"药学门诊\",\"id\":7300240}]},{\"departLevel\":1,\"departName\":\"疼痛科\",\"id\":89,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"疼痛科\",\"id\":7300236}]},{\"departLevel\":1,\"departName\":\"传染科\",\"id\":90,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"传染科\",\"id\":7300238},{\"departLevel\":2,\"departName\":\"肝病科\",\"id\":7300237}]},{\"departLevel\":1,\"departName\":\"病理科\",\"id\":88,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"病理科\",\"id\":7300235}]},{\"departLevel\":1,\"departName\":\"其他科\",\"id\":35,\"subDepartList\":[{\"departLevel\":2,\"departName\":\"结核病科\",\"id\":7300064},{\"departLevel\":2,\"departName\":\"急诊科\",\"id\":7300120},{\"departLevel\":2,\"departName\":\"运动医学科\",\"id\":7300068},{\"departLevel\":2,\"departName\":\"药剂科\",\"id\":7300117},{\"departLevel\":2,\"departName\":\"护理咨询\",\"id\":7300115},{\"departLevel\":2,\"departName\":\"健康管理科\",\"id\":7300116},{\"departLevel\":2,\"departName\":\"职业地方病科\",\"id\":7300069},{\"departLevel\":2,\"departName\":\"麻醉科\",\"id\":7300142},{\"departLevel\":2,\"departName\":\"高压氧科\",\"id\":7300065}]}]";
    private List<AllDepartmentDTO> departmentDTOList = JsonUtil.parseArray(alldepartStr, AllDepartmentDTO.class);

    // 医院id + 一级科室id(眼科)
    @Test
    public void testRun1() {
        Binding binding = new Binding();
        PowerMockito.when(hospitalInfoSearchExportClientRpc.queryHospitalDetailByHospitalId(any())).thenReturn(hospitalDto);
        PowerMockito.when(departmentService.getAllDepartment()).thenReturn(departmentDTOList);
        binding.setVariable("hospitalId", 15010079283L);
        binding.setVariable("departId", 2L);
        Object obj = script.run(binding);
//        System.out.println(JsonUtil.toJSONString(obj));
        Assert.assertEquals(excepted1, JsonUtil.toJSONString(obj));
        System.out.println("1、正常用例：医院id + 一级科室id(眼科)");
    }

    // 医院id + 二级科室id(新生儿科)
    @Test
    public void testRun2() {
        PowerMockito.when(hospitalInfoSearchExportClientRpc.queryHospitalDetailByHospitalId(any())).thenReturn(hospitalDto);
        PowerMockito.when(departmentService.getAllDepartment()).thenReturn(departmentDTOList);
        Binding binding = new Binding();
        binding.setVariable("hospitalId", 15010079283L);
        binding.setVariable("departId", 7300015L);
        Object obj = script.run(binding);
//        System.out.println(JsonUtil.toJSONString(obj));
        Assert.assertEquals(excepted2, JsonUtil.toJSONString(obj));
        System.out.println("2、正常用例：医院id + 二级科室id(新生儿科)");
    }

    // 医院id + 三级科室id(眼科学) 接口不返回三级科室，实际情况也不使用三级科室，无需测试

    // hosptialId不传  departId传
    @Test
    public void testException_1() {
        PowerMockito.when(hospitalInfoSearchExportClientRpc.queryHospitalDetailByHospitalId(any())).thenReturn(null);
        PowerMockito.when(departmentService.getAllDepartment()).thenReturn(departmentDTOList);
        Binding binding = new Binding();
        binding.setVariable("departId", 7300230L);
        System.out.println("3、异常用例：hosptialId不传  departId传");
        exception.expect(BusinessException.class);
        Object obj = script.run(binding);
    }

    // hosptialId 和 departId都不传
    @Test
    public void testException_2() {
        PowerMockito.when(hospitalInfoSearchExportClientRpc.queryHospitalDetailByHospitalId(any())).thenReturn(null);
        PowerMockito.when(departmentService.getAllDepartment()).thenReturn(departmentDTOList);
        Binding binding = new Binding();
        System.out.println("4、异常用例：hosptialId 和 departId都不传");
        exception.expect(BusinessException.class);
        Object obj = script.run(binding);
    }

    // hosptialId传 和 departId不传
    @Test
    public void testException_3() {
        PowerMockito.when(hospitalInfoSearchExportClientRpc.queryHospitalDetailByHospitalId(any())).thenReturn(hospitalDto);
        PowerMockito.when(departmentService.getAllDepartment()).thenReturn(departmentDTOList);
        Binding binding = new Binding();
        binding.setVariable("hospitalId", 15010079283L);
        System.out.println("5、异常用例：hosptialId传 和 departId不传");
        exception.expect(BusinessException.class);
        Object obj = script.run(binding);
    }

    // hosptialId 和 departId 都传错误值
    @Test
    public void testException_4() {
        PowerMockito.when(hospitalInfoSearchExportClientRpc.queryHospitalDetailByHospitalId(any())).thenReturn(null);
        PowerMockito.when(departmentService.getAllDepartment()).thenReturn(departmentDTOList);
        Binding binding = new Binding();
        binding.setVariable("hospitalId", 100000L);
        binding.setVariable("departId", 800000L);
        System.out.println("6、异常用例：hosptialId 和 departId 都传错误值");
        exception.expect(BusinessException.class);
        Object obj = script.run(binding);
    }

    // hosptialId 传错误值 departId传正确值
    @Test
    public void testException_5() {
        PowerMockito.when(hospitalInfoSearchExportClientRpc.queryHospitalDetailByHospitalId(any())).thenReturn(null);
        PowerMockito.when(departmentService.getAllDepartment()).thenReturn(departmentDTOList);
        Binding binding = new Binding();
        binding.setVariable("hospitalId", 100000L);
        binding.setVariable("departId", 2L);
        System.out.println("7、异常用例：hosptialId 传错误值 departId传正确值");
        exception.expect(BusinessException.class);
        Object obj = script.run(binding);
    }

    // hosptialId 传正确值 departId传错误值
    @Test
    public void testException_6() {
        PowerMockito.when(hospitalInfoSearchExportClientRpc.queryHospitalDetailByHospitalId(any())).thenReturn(hospitalDto);
        PowerMockito.when(departmentService.getAllDepartment()).thenReturn(departmentDTOList);
        Binding binding = new Binding();
        binding.setVariable("hospitalId", 15010079283L);
        binding.setVariable("departId", 800000L);
        System.out.println("8、异常用例：hosptialId 传正确值 departId传错误值");
        exception.expect(BusinessException.class);
        Object obj = script.run(binding);
    }
}