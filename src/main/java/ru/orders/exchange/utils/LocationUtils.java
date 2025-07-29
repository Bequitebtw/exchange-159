package ru.orders.exchange.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class LocationUtils {
    private final ObjectMapper mapper;

    public String getPlaceNameInRussian(double lat, double lon) throws IOException, InterruptedException {
        String url = String.format(Locale.ENGLISH,
                "https://nominatim.openstreetmap.org/reverse?format=json&lat=%f&lon=%f&accept-language=ru",
                lat, lon
        );

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "TelegramBotExample")
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        JsonNode json = mapper.readTree(response.body());

        JsonNode address = json.get("address");
        if (address == null) return "Неизвестное место";

        // Ищем город, деревню, посёлок или регион
        String[] keys = {"city", "town", "village", "hamlet", "state", "county"};

        for (String key : keys) {
            if (address.has(key)) {
                return address.get(key).asText();
            }
        }

        return "Неизвестное место";
    }
}
