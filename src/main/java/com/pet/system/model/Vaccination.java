package com.pet.system.model;

import jakarta.persistence.*;

@Entity
@Table(name = "vaccinations")
public class Vaccination {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "animal_id", nullable = false)
    private Long animalId;

    @Column(nullable = false)
    private String name;

    @Column(name = "schedule_weeks")
    private Integer scheduleWeeks; // recommended age in weeks

    @Column(columnDefinition = "TEXT")
    private String description;

    private String importance; // Core, Non-Core, Recommended

    public Vaccination() {}

    public Vaccination(Long animalId, String name, Integer scheduleWeeks, String description, String importance) {
        this.animalId = animalId;
        this.name = name;
        this.scheduleWeeks = scheduleWeeks;
        this.description = description;
        this.importance = importance;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAnimalId() { return animalId; }
    public void setAnimalId(Long animalId) { this.animalId = animalId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getScheduleWeeks() { return scheduleWeeks; }
    public void setScheduleWeeks(Integer scheduleWeeks) { this.scheduleWeeks = scheduleWeeks; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImportance() { return importance; }
    public void setImportance(String importance) { this.importance = importance; }
}
