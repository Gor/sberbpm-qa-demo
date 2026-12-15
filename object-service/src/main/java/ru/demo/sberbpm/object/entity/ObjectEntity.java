package ru.demo.sberbpm.object.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/** Объект реестра: предложение по улучшению процесса. */
@Getter
@Setter
@Entity
@Table(name = "object")
public class ObjectEntity {

    @Id
    private Long id;

    private String code;

    private String name;

    @Enumerated(EnumType.STRING)
    private ObjectStatus status;

    @Column(name = "rating_total")
    private int ratingTotal;

    @Column(name = "rating_my")
    private int ratingMy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    private String problem;

    @Column(name = "root_cause")
    private String rootCause;

    private String solution;

    private String effect;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_id")
    private Source source;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id")
    private Employee creator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private Employee owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "process_id")
    private Process process;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scenario_id")
    private Scenario scenario;
}
