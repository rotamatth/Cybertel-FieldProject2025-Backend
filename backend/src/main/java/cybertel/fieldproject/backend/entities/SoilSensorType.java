package cybertel.fieldproject.backend.entities;

public enum SoilSensorType {
    HUM("soilSensor/hum", "Umidità", 30, 70),
    TEMP("soilSensor/temp", "Temperatura", 10, 35),
    AZOTO("soilSensor/azoto", "Azoto", 20, 80),
    POTASSIO("soilSensor/potassio", "Potassio", 10, 60),
    FOSFORO("soilSensor/fosforo", "Fosforo", 10, 50),
    SALINITA("soilSensor/salinita", "Salinità", 0, 2),
    COND("soilSensor/cond", "Conducibilità", 0.5, 2.5),
    PH("soilSensor/ph", "pH", 6.0, 7.5);

    private final String topic;
    private final String label;
    private final double min;
    private final double max;

    SoilSensorType(String topic, String label,  double min, double max) {
        this.topic = topic;
        this.label = label;
        this.min = min;
        this.max = max;
    }

    public String getTopic() { return topic; }
    public String getLabel() { return label; }
    public double getMin() { return min; }
    public double getMax() { return max; }
}
