package modelo;

import lombok.Data;

@Data
public class Asignatura
{
    private int id_asignatura;
    private String nombre_asignatura;
    private String aula;
    private boolean obligatoria;
}
