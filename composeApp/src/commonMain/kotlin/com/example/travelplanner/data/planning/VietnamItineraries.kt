package com.example.travelplanner.data.planning

import com.example.travelplanner.resources.Res
import com.example.travelplanner.resources.itinerary_an_bang
import com.example.travelplanner.resources.itinerary_an_bang_detail
import com.example.travelplanner.resources.itinerary_ancient_town
import com.example.travelplanner.resources.itinerary_ancient_town_detail
import com.example.travelplanner.resources.itinerary_cam_thanh
import com.example.travelplanner.resources.itinerary_cam_thanh_detail
import com.example.travelplanner.resources.itinerary_cau_dat
import com.example.travelplanner.resources.itinerary_cau_dat_detail
import com.example.travelplanner.resources.itinerary_cham_islands
import com.example.travelplanner.resources.itinerary_cham_islands_detail
import com.example.travelplanner.resources.itinerary_crazy_house
import com.example.travelplanner.resources.itinerary_crazy_house_detail
import com.example.travelplanner.resources.itinerary_da_lat_market
import com.example.travelplanner.resources.itinerary_da_lat_market_detail
import com.example.travelplanner.resources.itinerary_da_lat_station
import com.example.travelplanner.resources.itinerary_da_lat_station_detail
import com.example.travelplanner.resources.itinerary_datanla
import com.example.travelplanner.resources.itinerary_datanla_detail
import com.example.travelplanner.resources.itinerary_dinh_cau
import com.example.travelplanner.resources.itinerary_dinh_cau_detail
import com.example.travelplanner.resources.itinerary_ganh_dau
import com.example.travelplanner.resources.itinerary_ganh_dau_detail
import com.example.travelplanner.resources.itinerary_ham_ninh
import com.example.travelplanner.resources.itinerary_ham_ninh_detail
import com.example.travelplanner.resources.itinerary_heritage
import com.example.travelplanner.resources.itinerary_ho_quoc
import com.example.travelplanner.resources.itinerary_ho_quoc_detail
import com.example.travelplanner.resources.itinerary_hon_thom
import com.example.travelplanner.resources.itinerary_hon_thom_detail
import com.example.travelplanner.resources.itinerary_japanese_bridge
import com.example.travelplanner.resources.itinerary_japanese_bridge_detail
import com.example.travelplanner.resources.itinerary_lam_vien
import com.example.travelplanner.resources.itinerary_lam_vien_detail
import com.example.travelplanner.resources.itinerary_langbiang
import com.example.travelplanner.resources.itinerary_langbiang_detail
import com.example.travelplanner.resources.itinerary_lantern_market
import com.example.travelplanner.resources.itinerary_lantern_market_detail
import com.example.travelplanner.resources.itinerary_linh_phuoc
import com.example.travelplanner.resources.itinerary_linh_phuoc_detail
import com.example.travelplanner.resources.itinerary_love_valley
import com.example.travelplanner.resources.itinerary_love_valley_detail
import com.example.travelplanner.resources.itinerary_my_son
import com.example.travelplanner.resources.itinerary_my_son_detail
import com.example.travelplanner.resources.itinerary_national_park
import com.example.travelplanner.resources.itinerary_national_park_detail
import com.example.travelplanner.resources.itinerary_pepper_garden
import com.example.travelplanner.resources.itinerary_pepper_garden_detail
import com.example.travelplanner.resources.itinerary_phu_quoc_market
import com.example.travelplanner.resources.itinerary_phu_quoc_market_detail
import com.example.travelplanner.resources.itinerary_phuc_kien
import com.example.travelplanner.resources.itinerary_phuc_kien_detail
import com.example.travelplanner.resources.itinerary_prison
import com.example.travelplanner.resources.itinerary_prison_detail
import com.example.travelplanner.resources.itinerary_sao_beach
import com.example.travelplanner.resources.itinerary_sao_beach_detail
import com.example.travelplanner.resources.itinerary_sea
import com.example.travelplanner.resources.itinerary_tan_ky
import com.example.travelplanner.resources.itinerary_tan_ky_detail
import com.example.travelplanner.resources.itinerary_thanh_ha
import com.example.travelplanner.resources.itinerary_thanh_ha_detail
import com.example.travelplanner.resources.itinerary_tra_que
import com.example.travelplanner.resources.itinerary_tra_que_detail
import com.example.travelplanner.resources.itinerary_tranh_stream
import com.example.travelplanner.resources.itinerary_tranh_stream_detail
import com.example.travelplanner.resources.itinerary_truc_lam
import com.example.travelplanner.resources.itinerary_truc_lam_detail
import com.example.travelplanner.resources.itinerary_tuyen_lam
import com.example.travelplanner.resources.itinerary_tuyen_lam_detail
import com.example.travelplanner.resources.itinerary_xuan_huong
import com.example.travelplanner.resources.itinerary_xuan_huong_detail
import com.example.travelplanner.resources.journey_forest
import com.example.travelplanner.resources.journey_hills

