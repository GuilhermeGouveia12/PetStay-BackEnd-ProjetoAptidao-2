package br.com.petstay.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "TBL_PET")
public class PetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "SEQ_TBL_PET")
    @SequenceGenerator(name = "SEQ_TBL_PET", sequenceName = "SEQ_TBL_PET", allocationSize = 1)
    @Column(name = "SQ_PET")
    private Long codPet;

    @Column(name = "TX_NOME", nullable = false, length = 60)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(name = "TX_ESPECIE", nullable = false, length = 4)
    private EspecieEnum especie;

    @Enumerated(EnumType.STRING)
    @Column(name = "TX_PORTE", length = 1)
    private PorteEnum porte;

    @Column(name = "DT_NASCIMENTO", nullable = false)
    private LocalDate dataNascimento;

    @Column(name = "DT_VALIDADE_VACINA", nullable = false)
    private LocalDate dataValidadeVacina;

    @Column(name = "TX_NOME_TUTOR", nullable = false, length = 100)
    private String nomeTutor;

    @Column(name = "TX_TELEFONE_TUTOR", nullable = false, length = 11)
    private String telefoneTutor;

    public Long getCodPet() {
        return codPet;
    }

    public void setCodPet(Long codPet) {
        this.codPet = codPet;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public EspecieEnum getEspecie() {
        return especie;
    }

    public void setEspecie(EspecieEnum especie) {
        this.especie = especie;
    }

    public PorteEnum getPorte() {
        return porte;
    }

    public void setPorte(PorteEnum porte) {
        this.porte = porte;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public LocalDate getDataValidadeVacina() {
        return dataValidadeVacina;
    }

    public void setDataValidadeVacina(LocalDate dataValidadeVacina) {
        this.dataValidadeVacina = dataValidadeVacina;
    }

    public String getNomeTutor() {
        return nomeTutor;
    }

    public void setNomeTutor(String nomeTutor) {
        this.nomeTutor = nomeTutor;
    }

    public String getTelefoneTutor() {
        return telefoneTutor;
    }

    public void setTelefoneTutor(String telefoneTutor) {
        this.telefoneTutor = telefoneTutor;
    }
}
