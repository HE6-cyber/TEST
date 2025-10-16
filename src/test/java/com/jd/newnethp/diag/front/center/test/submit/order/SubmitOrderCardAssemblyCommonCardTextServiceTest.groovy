package com.jd.newnethp.diag.front.center.test.submit.order

import com.google.common.collect.Maps
import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.common.exchange.rpc.HmpCommonServicePackageApiServiceRpc
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.script.submitordercard.SubmitOrderCardAssemblyCommonCardTextService
import com.jd.newnethp.diag.front.center.service.commoncomponent.dependency.BusinessModuleEnum
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc
import org.apache.commons.collections.MapUtils
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.InjectMocks
import org.mockito.internal.util.MockUtil
import org.mockito.junit.MockitoJUnitRunner
import org.powermock.core.classloader.annotations.PrepareForTest
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor

import javax.annotation.Resource

/**
 * @Author liliting1
 * @Date 2025/8/25
 * @Description:
 * @Version 1.0
 */
@RunWith(MockitoJUnitRunner.class)
@PrepareForTest({ MockUtil.class})
class SubmitOrderCardAssemblyCommonCardTextServiceTest  {

    private final Logger logger = LoggerFactory.getLogger(SubmitOrderCardAssemblyCommonCardTextServiceTest.class);

    @InjectMocks
    SubmitOrderCardAssemblyCommonCardTextService submitOrderCardAssemblyCommonCardTextService;

    @InjectMocks
    private HmpCommonServicePackageApiServiceRpc hmpCommonServicePackageApiServiceRpc;


    @InjectMocks
    private FinalPriceExportRpc finalPriceExportRpc;


    @InjectMocks
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @InjectMocks
    private DiagDetailInfoRpc diagDetailInfoRpc;


