package kz.library.kitaphana.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Базовая сущность с общими полями для всех Entity классов
 * Барлық Entity кластары үшін жалпы өрістері бар негізгі сутты
 * 
 * Содержит общие поля: ID, дата создания, дата обновления
 * Жалпы өрістерді қамтиды: ID, құру күні, жаңарту күні
 * 
 * @MappedSuperclass - указывает что это базовый класс, не создает отдельную таблицу
 * @EntityListeners - для автоматического заполнения дат создания/обновления
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public abstract class BaseEntity {

    /**
     * Уникальный идентификатор / Бірегей идентификатор
     * @GeneratedValue - автоматическая генерация ID
     * IDENTITY - использует автоинкремент базы данных
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Дата и время создания записи / Жазбаны құру күні мен уақыты
     * @CreatedDate - автоматически заполняется при создании
     * @Column(updatable = false) - не изменяется при обновлении
     */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Дата и время последнего обновления / Соңғы жаңарту күні мен уақыты
     * @LastModifiedDate - автоматически обновляется при изменении
     */
    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Метод вызывается перед сохранением в БД / ДҚ-ға сақтау алдында шақырылатын әдіс
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /**
     * Метод вызывается перед обновлением в БД / ДҚ-да жаңарту алдында шақырылатын әдіс
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
