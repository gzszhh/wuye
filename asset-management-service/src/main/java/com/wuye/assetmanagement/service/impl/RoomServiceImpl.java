package com.wuye.assetmanagement.service.impl;

import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;

import com.wuye.assetmanagement.domain.PageBean;
import com.wuye.assetmanagement.domain.Room;
import com.wuye.assetmanagement.domain.RoomExcelVo;
import com.wuye.assetmanagement.listener.ExcelListener;
import com.wuye.assetmanagement.mapper.RoomMapper;
import com.wuye.assetmanagement.service.RoomService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@Slf4j
public class RoomServiceImpl implements RoomService {


    @Autowired
    private RoomMapper roomMapper;

    @Override
    public void add(Room room) {
        roomMapper.add(room);
    }

    @Override
    public void update(Room room) {
        roomMapper.update(room);
    }

    @Override
    public void DeleteById(String id) {
        roomMapper.DeleteById(id);
    }


    @Override
    public PageBean<Room> paging(Integer pageNum, Integer pageSize, String id) {
        //1.创建PageBean对象
        PageBean<Room> pb = new PageBean<>();
        //2.开启分页查询,pageHelper
        PageHelper.startPage(pageNum, pageSize);
        //3.调用mapper
        List<Room> as = roomMapper.paging(id);
        //Page中提供了方法，可以获取PageHelper分页查询后，得到的总记录条数和当前页数据,父类调用子类方法
        Page<Room> p = (Page<Room>) as;
        //把数据填充到PageBean对象中
        pb.setTotal(p.getTotal());
        pb.setItems(p.getResult());
        return pb;
    }

    @Override
    public void importData(MultipartFile file) {
        log.info("开始导入房屋数据，文件名：{}", file.getOriginalFilename());
        ExcelListener<RoomExcelVo> excelListener = new ExcelListener(roomMapper);
        try{
            EasyExcel.read(file.getInputStream(), RoomExcelVo.class, excelListener)
                    .sheet()
                    .doRead();
            log.info("房屋数据导入完成"); // 新增日志
        } catch (IOException e) {
            log.error("导入房屋数据失败", e); // 新增日志
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Room> getRoomList() {
        return roomMapper.getRoomList();
    }
}
