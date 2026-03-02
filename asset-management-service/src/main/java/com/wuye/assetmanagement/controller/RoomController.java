package com.wuye.assetmanagement.controller;


import com.wuye.assetmanagement.domain.PageBean;
import com.wuye.assetmanagement.domain.Result;
import com.wuye.assetmanagement.domain.Room;
import com.wuye.assetmanagement.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/room")
public class RoomController {

    @Autowired
    private RoomService roomService;

    @PostMapping
    public Result add(@RequestBody Room room) {
        roomService.add(room);
        return Result.success();
    }


    @PutMapping
    public Result update(@RequestBody @Validated Room room) {
        roomService.update(room);
        return Result.success();
    }

    @DeleteMapping
    public Result delete(String id){
        roomService.DeleteById(id);
        return Result.success();
    }

    //列表
    @GetMapping
    public Result<PageBean<Room>> paging(
            Integer pageNum,
            Integer pageSize,
            @RequestParam(required = false) String id        //可以不写入的，比如全部信息，模糊查询
    ) {
        PageBean<Room> pb = roomService.paging(pageNum,pageSize,id);
        return Result.success(pb);
    }


    //导入
    @PostMapping("/importData")
    public Result importData(MultipartFile file){
        roomService.importData(file);
        return Result.success();
    }



    @GetMapping("/getRoomList")
    public List<Room> getRoomList(){

        List<Room> roomlist = roomService.getRoomList();

        return roomlist;
    }


}
