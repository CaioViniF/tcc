package com.focusfit.exercicio.model;

import java.io.Serializable;
import java.util.Objects;

public class ExercicioId implements Serializable {
    
    private String academia;
    private String codigo;
    
    public ExercicioId() {}
    
    public ExercicioId(String academia, String codigo) {
        this.academia = academia;
        this.codigo = codigo;
    }
    
    // Getters e Setters
    public String getAcademia() { return academia; }
    public void setAcademia(String academia) { this.academia = academia; }
    
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ExercicioId that = (ExercicioId) o;
        return Objects.equals(academia, that.academia) &&
               Objects.equals(codigo, that.codigo);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(academia, codigo);
    }
}