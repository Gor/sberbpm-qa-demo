package ru.demo.sberbpm.object.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "source")
public class Source {

    @Id
    private Long id;

    private String name;
}
