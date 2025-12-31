package software.ulpgc.kata6.application;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import software.ulpgc.kata6.architecture.viewmodel.Histogram;

public class HistogramSerializer {
    private static final Gson gson = new Gson();
    public static String serialize(Histogram histogram) {
        JsonObject json = new JsonObject();
        json.addProperty("title", histogram.title());
        json.addProperty("xAxis", histogram.x());
        json.addProperty("yAxis", histogram.y());
        JsonObject dataNode = new JsonObject();
        for (int key : histogram) {
            dataNode.addProperty(String.valueOf(key), histogram.count(key));
        }
        json.add("values", dataNode);
        return gson.toJson(json);
    }
}
