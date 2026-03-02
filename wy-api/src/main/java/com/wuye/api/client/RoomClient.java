package com.wuye.api.client;

import com.wuye.api.dto.Result;
import com.wuye.api.dto.Room;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(value = "asset-management-service")
public interface RoomClient {

    @GetMapping("/room/getRoomList")
    List<Room> getRoomList();
}