// These must match the IDs in PlaceCatalog.kt and the server CATALOG. Otherwise no route is suggested.
internal const val DaLatId = "da-lat"
internal const val HoiAnId = "hoi-an"
internal const val PhuQuocId = "phu-quoc"

// Each stop keeps its usual day and time. A route moves a shared stop with copy().
private val lamVien = stop("lam-vien", Res.string.itinerary_lam_vien, Res.string.itinerary_lam_vien_detail, 0, 8, 30)
private val xuanHuong = stop("xuan-huong", Res.string.itinerary_xuan_huong, Res.string.itinerary_xuan_huong_detail, 0, 10)
private val daLatStation = stop("da-lat-station", Res.string.itinerary_da_lat_station, Res.string.itinerary_da_lat_station_detail, 0, 14)
private val daLatMarket = stop("da-lat-market", Res.string.itinerary_da_lat_market, Res.string.itinerary_da_lat_market_detail, 0, 18, 30)
private val langbiang = stop("langbiang", Res.string.itinerary_langbiang, Res.string.itinerary_langbiang_detail, 1, 8)
private val linhPhuoc = stop("linh-phuoc", Res.string.itinerary_linh_phuoc, Res.string.itinerary_linh_phuoc_detail, 1, 14)
private val cauDat = stop("cau-dat", Res.string.itinerary_cau_dat, Res.string.itinerary_cau_dat_detail, 2, 7, 30)
private val crazyHouse = stop("crazy-house", Res.string.itinerary_crazy_house, Res.string.itinerary_crazy_house_detail, 2, 14)
private val tuyenLam = stop("tuyen-lam", Res.string.itinerary_tuyen_lam, Res.string.itinerary_tuyen_lam_detail, 0, 8, 30)
private val trucLam = stop("truc-lam", Res.string.itinerary_truc_lam, Res.string.itinerary_truc_lam_detail, 0, 10, 30)
private val datanla = stop("datanla", Res.string.itinerary_datanla, Res.string.itinerary_datanla_detail, 0, 14)
private val loveValley = stop("love-valley", Res.string.itinerary_love_valley, Res.string.itinerary_love_valley_detail, 1, 14)

internal val daLatTemplates = listOf(
    JourneyTemplate(
        "hill", Res.string.journey_hills,
        listOf(lamVien, xuanHuong, daLatStation, daLatMarket, langbiang, linhPhuoc, cauDat, crazyHouse),
    ),
    JourneyTemplate(
        "forest", Res.string.journey_forest,
        listOf(tuyenLam, trucLam, datanla, langbiang, loveValley, xuanHuong.copy(dayIndex = 2, minuteOfDay = 8 * 60)),
    ),
)

