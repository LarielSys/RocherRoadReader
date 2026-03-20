package com.daka.rocher.utils;

import com.daka.rocher.dto.WkReportDTO;
import com.daka.rocher.models.WkReport;

import java.util.Arrays;
import java.util.List;


record DataRecord(Integer id, String latitude, String longitude, String altitude, String[] data) {

    DataRecord(Integer id, String latitude, String longitude, String altitude, String[] data) {
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.altitude = altitude;
        this.data = data.clone();
    }

    @Override
    public String[] data() {
        return data.clone();
    }

    public String getDataValue(int index) {
        if (index >= 0 && index < data.length) {
            return data[index];
        }
        return null;
    }

    public int getDataLength() {
        return data.length;
    }

    @Override
    public String toString() {
        return "DataRecord{" +
                "id='" + id + '\'' +
                ", latitude='" + latitude + '\'' +
                ", longitude='" + longitude + '\'' +
                ", altitude='" + altitude + '\'' +
                ", data=" + Arrays.toString(data) +
                '}';
    }

    public static List<DataRecord> findRecords(String filePath, List<Integer> kms) {
        return kms.stream().map(integer -> {
            integer = integer == 0 ? integer + 1 : integer;
            String[] result = DataLookup.lookupDataById(filePath, integer);
            if (result != null && result.length > 1) {
                Integer id = Integer.valueOf(result[0]);
                String latitude = result[2];
                String longitude = result[3];
                String altitude = result[4];
                String[] data = Arrays.copyOfRange(result, 1, result.length);
                return new DataRecord(id, latitude, longitude, altitude, data);
            }
            return null;
        }).toList();
    }

    public static List<WkReport> getAllRecords(String filepath){
        return DataLookup.getAll(filepath);
    }
}