package cybertel.fieldproject.backend.entities;

public enum SoilSensorType {
    HUM("soilSensor/hum", "Umidità"),
    TEMP("soilSensor/temp", "Temperatura"),
    AZOTO("soilSensor/azoto", "Azoto"),
    POTASSIO("soilSensor/potassio", "Potassio"),
    FOSFORO("soilSensor/fosforo", "Fosforo"),
    SALINITA("soilSensor/salinita", "Salinità"),
    CONDUCIBILITA("soilSensor/conducibilita", "Conducibilità"),
    COND("soilSensor/cond", "Conducibilità");

    private final String topic;
    private final String label;

    SoilSensorType(String topic, String label) {
        this.topic = topic;
        this.label = label;
    }

    public String getTopic() { return topic; }
    public String getLabel() { return label; }
}
