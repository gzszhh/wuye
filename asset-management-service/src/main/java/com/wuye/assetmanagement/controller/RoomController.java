package com.wuye.assetmanagement.controller;


import com.alibaba.excel.EasyExcel;
import com.wuye.assetmanagement.domain.PageBean;
import com.wuye.assetmanagement.domain.Result;
import com.wuye.assetmanagement.domain.Room;
import com.wuye.assetmanagement.domain.RoomExcelVo;
import com.wuye.assetmanagement.service.RoomService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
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


    /**
     * 导出房屋导入模板（空模板）
     */
    @GetMapping("/export/template")
    public void exportRoomTemplate(HttpServletResponse response) throws Exception {
        // 1. 设置响应头（浏览器下载）
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("房屋信息导入模板", "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        // 2. 使用 EasyExcel 写出文件（只写表头，不写数据）
        EasyExcel.write(response.getOutputStream(), RoomExcelVo.class)
                .sheet("房屋导入模板")
                .doWrite(() -> {
                    // 空列表 = 导出空模板
                    return null;
                });
    }


}
