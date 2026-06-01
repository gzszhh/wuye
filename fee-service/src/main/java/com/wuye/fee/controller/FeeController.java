package com.wuye.fee.controller;



import com.wuye.fee.service.FeeService;
import com.wuye.fee.domian.PageBean;
import com.wuye.fee.domian.PropertyFee;
import com.wuye.fee.domian.Result;
import com.wuye.fee.utils.CacheClient;
import com.wuye.fee.utils.ThreadLocalUtil;
import com.wuye.share.utils.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.wuye.fee.utils.RedisConstants.CACHE_FEE_KEY;
import static com.wuye.fee.utils.RedisConstants.CACHE_FEE_TTL;


@RestController
@RequestMapping("/fee")
@Validated
public class FeeController {

    @Autowired
    private FeeService feeService;

    @Autowired
    private CacheClient cacheClient;


    //列表
    @GetMapping("/nopaypaging")
    public Result<PageBean<PropertyFee>> nopaypaging(
            Integer pageNum,
            Integer pageSize,
            @RequestParam(required = false) String id        //可以不写入的，比如全部信息，模糊查询
    ) {
        PageBean<PropertyFee> pb = feeService.nopaypaging(pageNum,pageSize,id);
        return Result.success(pb);
    }

    //列表
    @GetMapping("/paypaging")
    public Result<PageBean<PropertyFee>> paypaging(
            Integer pageNum,
            Integer pageSize,
            @RequestParam(required = false) String id        //可以不写入的，比如全部信息，模糊查询
    ) {
        PageBean<PropertyFee> pb = feeService.paypaging(pageNum,pageSize,id);
        return Result.success(pb);
    }



    //未支付删除
    @DeleteMapping
    public Result delete(String mainid){
        feeService.DeleteById(mainid);
        return Result.success();
    }

    @PutMapping
    public Result update(@RequestBody @Validated PropertyFee propertyFee){
        feeService.update(propertyFee);
        return Result.success();
    }



    //根据登录id显示费用信息,用户
    @GetMapping("/property")
    public Result<List<PropertyFee>> showPropertyFee(@RequestHeader(value = "user-info",required = false) String userInfo){

//        System.out.println("userInfo"+userInfo);
//        Map<String,Object> map = ThreadLocalUtil.get();
//        String id = (String) map.get("id");
//        Long userId = UserContext.getUser();

        // 2.判断是否已经存在
//        if(checkItemExists(cartFormDTO.getItemId(), userId)){
//
//        }

//        System.out.println(userInfo);
//        userInfo = "100602";
//
//        List<PropertyFee> propertyFee = feeService.showPropert(userInfo);
//        System.out.println(propertyFee);
//        return Result.success(propertyFee);


//        Map<String,Object> map = ThreadLocalUtil.get();
//        String id = (String) map.get("id");
//        System.out.println(id);

//        String id = String.valueOf(UserContext.getUser());

//        List<PropertyFee> propertyFee = cacheClient.queryListWithPassThrough(CACHE_FEE_KEY, id, PropertyFee.class, userId -> feeService.showPropert(id), CACHE_FEE_TTL, TimeUnit.MINUTES);



        userInfo = "100602";

        String finalUserInfo = userInfo;
        List<PropertyFee> propertyFee = cacheClient.queryListWithPassThrough(CACHE_FEE_KEY, userInfo, PropertyFee.class, userId -> feeService.showPropert(finalUserInfo), CACHE_FEE_TTL, TimeUnit.MINUTES);

        //5.不存在，返回错误
        if( propertyFee == null){
            return Result.error("费用不存在");
        }
        return Result.success(propertyFee);

    }


    //公用
    @PostMapping
    public Result<PropertyFee> add(@RequestBody List<PropertyFee> propertyFeeList) {
        feeService.add(propertyFeeList);
        return Result.success();
    }

}
