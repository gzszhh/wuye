package com.wuye.assetmanagement.service;



import com.wuye.assetmanagement.domain.PageBean;
import com.wuye.assetmanagement.domain.Room;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface RoomService {

    void add(Room room);

    void update(Room room);

    void DeleteById(String id);

    //条件分页，动态sql
    PageBean<Room> paging(Integer pageNum, Integer pageSize, String id);

    void importData(MultipartFile file);

    List<Room> getRoomList();
}
