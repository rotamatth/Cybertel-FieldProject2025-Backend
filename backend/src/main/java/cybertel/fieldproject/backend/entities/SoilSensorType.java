package cybertel.fieldproject.backend.entities;

/**
 * Enum representing the different types of soil sensors.
 * Each type has a topic, label, and a range of valid values.
 */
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

    /**
     * Constructor required by JPA.
     * */
    SoilSensorType(String topic, String label,  double min, double max) {
        this.topic = topic;
        this.label = label;
        this.min = min;
        this.max = max;
    }

    /**
     * Retrieves the MQTT topic associated with this sensor type.
     * */
    public String getTopic() { return topic; }

    /**
     * Retrieves the label associated with this sensor type.
     * */
    public String getLabel() { return label; }

    /**
     * Retrieves the minimum and maximum valid values for this sensor type.
     * */
    public double getMin() { return min; }

    /**
     * Retrieves the minimum and maximum valid values for this sensor type.
     * */
    public double getMax() { return max; }
}
