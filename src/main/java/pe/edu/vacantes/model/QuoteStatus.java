package pe.edu.vacantes.model;
public enum QuoteStatus { BORRADOR, ENVIADA, ACEPTADA, RECHAZADA;
 public String getLabel(){ return name().substring(0,1)+name().substring(1).toLowerCase(); }
}
