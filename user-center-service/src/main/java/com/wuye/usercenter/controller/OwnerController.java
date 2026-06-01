package com.wuye.usercenter.controller;


import com.wuye.usercenter.domain.Owner;
import com.wuye.usercenter.domain.PageBean;
import com.wuye.usercenter.domain.Result;
import com.wuye.usercenter.service.OwnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/owner")
public class OwnerController {             //用户，业主

    @Autowired
    private OwnerService ownerService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;


    @PostMapping
    public Result add(@RequestBody Owner owner) {
        ownerService.add(owner);
        return Result.success();
    }


    //不知道
    @GetMapping("/detail")
    public Result<Owner> datail(String id){
        Owner c = ownerService.findById(id);
        return Result.success(c);
    }

    @PutMapping
    public Result update(@RequestBody @Validated Owner owner) {
        ownerService.update(owner);
        return Result.success();
    }

    @DeleteMapping
    public Result delete(String id){
        ownerService.DeleteById(id);
        return Result.success();
    }

    //列表
    @GetMapping
    public Result<PageBean<Owner>> paging(
            Integer pageNum,
            Integer pageSize,
            @RequestParam(required = false) String id        //可以不写入的，比如全部信息，模糊查询
    ) {
         PageBean<Owner> pb = ownerService.paging(pageNum,pageSize,id);
         return Result.success(pb);
    }


}