    @Test
    public  void test1(){
        Binding binding = new Binding();

        Map paramMap = new HashMap();
        paramMap.put("userPin", "plus-154");
        paramMap.put("tenantType", "JD8888");
        paramMap.put("patientId", 13476349244197l);
        paramMap.put("businessScene", 118);
        paramMap.put("channel", 2);
        paramMap.put("departmentCode", 7300035);
        paramMap.put("firstDepartmentCode", 4);
        paramMap.put("diseaseDesc", "秒问京医猜你想问1");
        SubmitOrderCardInitDataContext submitOrderCardInitDataContext = SubmitOrderCardInitDataContext.builder()
                .userPin("plus-154")
                .scene("118")
                .logId(MDC.get(SystemConstant.RX_LOGID))
                .nhpTraceLogId(MDC.get(SystemConstant.NHP_TRACE_LOGID))
                .paramMap(paramMap)
                .contextParam(Maps.newConcurrentMap())
                .businessModuleEnum(BusinessModuleEnum.SUBMIT_ORDER_CARD_INIT_DATA)
                .build();
        String json = "{\n" +
                "    \"autoSelectCoupon\": true,\n" +
                "    \"canNotUseCouponList\": [\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"676262967237\",\n" +
                "            \"couponLimitDesc\": \"媛后个护专营店\",\n" +
                "            \"couponName\": \"媛后个护专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"19\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4bcdbeb38db57439e6566e0b6a461683fdced8229585c509399b0bdc6e66f900730705b6c0f4d2f50235f3dc5d3fa886e37f4441dcb8a3e154e54b93d126c9e38c0d2eff641c9bee3117a3835b1d927515ee9bde85b2ed1ab2d0d92d203b4ca1fc62ac47c5e0684aefe95953f341b5d856026f058e4f4ac284a9dfaf02885f77c76c8640c6db037aa3f869a44bd11cd5bcfc678e3d84ae7f5bd5437cf097dd58d8ed176c3e420c61f55f99573ae94eed56448a037ca4af943b2e3af402089b906ea8b4032db93de8ef00867ce65a4541ad304bf1089f4e3b1c1b9daa5b334343d9298f8a91f6831e50a96a9e385f40796fdc2b482b15b054068cf84ba442d8652a3fb39f5b1c9c5f7d7bb0d667c7c86c3ca5fe161cb6c4d11e605d73ec4247d0ec11bb499e71dccdf213f06dfa37918d22cca4e462389eaa81b3684f823ca3895993830f0f72d1741fe42e020d0fa85d7813ab8ae966db987fcc35351923a7bcddbf7598d5aea21ac2ef06abd8527d4efa2302af6ee27aa05c38b6961ccce16450\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1254262450\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"26\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_676262967237\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-26\",\n" +
                "            \"couponId\": \"676261959605\",\n" +
                "            \"couponLimitDesc\": \"泰达食品饮料专营店\",\n" +
                "            \"couponName\": \"泰达食品饮料专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"20\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4bfeeb6b6043c09f7c19c7dc179dba0491f6e5f89c147b2eec226e6581546ddb00cfaf1742686ffe4f8a6d8827fb1e443ef48439afe25ef5e5199ecbacaf20da2668d4aef538613c71c002c34e07f0e419a22389c326e20cd95f44992233648cc6bcba89cc7f2ba4d252427e3ca38df23eadc7f9b93c24a014ec56a1fdecb60bd079de2ce656dfef9ce8a9b426f00b74350514ea387d24e6d79a31b0c09c139d5c0a144dae7119909e6b6d0c6545ee39399958fdd320e2ada49d05e6a5b037b1ece709f3837970f8a5283851c263f6e8c9c495c8c00fc30328d105cf8799518b20cbb82cc8a6c4269f9f9d629b5752dffa6203621a58bd6197c1498b739139abd11ded2dfd6ed224da26f4f83ec106deeb11b527cd6faaa64ee0d2f287fb8c111f9b4626db79c4064eef751ca3835ad2fdc5c31fe43ff532e6231bbe1207a5ce0d4043d8a1c18e6d3c07671ed8f4c0a14eae45fe08aba26a3c2715e2d8935decf744694c2d93e26527cda6533da80843fedc405603aa87224292d2f19ac206d9a2d6c41f78b564754c3001de1d8bd98c59\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1351070557\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"26\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_676261959605\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-06\",\n" +
                "            \"couponId\": \"670901332133\",\n" +
                "            \"couponLimitDesc\": \"美的智能家居旗舰店\",\n" +
                "            \"couponName\": \"美的智能家居旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"9.9\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b98c494d9f87cd25b58dfb075f2d3d3b530753a13c17f0d0125ef8ee8f5b2ad02361bb2884eeff7dfbe60e973c2e217d3521da5fcbd2136fa8ef23fc9b8ee30e52ef137db36906d285aeb2c02bee2b49b3b202066eb34d36025e94a4d6d1d750d1214664fe8bdc4743511eafdd378d981fd997bed9724d3df75dc3431db3e9f07c5f58ec5a13835d464ef931e159e00cdbc00bcdff14e1e0cccb329a4bd2a1689c2df0968f095164a42a0e73e1ebd12c563353b9d82bb332da3bc185f1aca16c528a10f3d56671ffb0cdc780d24b332edb57e31b5563d51a66e562cc9382c3a886155bdbbbb51a5b808e82e4ad85c12c69f07578eadf8b4fec892bb49783d2d58caa9d37d9c308ebca1f118fe5909bc5f58002406286a2776000e1905519c5e7e24e9159011fab65e12c298a3762607c59da10c16c35d9173004139b2d85d24cd531a8c815156a4aa171b40346dab6832822737081a14ebe9254de2f4ab673c8d210a8c7876bb0882a511049c7afdc80a29165c79d9a4fcd95e82b04c424b0cd7afd61e2dbe6b2787699539aa2a88f159\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1093203704\",\n" +
                "            \"jdCouponStyle\": 3,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"99\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_670901332133\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"670557364921\",\n" +
                "            \"couponLimitDesc\": \"世纪缘珠宝首饰官方旗舰店\",\n" +
                "            \"couponName\": \"世纪缘珠宝首饰官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"20\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b86e268bfd7312df345d0ab72c159a9613fc1c3afc5262c4bcd62ae28362100c4d7e43b52ef357dd1bb40e86dab439d1fe96e188c0a48ccacf10d707dda5a9485cd55847b6ec2cd12d259cc39e4f44eaf6b7e3e19824e7ddea7267d5d60d4105518481b2e0518270008f451dafb15e8c7dffe624711695daa6ab171b77085c3973f3574273ad81e92456191efa47a8bb6280217e748f7e743432b686b63a35db79e9da0b3d907ac903f99d1dce6e9f4fef75033410c5f7cc9aa56a73a88aec5d6253824c2fc91608a32577b9de302f4035ab177b99a0e36dd5e9d5bbd17c83b16cab5fb62f9b1d5530e260ed5134f8e7f1102dba74b76f72b900826b237e3b4eeee568c7655057400483bab5a30e0b5db8c9cf1ff84031fb2912e62dd4a95e5a3b0df36637fca05f323f92f44445c4e7b4a288eccbd95546e10601ee0d41f9a5a71a26deae48e30d8f57a64129bcb61f5bee834f15609ede26d2573173ff81d80fb41fe9268062ef5d595647ffa580590edd50837b7c167c8bd2e17aa087ec5afd277090f9a788a09387b3d8fa89aa8a5a191e2bdd5c36c8ec14f65b57b94d346\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1253605878\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_670557364921\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-02\",\n" +
                "            \"couponId\": \"670557342605\",\n" +
                "            \"couponLimitDesc\": \"凯丽希旗舰店\",\n" +
                "            \"couponName\": \"凯丽希旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"50\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b8971dc239deac2ddfccde7fd039c0853c29ffc82943647f1cbeb88d6736e11f708a42db4a2b53937794063baf1e12fb883aba2568616b78c417775ee342dc7a03dcb7fd6d82dde550e965fae63571dd5211b2096b540dbf841ee638bf134d508148fa4f62ce76b0fb8cb725f926d7f9118ad88dd6268010191572e94b470ff5a54f5487b9cb064100d91a5b0fcd169293e4bdbbe03bbe7de4563ee3ce9955ec6fdd556bb2d669ddd8dd6906c32539b34f2e65495f1dacf7aa3e7a8336d04dec85d1cdf5255209a47c015d1ffb077a869e68e35cfdf575e54eb50f76406fa7aee6ef69bf431e2e21c6ae98166b29d19df8a111a9ddfbea3b30429421207fede660ddef1b6596aa04d1d498ddf07dcb0b20bc1572d4dcfeffa15e4202ce5d7f2ec2a95d838da6890441986e3cc3449f12cbf20f0a42cf3b1ccc57712428f226c645b437f793ea42e7cf9b48307db8fd371be65d21ef8aedec6bf02a2c1c01acff41a4fa05f3118f672e555648db19816aa8112a4d76f76de6282861e61a66e1f41\",\n" +
                "            \"endTimeString\": \"2025-10-02\",\n" +
                "            \"jdCouponBatchId\": \"1266913602\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"1000\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_670557342605\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-30\",\n" +
                "            \"couponId\": \"670557202885\",\n" +
                "            \"couponLimitDesc\": \"喜钻官方旗舰店\",\n" +
                "            \"couponName\": \"喜钻官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"100\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4bd4632c43d41acf65189a5beabd7d42582ff396c22db7bbd1df04ba646a0f296774d8965d34eb5b8ebce9aec9379d8412c3da5757a2da4136f335eebfa12f19fa4d22b7bb3bbbf2b346727e9c101556d1ad0e3f071540bc07374c07baf644c4803e38ea7c64c235ec950b9810a7259d32a7f6f0476b8ec66177adc5cb1d6bed9a89987a2c014c4c9e0eecae533cfba268d2e790f82222bbaaac52aeb73dc1ce540340a7fbacb958a2365c58a2ef97a0631527a2a7cbbca3794c519e8a066370b37bec806325c47f09824b1f6b683d1e6b161df6df72c27da64a618ba98cbee9496b6c5b54bd1fd4e565237da56535dacd5f20eb4c8239ea2c5bedc3c4c5fdd7b89c48a8b9c770ca155a6d278e819d32a552a9eea92363808a575a96dab7d1f233bd867eb92069b744cddea7f4e082fa9c48e63435a21b19e5e8216cf025878da221c5e1cfe982d735982505e17231984bb16a26d1553326729443fb4ab54c4699d4c255dfbd9120bb45f018f7cf164a408176e1b59b52c35d5fc257a49073d727\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1323030611\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"990\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_670557202885\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-04\",\n" +
                "            \"couponId\": \"670557062809\",\n" +
                "            \"couponLimitDesc\": \"潮宏基官方旗舰店\",\n" +
                "            \"couponName\": \"潮宏基官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"30\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b478f6981f7891dd675ff70ca051f9d4b2d5092abf1204195ed3894b07e23b2a46222696bfd5ee99113289ccf74ec2154a4a146c2c146f1ea7a1b78b63202f14a77fbeb1a9dd42663c8d546d970664960f1e792cffc6a9c4f7fb84e282063e227d814acf9c6005f48f18db19ca125f7071354b38fce618ff577cde5e22d2afa5034cd034aafa3ebbb258f28a6ce8e080f5f11df5a3347e2b543201c55df8c019251a51370d828bd2f6d8d07ceb2fa8d30adf882c917f1b939d686c9053be9e5d39e60b3a273d08ff57ab452ab88a44df9ac3c669af9b38e7bfbcd0c0de5f8f01e8e2af8bea47e02bd371bc7ece7237ae9c273684672208c6a3ffb6f714cc4af123484ebc47d445eb670b9520bb78e534f73fac1b6ad1cf29017e9e19afcd8eeee0a6efcab440ed45116eb0be79e840551f41a11a0b2613a26e727007627f37383e6bc62278c3b004748566b91287196562fcd2ceee8fbf97401f8e889cfe82cb33e8b000af4e48325fb308fd8497e914f77bd4745dc167f8f7bd8c3d702c51d7e\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1097819128\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"500\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_670557062809\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-27\",\n" +
                "            \"couponId\": \"670145321369\",\n" +
                "            \"couponLimitDesc\": \"广州淑萍2店\",\n" +
                "            \"couponName\": \"广州淑萍2店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"3\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4bd773fa2fc89ee1d6aea0db869e9b7d498e91c5653820c289d3249f506defbbe413166fc91b01d141c6f7b353744474b6f7959d146d5788e5cefe256aa7ed0a7517190f021b0e25696689aa81bb358bfaa9d9ea81fe1e47324d6d14085b4b2d4faf2d529c2b23c305082a16ba2888fc4ecb6fa53903089f2d1941efb59b89ec50ff7bd67779acb6747d5f5d25fc563115c3eee769e20df4d4752dd540849c67db9ec4ff2783661b948f47e77e09d35e18b32a4a6a9a28d82f86cd911415f1b71e9de3f73f2dd913c1901d17173dc29fb5e2ce8e746a46eb0841e3e35e3e7d684e6af02ef604a806154e53fc48e7fe067b44d250cc37fd855d1381cc1af38bd853552c0547fa4b194e3b536ba1c20e92487db7a0cc6de7853a4796f5dd696912050b49f44e4918db7de0658d99e77a9656e1c6186122eefd6ae59a1814dfcf66ce538ab905e28d406171ad0f01a1c225c009ad33a55704f5f514361798da2fa741867d2cdf815239cf46b8407532eef7b1\",\n" +
                "            \"endTimeString\": \"2025-11-24\",\n" +
                "            \"jdCouponBatchId\": \"1354115501\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_670145321369\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-26\",\n" +
                "            \"couponId\": \"670139287569\",\n" +
                "            \"couponLimitDesc\": \"SUNPUNR旗舰店\",\n" +
                "            \"couponName\": \"SUNPUNR旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"50\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4bbb32e92d01ff7ae385e0614c943c07b1c5cae4cb97fa1e54af7b8453b29a453e8d6485280f71effe3bd882594b414da5964562d47543964a05c04d0e1ebb93c023266b3df7911c03297b304e5a5bfb59459809c13d0de7eb77fa9cd126de8419271e4c5f3ee2b7e6f2cb2d7f1a4e20837371c03ee9f65e2035dee94d79e033b115ee1cc0a895e666d629f444dbfc40ea40f5dad30428330fc945d86c7b39054eba484253f93dd6992eff9c058c5a15b7e19eac211e0d0854df64cb0d00a3afa79ecebd293e997c7692918d11d131bc1ac1e4413cc2fe1e5e8d9a1c02c83f19283e65a32648a05d3c3ae069711ef9ab51a92f633005455bc826c6db898f1837dbc582dc586c9d341ae771630be10fbf767de6b86e7283fe2db7b5b0fbe317ed1ff467311465eface87fce2945691b2e3cab90785f3123ef4b935be07a1cd98274f0b7630144afef26eb740cc6d53cb0c04e21f6b8e7ade5595a06c125c2ffcb72db543d7acc0b2cc65518e6a797151e09\",\n" +
                "            \"endTimeString\": \"2025-10-31\",\n" +
                "            \"jdCouponBatchId\": \"1246208610\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"99\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_670139287569\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-27\",\n" +
                "            \"couponId\": \"670041349153\",\n" +
                "            \"couponLimitDesc\": \"尧先个护专营店\",\n" +
                "            \"couponName\": \"尧先个护专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"20\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b8f0acb5dbd67abc002c6e698cbfe4168ca6e676c6249285c50dc71a10714838e63d594af5ec0ca7f15e398c5e8b0db708c0590549aee2ef2a250ccb1550520c4c3d522e51710731b85be4960ecc1a7f9c21674f13e0bd907cc908e336b2a155504566bb68df3530dffec4140ddd00c3f79ac50e7f9b726ba8ec4df92e23ffd36cc553cf73fec0e5aa82bb90aadc15e33513252e1cc11bf35d9fe29f0c8d4f2d68b7d3999c9c5af97caa3d09974a7cc4ba9c6311d5352144a964d15f251dd8a73582a62d1030d073465ea6b603f9216f8fb23c1e745817f185cd6646dedfe0966da9a84e4d3ff6857692154f405c932f41a3fd4c27d534baa633c5d26e42f4093d156b0efc94b72287d62895c8394a648478f0ed3e498d0594917ec9068254cad9c659147a363a1816f4128103fdaf550d3a06f11e26819a9c4103fd8cdd30b049b55e1aa2e1a7a20890dde0469e20ba0d6fef2a6faf68348ff06c53c0364551d3e586d2d2971fa4b93e52c63983ef714f491c15032ab6e8397c95416a4493511\",\n" +
                "            \"endTimeString\": \"2025-11-15\",\n" +
                "            \"jdCouponBatchId\": \"1352802969\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"25\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_670041349153\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-23\",\n" +
                "            \"couponId\": \"669949483397\",\n" +
                "            \"couponLimitDesc\": \"莱森家庭清洁专营店\",\n" +
                "            \"couponName\": \"莱森家庭清洁专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"20\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b42270aecc0771fa090f395e82e65899a8dd876c40c459593c82317d5724e424a94d4f83bc23094a7d074b09a51cff04f921ba499321b603d5632a0ec2c45d2614e611da49ca8850542802837cde2bd80311ccc41eb6c5d81a1093cd06c43cbe1d0a5f44efa70d657180ac5c3c017afd64f97843ff392f71ee1deb7384e93cb14ce69ef2acb95a8e8f6ae5fe2fa01733d1f652817b0d1cdb76d46b745f45c798e3d6f1e159ba7653c946542f420dc1bccb5116e398f9105009896a13f137fd2919503cf3ca33b332a001527f2e29e9d85e45b9bc74fd5acf4ff102f13a3f62495dc024139704c96a89b37a058045d90150f33394f7c4340d2aad4f4a0a4b52d6ceb0a90dcf5ff36d935edc55b3b12c977b8b9d3a291c26bb2601d56a47cbb40e2526d39e52c1def87621e3a09463ef64bdda9ae1c425d4e213cd8ce4de664ce0f6c05136aaa0f0a123542895e190b4233ceafe2507775e19e4500a10c16679ced02fb8711a90d75eb929e7221132572688a528df246c03e77e1f3306e1928b4578b36a8349a8360f12b8805dbc648567e\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1251035470\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"25\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_669949483397\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-27\",\n" +
                "            \"couponId\": \"669835790577\",\n" +
                "            \"couponLimitDesc\": \"亦创个护专营店\",\n" +
                "            \"couponName\": \"亦创个护专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"5\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b79c8a64a5bf49ebfb836342715188fb9dcba8155d78c3596a08f20d3ca66cdf7f347b1b9c6ff722e8785d8480a62d05606176785f161c25a39023159ff2071b3981627ea55c493ee27226200280c8745d1aed355ad8e895a47f86020b40520c1b241cec63771eb05a48efbf627b41e83e5145d56b99137cf5c2bd842393958f9382457e6c7bf16c7bec538e3ccfa9823d3aa6e08f35cc38e16af7b7a6d9c2f95254fa9ee7b75306a921dad276fa4733c1daa47464bbc8a83aa3effc946257c7b2a21a29324f1f098c048fbfe610268450f3a6ed64b49ef76fcd7808fe5ff0cc09c9e71338b3a05e9de48e8504c65f31fb3c53322595691d530db6d355f94c3fda11ae4b53776300fab969ba09ff5833c9a66734d01674d233c5bc6817de780f646ab769359de574a3e383e542b5aa0e154712646b944e773c1b1c2c4abf5815af42ead075c98d8d5fd5e06decb6765360063cc7dc0a39fd430b887e74c964b61a42d1622c833bebd39d6d605eacf9f96f659abbeac930bbe23e5a99c6e068de0\",\n" +
                "            \"endTimeString\": \"2025-11-24\",\n" +
                "            \"jdCouponBatchId\": \"1353323625\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"7\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_669835790577\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-27\",\n" +
                "            \"couponId\": \"668358539989\",\n" +
                "            \"couponLimitDesc\": \"珍丹妮专营店\",\n" +
                "            \"couponName\": \"珍丹妮专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"5\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4bb343b042a6e9f8ae2f916477ee8f65ca5acef72b1bd324a87ef463cb2582c747a85482f9db5fbb1ca1c7a5dbe9b4638017b7d75c8e0452acf125d65e9a8eae8033c2377c089260ff1b13465943abccf80d3540d0c50e70007a5591cbcafacb06253753a3ea2b8574b9742e13514b298b0342831ed6e4bb1a85a8cc9446fa7f44b11b0f3df394c4cc69aa7495a49084a0eed8141b8b02f0af43245419ed8ade48b7169f029bfdb151300932719c4d3eae02bbe3261adac2278e963d1671493908c66a88e6b47e262464b6325b927cda8721cb543ffde5568fb3ec844d925a4df74255b0d188940aa8d0df2cad7ac31e9f76a9c0c4ee349502eb3b06e868a19a11950bbc4300880e9fdfdc64da073f06b57ca7bbcfd4a35b5069d18e088eb879b76f5f84e3339d530f0ade288b324ef0956e613cd63cfd0761ccf1320566e17ae4a1794f04d7305aed92b3755c8e357f1170d50c190a52f5d65aea9b6f8e17bb5852a0fa30bd74c2a91878e4637bfd4945e54f4b43c2db2585f37b4995f05cbe5b\",\n" +
                "            \"endTimeString\": \"2025-11-24\",\n" +
                "            \"jdCouponBatchId\": \"1352899021\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"7\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_668358539989\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"668022927649\",\n" +
                "            \"couponLimitDesc\": \"诚禾食品专营店\",\n" +
                "            \"couponName\": \"诚禾食品专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"11\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4bec48d1e8474685753db08f5b5b4c41ef65ad2da20549302e714172ec634a0e7c564833c1bcebca8a3908964f9682e0b320e7edec3ed3b3bf50280923ca9597ceac3100aa8506d5eb274e43593c5e404e8f818bfb1575ce05663485fa5d22e463770bf3db75a4f3daf1706005e432c761f0cd64dde89b5dcb1ebfeae1106df906bbe90f3fcc9c4dc7c2db39b783d135856d15bbff881f990cf4f044cc7042ee12e87fd913498a15d6a32cfac285812c8892fa40134cfbea325e9e038204606d65bb8f2e02234420711cf8b738c7182ba06bdf5be8586ef9e9d3a39d0f4922a9e6fd23e32826f2845cc877c697c684f513883ac046f344e82730788f0374f75449a9992d899572aed800b9cb1d7fd624f625b32eedf353402285d34099393c061e4ac6589633b34da869fc18195035f6f8a2d9c623f1ce8da408f8082dbc19a3852db933d098073d8715c30f611d5233af113c8e07c377a9eb95b69dd48a1055d2f7a7ab93b7da4d669a12806bbde21d35cfe13362096cf98906f7f59f611dc6cf\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1253807458\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"20\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_668022927649\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-03\",\n" +
                "            \"couponId\": \"667354800517\",\n" +
                "            \"couponLimitDesc\": \"仅可购买澳大利亚自营数码/电脑商品\",\n" +
                "            \"couponName\": \"仅可购买澳大利亚自营数码/电脑商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"24.95\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4bd40ff6e1aa3d7ae923d3eba1c336b7cfb60ed5a6dfc21399c81f221171fb936ecf968e69cb5e237c761a131c734bcfac56f69a577d827c62ab35ed0d956fade90c6ef01864dcd0e23ae11f0cc48779aa3bba69154e174fae3cc1f61de2faf8cc575662cb318a43340914dacd6b66ddbc241538f26559f222ea7e70bc073353b6c48f09d9eba6efb6316f6e7c11052b590ebd54accd3f825ee6ff75eb252e88ac5c1df275191757c0c5902fabbe4e0fc6a8842e9dc69850cef108d6d56819b435881d1488f3090459e5dbeed30b175d0659f1474c9b52813e7303b8376e345b6817d06cec915d7465e5911f97a2a74074a021e7312ee5386bed9acccf39af5e4b8bcac6d24c0fb7d95767ecee0dd4a18a51dca7177d8d1e51a7b2f1529de40f625bee3a4b0285744cffe87cbcb0a74db30b27c84138443d01480dbde306646d80a23b31842dd2a3cdf042494b625d4b337f4c4d13ffe8d29e9386f13bb1a4c2e76182ff9ee630601ca111a0c6f6ef3c83b54252889e3350c020d513096d5cb9c47f75e2ead0b338c3edd65bab9ddf21021c786f458de3363ac8f76dbf8f6abfcd54e486378193c72eadef25758cc15daa73b1216bcd51027283e1b6dc6f84772f\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1364370321\",\n" +
                "            \"jdCouponStyle\": 3,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"499\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_667354800517\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-03\",\n" +
                "            \"couponId\": \"667354800513\",\n" +
                "            \"couponLimitDesc\": \"仅可购买澳大利亚自营数码/电脑商品\",\n" +
                "            \"couponName\": \"仅可购买澳大利亚自营数码/电脑商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"24.95\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4bd8e670fe496d45c9e0cf117f7f2c9d64fefe5ef9f1be61c81d620f59d0a88063657b577131ed6dbe1fe96f692fd7533035c868ccc21fff7b63a8d1ffba7f91350627601a5d82c963ff414a506e1f30ad169359a25087d1774961cc2169b45d1b4c0c76f1541214746aab662f5cdc5865bb749bfea55dcd78b2c80b4e5a4d01aadf35eb7fb2d024c321fadb3ebc2354ce975d3dc9fa8e9d4bf372d2f9cc4c80150bafae6e86ae19d25329b996bb7c4a2bbb3d60ee6e305a6251542a33ce23663d0a94cb7d888b61bdb04e1d90c6f16625d4516878d5c3f90e54a32b8427c0fbba98d415381b1781be5426dcb0923463141eec4e8575186875cc95cd489be9b3ab5137f09ca9a6730bb8eba6e099ea1b297869dc0e1f469b973e78c06c25b94d752ca990e9162be12d1c5d0244fad90228714ab341e5c6748d7cf3ba2e4a98a7a8f5dccda667491fd5ccbd50f0096147d35e9098c129eabad22262bebe9b49f54cac239bfe571743238d6150a862030f153536f0b99dd8a4f45190564d9e6f38f8a10bf04e6c6296c66c06932a61de7866728005f499e1f219c82eedc7f91e15539050dede41e1865bded4fffb3d46aac65bc7f51f9393151ac2fdba608a049094\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1364370321\",\n" +
                "            \"jdCouponStyle\": 3,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"499\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_667354800513\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-03\",\n" +
                "            \"couponId\": \"667354800509\",\n" +
                "            \"couponLimitDesc\": \"仅可购买澳大利亚自营数码/电脑商品\",\n" +
                "            \"couponName\": \"仅可购买澳大利亚自营数码/电脑商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"24.95\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4bd18347260c39e78b99127644824d1a1d104d6162be51ad122206508a2df209f0c93c5107767976ef1b65fe5a2536d9955b616f6232072130217dd59a2234d72533c62f7aa5f3cb5f930969046c2572c06faff5c1b266fc8fb41d50af2921912b4ee2291eee3df2751d0a8164de939e35f86410bc0302882b2d68700034ea864ee33aadc5e266e2cda8d09360f9ca3a75c88885b811b17f029ca9f28adc82000add26959bf810ea3aef6f2f64d9897ff26165e7a0a7fddc1a86ecfaa8778d05fb559cc7e3427aabdb83d8fbad6b37ea0e2f83ed1bdf1683145461c244cee79f90fc5904142597d38ba12226ec429e33543490fdee6db625b0329a70bb02475dfa406a13df56531071cc3c881c58ac271df209c0f04467848b33bdfff5c44dc23551de81533ff4be018269f33c440611949ce177b871d6fc18bd1acbb5dc6b49988b1f2b3d339863d91e8975249180b0fb02480e36a6e1ad713fc9267d2baecdf82bb41e6194525e3efb044cf95d81725c6a359f98e066e25c7442ec0ba9b918935d5b31e079c1d7c6f302c6862659d0f1bb83d1b24addd3f314d4bb0f2eb0149f1e9b63819fa3d65df971c3832e7d0a66f692e26233024b783276d9ae1d5532e1\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1364370321\",\n" +
                "            \"jdCouponStyle\": 3,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"499\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_667354800509\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-03\",\n" +
                "            \"couponId\": \"667354800505\",\n" +
                "            \"couponLimitDesc\": \"仅可购买澳大利亚自营数码/电脑商品\",\n" +
                "            \"couponName\": \"仅可购买澳大利亚自营数码/电脑商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"24.95\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b0d46b8d34cd1fe5f0f1c46446fa88b87ecb72eb2301bb93ecba28530abce6bd033945cecc450299aa4d0cec1c738ab4ad359107335f701df11871318e8611897f6ff05a023384970d3e81091941e6b1edec06e9d29953abc2c7384413bc99e879a85efbe3ed55a40ae5f5e037c8ee40985086e9889ee2c1366d50402759f1b8913be3ad46b036a6fae967cdc05b908e4968ff2c64221cefcde5a7b271940bbaabbc9142663f4be5a201dcc80c7723a11ef710232eb78165923b5b6779e5f6b1cd45d50636ecd2491065b42acfe75c8eb76ad2d5bad587a8f29f81adbc4b54fce1923aa11248894a84a3782256b089c6bececce6d00f93dd3bf9517366a333d8a0dda42d98a9d312d3de7cf006779b6783fd660e7ad84da7b4be89dc5f24e45e0b6517e420c063927a3573b96b63941115613934ab0715bf51a63d5e9937927b218b36850407f028fc83f395eac9fda07820640853a5877c6dd6988d9bc258f5052c665769fd130542f023a4dee2dce4928c093cd243840e31d58bb2a339d79633ac85c8472a3b11fc8529ad3f3f7a93f7dc008b6498d45df5f0691c5ac9b87a77d053e0aada331aa0e271b21e527f9cb0045afecf9bbe097fbb53e07165fbbc5\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1364370321\",\n" +
                "            \"jdCouponStyle\": 3,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"499\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_667354800505\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"665672790437\",\n" +
                "            \"couponLimitDesc\": \"中国特产·泉州馆·福建\",\n" +
                "            \"couponName\": \"中国特产·泉州馆·福建\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"6\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b419ed861449b7c8766e26b8404895135d3201e0fb1f4b8134e5cdf652959073756bd3f18d5223d4c82fb8552b5baba96696d0329b33f7666b9926b1d0a6671c095b24b07284c364def427032d684b1b481452128651ed19376f94308623bbdb179b58af2fcaabf67f67cee132ce8b7f9288d6db7bb34c9ea482b3d13ab8f8d6bfe9ff61486a58197672b2cbc6d3d44dc9d8a5a5d508fbffcd58202ccd2281afb9afc54c82dfa15718649b9feb4546c25d4bd5bfe9f9efd1b7ad3aab861aaa36dfc89411e2b19599549cd7d8e59bd00338f0f0b1001ddc16d677f6a6799d01f49458fbaffa91d93559e237f46e21e353bcc7ba35b54d5ff5b7d3008e60ca039c0ecece352385585fde46da7d3b59d786e7e9676dd8faa118fc482ac9c77eda994372e557bab9c3371e3ed08b3e3f4fb2bbdf2c9046321daa1c2b2ee689eff9499eb4c720bdf878e2724a2768ad56325d92a5f470f13edba05c0c145de772b26539ec55c042631682eed1d110d4416cf7ec096c40bb77001d58af23722b77b0ab1859c951d9fb1da1bb51841699dc92826\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1259392450\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"10\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_665672790437\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-24\",\n" +
                "            \"couponId\": \"657591259641\",\n" +
                "            \"couponLimitDesc\": \"仅可购买海尔洗衣机部分商品\",\n" +
                "            \"couponName\": \"仅可购买海尔洗衣机部分商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"300\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4be2ac5e646cf4dbe8f3d3f221c7af350620fd18ac0f2199688f245960b1925792253c7280cabe08c9544d64d2719b5fdbb38eb9edb23b020cdecff7946e5986113cc89b79fb772609fe0d250163474a1adc068a595258c46ec66312be3dd305e14f58cc8a38a914425db5ae11438aa97ea8a72ebab095700abcfcc393a2889886b0285bad657fe0d511d961a4c42f7af93c105606c6d99a14114d0f46285fd4878c2aeaeb40f64ee5c3bc7243298f9c59be30f2bbcdd0a28b92e0c9ba9abc3eadded36c8abcb622554fb917817ec938ec1af8c24f6d1b61ab9e8b0763d93717c9a54280f47a7524a1f6425674fe181b4614b6ff7d69799a2e7f46d9091555a49d7b38b2f37a8e61c34bd07b227543fe5e612e6038c5f2441a833ea9ebd3a7cce15c8728100d82765d596b9b119d4ba7062fdef9b3d26145a22f9de49eef2926cbc2cea05962a12b844d1f6be53ee70ed2bc9577225f3592620840e81a253a2c3f852bb2f79796bca4670d0a0fe5029b60874ee7fb1c3789f8ee145fefbac7a020d4a70a8bbee8067e0e38d7ee689d799eb4f5b1c98e1af8e9c8902f2f3b072ef5\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1331034545\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"2000\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_657591259641\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-07-26\",\n" +
                "            \"couponId\": \"657189514681\",\n" +
                "            \"couponLimitDesc\": \"尧先个护专营店\",\n" +
                "            \"couponName\": \"尧先个护专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"20\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b4849df33f058be1607871e365b7f147de41095190f39d6ccd07a98f2dd9c0fe258ccf6b98194e95ebf9b7f99c6fc489d8ef004e7ad521950e763779ec3ae3dd738662a2cccae54316ceaa6da2ce1f2fedda982da3f987a282e6179d533d1d566ce393b27afa1747104690e2580a7073648a8c6a82b0f5df71b783876a8a3d77961020fc2ba9924d03ac54a078cd59a47d05d47ac7dfafa6c74711f0426c3e851e072b4db10d05672d3db6d5c7af8a4b21732362e84fe15ffb105b19f3bea72e0e62279cb6d8e79f2027ae8b884eb885dacf66dcef85ac224adf769bbfb6696830829c0c9e836adee27a2abea323037ded117d9ba667c5750ed56ec3e9ae83b6c35f3165cc5a408e8d0b3aa1bfaf2c78ec946d51b674fb2a63d0dc276c3af6ff9fc4114a7318e2060df76e763b5b31c90f777eb430ded77aeee79f0a2d2a84992b87e71714f2d624e9e4ebec7696cffe66c820a0166062b04e20578fca1c2c24981b2e6ad564176994a7ef09a4e4f671afeffd0e080d16141f5bdf6de8e2a29b6\",\n" +
                "            \"endTimeString\": \"2025-10-18\",\n" +
                "            \"jdCouponBatchId\": \"1318318065\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"25\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_657189514681\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"656204262429\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b091b9121c01769cac2ce3c7afc38e49be9076f600c4622421ccbc0c5f86e091532146e6c4dc68f6e101ccbe62e9b54f5fd0c41507252f30603fb798d37d3c610b6a30471e4744712230af3c38dfb8f2bf47bd998c8f8e6a5d77963ee6f76d623b5f33912b49930cd15c59a191a4abf17160959dcba3e3947327afb005203e3d0c71afe3fc6068f261bbb1564b846aba03f1cb976e1f72b639d6800d73cb8bae2ad7e6337828a1bc3e5c11e7f5831bc884310a446b633db68778e1adf9b73809555d01215849f42ca813b185c1eb50b85b3bb537e223622bc1e23fac02cf9441c06b023845cfc7e36384b8b8eb76e9485ce2834344bdb14a7b18b492df92094da4ee97685bb4e2ec4e2925cec982cf23a1657e566ec77aaddf69f2983a626a86ce63d9476281355acf46685ff2fc49d7901a2bff3c84b6c3b73040dff0c4552ec01d4ef0292ce374d1bcf94b1c95105f47df33e758649dadad27c795e5676cab01ca3f3c33bfb4bc3a132fad3639d99c449cccadf7bf05ce96739036511d59086\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_656204262429\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"656204262425\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b0acf18516344739139cddadfabf7f7401f36e7dba30de94c05cda86823bb79555d5f6314252627063de24406bd5f798eda288c65c66743e84efffb8fec404c0b5c5b2681f49cb6477ca90906358014ba86e3276692e41e44ac6280674936e3a413f51b6ca576b3e0c20f4afc41107fb991cede71251c8f127541d42095454936932f4ec845be43a7c890e982025b80f2ee208577e07a8998fdb4abfcee96e2509ba8649711ee2537e378402253d5bd95904a95a9abeaf8c8ba5e77943c6318bc2fddbd57fa36a95963d175b56412ad9eb040a01148142d44fef6a86edcb0460cc8938d96cc3354b8f1984048818009c357125eb974e58519660f16fb9fff4c97888b392bf07afd71607b48653d6dd6f345d461eee9ca512c37fd23f1cd34f95367f037da5068c7fbddb5b42ab5bede3b9ce5e9df785f9f531d0d10f0ebd05e48cabcb115c430df281855cb1b228bc9871f54f1f6f203d7f863d3d6d2d1e3048475f2ce196f8eb7c69416a3fdde88e1f248eed9d11e6827a867d153df5e337650\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_656204262425\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"656204262421\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b79a6e77e1bf70af4a40c1652a90e2bfadbc0abd0e5e19a859e6dee8dc5ebd4fa4aac8da1a49cd8f645729f2227096f5b0695e71604093b978cb37705a532426dad3cc73b365ebd35531986165323eae88a50aeb9c933d66d347d945a49f18a02404ae102a94f396cb8b49a61b0ff4641140dca6dbf9560bf08105a4f7e56a03633b2148a2312a4654826fe915a2131a075dec96583abb9c370d103ab599ba63e2f6401ff63a9be9b824449a8ee97bd18d3aab5a04f9aa731fcb9d1ae568d00a84d67d7e6b7660e3f4b3c085e6439db52a960207d376174f1742613d9c777f53c732c5b276209e450724546f04a26d9262907260dd8b45dab18b13925f76cf850052b418dc40bb603745d0d4999c10622943b5dbebf4b0d08faf1d34c6b930808c1e9554c7efe868b391812048bf50ab0d647110ec939a97d077c2caa52e575174b642dadab6a284cdbf659496e864f505ec2d9be3b25b4f6c6a65fb321e4f7ae036a0f5f7bfe9b0b917c11fa10edc92edaf9b001421c9fd802681f43ce12331d\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_656204262421\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"656204262417\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b6d1b143e08058162a865ccf3ae1e56683c9c0897af34ee5689f71b95a5140230e12105e9552eb16b82e34b8b703f555ec462dc7ffd001c81fe98ef5e1ba087094fb6c887e7b5c9b42ae0959c708e743b824951710408fde0147439a37771051fe7fb79bb653dd1c6b8b031e09200535be02771437b7c081ed077153639304a3fda5be67ffe3bc2c3c069ecd34e3b88d9df5d2521fedc65865a385ac35921f02d53b65031a3a85980ee1ea8c2369d61beb22d3c8c70d7675e92a97a6448a689767e7aa402fd6e0cd20ea396495bcd6550aff57fd02f27e1a8d2a5cefb1b7f4c8433405a539ff7c82aafd50e07c5111a087df84f0e25c280a3baef8d329f7b25327f3a21e19f343e92032f920cee6560715ad13664d0f0842cbe463e37ee5ea6bbe4998d1374a928c4556391e19160876c1becd3535c10ef07b85f899d6b85fcfd4014229b735b8f95e14cb0b919501d97856c570f51b0e2e5b9f8c64f1c65ebd47fa7a753e4dfd654c44eafffee4b4e4dfb8ee7a4e21e834287b8038ac08d60a0\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_656204262417\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"656204262413\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b5f66038cd7df5aea423bf083efcab660771525dbbf5936a8481ac44c1735d5c586e507d4a6ba5340eec9d68d87b593bde37b3d3f4b161a626569029646d96664f8131d5d0484c9c946f375f102e040ce3288ea8787b41e32df31b424ea9d60cacf322dd721e876f15b2a3c2cc348da409760840903e554b4cce55779b1dfda76a6c99accb2a158124c500f9167d5e75459ed28d4f1907ba9f7d4033dab21aa14e38c33096841b8189b4ea72e3b6cb1031c0a7d6d705fcefa2c18d93d77cb65f8495327fff4783971d3c5e227202716830743c4618b8e41b73519f5edf28a539ad798268e51299d2ed479e826a49f4e235dbb60eaaa3f56ddf0c875dab2fe50600444a1daf3abd17ec6dc49cd217207be73b07be8710d26d6406dab9fdaef488d1c36f370bbe0235fd88e84dab15db86b411befe47bca1475d65e7d861d39131e147ed90d90042b08a2058debe2337ac98c4e604c53b87dc47be615a8d43aa83385d4ef6681e9cab3f767ecfc695374a1627bb9c46b9ff76eecba7bd6b28c4d7b\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_656204262413\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-07-26\",\n" +
                "            \"couponId\": \"642487237709\",\n" +
                "            \"couponLimitDesc\": \"仙莎专营店\",\n" +
                "            \"couponName\": \"仙莎专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"21\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4bcc59dbfa5c1a2a37491f6332b6633285b6fac5836c035a18792728f1dc759d9ab32392ba453700ff750bbec495387e923ed4b50e72b3873dd0130e5953048507f9867b1cf45470ecce6c865c9f44349c4ad5cf9f8d0490a8ca24d83322df1e163f686af6852c59b46fe1f513b0f2a2d63dd86cbc7b4bcb0795c85fa3d82a3220bcc04b69e7e8a30490b4075bdfd0d965725b7927bf28b7b18d85de9357b3c8bc17c77967d1230d8227e1e81d86eb79acafe22ab3b786487a90a93281cab3826e8930707b989dfd8c18eb9b8ea787eca327de1bdd45aa757026ef37dc9041d01ccda5b21672fe2a2a4d42faca3478939555f90a4d8a9d658cf382d712d613e35f13cc78ba6afa0636e73f1b325e6be5da2db66c59f37218ba7d8f96b94a73799417a74c8197f1a423393545f155aebf17138359eb8241090bfb0f1568865cc55ad621ebabd411c802f3516fb9bb7bc889771984ed744152b43e46cb4b9298de3a4b5cc54afbd5d2d536af0c8bbb37e3d0\",\n" +
                "            \"endTimeString\": \"2025-10-23\",\n" +
                "            \"jdCouponBatchId\": \"1017989704\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"27\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_642487237709\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-06-30\",\n" +
                "            \"couponId\": \"636077359753\",\n" +
                "            \"couponLimitDesc\": \"珍丹妮专营店\",\n" +
                "            \"couponName\": \"珍丹妮专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"21\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4bb2bbbf49b6d8fef7874e97ddc78112f5b7743d8bc2b58491a7c3add934c2dee299af00b0b8e7a7ef8bf387fe4ab1d1014bee478b2d3abe8a0cf7c1d25e764d41ca095cee23ff358205890c4644a7db36205314794446cff9848fd78a71a231897510cdc6993cffa17c837770195885547533c511e0f492c1aedb1b7893d1a425e905ba515672451f31b65aa557945d81e2c30a388c56b8c04e8b9fa603c937ae9a764514da23018d3050211bf5ca3a0a9099ea0a4ca97b46b7b4bfb0af4e38694ae1d10711d8b909294eb082a965cc13c74cb19cdeadfbf85e2c4abec5226c5dcc77f74816aec9f57d1d8d656f261f9bd25ad0bb50aed4a29167c64cc43974e72bbe4376bd81d9db352df0bd4fd5407080f3e133e5b1ffe01ced68b1f3f6e279d55a5b06bc9773f4e7e8f077afa14f7f1438237d8b07a895797ca6cda636228e5673cd4783f605465d5de47745be3d771650b96a21b0c806f0fab183af6232c39c9133cb3d5d5add4deff9012ac401b63ee61c43532ef1a4ee26ca31876f70d6\",\n" +
                "            \"endTimeString\": \"2025-09-27\",\n" +
                "            \"jdCouponBatchId\": \"1203839890\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"27\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_636077359753\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-12-01\",\n" +
                "            \"couponId\": \"601696636305\",\n" +
                "            \"couponLimitDesc\": \"仅可购买京品加油部分油站商品\",\n" +
                "            \"couponName\": \"仅可购买京品加油部分油站商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"10\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b219c95d38d8e56cf11449ff72dd15e23d5069f5c0f621a377d0aa81e0b8de2a067a1f3b35eb9157456d61ece6e87acc9ef51e0952f9752ab5d646fee9791a660ed54fade9485f1aa11a5199f1e16b7f02b76378a85153e8ea54c758d7c8ca3c2c51858b6a1f29f1564f90861f308317ffab4e4f9fc89af4b3497e9714652856328677c0a17ce766524627f4748d551c77f96b4853e27045f716943abcf910b81b73bdb8f40c6f8591a2c1a0cf63152dca332a978c8245e4aa64f5a6384458a81f42d2be7209c971e015f1e70dec9883f69544bb71e9b14e464a2a3c5aa42a9465069864431e1b12f525e98c67ab2c0c70a23a46ae8086e4929074c65266ed3811c5cfdffe784dce20fa619098f1e12478c6b55daf81924cbf6c507b6ad46fdb851ade3cb30fa86d17a7976c71534800651d6d063782626b05fb82332e438bf935ceb6328f0e519aa952492f6b2116a7a0602e9373ac7675915db15974059deb797e78462503f3ca61a2b30b0f746768564bfa3b382cc7c35b85e3de3cc7c788c9a9b36ba3ae9c5e875c4173e1b2197f3b2e9aa7ce9caa872dd338d164342377b12741c577422b8bf11567537eb4670a9\",\n" +
                "            \"endTimeString\": \"2025-12-31\",\n" +
                "            \"jdCouponBatchId\": \"1183145358\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"100\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_601696636305\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2026-02-01\",\n" +
                "            \"couponId\": \"601696626341\",\n" +
                "            \"couponLimitDesc\": \"仅可购买京品加油部分油站商品\",\n" +
                "            \"couponName\": \"仅可购买京品加油部分油站商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"10\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b8036819dd6cc4d241590f9ff251c334d32071c024ee37f5fd1c25c0bff79b2ded88bf14dc3acbebfc878b9f24d607ede62c7896ebc0b8f218eb98f608de3c3d42700aa166235e343a4f4b74af1c0f4854ae4ee6f5e96242588291fec064880ae093014bd5b0cdfb743582be0803c05218dba3876e57f8d6f8fc1af6fea82a4c6f1ba0bec34bde1b3557a46d5cc58db4e23c0a83c898af93be18e7fbdbbac2d36cd7a885fd991318d111c3108b3729a312f537111c71e2103f2948535a1b880ad63ec154c97485822b7e9800f139f8482b6c9c183129afebd3696acc3ac8fbec8cf92f885bf8cdf7c4861608e31c89a6b93d96cc8713d3cec1233e6a898000146f5198d7d7dac31b47a1683cce0710073e215d45474539b26a28a92d4803e0bdf390ef12563af40ab75014ee51184cead29e47afce0f1fc299600bbc1664e9fdca4afbd55c7023f1ce15a9f28e56e4710221da5666447ba8be6b2588ad04ed4305eda9b0cb691a939dd611b8d2fd988e6bbdb4975e0194720d6bca569fe906f9ef2af32d7951ed2f685c5a08c57ba3b92170e0a002df1213506b235949b84acdde4dd33df424fa1dac810ac5d4df8eafd\",\n" +
                "            \"endTimeString\": \"2026-02-28\",\n" +
                "            \"jdCouponBatchId\": \"1180205115\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"100\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_601696626341\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-11-01\",\n" +
                "            \"couponId\": \"601696556281\",\n" +
                "            \"couponLimitDesc\": \"仅可购买京品加油部分油站商品\",\n" +
                "            \"couponName\": \"仅可购买京品加油部分油站商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"10\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4bd27e312ef0d60ccefe5e59c724c9ef32f83cd39899bd290c983d39a906bee6f65b4590c43d385bc1428257788aa8a4037c1c62b82859493f3772f774c500b8c5a09958e7a3a5df08cb9725a37edf08e3807bfbf07c0e99213f6620ee740db54a95170e1f1c4293dd19d2222ce22500b8a4712378ee257cf40f5a944629b8211ba3289a0058bb44a85df2b7ed9c7baac084024ae38a4a41c130ab064f50a4e884fabeca8d04d913ef1c3522e3801f7de00dd4a661d8cfbe1c1ee44544a92cc1f1b6baae40a97f84b6ddfeb51e1839715c85f3da90c5ad80860297f5a388e4931a2bf75f1e9f9e3b37564bff3e53d7e1f35511d05b87d84c37cf2e9864c81be33c0bf55f5410ee530f6c21b61ba896fc7140991b65dcfb08197d78fb641f5c0db0af1ee718fdd448b1d3855e2b4070a650648c25c29c2b96794236a1fd534796e26b39392002814719b3337c74179089b1ae16c151a86612a129290fdb5c211c6c51ce684d10263a451194d0103361b6b588a1924d94c0b506dabb472f2490b624ed75cb7916d599c6a92b1eda95b65d28067fbcc561271b765e82948569946ee82b722b8be4a53d669e139852a0c7f4dc\",\n" +
                "            \"endTimeString\": \"2025-11-30\",\n" +
                "            \"jdCouponBatchId\": \"1180108699\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"100\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_601696556281\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-10-01\",\n" +
                "            \"couponId\": \"601696545505\",\n" +
                "            \"couponLimitDesc\": \"仅可购买京品加油部分油站商品\",\n" +
                "            \"couponName\": \"仅可购买京品加油部分油站商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"10\",\n" +
                "            \"encrypt\": \"4a32de5bd01c6d981d6cfaaa75931c4b3ec8249ace867497d7ba43f13a0ed860be48cd890321b544e9e98a5186d221534dfcae91aa65035b4cfc91b8e88233c2e1ca44c7880ece224d2993e6b1ea552a386691c8e3f63cdcdedf374c570a7a9c71673605ac656ef616e78513455fc22506b0723da0c1c640fb5d1333f6c11d4edce9a4085d89f13e404be5ca1139db196bdebf1ff0090dc49bf917c799c966303cbedb4d38692a9ba030f5fa4f3403611ad458c9674dd3192e31d62a6a2b1a807123ffbf5ed21f34480cebad6fb7363f6a2506c2e7760f940b8ec5f50c984e1f5e772de11b07ebfde9d799871adad41e1b585675b4e6db30a53fade2d7201dd11d8282a5cd4e2ab4e2acffd979b6eedef8ca32a61d02b05da05cc1be46e55bff6b14c1ae917ca390bbe241d230bba12e346d16e1060e68154dce9be8c375593fa6d5ce1eaab7e0c56361e1aa1716287d1dd3e247c5d39d8e0cff771e347c1ed6ee005d904161db8649ff226cbbd554cb75b60acdc7fa1fe624687b7fba6329af78099f67eb7fd906e74f5699359b4862450c08f9e2fa15ccb4aaf85ce0651ee9c628ec26b1320f41ffe6bd5057103f15cf18bf296bbcb0b95b0f253fa8a789a6\",\n" +
                "            \"endTimeString\": \"2025-10-31\",\n" +
                "            \"jdCouponBatchId\": \"1180205043\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"100\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_601696545505\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-23\",\n" +
                "            \"couponId\": \"546309442454\",\n" +
                "            \"couponLimitDesc\": \"莱森家庭清洁专营店\",\n" +
                "            \"couponName\": \"莱森家庭清洁专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"20\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c40416eac6b9ffe66a20a0af69d408b84af07a118fac05daec99a6c1c9635a838ad54273ec7c12575a331ad5ec76cbcb3fe3952d42f914c40c11ee10c7b1c133a6acfcf26eedb37ebda704bc2043e6c5a3f91c1f4ecd08d010cc176595ad0011502b994de43f741c8236ccb87473fba7e4f738ea367f0c7d107519d41d4725e4eca84c62239fbc3142de95fa4b0d711109baa0dcb19d3ca441072de266ca92bc8b35c613752d7bc345dc3ef99d536121ce83547daf9c8e763937f11884409b7ca77a653d9af2bcad21e132c54a474f15cf8aead945727c9fbaf9a290395d053ee4fba56f5737c1c99c9e6e943b7b11c1665c0289914273bc0dbb92626d815e30a0370256fdd04fa407e7dc5209348d60b765fbce2bf13bcc57525df3575b10662291dd390858ed537b4fe1144362e5d2d8618dfe712fa1ca98641674f0a112c2f83ea1cd50b26ce10f05e41683c1d994f8b370dded85367ec764c5859e64772a95fba8ea52c3da238efd465544f2750d43e985ff799ecef8821f9e2fe449940bb82ea80db709ed7ad071ec47e94730427\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1251035470\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"25\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_546309442454\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-15\",\n" +
                "            \"couponId\": \"546309430514\",\n" +
                "            \"couponLimitDesc\": \"仅可购买部分品类商品\",\n" +
                "            \"couponName\": \"仅可购买部分品类商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"2\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c54ec9dfe650cc9b6a01b832072b3ad24e191f59a2a954fcd523c4ae5fdc8297a0217c359f948b9d03b3263d9189edf1dcb51e19730698959786d48082a6da0d33326dfc9eee2835baac035d6275de01de46961f9b168498a09b68080c0870aee91c3ca55a88eb0e61d6801fa5d4378955a05849ceec59f766eeace7420f81cba3bf18ae6c86e219bb90fbc01c9a7333cd82a34575e9159e88d5cd226a5056231c45ca6edea4f2319dbbbb53d0dc420b03b9ce69d5132aaba005beac9c17ee941a07ee332e08a4a79898a5f339db2a10f827380e70bff71aaa6c2ffb1fc8d91bb8603a46e4a84bedd14614d146aec50f82cd59de3e36d5dbc407477a5665c8e35bc04b0696f278f28431819b81e6b707524c8b863ad94f081a50ee29a86f00c862236e6e1c0226f40b318167e43b8f29e582e7dd50834387d970a33f4eba1919e4e9419d1ac815ab90aaad1a28fecf057688010e50a4cfeb1fec424a98ddb01bf2d73c8b55be1eebdc17a68f2f3cece0354f18b535020fd9993b017b5b6479e26d5752725b1106897a96153a836ed6fe1\",\n" +
                "            \"endTimeString\": \"2025-09-16\",\n" +
                "            \"jdCouponBatchId\": \"1369853089\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"15\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_546309430514\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"546308851634\",\n" +
                "            \"couponLimitDesc\": \"诚禾食品专营店\",\n" +
                "            \"couponName\": \"诚禾食品专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"11\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06cdd743b54e8a444f2026b6c8ddbd5c7512d5a4c99baaec9711e5aebec750a95addf7b6b32c3f6f9a55070dd0fff8fba22ce2532fdf3b050ebc224239ff549fbad4fb1da12d21686c9081eb2aaa4d5b2ba17cc62e9c691236c7832680ce763ca25a533c05d6560a2365a8d04e255b361a81cb4830de2f7bd83e894d5cd1a2493802934137e5f92f9f0b7dc0b75840bc16abbf54ed07f264d11e44c721c703237ba3054c818b3c34e7f89bd95449c03e9cddebc11fd5e473612bf2b547f950a3f37a1b80f397471206b925d4e0baeeb93067b4666489f46baa9604db79c077f1be41ee26c72aee311bb42b8409423adbec731f84c27170534b7fd508d29560e311a97447ffb902b7864c015615021365621fee22e862cf53d54e901412b1332326621c5baff6c200937ef2456f2aeebbd0d2dd5cfaf630a995c894ba1f8942f3bcd34d8103db17d6cde76278383107675a7625d1573a25a73daefea0b4cf076a4c3f985e75ecc2cc7f4ec3e37f2a8e3e02cc0feac2483a0b87bd606aa0b54ea2595\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1253807458\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"20\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_546308851634\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-02\",\n" +
                "            \"couponId\": \"543123224138\",\n" +
                "            \"couponLimitDesc\": \"轻上官方旗舰店\",\n" +
                "            \"couponName\": \"轻上官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"2\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06cfa8e7b6b403ac0c553a3ca59417058229ab2dd0c79632ec9f22798177135dca09cf644587a7bdbbd0d22ab30b01ebcb08b596c72368082c36f47816c2a393839c125ad5b7d06f27e7f0d7fe8d7bc657b0e3f34a9169960bf13fc9a025890e20d3e36005e2581654c898f7fb5c8251c01e8e023f8e3a30ae6b923c4e2b376e7846dfa6172d6725ccdf85c06fec3d794bd78a7602cb1ed810a869da9d5d7dd708de84dc723670eff06508f196c1385460a567b11495cba6de1ba4854f4ce377e0cf4952587ecbbb1dfb865579f3d24d08eefd820d62d4e6c12c46faa4d30f70ff79418bfb5ad57043d2301003fe6cbde4f50722790ecddb176ceeede3ed884d08f89105232b28a3c9117b8cb8affcfbaa75913330634e4132a35704a087ff3ebcc498f5a6bd6a1eed89e904e93bc0e93b521565816bbc3f9c80b01f15ef3e4e94647c89d811fd42e1122518c5d4a04cf314aa8534347978e785c82357a758d4aef2fc8de8bb76cf8caf898b9fefe3d21e08bc97e6f15774b3d6f030e82906b4a94\",\n" +
                "            \"endTimeString\": \"2025-10-02\",\n" +
                "            \"jdCouponBatchId\": \"1094406760\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"19\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_543123224138\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"542909209058\",\n" +
                "            \"couponLimitDesc\": \"中国特产·泉州馆·福建\",\n" +
                "            \"couponName\": \"中国特产·泉州馆·福建\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"6\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06ccf20c4f1b30b1d7747671462800cec28aea8191e43b8dd5d077945094ec82af19409a2c64502a3d41df4dd925f327b0e219e81a0ce15144e87c60eec3f7eebbeb372969c44bc38c98a065cffa557089b33794f8bd073e8df48eca797c291285d987d5ca8305e269456d4f44f2da1de8d83d2133160b9c52a4b6b28d8e866c045da2fc95595577cd52f1b99bb366eca929a7d0e70a9a88a10b7da94860bfd52c757a8702f89feb7d05e6d080a6f6c6b195f59ca787996a5e5d2b73800de9baddc199e824818371abae393c623b96c8a108d6ba178c9568363322144d530f80947c27727bf7b4659960ae418ee2106148ed4f4077cbc7b714611ff03ae96df292adffa354d3ea64ef2d0150d9d74fbc8ea7e9a4c14012779f79df5aee0907a93d81fa7e3a4a410b225083af934bdfd45a082bfb41c3c742c8a2d8431abc64703679ce508e4f3d6ec47a230a42c61d70b28b45dad4cc100091e55cf984bb86347ffabfa7221da562096d69ebfbc3eb9810b613cd08da721132b6db0c523b21071ff4e3927e110168e18034cdde05fa7a705\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1259392450\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"10\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_542909209058\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-07-26\",\n" +
                "            \"couponId\": \"541812222638\",\n" +
                "            \"couponLimitDesc\": \"珍丹妮专营店\",\n" +
                "            \"couponName\": \"珍丹妮专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"5\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c2c48a9a7ed9861e4a7bb0f63431eba15cd2bdf187fddcd50cea84cf538d7e2f053b88dfb7528568c5e3842ed8a830cf9521768caf6cc0363f8b917f3077f8d7f7c686a75c8684aa01cb7fe01077e27da1379aec3003ac441208dafa5fed30de746665b5d16b05837ffaf4fd2c4b26065fc2baaf0ec8cc8bfb061902afb1f8d8494e73f4a4a22b4ea5d1ad7b53170d868a879153150d08f311b0752190f3e2a78f34ddec18f53391c3e9f4d15c5a9d8a0eb9438ccaadaf0a47f8fcb3c0238abee24cbf80d9645fa51da34ccaa263203a9d656da9a9f8cf7ac7de048becdc834cd2eefabd055579819447162d83934c991b4531fef30f7265ff21c6ca5b9379d88ad15c848b29e3c2d794c21443cb893410b421fb2f418b756a1ee80d0d1de84a93a0d02e19821eb8081d426cb55e37a0e0ddd8f32c4460a85bb3d4316f11b0691c44c89b880abe658ecd081c9e9799ed0b50739f84c37b9ba1509d51e77ab1bc352109b8a13877c7b7996db2ca4131b9015487f97eb3b2ff1b1c63211a5958a2d\",\n" +
                "            \"endTimeString\": \"2025-10-23\",\n" +
                "            \"jdCouponBatchId\": \"1317254453\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"7\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_541812222638\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"541443279022\",\n" +
                "            \"couponLimitDesc\": \"中国特产·泉州馆·福建\",\n" +
                "            \"couponName\": \"中国特产·泉州馆·福建\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"6\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c9f930606b0836e354d927138efc59d84345b19d0bcbfdab8b01400b10cfe263f9aef14d57e79734c8e5e33e53280bd710a4612a671fe4bfe6243f540fa504ab7a5e397d7f5b27fcccca481fb83b0fce4063ceaf1a60d63b4b560a99c128c7dd47db08f081d15c18c09ab13c9f0acdb2a1a955482194acb48197fb66781a0012fb3ad3ac8eea3462a7a396c5f94e2c50e61b934020e485bd34efaf2d99a52e57f2e38b31d258aa409692ee688832042a7c712f69eaddba5ebb21a24491bdb6c285470dec5bebf3d9060c46a1cc48eba0683f7164bc6a810e191e7047af7d7ba33dbc3a027fc52094a176d0a7c09d7accd929b198b19ff48c7132a6411f94173d8838d417219aebfd9ee45d4b989b0d7404b8571fb9f361551b1ae76f38cf4e07954f9a049893adcdcd9b5b2c1ff85cb9d8807cc02fa9882e9ebb078030fc83e6e09c4c1363cc7ca1f420a1272f4bc5427795b3757e77769bfe88f550752dce4b75d3643b2cd0938f2738c0ed83ee7849132d3e24582662eaeae4fa1cefb0048b251335d3472ddc216f71ca2aed84809da\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1259392450\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"10\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_541443279022\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-07-26\",\n" +
                "            \"couponId\": \"540686892882\",\n" +
                "            \"couponLimitDesc\": \"珍丹妮专营店\",\n" +
                "            \"couponName\": \"珍丹妮专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"5\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c2dbb4b2e2886a908d04126d43f55ad8919c9ef4730df6892e769dcf2d81d9bebc0a75d805b2a18fec4999ff7e472deda66f3dd8a4908559e76acf1b88599d3f0ea2beb1a453e262c93f0747d821488ced5cf77c31b506e0d9ae0bb20d1ee319c63afdd51f6272a923981f15ca3baec81301a71ebc91b102a0726d63fd4af37439c787d54f0a23425f26ed0efbed93b638246b7620532f9f572d1bf1982cc494a57a67b8382a3cc6544c7d8422a695944a87c5c8b3d10e076680e005e311567dc825007368d7b8c464af1eec1e0e54f1bae289714c41a47aa4c85fa48acaf9ea584e83ba15675af8ea6936b826a257a9fc24b3868c0e30af7419b75daae08bb735d54aa3d2a3664cab1d0e868dc8e10456eb9bcb4f916c9c64d188ebf74f2c430449363488b38ead544f0d9594a777f51cdb73181db8f9a43938772e7a9de591648d755ef9276f2122d55c91daf91cb94eff6abdce923086ab92d4246ded4f492da73ced36c360128de7f2694dbc79374038adee34ffb3562d15f4c7a8d2abd89\",\n" +
                "            \"endTimeString\": \"2025-10-23\",\n" +
                "            \"jdCouponBatchId\": \"1317254453\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"7\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_540686892882\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-27\",\n" +
                "            \"couponId\": \"540605431018\",\n" +
                "            \"couponLimitDesc\": \"尧先个护专营店\",\n" +
                "            \"couponName\": \"尧先个护专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"20\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c090ceae2b9089a365285c73f1142fd6e0ab86023362939376dc1f1cb1e3ae7adf4a71c6c9053668c5be0bf977b2f86bbb746881e995b721cefd93d7b9846b721fe394a56683e041c62ed47b44b460e3faebf9e70d1ad3406fb1e622b0e258eaca110fb8d463bf0f5f5c91fab7f4dba3d67cc418dfa29bb1186524f71b3bdb3bcbada1d38f73d851f2a49ed7827cfb3717825792f7abf9a99f9bf632ecfb8af261c830ef44eef79882ab27db1bf27d066e5557ac04dec5b498a2006c7f6c0c0fa261a2d5560004c16040c565831774432c566372246520d3c450455b8f9564555cbf66ae72cb8929b9dfe5f9ee4f5b5f23ae474158c95291c3d920c6ab18a4b7917a3c0e72ee5ee63d4feba75efb9b6d5c9bf5da310440e96bb90a1a54f6dc9f6b1ae45c1e32ee4d6f41b639636c6a262f513f6a8d4b6c796423c76e7a3c811408fc102eaf3798718d0c152c2e5cb7b52c982687fc2ac4ccd058568629453c86fb72e3fb7ee53109c59658e3d11738681e081b1a37caf6cb681ac9015c7ad12cb\",\n" +
                "            \"endTimeString\": \"2025-11-15\",\n" +
                "            \"jdCouponBatchId\": \"1319590763\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"25\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_540605431018\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"538102761878\",\n" +
                "            \"couponLimitDesc\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponName\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"4\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c795f832d355d4692a37eb7f9d8e388f4e813f35035117000fa266156ae8d32962e7654412c0b46e63ee78e76c7ef3b5619e7c5dd614a817d51a6c10a8aebf160ef59abd80c3b567bf5c8ab411b85101eba3e88ee2392a6b2180905203e308c384efbd603367c4e4ccb2f2ecf7a249b50fc39acd17aea347bbdd25ad2a3cdb879c7ebd091e57160e86831c7b5811a2f3f9ca5bc5139cdbaa4cfc1be23344b7363659713b5cc82e9bc54392b7c35b3e92fe22a5dba93b21bb6e4aefa372490ad738e71f228975afadd21ebbe68364a5ae0ae5dddc5972260e74ac242f027fb62833201bcb63ec772d072a78af3735444f5529ab7a18441df979196ab875df35c68b5f78525cf506d2dab240e2be6af010c1c332ffcc25f6e539a769058ad9ab78c25d4413f64bc3bc4c50de04d27be4d112cf0932620d195acb8db9ed100d393597d477cc61806d7385bce0e3cf024bff05eeac1e23e327064bc198cb242d002491ecb9848df2ca78f357ec2dc6fac918be5e63a7b661d3183d8373d7eeffa582e\",\n" +
                "            \"endTimeString\": \"2025-10-31\",\n" +
                "            \"jdCouponBatchId\": \"1092446880\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"12\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_538102761878\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"538102761874\",\n" +
                "            \"couponLimitDesc\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponName\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"4\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c0554ff2b5c11d51d30be35e667e389e687235df78e8340dcb2014a6577c990994952b1bef9c7a7ee23e03edc1c51ad19b00d3fab7d57a6233a2872bc14c6ea0826ad9fa3f892b42c20a301be6f5634c4644886bd224dfaf0d6bd44ef85db32a397640a76167b0ec0bd6b0c13d80d491a7750ae088b68301db63dc5de7c569b23b3f94ab70c5fba5df688d1b65491a731ca9fa046dd0d4689de238705f57940ea25dfd52b9a3dd8610bb2d7e98f821a6e5ae0256be4a8ca9ccbc8838f3b4aba7f1890c406a10dfd486ec466cb0cee818594d0752d02b92f99080b2340456631437cd03d78708a0dad5534e8df7157f12d5bbfdd5212e257501318e293065d27c5233b88aec285040f07ebca528ab7814726544367e16ee1afcb6a6fc913b6283fa2c5469aca863a36c6c57290ce7537d53eff691078e9bf1216092f2fc671bb01dcceb3b7c6cd0b9e517755e914b62ce7de0eabb30ea3763f536571367ab76f4a05c0619ab35f7c939ddab8620f3ad74943c9d4f16a3ca3c863763bb81f8c532a\",\n" +
                "            \"endTimeString\": \"2025-10-31\",\n" +
                "            \"jdCouponBatchId\": \"1092446880\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"12\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_538102761874\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"538102761870\",\n" +
                "            \"couponLimitDesc\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponName\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"4\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06ca6908036726f76067fb770cff1f7855b66093745a12690dd1c7d9f4ee8a7707be8f356cddb9cf89015f1277300707904eb5515a941e186fcaa40d930205c5cb6af8a353e7a594a24211d5cff9b27c654acb86a23cf2c48561666b8c4c10334f2ac817bf0d68cae5e9cbd60e4b3f26e3bc2357277b7da24c4e18c36861bdde4a1275caa78b112bbf19bf12fe3dfee8609bca07a99637ab00e615203f7c4f3b3033683f552857db140d250ce71b1763bbd33cf90dcba0d9c3312b8c8b924078f073fd8a2303a3bd8e268bf8fcb8511f7e093a1518aab0373c01b55b465af7709ddeafc3296b25c2dbda8086f3c3bf471573b1ce78eb821b72064cbb6965c575665b83c8f834ea489800c585ee861d747a280062dbd6595e5820020ace901435c0d084a0f5fbc78b0e3caea044c6de315a5c02ec824bce880725c957121d43744be6cbc2d65de25c284b67ae512d8d91e4088e1d9540ecb9e7022862ccb16ebd4bcb0e742b39bcdb5612853ff22ce8d01d5e87a9ecea6f886612ad1f5672dba52e0\",\n" +
                "            \"endTimeString\": \"2025-10-31\",\n" +
                "            \"jdCouponBatchId\": \"1092446880\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"12\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_538102761870\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"538102761866\",\n" +
                "            \"couponLimitDesc\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponName\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"4\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06cf540ccee6421da155eacf2b879ccc37a65e694f19c0f53b7af5d12f2956211f7412cbf2ce890cbb6924d759ba85758ca8bebf65f8540e78b95cb66a3fd3c03b82a4bd798be52f3b4c35613a519398f8ba7b8e37e2baf6e3efe652ad65341ab237baa43a0c36c4491343e01ea73600f2774e485d319116381cb5c7a920b82ed0bbaba76af953f3fb0bde00b02793936c385d97b941f8fa35e26e80d424499d02edc727a2e753f9f67fe7aa64d04ee099d78cf313b6795cc270f0af807eaddcc644a96f90c049bd1e0c13660792962ca919e92a42216b42133d9ba6daa15660d3072e0b707613f9454968181e6b9957c261265d484abc9166553e78c04f861c0f027447ea8d22371b3c12b949809c397468857e4f1e2ebea99c04bfb6b2b499cbbe6e08a0e9357d934e7eb6a2d05f9576f095479b51ff31330e2b0fc592466f42127988a8158c428551ef297066b2e68af6edd420b7a268342b6b84cf79da1e7de792abc44673c12deafb64e8f6c9cc021d7991973613f4bae23395d76885974b9\",\n" +
                "            \"endTimeString\": \"2025-10-31\",\n" +
                "            \"jdCouponBatchId\": \"1092446880\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"12\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_538102761866\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"538102761862\",\n" +
                "            \"couponLimitDesc\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponName\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"4\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c61d6c6491859ad7a73eec95fd49e4daf452b8f72baf5f7c118aea91973835b7c473d0439aabb68b1cac16c4cc3bd70ebadaad2fceafa6fbb48dc8c80c4b3124ddeee8e7cdea20ce210567f36c6bb480a8d216eb163dca8ef7cc50918d8539f1974d28e93ca658feed93e62a829457a7d532d2aa3070047684ae859254c6912205911baafef01672b804c1fdfb19741bf3da59c10d9670b03bc2fb0d84dde26d0449d7040d3e5bd08ce5baccddc1dec66ffd7f30cf59ff23a488fe002abd8c8d824203dc3eb94c2f66d5bbb0d9a49d3068e231e187f6f3ce1f08c975995fa82d09a9bc66aa47087b9cd3579ca535195ed9ca4c40e42425628555acd2a6858ca9f101dc4e16f52a10e1b279e8119808fa82ae5ee1e1a40b290856d7649b2891f7a763c442bbf5a67eb31bf9b52ca9fb4b8d20276e82c1c53324dd04e3fbf0915b077e87352d80a3311f3f9dae7b5320df38ee116bcc281b6d83b6882f6015dffe3d9812b0d5ad1cccafa655e9b4a4977c70880ab851c9c5501998bf654bb954b4e\",\n" +
                "            \"endTimeString\": \"2025-10-31\",\n" +
                "            \"jdCouponBatchId\": \"1092446880\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"12\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_538102761862\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"538102761858\",\n" +
                "            \"couponLimitDesc\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponName\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"4\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c678fe4f677f397645a5161a6f57c5b5da55966b422aee6391792c2233108a8e2e5521531cc9ed58489fa7fc476d1f8805176a28798cfdad60044c1eaec6986a2d9b32c4dc47c3a8ba5ad83a2da5fc0e4eba38e5cd2d68b8802c14da4f50e2c056a5dff6de333478994853570e189a509c31651dd070ef79dc3170100a634c514034fd530366c1b2501b29291be07694db55ce7a5572c2173277b7f6d7ce7db6fd9dedd0bdc699814f3bfcdf440ea17471bddb00c722d765bff6d3f0e8cdf64ba9bc092b2fb429edb2ae5b86a3092dc9fa62b5a7411c0f8b7acefd60d7bda7da3647c766a1187738485ab2df39e26c73ea531ea52908fbe8d0f85b0d1240f385f1e9eb9199cfb23232715cde8da5962dcc9c448bf38b8aeb15ca1c343360358e50ee22c03a42a39ac2ddbfd7f18549ef93122dd93125478a502f04eaf4c8d67ed7dfaedeeab33b1a1bd98921ec79ab2baee334ac2c8ba77fcd6d9f0850fb83dee7e29abf78f55476ff046cd50e562132d51cb488eb39f5b707237d05c82bdfa70\",\n" +
                "            \"endTimeString\": \"2025-10-31\",\n" +
                "            \"jdCouponBatchId\": \"1092446880\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"12\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_538102761858\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"538102761854\",\n" +
                "            \"couponLimitDesc\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponName\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"4\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06cafe2f6166a4fb68331c7358de36642c1afbdf5553aa162b81cf4d68f19debdc036a4bb0b6bdc2debca6d7d11e3aeae6761d21290964db44e7c2f9bda41eba64f319717100429114d38a3310dc480864874ba5ef905835dd4ae5480f6d63a60c98162c544edcc238d229ecc402a5c32d72de1d19567e4e0b4fc29eae46b42a2aa52d503bf6a0406a9af3a76c8bb01e9a49548aa19a35dc1fbbb555753faba82100d25f3d499e4f32343c00b50c2e1ef72f68b08e26368fb27ac9e1b73f6c547f47699244ccbcddb23bddb0e121e4dfc8da8b63c565aa4dfec050a62cae50c3d721e3794dcd1dcdf678c4cbd778ba0486650ec2e817e919d7bf8a338d1bcdff256ccd5e13edb8929511d278a856738bbdc720f122e2b314ba50471c6c13c638df808ce9f43e9dbd87b29487eeb06bc918ff2dca74c7f56d48cf5b32582154f635453b6673ebbbd0d21cb5e58bd103cbabb0865c1a71fc7703bfe411121e0f406e9f6d69a0041655a04fb6416f46ebd324159ce542ebc039cdbb68b8ec81bf36ded\",\n" +
                "            \"endTimeString\": \"2025-10-31\",\n" +
                "            \"jdCouponBatchId\": \"1092446880\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"12\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_538102761854\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"538102761850\",\n" +
                "            \"couponLimitDesc\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponName\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"4\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c67a4b9d6f7153576170db7f1bc47ce43ee7fcb93ec680acef19df54e445abd164e0a4f73cb548e6f929a34cc9da694099ac456814f918589ba0603042377c725263e0d14d5f1193c7f8a980e66e426754e273a6296ecbafc9083ed6a5c0e7c315b4167ba41efe833605ddcea7143697e690fbc793d90b6857db002801641b304c2736ffdb4fc8124705b33f1231477ffcffa76b31c57103cb9dcfd0a3e9c31c78b05dce756040c161b7f279782eb6c334d33898fffa50ae556e49d91d3f9ee948e105e4b1895d29ee6e43ece930b8e7ade967f07eaad631aef698e406f7a5881c780ffb25f71bf6c882ef76f50e9ea9db38a7113dbe23de321acd5e53f74901b9a03e8f078344b5b029a0ca787086f44b8d4152e67b1acafe0284881328b331d7cddfccd1afcc82c719e6f6a968f0f6d29193dce52c719c76d077713637e8931250b7440bda982f2674019bfd541bf3da3c0b7e22bc61f4d713a4a47ec78d0193e2de760017e1efd0687f706d92ca703321f9aaca26ec42d037f9b36e29806ef\",\n" +
                "            \"endTimeString\": \"2025-10-31\",\n" +
                "            \"jdCouponBatchId\": \"1092446880\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"12\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_538102761850\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"538102761846\",\n" +
                "            \"couponLimitDesc\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponName\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"4\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c5364aa14ebbb038dccef07a5278a0b714e2b8a3ea1ddb3dd461ca349714c8dcc4991240b81c326d990481bf6097cf9d85036da5a88024023e7f169ece0ab3ba270467df8879f1f0fe4de3aa0a037e23227f5d35c20a475689dcb8a2414acbd74a2da8592e51cf001093137bfa17b775d2aafffcea67677250c3bf3f916306510620ffdb315709619167000d94d42f2565e98238bb04f5a33d4136d7af940ffcbc38cc6e9d80db24b30d6667c74e11754531109815002ddbd8e1e3375ef42b0b16c6f6241022778c2160d24f7bb1fc3687771b26ba37c36faf1868e47894496978c18fdd5ae526bee48f44c83e2d4b8bab5bc7e75b6f6c55a57f97534926b2e0a3c74d7908a35579d820f302656a80c9a531ff70ecde0a48cf20d76b78fd06a5cea2104381062d18e78e7fd733a809fe8944fb07718bc4404ed055ee641042e036da6f2ba90d0011f4a519ef2a35ca1cd621c44d82236125972f800d1787730c241060e68142ff16b53cb7819b8a7b8b477c222b06c6320025438bbb1c8e9bac3\",\n" +
                "            \"endTimeString\": \"2025-10-31\",\n" +
                "            \"jdCouponBatchId\": \"1092446880\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"12\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_538102761846\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"538102761842\",\n" +
                "            \"couponLimitDesc\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponName\": \"彬盛达官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"4\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c3663a04a64d99cdfbf421ae7323cf5a61842b832dd682382d8b9b8e9c6d74028ac848a1b0d9c3a6b1a3080844842ec06d23cde46b1e8aa24b074fd5afde6bb6754124a8b7ade5e3fbc8e3c6e8b2459096fbc3bc9ad62785b5ca539037488827b1e98be14396edc44d748f7d0e43e0e0178f62a3db9d8e0d6ecb730d7edd6449a76dfa2d4be4210fe1f91dccf7c599e33abb914fc3f17b9cd35f39fef99b97c11de95134316c2ace6c6def882f399afc244edf6cb4e82be9c373e56ca9f34b57e510fde276ddc4e3f7ad0b4b7efa58ac778425599805c584bd3b0a056631d99e9df60374728587a12cbff65d15b477365b3b533588cfa85e7d530e5c9a26dd09699333d920e62b131cf6c4584cef1d463ddb40be7f3b090c9f64f5c47a9be0b748442e13d23c64ef6a46935e8be2b630852a3f1d542e790e429eba59def05a67a1b3e7f77f9208995ee40e7890fcbf2d0fc3c2666355fd2a4da01ef48b50c7c955f51c1d93e6cd1c76ff78f470269770bdeef1f29d14bb4950e9f0683b0cdc463\",\n" +
                "            \"endTimeString\": \"2025-10-31\",\n" +
                "            \"jdCouponBatchId\": \"1092446880\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"12\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_538102761842\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-26\",\n" +
                "            \"couponId\": \"535815648282\",\n" +
                "            \"couponLimitDesc\": \"泰达食品饮料专营店\",\n" +
                "            \"couponName\": \"泰达食品饮料专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"20\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c236ac6c3993c3549d4b62c8f3a1157bfa52ab0a61612a5733fc44c2d7a9368a040a2b967e8af349ce74b646477aef0962dc608b3930a28c6ca383e021bdc9043d3115a15983b57c6f64fb4ef13ed994a2a42833499cca6d54f08bdafae0bf101580e916031d85f6ff22c05ff5fa33d4bdf82cc0e13f3238a48441e02e1bed26b50ae2abc1d71cc68b7551fa78eba6c92b1fb7a36e79b377c51d076797060fd045d9d987323e5477cd35bd4b57fb00aebe778a0f029cbe33a947d19031249113351db9e5fe7d5487bb9e3212d70513486b379eadec0ccc3534ca189805b1ca12426749b9f75a2576c4a80078394f21b32581c6b4cba8eb81b6f031091bf98d028161ffde4b24417fefe4a067220dd9b9162c6fbb5edfa5bdacf3680e907d688b4b5d2720d0d937e718d4fcad577f950ce10038f7f1518be51da7e4e87fc684bf4447249dc93b107d45f708eef65e4acaf87b238d6640510dfcdc2767f1d16c14367a869e12dc1f638a1f95a91813110ca491faffe1d91a5bc4ed346edfdd2e33781567234d590c88e7671e60c172283a0\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1351070557\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"26\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_535815648282\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-25\",\n" +
                "            \"couponId\": \"535815074906\",\n" +
                "            \"couponLimitDesc\": \"莱森家庭清洁专营店\",\n" +
                "            \"couponName\": \"莱森家庭清洁专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"20\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06ce6f86e0f1c3e8a36cc735fd735ad84f5b074cb299f2d6659437a27dfb20b726d2ac80e9f5c10b53cb33979169f1ffebf972939bba2e83b681315992a957b65e34336a0b39f64dcedcd654e3ce9d4f6bf4112e580cb57e22f60915d22eae49266c3c8ac22d7b67b54695a76362ae5256a7db840e736e1b7cfca80dc6e091eac97b0144404ee87a6cd9453f3af170e3fcb2ff3fdc80717c87fe194e7717ef1b0067f91509f6abdd7e3b254c779d1e44b6c78fa27cf0dbd59177118fa2adabd38bb3de2aa87657ad7a4effd38ff68b8d49ce6d6c2e3e1fea41383a059bb61bd9ba7f28ceab4194da3e87e3d2a096e20b8bb77f5c314bd8c542281547f0a0957584e8cfe170eaccde148bfb942faef2fdf89f0213f1048a31e31e486c3acc9dd0c586a1c9196300113f7d6e661dcd6438b8040dffae394cd2c4b7e89bba61e6611bba09ed2161fee50f034ae972d780e7b9d847b82cb008b69da651aa7ea90f342830e2734b3c384cee30f3564a162e6162eb1b571b691afe2a5bffc135b25d7c302b6fd57b30ad1c0e551a310b744701875\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1080892868\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"25\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_535815074906\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-07-26\",\n" +
                "            \"couponId\": \"533048620146\",\n" +
                "            \"couponLimitDesc\": \"珍丹妮专营店\",\n" +
                "            \"couponName\": \"珍丹妮专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"5\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c8beb4ba5ebec6ce5dd9097ba5624726ac74dc5550841f3755eb7a0e132a21d273bc574e3f260b514bb6b792a59d33ee75785b3d1c3d1b98f02755fbe2ebd4c250560f3c76773169c82f48bb3a625e9146ca241427aff5a5da1a3171b5a57045c9faaea17d0a9b309c2826040bb29784aabb2103d29150a632e34570dc6ab4585e2cc1c6fb0143be9f298f7df13dd51410b70c5f09adb2d4aa188a1b856b038f0da60ec8758296211c90af4e7441a16cc887f6802964f9cbcba6e302b582547e931c2c26d926ab839d26da15c74f76f123b833c1eb738772b302bc04cc5e11e2b64ddbcf0e436ae3515185cf4d17118e0eb143b64ec46c2343a6501e111e0d37294c6ed3c2cb6d10b9f86403e36f925e67451487c3635356f83b7bb3c7ac991f2b9b38bcf298c727e4e1ab7ec2f3a294fc6672ab50315003a7338fb1ce346726a3033b4ce0cf04df651ee4a39f3c88ac9eb6d61acf83bb3480cd35f31559e7ae245cb098b5b3dd8a884f0d3eb8d840e8e7f8561d19f360cdc1531c3cb6f4d7351\",\n" +
                "            \"endTimeString\": \"2025-10-23\",\n" +
                "            \"jdCouponBatchId\": \"1317254453\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"7\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_533048620146\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-07-26\",\n" +
                "            \"couponId\": \"529746997810\",\n" +
                "            \"couponLimitDesc\": \"珍丹妮专营店\",\n" +
                "            \"couponName\": \"珍丹妮专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"5\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c72559661d9606232ba5573a9735e84abb083904eb0104732bf8f49dcb25758ac4cb9c368db3108af56dd97eebe2042043d2f47345e128f0d85ccbc228c19000ee2f5d15c80d84343ccdd28c051809ff44adb78cc67044c7893f5117aedf03cd26b9c644f92856791c626cc4c9e5444ef84d791008066822275124502af6c592f71be320bee39ade6f4c6b27b5cff8d82bc8bf0d341f05732f0dbce6704c903aada6ec9d2095b8b2ebb197be4d47606ba65173f6ee9953b3aa7c1096f6826eee9a6a58a7cd5361a12e52e7dc9d34dc4339e185a7afe75ccf30aaf81bce118277eedeccacdfb79008186b84c180e38c772de048b4e4a987bdb8436b29923e913ac2381d2512945e976c71304be14a5da457acf55cf25b3f388c6d46fe37e39998962b6747decda949d333ff27a0c3ed11051c33906a66028e8969d35e192d80884848aedb8e7b65d4dbf4ba891b9f38fea6c53c8ec0cd0b5f57f55090243bdb73c6fc298afbfba177f7adbd16c5be01aeaf570b321a22614ff9c707986cd08ed1d\",\n" +
                "            \"endTimeString\": \"2025-10-23\",\n" +
                "            \"jdCouponBatchId\": \"1317254453\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"7\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_529746997810\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-22\",\n" +
                "            \"couponId\": \"527124479086\",\n" +
                "            \"couponLimitDesc\": \"仅可购买韩方五谷部分美妆商品\",\n" +
                "            \"couponName\": \"仅可购买韩方五谷部分美妆商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"29\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06cf7a1ff04bbaedc454c5faca17a4ad0f7d61767d3912fe5c0a33c05c2199c9260461c4e8f503cf101253f979a2b637fcf763db075a6cb09ee56de3db283957e66cd53577c88926284054d728992379899d99a1f13b3783ace6776ea0c0d94a446c11b6494bdd0bf2739ae89f44830970768baf96b7fd1b50c38392472a190291b61a997466c56a60e0272fcdfbfc3233f1f0906d5e746691cba4bbe55663bef6d42b428a26e0d7e97a68881874832a13e40491ef3254845d05e4db49c984f3b67cf321a4a55aaf403919c1270c39adf1e040ea6924e234ed49d9a95202c32dd591588b351358b4f7ad8ba0f282d4b81c9557d4a567178b3243f3a851fff23f1e01391157c435f06d3962a87eacf0e140fe2be253eed220a424d93eac73e9dcd70acc19e552beb0dba23c9f4d5117ec108e97815489fef859620eecf14edd1a746928e0cf2e001264da25c3c6c8bb020cf8a08d097c299f342ee77a48135d5dd08bdf0e129264ffaa67cd3e3026823f0dabd8caeaa28498b9cebaf1fe877da18f556ec67fbbfc00dc44221679e818acebc719fa73309df8c89da829186779b7bacd54bf21289b9507d8f83a9c58498155d\",\n" +
                "            \"endTimeString\": \"2025-09-21\",\n" +
                "            \"jdCouponBatchId\": \"1224204826\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"100\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_527124479086\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-20\",\n" +
                "            \"couponId\": \"527123700378\",\n" +
                "            \"couponLimitDesc\": \"仅可购买休食饮品部分商品\",\n" +
                "            \"couponName\": \"仅可购买休食饮品部分商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"7.9\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06ce0c2c040c7f222f77d6c0b8493f88e0f8c32a4e8d6dbd0c1efffd9b36dcf107a4337b9bf5df2de01337e0d4cacd03350998500e827ed929b334347bb834a347b4dc43dd9c0c2bd75bebe9908f6d2661b8f355e9bfb9d6ce04893f40477b94e03ff4b5cb8e7364a6fe29c0cb5245671cef2f42ddbeb5d4c8b74c32713c5b8ee03c84a6a8b075daf9518ca6aeea474ca018688578994a2fc5d260e023e43fb706c02ebac7e1da570037dfc7e8e77448b82f0b61afbe9ec609b96a07499df1a268a9f53f0c0c16861538550e366907b2690541f5a5996a63798bacf8895321c6226e67bc35ae46d4f08306054190605082fe873712f215228b2c156502d1490c23bccfa1953e3f0942ffa9f451fa915793cb9abc021c8d1e8cdecf24fed781728e37f00041db2b008ec66fd50ebc760a1ce40a0db7b2acd1f8d89d8657ae37d11e8d024b9589b8b5c049830a3be20cf4dde34d66722c4f3979d76dee443dbdb845ada82fe3c92d54eef7bee3399caf8363cae399f0e61d28b018e9c73785462220ef30259dc4951693bc0046851c6cbd3a78f9dd0480e4a9d60b07645aeb00a5045\",\n" +
                "            \"endTimeString\": \"2025-09-17\",\n" +
                "            \"jdCouponBatchId\": \"1245696238\",\n" +
                "            \"jdCouponStyle\": 3,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"79\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_527123700378\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-20\",\n" +
                "            \"couponId\": \"527123700374\",\n" +
                "            \"couponLimitDesc\": \"仅可购买休食饮品部分商品\",\n" +
                "            \"couponName\": \"仅可购买休食饮品部分商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"7.9\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06ccc6e90d09e04543de9cb732374c5ee932f29cfd265571363270e957424c579cdb5e42548688a415716b9be85f469950adb8040263e65bd9cc3ca4e011b5f9d7e85a1563a83bd9a5e1c974b5ac018cbafd637147d9184d6b1df6b5ffcacc8177eb6cca3608cfb8d78ffed142579334de4e079b0e6abdd4dac8fb012220249f998c716c79389edf06ac6a7c0164c88312dd0c7b108a6767fd3af9f12d1e4ca957481c4b49aa4fe5606b14ebfeca52e14ab050c8977ea4e741110bfa3b4ca7088eb26241c018fe2a3bc7af996ac0c4bbcc6c8aa8810a6e8dc98e71e4d3294637df224c0d996024a79aad19e79cb9645694a0d882b8fd8402a82d705bfce4236dd073c4dbeef3cefc6a4f471ae5d07c33bbdfb2af4238a8df234d1a6c9776fd257625a766931d3270b19eb9ccf03800eb32631c1c76a3827f2471901f17a10a87dacef5c4f961df4ea47df517ec312ab33d592099004c7e5beba0133abc00547064debd1886d16ff8d69119f683936876b8a713b5219a6afc7f554badc241ed6841b688c19abf8e72fca8c083cedd51d3298da7cb42cf38045d51bd6f347f0784971\",\n" +
                "            \"endTimeString\": \"2025-09-17\",\n" +
                "            \"jdCouponBatchId\": \"1245696238\",\n" +
                "            \"jdCouponStyle\": 3,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"79\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_527123700374\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-20\",\n" +
                "            \"couponId\": \"527123700370\",\n" +
                "            \"couponLimitDesc\": \"仅可购买休食饮品部分商品\",\n" +
                "            \"couponName\": \"仅可购买休食饮品部分商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"7.9\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c94cff6efe2549dd63b420d5dbf2fd2684b50a0950f2721545efd2a74138e9f67f5aac548043f2e5c12a2e8a0335e941b9e7c0fe8d138eefe4ae4210e442402f85bd8a86433aff49ff174a2e4e7cdf64e3e1a1fe96b2bf73f3a4c34627256c9ed4a88490649c5b63a3b8a0b6cbb79ee5a4b98678380546a98768abe3b6256f9e3954d0e01f3acf1fe238f438cbd97fffd0dfc8864525ed21836bc5051a7f984e8e4310cb4bffa6fb88680ffbc8d08e6def92c09dd6502ca24ce9b3b57d1c695cea2dba6443b92050bca93af26b69a1218a424fb768cb2741dfd3dc19eef8ded258670aa70e071b92917c2b576cdf5f1fa03e5ff905eba1180d40fd6d8f28dcebfbd0b3fa5a07e57ac59699850fcfc27aebb4242499278c3756b01cdfcc29b5c88797343a3202153299ee2df9b512a51132f4c18c2e377252c87f392608226c572976409c8be6a723b22a59e6e21e22a4d6d825a8b9a1b6778194919d2b1e842e7f48876cea7f64cee307ae3ad20a8c16ce239de6aa2afb311e144154433dc8af36fb42f57e758d2a02e3e1ba2f27a5232a88a4bbc803538284a1e24c81090f1c3\",\n" +
                "            \"endTimeString\": \"2025-09-17\",\n" +
                "            \"jdCouponBatchId\": \"1245696238\",\n" +
                "            \"jdCouponStyle\": 3,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"79\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_527123700370\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-21\",\n" +
                "            \"couponId\": \"526023678170\",\n" +
                "            \"couponLimitDesc\": \"仅可购买京东家政指定城市商品\",\n" +
                "            \"couponName\": \"仅可购买京东家政指定城市商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"45\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c8946244fab5a3e23adc53b4f466ba747f0bdc989cf21ec518b08da5498a1328d05666f5e6710aab3c20ef0b9bcde17412de3e728cd73dc8b6c8244df50bbdbe14bed4bd658739fba8849e6bc52dbbcc0f2aee2a79ffb1725a710540e975b06491b73550a244029f38323650aadc1d48dd32c8db681dea0768134036a9d3675c5377c8ef0cdf21a750e0d4611d59c9bfcd2b3b8648aca8a723d90501596948f6483f53b41f9bb2a031c2d57df4d41852c36823ea5cd28322df22042914777551fa559cdac75bde15df9427d56c526255555db1f632a976ef9520096682c40d10b7491be44062afbe806f950ca788cbb552d7783fa2f13744bfaa8782f1152ec8cf8caa5b049d40469ea6b22b34d3c3e6073ee1d3f6aeb474dd289e640ac4d455e8fee0737d4de897b76677cd4ade2304aabd210ec2277e22228e980cc4c4b42f0b5eb5343b7b6d7f43d4fd09994e3bb250b7c1fcf9ae0d0586d23cb448d705fc9baa262372ebef28db91f3392c16944622717b74cab17b7fe5a243b63c8e6e860f59e13563b1c758834050b737bcbceacd0208c0a0a62f72a3ce7c56a64bec8c86397ada96dfae39875a2298b5ec530df\",\n" +
                "            \"endTimeString\": \"2025-09-20\",\n" +
                "            \"jdCouponBatchId\": \"1317471805\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"180\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_526023678170\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-21\",\n" +
                "            \"couponId\": \"526023672522\",\n" +
                "            \"couponLimitDesc\": \"仅可购买京东家政指定城市商品\",\n" +
                "            \"couponName\": \"仅可购买京东家政指定城市商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"25\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c176283665cbd71bd9b2f518b982c11d5cfc72aba9fe629d82463e05fac156e51b960be5e87249fd984a7a18996673825c1f5001b0f5e846a7e586f8d47ec195a6e279a713e4c5451069038ca6d9daab4350ab539ef4cc483847f803e4f8263f547d2416173e175ee2541785d84b7ea060923eb2610c203f7ab14a61143dab5410d54be462f44cbbdf163dfabe3241060e824b35d88b99c2da9330bdb0edd1d730ef991947789755e1559f4714b352fc98ba43b3f27147bf07a0d037cdf9936311cb5e62f0e0af08366e26a7960d7b6a4b2503f8d68cdd016fb73d6189fd67216efdad5c75bd04b9e230bf826c49a7038e3debce8b781548afdf5be58ead14bf3ae888e30eb9f208aa17e84d6998fcff6238a118462e0ab8740b5e0c785b7889e8434cf3ed945639a9558b02f308f5b4d07c42e851653e71bade0403394d0521668f90da7b71818270f58b5fc9749016a742b4d2bb40ac87a7de8be880bf999d0e7013f403b2364180e33796f9eb70fe91984b968b711ce1b463d9669bbb6367cf5c94cc87efb6f82a96afe1a57513a850f4179a3f519aebf07b5197aeca37922d47bb9e8f57bd02b2a087a888e645c78\",\n" +
                "            \"endTimeString\": \"2025-09-20\",\n" +
                "            \"jdCouponBatchId\": \"1250019191\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"120\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_526023672522\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-21\",\n" +
                "            \"couponId\": \"526023432826\",\n" +
                "            \"couponLimitDesc\": \"仅可购买京东家政指定城市商品\",\n" +
                "            \"couponName\": \"仅可购买京东家政指定城市商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"60\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06c80bc4a1dc87daeba80619eb3eed9bb7f4cdafd70536ec61ed45f8d4ad9da29bb5f3b65c80edff929a112f5e2c355afe6cae01afd3cbaf321d1f7103332ea2b2501e43e1a27e82ab5295a3dd886f424552e54cf927bea754870c77947c11dbf768dbb4dfe5e979f8c6b38d395263d98f84887e7925c1a399130b161e3b328d28cccb12b81cddba993a43baf97a6e269cee1d11dfb3c1aad2da85356998d5a1f54034faf063ac7168540952b98865f418600d134ce830ae8ccb288918a4bb3782b11d3d61854fe05165f49400f88a33efa0a8ede0d2c66f3b6996a7c6852a85ae0343626185b5fc72f341a6f682e32f3d42a36f3e08c90408c760dc3d50b7b0c943adccce182b17cbb2dc24f4f6033e3e38d84fc09dc5dd6cf501870ebe50156a0dcbc1d46983673f5ea84adfaae294f42c7e85fb07eb1d35572e09bff6d834f0cb6ada361e059e59a6540d974b5b62e71ad9c4fb40c8361f7dce4496072944bf6b8605b3ffccd23c051f85d4df688dc74663bae6742aa6182f0cce678d25f3b6ba876da667cf153dc4b1042ec90af1b5f2a55cb781d9437d16d52c6e7d30c87c3ec5618962f8fa5fdddbe3c3e5081a3fe\",\n" +
                "            \"endTimeString\": \"2025-09-20\",\n" +
                "            \"jdCouponBatchId\": \"1219975278\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"240\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_526023432826\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-07-27\",\n" +
                "            \"couponId\": \"523035367418\",\n" +
                "            \"couponLimitDesc\": \"亦创个护专营店\",\n" +
                "            \"couponName\": \"亦创个护专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"5\",\n" +
                "            \"encrypt\": \"a036691f9da534a0b458db1c5df6e06cc7d3be5526c47aa301981d4a5188ad21ac89878960d9e206fa8a8777ba549a8f3fa093155a24dcd4e78170e21ed381ea84f4d7e7adc98efa7862120201eefdccbc47c8028b0fd979884b059f57890d34388fc3172f71905f13fbf92224e071d21053f3a3c23fec04e83ce75701224c6434845d9247cf88503efb0858522145fb336e3e47b6c3dacc1e685bc653d64be5dac0c03a305ae65a8158600f93537b840f607dd8b9798e9a4f37d1053934c8132f257600fa5563e2448230e7e39b4f7d25bbf3eda1eca0c110869add0e9d83d39392f34d08def6380ea40076f55d2d6399341b725f9852283f29dd3791b6ef7ea16bda94a504ef0be1d05eb054ad3cc8b58f421088d7f1dd02b27f7d352d10c812937ca61e734ddb298addb31244c179c1b6118329d8f05a85c0e2a3ed8738087f07f2f9905f73e535f3747975f24b0775d66073d7d77f53a707cee7289af131edd602cf66ae24693f3dbf5fffa37d93408514365e8c70200c9b1a0735c5a87221635a9f1fd77385cf81a9161870a72e\",\n" +
                "            \"endTimeString\": \"2025-10-24\",\n" +
                "            \"jdCouponBatchId\": \"1220525282\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"7\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_523035367418\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-27\",\n" +
                "            \"couponId\": \"476475687743\",\n" +
                "            \"couponLimitDesc\": \"尧先个护专营店\",\n" +
                "            \"couponName\": \"尧先个护专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"20\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74fdbe18ac8c192ad3cd94b189ead60e6c3374d5685dc9484ee09062a67fc0b05c8fd83d3c87b9352bd27dfb3b4b398d13fd5c79f372fe402a2dea15814744a48d656d79d74a0c5ec34f696da27291e8fa5543e1fb7a206f6eaf8e9fdc7d40ac8ad39e69279213abbdfe131141d2816ed15743986510d08049c213269cf2e2b43b6510d33b7ff7314ecd04acd78e4195def87b9bc3394da369150a34f587ed4a8fae172261af0c5d46d42114560ab7c7aa0748291458467da5526affb8550d927c3b803d1b9c2bbdd70104379754c9cd6c977b1b1055dea9563a32cc7e1385cfc181b871b4b067b2f43d86a81a36f5fd7b3fb4c7ce8114a7a84bd44ffa61aa2bebc26180914f512101dfa7106fdf4e0369fe8367b9f2d9ae457c89364c7f0e0bd79158d082966c23765c53af56c0128ed89af677b68083c6910d8faa383c1a8eeeea61e297bb3a560f91bc203ca5119b0a3374db92b747e0f3598f6e393d5de6063da5c084a57b486759979ef14876233dbdc83791b43e89010975c8d28b7879e83\",\n" +
                "            \"endTimeString\": \"2025-11-15\",\n" +
                "            \"jdCouponBatchId\": \"1319590763\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"25\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_476475687743\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-26\",\n" +
                "            \"couponId\": \"473824429827\",\n" +
                "            \"couponLimitDesc\": \"泰达食品饮料专营店\",\n" +
                "            \"couponName\": \"泰达食品饮料专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"20\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f76397b42b2950ebe42d95f6c2b8da6451128b85be2c26f9931bfc96790bb4af9d18f31f4b5fdc6975a1ae75991610dd92cc83c46cdec6fcf543eb7787ca6555dae7e52ac80d36a006c57ea23972bf01cb9e1f9bf95d828b3e9291a79fb76395b6c6a640e8601cc459ab20e14e79fca595f7f2239d265b55be17f08c7de79ce4aab96634e74128161bb34c2895a155ca27f6c144754be8ab990da112b292992fe5ac44dd9c960a0a7ddf228b385526d71d7b3df3abb88c1ba5940af370cd0b1c123960061fb659961dd07ad89b18623da13b1249a9735d9995b87840786d5676e1d8c564fa0de3eb6fe336e52a4b6dc71d84e7f402d7f7e3b1181fc66bb6ac57a4306c807b34793bcfb9f8ede9d90686a67e4a6e8d53d479bc35c07901428ad39806a9240c4b87fec5b44d5a655f82b51a92113b92f3059fd0bb028a093b005a7be85eea27a4f81273a1d879654a40c38ec418d525df5ef6257414e1703cd0a40562d85a6044c29208810b60f28dd43302a3efdf7efbf81be52fbb6008407235a09c1706ecffa5ef0c91e84445e6acfe2\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1351070557\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"26\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_473824429827\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"473046483967\",\n" +
                "            \"couponLimitDesc\": \"中国特产·泉州馆·福建\",\n" +
                "            \"couponName\": \"中国特产·泉州馆·福建\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"6\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74fb800686b97ad9efe0fd38d9bc4d5fd0a5e9d80b58f06e202bffe3d968e33e376180fa7ac3250f5b1e52f9284cffb914cc92937dedd94d88db2d89cce397d5caeda1738e9414d559f6c6ea16fad94327149cb33aa887e45dd3550f127bcba6a2755ed762a3e2303c611db240663ebe9abd7fd1a9b5cc5ec273617a4f042e7c5d1183e3a90845931f4b6bc70017668572cc2b12ec04b413b4fbfa12a4974604d72cf9137e06fe238d1e9c91e3518d086a5070aac0d4cad9898dad1ef78376792cd0b1bd985d0dfadebc1a869d6b6715d72c31f76b708b52ac1247d82a3f2f3e63f75d0cfd86fd21ff81fe02caea1c917bb6362c6731bebd53772f7ba4d5f27ce70e2aa5d13771703de203f9c1e40e7f9f7ff5ef20d877e2235ea7cfee92ff28f82e113971fde67bf363766e018c1003ab2e13015888c6f50e50d421443cb3d4e68ccb19b5eb4637220bf79ff9d5ff655ecbb510876842dd3faf2ad69a5969722eb7c99e5e9695d01f2401559e26929c00e4dc6255557ab91ca190917f3992aa9e27c6185c1eca41643df7e3d35de983769\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1259392450\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"10\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_473046483967\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"472344473571\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f54e3470ff40bc441c0fd2842bbed424eb8a5ee736c5513afd344d303aae2902704aa59140303ec68ad17e882ee0e821300a0291f1199019b55ccaa31c317941ff14de187acdee287bcfffcd652864c221d2b3c9e6973c6f956cd1e4408247c08490c8e59c80644cbc2ca008af5fff1ea54c9785c4cb6595b112ec72342650d72abc6b8c2ca2909cc9da919f37edb6a949d2bf5a18a49617ebc0f0d72c3d863fcccc6877bf26d7efdc92c085ba3298a1614c0eae12f974efa7587507f833054b4b254b9ae9ffaecf928ca0bc1c75cc71fc4d0a10015a52453b85ebeb68b4cb175bccd07f61b691a855f5acc948fa7a5c15aa123988d4a48eb99b34cc6e207403d4a838f3b6be1dba07cbf94c9c5a887a6ba5aed915c8f96d469caf45e4c98a955a01c2a86615c195ebca5f5472a59caa3560a19709294c3aaf212856e94a6f6952d35c98616f0c7abc3288a079289d3a290224c8e368f1a5d4e038e842608ce2384f7b715090e3d22f2e7844c7c3fd8707e1122addcc7395ede4cf45435b0dba7\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_472344473571\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"472344473567\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74fbbd152cecfcf7f0d6b5b59907ed188a7c26e26d104b3dc8394009bb2dde27038c826cc21ad9e2fefe48f30712d4dfe6d9ec40b7da882da6c032ce1c2ba95b9a54a39f6f5bffb6498b82e596ea8e6f3298c00499a09b4a782f8cf04d85bd532484ccd546472b94fb742f8a775bed22c6b147b94782fcfd839198dccf919792a32391e1e67bc49ff266039ce0eaab03f0920f686b7d5354c188bf09e24b37b57c7e318075d70530328554530b24472d129902eeff5f79f9cc8315b413ad46aefcd2421ea232d01eb83b0db6062eada4b6c44884b3c3dc330d91bb94664ae097236ffc91c3f5ce41feed4f41471c1ef3dcd937d8984c05635799a7fbe69af2c3c2ec34dd83839956be7be838a89b472b089a79ab3a85b407974b3fd5de874064faed1078de39fd899d3d2fd4809ab5153c632fca2e9373709b5f51e6c05ce2e2eb0049cdcf8060433372c22e3e31c369f0376b66f589903a7e4b4920712e7c9b7b59a58f4d25ed70ce82fe30022cc2c043538fd7b4fe8f19d7c654aae8eb61000eb\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_472344473567\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"472344473563\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f74c22b6b23f8974ff5b25d7ffbe2865cea6e484d35bf1df2dcb603fd81e9302edb6c90919c954ae3a3df7e52d4a710c7779acc691adbaf66aeab5ae2fdcf866584c0a3e6e82fad31ab25352e7aa03135861472608fd9a7c1a6ad3cd789e2cf86727c6fd2780739af549917a67758c57e1226b2b6272a711c4a3c0d4de8c3d19b75d6c43817dcd2166afd148108222d17ab370e759ca05e50d13027dd9de95ebf00a51731c21a23ce1e6b62207eca43f5e29b34320f9a6b720ddd7c6dbbc7ce6c370308d9bc9e76a29b55f7a4beaa5604abc2b9d0a36683b05fa91ccdfb93c1a648f4a13b4d349c9a7a7acc2bfae102bb31954f719b698d22e0e5cf7db4e8e7d2548626bd0f71dde3f5b783639489467337368341243c8a6ea7ef47109ca22ce45ba61dc243cc04f2cfceb9b79c40c27201fb1410886e0f52c6754e97d8244e811434b954339d0d4c0251318e869877e0fc2259112db7856b43107213cbd9e54d1e95481f569bd62431b004e0b6b7d272465c5b0165f0c0a0d5af2e41ece1bdb5\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_472344473563\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"472344473559\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f550bc3b9c1e3bc141da5bfe24795e979131efd8afad6363abc83b1d5dae242ddbc11892ad459e601f0166f1f5dabf3667ba08dcbda7dae60683ff97c6b38dd14626e6cfea12668ffe9a55a1af745a0ca7b1fbf8fd8ae927116d1d9b5d846c7e15c183863e77ed363f5815a05f4f4dd4deec6c57145107b4947d57fb444c9d4343c66f5dc03351fc16afff90a57f09b6499e2b12c494a60239810726c8a5805f620bedd99bf70a45a6b45b2406a2d54c0235d4bcca5c48a6a11940fcdb4fed476b37034ef984c88f5f1cf61bf292d83796689a1a34196f7771c1794c2fb47ab593e0c6773afa5f0fef86a11eb831d548a0870faa3447896f380e3c99d3e477067cc8574187f2864e073b2579ca32fd30c27981ea372e1d2a9790a3f4be2843acf06e61f165abd0b696a4a3e9ada4225deb0bd0bf5850bdab77668c54ed852c4348dfdc7e326537228829723e1d66b87c4b77bbb0e01e3c49a73674a50c016468495e34c748385eb8e0768aca3ca24260afcbffd87f9ab4a7da66700f446ebee97\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_472344473559\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"472344473555\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f901c1b55a0bbcc344d1d23b95a0f29dd45e6eec6c3ec77937937404cc402f84eecd498c0905606eff12f6b1900c86cc1a48b35e0a1792062c2e827926ba7e73e48e7217e7c296adc587b9b1188c1c4394ff87faf3686860b81ec4f5222e7f22f7ed1e19adb4a0e8a8c4a720f9d09d5a6d7378694f1ba29e18ff3661d47be01fcc61575ca9abe403ffcae74857039b40b055dfcd71a9e0825f0de03acbdb55d0f0fdd70c694fdfd5f2403a27c52c56a0d819e3bbfcaafcba1010a5e2e4a9f9ad3cc5a119595e0ae925b697d77beb04c32d1719666415e341b42782368a5a0d66f02b97eedd519f431d2065e9665638d55f16eff93de4e5a7a94f570e8b4e0bb652feadee45a5fe8d7dae8d355a58a3990c776f336b625a1da17dada8b0be5c14b12f53e55e446dadbb766097c71c67fe5d752383190c16c12aaee95ba59ac194a739c31312229ad6ab17778b0c702ec71ae991d4fa20fda62e2676de8d269093864c17b2d51cd9799b313d7b868d312760d002ca92c1a7c6c259358b00e5f53e7\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_472344473555\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"471709450154\",\n" +
                "            \"couponLimitDesc\": \"仅可购买京品加油部分油站商品\",\n" +
                "            \"couponName\": \"仅可购买京品加油部分油站商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"10\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74ffdcc2da7eb4e539cd9b98f1af46b60635749b6c9366a33d2e1852dc25f0e7b5b06ef9af0db4317dd21026a8449cd9b154e08450c33a85d4b47b726a804d73c6147a4225b246b0759508818f0f18c8e5af613cc0619484616874b485cf9cc5dd52b883e7f3ac925f3588cf83d687306bcb2b39074f4c8fd66010dfa18d5d4165cad59f5a661fa7299ef1ebbe5524fea3d70cac031f048ef2d5e9de9538992773453dea28341e4bdba3b99e62e4ddae9b71e74c7390d33fdf3b2d5472f5d5fc850f544245f6ed1c28e8f2c48944bfc9f185fa8f7696c5ce1731d426c4734eb61d4b7ca803a9dc432ddbf88458c4cd3b5de08bad68e9c3478ef1b065d148268c313d61678aa3b80e410d195d4f0ba0ef28bd365606f98dad2673470d7f6fd2b0eff0d1643c007f06e5dccd7354396e5b613a4630997c899dd69ee4695c7fe4238724addc8b78613c1e36a3ae321c0e2cfdfd2d31067fff6739fce9bba2ca202058562091b69a961539207c70484184dfa8ea8e1bd802afd8146ae00be4abc348ccfe8551dbf4ae9fed800dce243ccef24cfe3a913dd1e4e51f691b955e8784ab756f452a2a46f397ab7663db81840c700b7\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1182821382\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"100\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_471709450154\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2026-01-01\",\n" +
                "            \"couponId\": \"471709439750\",\n" +
                "            \"couponLimitDesc\": \"仅可购买京品加油部分油站商品\",\n" +
                "            \"couponName\": \"仅可购买京品加油部分油站商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"10\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f25eb0c5da6192b59bec6835c65a1ce8c40585424a97ab5c4fe148d2acab5af4f2573eda4b76e5a9987b33f7b0ce96e7862ba06f584a8ff9cd4bd1deb00b12890baef1ba92b1698ae4dee562228840074a2f3f765557fcc1c29d468bf4d72cc9b587219fee574efc6319661392271b951ac88a633fd49327919f1f3388d86566e3bedee12165d2b23146df8630c62cc99c7383243fd70bfabdd3b83cd9f9a57988e4f819d21c93a1cdcd39b953704b042d833e68fd43958e68699e5ed2e3d908241441506b53aa9f1aec4de988e1596c0c0ffbc8de5fba652ee762a0511d8be7c2406187f614a8a8300302e79578c67a8626ec997c956c4d3534db5009ab3ecc4848eeef87d83bbca49dd58063575aedd5b9568e702e605d69ce14500b7c307479e8530f6348bc719024fb433c43e58d7563e1d0676006eb73067570447cc69e9080ac42cd0bd16179b551bcd18d2801e5719075c2881f1315c0bfdaa5798b9722789380224c463a0c6a948d9e6037a6c21399646857ebd8d7d7c80803715be089217c7245b346608fbc2e1e7c8c92556576f63d068a917bf6a44d8194c1386886348a8e04de61f512c723b7d5de74dea\",\n" +
                "            \"endTimeString\": \"2026-01-31\",\n" +
                "            \"jdCouponBatchId\": \"1180108715\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"100\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_471709439750\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-03\",\n" +
                "            \"couponId\": \"470553601467\",\n" +
                "            \"couponLimitDesc\": \"CRD克徕帝官方旗舰店\",\n" +
                "            \"couponName\": \"CRD克徕帝官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"200\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74fe37097e518bdd8ad543561d048a6f14385a3074f24ba1cc0424378372522a570b3f5e4d800fdb5cb3b9a274a2095efd50d71d13eee701f19d6fbf22de011d63aade727b0efab964fc7f9d3f1ec633ca9781dad4f95185b3b669616eeedfe7d69b88789419e1717fb101b3d3304897309aca48338de795ac934dcb42b04d0417b02b6309012ae409690961f36750590de6fdc0e16e94f74b450eb3c7ad5673bcc806505e3002279a8574b85c85b382b15187429cc7308f710938e369ff2c37c598eb7df01f70a65869becc64869c4fb41cacd6ffa9644ff4337325503d507f0fb75b50d9eb208ddd9f45f5ca5959edf53014a31fffbfb7d611dea5fe40d1d2f20d3a94dead2d53fe5eadb71158c70abbd058302507b62c508d5fa2574aeba47aa6776496b02056ad280717d1b004bae7272bbc3a9bb90c01bd21b5665909872e5d02d5240217b99a2c9f9860b06ab1f8a0d6aaa81a962765f208e2db22bb96dd0617c35a6b11b71dd3ce49d9d669ce4f70bdbb707f75b64387631b007db3048180bd85f1a3ff54986038d6d312ca59dfa\",\n" +
                "            \"endTimeString\": \"2025-09-19\",\n" +
                "            \"jdCouponBatchId\": \"1332195727\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"300\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_470553601467\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-03\",\n" +
                "            \"couponId\": \"470553601463\",\n" +
                "            \"couponLimitDesc\": \"CRD克徕帝官方旗舰店\",\n" +
                "            \"couponName\": \"CRD克徕帝官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"200\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f6b63f5469828d9dc027fe89dbfdb47845507b79ef9cc87d44412c537c02035705607ee6fb925f16012d375a23e5d665a9232b5e4df88a0f4943997f4a092294c56848ec8e7773cc636f892864123c1669af970e21f367c5548e2591411a2ad1bc3fa458961e6077f0051a225d75bd2f928b6f717eb0a6da7f336170be1d10d9a1689fc090635f9949ebef8dabe83e614fddf79049a720ef9368880bdaf8a5f702e455f5ded3eb339a5e5246f7a5cbfa367096321c582d60a3775685390eb0f57f0abc6965dd116364f57253c2943b502b6766cef0181f5a5bdd4c1658ebb6a1d4b82bc369eb22c6ed175d8854e82ecd8fc0d5eb2b799fd7ea9a6415f683748355a7074c6df29091ab03ee8e1d75c67e8e4cdb83103b484237fa77963b5bf316e5a86e1298d235aa2bb0c50db1dd82340d5669ef8fc177800df15a72d8b78b807a3b4fe5f7232a7b9fa5e004ec7fac23582cacdac3cd6531cf37ff166c0221d79365d82a93b847dd9e58683dc63b2a1039b70bab7d57e3a59114fdc6b94f3bce09f0ff156402c525cf437947342de663a\",\n" +
                "            \"endTimeString\": \"2025-09-19\",\n" +
                "            \"jdCouponBatchId\": \"1332195727\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"300\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_470553601463\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-03\",\n" +
                "            \"couponId\": \"470553601459\",\n" +
                "            \"couponLimitDesc\": \"CRD克徕帝官方旗舰店\",\n" +
                "            \"couponName\": \"CRD克徕帝官方旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"200\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f05992049f2a55c1351e2983cf7e20b1e956ca9b0164b4a22f9daca241aadfcaa22cc595b85c4d8b45f1f0030b191171045acc0fd645f061930d225c59478d32cdee581390120a00cda6c81a40c8b66643df962ecc92b20b68159d1436de0ae5ecff3ca696b96d437f5b4758beb016519746a18fb3dfce8470a36116cda4312da216d2a086dc8847ee7d65c8ea253c77efc5e7b9d882fc43e760b123c55437c44846ef2ae67962d7078880985d047a7f92f0840754f409b71bbfc921ad7ede16950ee430f9afee33b8640e81999602381d93cdec70ebd0f93564bb9f76786077a7e7c74b10b98ce99701480708a90804d7ce94316282e11ce2beeaa21adc50ae2639e6ff563b631c949664910449c6c63e618b72e67dca26cdfba9ecba487f7a1c67311fec4d15e04748fc9bbf41eb9b8cdb9e65ca4c7b67b1ce487087bd7e6192c70c7f46e7e35de113fe37b657ee3c5f6b470281891106ba4f62e1b0929d66996357c18338e751ab8bf5053633c662c68f795d030eb9294d903a909828e6fe618399ac7e6094fe8c7503fd3eb5a41d2\",\n" +
                "            \"endTimeString\": \"2025-09-19\",\n" +
                "            \"jdCouponBatchId\": \"1332195727\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"300\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_470553601459\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-04\",\n" +
                "            \"couponId\": \"470553217215\",\n" +
                "            \"couponLimitDesc\": \"汤臣倍健营养品旗舰店\",\n" +
                "            \"couponName\": \"汤臣倍健营养品旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"20\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f550a60e7184dea8d96a4d898d919ce8302f4b1ea0af68c39253624aedc243e1630f8bcafdffe96bccec7f1fd7574596ba58bd5d4d9e2975c73fef582faee8a172d6939398111458e629d69a94de422ac21c543149f94473d39852905b6e16cd38650034bd2cef776c6fe9400bb7c62e56e569e2de276ef168a49d545e606c26a1f9c7a6f6101136b5666a46d6f0e0f1c982869aba36c0280075fafafe3b23b20ac9fb2a094e98f40715aa8bc3c000d969665572132ea3cb3fbc35a55ecadc2036dd81d8a75e0fc4721dc94a232aa7fe5e69ad5e9c6e1fee75171551c5b439ac595f4f1790818bdef69cc958aa7e8200c6115fb3f460e48da73c3570b993f6992156be71cd96ba33518720d054354cdb654c2b39afaef0b5bb5d52a6734a631b4341e01696c3e0b8e636139fc257b9c70d4b7d6ca1917b222839ea8465f444f4ad1a27062903905a1b471a256d53ef4fee65979316cefc0d61c726cc08d00bfe8bb70f880960d667739f682d4ca8b95ae33cb4dd301fc2aa6fa5709ec1c8dbdc2d27cd3ea154f79347bfd9bd4b895a8a6\",\n" +
                "            \"endTimeString\": \"2025-10-04\",\n" +
                "            \"jdCouponBatchId\": \"1301567203\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"199\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_470553217215\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-31\",\n" +
                "            \"couponId\": \"468648379879\",\n" +
                "            \"couponLimitDesc\": \"京联通达旗舰店\",\n" +
                "            \"couponName\": \"京联通达旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"10\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74fcb5e3ab8d76450f6dad35172e3ecb598779c774f37da6352c4b94384a13c2972e6a69a6d30f253b428f660d99a6364ffd8fa3367b78de693aab24d9ef5e4258524d588113ef8c628c87db4d96dabdf93377d5805a21d40b5ae3fbf4904e19a236b283ab5ebc66899a95fafee34ffa91ff084324da7a9b5f533d39c3e9bd7e94dc265b805e493383665d22faea69d266ce2bccf8ede3423b2ea071b78e242955b82cf73f52c06cec3437350cfd1b8e6783e3f637a7b233ce7d61a6e70ebdaac7c9c1aaf4a51d65d3225a8a98add463e9bf88de1f4cf19ce3b93bf47e49266849a3e5221836616c7657118d3a1a802ac0b64aed8c79c7c5a250d3b4fa2a75e63d06fdecb36c060007f53d2bbdb934706a8340d57430dda134bc9362e85bbd8a3010ef19afa5f5c644c98c48816cb3ccb1eee748c3734521525c5d81a913bdde1e248fa92e1f50f1478eccfcd4e3397dbe49bfa6a8975a6e28d65075331fc36e651a97380220016f50819434b92e2e436e4817f7d7ad9e02f3e6aaabbc29b139935\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1263488734\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"100\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_468648379879\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-24\",\n" +
                "            \"couponId\": \"463351255379\",\n" +
                "            \"couponLimitDesc\": \"仅可购买海尔洗衣机部分商品\",\n" +
                "            \"couponName\": \"仅可购买海尔洗衣机部分商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"300\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f5ffb4d7151b701bc7220d5698a384c9fcbef29f2e46b1a5cc253da1aaee893e802146dd8f9b0f6bfcbb153cf5c82768451084ede835fdb208df86694a447f81a6f2a6346033adfc71b186d699111e924ae18d0f2224a0ff22173ef2f0c2aeabd9fd0c64fa7cbb696550884335f577d63679bf0297485e387a1066fd4ea52acbaf3a02439661010581961400131af58974d5746ddf231776e4aa46a496cc72bed23b2e4baf731ca29207d502ae8292ec02bc9a2849c44796fdaf646f2645f86d5b3caa1a9bd44a12ffe5cbfecc7d0a9ddeec24fc365235913baede2a419c3af38b127351fc9a2c52f107777009681451d8e9143f7c28f5c13f8e688a1648dc667f84dd40c39c44956f65a485fbdc1ac0deda9b7f15cbc9b7b659bdff5006c8f45d4e81ed18d24e85c9de3b0bed369d420694bb60b8ba184e81a6d233ce79b03be6b419eac673817b1ef9fee04d133b350c93b0084c3401ffb4b4d5b8a316d6ad4fa7e7a5aebea5df63d9f15b957de1bba32e6c4f98ad38ac934420e2ad95af9a55f150cf9a8be4a8e14387e806ffc15d98a75ce9b8e23792231b5368e1968b4cc\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1235775282\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"2000\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_463351255379\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-20\",\n" +
                "            \"couponId\": \"462929287215\",\n" +
                "            \"couponLimitDesc\": \"仅可购买福临门营养家商品\",\n" +
                "            \"couponName\": \"仅可购买福临门营养家商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"30\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74fc37b0baaf8a381948e95500a6c92f69896192faae62cde93e0ea9ec206fe7db34470054ba7053e56e8fe3edbedf2badff9f7d7011609ca0ba10ce09cb5556be10741e8816fe3369d6815ea7aea7f2d50b343ada5f9565e8807251e7c9d5a4677c55cc314c9c77cbc09862a31b1ef7033af7d3e617034df122fda44d786226b965a9890cd88eb71cb5edf30415ea51c8ae2efcf84f113c307c3d84c80900c5e661f1e258973c8d17c3bcfea6d2937ea683ae9827e1f046120b0ff0415c5af3e9474a8c701d54a711ef7400cab132eda7e6157a5970d403b29827146c0e629d3ef497a48d83b502ee9b18a60d6ecd78bc39c0503c4096ec6623437b87890baaad759379d33a5d53a61cf7fbf56c4deb4aa2911e5e6d95c1bd867a9307a184910e94a313b7f874b9c4998f0d52203a120cfbcc467f20d9a71ea0343aa19da396338d674e5dd6903619ad43757ece9611b27dbc512da40770a3fe879892c0beb937b7c2df5e16ea5f3fc5af8ba67a4655d0acc4048ae3b5ae464e61716fe4769b336693760cb8fcb1d0b78d2745c556fdf3b24a334a65a072341b56fb6a2e1b613f7\",\n" +
                "            \"endTimeString\": \"2025-09-19\",\n" +
                "            \"jdCouponBatchId\": \"1073854324\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"100\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_462929287215\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-20\",\n" +
                "            \"couponId\": \"462929273043\",\n" +
                "            \"couponLimitDesc\": \"仅可购买福临门小榨炒香花生油5L商品\",\n" +
                "            \"couponName\": \"仅可购买福临门小榨炒香花生油5L商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"23\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74fef2b18f4993bd4e4f5e7f855b0740f4773a86b6d1392d2588dcb3561de7906175a9b84db9cfaa87293ae7ba9cc882c84841ac210d558a227e336f510837a8d7e374647d5681c294aac4129f801e0b0f5f7cb95bbf877b496c6fe84d3fdf38b38a8a0a67083fcec4208f59ddf010802b509132343ad489013787dc5d9ba6911eae2a006b610c568214ee67e0c3717496e568701cde46e7bdbc54d5990082cfeff5bc7b50c0f88db6d2a0c46357107cc828f89ca1e9f10d6fc89e8c99f2d78deac6a263bef01d15cb3cdf6db987fda590e7e901d7c3b17b0c1031cc73c43302dde0f69ec3f09144d934e45cd1e729fa1c9d83878130023cc014de2125dfcba67abb2fbfcf9496521ea6f5c6bb381ca43a8159293373cd15ce499855575f1ca43c25fd15ba8b345cdc7788bb2f5264a22581f0412ca5b5cf245f6b48520c144a85608dfa6c3aebd0a5d34682becc1caceece065b0376bb77c1f52e9d414d307b967060df06c22d5dde3679e451a90760db9c322f2f3fea19bf7f34cc848cb0e92af9581ec7b19133c6ac9c7cb210727fa889d96c0c729bcb5432572dbd1d3214145ff9b30ea1a0ccc275be521b05b3439f325829fb224bb4ba7c501925b2c0b5991\",\n" +
                "            \"endTimeString\": \"2025-09-19\",\n" +
                "            \"jdCouponBatchId\": \"1073494352\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"100\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_462929273043\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"462929031039\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f89e26d7a211a77126ab4dfa5c6ea94ef54f00b365894408e473d1d8f854d6e967390abeedc1e616f151d11129146e27c9dd32698861c1b411ea3db3049c12b94740eeb630a5987cdc75e33ebe2b5251193d12fde38ff5290fa40cacfe6dd43309dd6c04d76a75d03bc33d2493f2d6d45416bc32428c6d828d82d645a2d24ed858fa52e2989d16ea2fe464cdb10d2c4b9613925a655a5d189c8f258c9e4548aa3cbcb1ed7a7600ade4c68f0eba505e1d7ca621d1e955d803068ead0f6f012b777a348f8b7ef63b710884c3d03a243da29e00ba4431fe2c33adc4b40218477d29668f49d8e53029da8ded1022dce47998a5d48bae4e258a73b1a04015ee9600bc69c33ca4172a0650c7eec8b30dc954d52b7e87919414b0f1c7176dfa998db4abc1ccc256efdbc0a7f8ac897934964899eabde8580be0aba204fb15ac225a0b80882e265cf6fa4e147b017899fb1ad3ac11d437c32156e31b565b6d3198464b724a1326ef4c1f69774829447db66ec4c9f8a18c05e7398ea2be2b9cdedc2d27619\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_462929031039\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"462929031035\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74fb7277b2a4cbb8ea73d328205904d2aef3daf5f9ab5851dbc4876282e8416e016620d640b7edb6259a97cc7b01d542c30e1206df001a9af2160889705e0402b147f017e70f4071b2f0513fd9b3b95fd40591983b2b959d66a84d219a5b47fb6be95b275fe7a20868981fd01754bc834fc26f5b990ca4ef6639361aba3539cf125db592a36dd30b00ff1bbbd8c31ab927a9c568c04f8d4f2b0db771011e480a57e9fefd6da6eddcfefaf632c4060a6319a028243d39094640a83ecb99b58ee29cd292256b78851e26412107ed7e13aa58315768ede9479c154642be692c823df236d5f280e6f60215648a45d94d746d8b44a6ae925553b345551934fa06c716e10beb6a0271513a8c4f54442cb6495ce84fdc902fc13d00783d2d8eaa6fd5391a0a88a087ad41c864ee140dd9fd6c0e9ebb9681d4c57f06caf710b308bdad3582883d08c221883977a9ef51a40fc109ef6d92f9fcc3a7bbc7ded16e510577040e14607118561fe91dac080982e69f17afff917a5234ee9f2cb428162a6dc1bb9fe\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_462929031035\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"462929031031\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f52dedc5461134c402c0f451289d7cd8b8b2c58caabbca60e83def18dec544947bdf603df223153fa5c6de0827deca2451c9cafd2456a09f664228b42561cb69d69d76c94c3c6ff96e3d261101c4bccd6e9f482f54894ed963f78e056b259ebadbaa66037813725030780209321fe75123a868db0f27ae7fb2548ad69bbf7c0de878a167ead259961eea643d25fffc5bcce4a2e01ef74359a6ee8f26819c747286acddccbf1b3c69aac98c7d7dc82c2274c16fdd4ecccfd7ec811197a6aa42f364f666aed3af1f247111b43c00f4c6f2028a39ebd750b301d012536c5533887e92df447ac6d7adba06163856c9d4189afaa8c99a5a56a271c08e76959cdb580164c12487964695c813a8703ee50279877148fb499e3c566dc17009107ac9b1770d5f4add1aec397f6f029e2ea2e1b44028fee0f465fbd11f27fa53260610e8d10c49fc0bad884642ebec1264facd98e06366a14aec065a3198f86af7ebb7e8fc365ecfae6f7af88ee0942783863b5ced27abcd6bc6b8f39d382d2582b4e19404a\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_462929031031\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"462929031027\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74fe52d8470e22cad3528d1bde6d3e59614b0088943ee10edf74fb521432f1967be450eb2fbd552a0f02e39ce22c7c732ed103e58fc6a37537daaf6df3680d2b0a9a1b672b0b1a60ba67da50658f742b54f75908f21451d442a3065cc63663496e407416fa545823a8f7e5554b618a35004588e07854a2e283c8efc0c1023f8b72cac3a8d8b1d951e276e0fddb131d04a385d4bef45fd3fcd3b1ccdf84313edaad97b7bb700a914c9f0ac8a8c2810338f2db8065117826dc9a040527be5c01d2dd56a1f8aa9510a137a1f88e9f2b82064e0dab3d6901c9601b45834a5d53f69583c88a30543563e3f4da345f507353d486909e77f00726cb6c7ee6846bd934a396811f4f4aecebbc6967ffd27befa398a1ff595194ac43a19ea42dc14ec4df7a103c7e629a241b735a4644c2ae4972dd9f4cd94b35bf2a68ca16c28b6024db7972e73d72d1fea6b9ffd92a89cecef45a1eb965a85a2cfbdfcd7e12895ad989e1c62143b5623d0a77ae5d6377cd3e77d3e6fc9fc25cf8c68278597e64bc8a4a362aa\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_462929031027\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"462929031023\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74ff246017d5992df77c28a701e07004ae6bd4cca62e55915a760f7eb1db9ada0abe86384e85bcbb5badb80539317a6d64278bd5eede49130aecf73c99f91fa47e0397e9bd016bcb8c3dff03230f6fc2082e1aa154f51a11c5896b50eb5a5c053a1c579d2124ce6f24d2789107d2be6ce6a8c1105351923f7f55496169168e5d46ce870548e5b5d4861aca29e2d5b1ee18168d1dd9bc398a66ce7c9f3594d4e308f885efcdca6aa0547313e20f23bd1d455ba58343dc447a45dd78f2c716c1011d57caeb9801f231f634ae21aa0cecc043ed4e1bee6772fd491f7cfafff0e73634c4214a5f2eaf98e2a83de1de3226258e2d3454e56a6bd0e01f9f640536b133fd09c2524735713e9a18892d6083966d33ed83feeb3593753bf601abd23f970d35a67094afdf2c29161ebca35b637e0c1a5fc01177c319ed8c1acd8c9c2aadb9504bbfdc6b1116e01e6bced0457a6ea59816c4b4ebece7ebc0eaab28344d4f9f64a7d9b13222f15b3ddf9ac5019496896c7860eecaee42e290442abf3d240f14217\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_462929031023\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-22\",\n" +
                "            \"couponId\": \"462919611179\",\n" +
                "            \"couponLimitDesc\": \"仅可购买小天鹅洗衣机部分商品\",\n" +
                "            \"couponName\": \"仅可购买小天鹅洗衣机部分商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"200\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74fba49b3e0d4552fe0c2cb7ca28d04edbdcacf6b6625bf09ef86fb64d7d03a74899fd4761c4b0772c0e691c14c30adca860281f57cd0ef93a2126d74547106c1a06db2717014ec8c95204f6251c834d8dafe258fb07d68bac078066bb926227fc7f287ed9d21436bed0fe09ea21b3a004ac22d4237a055f6684ace80a64450fa577f395649c8480abedabe6148edd93406ee9563bf607174068755c634cbd3ee4cdcc1de3e2fe59690ff72afc0d9be13ff79bf738779fa6f9ae1c9d75629777e8b95f5756951ea29d046ebfdc87c817d58fe6264dff10c519b77bed32f6013055be6903ac285dc3293e5e75eb2958a6dc6ff8d96d39f20cd15eb0fa7f72384218359abc918409f5da56327d18f3ff4bae1679c095521691fead6bdc0af03335bf4be66c4ee24c9e81a2a606054d90bfe9e66fb736d1527d47ff0bcebb1445206373d27ef4190b9c414e603eced58f454e5db21096a936a216a9857b375b3ccc6c297177129cbf48efb4a62a5e976c67dc1cfbd68634952ede6e122b3cfa08bda555aad0fb511039ad0869c623ed9e19eb43885503a7c8c740a62ca29965dd1d26ea1e28f9b457d63af51fbbcc538e88fcd\",\n" +
                "            \"endTimeString\": \"2025-09-21\",\n" +
                "            \"jdCouponBatchId\": \"1238900398\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"1000\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_462919611179\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-16\",\n" +
                "            \"couponId\": \"461823000311\",\n" +
                "            \"couponLimitDesc\": \"仅可购买部分自营手机商品\",\n" +
                "            \"couponName\": \"仅可购买部分自营手机商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"5\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f16501c60513b43029e5870f58b7a414042199ffe2d915ccb19291bb60d47f31bfda06546d8043b05b498973c68f891dcdf1d640247dcfab2cda4b64d82f07378afe012d37d9b7babe583ef97c0186c75cb01212e45c97364fb7cdeb03c3de16aa465775b085f32f4a86be0d5060c3640837f690187e4abdba319654379bb7659dd25e9b7939e4bc267c57eb889827a463fba7a1c539d8124dc0797024fe2e85d52ee3800c21eb95fe60efc96df637cfdd3edaa86132db6ddbbbc40c9e2ec3849ecd4a34cdad7dfa84d0ce3b1ff9d2c020a57ce90279519d7c855182fedfa7f1b99eb6d71272ec2204635a41f6936223d598037e1c62b7ca041058323d5aa54e12022fb6397cbecf092d7ed7988cb9c15ab599b8e6d0605e1200aa5188c8796263d0d9e0f72f9f7b5f097d0b570e9cdd5c0cfa76c35d8b47e51ee1128a3aca0f64d547031cc36ab6c80bdc9fcfe043dc426d1472f849af331a30d7d3170c112695143ad0552a00de82eef8c4c2d950df90ac4b36617529072ee552ef06896b301818dc97ff4ca096b1e277d68518eef2a40a47ff371bc21e30d46c915b0117942\",\n" +
                "            \"endTimeString\": \"2025-09-15\",\n" +
                "            \"jdCouponBatchId\": \"1064193152\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"10\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_461823000311\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"461785262959\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f3ca9830a02dc5c10c9a06281334ee09f6ccff4bd2248f82118ef1bcb5b626923a9d244ce413acefd5ba58f3a260e4e00818927598da809bc2a9117ff9e3c063b88da86c4f4f59beb7ca0db18bc595cd0dbca7c2da7793ab09506be2d0e632fbbeb3567874b03e3d4a43f64dc49bf19c36ba476fb9c84fe8c46ef0c84c9a8265a631ea45637e5b465f423c158e48eb8e928c49ed2fb3b60d6c8defa91552b1279b98c6f5a24f41160983ff9037fc08c88315fa382b810d66685390ed974bcf15dece0494698dd403a8d62ad6af832b83e980efeafff42be335ec95e971424b92ede0f358fadac91fda7a5964f03ed0590f008ac52ecee57c5c8772fae8f09992421e25f3c8a13d05d7afdce23a0ba29526867b24bf8331ef7f026e996924e4cd0e9ff58140c506be89eb82e0f53d6eef5fd4cf21e4041a477a85432200517481f505521b80eccfca5603f68288af34ad147ce160906145f65a03314259ba4da48d235977bc127986fcfbb0eb0bf229b73af6135146a70ca27c6294855417d9af9\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_461785262959\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"461785262955\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74fdc4e8a14746fa275f27e2f09e2b2d934b28402dac9f354453982976e84723c14c4645fcdd4ce5fd4d47a5a2e5821c89093f25f82e7b4614cdd998dd8a86f19264aa0747cf84c96383adb5bd503f867ffc5db99e27dbe804d5441514b692885b3ceb42b68bf9087e48cc77c9427e2ece2776cbe466f7da72de5746b046e5169300b895a4da884d0dfdd20519a99547aea2b0c957ee5687c5acae2df6ba4680d9af5d98790e6f282d4b7c7e717b386cd9ee3760fc1373ddb8a37198eeba4f4161a7d15481e32701f19d838219e754e50e49432c03507420740309dc723d9963463974f1d65c7d87e57f7e37c2e021435806d2952a02aa77ddb0f0b644ffa472ec69ec39713ca3002ee70e8f06d3b80b650602e7de17e0ca292679da16ae1dbb88437075ba494d9c4d465227a312d2e3bf8de1e4e63cda2aca5656ad5383b0a4a9824aa7b9f17303bc4b54a8cd9aed21ca67710459b1b02ea11a61f3f37b9b841d09a10d73015730b36c0e480e969a8cfa533c0f02a3e56397341a525ed7eacb6e7\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_461785262955\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"461785262951\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74fc33e2e0bc5ebe52a7133605c633b5cf49d296a7b003ff3c55d4f27fea8df9217431e992219ab04f3c832746bc31c16d749507d9d0f724c3a124e61f13785afcb3539b59a2f194ffecff2d98fdf517f2e360d1eb6ac4fe7c94c8904076f67c2b47da2ce59e533ce20c7d33820f31b1fa025ccb93f82b3bf76a40a71aacccb06367d9a5658cbc35f57fb541911dff86b9f77aaa617ccf602bddfacd00ca2eb5fc787b862da6b31b547e56195522203003c047c3228198f84f7ac8b412c0adea6139eed5bb3fbe135b023c36fc9ddaf7bee5296ebb4dcbd9714339c1e9f475df2362698f7d17caf3f1194113f936fdc1d92174e36b209827e6e40c755d601473d3f510308f8affc94461cb27bdb7e897efcc2c2899c807ad7666ea8b95414d0b15886ef47a9ab4ca5a44a3138eae7b0b9fe1f0882e11dc26119c225dfa2c26cb9d33cd06f3912e19e05a5730fcc98bbe68afaf47fff3cc7183c7561f32136da981985943d7c68c884ae0d2c8fdea44f465e5acccb09df7201d7a2292becf2032371\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_461785262951\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"461785262947\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74fa7bad538db3d2c865bf30b730de94551899d7f5cce67f3d96839fe24f6bfed143d3d0f1ba2eb70ee7feaee9c6902490a7c1e0b958ecb5b8376c3e326100999687ceaac63f41e5a24c59e489d3a763f349289fc65600eb116a087f5a78d674b135c1deb6c5263fd9a367cbc765105622f5a2308b93788643ab98217ddffec6d7fb89dc1cf699593ca6a6b2abf67c4c6efd85da76884a4daf63c5133db0d32bdafc54a1df401706d827744fcadb8c829e033eb7ed0ade29edb4dab09a80f69e65c00ba3b21d9f31eecf61ec83bfaeec7944961df70bf87940c0177e1b8199eb33da7547e93d0e98b9a5a417496f6cf008b1d422fafc4433162b4a239daf5fceee6a9444b080410ce8675c37b998d40c066d927a58f7a41cd2095e722159f6f9d4158b016410a566e6a5d94de204bac8996a285e92c94d5dcd9785c3bf87fc22236b8a230e86ecbb0a007ffb5a2f64c47d3aafab794394ac5c21d41094938cf07711e116525336b5c3214fb3e7dc11fc35760a696a936cb174e9360e888cfd37e6d\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_461785262947\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"461785262943\",\n" +
                "            \"couponLimitDesc\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponName\": \"蒙牛牛奶旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"15\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f7a2144df88bc404091bc03cf0b05f2003cd08d0c2aae7feef513d1e76ceebe75e5d561b4c3dc1ac2671a1ee2c9d9d62a2625dd5ed14b43fb5025929bb41e2e93266aa569744d021b5f6e1e182e94b5c6cb9b66d4dc3ea3a481ebb208231512222d078c535162d6add2f801d79fd47efd32e6f3f208015ff42422dd5b24d8eda8dc73bd4521c7282c9b2a2809b5e11126b43805f25958ec6fda809fbbfd23623ef1653da0123c0d1127d75ef723f8bad993ebae9b2dd690522373acd44b182dbe98eff57597f61bc9658e03bc4946d3580ce6a3f0a8a7d2dfd10a374d4bdf9d173c5201d122b9ac19e7dad9081805978ba530684f10fcf177fd5c8362146bcd57a62aa9d600f65143b08c2c4521cca8daac184d4616b2e894527b146157a0ebd365ce9e6a3701dcdb471009340eda3360ec5bbf7693637416398b2ea1cc511612d6e4a169994f5be31c2ce9b26273b1bcaaece02fb9a1c08003351bfec6f944ff86aeba0109826b96f10f3a3177f6e27485f5f729c338ae611a53c3553a4c2052\",\n" +
                "            \"endTimeString\": \"2025-10-29\",\n" +
                "            \"jdCouponBatchId\": \"1268839955\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"30\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_461785262943\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-07-11\",\n" +
                "            \"couponId\": \"457848293375\",\n" +
                "            \"couponLimitDesc\": \"滴露旗舰店\",\n" +
                "            \"couponName\": \"滴露旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"5\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74feef444e8704e5d7b0b37b921422109a9b677afeefcffe782720f60efeec1bbb7988e0116c91fb8c1da5d30f21aec62eafc8aea8a056de9ec2babe0dcccabafbc89353a801ca6d0e4486856a222cfe7a4f9fc6d30bed14f24632ac01a687cbdd8f3423cda7ddb132fed6d9ea33ec702b7573d8566be0edb5fbf288d36f44f66ae14279806b748b8d04e47e84faaadcb6951750375337ec97af1d7e04882a766247c17f88b417ab2679d661213ed0242e74919f038af1e1f185e14fc8e32d3324391b5888aa247436c706d39d1e0378521ccec989da1bb5327a66dddbae2bb86562ec237bfd12124ac38851bd0a949382ad554b7e8529f5ef90a6dc7035dc4446cae70a826332e9feaaebcbd711e8de88ac179a367dada5ce56ca003939318b57ceb09c652426c3540473ad9e49e35923927a6438d6cd8f77bc208f00b0cea5af47e413a87e635ee6ac2c9526ca5c849ebefb11da11d95672d82579b131043261955838cf0261a30c42c36f2508aa9309f\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1212449158\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"60\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_457848293375\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-07-11\",\n" +
                "            \"couponId\": \"457848293371\",\n" +
                "            \"couponLimitDesc\": \"滴露旗舰店\",\n" +
                "            \"couponName\": \"滴露旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"5\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f9decc53efe5d21fe4ac8d956a39bfcd8e4323f35b8062db7b42b4c27910c7a7ea2459e22652388006f620e541f9e6e43a04e34ca8bdc7d46a685976a5ec6507b4c91b3e8f1f50f74c2d740112a8d45d853cd2beefb4b5f3121fb036d1b0fba09c73a9b310646779d4fd707adac2c9f4b0e455326bdb33d8d558055b42bb41ec43b04c4a48a1ecd2907bdd823cb526a5aa386e2e09ac389d1ac340f6b70312e8481d86b17c1eb1152bf7c33c184ec7ff63a93b80c537cafd2d8612ec04bf50224ac1718824078eafc68bd657fa9ddfa832c4b6555d3d07c7c587649a4fc13e335850f901ad9294c0db8ea572ab2479df7d3e997faf90704f0237a6dd38e0bb68ac1c1b94a41a1065056b6f247c9d22b8d5dfac302aa5d4ed109f75e2a808f27e4fba8e378edfa88c92cfa23732cb045150bead0293ab0531bd40aa0678e4f32af1cd1a250db7d2b58b16173f418f9569b4b0a0e8d14b5d3de8ae2eafb10c424129bfbbb3527aa43453648e7a7841e51dc\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1212449158\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"60\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_457848293371\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-07-11\",\n" +
                "            \"couponId\": \"457848293367\",\n" +
                "            \"couponLimitDesc\": \"滴露旗舰店\",\n" +
                "            \"couponName\": \"滴露旗舰店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"5\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74ff8500fad3986218f0731d3d3d3eb432fd6ec9a3f1ecdc49b6c6fe590703c11b17ef8cf77ab6602f0aefc146b43fc786b1399dfde04ebc4251bdef271a47038393669d63b3e692f31ed87ee200ab1ba3e2a2810c8bf703058c226a52e248e90d4e89be46a6e38359c47d20ff05115dc42214c3a4e98bd4e89d32f787ff292c2a08456712414d21bee4133acd2e59567ddda78c243aae1095dfe98839d46f8f6e34b990a9fefd0bd932499b0c06be7cc41632a144ff4aea2dc5c2b0fae4903fe38ea3720200fc0a8f777bb68e01e05f6405ae7a9f3d116c158780c59cffb83592927603dbdcb5725cf9f6c7acfffde29fb456369216142e9d970f0f557071b3f078cb6d56aa3cc39244f804ead295922531ab1b3c1504e98269a0ec18c88c1bb711c93e620a862052d6021c9d894e5b55c5f77914983111e9f937435aaf3b04f10d4e841bd30c59e73eed273be3fa28211b4238846317d199e31480c8065cee65237ad94e809b427db48bc4914c5f888b1\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1212449158\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"60\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_457848293367\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-07-27\",\n" +
                "            \"couponId\": \"449196645195\",\n" +
                "            \"couponLimitDesc\": \"亦创个护专营店\",\n" +
                "            \"couponName\": \"亦创个护专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"5\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f4f553180da2e94e3d8b8b2abfc7cd6a494033590fcf12f74d83f3a4100de6b507060fc136e3588e2d52d83ed0f2455cba33a88d7dde4d025027306a379cd28eec186cab66b66878c3eb895708ba480e06d0d0a3c8e866f6d60e4e0c9d83687a7d74aed01fed1bc2c266d51d909c90a61da2de6d4997db8168251cb087bd8d0d40a54ae84e76d16f86f03ae1650955dfd15bf41b29a6b61a01a24ed2119ea0075d26cc10ec70f100f6a80e603d3b07354cfd6015211c982c3692f1ae64dbaf22b830e267fee46edc8cc024802c1acb345e308e77fa35ae7bec78c09a74983fdc148a1785b9f81d01c5aa5871ea53e4d35d8fa18ec5fb99de5d6f3de4683a6e1273b87bc4e74e8abdd65aa9d7aa73876c420b78caed0e5e3d0f293f75b90200f2c1e793742b7f6013921fe3f51e8406ac331ea5995bb8acfbe0dbbda2bbef868e1ba3a9c15ac2a29da9b031a088f448884679173c4b0848f5a65ef9ef5e1ef9e3600fa36262e16a7ce703ae88b1a50f9819d557a03f183fad3185c44de643dd839\",\n" +
                "            \"endTimeString\": \"2025-10-24\",\n" +
                "            \"jdCouponBatchId\": \"1220525282\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"7\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_449196645195\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-07-26\",\n" +
                "            \"couponId\": \"448064740007\",\n" +
                "            \"couponLimitDesc\": \"尧先个护专营店\",\n" +
                "            \"couponName\": \"尧先个护专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"20\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74f405252dcc13e2b2afe2953c50c9b44551f48b2c91af01930d7e47ed81b67c75d97459b4e54f01195b10a815f2d13e38cc819b8d7f1a1b3c9b7a866795b59d1a18de105de0a758d21088b0171ea9f1846683da756c6ec7d6ba7062528b1e0667772e4047e339d5adfc637a9c7c59c44a301cec36b184295b398fc976cb93f3169141eb745635628c255de3b6aaebaa3ef68b03700a1e79e0568827144e5e21307b999b1b571673245b150d12c2e4f31a76b9225227e50ac7182843c5d6899e9ee7eeb819a08f5596d93c792dd45a4cb1476383600631963eca8b5b03d700bdb1015c0dd1b36ca55bf99eb9c522ec547bd8cb1159fdbdd5e3d86933d2ee1e2efa138bd79f9aa3aa12e3f17798c18ffc4cca60a3f87848fd5a951148bfab282596283ed48c9aa5b3204333b5d80384542554d93883c2a22623e4dc5e44a0ea9cb19fcc9e315ad42fd3052bb64e38ecc2da8cd61df28a9f1305fa4dab31c7470da6aac34a852951a5fa92466f1c94c4f37f43495e5e4c55a3eea9840eddf30ecae59\",\n" +
                "            \"endTimeString\": \"2025-10-18\",\n" +
                "            \"jdCouponBatchId\": \"1318318065\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"25\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_448064740007\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-06-30\",\n" +
                "            \"couponId\": \"443945870931\",\n" +
                "            \"couponLimitDesc\": \"亦创个护专营店\",\n" +
                "            \"couponName\": \"亦创个护专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"5\",\n" +
                "            \"encrypt\": \"b5ddc703de1c4bf1e27775cb8595b74fde759e99343f79b5ef1fff630d6734d881c699606ef13ecab87606ef55508fe95fb69e33fa23ecc5691e5b04f73f2146c534e0d948def3b1e9269c1a95831d67745b978b24e1a392f665f23d4bb9ee333a479c4ca2d831329f7cbd7fb4e1d94bbbcedd1aedb2fc2446a66d204142654f48ae523e1f36c4cd5cb33d90378e3f04fb6b5b4364fa25df0f020bc4865f6954c7a3af0cc883ab6c15a95c35bdd7f67b63e71ad97235075758b06366c7096e51b07d10706c8e1a494c8515f0075806314f1d4becc8648783c549e33e8bc358422b6828d8bb1f059127b5bd14aa370b090015228aa59ff7bd2deb177cb9b7fd331e5d8e81b116f546b815152a977144dd5eb500475319f6027cdcc30d35d524b60de8982a5aafd9930d313c07618fffbc424528c0ce400f020314e2a28b2024bfc73911614f5ec34381fc863df96a3b92f7c1097382c178b690424af1dbbf2e2c41a312e6548dfeb10da9c7922f20a5cb9122b2e8fa70af79373764920e67c59d731a27827b509e59b909714c24789d6b\",\n" +
                "            \"endTimeString\": \"2025-09-27\",\n" +
                "            \"jdCouponBatchId\": \"1299844725\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"7\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_443945870931\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-24\",\n" +
                "            \"couponId\": \"232769766924\",\n" +
                "            \"couponLimitDesc\": \"大有益个人护理专营店\",\n" +
                "            \"couponName\": \"大有益个人护理专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"4\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cf76bec5638d5f66071b4fcee4e5aefcbba0a54fca61273f10d941e6a1658f81129ec9e509990436e4eab2a5fb4a75e1f06ced19265132ab4958f4957bc4384269cf6190065ab263f6f0abdd36ec45a33360d59b2b993e42c52f5c6340cfcffa92e15297df8f49616502de598cddb5869b1087b7a9ce99f624071aed401b945e56d81f1fa7fe65d1343ba71212269a82cf65a92c9e497ce9f4678beb7426a060c144b0b75c67415178e9a0efa99a2b75220992a6d5ef8c46b648752da264b3d030cd73b5ed71c1d15135836c633f483fbcce8c9c6d5915fbaea09824f0537afa93677528d4d4ecced1a6d97e1da16946eaf5b58f336b7653bf4dbeb3090480f038b66de97b678262a99d9c294059162218007ddd7ac51eab2736b8af8f5bc70cc05c0e0e37cf3c8b0800225858dccbbec53225e7f627f7a0bdf15813350728f981f15f8dd849c5f7a8beff40e8eb6a7f46f0b56c4e5e606fd7bbbe6dadd8d8c8095316613241e807526cb8267cc41a5ef8a42b5a6707cfbc373124db13e0c78fded2af04020948d0dad36613a9a72c3708\",\n" +
                "            \"endTimeString\": \"2025-10-01\",\n" +
                "            \"jdCouponBatchId\": \"1079113464\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"5\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_232769766924\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-01\",\n" +
                "            \"couponId\": \"230567428096\",\n" +
                "            \"couponLimitDesc\": \"诚禾食品专营店\",\n" +
                "            \"couponName\": \"诚禾食品专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"11\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cf3c3c3486ad151b245ef921e41c2a20a4ef97c9de492476b8f516ce5f766553adef9e5f2e7e7729d85857a0b9cd528c11cf80c8dcd88564c240c7f7f4b3617e8ffc3bdb7f899856e425d94cdc858c333e5d6d8888fa9a8ad5e44ee58404fbb644c98bd92b7dff8c59721ffaaf731ff6b8660c803ff35dc6c30c9e7de1f9abce0175089feebe0bf559a59e4044a315e99d19ea6ea036f1fb9375587f2ea18097eaf78a9f790e4066d1d43bd6791421922a2fe87bdcb535bf105ab212a0d2440ca81ac53f01f662303f885db0229253f583c62bc432993bb9887b6ef283bc2c8c672fdcd5ad8062a669e09a8690fb9b5c2754c2b73dd929f1e026fb5dcdb2561b18bda3362affa00c1af9b7bc9f415d418aae06ab79ddb4256e2fbc1018e0e207161ea1d646176e9f660815d2934b8e4878025d1e57aad564acc3bf6b5af4d52f4b39c4b5d501f5780a099b82b6c1b9b2e63ca23fa45c79a8ec4c077016e255d7e716011e70c686417182229f1fbc303bb3363985520748188d1793f091980f07a4\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1253807458\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"20\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_230567428096\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-24\",\n" +
                "            \"couponId\": \"228717849024\",\n" +
                "            \"couponLimitDesc\": \"大有益个人护理专营店\",\n" +
                "            \"couponName\": \"大有益个人护理专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"4\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cf7f5930f9e6e910dd64ebe75e2dbcc19d01f063f0bcccb5d001112ffeb7e3f6cb8103ed5dd4294c6955633e569d5298897a2190c0a4b0ee282166b87335fc5a9e1530ef3b2c228845bd5e00a1798caa06667ae4923155dce4e92dd28402a0736f6444cb2c1259cc924d16a262e2ec862182884393847c711ad43373cd2e6314aeae787fbec716ae75374c935ee7cc477126e722f0362e5e9c5e6cbc79ec467422d713d3a669de7b39239572430272606725a20a0cdb1a44bf26a5744c14d35e1bbd6cdc82787a7fcad514cc7a1d739502bf6f4c1886afa69e10a144043ee4702c78129573e949d2d633abb69cb5cf82bf0e0255d937c0c575a9348dc9d88a014a321698a9e3cc53f8f035a3852fc130f983e59aeec391000a95cefed957aacb6ab7268b9af1b7ca2302782946cd7eb85ba7cb587e0dee98a39225c58efad0983e4997249e75dc294cde4179014eb5a30b5194aa0a668c9043ec1d272df5d2e413c2fe840be78cf533bd7aad745471880269a62ec541c77651b5204687f5c177fdca216dba92160857f9c68e570def9be9\",\n" +
                "            \"endTimeString\": \"2025-10-01\",\n" +
                "            \"jdCouponBatchId\": \"1079113464\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"5\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_228717849024\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-02\",\n" +
                "            \"couponId\": \"227446044364\",\n" +
                "            \"couponLimitDesc\": \"仅可购买家电部分商品\",\n" +
                "            \"couponName\": \"仅可购买家电部分商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"100\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cf770ec5a2dbfc2c36d889f65f81a1477b943c1ed27d35873e1332d6b132603ef3dc42d719802c107959ce857c2b4e1f44119cf5274705d2d2e8a6779a6683503980bbda44463f2a0f94b42d2ccd2e4b656b97eb35cae305d610af854f8fb649fb94cb80fe56b889dd195d53a8a78f446847a639775831c6a81357f002be6d54d27e979ca345c6bd24bfa4cb14f0a78c40282bd32a60e51bcfad256024ab2f9ee76270d50abb77210c8a3f41d8332917c1f0709dae0964203381072bc7a96148fdca370248eaac300afb705a275378b35d79a8a7deedee7eed739ab29e5a268e89657781bfbfd912789f5b9f7bcd630e436f8372696c551e600a84a8417ed5809a838e3f2f386fbd656b38d1dc4a7a810379d02ab95e839f87d416f26294581698d7861b1c50aab4ea77a3f487d7419f8376ffa6b65ad4ffabefcfef34bcd90bdf6dd65c6e64e067ea5d2c02c8108a94a58b7ae988556ea7fc50162881319dde96cc30779bd67f88980221f0f81d3959cd3a4949b524b17dd67aa6ccfe51a7b980eca3814f2f0fe13b1a5d360734579694\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1362677221\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"999\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_227446044364\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-09-02\",\n" +
                "            \"couponId\": \"227446044360\",\n" +
                "            \"couponLimitDesc\": \"仅可购买家电部分商品\",\n" +
                "            \"couponName\": \"仅可购买家电部分商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"100\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cfe4d12e39f6853e1fee25fa942c4caf8a76039890a3ae709b91d451d991421a5d3908448a8cb2e978d68aeaf611c6f4a1434f6b66d6cb90d6bbeb27ed6ea3fece9a8f223cb92561374f65844ec55007e742dbac7dc40b359145138380cc515a2154428213961822dc48ada456f1731e7a347cd2735f914449c1644c6a9bc4b600e1ed78cbae98eec65ceac220b41e868c99acf5d077f1b4f778ea8dd6ba604592b561152200455c57aa08e0a7d0f42051ec9855eb308923baef8681ab8c114e3babc8639358a9729ced23ed809d14e56bfdf8d0bd31fd7a099e877468b48327ad33bd67c1b2bfb7abdbefba67c1abd15ca54fb73007579242402c4e087587800940d3716b1702e130870b71bacdb11bbc3449cf0f1d82065011ecf1ef2f0e3f06d98b2802bec303e8f6e8235d5e3378c262c2cc85516c9c49a3487fb9a9b7a3c814e597c44aec110af12c0e15e39340f968323cfff807e0066ff02cb1ee18af7927acb70456b8464f7e14b17c634396cc8d4849a1d44f302da4c71455ed4892dab25b5851b4406bb6c40e58d57e48157a\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1362677221\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"999\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_227446044360\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-01\",\n" +
                "            \"couponId\": \"222204730016\",\n" +
                "            \"couponLimitDesc\": \"芊与味方便食品店\",\n" +
                "            \"couponName\": \"芊与味方便食品店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"1\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cf1b04c2049164f0fb7f5298365b48430fe6e4acb24d63f5c1cdc56df9b137f5aebccdb512b935b412d583e63e204bbd4f4294ff4cc8924492fe1b6d5f0311c235f02778b5bcddda21cc1e738d3224c0cdc77f579df0305904f4566bd7fe61dad02b728ce97a7ac54511f2666f85c11a045c549ac898fe9891adc8a68201cdeac151ef93e52c40cc668ddd0070410cf733814850f1fbb11df680274e90d88e4e67ea1d01d2adf4137493b7343650f469e708a8ab6f05dcded293db39d921724a91d8c42456e4798fe08cd5aeca05f8a58e37db27be4d0822fabac28d3bc8e47ffaa829920b301c175960f8f5dc8bd8f43bff53721362b124f04a21bfa34994431bc8fccdfc347aa2b8201c7b47f3ba2244e3336b497c5cc0fbbb037fba1e1d6dd58da8e6aadb68e1ea27e06825923d6cdef90c0b83098751611f4be0e8ecac0f3e0d4386bceb75637f466bae5ad22990750477c1c8f87518decfc37bf1c8a48062cde1b7c4ddd5adda970f13e9bace01807326a22ad680a6763954f09311a8a3fd\",\n" +
                "            \"endTimeString\": \"2025-09-30\",\n" +
                "            \"jdCouponBatchId\": \"1038313096\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"3\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_222204730016\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-22\",\n" +
                "            \"couponId\": \"221146039804\",\n" +
                "            \"couponLimitDesc\": \"仅可购买格力空调京东自营官方旗舰店商品\",\n" +
                "            \"couponName\": \"仅可购买格力空调京东自营官方旗舰店商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"100\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cf0f11ded30b969d40d9f834b0ef30e638c3f4e122bbf582ea8cc8d7f56c53cd803697cefedaac974063be671151bcdde17eef051e55f14bbf0d304b5cf6710b8e192045155628fbbe26cfc514ccea62ce654bcd0590439d0673fca0f3081b413640f7672cb01ac4504d13f3b3b0da7061cd31e8e1c075ec181764b2445f8d1180fbb27e4acea0591101d6a92bf36955f71c43f83489762a7f333a81c9d769d92dca90b199d82ae321bd296f4e00c5fb6ac0040191f56538a10b7b2ee9dfcbc405a2755acee9a782cf4a19aaa81d22c92d58c5d30b58896af1f38680208cb5669e33247e5e16a7472f5d9aef606e18ed7acdbb96a742c30f10c0cf78670f1beb22441e55a4a7ab5e89301704202238a64c1361fc769b7957cf575b4e3393b4a57e35c83c99d0f1aa1dfaba68950765ebe8efe4b7259a310758c10973ca4705855950398e20dae944816a78117c2bab76225557bf71a162d56a45b7379d6b0f95b3a693447d126aed545bcd64e09a42d87b16336293f8d094f48818fb9a87ddeea5b3d9ac5cd9871ad5fd32dd776db1e3af3c6ae997ebcca78b29daa0353676afe563f7df05937b30e6dc83453d8de723f7cee976d9aff70bb924400cda96aa200f32564a4893c8b7eafefb6e1f9b66453a\",\n" +
                "            \"endTimeString\": \"2025-09-21\",\n" +
                "            \"jdCouponBatchId\": \"1204920398\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"5000\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_221146039804\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-22\",\n" +
                "            \"couponId\": \"221146039800\",\n" +
                "            \"couponLimitDesc\": \"仅可购买格力空调京东自营官方旗舰店商品\",\n" +
                "            \"couponName\": \"仅可购买格力空调京东自营官方旗舰店商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"100\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cf9f97ee4d59c72b457777bc177bc4e066d1782b8af56c036882d571900e6858981b808410e1eb1ac0136522d05e1c374dfd2e0e7ff41acad48e988ed48705cb5ff35172faa327f2170a6d6ff2bfb5ab8dd32536484f657c2e59e8a873df0502354d13d75e04f6f1181120e17b729b20d1e7596bc7c817ae9969463d17c84559455bc57c0ed8644ea60b31d3d3c5fb6910cc13b33b4fd9372b430b62cb1f83389171b197304298f61eeb6e5092d480651fd4b9772e00e5e8f00cdf86eeda313c6beda7bede29a0178587fe18404d0414d16acbc8b792cfffcdc25926c4ab5d25835bcc48b37ecbf6c530b6617853a0704ee86e51a39392ea1ffbef1e38b9a0ef9a3b121f80eb9589664f042ac9278d378c255b672e4e8cc66152ed0e7d736801ed56d88e8f6616f3f5edeefbd6a23f0e3caa599ded4e53eaa730db517ebdb14f89ad0a5cef8576a368a092939dbe27e59c6050864e7da930dab235da29ff366a29870208cab49f72b1901a8bb6fbee1ae9a541f56b6847448b2632f4e5881c181c53b904ac17aaf58052f1c100ce0830da4cc9679b471589d377d08d21ed6c52cb7582b50b7a984810c68fe0380f7879189136b8cafc10f77705de58d81a5dd4577bb1615606153d6d0af84a78fa1fa204\",\n" +
                "            \"endTimeString\": \"2025-09-21\",\n" +
                "            \"jdCouponBatchId\": \"1204920398\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"5000\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_221146039800\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-22\",\n" +
                "            \"couponId\": \"221146039796\",\n" +
                "            \"couponLimitDesc\": \"仅可购买格力空调京东自营官方旗舰店商品\",\n" +
                "            \"couponName\": \"仅可购买格力空调京东自营官方旗舰店商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"100\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cf38f7d6c8e6462c891b92ac5ece872f3667594702adb938a2c9abef06096ccd8fd2361f8ea08a37f13bafc87d680a6eae55d4eb7c8fa539a3ed564ab255b2529457ac631a24a2e3927d0ec3aad1fee4387a317df5eceed6399b483c408a476ace5ef6e6bf7f8fe015ad0a6ebcc89dfa57f0cd6dae68eaf959fe2383c84bf8372cb4cef8324413fffc70117df26dd9ca50544ab17530b9b551dcceafd1c3022c14a1ae6a23f6e0bebedb65a69d0a5249d79f916cc69e97e788ab9a2c6c6392d7e89bdaf0f771a24ff9a28d1ff18e04ef71d9a9027ba5e146cd6efc9df8d9842f92c8e7b652ebd3f5839e9bc6a833eb5126bb8fef2a43d4ff793691785440eefac1f85d21f61ed2019a235fa0ff5f134f375e98727a5f10b75f5cb41875143053974d66881f094865da0450f1121abe7d267370dcf3a1c46870f0f6a87977d7eee2f56d01dc37722801dad5575462147a8a45f4bc4b63d0face70d2973e2b3883bf8fe31048333a41c4cc041698a1885fd3557b76d779eef420e23a364414b49f816afb96ef40a231f220a416da3cbd1af35f0ad53a2cbed63277439b09f14b0990ce7c30be6a3718ea303d86e133614fd0df42639a24c25d2dc71ccc1dbd4e48d005e8c8a001a38288bbae42746fe01563\",\n" +
                "            \"endTimeString\": \"2025-09-21\",\n" +
                "            \"jdCouponBatchId\": \"1204920398\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"5000\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_221146039796\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-21\",\n" +
                "            \"couponId\": \"221145615304\",\n" +
                "            \"couponLimitDesc\": \"仅可购买家用电器商品\",\n" +
                "            \"couponName\": \"仅可购买家用电器商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"100\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cf2362db0a156a54e35193ab090d86b00fc235234a8ecbe10117f031063fed5653da9e92076d638a79af3b01896366e7ae0dc462c4d5d9a2415c25e7897b4d76a99567dc5ad7ec4af5093e60ede33d30ca29e086aed2ac8e624bc33089ef21cf934f33880ea1c155e029c94132220c87e5a997952bde75403140d8b409d7beb7d2164c1216a6e68efd3492d11a72e7d634a743ba04d090f73d00ba3e87ff71639593cfbaa9b293a3ea64bc3c00ff67d0f6d6f63d1b594ed246f3eb35f260a5d1101f004bb2fd7e291797512429621d78520cccee4eaa6ebc565ff5650b716e1b2059095296889960a29072217b1dd44f6aad9cd3d83a310336be5f438cd0f390df6d9314cf1c7afe5d06f53f8760d421edd622585c01d23754ba519d8c95d318ae7fbd789c9cbefbd368dc65b926c6104b1223781167d09396f21a84b8366149b052c28d06abcd7f6f975d53b96a600aa8c61e2390114ad56506ffbaa212445a054229195b915b648a4cd589733ad0fc34dd63bf6a539b66984c383d59f520f32b878cec27eaa18191a20d01b2e71b6b83\",\n" +
                "            \"endTimeString\": \"2025-09-20\",\n" +
                "            \"jdCouponBatchId\": \"1243754242\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"999\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_221145615304\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-21\",\n" +
                "            \"couponId\": \"221145615300\",\n" +
                "            \"couponLimitDesc\": \"仅可购买家用电器商品\",\n" +
                "            \"couponName\": \"仅可购买家用电器商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"100\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cf302143905d3e8e12f9629760c276a4dbf3d8f7e1750e94d3e6f949990a46c06d35cd1ee7c17eb4340fd14055467f9e1b6ab225aeaea93c77067b29b73cd765087e4f38fbc5c1043dadd7fafe3eaa3468032da12523cddfe79de918641ee5e094fff87e8441d8916e1bb67576213059e767d200444477e4059aeba1999a01a1a6ebef5b69bdbc3d2c30a7ad3efb586b10647cb04382c7da1b8f945d06993187d0c420846c0ac278f715a59bd808e3d4539df7a67c7ba55e69c6e066789ab792671cd61b1a026fa160c7b857e96a38baf548fe5513a9b19e75e5db0d404144645c292a4b6389c20bf6a72117b9b247340e7d53be6754d6e84c7f9050b2586cdd44b9fa96f262b4bb66c3e12967b4384d333d6f7f5998e82959c04de2f017ad4ac66c13d4885ac309be27682d64bb72a82e1d8e64a3f63c55ebb4d033c0fb401e39948c47fa7445f0ced8d7a005e73c47972074915e7dd200e679ecfa7aee99bb502265f96ceefa4b020a196f106b163d61f30f74e5b9a1b0b342740088d62c98d852374b9550bb61432c26a0253237d27e\",\n" +
                "            \"endTimeString\": \"2025-09-20\",\n" +
                "            \"jdCouponBatchId\": \"1243754242\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"999\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_221145615300\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-21\",\n" +
                "            \"couponId\": \"221145615296\",\n" +
                "            \"couponLimitDesc\": \"仅可购买家用电器商品\",\n" +
                "            \"couponName\": \"仅可购买家用电器商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"100\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cfa537a906d6f6c97df4ea10d39f9829847cbbaa87447b0ce4a1c90f1b8ef486b151ef78e97eda2a14a10b2eec7ddaae7762d0c920a3e0f359575e0a91257856392ced54f86b1b965ffdb89c369f067261a677ccea3cc96f9817ffb09161a3be79bc4c9406a56e3a642cbaafcc74d19d7d7201cad4cd9754e0b127c6e3785004557ce3230810cbb022c2e95c88ad9301f9e9c380000c2269616f212b75ea4fb6e6af47b393fbf350ffb44aee75ae0da10c3f28b28ddbcbb01a119eac4b1364bef63329b2629175976856057e4adbe25491c645221d908a07c63803dfa1d377c6fc1a5b2b262f018ca716ab76cf97a3cdf79f2896434f4d14922526802ed1d8359cc8ae47fc3a2efe1cb45fe2bae944aa6fbc17cf43b5c672a0b4872daf0b5342a2c3ca68267d1ee999f851cbfa6e97bb7f7109a6e57a547bdabd813c2e94b9c343ce07bed865c2c79a093311880374928ac7c465ead1e5160706ef9073a734eb7a7b22e95f511a9f16968cf0799e6f2b48164a1bc96483331b679d2d5e065573619d98ef61f57a9ccc85ca61b1ec39a88a\",\n" +
                "            \"endTimeString\": \"2025-09-20\",\n" +
                "            \"jdCouponBatchId\": \"1243754242\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"999\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_221145615296\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-20\",\n" +
                "            \"couponId\": \"221145499672\",\n" +
                "            \"couponLimitDesc\": \"仅可购买部分百草味商品\",\n" +
                "            \"couponName\": \"仅可购买部分百草味商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"2.5\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cfd296382980fc7ae2397e57a1ea758776ca60d40fe90eb2f0fb90bf7a43213abef0958d0d2cef2424793182a95203307a63199bab01f2b032105afef4949fed97f6248930b2986754c51768d12e8e4aebb233884a1bb9aea9dfdbca7d4bdd85cc639fdbef781679ec30cc5eaaa9539440adeabe1876297277bdc1845b917e0d43783632babf1c55a1bb8a0910acd6b857c92c6eaa6c75bfbbbb1420373448cc566ba1fbca0470b9e863074c1ac7a37fe1899a622cf8c20a1bcbb593911715b10bccd13ee6e3fb3af8110a95a4bc6d099299354ce1763d9611e57e9e8381b084198177f7fb537e2bf8c1ac2459473ea0a5a7a45f4e131942a55276abb07244bde2a2b02c37930552d2537ded33b4bcdfbce4381f7d6172481356fdf8efe333c80ca5f60b9f101cfd7959d1d9557501a92a7e75798569f08b478dc12c186be547ca301649e8bd50d96cb7ceb590aab2fb351b9b9092bd2477ba7afbd32c27cab3d99ce5a9f6c4df8f539f8d69e2e341798e1518815c9eec2d4e34890a96dcfa3b275cf9adc65079f113528f9bde92c257a90011ffaa6043b782f7c28326f2261863\",\n" +
                "            \"endTimeString\": \"2025-09-19\",\n" +
                "            \"jdCouponBatchId\": \"1072059252\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"3\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_221145499672\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-20\",\n" +
                "            \"couponId\": \"221145499668\",\n" +
                "            \"couponLimitDesc\": \"仅可购买部分百草味商品\",\n" +
                "            \"couponName\": \"仅可购买部分百草味商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"2.5\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cf8dddaf787a80284a526fc09a5e51cd7e1f10c009fbde9fa5b135c85e62254253b64aa66161e97efb2352ce01528850bce02350d6617207d814b900ad3f942806a1b3f02144809d7ae1d60a4c855956af5311fc386700677c222b9c7624cec81d448843dbfcfe8436e4da791a25c9139a47d09233db333e1c4d2689ce416dce66cad35d95b8128db6c61f5d01ab95bcfd876475ed259d88d94e4b2f9f9dd36fa0a41b8fc29de4d82c58b02a2b189041f9efd1f74a198954f58c8c98ba963f3f211327b25a4d6d513fffb11db12a14d0c4a529550c21e0883fc0beb4f759eb0c4423a6c72bb8afce7bda67f631889e2e876e168549483a8afab0884ad434813cff0b862b98e9dcb570b29b38033d1e3db7a14e5e0c768690409cfb4569a83f1a996dbd384d294c8c2d9b9e879cab4bbc7d4ca9f211424afbe2a2c521071be5b779f890577172325ea200b397a6a971d8a8e4ad0abfa0aef0c9a241c1fb1e99b761f55a9fa55447b0e2a3524fe6f92f28996a6972dd92884d36d141db44b7051c9f56518ccf02b0601d883d6b5b6e1e43a20d777d30648c01e6c7c9d3a594efda34\",\n" +
                "            \"endTimeString\": \"2025-09-19\",\n" +
                "            \"jdCouponBatchId\": \"1072059252\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"3\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_221145499668\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-20\",\n" +
                "            \"couponId\": \"221145499664\",\n" +
                "            \"couponLimitDesc\": \"仅可购买部分百草味商品\",\n" +
                "            \"couponName\": \"仅可购买部分百草味商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"2.5\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cf2eb7c60f32e6d4ac02e77f6154087e60784e0e03ac1c453bafefd9bbbdcebbfd113a1efa03b2847ee804929667f8f7ee42dd9c411b7bf621d55de968c17f866a5454a59c1e682ef07ab2eb2fead25b087959b2d71145f40f5b0dee91ae5f90246f79f4890ece0aa1a4e2c2f5299c2b4b82213f7442c0c469e0b088891812659246b934ec7d486b6ac5ee4b89c822dfe1497bf1929fcdec90793c5247d2b407bb100b836e8d85c1b78e8c78745da8ab4881925a33a55b3357a91eaeabf0bc54f177f6cb890ce7c6c85cdb5b3b65bdb47ca3402c8e266396b8842d81aa1a07b2c7c57e2442deecdd14527531ef1172c8550acf20082a6275ae8ac4ad1eaff69348f056399ade0af3188fd31234d00f6c36be59eb2ae1023fc707d0ae28333f49aeeff930cb4ab3102652afb5c9077e18d7eddc2c7094266b347106901269d0b7b2f8a21b2ca7a494c91279081ed51c2fe02b2b90b2ff14570d20f84e8e5825ab0e70c0767d8e91a0a8cfad6c6a7d7a67a9f8fd0eba9b04d57c8ff837002f368996fa0cdef0616cf66b1b88b8afeb81ad50ea1e8667bca3cace9c407cd7238cfdfc\",\n" +
                "            \"endTimeString\": \"2025-09-19\",\n" +
                "            \"jdCouponBatchId\": \"1072059252\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"3\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_221145499664\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-08-21\",\n" +
                "            \"couponId\": \"220558832276\",\n" +
                "            \"couponLimitDesc\": \"仅可购买小天鹅洗衣机部分商品\",\n" +
                "            \"couponName\": \"仅可购买小天鹅洗衣机部分商品\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"200\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cf401e764b423d2f8900124c8415d1103284fc6bc97b41a0d09f32cc65b710bfd50d59d49049460b2f6ffa2cd67927295a9093c8e128e60ce3e8c92629c89b899b991cff637f820521b4e370e11f78975159e90b074e97e81d2646f42174155f65920b697569975d1ae421a9edf8154d6ede19319965419b02f014a72e51d29e53fe39dd536b7317ee333b610c8d9e57abe77bfc956610e98cd0f94e08379f25d78bd440dee92f35c9324f7c4e8b7f55f127779bd2d988782133216e027e71a96f72260b0b1e4184b742a12bddf06de6d4ac5d49221510a773cd74531ee0ffad4b2c8177c2f2f157d811d176baa037db9a5cd224c5621e33fdfdece773a55093f4b2a0308354d85dc4c34cffd5e07da2f4b318a7796d523283212be2c9555a6d94a2f384a98f28153165026697b72be906f417402dc2180351128c49aa3812182d225579db4d9486acee40d1187c7df7add8c7591c17d6425d8031adee48c2d9006245469bd235d330ed35ad07c51a6d622866823e341ffd19e4fdd0a6a505da857d80ad33746e3564303dcca0443a434d41157e65ebb4e69a9634a47a0ca679dbc50d6fabb02172866646e8527ce79301\",\n" +
                "            \"endTimeString\": \"2025-09-20\",\n" +
                "            \"jdCouponBatchId\": \"1238900398\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"1000\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_220558832276\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"beginTimeString\": \"2025-06-30\",\n" +
                "            \"couponId\": \"206206029292\",\n" +
                "            \"couponLimitDesc\": \"亦创个护专营店\",\n" +
                "            \"couponName\": \"亦创个护专营店\",\n" +
                "            \"couponType\": 11,\n" +
                "            \"discount\": \"5\",\n" +
                "            \"encrypt\": \"5bd6e0c63aea745f0b653e08c23ae1cf78becd68ed5f8c4c0e199792b82a353ea57621f56ef7cfdaf892e05ef4aaacd90185a78a106120ba15beb16b7d6f74c0f863701b105cb57ec834efe159a46182bbd62e6e9d99d5d2285d91a56b37b15cb54a1a020be3126720a54404cde17a5d7acf286486645f7d83ad9e39ac74ced916b2e30b7af4988d83b354ba0d54af4674e0438590aa493272a59e387264acb296004c1b4adaac194cfc7c4da5831e9bf9e8f4e5ab00a451eb00af48c82e5ad03b0229af9561b4da004e628c58a5efb6b33f7f7488959cf1cef7504cabfac34ad2dfd999fafe98f490d5715b5b1d0e6d3aa30189a60610bc844233112992b137065fe6b5cf66448b5fb92ed4b9fb10351d0a81509bd835b002e1e54ff20d667c3d5d9fcf5de05d83d850a69fefc919182d7e37ef9613b940fecb200ad82f257c6e62163e6e1d9e522044cbb0eb9836d65933fed2cd15d542add16e098c0cc178bf6ae02237b41c41ac3b02f098e10dafebd07589e533a1e11c2e644f9159b301a09cd6935cf4cfcd33d142fec05f81ab\",\n" +
                "            \"endTimeString\": \"2025-09-27\",\n" +
                "            \"jdCouponBatchId\": \"1299844725\",\n" +
                "            \"jdCouponStyle\": 0,\n" +
                "            \"jdCouponType\": 1,\n" +
                "            \"quota\": \"7\",\n" +
                "            \"selected\": false,\n" +
                "            \"supportSkuIdSet\": [],\n" +
                "            \"unionId\": \"jd_206206029292\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"canUseCouponList\": [\n" +
                "        {\n" +
                "            \"couponId\": \"176884853244258\",\n" +
                "            \"couponLimitDesc\": \"消耗1次权益兑换，本单已减10\",\n" +
                "            \"couponType\": 31,\n" +
                "            \"couponUseDesc\": \"消耗1次权益兑换，本单已减10\",\n" +
                "            \"discount\": \"10\",\n" +
                "            \"encrypt\": \"a430d520fd21aab1b1159156ed4385ad55c2b798496ab666dabbf4db7f69e25de22b9c1b51913a5cdbd8b9c090dfcb416d8f6aa650f3d639810271d1db44db6fc1398ec382a82fa43df95592e579669f6403731c0fd231f838901050f273360cb141ee1f8895118a247d5a48e22c0598d21fc79f30536de9a81c7d006e5d500ca271f247f5dda2b6fdd2be1e398fed20d8539e29e48b27c06ded3566484a5d359bd4852e4b22b4c6f18f3260df90b6789fc20d49844c7d1ffe85a421ac92d0b73db6b3969400e6720581e9231f5587539767b38fc07377e3ae6b8fae08a0d79b1529cc4daabc44e519c021f0920effc1de4384b5166900abde5d96f435045f6e1123caa1777e793e5052b864d29e9fc1eb602dc5fda0e94abc0d31f81b26ca121d492f3ef37df8e2b614ceacd4730b3a4eefade24e25a8e1dd1e3d849a1391c1ad42a490c7838ef42a0e468e4394c40adaf3c74da907c8879c74b3ae13b8cd16a4727d85c4ea39baf1b2b22e945e6902effa09caf4d976286bf7d1ded437ea12f338dcacc413fc2fe8f46fab86346def6d95d5934c3be8ddd99b98a677b2b7ee\",\n" +
                "            \"plusPointsFlag\": 1,\n" +
                "            \"plusReduceList\": [\n" +
                "                {\n" +
                "                    \"beneficialId\": \"176884853244258\",\n" +
                "                    \"reduceCount\": 1\n" +
                "                }\n" +
                "            ],\n" +
                "            \"plusRemainCount\": 9,\n" +
                "            \"quota\": \"39.9\",\n" +
                "            \"selected\": true,\n" +
                "            \"unionId\": \"plus_176884853244258_0\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"cardId\": \"76\",\n" +
                "    \"cardLabel\": \"300万用户选择\",\n" +
                "    \"couponDiscountPrice\": 10,\n" +
                "    \"couponDiscountType\": \"plus\",\n" +
                "    \"doctorHeadPic\": \"jfs/t1/151512/32/28643/14521/63ec91c9F5b97e247/6d85ce7c08eda97f.png\",\n" +
                "    \"doctorId\": 238910676002,\n" +
                "    \"doctorType\": 61,\n" +
                "    \"duration\": \"30分钟\",\n" +
                "    \"extendsDataInfo\": {\n" +
                "        \"finalPriceFlag\": \"jdhFinalPrice\"\n" +
                "    },\n" +
                "    \"extendsInfo\": {\n" +
                "        \"suportPlusExchange\": \"true\",\n" +
                "        \"extendInfo4SubmitOrder\": \"{\\\"checkFlag\\\":\\\"night\\\"}\",\n" +
                "        \"isPlus\": \"true\",\n" +
                "        \"finalPriceFlag\": \"jdhFinalPrice\",\n" +
                "        \"cardScene\": \"118_skin\",\n" +
                "        \"integralExchangeStatus\": \"1\",\n" +
                "        \"style\": \"{\\\"labelStyle\\\":\\\"red\\\",\\\"buttonLocationStyle\\\":\\\"bottom\\\",\\\"couponStyle\\\":\\\"twoLine\\\"}\",\n" +
                "        \"cardStyle\": \"3\",\n" +
                "        \"submitOrderButtonName\": \"去咨询\"\n" +
                "    },\n" +
                "    \"initialPrice\": 39.9,\n" +
                "    \"originalPrice\": 39.9,\n" +
                "    \"price\": 29.9,\n" +
                "    \"recommend\": true,\n" +
                "    \"scene\": 476,\n" +
                "    \"sceneCode\": \"skinHospitalNight\",\n" +
                "    \"showNumber\": false,\n" +
                "    \"skuId\": 100081782171,\n" +
                "    \"skuImage\": \"jfs/t1/272895/10/25811/65401/680742f4F50deeb51/c1d69134c8d79cd2.png\",\n" +
                "    \"sort\": 1,\n" +
                "    \"subtitle\": \"自聘专家，秒级响应，1对1回访\",\n" +
                "    \"subtitleList\": [\n" +
                "        {\n" +
                "            \"text\": \"三甲专家/京东自营\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"text\": \"30秒接诊·不限次沟通\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"supportCoupon\": true,\n" +
                "    \"title\": \"京东医生\"}" ;

        DoctorServiceCard showSkuInfoDTO = JsonUtil.parseObject(json,DoctorServiceCard.class);
        binding.setProperty("context",submitOrderCardInitDataContext);
        binding.setProperty("showSkuInfoDTO",showSkuInfoDTO);
        //{"businessScene":118,"channel":2,"departmentCode":7300035,"diseaseDesc":"秒问京医猜你想问1"
        // ,"extendedParam":{"systemId":"ios","hy_entry":"Myservice_MyJDAskDoc"},
        // "firstDepartmentCode":4,"patientId":13476349244197,"tenantType":"JD8888","userPin":"plus-154"}

        submitOrderCardAssemblyCommonCardTextService.run(binding);
    }


