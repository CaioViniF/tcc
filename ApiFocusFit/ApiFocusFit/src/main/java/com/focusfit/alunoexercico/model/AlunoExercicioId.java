package com.focusfit.alunoexercico.model;


import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class AlunoExercicioId implements Serializable {
    
    private String academia;
    private String username;
    private String exercicio;
    
    public AlunoExercicioId() {}
    
    public AlunoExercicioId(String academia, String username, String exercicio) {
        this.academia = academia;
        this.username = username;
        this.exercicio = exercicio;
    }
    
    // Getters e Setters
    public String getAcademia() { return academia; }
    public void setAcademia(String academia) { this.academia = academia; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getExercicio() { return exercicio; }
    public void setExercicio(String exercicio) { this.exercicio = exercicio; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        AlunoExercicioId that = (AlunoExercicioId) o;
        
        if (!Objects.equals(academia, that.academia)) return false;
        if (!Objects.equals(username, that.username)) return false;
        return Objects.equals(exercicio, that.exercicio);
    }
    
    @Override
    public int hashCode() {
        int result = academia != null ? academia.hashCode() : 0;
        result = 31 * result + (username != null ? username.hashCode() : 0);
        result = 31 * result + (exercicio != null ? exercicio.hashCode() : 0);
        return result;
    }
    
    @Override
    public String toString() {
        return "AlunoExercicioId{" +
                "academia='" + academia + '\'' +
                ", username='" + username + '\'' +
                ", exercicio='" + exercicio + '\'' +
                '}';
    }
}