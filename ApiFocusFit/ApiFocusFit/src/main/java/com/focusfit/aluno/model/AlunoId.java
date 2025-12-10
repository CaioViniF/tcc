package com.focusfit.aluno.model;

import java.io.Serializable;
import java.util.Objects;

public class AlunoId implements Serializable {
    private String academia;
    private String username;
    
    public AlunoId() {}
    
    public AlunoId(String academia, String username) {
        this.academia = academia;
        this.username = username;
    }
    
    // Getters e Setters
    public String getAcademia() { return academia; }
    public void setAcademia(String academia) { this.academia = academia; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AlunoId alunoId = (AlunoId) o;
        return Objects.equals(academia, alunoId.academia) &&
               Objects.equals(username, alunoId.username);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(academia, username);
    }
}