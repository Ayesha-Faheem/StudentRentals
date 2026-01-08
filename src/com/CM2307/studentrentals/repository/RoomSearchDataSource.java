package com.CM2307.studentrentals.repository;


import com.CM2307.studentrentals.model.RoomSearchResult;
import com.CM2307.studentrentals.model.RoomType;

import java.util.List;

public interface RoomSearchDataSource {
    List<RoomSearchResult> getAllRooms();
    List<RoomSearchResult> getRoomsByArea(String area);
    List<RoomSearchResult> getRoomsByType(RoomType roomType);
}

