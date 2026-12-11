package pe.edu.vacantes.model;

public enum EducationLevel {
    INICIAL("Inicial"),
    PRIMARIA("Primaria"),
    SECUNDARIA("Secundaria"),
    PREUNIVERSITARIO("Preuniversitario");

    private final String label;

    EducationLevel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
