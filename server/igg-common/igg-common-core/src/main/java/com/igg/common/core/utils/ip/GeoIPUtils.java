package com.igg.common.core.utils.ip;

import cn.hutool.core.util.StrUtil;
import com.igg.common.core.domain.model.LocationInfo;
import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.exception.GeoIp2Exception;
import com.maxmind.geoip2.model.CityResponse;
import com.maxmind.geoip2.model.CountryResponse;
import com.maxmind.geoip2.record.City;
import com.maxmind.geoip2.record.Country;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Objects;

/**
 * IP → 国家/城市（classpath：GeoLite2-Country.mmdb / GeoIP2-City.mmdb 或 GeoLite2-City.mmdb）
 */
@Slf4j
public final class GeoIPUtils {

    private static DatabaseReader cityReader;
    private static DatabaseReader countryReader;

    private GeoIPUtils() {
    }

    private static synchronized boolean initialize4country() {
        if (countryReader != null) {
            return true;
        }
        InputStream is = GeoIPUtils.class.getClassLoader().getResourceAsStream("GeoLite2-Country.mmdb");
        if (is == null) {
            log.error("GeoIPUtils: GeoLite2-Country.mmdb not found on classpath");
            return false;
        }
        try {
            countryReader = new DatabaseReader.Builder(is).build();
            return true;
        } catch (IOException e) {
            log.error("GeoIPUtils country init failed", e);
            return false;
        }
    }

    private static synchronized boolean initialize4city() {
        if (cityReader != null) {
            return true;
        }
        InputStream is = GeoIPUtils.class.getClassLoader().getResourceAsStream("GeoIP2-City.mmdb");
        if (is == null) {
            is = GeoIPUtils.class.getClassLoader().getResourceAsStream("GeoLite2-City.mmdb");
        }
        if (is == null) {
            log.warn("GeoIPUtils: city mmdb not found, location detail disabled");
            return false;
        }
        try {
            cityReader = new DatabaseReader.Builder(is).build();
            return true;
        } catch (IOException e) {
            log.error("GeoIPUtils city init failed", e);
            return false;
        }
    }

    private static boolean checkCityReader() {
        if (cityReader != null) {
            return true;
        }
        synchronized (GeoIPUtils.class) {
            if (cityReader == null) {
                return initialize4city();
            }
        }
        return true;
    }

    public static LocationInfo doParseIP2LocationInfo(String ip) {
        if (!checkCityReader() || StrUtil.isBlank(ip) || "127.0.0.1".equals(ip)) {
            return null;
        }
        InetAddress ipAddress;
        try {
            ipAddress = InetAddress.getByName(ip);
        } catch (UnknownHostException e) {
            return null;
        }
        CityResponse response;
        try {
            response = cityReader.city(ipAddress);
        } catch (IOException | GeoIp2Exception e) {
            return null;
        }
        LocationInfo locationInfo = LocationInfo.builder().country("UNKNOWN").build();
        if (Objects.nonNull(response.getCountry())) {
            locationInfo.setCountry(response.getCountry().getIsoCode());
        }
        if (Objects.nonNull(response.getCity())) {
            locationInfo.setCityName(response.getCity().getName());
        }
        if (Objects.nonNull(response.getLeastSpecificSubdivision())) {
            locationInfo.setSubdivisionName(response.getLeastSpecificSubdivision().getName());
        }
        if (Objects.nonNull(response.getPostal())) {
            locationInfo.setPostalCode(response.getPostal().getCode());
        }
        if (Objects.nonNull(response.getLocation())) {
            locationInfo.setLat(response.getLocation().getLatitude());
            locationInfo.setLon(response.getLocation().getLongitude());
        }
        return locationInfo;
    }

    public static String doParseIP2City(String ip) {
        if (!checkCityReader() || StrUtil.isBlank(ip) || "127.0.0.1".equals(ip)) {
            return "UNKNOWN";
        }
        try {
            CityResponse response = cityReader.city(InetAddress.getByName(ip));
            City city = response.getCity();
            return city == null ? "UNKNOWN" : city.getName();
        } catch (IOException | GeoIp2Exception e) {
            return "UNKNOWN";
        }
    }

    public static String doParseIP2Country(String ip) {
        if (countryReader == null) {
            synchronized (GeoIPUtils.class) {
                if (countryReader == null && !initialize4country()) {
                    return "UNKNOWN";
                }
            }
        }
        if (StrUtil.isBlank(ip) || "127.0.0.1".equals(ip)) {
            return "UNKNOWN";
        }
        try {
            CountryResponse response = countryReader.country(InetAddress.getByName(ip));
            Country country = response.getCountry();
            return country == null || StrUtil.isBlank(country.getIsoCode()) ? "UNKNOWN" : country.getIsoCode();
        } catch (IOException | GeoIp2Exception e) {
            return "UNKNOWN";
        }
    }
}