    public Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext;
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard;
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);

        String extraType = showSkuInfoDTO.getExtraType()
        String sceneType = showSkuInfoDTO.getSceneType()
        Map<String,String> extendInfo = showSkuInfoDTO.getExtendsInfo()
        if(MapUtils.isEmpty(extendInfo)){
            extendInfo = Maps.newHashMap();
            showSkuInfoDTO.setExtendsInfo(extendInfo)
        }
        if(Objects.nonNull(paramVal.getSkuId())){
            extendInfo.put("paramSkuId",String.valueOf(paramVal.getSkuId()))
        }
        extendInfo.put("cardScene",context.getScene())

        Boolean hasImageMultiUseCard = context.findContextVal("hasImageMultiUseCard",Boolean.class);
        logger.info("SubmitOrderCardAssemblyCommonCardTextService->hasImageMultiUseCard:{},scene={}", JsonUtil.toJSONString(hasImageMultiUseCard),showSkuInfoDTO.getScene());
        if (Objects.nonNull(hasImageMultiUseCard)){
            //有京东医生次卡服务
            Map<String, String> timesCardServicePackage = context.findContextVal("imageTimesCardServicePackage",Map.class);
            if (showSkuInfoDTO.getScene() == 115 || showSkuInfoDTO.getScene() ==  476) {
                logger.info("SubmitOrderCardAssemblyCommonCardTextService->timesCardServicePackage:{}", JsonUtil.toJSONString(timesCardServicePackage));
                //用户无京医次卡服务,且需要展示次卡
                Map<String, String> info = showSkuInfoDTO.getExtendsInfo();
                if (MapUtils.isNotEmpty(info)) {
                    info.put("multiUseCardServicePackage", timesCardServicePackage);
                    String val = context.findContextVal("submitOrderFeeFloatWindow",String.class);
                    info.put("submitOrderFeeFloatWindow",val);
                }
                PageTouchstoneResult pageTouchstoneResult = context.findContextVal("pageTouchstone",PageTouchstoneResult.class);
                if (Objects.nonNull(pageTouchstoneResult)){
                    List<PageTouchstoneResult> list = new ArrayList<>();
                    list.add(pageTouchstoneResult);
                    info.put("cardAbTestList",list)

                }
            }

        }
        Boolean hasVideoMultiUseCard = context.findContextVal("hasVideoMultiUseCard",Boolean.class);
        PageTouchstoneResult pageTouchstone = context.findContextVal("pageTouchstone",PageTouchstoneResult.class);

        logger.info("SubmitOrderCardAssemblyCommonCardTextService->hasVideoMultiUseCard:{},showSkuInfoDTO={}", JsonUtil.toJSONString(hasVideoMultiUseCard),JsonUtil.toJSONString(showSkuInfoDTO));
        if (Objects.nonNull(hasVideoMultiUseCard)){
            //有京东医生次卡服务
            Map<String, String> videoTimesCardServicePackage = context.findContextVal("videoTimesCardServicePackage",Map.class);
            if (showSkuInfoDTO.getScene() == 675){
                Map<String, String> info = showSkuInfoDTO.getExtendsInfo();
                logger.info("SubmitOrderCardAssemblyCommonCardTextService->videoTimesCardServicePackage:{},info={}", JsonUtil.toJSONString(videoTimesCardServicePackage),info);
                if (MapUtils.isNotEmpty(info)){
                    info.put("multiUseCardServicePackage",videoTimesCardServicePackage);
                }
                if (Objects.nonNull(pageTouchstone)){
                    PageTouchstoneResult pageTouchstoneResult = context.findContextVal("pageTouchstone",PageTouchstoneResult.class);
                    if (Objects.nonNull(pageTouchstoneResult)){
                        List<PageTouchstoneResult> list = new ArrayList<>();
                        list.add(pageTouchstoneResult);
                        info.put("cardAbTestList",list)

                    }
                    String label = pageTouchstone.getLabel()
                    if (StringUtil.equals(label,"new1")
                            || StringUtil.equals(label,"new3")) {
                        //只有new1 new3 改视频的文案
                        // 1、服务名称和利益点更改  副标题：最长x分钟视频·赠送y分钟图文  x、y=15
                            //服务名称：全科医生
                            //标签：平台精选
                            showSkuInfoDTO.setTitle("全科医生");
                            showSkuInfoDTO.setCardLabel("平台精选");
                            showSkuInfoDTO.setSubtitle("严格隐私保护·支持邀请家人");
                        }
                    }

            }

        }

        logger.info("SubmitOrderCardAssemblyCommonCardTextService->hasVideoMultiUseCard:{}", JsonUtil.toJSONString(hasVideoMultiUseCard));

        return showSkuInfoDTO;
    }
}
