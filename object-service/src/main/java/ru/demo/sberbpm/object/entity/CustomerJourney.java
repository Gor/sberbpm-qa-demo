package ru.demo.sberbpm.object.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "customer_journey")
public class CustomerJourney {

    @Id
    private Long id;

    private String name;
}