private val ancientTown = stop("ancient-town", Res.string.itinerary_ancient_town, Res.string.itinerary_ancient_town_detail, 0, 8, 30)
private val japaneseBridge = stop("japanese-bridge", Res.string.itinerary_japanese_bridge, Res.string.itinerary_japanese_bridge_detail, 0, 10)
private val phucKien = stop("phuc-kien", Res.string.itinerary_phuc_kien, Res.string.itinerary_phuc_kien_detail, 0, 11)
private val lanternMarket = stop("lantern-market", Res.string.itinerary_lantern_market, Res.string.itinerary_lantern_market_detail, 0, 18, 30)
private val mySon = stop("my-son", Res.string.itinerary_my_son, Res.string.itinerary_my_son_detail, 1, 7, 30)
private val thanhHa = stop("thanh-ha", Res.string.itinerary_thanh_ha, Res.string.itinerary_thanh_ha_detail, 1, 14, 30)
private val traQue = stop("tra-que", Res.string.itinerary_tra_que, Res.string.itinerary_tra_que_detail, 2, 8, 30)
private val tanKy = stop("tan-ky", Res.string.itinerary_tan_ky, Res.string.itinerary_tan_ky_detail, 2, 14)
private val anBang = stop("an-bang", Res.string.itinerary_an_bang, Res.string.itinerary_an_bang_detail, 0, 7)
private val camThanh = stop("cam-thanh", Res.string.itinerary_cam_thanh, Res.string.itinerary_cam_thanh_detail, 0, 14, 30)
private val chamIslands = stop("cham-islands", Res.string.itinerary_cham_islands, Res.string.itinerary_cham_islands_detail, 1, 8)

internal val hoiAnTemplates = listOf(
    JourneyTemplate(
        "heritage", Res.string.itinerary_heritage,
        listOf(ancientTown, japaneseBridge, phucKien, lanternMarket, mySon, thanhHa, traQue, tanKy),
    ),
    JourneyTemplate(
        "sea", Res.string.itinerary_sea,
        listOf(anBang, camThanh, chamIslands, traQue, ancientTown.copy(dayIndex = 2, minuteOfDay = 15 * 60 + 30)),
    ),
)

private val saoBeach = stop("sao-beach", Res.string.itinerary_sao_beach, Res.string.itinerary_sao_beach_detail, 0, 8, 30)
private val prison = stop("prison", Res.string.itinerary_prison, Res.string.itinerary_prison_detail, 0, 14)
private val dinhCau = stop("dinh-cau", Res.string.itinerary_dinh_cau, Res.string.itinerary_dinh_cau_detail, 0, 17)
private val honThom = stop("hon-thom", Res.string.itinerary_hon_thom, Res.string.itinerary_hon_thom_detail, 1, 9)
private val phuQuocMarket = stop("phu-quoc-market", Res.string.itinerary_phu_quoc_market, Res.string.itinerary_phu_quoc_market_detail, 1, 18, 30)
private val hamNinh = stop("ham-ninh", Res.string.itinerary_ham_ninh, Res.string.itinerary_ham_ninh_detail, 2, 11)
private val pepperGarden = stop("pepper-garden", Res.string.itinerary_pepper_garden, Res.string.itinerary_pepper_garden_detail, 2, 14)
private val nationalPark = stop("national-park", Res.string.itinerary_national_park, Res.string.itinerary_national_park_detail, 0, 8)
private val tranhStream = stop("tranh-stream", Res.string.itinerary_tranh_stream, Res.string.itinerary_tranh_stream_detail, 0, 14)
private val ganhDau = stop("ganh-dau", Res.string.itinerary_ganh_dau, Res.string.itinerary_ganh_dau_detail, 1, 8, 30)
private val hoQuoc = stop("ho-quoc", Res.string.itinerary_ho_quoc, Res.string.itinerary_ho_quoc_detail, 2, 8, 30)

internal val phuQuocTemplates = listOf(
    JourneyTemplate(
        "sea", Res.string.itinerary_sea,
        listOf(saoBeach, prison, dinhCau, honThom, phuQuocMarket, hamNinh, pepperGarden),
    ),
    JourneyTemplate(
        "forest", Res.string.journey_forest,
        listOf(nationalPark, tranhStream, ganhDau, pepperGarden.copy(dayIndex = 1), hoQuoc, hamNinh),
    ),
)
