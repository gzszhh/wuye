package com.wuye.assetmanagement.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ListUtils;
import com.wuye.assetmanagement.domain.RoomExcelVo;
import com.wuye.assetmanagement.mapper.RoomMapper;

import java.util.List;

public class ExcelListener<T> implements ReadListener<T> {

    //
    private static final int BATCH_COUNT = 100;

    //
    private List<T> cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);


    private RoomMapper roomMapper;
    public ExcelListener(RoomMapper roomMapper) {
        this.roomMapper = roomMapper;
    }

    @Override
    public void invoke(T t, AnalysisContext analysisContext) {
         cachedDataList.add(t);
         if(cachedDataList.size() >= BATCH_COUNT){
             saveData();
             cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
         }
    }

    private void saveData() {
        roomMapper.batchInsert((List<RoomExcelVo>)cachedDataList);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
         saveData();
    }

}
