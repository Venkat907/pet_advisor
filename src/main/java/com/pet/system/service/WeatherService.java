package com.pet.system.service;

import com.pet.system.model.WeatherHistory;
import com.pet.system.repository.WeatherHistoryRepository;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class WeatherService {

    private final WeatherHistoryRepository weatherHistoryRepository;
    private final RestTemplate restTemplate;
    private final String apiKey;

    // Regional climate database: city/region keyword -> [temp, humidity, rainfall, altitude, windSpeed, uvIndex]
    private static final Map<String, double[]> CLIMATE_DATABASE = new LinkedHashMap<>();
    private static final Map<String, String[]> CLIMATE_META = new LinkedHashMap<>(); // keyword -> [formattedName, climateType, airQuality]

    static {
        // ── INDIA ─────────────────────────────────────────────────────────────
        reg("hyderabad",   32.5, 45, 812, 542, 3.8, 8.5, "Hyderabad, IN", "Semi-Arid Tropical", "Poor");
        reg("chennai",     34.0, 82, 1400, 6, 5.2, 9.0, "Chennai, IN", "Tropical Wet & Dry", "Moderate");
        reg("srinagar",    12.0, 70, 710, 1585, 2.5, 3.5, "Srinagar, IN", "Subtropical Highland", "Excellent");
        reg("kashmir",     10.0, 72, 710, 1585, 2.5, 3.5, "Kashmir, IN", "Subtropical Highland", "Excellent");
        reg("vizag",       30.2, 78, 1118, 5, 6.0, 8.0, "Visakhapatnam, IN", "Tropical Wet & Dry", "Good");
        reg("visakhapatnam",30.2,78, 1118, 5, 6.0, 8.0, "Visakhapatnam, IN", "Tropical Wet & Dry", "Good");
        reg("ooty",        14.5, 75, 1240, 2240, 4.0, 6.5, "Ooty, IN", "Subtropical Highland", "Excellent");
        reg("udagamandalam",14.5,75, 1240, 2240, 4.0, 6.5, "Ooty, IN", "Subtropical Highland", "Excellent");
        reg("delhi",       37.8, 35, 700, 216, 3.0, 9.5, "Delhi, IN", "Semi-Arid Subtropical", "Hazardous");
        reg("mumbai",      29.5, 88, 2200, 14, 7.5, 8.0, "Mumbai, IN", "Tropical Monsoon", "Poor");
        reg("bangalore",   24.5, 65, 970, 920, 3.5, 7.0, "Bangalore, IN", "Tropical Savanna", "Moderate");
        reg("bengaluru",   24.5, 65, 970, 920, 3.5, 7.0, "Bengaluru, IN", "Tropical Savanna", "Moderate");
        reg("kolkata",     30.0, 84, 1750, 11, 4.5, 8.5, "Kolkata, IN", "Tropical Wet & Dry", "Poor");
        reg("pune",        27.0, 60, 722, 560, 3.2, 8.0, "Pune, IN", "Semi-Arid Tropical", "Moderate");
        reg("jaipur",      35.0, 30, 500, 431, 4.0, 9.5, "Jaipur, IN", "Hot Semi-Arid", "Moderate");
        reg("lucknow",     33.0, 55, 900, 123, 3.5, 8.5, "Lucknow, IN", "Humid Subtropical", "Poor");
        reg("ahmedabad",   36.0, 38, 780, 53, 4.5, 9.5, "Ahmedabad, IN", "Hot Semi-Arid", "Poor");
        reg("kochi",       28.0, 90, 3000, 3, 5.0, 8.0, "Kochi, IN", "Tropical Monsoon", "Good");
        reg("chandigarh",  32.0, 48, 1100, 321, 3.8, 8.0, "Chandigarh, IN", "Humid Subtropical", "Moderate");
        reg("shimla",      12.0, 68, 1600, 2205, 3.0, 5.5, "Shimla, IN", "Subtropical Highland", "Excellent");
        reg("leh",         5.0, 25, 102, 3524, 5.0, 9.0, "Leh, IN", "Cold Desert", "Excellent");
        reg("ladakh",      3.0, 22, 90, 3500, 6.0, 9.5, "Ladakh, IN", "Cold Desert", "Excellent");
        reg("manali",      10.0, 55, 1200, 2050, 3.0, 6.0, "Manali, IN", "Subtropical Highland", "Excellent");
        reg("goa",         29.0, 85, 2500, 15, 4.5, 8.5, "Goa, IN", "Tropical Monsoon", "Good");
        reg("varanasi",    34.0, 58, 1100, 80, 3.5, 9.0, "Varanasi, IN", "Humid Subtropical", "Poor");
        reg("coimbatore",  28.0, 62, 640, 411, 4.0, 8.0, "Coimbatore, IN", "Semi-Arid Tropical", "Moderate");
        reg("madurai",     33.0, 55, 850, 140, 4.5, 9.0, "Madurai, IN", "Semi-Arid Tropical", "Moderate");
        reg("tirupati",    31.0, 65, 1050, 182, 4.0, 8.5, "Tirupati, IN", "Tropical Wet & Dry", "Moderate");
        reg("nagpur",      35.5, 42, 1100, 310, 3.5, 9.0, "Nagpur, IN", "Tropical Wet & Dry", "Moderate");
        reg("bhopal",      33.0, 50, 1150, 527, 3.5, 8.5, "Bhopal, IN", "Humid Subtropical", "Moderate");
        reg("ranchi",      28.0, 68, 1430, 651, 4.0, 7.5, "Ranchi, IN", "Humid Subtropical", "Good");
        reg("guwahati",    27.0, 82, 1700, 55, 3.5, 7.0, "Guwahati, IN", "Humid Subtropical", "Moderate");
        reg("shillong",    16.0, 80, 2200, 1496, 4.0, 5.5, "Shillong, IN", "Subtropical Highland", "Excellent");
        reg("darjeeling",  13.0, 85, 3100, 2042, 3.5, 5.0, "Darjeeling, IN", "Subtropical Highland", "Excellent");
        reg("jodhpur",     38.0, 25, 360, 231, 5.5, 10.0, "Jodhpur, IN", "Hot Desert", "Moderate");
        reg("udaipur",     33.0, 40, 630, 598, 3.5, 9.5, "Udaipur, IN", "Semi-Arid Tropical", "Moderate");
        reg("amritsar",    34.0, 45, 680, 234, 4.0, 8.5, "Amritsar, IN", "Humid Subtropical", "Poor");
        reg("pondicherry", 31.0, 80, 1280, 4, 5.0, 8.5, "Pondicherry, IN", "Tropical Wet & Dry", "Good");
        reg("mysore",      25.0, 62, 785, 770, 3.5, 7.5, "Mysore, IN", "Tropical Savanna", "Good");
        reg("mysuru",      25.0, 62, 785, 770, 3.5, 7.5, "Mysuru, IN", "Tropical Savanna", "Good");

        // ── MIDDLE EAST & HOT DESERTS ────────────────────────────────────────
        reg("dubai",       42.0, 45, 94, 5, 5.0, 11.0, "Dubai, AE", "Hot Desert", "Moderate");
        reg("riyadh",      44.0, 15, 60, 612, 5.5, 11.0, "Riyadh, SA", "Hot Desert", "Poor");
        reg("doha",        41.0, 50, 75, 10, 6.0, 10.5, "Doha, QA", "Hot Desert", "Moderate");
        reg("abu dhabi",   43.0, 48, 78, 6, 5.5, 11.0, "Abu Dhabi, AE", "Hot Desert", "Moderate");
        reg("cairo",       36.0, 30, 25, 75, 4.5, 10.0, "Cairo, EG", "Hot Desert", "Poor");
        reg("baghdad",     45.0, 20, 140, 34, 5.0, 11.0, "Baghdad, IQ", "Hot Desert", "Poor");
        reg("tehran",      34.0, 25, 230, 1190, 4.0, 9.0, "Tehran, IR", "Semi-Arid Continental", "Poor");
        reg("kuwait",      46.0, 18, 115, 29, 6.5, 11.0, "Kuwait City, KW", "Hyper-Arid Desert", "Moderate");

        // ── COLD / ARCTIC / SUBARCTIC ────────────────────────────────────────
        reg("alaska",      -5.0, 70, 400, 300, 8.0, 1.5, "Alaska, US", "Subarctic", "Excellent");
        reg("fairbanks",   -8.0, 60, 280, 136, 3.5, 1.5, "Fairbanks, AK", "Subarctic Continental", "Excellent");
        reg("reykjavik",   2.0, 80, 800, 52, 7.0, 1.0, "Reykjavik, IS", "Subpolar Oceanic", "Excellent");
        reg("iceland",     1.0, 82, 850, 100, 8.0, 1.0, "Iceland", "Subpolar Oceanic", "Excellent");
        reg("siberia",     -20.0, 65, 400, 500, 5.0, 1.0, "Siberia, RU", "Subarctic Continental", "Excellent");
        reg("yakutsk",     -35.0, 60, 240, 100, 2.5, 0.5, "Yakutsk, RU", "Subarctic Extreme", "Excellent");
        reg("oslo",        0.0, 75, 760, 23, 4.0, 2.0, "Oslo, NO", "Humid Continental", "Excellent");
        reg("helsinki",    -2.0, 78, 650, 26, 4.5, 2.0, "Helsinki, FI", "Humid Continental", "Excellent");
        reg("stockholm",   -1.0, 76, 530, 28, 4.0, 2.0, "Stockholm, SE", "Humid Continental", "Excellent");
        reg("murmansk",    -8.0, 82, 500, 50, 6.5, 0.5, "Murmansk, RU", "Subarctic Maritime", "Excellent");
        reg("nuuk",        -6.0, 78, 750, 10, 7.0, 1.0, "Nuuk, GL", "Subarctic", "Excellent");
        reg("antarctica",  -30.0, 55, 200, 2400, 12.0, 2.0, "Antarctica", "Polar Ice Cap", "Excellent");
        reg("svalbard",    -14.0, 72, 300, 50, 8.0, 0.5, "Svalbard, NO", "Arctic Tundra", "Excellent");

        // ── EUROPE (TEMPERATE) ───────────────────────────────────────────────
        reg("london",      14.0, 72, 600, 11, 4.5, 3.0, "London, UK", "Oceanic Temperate", "Moderate");
        reg("paris",       15.0, 70, 640, 35, 4.0, 4.0, "Paris, FR", "Oceanic Temperate", "Moderate");
        reg("berlin",      12.0, 68, 570, 34, 4.5, 3.5, "Berlin, DE", "Humid Continental", "Good");
        reg("rome",        22.0, 65, 800, 21, 3.5, 6.0, "Rome, IT", "Mediterranean", "Moderate");
        reg("madrid",      24.0, 40, 440, 657, 3.5, 7.0, "Madrid, ES", "Mediterranean Continental", "Moderate");
        reg("moscow",      -5.0, 75, 700, 156, 4.5, 2.0, "Moscow, RU", "Humid Continental", "Poor");
        reg("zurich",      10.0, 72, 1080, 408, 3.5, 3.5, "Zurich, CH", "Oceanic Temperate", "Good");
        reg("amsterdam",   12.0, 78, 790, -2, 5.5, 3.0, "Amsterdam, NL", "Oceanic Temperate", "Good");
        reg("athens",      27.0, 48, 400, 70, 4.0, 8.0, "Athens, GR", "Mediterranean Hot", "Moderate");
        reg("lisbon",      21.0, 68, 700, 2, 4.5, 6.5, "Lisbon, PT", "Mediterranean Oceanic", "Good");

        // ── TROPICAL / EQUATORIAL ────────────────────────────────────────────
        reg("singapore",   29.0, 84, 2340, 15, 3.0, 9.0, "Singapore, SG", "Tropical Rainforest", "Moderate");
        reg("bangkok",     32.0, 80, 1560, 2, 3.5, 9.0, "Bangkok, TH", "Tropical Monsoon", "Poor");
        reg("jakarta",     30.0, 85, 1800, 8, 3.0, 8.5, "Jakarta, ID", "Tropical Rainforest", "Poor");
        reg("kuala lumpur", 31.0, 82, 2400, 22, 2.5, 9.0, "Kuala Lumpur, MY", "Tropical Rainforest", "Moderate");
        reg("manila",      30.5, 80, 2000, 16, 4.5, 9.0, "Manila, PH", "Tropical Monsoon", "Poor");
        reg("colombo",     28.5, 82, 2300, 7, 3.0, 8.0, "Colombo, LK", "Tropical Monsoon", "Moderate");
        reg("nairobi",     20.0, 55, 870, 1795, 4.0, 9.0, "Nairobi, KE", "Subtropical Highland", "Good");
        reg("amazon",      28.0, 90, 3500, 80, 2.0, 8.0, "Amazon Basin, BR", "Equatorial Rainforest", "Excellent");
        reg("bogota",      14.0, 72, 840, 2640, 3.0, 8.5, "Bogota, CO", "Subtropical Highland", "Good");
        reg("rio de janeiro",28.0,78,1070,11, 3.5, 8.5, "Rio de Janeiro, BR", "Tropical Savanna", "Moderate");
        reg("lagos",       28.0, 83, 1650, 38, 4.0, 8.5, "Lagos, NG", "Tropical Wet & Dry", "Poor");
        reg("kinshasa",    26.0, 80, 1400, 240, 2.5, 7.5, "Kinshasa, CD", "Tropical Wet & Dry", "Poor");
        reg("accra",       28.0, 75, 810, 30, 5.0, 9.0, "Accra, GH", "Tropical Savanna", "Moderate");
        reg("dar es salaam",28.0,80,1100,53, 4.5, 9.0, "Dar es Salaam, TZ", "Tropical Wet & Dry", "Moderate");

        // ── AMERICAS ─────────────────────────────────────────────────────────
        reg("new york",    22.0, 62, 1270, 10, 5.5, 5.0, "New York, US", "Humid Subtropical", "Moderate");
        reg("los angeles", 24.0, 50, 380, 71, 3.5, 7.0, "Los Angeles, US", "Mediterranean", "Poor");
        reg("chicago",     10.0, 65, 940, 176, 6.0, 4.0, "Chicago, US", "Humid Continental", "Moderate");
        reg("houston",     29.0, 75, 1260, 15, 4.5, 8.0, "Houston, US", "Humid Subtropical", "Moderate");
        reg("miami",       28.0, 80, 1520, 2, 4.0, 9.0, "Miami, US", "Tropical Monsoon", "Moderate");
        reg("denver",      10.0, 35, 390, 1609, 5.5, 6.0, "Denver, US", "Semi-Arid Continental", "Good");
        reg("seattle",     11.0, 75, 950, 56, 4.5, 3.0, "Seattle, US", "Oceanic Temperate", "Good");
        reg("phoenix",     40.0, 18, 200, 331, 3.5, 10.0, "Phoenix, US", "Hot Desert", "Good");
        reg("toronto",     7.0, 68, 830, 76, 4.5, 3.5, "Toronto, CA", "Humid Continental", "Good");
        reg("vancouver",   10.0, 72, 1200, 0, 4.0, 3.0, "Vancouver, CA", "Oceanic Temperate", "Good");
        reg("mexico city", 18.0, 52, 820, 2240, 3.5, 9.0, "Mexico City, MX", "Subtropical Highland", "Poor");
        reg("buenos aires",18.0, 72, 1150, 25, 4.5, 5.5, "Buenos Aires, AR", "Humid Subtropical", "Moderate");
        reg("lima",        19.0, 82, 9, 154, 3.0, 5.0, "Lima, PE", "Subtropical Desert", "Poor");
        reg("santiago",    15.0, 55, 312, 520, 3.0, 6.0, "Santiago, CL", "Mediterranean", "Moderate");

        // ── EAST ASIA ────────────────────────────────────────────────────────
        reg("tokyo",       18.0, 65, 1530, 40, 4.0, 4.5, "Tokyo, JP", "Humid Subtropical", "Moderate");
        reg("beijing",     14.0, 48, 570, 43, 3.5, 5.0, "Beijing, CN", "Humid Continental", "Hazardous");
        reg("shanghai",    18.0, 72, 1160, 4, 4.5, 5.0, "Shanghai, CN", "Humid Subtropical", "Poor");
        reg("hong kong",   25.0, 80, 2400, 32, 4.0, 7.0, "Hong Kong, CN", "Humid Subtropical", "Poor");
        reg("seoul",       13.0, 62, 1390, 38, 3.5, 4.5, "Seoul, KR", "Humid Continental", "Moderate");
        reg("taipei",      24.0, 78, 2500, 5, 3.5, 6.0, "Taipei, TW", "Humid Subtropical", "Moderate");
        reg("ulaanbaatar", -15.0, 40, 280, 1350, 4.0, 3.0, "Ulaanbaatar, MN", "Subarctic Steppe", "Hazardous");

        // ── AUSTRALIA / OCEANIA ──────────────────────────────────────────────
        reg("sydney",      20.0, 65, 1210, 58, 5.0, 7.0, "Sydney, AU", "Humid Subtropical", "Good");
        reg("melbourne",   16.0, 60, 650, 31, 5.0, 5.0, "Melbourne, AU", "Oceanic Temperate", "Good");
        reg("perth",       22.0, 50, 730, 15, 5.5, 7.5, "Perth, AU", "Mediterranean", "Good");
        reg("darwin",      32.0, 72, 1730, 30, 4.5, 10.0, "Darwin, AU", "Tropical Savanna", "Good");
        reg("alice springs",35.0,22, 280, 545, 4.0, 11.0, "Alice Springs, AU", "Hot Desert", "Excellent");
        reg("auckland",    16.0, 75, 1240, 48, 5.0, 4.5, "Auckland, NZ", "Oceanic Temperate", "Excellent");

        // ── AFRICA ───────────────────────────────────────────────────────────
        reg("sahara",      48.0, 12, 25, 450, 8.0, 11.0, "Sahara Desert, AF", "Hyper-Arid Desert", "Good");
        reg("cape town",   18.0, 68, 515, 30, 6.0, 6.5, "Cape Town, ZA", "Mediterranean", "Good");
        reg("johannesburg",18.0, 55, 710, 1753, 4.5, 8.0, "Johannesburg, ZA", "Subtropical Highland", "Moderate");
        reg("addis ababa", 16.0, 60, 1140, 2355, 3.0, 8.5, "Addis Ababa, ET", "Subtropical Highland", "Good");
        reg("marrakech",   32.0, 30, 240, 466, 4.5, 9.5, "Marrakech, MA", "Hot Semi-Arid", "Moderate");
        reg("timbuktu",    42.0, 18, 190, 263, 5.0, 11.0, "Timbuktu, ML", "Hot Desert", "Good");
    }

    private static void reg(String key, double temp, double hum, double rain, double alt,
                             double wind, double uv, String name, String climate, String aq) {
        CLIMATE_DATABASE.put(key, new double[]{temp, hum, rain, alt, wind, uv});
        CLIMATE_META.put(key, new String[]{name, climate, aq});
    }

    public WeatherService(WeatherHistoryRepository weatherHistoryRepository) {
        this.weatherHistoryRepository = weatherHistoryRepository;
        this.restTemplate = new RestTemplate();

        // Load API Key from .env or system environment
        String key = null;
        try {
            Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
            key = dotenv.get("OPENWEATHER_API_KEY");
        } catch (Exception e) {
            System.out.println("Could not load Dotenv file: " + e.getMessage());
        }
        if (key == null || key.isEmpty() || "mock_key".equalsIgnoreCase(key)) {
            key = System.getenv("OPENWEATHER_API_KEY");
        }
        this.apiKey = (key == null || key.isEmpty()) ? "mock_key" : key;
    }

    public Map<String, Object> getWeather(String location) {
        Map<String, Object> weatherData = new HashMap<>();

        if ("mock_key".equals(apiKey)) {
            weatherData = getMockWeather(location);
        } else {
            try {
                String url = String.format("https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric", location, apiKey);
                Map<String, Object> response = restTemplate.getForObject(url, Map.class);
                if (response != null && response.containsKey("main")) {
                    Map<String, Object> main = (Map<String, Object>) response.get("main");
                    Map<String, Object> wind = (Map<String, Object>) response.get("wind");

                    double temp = ((Number) main.get("temp")).doubleValue();
                    double humidity = ((Number) main.get("humidity")).doubleValue();
                    double windSpeed = ((Number) wind.get("speed")).doubleValue();

                    double rainfall = 0.0;
                    if (response.containsKey("rain")) {
                        Map<String, Object> rain = (Map<String, Object>) response.get("rain");
                        if (rain.containsKey("1h")) {
                            rainfall = ((Number) rain.get("1h")).doubleValue() * 10;
                        } else if (rain.containsKey("3h")) {
                            rainfall = ((Number) rain.get("3h")).doubleValue() * 3.3;
                        }
                    }
                    if (rainfall == 0.0) {
                        rainfall = lookupRainfall(location);
                    }

                    weatherData.put("location", response.get("name").toString());
                    weatherData.put("temperature", temp);
                    weatherData.put("humidity", humidity);
                    weatherData.put("rainfall", rainfall);
                    weatherData.put("windSpeed", windSpeed);
                    weatherData.put("airQuality", lookupAirQuality(location));
                    weatherData.put("uvIndex", lookupUvIndex(location));
                    weatherData.put("climateType", lookupClimateType(location));
                    weatherData.put("season", determineCurrentSeason());
                    weatherData.put("altitude", lookupAltitude(location));
                } else {
                    weatherData = getMockWeather(location);
                }
            } catch (Exception e) {
                System.out.println("Error calling OpenWeather API, falling back to climate database: " + e.getMessage());
                weatherData = getMockWeather(location);
            }
        }

        // Save search to Weather History
        WeatherHistory history = new WeatherHistory(
                weatherData.get("location").toString(),
                (Double) weatherData.get("temperature"),
                (Double) weatherData.get("humidity"),
                (Double) weatherData.get("rainfall"),
                (Double) weatherData.get("windSpeed"),
                weatherData.get("airQuality").toString(),
                (Double) weatherData.get("uvIndex")
        );
        weatherHistoryRepository.save(history);

        return weatherData;
    }

    /**
     * Finds the best matching entry in our climate database for a given location string.
     * Returns the matched key, or null if nothing matched.
     */
    private String findBestMatch(String location) {
        String normalized = location.trim().toLowerCase();
        // Exact match first
        if (CLIMATE_DATABASE.containsKey(normalized)) return normalized;
        // Contains match
        for (String key : CLIMATE_DATABASE.keySet()) {
            if (normalized.contains(key) || key.contains(normalized)) return key;
        }
        return null;
    }

    private Map<String, Object> getMockWeather(String location) {
        Map<String, Object> weather = new HashMap<>();
        String matched = findBestMatch(location);

        if (matched != null) {
            double[] data = CLIMATE_DATABASE.get(matched);
            String[] meta = CLIMATE_META.get(matched);
            weather.put("location", meta[0]);
            weather.put("temperature", data[0]);
            weather.put("humidity", data[1]);
            weather.put("rainfall", data[2]);
            weather.put("altitude", data[3]);
            weather.put("windSpeed", data[4]);
            weather.put("uvIndex", data[5]);
            weather.put("climateType", meta[1]);
            weather.put("airQuality", meta[2]);
            weather.put("season", determineCurrentSeason());
        } else {
            // Unknown location — provide a mild temperate default AND log a warning
            String formattedLocation = location.trim();
            if (!formattedLocation.isEmpty()) {
                formattedLocation = formattedLocation.substring(0, 1).toUpperCase()
                        + formattedLocation.substring(1).toLowerCase();
            }
            System.out.println("[WeatherService] Unknown location: '" + location + "' — returning temperate default.");
            weather.put("location", formattedLocation + " (est.)");
            weather.put("temperature", 22.0);
            weather.put("humidity", 60.0);
            weather.put("rainfall", 750.0);
            weather.put("altitude", 200.0);
            weather.put("windSpeed", 4.0);
            weather.put("uvIndex", 5.0);
            weather.put("climateType", "Estimated Temperate");
            weather.put("airQuality", "Unknown");
            weather.put("season", determineCurrentSeason());
        }

        return weather;
    }

    private double lookupRainfall(String location) {
        String matched = findBestMatch(location);
        return matched != null ? CLIMATE_DATABASE.get(matched)[2] : 750.0;
    }

    private double lookupUvIndex(String location) {
        String matched = findBestMatch(location);
        return matched != null ? CLIMATE_DATABASE.get(matched)[5] : 5.0;
    }

    private String lookupAirQuality(String location) {
        String matched = findBestMatch(location);
        return matched != null ? CLIMATE_META.get(matched)[2] : "Unknown";
    }

    private String lookupClimateType(String location) {
        String matched = findBestMatch(location);
        return matched != null ? CLIMATE_META.get(matched)[1] : "Temperate";
    }

    private double lookupAltitude(String location) {
        String matched = findBestMatch(location);
        return matched != null ? CLIMATE_DATABASE.get(matched)[3] : 200.0;
    }

    private String determineCurrentSeason() {
        int month = LocalDateTime.now().getMonthValue();
        if (month >= 3 && month <= 5) return "Spring";
        if (month >= 6 && month <= 8) return "Summer/Monsoon";
        if (month >= 9 && month <= 11) return "Autumn";
        return "Winter";
    }
}
